package io.github.magneticraft.block;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.entity.SluiceBoxBlockEntity;
import io.github.magneticraft.register.MGCBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class SluiceBoxBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    protected static final VoxelShape BASE_SLAB  = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);
    protected static final VoxelShape BASE_BOX   = Shapes.or(BASE_SLAB, Block.box(1.0D,  2.0D, 1.0D,  15.0D, 15.0D, 15.0D));
    protected static final VoxelShape BASE_NORTH = Shapes.or(BASE_BOX,  Block.box(1.0D,  2.0D, 0.0D,  15.0D, 7.0D,  1.0D));
    protected static final VoxelShape BASE_SOUTH = Shapes.or(BASE_BOX,  Block.box(1.0D,  2.0D, 15.0D, 15.0D, 7.0D,  16.0D));
    protected static final VoxelShape BASE_EAST  = Shapes.or(BASE_BOX,  Block.box(15.0D, 2.0D, 1.0D,  16.0D, 7.0D,  15.0D));
    protected static final VoxelShape BASE_WEST  = Shapes.or(BASE_BOX,  Block.box(0.0D,  2.0D, 1.0D,  1.0D,  7.0D,  15.0D));

    protected static final VoxelShape TROUGH_SLAB_NORTH = Block.box(0.0D, 0.0D, 2.0D, 16.0D, 2.0D, 16.0D);
    protected static final VoxelShape TROUGH_SLAB_SOUTH = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 14.0D);
    protected static final VoxelShape TROUGH_SLAB_EAST  = Block.box(0.0D, 0.0D, 0.0D, 14.0D, 2.0D, 16.0D);
    protected static final VoxelShape TROUGH_SLAB_WEST  = Block.box(2.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D);

    protected static final VoxelShape TROUGH_WALL_NORTH_R = Block.box(1.0D,  3.0D, 3.0D, 2.0D,  7.0D, 16.0D);
    protected static final VoxelShape TROUGH_WALL_NORTH_L = Block.box(14.0D, 3.0D, 3.0D, 15.0D, 7.0D, 16.0D);
    protected static final VoxelShape TROUGH_WALL_SOUTH_R = Block.box(1.0D,  3.0D, 0.0D, 2.0D,  7.0D, 13.0D);
    protected static final VoxelShape TROUGH_WALL_SOUTH_L = Block.box(14.0D, 3.0D, 0.0D, 15.0D, 7.0D, 13.0D);
    protected static final VoxelShape TROUGH_WALL_EAST_R  = Block.box(0.0D,  3.0D, 1.0D, 13.0D, 7.0D, 2.0D);
    protected static final VoxelShape TROUGH_WALL_EAST_L  = Block.box(0.0D,  3.0D, 14.0D,13.0D, 7.0D, 15.0D);
    protected static final VoxelShape TROUGH_WALL_WEST_R  = Block.box(3.0D,  3.0D, 1.0D, 16.0D, 7.0D, 2.0D);
    protected static final VoxelShape TROUGH_WALL_WEST_L  = Block.box(3.0D,  3.0D, 14.0D,16.0D, 7.0D, 15.0D);

    protected static final VoxelShape TROUGH_NORTH = Shapes.or(TROUGH_SLAB_NORTH, TROUGH_WALL_NORTH_R, TROUGH_WALL_NORTH_L, Block.box(1.0D, 2.0D, 3.0D, 15.0D, 3.0D, 16.0D));
    protected static final VoxelShape TROUGH_SOUTH = Shapes.or(TROUGH_SLAB_SOUTH, TROUGH_WALL_SOUTH_R, TROUGH_WALL_SOUTH_L, Block.box(1.0D, 2.0D, 0.0D, 15.0D, 3.0D, 13.0D));
    protected static final VoxelShape TROUGH_EAST  = Shapes.or(TROUGH_SLAB_EAST,  TROUGH_WALL_EAST_R,  TROUGH_WALL_EAST_L,  Block.box(0.0D, 2.0D, 1.0D, 13.0D, 3.0D, 15.0D));
    protected static final VoxelShape TROUGH_WEST  = Shapes.or(TROUGH_SLAB_WEST,  TROUGH_WALL_WEST_R,  TROUGH_WALL_WEST_L,  Block.box(3.0D, 2.0D, 1.0D, 16.0D, 3.0D, 15.0D));

    public SluiceBoxBlock(BlockBehaviour.Properties pProperties) {
        super(pProperties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    public InteractionResult use(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHit) {
        BlockPos entityPos = pPos;
        if (pState.getValue(HALF) == DoubleBlockHalf.UPPER) {
            entityPos = pPos.relative(pState.getValue(FACING).getOpposite());
        }
        BlockEntity blockEntity = pLevel.getBlockEntity(entityPos);
        if (blockEntity instanceof SluiceBoxBlockEntity sluiceBoxBlockEntity) {
            return sluiceBoxBlockEntity.onUse(pState, pLevel, entityPos, pPlayer, pHand);
        }
        return InteractionResult.PASS;
    }

    private static Direction getNeighbourDirection(DoubleBlockHalf pPart, Direction pDirection) {
        return pPart == DoubleBlockHalf.LOWER ? pDirection : pDirection.getOpposite();
    }

    public BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos) {
        if (pFacing == getNeighbourDirection(pState.getValue(HALF), pState.getValue(FACING))) {
            return pFacingState.is(this) && pFacingState.getValue(HALF) != pState.getValue(HALF) ? pState : Blocks.AIR.defaultBlockState();
        } else {
            return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
        }
    }

    public void playerWillDestroy(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer) {
        if (!pLevel.isClientSide && pPlayer.isCreative()) {
            DoubleBlockHalf half = pState.getValue(HALF);
            if (half == DoubleBlockHalf.LOWER) {
                BlockPos blockpos = pPos.relative(getNeighbourDirection(half, pState.getValue(FACING)));
                BlockState blockstate = pLevel.getBlockState(blockpos);
                if (blockstate.is(this) && blockstate.getValue(HALF) == DoubleBlockHalf.UPPER) {
                    pLevel.setBlock(blockpos, Blocks.AIR.defaultBlockState(), 35);
                    pLevel.levelEvent(pPlayer, 2001, blockpos, Block.getId(blockstate));
                }
            }
        }
        super.playerWillDestroy(pLevel, pPos, pState, pPlayer);
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston) {
        if (pState.getBlock() != pNewState.getBlock()) {
            if (pLevel.getBlockEntity(pPos) instanceof SluiceBoxBlockEntity sluiceBoxBlockEntity) {
                sluiceBoxBlockEntity.dropContents();
                pLevel.updateNeighbourForOutputSignal(pPos, this);
            }
            super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
        }
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        Direction direction = pContext.getHorizontalDirection();
        BlockPos blockpos = pContext.getClickedPos();
        BlockPos blockpos1 = blockpos.relative(direction);
        Level level = pContext.getLevel();
        return level.getBlockState(blockpos1).canBeReplaced(pContext) && level.getWorldBorder().isWithinBounds(blockpos1) ? this.defaultBlockState().setValue(FACING, direction) : null;
    }

    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        Direction direction = pState.getValue(FACING);
        DoubleBlockHalf half = pState.getValue(HALF);

        if (half == DoubleBlockHalf.LOWER) {
            return switch (direction) {
                case SOUTH -> BASE_SOUTH;
                case EAST -> BASE_EAST;
                case WEST -> BASE_WEST;
                default -> BASE_NORTH;
            };
        } else {
            return switch (direction) {
                case SOUTH -> TROUGH_SOUTH;
                case EAST -> TROUGH_EAST;
                case WEST -> TROUGH_WEST;
                default -> TROUGH_NORTH;
            };
        }
    }

    public static Direction getConnectedDirection(BlockState pState) {
        Direction direction = pState.getValue(FACING);
        return pState.getValue(HALF) == DoubleBlockHalf.UPPER ? direction.getOpposite() : direction;
    }

    public static DoubleBlockCombiner.BlockType getBlockType(BlockState pState) {
        DoubleBlockHalf half = pState.getValue(HALF);
        return half == DoubleBlockHalf.UPPER ? DoubleBlockCombiner.BlockType.FIRST : DoubleBlockCombiner.BlockType.SECOND;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, HALF);
    }

    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return (pState.getValue(HALF) == DoubleBlockHalf.LOWER) ? new SluiceBoxBlockEntity(pPos, pState) : null;
    }

    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
        super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
        if (!pLevel.isClientSide) {
            BlockPos blockpos = pPos.relative(pState.getValue(FACING));
            pLevel.setBlock(blockpos, pState.setValue(HALF, DoubleBlockHalf.UPPER), 3);
            pLevel.blockUpdated(pPos, Blocks.AIR);
            pState.updateNeighbourShapes(pLevel, pPos, 3);
        }
    }

    @Nullable
    protected static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> pServerType, BlockEntityType<E> pClientType, BlockEntityTicker<? super E> pTicker) {
        return pClientType == pServerType ? (BlockEntityTicker<A>)pTicker : null;
    }

    @Override
    public @org.jetbrains.annotations.Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType) {
        return createTickerHelper(pBlockEntityType, MGCBlockEntities.SLUICE_BLOCK_BE.get(), SluiceBoxBlockEntity::tick);
    }

    @Override
    public long getSeed(BlockState pState, BlockPos pPos) {
        BlockPos blockpos = pPos.relative(pState.getValue(FACING), pState.getValue(HALF) == DoubleBlockHalf.LOWER ? 0 : 1);
        return Mth.getSeed(blockpos.getX(), pPos.getY(), blockpos.getZ());
    }
}