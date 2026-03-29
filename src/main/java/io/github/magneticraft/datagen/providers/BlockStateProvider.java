package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class BlockStateProvider extends net.minecraftforge.client.model.generators.BlockStateProvider {
    public BlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Magneticraft.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasOre()) {
                blockWithItem(MGCBlocks.STORAGE_BLOCKS.get(resource));
                blockWithItem(MGCBlocks.ORES.get(resource));
            }
        }

        blockWithItem(MGCBlocks.LIMESTONE);
        blockWithItem(MGCBlocks.BURNT_LIMESTONE);
        blockWithItem(MGCBlocks.LIMESTONE_COBBLE);
        blockWithItem(MGCBlocks.BURNT_LIMESTONE_COBBLE);
        blockWithItem(MGCBlocks.LIMESTONE_BRICKS);
        blockWithItem(MGCBlocks.BURNT_LIMESTONE_BRICKS);
        blockWithItem(MGCBlocks.LIMESTONE_TILES);
        blockWithItem(MGCBlocks.INVERTED_LIMESTONE_TILES);

        simpleBlockWithItem(MGCBlocks.CRUSHING_TABLE.get(),
                new ModelFile.UncheckedModelFile(modLoc("block/crushing_table")));
    }

    private void blockWithItem(RegistryObject<Block> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }
}
