package io.github.magneticraft.event;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.entity.CrushingTableBlockEntityRenderer;
import io.github.magneticraft.block.entity.client.SluiceBoxRenderer;
import io.github.magneticraft.register.MGCBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Magneticraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MGCBlockEntities.CRUSHING_TABLE_BE.get(), CrushingTableBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(MGCBlockEntities.SLUICE_BLOCK_BE.get(), SluiceBoxRenderer::new);
    }

    @SubscribeEvent
    public static void registerRenderLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SluiceBoxRenderer.GRAVEL_LAYER, SluiceBoxRenderer::createGravelLayer);
        event.registerLayerDefinition(SluiceBoxRenderer.WATER_LAYER, SluiceBoxRenderer::createWaterLayer);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(SluiceBoxRenderer.MODEL_UPPER);
        event.register(SluiceBoxRenderer.MODEL_LOWER);
    }
}
