package com.electricity.block;

import com.electricity.menu.MachineMenu;
import com.electricity.sim.ElectricalBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Machine électrique avec inventaire et interface. */
public abstract class MachineBlockEntity extends ElectricalBlockEntity implements MenuProvider {
    public static final int DATA_VOLTAGE = 0, DATA_CURRENT = 1, DATA_POWER = 2, DATA_BAR = 3, DATA_AUX = 4, DATA_NOMINAL = 5, DATA_COUNT = 6;

    public final MachineKind kind;
    protected final ItemStackHandler inventory;
    private final LazyOptional<IItemHandler> itemCap;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case DATA_VOLTAGE -> (int) Math.round(voltage * 10);
                case DATA_CURRENT -> (int) Math.round(current * 100);
                case DATA_POWER -> (int) Math.round(current * voltage);
                case DATA_BAR -> (int) Math.round(barValue() * 1000);
                case DATA_AUX -> auxValue();
                case DATA_NOMINAL -> (int) nominalVoltage();
                default -> 0;
            };
        }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return DATA_COUNT; }
    };

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineKind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.inventory = new ItemStackHandler(kind.slots) {
            @Override protected void onContentsChanged(int slot) { setChanged(); }
            @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return MachineBlockEntity.this.isItemValid(slot, stack); }
        };
        this.itemCap = LazyOptional.of(() -> inventory);
    }

    @Override public double nominalVoltage() { return kind.nominalVoltage; }

    public ItemStackHandler getInventory() { return inventory; }

    protected boolean isItemValid(int slot, ItemStack stack) { return true; }

    /** Valeur de la jauge principale (0..1). */
    protected abstract double barValue();

    /** Valeur auxiliaire affichée (dépend de la machine). */
    protected int auxValue() { return 0; }

    public int comparatorOutput() { return (int) Math.round(barValue() * 15); }

    protected void setLit(boolean lit) {
        BlockState s = getBlockState();
        if (level != null && s.hasProperty(MachineBlock.LIT) && s.getValue(MachineBlock.LIT) != lit) {
            level.setBlock(worldPosition, s.setValue(MachineBlock.LIT, lit), 2 | 16);
        }
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < inventory.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), inventory.getStackInSlot(i));
        }
    }

    public void writeMenuData(FriendlyByteBuf buf) {
        buf.writeBlockPos(worldPosition);
        buf.writeEnum(kind);
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new MachineMenu(id, inv, this, data);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Inventory", inventory.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("Inventory")) inventory.deserializeNBT(tag.getCompound("Inventory"));
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && kind.slots > 0) return itemCap.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemCap.invalidate();
    }
}
