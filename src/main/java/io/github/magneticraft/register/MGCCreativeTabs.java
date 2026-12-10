package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;

public class MGCCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Magneticraft.MODID);

    public static final RegistryObject<CreativeModeTab> MGC_TAB = CREATIVE_MODE_TABS.register(
            "magneticraft_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(MGCItems.MAGNET.get()))
                    .title(Component.translatable("creativetab.magneticraft_tab"))
                    .displayItems(MGCCreativeTabs::addItems)
                    .build()
    );

    private static void iterResourceItems(CreativeModeTab.Output out, Map<MGCResource, RegistryObject<Item>> map) {
        for (RegistryObject<Item> item : map.values()) {
            out.accept(item.get());
        }
    }

    private static void iterResourceBlocks(CreativeModeTab.Output out, Map<MGCResource, RegistryObject<Block>> map) {
        for (RegistryObject<Block> block : map.values()) {
            out.accept(block.get());
        }
    }

    private static void addItems(CreativeModeTab.ItemDisplayParameters param, CreativeModeTab.Output out) {
        iterResourceItems(out, MGCItems.INGOTS);
        iterResourceItems(out, MGCItems.PLATES);
        iterResourceItems(out, MGCItems.HEAVY_PLATES);
        iterResourceItems(out, MGCItems.NUGGETS);
        iterResourceItems(out, MGCItems.CHUNKS);
        iterResourceItems(out, MGCItems.DUSTS);
        iterResourceItems(out, MGCItems.ROCKY_CHUNKS);

        out.accept(MGCItems.STONE_HAMMER.get());
        out.accept(MGCItems.IRON_HAMMER.get());
        out.accept(MGCItems.STEEL_HAMMER.get());

        out.accept(MGCItems.SULFUR.get());
        out.accept(MGCItems.ALTERNATOR.get());
        out.accept(MGCItems.MOTOR.get());
        out.accept(MGCItems.FINE_COPPER_WIRE.get());
        out.accept(MGCItems.MAGNET.get());
        out.accept(MGCItems.IRON_MESH.get());
        out.accept(MGCItems.FABRIC_MESH.get());

        out.accept(MGCBlocks.LIMESTONE.get());
        out.accept(MGCBlocks.LIMESTONE_BRICKS.get());
        out.accept(MGCBlocks.LIMESTONE_COBBLE.get());
        out.accept(MGCBlocks.BURNT_LIMESTONE.get());
        out.accept(MGCBlocks.BURNT_LIMESTONE_BRICKS.get());
        out.accept(MGCBlocks.BURNT_LIMESTONE_COBBLE.get());
        out.accept(MGCBlocks.LIMESTONE_TILES.get());
        out.accept(MGCBlocks.INVERTED_LIMESTONE_TILES.get());

        out.accept(MGCBlocks.CRUSHING_TABLE.get());
        out.accept(MGCBlocks.SLUICE_BOX.get());

        iterResourceBlocks(out, MGCBlocks.STORAGE_BLOCKS);
        iterResourceBlocks(out, MGCBlocks.ORES);
    }

    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
