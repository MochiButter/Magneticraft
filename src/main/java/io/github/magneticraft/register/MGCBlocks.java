package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.block.CrushingTableBlock;
//import io.github.magneticraft.block.SluiceBlock;
import io.github.magneticraft.block.SluiceBoxBlock;
import io.github.magneticraft.item.SluiceBoxItem;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public class MGCBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Magneticraft.MODID);

    public static final RegistryObject<Block> LIMESTONE = registerBlock("limestone",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY)));
    public static final RegistryObject<Block> BURNT_LIMESTONE = registerBlock("burnt_limestone",
            () -> new Block(BlockBehaviour.Properties.copy(Blocks.STONE).mapColor(MapColor.TERRACOTTA_CYAN)));
    public static final RegistryObject<Block> LIMESTONE_COBBLE = registerBlock("limestone_cobblestone",
            () -> new Block(BlockBehaviour.Properties.copy(LIMESTONE.get())));
    public static final RegistryObject<Block> BURNT_LIMESTONE_COBBLE = registerBlock("burnt_limestone_cobblestone",
            () -> new Block(BlockBehaviour.Properties.copy(BURNT_LIMESTONE.get())));
    public static final RegistryObject<Block> LIMESTONE_BRICKS = registerBlock("limestone_bricks",
            () -> new Block(BlockBehaviour.Properties.copy(LIMESTONE.get())));
    public static final RegistryObject<Block> BURNT_LIMESTONE_BRICKS = registerBlock("burnt_limestone_bricks",
            () -> new Block(BlockBehaviour.Properties.copy(BURNT_LIMESTONE.get())));
    public static final RegistryObject<Block> LIMESTONE_TILES = registerBlock("limestone_tiles",
            () -> new Block(BlockBehaviour.Properties.copy(LIMESTONE.get())));
    public static final RegistryObject<Block> INVERTED_LIMESTONE_TILES = registerBlock("inverted_limestone_tiles",
            () -> new Block(BlockBehaviour.Properties.copy(LIMESTONE.get())));

    public static final RegistryObject<Block> CRUSHING_TABLE = registerBlock("crushing_table",
            () -> new CrushingTableBlock(BlockBehaviour.Properties.copy(Blocks.STONECUTTER).noOcclusion()));

    public static final RegistryObject<Block> SLUICE_BOX = BLOCKS.register("sluice_box",
        () -> new SluiceBoxBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion()));

    public static final Map<MGCResource, RegistryObject<Block>> STORAGE_BLOCKS = new EnumMap<>(MGCResource.class);
    public static final Map<MGCResource, RegistryObject<Block>> ORES = new EnumMap<>(MGCResource.class);

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        MGCItems.ITEMS.register(name, () -> new BlockItem(toReturn.get(), new Item.Properties()));
        return toReturn;
    }

    static {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasOre()) {
                String name;
                name = resource.getName();
                STORAGE_BLOCKS.put(resource, registerBlock("storage_" + name,
                        () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK))));
                ORES.put(resource, registerBlock("ore_" + name,
                        () -> new Block(BlockBehaviour.Properties.copy(Blocks.IRON_ORE))));
            }
        }

        // the sluice box requires a custom item class for setting the BlockEntityWithoutLevelRenderer
        MGCItems.ITEMS.register("sluice_box", () -> new SluiceBoxItem(SLUICE_BOX.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
