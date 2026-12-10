package io.github.magneticraft.item.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.magneticraft.block.entity.SluiceBoxBlockEntity;
import io.github.magneticraft.item.SluiceBoxItem;
import io.github.magneticraft.register.MGCBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class SluiceBoxItemRenderer extends BlockEntityWithoutLevelRenderer {
    public SluiceBoxItemRenderer() {
        super(null, null);
    }

    @Override
    public void renderByItem(ItemStack pStack, ItemDisplayContext pDisplayContext, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        if (pStack.getItem() instanceof SluiceBoxItem) {
            SluiceBoxBlockEntity blockEntity = new SluiceBoxBlockEntity(BlockPos.ZERO, MGCBlocks.SLUICE_BOX.get().defaultBlockState());
            BlockEntityRenderDispatcher blockEntityRenderDispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
            blockEntityRenderDispatcher.renderItem(blockEntity, pPoseStack, pBuffer, pPackedLight, pPackedOverlay);
        }
    }
}
