package com.electricity.block;

import com.electricity.sim.ElectricalNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class CableBlock extends Block implements EntityBlock, SimpleWaterloggedBlock, CableTier.Holder {
    public static final Map<Direction, BooleanProperty> PROPS = PipeBlock.PROPERTY_BY_DIRECTION;
    /** 0 = froid, 3 = très chaud (fumée). Mis à jour seulement quand le palier change. */
    public static final IntegerProperty HEAT = IntegerProperty.create("heat", 0, 3);

    public final CableTier tier;

    @Override public CableTier tier() { return tier; }
    private final VoxelShape[] shapes = new VoxelShape[64];

    public CableBlock(CableTier tier, Properties props) {
        super(props);
        this.tier = tier;
        BlockState def = stateDefinition.any().setValue(HEAT, 0).setValue(BlockStateProperties.WATERLOGGED, false);
        for (BooleanProperty p : PROPS.values()) def = def.setValue(p, false);
        registerDefaultState(def);
        double a = 8 - tier.radius, b = 8 + tier.radius;
        VoxelShape core = Block.box(a, a, a, b, b, b);
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape s = core;
            for (Direction d : Direction.values()) {
                if ((mask & (1 << d.ordinal())) == 0) continue;
                s = Shapes.or(s, switch (d) {
                    case DOWN -> Block.box(a, 0, a, b, a, b);
                    case UP -> Block.box(a, b, a, b, 16, b);
                    case NORTH -> Block.box(a, a, 0, b, b, a);
                    case SOUTH -> Block.box(a, a, b, b, b, 16);
                    case WEST -> Block.box(0, a, a, a, b, b);
                    case EAST -> Block.box(b, a, a, 16, b, b);
                });
            }
            shapes[mask] = s;
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        PROPS.values().forEach(b::add);
        b.add(HEAT, BlockStateProperties.WATERLOGGED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        int mask = 0;
        for (Direction d : Direction.values()) if (state.getValue(PROPS.get(d))) mask |= 1 << d.ordinal();
        return shapes[mask];
    }

    public static boolean canConnectTo(BlockGetter level, BlockPos pos, Direction dir) {
        BlockEntity be = level.getBlockEntity(pos.relative(dir));
        return be instanceof ElectricalNode n && n.connects(dir.getOpposite());
    }

    private BlockState withConnections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.values()) state = state.setValue(PROPS.get(d), canConnectTo(level, pos, d));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean water = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
        return withConnections(defaultBlockState(), ctx.getLevel(), ctx.getClickedPos())
                .setValue(BlockStateProperties.WATERLOGGED, water);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return state.setValue(PROPS.get(dir), canConnectTo(level, pos, dir));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        // Le bloc entité n'existe qu'après la pose : on recalcule les connexions des voisins.
        if (!old.is(this)) level.updateNeighborsAt(pos, this);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        int heat = state.getValue(HEAT);
        if (heat > 0 && r.nextInt(4 - heat + 1) == 0) {
            level.addParticle(heat >= 3 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                    pos.getX() + 0.3 + r.nextDouble() * 0.4, pos.getY() + 0.6, pos.getZ() + 0.3 + r.nextDouble() * 0.4, 0, 0.02, 0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CableBlockEntity(pos, state);
    }
}
