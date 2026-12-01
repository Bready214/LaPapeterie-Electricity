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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Câble fin, plaqué contre une face (sol, mur ou plafond). Il se raccorde dans le plan de
 * cette face et au bloc sur lequel il est posé (ex. : une machine). Pas de collision.
 */
public class ThinCableBlock extends Block implements EntityBlock, SimpleWaterloggedBlock, CableTier.Holder {
    /** Direction du support (le bloc contre lequel le câble est posé). */
    public static final DirectionProperty SUPPORT = DirectionProperty.create("support", Direction.values());
    public static final Map<Direction, BooleanProperty> PROPS = PipeBlock.PROPERTY_BY_DIRECTION;

    public final CableTier tier;
    private final Map<BlockState, VoxelShape> shapes = new ConcurrentHashMap<>();

    public ThinCableBlock(CableTier tier, Properties props) {
        super(props);
        this.tier = tier;
        BlockState def = stateDefinition.any().setValue(SUPPORT, Direction.DOWN).setValue(CableBlock.HEAT, 0)
                .setValue(BlockStateProperties.WATERLOGGED, false);
        for (BooleanProperty p : PROPS.values()) def = def.setValue(p, false);
        registerDefaultState(def);
    }

    @Override public CableTier tier() { return tier; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        PROPS.values().forEach(b::add);
        b.add(SUPPORT, CableBlock.HEAT, BlockStateProperties.WATERLOGGED);
    }

    /** Côtés électriquement actifs : tout sauf la face opposée au support. */
    public static boolean acceptsSide(BlockState state, Direction side) {
        return side != state.getValue(SUPPORT).getOpposite();
    }

    private static double[] coreBox(Direction support, double r) {
        double a = 8 - r, b = 8 + r, h = Math.max(1, 2 * r);
        return switch (support) {
            case DOWN -> new double[]{a, 0, a, b, h, b};
            case UP -> new double[]{a, 16 - h, a, b, 16, b};
            case NORTH -> new double[]{a, a, 0, b, b, h};
            case SOUTH -> new double[]{a, a, 16 - h, b, b, 16};
            case WEST -> new double[]{0, a, a, h, b, b};
            case EAST -> new double[]{16 - h, a, a, 16, b, b};
        };
    }

    private static VoxelShape box(double[] c) { return Block.box(c[0], c[1], c[2], c[3], c[4], c[5]); }

    /** Boîte du bras vers {@code d} (prolongement du noyau jusqu'au bord du bloc). */
    static double[] armBox(double[] core, Direction d) {
        double[] c = core.clone();
        switch (d) {
            case DOWN -> { c[1] = 0; c[4] = core[1]; }
            case UP -> { c[1] = core[4]; c[4] = 16; }
            case NORTH -> { c[2] = 0; c[5] = core[2]; }
            case SOUTH -> { c[2] = core[5]; c[5] = 16; }
            case WEST -> { c[0] = 0; c[3] = core[0]; }
            case EAST -> { c[0] = core[3]; c[3] = 16; }
        }
        return c;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return shapes.computeIfAbsent(state, s -> {
            Direction sup = s.getValue(SUPPORT);
            // un peu plus épais que le visuel pour viser facilement
            double[] core = coreBox(sup, Math.max(2, tier.radius + 1));
            VoxelShape shape = box(core);
            for (Direction d : Direction.values()) {
                if (d.getAxis() != sup.getAxis() && s.getValue(PROPS.get(d))) shape = Shapes.or(shape, box(armBox(core, d)));
            }
            return shape;
        });
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    private static boolean connectsTo(BlockGetter level, BlockPos pos, BlockState state, Direction dir) {
        Direction sup = state.getValue(SUPPORT);
        if (dir.getAxis() == sup.getAxis()) return false; // le support n'a pas besoin de bras visible
        return CableBlock.canConnectTo(level, pos, dir);
    }

    private BlockState withConnections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction d : Direction.values()) state = state.setValue(PROPS.get(d), connectsTo(level, pos, state, d));
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        boolean water = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
        BlockState s = defaultBlockState().setValue(SUPPORT, ctx.getClickedFace().getOpposite())
                .setValue(BlockStateProperties.WATERLOGGED, water);
        return withConnections(s, ctx.getLevel(), ctx.getClickedPos());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return state.setValue(PROPS.get(dir), connectsTo(level, pos, state, dir));
    }

    @Override
    public BlockState rotate(BlockState s, Rotation r) { return s.setValue(SUPPORT, r.rotate(s.getValue(SUPPORT))); }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        int heat = state.getValue(CableBlock.HEAT);
        if (heat > 0 && r.nextInt(4 - heat + 1) == 0) {
            level.addParticle(heat >= 3 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0.02, 0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CableBlockEntity(pos, state);
    }

    /** Utilisé par {@link CableBlock#canConnectTo} : un câble fin n'accepte pas sa face arrière. */
    public static boolean isNode(BlockEntity be, Direction side) {
        return be instanceof ElectricalNode n && n.connects(side);
    }
}
