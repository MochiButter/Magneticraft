package io.github.magneticraft.event;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.entity.CrushingTableBlockEntityRenderer;
import io.github.magneticraft.register.MGCBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Magneticraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void registerBER(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MGCBlockEntities.CRUSHING_TABLE_BE.get(), CrushingTableBlockEntityRenderer::new);

    }
}
