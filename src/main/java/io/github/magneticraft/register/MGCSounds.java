package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MGCSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Magneticraft.MODID);

    public static final RegistryObject<SoundEvent> CRUSHING_FINAL = registerSoundEvents("crushing_final");
    public static final RegistryObject<SoundEvent> CRUSHING_HIT = registerSoundEvents("crushing_hit");
    public static final RegistryObject<SoundEvent> WATER_FLOW = registerSoundEvents("water_flow");
    public static final RegistryObject<SoundEvent> WATER_FLOW_END = registerSoundEvents("water_flow_end");

    private static RegistryObject<SoundEvent> registerSoundEvents(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
