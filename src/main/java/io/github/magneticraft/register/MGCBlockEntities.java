package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.entity.CrushingTableBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MGCBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Magneticraft.MODID);

    public static final RegistryObject<BlockEntityType<CrushingTableBlockEntity>> CRUSHING_TABLE_BE =
            BLOCK_ENTITIES.register("crushing_table_be", () ->
                    BlockEntityType.Builder.of(CrushingTableBlockEntity::new,
                            MGCBlocks.CRUSHING_TABLE.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
