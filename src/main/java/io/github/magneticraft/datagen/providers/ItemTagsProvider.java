package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.register.MGCItems;
import io.github.magneticraft.util.MGCResource;
import io.github.magneticraft.util.MGCTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ItemTagsProvider extends net.minecraft.data.tags.ItemTagsProvider {
    public ItemTagsProvider(PackOutput p_275343_, CompletableFuture<HolderLookup.Provider> p_275729_, CompletableFuture<TagLookup<Block>> p_275322_, @Nullable ExistingFileHelper existingFileHelper) {
        super(p_275343_, p_275729_, p_275322_, Magneticraft.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasIngot()) {
                Item ingot = MGCItems.INGOTS.get(resource).get();
                this.tag(MGCTags.Items.INGOTS.get(resource)).add(ingot);
                this.tag(Tags.Items.INGOTS).add(ingot);
            }
            if (resource.hasPlate()) {
                this.tag(MGCTags.Items.PLATES.get(resource)).add(MGCItems.PLATES.get(resource).get());
                this.tag(MGCTags.Items.HEAVY_PLATES.get(resource)).add(MGCItems.HEAVY_PLATES.get(resource).get());
            }
            if (resource.hasOre()) {
                Item storage = MGCBlocks.STORAGE_BLOCKS.get(resource).get().asItem();
                Item ore = MGCBlocks.ORES.get(resource).get().asItem();
                this.tag(MGCTags.Items.STORAGE_BLOCKS.get(resource)).add(storage);
                this.tag(Tags.Items.STORAGE_BLOCKS).add(storage);
                this.tag(MGCTags.Items.ORES.get(resource)).add(ore);
                this.tag(Tags.Items.ORES).add(ore);
            }
            if (resource.hasNugget()) {
                Item nugget = MGCItems.NUGGETS.get(resource).get();
                this.tag(MGCTags.Items.NUGGETS.get(resource)).add(nugget);
                this.tag(Tags.Items.NUGGETS).add(nugget);
            }
            if (resource != MGCResource.PYRITE) {
                Item dust = MGCItems.DUSTS.get(resource).get();
                this.tag(MGCTags.Items.DUSTS.get(resource)).add(dust);
                this.tag(Tags.Items.DUSTS).add(dust);
            }
        }

        this.tag(MGCTags.Items.SULFUR).add(MGCItems.SULFUR.get());
        this.tag(Tags.Items.GEMS).add(MGCItems.SULFUR.get());

        this.tag(MGCTags.Items.HAMMERS).add(
                MGCItems.STONE_HAMMER.get(), MGCItems.IRON_HAMMER.get(), MGCItems.STEEL_HAMMER.get());
        this.tag(MGCTags.Items.HAMMER_STONE).add(MGCItems.STONE_HAMMER.get());
        this.tag(MGCTags.Items.HAMMER_IRON).add(MGCItems.IRON_HAMMER.get());
        this.tag(MGCTags.Items.HAMMER_STEEL).add(MGCItems.STEEL_HAMMER.get());
    }
}
