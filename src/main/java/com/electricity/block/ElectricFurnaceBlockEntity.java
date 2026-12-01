package com.electricity.block;

import com.electricity.registry.ModBlockEntities;
import com.electricity.sim.NetworkManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

/**
 * Four électrique 50 V / 1 kW (résistance de 2,5 ohms).
 * Il faut 5 kJ par objet : 5 s à pleine tension, plus lent si la tension baisse.
 */
public class ElectricFurnaceBlockEntity extends MachineBlockEntity {
    public static final double ENERGY_PER_ITEM = 5000;
    private static final double RESISTANCE = 2.5;

    private double progress; // J
    private Item cachedInput;
    private SmeltingRecipe cachedRecipe;

    public ElectricFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_FURNACE.get(), pos, state, MachineKind.ELECTRIC_FURNACE);
    }

    @Override protected boolean isItemValid(int slot, ItemStack stack) { return slot == 0; }

    private SmeltingRecipe recipe() {
        ItemStack in = inventory.getStackInSlot(0);
        if (in.isEmpty() || level == null) { cachedInput = null; cachedRecipe = null; return null; }
        if (in.getItem() != cachedInput) {
            cachedInput = in.getItem();
            Optional<SmeltingRecipe> r = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(in), level);
            cachedRecipe = r.orElse(null);
        }
        return cachedRecipe;
    }

    private ItemStack result() {
        SmeltingRecipe r = recipe();
        return r == null || level == null ? ItemStack.EMPTY : r.getResultItem(level.registryAccess());
    }

    private boolean canSmelt() {
        ItemStack res = result();
        if (res.isEmpty()) return false;
        ItemStack out = inventory.getStackInSlot(1);
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, res) && out.getCount() + res.getCount() <= out.getMaxStackSize());
    }

    @Override public double sourceVoltage() { return 0; }
    @Override public double conductance() { return canSmelt() ? 1.0 / RESISTANCE : 0; }
    @Override public boolean canSource() { return false; }

    @Override
    protected void tickElectrical(double v, double i, double dt, NetworkManager mgr) {
        double power = v * -i;
        boolean working = power > 1 && canSmelt();
        if (working) {
            progress += power * dt;
            if (progress >= ENERGY_PER_ITEM) {
                progress -= ENERGY_PER_ITEM;
                ItemStack res = result().copy();
                inventory.extractItem(0, 1, false);
                ItemStack out = inventory.getStackInSlot(1);
                if (out.isEmpty()) inventory.setStackInSlot(1, res);
                else { out.grow(res.getCount()); inventory.setStackInSlot(1, out); }
                if (!canSmelt()) progress = 0;
            }
            setChanged();
        } else if (!canSmelt() && progress != 0) {
            progress = 0;
            setChanged();
        }
        setLit(working);
    }

    @Override protected double barValue() { return Math.min(1, progress / ENERGY_PER_ITEM); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putDouble("Progress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        progress = tag.getDouble("Progress");
    }
}
