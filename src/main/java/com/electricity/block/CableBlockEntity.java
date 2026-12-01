package com.electricity.block;

import com.electricity.registry.ModBlockEntities;
import com.electricity.sim.ElectricalBlockEntity;
import com.electricity.sim.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Câble : n'a pas de résistance dans le modèle simplifié, mais chauffe si le courant
 * du réseau dépasse son calibre, et claque si la tension dépasse son isolation.
 */
public class CableBlockEntity extends ElectricalBlockEntity {
    /** 0 = froid, 1 = grillé. */
    private double heat;

    public CableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CABLE.get(), pos, state);
    }

    public CableTier tier() {
        return getBlockState().getBlock() instanceof CableTier.Holder c ? c.tier() : CableTier.LOW_VOLTAGE;
    }

    public double getHeat() { return heat; }

    @Override public double nominalVoltage() { return tier().nominalVoltage; }
    @Override public double sourceVoltage() { return 0; }
    @Override public double conductance() { return 0; }

    @Override
    public boolean connects(net.minecraft.core.Direction side) {
        BlockState s = getBlockState();
        return !(s.getBlock() instanceof ThinCableBlock) || ThinCableBlock.acceptsSide(s, side);
    }

    @Override
    public void onSolved(double v, double i, double total, double dt, NetworkManager mgr) {
        voltage = v;
        current = total;
        networkCurrent = total;
        tickElectrical(v, total, dt, mgr);
    }

    @Override
    protected void tickElectrical(double v, double total, double dt, NetworkManager mgr) {
        CableTier t = tier();
        double ratio = total / t.maxCurrent;
        double rise = 0;
        if (ratio > 1) rise += (ratio * ratio - 1) * 0.25;           // surintensité
        if (v > t.nominalVoltage * 1.3) rise += 1.5;                  // isolant qui claque
        if (rise > 0) heat += rise * dt;
        else heat = Math.max(0, heat - 0.15 * dt);

        if (heat >= 1) {
            heat = 0;
            mgr.post(this::burn);
            return;
        }
        int level = heat < 0.15 ? 0 : heat < 0.45 ? 1 : heat < 0.75 ? 2 : 3;
        BlockState s = getBlockState();
        if (s.hasProperty(CableBlock.HEAT) && s.getValue(CableBlock.HEAT) != level && this.level != null) {
            this.level.setBlock(worldPosition, s.setValue(CableBlock.HEAT, level), 2 | 16);
        }
    }

    private void burn() {
        if (!(level instanceof ServerLevel sl) || isRemoved()) return;
        BlockPos p = worldPosition;
        sl.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.02);
        sl.sendParticles(ParticleTypes.LAVA, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 4, 0.1, 0.1, 0.1, 0);
        sl.playSound(null, p, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1f, 0.8f);
        sl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
    }
}
