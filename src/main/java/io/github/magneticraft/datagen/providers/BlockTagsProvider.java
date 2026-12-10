package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.util.MGCResource;
import io.github.magneticraft.util.MGCTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class BlockTagsProvider extends net.minecraftforge.common.data.BlockTagsProvider {
    public BlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Magneticraft.MODID, existingFileHelper);
    }

    private void resourceWithTier(MGCResource resource, TagKey<Block> tier) {
        Block storage = MGCBlocks.STORAGE_BLOCKS.get(resource).get();
        Block ore = MGCBlocks.ORES.get(resource).get();

        this.tag(MGCTags.Blocks.STORAGE_BLOCKS.get(resource)).add(storage);
        this.tag(Tags.Blocks.STORAGE_BLOCKS).add(storage);
        this.tag(MGCTags.Blocks.ORES.get(resource)).add(ore);
        this.tag(Tags.Blocks.ORES).add(ore);

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(storage, ore);
        this.tag(tier).add(storage, ore);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        resourceWithTier(MGCResource.COBALT, BlockTags.NEEDS_IRON_TOOL);
        resourceWithTier(MGCResource.LEAD, BlockTags.NEEDS_STONE_TOOL);
        resourceWithTier(MGCResource.PYRITE, BlockTags.NEEDS_STONE_TOOL);
        resourceWithTier(MGCResource.TUNGSTEN, BlockTags.NEEDS_IRON_TOOL);

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MGCBlocks.CRUSHING_TABLE.get());
        this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(MGCBlocks.SLUICE_BOX.get());
    }
}
