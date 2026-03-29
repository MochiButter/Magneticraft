package io.github.magneticraft.util;

import io.github.magneticraft.Magneticraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.EnumMap;
import java.util.Map;

public class MGCTags {
    public static class Blocks {
        public static final Map<MGCResource, TagKey<Block>> STORAGE_BLOCKS = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Block>> ORES = new EnumMap<>(MGCResource.class);

        static {
            for (MGCResource resource : MGCResource.values()) {
                String name = resource.getName();
                if (resource.hasOre()) {
                    STORAGE_BLOCKS.put(resource, commonTag("storage_blocks/" + name));
                    ORES.put(resource, commonTag("ores/" + name));
                }
            }
        }

        private static TagKey<Block> tag(String name){
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name));
        }

        private static TagKey<Block> commonTag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }

    public static class Items {
        public static final TagKey<Item> SULFUR = commonTag("gems/sulfur");

        public static final Map<MGCResource, TagKey<Item>> INGOTS = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> PLATES = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> HEAVY_PLATES = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> STORAGE_BLOCKS = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> ORES = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> DUSTS = new EnumMap<>(MGCResource.class);
        public static final Map<MGCResource, TagKey<Item>> NUGGETS = new EnumMap<>(MGCResource.class);

        public static final TagKey<Item> HAMMERS = commonTag("hammer");
        public static final TagKey<Item> HAMMER_STONE = tag("hammer/stone");
        public static final TagKey<Item> HAMMER_IRON = tag("hammer/iron");
        public static final TagKey<Item> HAMMER_STEEL = tag("hammer/steel");

        static {
            for (MGCResource resource : MGCResource.values()) {
                String name = resource.getName();
                if (resource.hasIngot()) {
                    INGOTS.put(resource, commonTag("ingots/" + name));
                }
                if (resource.hasPlate()) {
                    PLATES.put(resource, commonTag("plates/" + name));
                    HEAVY_PLATES.put(resource, commonTag("heavy_plates/" + name));
                }
                if (resource.hasOre()) {
                    STORAGE_BLOCKS.put(resource, commonTag("storage_blocks/" + name));
                    ORES.put(resource, commonTag("ores/" + name));
                }
                if (resource.hasNugget()) {
                    NUGGETS.put(resource, commonTag("nuggets/" + name));
                }
                if (resource != MGCResource.PYRITE) {
                    DUSTS.put(resource, commonTag("dusts/" + name));
                }
            }
        }

        private static TagKey<Item> tag(String name){
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name));
        }

        private static TagKey<Item> commonTag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }
}
