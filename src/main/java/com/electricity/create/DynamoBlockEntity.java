package com.electricity.create;

import com.electricity.sim.ElectricalNode;
import com.electricity.sim.NetworkManager;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Dynamo : source de tension proportionnelle à la vitesse (pleine tension à partir de 64 tr/min),
 * avec une résistance interne. Charge le réseau mécanique de Create via son impact de contrainte.
 */
public class DynamoBlockEntity extends KineticBlockEntity implements ElectricalNode {
    public static final float FULL_SPEED = 64f;

    private double voltage, current;
    private double overVoltageTime;

    public DynamoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public double nominalVoltage() {
        return getBlockState().getBlock() instanceof DynamoBlock d ? d.nominalVoltage : 50;
    }

    private double internalResistance() { return nominalVoltage() > 100 ? 2.0 : 0.5; }

    private double speedRatio() { return Math.min(1.0, Math.abs(getSpeed()) / FULL_SPEED); }

    // ---------- ElectricalNode ----------
    @Override public BlockPos nodePos() { return worldPosition; }
    @Override public boolean isNodeRemoved() { return isRemoved(); }
    @Override public boolean connects(Direction side) { return side != getBlockState().getValue(DynamoBlock.FACING); }
    @Override public double sourceVoltage() { return nominalVoltage() * speedRatio(); }
    @Override public double conductance() { return speedRatio() > 0.01 ? 1.0 / internalResistance() : 0; }
    @Override public boolean canSink() { return false; }

    @Override
    public void onSolved(double v, double i, double total, double dt, NetworkManager mgr) {
        voltage = v;
        current = i;
        if (v > nominalVoltage() * 1.5) {
            overVoltageTime += dt;
            if (overVoltageTime > 1.0) {
                overVoltageTime = -1e9;
                mgr.post(() -> {
                    if (level == null || isRemoved()) return;
                    level.destroyBlock(worldPosition, false);
                    level.explode(null, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                            1.5f, Level.ExplosionInteraction.NONE);
                });
            }
        } else if (overVoltageTime > 0) {
            overVoltageTime = Math.max(0, overVoltageTime - dt);
        }
    }

    public double getVoltage() { return voltage; }
    public double getCurrent() { return current; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).add(worldPosition);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).remove(worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel sl) NetworkManager.get(sl).remove(worldPosition);
    }

    // ---------- Lunettes d'ingénieur ----------
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("goggles.electricity.dynamo")).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("goggles.electricity.output",
                String.format("%.0f", sourceVoltage()), (int) nominalVoltage())).withStyle(ChatFormatting.AQUA));
        return true;
    }
}
