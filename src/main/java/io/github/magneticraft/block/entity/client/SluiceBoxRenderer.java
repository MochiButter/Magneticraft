package io.github.magneticraft.block.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.SluiceBoxBlock;
import io.github.magneticraft.block.entity.SluiceBoxBlockEntity;
import io.github.magneticraft.register.MGCBlockEntities;
import io.github.magneticraft.register.MGCBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.client.RenderTypeHelper;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.data.ModelData;

import java.util.Set;

public class SluiceBoxRenderer implements BlockEntityRenderer<SluiceBoxBlockEntity> {
    public static final ModelLayerLocation GRAVEL_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "sluice_box_be"),
            "gravel");
    public static final ModelLayerLocation WATER_LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "sluice_box_be"),
            "water");

    public static final ResourceLocation MODEL_UPPER = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "block/sluice_box_upper");
    public static final ResourceLocation MODEL_LOWER = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "block/sluice_box_lower");
    private final BlockRenderDispatcher blockRenderDispatcher;

    private static final Material SLUICE_TEXTURE = new Material(InventoryMenu.BLOCK_ATLAS, ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "block/machines/sluice_box"));
    private static final Material WATER_TEXTURE = new Material(InventoryMenu.BLOCK_ATLAS, IClientFluidTypeExtensions.of(Fluids.WATER).getFlowingTexture());

    private final ModelPart gravel;
    private final ModelPart waterBottom;
    private final ModelPart waterFall;
    private final ModelPart waterSlide;

    public SluiceBoxRenderer(BlockEntityRendererProvider.Context context) {
        blockRenderDispatcher = context.getBlockRenderDispatcher();

        ModelPart gravelPart = context.bakeLayer(GRAVEL_LAYER);
        this.gravel = gravelPart.getChild("gravel_face");
        ModelPart waterPart = context.bakeLayer(WATER_LAYER);
        this.waterBottom = waterPart.getChild("water_bottom");
        this.waterFall = waterPart.getChild("water_fall");
        this.waterSlide = waterPart.getChild("water_slide");
    }

    public static LayerDefinition createGravelLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("gravel_face", CubeListBuilder.create().texOffs(-8, 16).mirror().addBox(2.0F, 10.0F, 2.0F, 12.0F, 1.0F, 12.0F, Set.of(Direction.UP)), PartPose.ZERO);
        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    public static LayerDefinition createWaterLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("water_bottom", CubeListBuilder.create().texOffs(-27, 0).addBox(0.0F, 0.0F, 0.0F, 12.0F, 1.01F, 27.0F, Set.of(Direction.UP, Direction.NORTH)), PartPose.offset(2.0F, 3.0F, -13.0F));
        partDefinition.addOrReplaceChild("water_fall", CubeListBuilder.create().texOffs(-1, -1).addBox(0.0F, 0.0F, 0.0F, 12.0F, 3.0F, 1.0F, Set.of(Direction.SOUTH)), PartPose.offsetAndRotation(2.0F, 7.0F, 11.0F, Mth.PI, 0.0F, 0.0F));
        partDefinition.addOrReplaceChild("water_slide", CubeListBuilder.create().texOffs(-10, 0).addBox(0.0F, 0.0F, 0.0F, 12.0F, 1.0F, 10.3F, Set.of(Direction.UP)), PartPose.offsetAndRotation(14.0F, 6.2F, 11.0F, -0.3927F, Mth.PI, 0.0F));
        return LayerDefinition.create(meshDefinition, 32, 32);
    }

    private static final float PERCENT_POS_TOP = 14.0F / 16.0F;
    private static final float PERCENT_POS_BOTTOM = 10.0F / 16.0F;
    private static final float DISTANCE_TOP_BOTTOM = PERCENT_POS_TOP - PERCENT_POS_BOTTOM;

    @Override
    public void render(SluiceBoxBlockEntity pBlockEntity, float pPartialTick, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        BakedModel upperModel = Minecraft.getInstance().getModelManager().getModel(MODEL_UPPER);
        BakedModel lowerModel = Minecraft.getInstance().getModelManager().getModel(MODEL_LOWER);

        Level level = pBlockEntity.getLevel();
        if (level != null){
            /* Render static model with combined light */
            BlockState blockstate = pBlockEntity.getBlockState();
            DoubleBlockCombiner.NeighborCombineResult<? extends SluiceBoxBlockEntity> neighborcombineresult =
                    DoubleBlockCombiner.combineWithNeigbour(MGCBlockEntities.SLUICE_BLOCK_BE.get(),
                            SluiceBoxBlock::getBlockType, SluiceBoxBlock::getConnectedDirection, SluiceBoxBlock.FACING,
                            blockstate, level, pBlockEntity.getBlockPos(),
                            (levelAccessor, blockPos) -> false);
            int combinedPackedLight = neighborcombineresult.apply(new BrightnessCombiner<>()).get(pPackedLight);
            Direction direction = blockstate.getValue(SluiceBoxBlock.FACING);

            renderBakedModel(pPoseStack, pBuffer, blockstate, upperModel, direction, combinedPackedLight, pPackedOverlay, true);
            renderBakedModel(pPoseStack, pBuffer, blockstate, lowerModel, direction, combinedPackedLight, pPackedOverlay, false);

            /* Render gravel if the blockentity contains items, gradually lower during crafting */
            float fullness = pBlockEntity.getInventoryFullness();
            if (fullness > 0){
                VertexConsumer vertexConsumer = SLUICE_TEXTURE.buffer(pBuffer, RenderType::entitySolid);
                float curProgress = pBlockEntity.progress == 0 ? 1.0F : (float) pBlockEntity.progress / SluiceBoxBlockEntity.SIEVE_DURATION_TICKS;
                float gravelYLevel = DISTANCE_TOP_BOTTOM * curProgress * fullness;
                pPoseStack.pushPose();
                pPoseStack.translate(0.0F, gravelYLevel, 0.0F);
                this.gravel.render(pPoseStack, vertexConsumer, pPackedLight, pPackedOverlay);
                pPoseStack.popPose();
            }

            /* Render the water during crafting, get the tint from the blockentity */
            if (pBlockEntity.progress > 0) {
                VertexConsumer vertexConsumer = WATER_TEXTURE.buffer(pBuffer, RenderType::entityTranslucentCull);

                FluidState waterState = Fluids.WATER.getFlowing().defaultFluidState();
                int waterTintColor = IClientFluidTypeExtensions.of(waterState).getTintColor(waterState, level, pBlockEntity.getBlockPos());
                float r = (float) (waterTintColor >> 16 & 255) / 255.0F;
                float g = (float) (waterTintColor >> 8  & 255) / 255.0F;
                float b = (float) (waterTintColor       & 255) / 255.0F;
                float a = (float) (waterTintColor >> 24 & 255) / 255.0F;

                pPoseStack.pushPose();
                pPoseStack.translate(0.5F, 0.5F, 0.5F);
                pPoseStack.mulPose(Axis.YP.rotationDegrees(-direction.getOpposite().toYRot()));
                pPoseStack.translate(-0.5F, -0.5F, -0.5F);

                this.waterBottom.render(pPoseStack, vertexConsumer, pPackedLight, pPackedOverlay, r, g, b, a);
                this.waterFall.render  (pPoseStack, vertexConsumer, pPackedLight, pPackedOverlay, r, g, b, a);
                this.waterSlide.render (pPoseStack, vertexConsumer, pPackedLight, pPackedOverlay, r, g, b, a);
                pPoseStack.popPose();
            }
        } else {
            renderBakedModel(pPoseStack, pBuffer, MGCBlocks.SLUICE_BOX.get().defaultBlockState(), upperModel, Direction.NORTH, pPackedLight, pPackedOverlay, true);
            renderBakedModel(pPoseStack, pBuffer, MGCBlocks.SLUICE_BOX.get().defaultBlockState(), lowerModel, Direction.NORTH, pPackedLight, pPackedOverlay, false);
        }
    }

    private void renderBakedModel(PoseStack poseStack, MultiBufferSource multiBufferSource, BlockState blockState, BakedModel model, Direction direction, int packedLight, int packedOverlay, boolean renderUpper) {
        RenderType renderType = RenderTypeHelper.getEntityRenderType(RenderType.cutout(), true);
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(renderType);

        poseStack.pushPose();
        if (renderUpper) {
            poseStack.translate(direction.getStepX(), 0.0F, direction.getStepZ());
        }
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.getOpposite().toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);

        blockRenderDispatcher.getModelRenderer().renderModel(poseStack.last(), vertexConsumer, blockState, model, 1.0F, 1.0F, 1.0F, packedLight, packedOverlay, ModelData.EMPTY, renderType);
        poseStack.popPose();
    }
}
