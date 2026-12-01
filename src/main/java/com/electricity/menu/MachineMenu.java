package com.electricity.menu;

import com.electricity.block.MachineBlockEntity;
import com.electricity.block.MachineKind;
import com.electricity.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/** Menu unique pour toutes les machines ; la disposition dépend du {@link MachineKind}. */
public class MachineMenu extends AbstractContainerMenu {
    public final MachineKind kind;
    public final ContainerData data;
    private final BlockPos pos;
    private final ContainerLevelAccess access;
    private final int machineSlots;

    /** Côté client. */
    public MachineMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos(), buf.readEnum(MachineKind.class), null, new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    /** Côté serveur. */
    public MachineMenu(int id, Inventory inv, MachineBlockEntity be, ContainerData data) {
        this(id, inv, be.getBlockPos(), be.kind, be.getInventory(), data);
    }

    private MachineMenu(int id, Inventory inv, BlockPos pos, MachineKind kind, IItemHandler handler, ContainerData data) {
        super(ModItems.MACHINE_MENU.get(), id);
        this.kind = kind;
        this.data = data;
        this.pos = pos;
        this.access = ContainerLevelAccess.create(inv.player.level(), pos);
        if (handler == null) handler = new ItemStackHandler(kind.slots);
        this.machineSlots = kind.slots;
        if (kind.isGenerator()) {
            addSlot(new SlotItemHandler(handler, 0, 26, 53));
        } else if (kind == MachineKind.ELECTRIC_FURNACE) {
            addSlot(new SlotItemHandler(handler, 0, 26, 35));
            addSlot(new SlotItemHandler(handler, 1, 80, 35) {
                @Override public boolean mayPlace(ItemStack stack) { return false; }
            });
        }
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        addDataSlots(data);
    }

    public BlockPos getPos() { return pos; }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int total = slots.size();
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, machineSlots, total, true)) return ItemStack.EMPTY;
        } else {
            if (machineSlots == 0 || !slots.get(0).mayPlace(stack) || !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof MachineBlockEntity
                && player.distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) <= 64, true);
    }

    public double voltage() { return data.get(MachineBlockEntity.DATA_VOLTAGE) / 10.0; }
    public double current() { return data.get(MachineBlockEntity.DATA_CURRENT) / 100.0; }
    public int power() { return data.get(MachineBlockEntity.DATA_POWER); }
    public double bar() { return data.get(MachineBlockEntity.DATA_BAR) / 1000.0; }
    public int aux() { return data.get(MachineBlockEntity.DATA_AUX); }
    public int nominal() { return data.get(MachineBlockEntity.DATA_NOMINAL); }
}
