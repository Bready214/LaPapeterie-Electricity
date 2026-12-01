package com.electricity.sim;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.*;

/**
 * Gère tous les réseaux électriques d'une dimension.
 * Les réseaux ne sont reconstruits (parcours en largeur) que lorsqu'un élément est ajouté
 * ou retiré ; à chaque tick on ne fait que résoudre le circuit de chaque réseau
 * (théorème de Millman + gestion des diodes), soit O(nombre d'appareils).
 */
public final class NetworkManager {
    private static final Map<ResourceKey<Level>, NetworkManager> MANAGERS = new HashMap<>();
    public static final double DT = 1.0 / 20.0;

    public static NetworkManager get(ServerLevel level) {
        return MANAGERS.computeIfAbsent(level.dimension(), k -> new NetworkManager(level));
    }

    public static void clearAll() { MANAGERS.clear(); }

    public static void tickLevel(ServerLevel level) {
        NetworkManager m = MANAGERS.get(level.dimension());
        if (m != null) m.tick();
    }

    private final ServerLevel level;
    private final Set<BlockPos> nodes = new HashSet<>();
    private final List<Network> networks = new ArrayList<>();
    private final List<Runnable> postActions = new ArrayList<>();
    private boolean dirty;

    private NetworkManager(ServerLevel level) { this.level = level; }

    public ServerLevel level() { return level; }

    public void add(BlockPos pos) { nodes.add(pos.immutable()); dirty = true; }

    public void remove(BlockPos pos) { if (nodes.remove(pos)) dirty = true; }

    public void markDirty() { dirty = true; }

    /** Exécute une action après la résolution (ex. : détruire un bloc qui a grillé). */
    public void post(Runnable r) { postActions.add(r); }

    private ElectricalNode nodeAt(BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof ElectricalNode n && !n.isNodeRemoved() ? n : null;
    }

    private void rebuild() {
        dirty = false;
        networks.clear();
        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        for (BlockPos start : new ArrayList<>(nodes)) {
            if (visited.contains(start)) continue;
            if (nodeAt(start) == null) { nodes.remove(start); continue; }
            Network net = new Network();
            visited.add(start);
            queue.add(start);
            while (!queue.isEmpty()) {
                BlockPos p = queue.poll();
                ElectricalNode n = nodeAt(p);
                if (n == null) continue;
                net.members.add(n);
                for (Direction d : Direction.values()) {
                    if (!n.connects(d)) continue;
                    BlockPos np = p.relative(d);
                    if (visited.contains(np) || !nodes.contains(np)) continue;
                    ElectricalNode other = nodeAt(np);
                    if (other != null && other.connects(d.getOpposite())) {
                        visited.add(np);
                        queue.add(np);
                    }
                }
            }
            networks.add(net);
        }
    }

    private void tick() {
        if (dirty) rebuild();
        for (Network net : networks) {
            if (!net.solve(this)) { dirty = true; }
        }
        if (!postActions.isEmpty()) {
            List<Runnable> copy = new ArrayList<>(postActions);
            postActions.clear();
            copy.forEach(Runnable::run);
        }
    }

    private static final class Network {
        final List<ElectricalNode> members = new ArrayList<>();
        private final List<ElectricalNode> active = new ArrayList<>();
        private final Set<ElectricalNode> activeSet = Collections.newSetFromMap(new IdentityHashMap<>());

        /** @return false si le réseau contient un élément retiré (reconstruction nécessaire). */
        boolean solve(NetworkManager mgr) {
            active.clear();
            for (ElectricalNode n : members) {
                if (n.isNodeRemoved()) return false;
                if (n.conductance() > 0) active.add(n);
            }
            // Millman : V = somme(G*Vs) / somme(G), en retirant les sources "diodes" polarisées en inverse.
            double v = 0;
            for (int iter = 0; iter < 8; iter++) {
                double sg = 0, sgv = 0;
                for (ElectricalNode n : active) {
                    double g = n.conductance();
                    sg += g;
                    sgv += g * n.sourceVoltage();
                }
                v = sg > 0 ? sgv / sg : 0;
                boolean changed = false;
                for (Iterator<ElectricalNode> it = active.iterator(); it.hasNext(); ) {
                    ElectricalNode n = it.next();
                    double i = (n.sourceVoltage() - v) * n.conductance();
                    if ((i > 1e-6 && !n.canSource()) || (i < -1e-6 && !n.canSink())) { it.remove(); changed = true; }
                }
                if (!changed) break;
            }
            if (active.isEmpty()) v = 0;
            activeSet.clear();
            activeSet.addAll(active);
            double total = 0;
            for (ElectricalNode n : active) {
                double i = (n.sourceVoltage() - v) * n.conductance();
                if (i > 0) total += i;
            }
            for (ElectricalNode n : members) {
                double i = activeSet.contains(n) ? (n.sourceVoltage() - v) * n.conductance() : 0;
                n.onSolved(v, i, total, DT, mgr);
            }
            return true;
        }
    }
}
