package com.electricity.block;

import com.electricity.registry.ModBlockEntities;
import com.electricity.sim.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Batterie 50 V : sa tension à vide dépend de la charge (40 V vide -> 49 V pleine),
 * elle se charge dès que le réseau est plus haut et se décharge dès qu'il est plus bas.
 */
public class BatteryBlockEntity extends MachineBlockEntity {
    public static final double CAPACITY = 400_000; // J (400 kJ)
    private static final double RESISTANCE = 0.25;
    private static final double CHARGE_EFFICIENCY = 0.9;

    private double energy;

    public BatteryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BATTERY.get(), pos, state, MachineKind.BATTERY);
    }

    public double getEnergy() { return energy; }

    public void setEnergy(double e) { energy = Math.max(0, Math.min(CAPACITY, e)); setChanged(); }

    private double charge() { return energy / CAPACITY; }

    @Override public double sourceVoltage() { return 40 + 9 * charge(); }
    @Override public double conductance() { return 1.0 / RESISTANCE; }
    @Override public boolean canSource() { return energy > 1; }
    @Override public boolean canSink() { return energy < CAPACITY - 1; }

    @Override
    protected void tickElectrical(double v, double i, double dt, NetworkManager mgr) {
        if (i == 0) return;
        double vs = sourceVoltage();
        if (i > 0) energy -= vs * i * dt;                      // décharge (inclut les pertes internes)
        else energy += v * -i * dt * CHARGE_EFFICIENCY;        // charge
        energy = Math.max(0, Math.min(CAPACITY, energy));
        setChanged();
    }

    @Override protected double barValue() { return charge(); }

    /** Énergie stockée (kJ). */
    @Override protected int auxValue() { return (int) (energy / 1000); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("Energy", energy);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energy = tag.getDouble("Energy");
    }
}
