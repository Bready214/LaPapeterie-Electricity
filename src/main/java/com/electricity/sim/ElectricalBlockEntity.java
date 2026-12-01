package com.electricity.sim;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Base commune : enregistrement auprès du gestionnaire de réseau + mesures. */
public abstract class ElectricalBlockEntity extends BlockEntity implements ElectricalNode {
    protected double voltage, current, networkCurrent;
    private double overVoltageTime;

    protected ElectricalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override public BlockPos nodePos() { return worldPosition; }
    @Override public boolean isNodeRemoved() { return isRemoved(); }

    public double getVoltage() { return voltage; }
    public double getCurrent() { return current; }
    public double getNetworkCurrent() { return networkCurrent; }

    /** Tension nominale (V). */
    public abstract double nominalVoltage();

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).add(worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).remove(worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).remove(worldPosition);
    }

    @Override
    public void onSolved(double v, double i, double total, double dt, NetworkManager mgr) {
        voltage = v;
        current = i;
        networkCurrent = total;
        // Surtension : au-delà de 150 % de la tension nominale pendant 1 s, l'appareil explose.
        if (v > nominalVoltage() * 1.5) {
            overVoltageTime += dt;
            if (overVoltageTime > 1.0) {
                overVoltageTime = -1e9;
                mgr.post(this::explode);
            }
        } else if (overVoltageTime > 0) {
            overVoltageTime = Math.max(0, overVoltageTime - dt);
        }
        tickElectrical(v, i, dt, mgr);
    }

    protected abstract void tickElectrical(double v, double i, double dt, NetworkManager mgr);

    protected void explode() {
        if (level == null || isRemoved()) return;
        BlockPos p = worldPosition;
        level.destroyBlock(p, false);
        level.explode(null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 1.5f, Level.ExplosionInteraction.NONE);
    }
}
