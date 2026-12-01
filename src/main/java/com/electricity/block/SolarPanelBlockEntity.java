package com.electricity.block;

import com.electricity.registry.ModBlockEntities;
import com.electricity.sim.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Petit panneau solaire 50 V : la tension suit l'ensoleillement (jour, pluie, ciel visible). */
public class SolarPanelBlockEntity extends MachineBlockEntity {
    private static final double RESISTANCE = 4;
    private double light;
    private int recheck;

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state, MachineKind.SOLAR_PANEL);
    }

    @Override public double sourceVoltage() { return 55 * light; }
    @Override public double conductance() { return light > 0.05 ? 1.0 / RESISTANCE : 0; }
    @Override public boolean canSink() { return false; }

    @Override
    protected void tickElectrical(double v, double i, double dt, NetworkManager mgr) {
        if (--recheck > 0 || level == null) return;
        recheck = 20;
        if (!level.canSeeSky(worldPosition.above())) { light = 0; return; }
        // skyDarken : 0 en plein jour, ~11 la nuit ; la pluie l'augmente.
        light = Math.max(0, 1 - level.getSkyDarken() / 11.0);
    }

    @Override protected double barValue() { return light; }
}
