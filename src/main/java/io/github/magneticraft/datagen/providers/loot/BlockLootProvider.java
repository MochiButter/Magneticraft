package io.github.magneticraft.datagen.providers.loot;

import io.github.magneticraft.block.SluiceBoxBlock;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;

public class BlockLootProvider extends BlockLootSubProvider {
    public BlockLootProvider() {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags());
    }

    @Override
    protected void generate() {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasOre()) {
                this.dropSelf(MGCBlocks.STORAGE_BLOCKS.get(resource).get());
                this.dropSelf(MGCBlocks.ORES.get(resource).get());
            }
        }
        this.dropSelf(MGCBlocks.LIMESTONE.get());
        this.dropSelf(MGCBlocks.BURNT_LIMESTONE.get());
        this.dropSelf(MGCBlocks.LIMESTONE_COBBLE.get());
        this.dropSelf(MGCBlocks.BURNT_LIMESTONE_COBBLE.get());
        this.dropSelf(MGCBlocks.LIMESTONE_BRICKS.get());
        this.dropSelf(MGCBlocks.BURNT_LIMESTONE_BRICKS.get());
        this.dropSelf(MGCBlocks.LIMESTONE_TILES.get());
        this.dropSelf(MGCBlocks.INVERTED_LIMESTONE_TILES.get());
        this.dropSelf(MGCBlocks.CRUSHING_TABLE.get());
        this.dropSelf(MGCBlocks.CRUSHING_TABLE.get());
        this.add(MGCBlocks.SLUICE_BOX.get(),
                createSinglePropConditionTable(MGCBlocks.SLUICE_BOX.get(), SluiceBoxBlock.HALF, DoubleBlockHalf.UPPER));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return MGCBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
