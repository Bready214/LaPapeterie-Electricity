package com.electricity.item;

import com.electricity.block.CableBlockEntity;
import com.electricity.sim.ElectricalBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Multimètre : clic droit sur un câble ou une machine pour lire tension, courant et puissance. */
public class MultimeterItem extends Item {
    public MultimeterItem(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.getBlockEntity(ctx.getClickedPos()) instanceof com.electricity.create.DynamoBlockEntity d) {
            if (!level.isClientSide && ctx.getPlayer() != null) ctx.getPlayer().displayClientMessage(Component.translatable("msg.electricity.multimeter.device",
                    String.format("%.1f", d.getVoltage()), String.format("%.2f", Math.abs(d.getCurrent())), Math.round(Math.abs(d.getVoltage() * d.getCurrent())),
                    Component.translatable(d.getCurrent() > 0.01 ? "msg.electricity.produces" : "msg.electricity.idle")).withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!(level.getBlockEntity(ctx.getClickedPos()) instanceof ElectricalBlockEntity be)) return InteractionResult.PASS;
        if (!level.isClientSide) {
            Player p = ctx.getPlayer();
            if (p == null) return InteractionResult.SUCCESS;
            Component msg;
            if (be instanceof CableBlockEntity cable) {
                double ratio = cable.getNetworkCurrent() / cable.tier().maxCurrent;
                ChatFormatting col = ratio > 1 ? ChatFormatting.RED : ratio > 0.75 ? ChatFormatting.GOLD : ChatFormatting.GREEN;
                msg = Component.translatable("msg.electricity.multimeter.cable",
                        String.format("%.1f", be.getVoltage()), String.format("%.2f", cable.getNetworkCurrent()),
                        (int) cable.tier().maxCurrent, (int) Math.round(cable.getHeat() * 100)).withStyle(col);
            } else {
                double power = be.getVoltage() * be.getCurrent();
                msg = Component.translatable("msg.electricity.multimeter.device",
                        String.format("%.1f", be.getVoltage()), String.format("%.2f", Math.abs(be.getCurrent())),
                        Math.round(Math.abs(power)),
                        Component.translatable(power > 0.5 ? "msg.electricity.produces" : power < -0.5 ? "msg.electricity.consumes" : "msg.electricity.idle"))
                        .withStyle(ChatFormatting.AQUA);
            }
            p.displayClientMessage(msg, true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.electricity.multimeter").withStyle(ChatFormatting.GRAY));
    }
}
