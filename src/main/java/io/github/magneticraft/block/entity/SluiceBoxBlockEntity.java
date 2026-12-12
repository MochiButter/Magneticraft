package io.github.magneticraft.block.entity;

import io.github.magneticraft.block.SluiceBoxBlock;
import io.github.magneticraft.recipe.SluiceBoxRecipe;
import io.github.magneticraft.register.MGCBlockEntities;
import io.github.magneticraft.register.MGCSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidActionResult;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SluiceBoxBlockEntity extends BlockEntity {
    private static final FluidStack FLUID_WATER_BUCKET = new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME);

    private static final String PROGRESS_KEY = "Progress";
    private static final String INVENTORY_KEY = "Inventory";

    public static final int SIEVE_DURATION_TICKS = 100;
    public static final int TRIGGER_CHAIN_TICKS = 80;
    public int progress;

    public static final int MAX_STACK_SIZE = 10;
    private final ItemStackHandler inventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (!level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
            super.onContentsChanged(slot);
        }

        // Recipes work on single items. Can process up to 10 crafts per bucket of water
        @Override
        public int getSlotLimit(int slot) {
            return MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return getRecipeOfStack(level, stack).isPresent();
        }
    };

    public SluiceBoxBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(MGCBlockEntities.SLUICE_BLOCK_BE.get(), pPos, pBlockState);
        progress = 0;
    }

    public float getInventoryFullness() {
        return (float) inventory.getStackInSlot(0).getCount() / MAX_STACK_SIZE;
    }

    private static Optional<SluiceBoxRecipe> getRecipeOfStack(Level level, ItemStack stack) {
        SimpleContainer container = new SimpleContainer(1);
        ItemStack stackCopy = stack.copyWithCount(1);
        container.setItem(0, stackCopy);
        return level.getRecipeManager().getRecipeFor(SluiceBoxRecipe.Type.INSTANCE, container, level);
    }

    public void dropContents() {
        SimpleContainer container = new SimpleContainer(1);
        container.setItem(0, inventory.getStackInSlot(0));
        Containers.dropContents(level, worldPosition, container);
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockPos pos = getBlockPos();
        return new AABB(pos.offset(-1, 0, -1), pos.offset(2, 2, 2));
    }

    private static SluiceBoxBlockEntity getChainSluice(Level level, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.getValue(SluiceBoxBlock.FACING);
        BlockPos chainPos = blockPos.relative(direction, 2).below();
        BlockEntity blockEntityAtChainPos = level.getBlockEntity(chainPos);
        return (blockEntityAtChainPos instanceof SluiceBoxBlockEntity chainBlockEntity) ? chainBlockEntity : null;
    }

    private static void playWaterFlowSound(Level level, BlockPos blockPos, BlockState blockState) {
        boolean hasChainableSluice = getChainSluice(level, blockPos, blockState) != null;
        SoundEvent waterSound = hasChainableSluice ? MGCSounds.WATER_FLOW.get() : MGCSounds.WATER_FLOW_END.get();
        level.playSound(null, blockPos, waterSound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    public InteractionResult onUse(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand) {
        if (pLevel.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ItemStack handItem = pPlayer.getItemInHand(pHand);
        if (progress != 0) {
            return InteractionResult.PASS;
        }

        if (handItem.isEmpty()) {
            ItemStack extractedStack = inventory.extractItem(0, MAX_STACK_SIZE, false);
            pPlayer.setItemInHand(pHand, extractedStack);
            return InteractionResult.SUCCESS;
        }

        assert(!Fluids.WATER.isSame(ForgeMod.MILK.get()));

        // Attempt to drain a bucket of water from the item in the player's hand
        ItemStack containerCopy = handItem.copy();
        FluidActionResult fluidActionResult = FluidUtil.getFluidHandler(containerCopy).map(containerFluidHandler -> {
            FluidStack drainResult = containerFluidHandler.drain(FLUID_WATER_BUCKET, IFluidHandler.FluidAction.EXECUTE);
            return drainResult.isFluidEqual(FLUID_WATER_BUCKET) ? new FluidActionResult(containerFluidHandler.getContainer()) : FluidActionResult.FAILURE;
        }).orElse(FluidActionResult.FAILURE);

        if (fluidActionResult.isSuccess()) {
            progress = SIEVE_DURATION_TICKS;
            pLevel.playSound(null, pPos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (!pPlayer.getAbilities().instabuild) {
                pPlayer.setItemInHand(pHand, fluidActionResult.getResult());
            }

            playWaterFlowSound(pLevel, pPos, pState);

            // ensure the client has the most up-to-date data needed for animation
            pLevel.sendBlockUpdated(pPos, pState, pState, Block.UPDATE_CLIENTS);
            return InteractionResult.CONSUME;
        } else {
            ItemStack insertedCopy = inventory.insertItem(0, handItem, false);
            InteractionResult result = insertedCopy == handItem ? InteractionResult.PASS : InteractionResult.CONSUME;
            pPlayer.setItemInHand(pHand, insertedCopy);

            return result;
        }
    }

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, SluiceBoxBlockEntity sluiceBoxBlockEntity) {
        if (sluiceBoxBlockEntity.progress > 0) {
            sluiceBoxBlockEntity.progress --;

            if (level.isClientSide) {
                return;
            }

            if (sluiceBoxBlockEntity.progress == TRIGGER_CHAIN_TICKS) {
                SluiceBoxBlockEntity chainBlockEntity = getChainSluice(level, blockPos, blockState);
                if (chainBlockEntity != null) {
                    chainBlockEntity.progress = SIEVE_DURATION_TICKS;
                    chainBlockEntity.setChanged();
                    BlockState chainBlockState = chainBlockEntity.getBlockState();
                    BlockPos chainBlockPos = chainBlockEntity.getBlockPos();
                    playWaterFlowSound(level, chainBlockPos, chainBlockState);
                    level.sendBlockUpdated(chainBlockPos, chainBlockState, chainBlockState, Block.UPDATE_CLIENTS);
                }
            } else if (sluiceBoxBlockEntity.progress == 0) {
                ItemStack ingredientStack = sluiceBoxBlockEntity.inventory.getStackInSlot(0);
                Optional<SluiceBoxRecipe> recipe = getRecipeOfStack(level, ingredientStack);

                if (recipe.isPresent()) {
                    NonNullList<ImmutablePair<ItemStack, Float>> recipeResults = recipe.get().getResults();

                    RandomSource random = level.getRandom();
                    NonNullList<ItemStack> dropList = NonNullList.create();

                    for (ImmutablePair<ItemStack, Float> recipeResult : recipeResults) {
                        int outputAmount = 0;
                        for (int j = 0; j < ingredientStack.getCount(); j++) {
                            if (random.nextFloat() < recipeResult.right) {
                                outputAmount++;
                            }
                        }
                        if (outputAmount > 0) {
                            dropList.add(recipeResult.left.copyWithCount(outputAmount));
                        }
                    }

                    if (!dropList.isEmpty()) {
                        Direction direction = blockState.getValue(SluiceBoxBlock.FACING);
                        Vec3 dropPos = blockPos.relative(direction, 1).getCenter().add(0.0D, -0.3125D, 0.0D);
                        for (ItemStack dropStack : dropList) {
                            ItemEntity droppedRandomItem = new ItemEntity(level, dropPos.x, dropPos.y, dropPos.z, dropStack, 0.0D, 0.0D, 0.0D);
                            level.addFreshEntity(droppedRandomItem);
                        }
                    }

                    // this will call setChanged
                    sluiceBoxBlockEntity.inventory.setStackInSlot(0, ItemStack.EMPTY);
                }
            }
        }
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        if (pTag.contains(PROGRESS_KEY)) {
            this.progress = pTag.getInt(PROGRESS_KEY);
        }
        if (pTag.contains(INVENTORY_KEY)) {
            inventory.deserializeNBT(pTag.getCompound(INVENTORY_KEY));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        pTag.putInt(PROGRESS_KEY, this.progress);
        pTag.put(INVENTORY_KEY, inventory.serializeNBT());
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
