package io.github.magneticraft.block.entity;

import io.github.magneticraft.recipe.CrushingTableRecipe;
import io.github.magneticraft.register.MGCBlockEntities;
import io.github.magneticraft.register.MGCSounds;
import io.github.magneticraft.util.MGCTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CrushingTableBlockEntity extends BlockEntity {
    private static final String INVENTORY_KEY = "inventory";
    private static final String PROGRESS_KEY = "progress";

    private int progress;
    private static final int SLOT_ACTIVE = 0;
    private static final int SLOT_LAST_CRAFTED = 1;
    private final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (!level.isClientSide) {
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
            }
            super.onContentsChanged(slot);
        }
    };

    public CrushingTableBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(MGCBlockEntities.CRUSHING_TABLE_BE.get(), pPos, pBlockState);
        this.progress = 0;
    }

    private Optional<CrushingTableRecipe> getStackRecipe(ItemStack stack) {
        SimpleContainer container = new SimpleContainer(1);
        container.setItem(0, stack);
        return this.level.getRecipeManager().getRecipeFor(CrushingTableRecipe.Type.INSTANCE, container, level);
    }

    private boolean stackHasValidRecipe(ItemStack stack) {
        return this.getStackRecipe(stack).isPresent();
    }

    private boolean containsValidRecipe() {
        return this.getStackRecipe(inventory.getStackInSlot(SLOT_ACTIVE)).isPresent();
    }

    private ItemStack doesPlayerHaveLastCrafted(Player player) {
        Inventory pInv = player.getInventory();
        ItemStack lastCrafted = this.inventory.getStackInSlot(SLOT_LAST_CRAFTED);
        int slot = Inventory.SLOT_OFFHAND;
        ItemStack offhand = pInv.getItem(slot);
        if (!ItemStack.isSameItemSameTags(offhand, lastCrafted)) {
            slot = pInv.findSlotMatchingItem(lastCrafted);
        }
        return slot != -1 ? pInv.getItem(slot) : ItemStack.EMPTY;
    }

    private boolean canPlayerTakeItem(Player player, ItemStack stack) {
        Inventory pInv = player.getInventory();
        int slot = pInv.getSlotWithRemainingSpace(stack);
        int emptySlot = pInv.getFreeSlot();
        return (slot != -1) || (emptySlot != -1);
    }

    private boolean hammerCanCrush(ItemStack stack, int minLevel) {
        return (stack.is(MGCTags.Items.HAMMER_STEEL) && minLevel <= 2) ||
                (stack.is(MGCTags.Items.HAMMER_IRON) && minLevel <= 1) ||
                (stack.is(MGCTags.Items.HAMMER_STONE) && minLevel == 0);
    }

    private int getHammerDamage(ItemStack stack){
        if (stack.is(MGCTags.Items.HAMMER_STEEL)) {
            return 14;
        } else if (stack.is(MGCTags.Items.HAMMER_IRON)) {
            return 10;
        } else {
            // stone hammers and hammers without a material tag
            return 8;
        }
    }

    private void spawnParticles() {
        BlockPos pos = getBlockPos();
        RandomSource random = this.level.getRandom();
        ItemStack currentStack = inventory.getStackInSlot(SLOT_ACTIVE);
        ItemParticleOption particle = new ItemParticleOption(ParticleTypes.ITEM, currentStack);
        ((ServerLevel) this.level).sendParticles(
                particle,
                pos.getX() + 0.5d, pos.getY() + 0.95d, pos.getZ() + 0.5d,
                3,
                (random.nextDouble() - 0.5d) * 0.15d,
                random.nextDouble() * 0.2d,
                (random.nextDouble() - 0.5d) * 0.15d,
                0.1d);
    }

    public void craftItem(ItemStack stack) {
        ItemStack currentStack = inventory.getStackInSlot(SLOT_ACTIVE);
        Optional<CrushingTableRecipe> recipe = getStackRecipe(currentStack);

        if (recipe.isPresent() && hammerCanCrush(stack, recipe.get().getMinLevel())){
            progress += getHammerDamage(stack);
            spawnParticles();
            if (progress >= 40) {
                inventory.setStackInSlot(SLOT_LAST_CRAFTED, currentStack);
                ItemStack result = recipe.get().getResultItem(null);
                inventory.setStackInSlot(SLOT_ACTIVE, result);
                this.level.playSound(null, getBlockPos(), MGCSounds.CRUSHING_FINAL.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            } else {
                // the change in inventory will call setChanged(), so it's only needed in the else
                setChanged();
                this.level.playSound(null, getBlockPos(), MGCSounds.CRUSHING_HIT.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
    }

    public void onUse(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (inventory.getStackInSlot(SLOT_ACTIVE).isEmpty()) {
            if (stack.is(MGCTags.Items.HAMMERS)) {
                stack = doesPlayerHaveLastCrafted(player);
            }
            if (stackHasValidRecipe(stack)) {
                progress = 0;
                ItemStack insert = stack.split(1);
                inventory.insertItem(SLOT_ACTIVE, insert, false);
            }
        } else {
            if (stack.is(MGCTags.Items.HAMMERS) && containsValidRecipe()) {
                craftItem(stack);
                stack.hurtAndBreak(1, player, (entity) -> entity.broadcastBreakEvent(hand));
            } else {
                ItemStack content = inventory.getStackInSlot(SLOT_ACTIVE);
                if (canPlayerTakeItem(player, content)) {
                    player.addItem(content);
                    inventory.setStackInSlot(SLOT_ACTIVE, ItemStack.EMPTY);
                }
            }
        }
    }

    public ItemStack peekContents() {
        return this.inventory.getStackInSlot(SLOT_ACTIVE);
    }

    public void dropContents() {
        SimpleContainer container = new SimpleContainer(1);
        container.setItem(0, inventory.getStackInSlot(SLOT_ACTIVE));
        Containers.dropContents(this.level, this.worldPosition, container);
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        if (pTag.contains(PROGRESS_KEY)) {
            progress = pTag.getInt(PROGRESS_KEY);
        }
        if (pTag.contains(INVENTORY_KEY)) {
            inventory.deserializeNBT(pTag.getCompound(INVENTORY_KEY));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        pTag.put(INVENTORY_KEY, inventory.serializeNBT());
        pTag.putInt(PROGRESS_KEY, progress);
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
