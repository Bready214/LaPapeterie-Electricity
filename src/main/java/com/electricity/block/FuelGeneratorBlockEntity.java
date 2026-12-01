package com.electricity.block;

import com.electricity.registry.ModBlockEntities;
import com.electricity.sim.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;

/**
 * Générateur à combustible : source de tension avec résistance interne.
 * Le combustible n'est consommé qu'en proportion de l'énergie réellement fournie.
 */
public class FuelGeneratorBlockEntity extends MachineBlockEntity {
    /** Énergie (J) par tick de combustion vanilla (charbon = 1600 ticks = 48 kJ). */
    public static final double JOULES_PER_BURN_TICK = 30;

    private double buffer;        // énergie restante du combustible en cours (J)
    private double bufferMax = 1; // pour la jauge

    public FuelGeneratorBlockEntity(BlockPos pos, BlockState state, boolean highVoltage) {
        super(highVoltage ? ModBlockEntities.FUEL_GENERATOR_200V.get() : ModBlockEntities.FUEL_GENERATOR_50V.get(), pos, state,
                highVoltage ? MachineKind.FUEL_GENERATOR_200V : MachineKind.FUEL_GENERATOR_50V);
    }

    /** Résistance interne : environ 1,2 kW (50 V) / 4,8 kW (200 V) au maximum utile. */
    private double internalResistance() { return kind == MachineKind.FUEL_GENERATOR_200V ? 1.6 : 0.4; }

    private boolean hasFuel() { return buffer > 0 || ForgeHooks.getBurnTime(inventory.getStackInSlot(0), null) > 0; }

    @Override public double sourceVoltage() { return nominalVoltage(); }
    @Override public double conductance() { return hasFuel() ? 1.0 / internalResistance() : 0; }
    @Override public boolean canSink() { return false; }

    @Override
    protected boolean isItemValid(int slot, ItemStack stack) { return ForgeHooks.getBurnTime(stack, null) > 0; }

    @Override
    protected void tickElectrical(double v, double i, double dt, NetworkManager mgr) {
        double power = Math.max(0, v * i);
        // La source interne fournit aussi les pertes dans sa résistance.
        double drawn = power + i * i * internalResistance();
        if (drawn > 0) {
            buffer -= drawn * dt;
            while (buffer <= 0) {
                ItemStack fuel = inventory.getStackInSlot(0);
                int burn = ForgeHooks.getBurnTime(fuel, null);
                if (burn <= 0) { buffer = 0; break; }
                ItemStack remainder = fuel.getCraftingRemainingItem();
                inventory.extractItem(0, 1, false);
                if (!remainder.isEmpty() && inventory.getStackInSlot(0).isEmpty()) inventory.setStackInSlot(0, remainder);
                bufferMax = burn * JOULES_PER_BURN_TICK;
                buffer += bufferMax;
            }
            setChanged();
        }
        setLit(power > 1);
    }

    @Override protected double barValue() { return bufferMax <= 0 ? 0 : Math.min(1, buffer / bufferMax); }

    /** Énergie restante dans le combustible en cours (kJ). */
    @Override protected int auxValue() { return (int) (buffer / 1000); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("Buffer", buffer);
        tag.putDouble("BufferMax", bufferMax);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        buffer = tag.getDouble("Buffer");
        bufferMax = Math.max(1, tag.getDouble("BufferMax"));
    }
}
