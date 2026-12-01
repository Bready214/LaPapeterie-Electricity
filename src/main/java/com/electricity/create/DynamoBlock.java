package com.electricity.create;

import com.electricity.registry.ModBlockEntities;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Dynamo : convertit la rotation de Create en électricité.
 * L'arbre sort par la face {@code FACING} ; les câbles se branchent sur les autres faces.
 */
public class DynamoBlock extends DirectionalKineticBlock implements IBE<DynamoBlockEntity> {
    public final double nominalVoltage;
    private static final VoxelShape SHAPE = Block.box(1, 1, 1, 15, 15, 15);

    public DynamoBlock(Properties props, double nominalVoltage) {
        super(props);
        this.nominalVoltage = nominalVoltage;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredFacing(context);
        if ((context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) || preferred == null)
            return super.getStateForPlacement(context);
        return defaultBlockState().setValue(FACING, preferred);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return SHAPE; }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) { return state.getValue(FACING).getAxis(); }

    @Override
    public Class<DynamoBlockEntity> getBlockEntityClass() { return DynamoBlockEntity.class; }

    @Override
    public BlockEntityType<? extends DynamoBlockEntity> getBlockEntityType() { return ModBlockEntities.DYNAMO.get(); }
}
