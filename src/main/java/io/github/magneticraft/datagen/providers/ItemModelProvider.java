package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.register.MGCItems;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ItemModelProvider extends net.minecraftforge.client.model.generators.ItemModelProvider {
    public ItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Magneticraft.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasIngot()) {
                basicItem(MGCItems.INGOTS.get(resource).get());
            }
            if (resource.hasPlate()) {
                basicItem(MGCItems.PLATES.get(resource).get());
                basicItem(MGCItems.HEAVY_PLATES.get(resource).get());
            }
            if (resource.hasChunk()) {
                basicItem(MGCItems.CHUNKS.get(resource).get());
                basicItem(MGCItems.ROCKY_CHUNKS.get(resource).get());
            }
            if (resource.hasNugget()) {
                basicItem(MGCItems.NUGGETS.get(resource).get());
            }
            if (resource != MGCResource.PYRITE) {
                basicItem(MGCItems.DUSTS.get(resource).get());
            }
        }

        basicItem(MGCItems.MAGNET.get());
        basicItem(MGCItems.SULFUR.get());
        basicItem(MGCItems.FABRIC_MESH.get());
        basicItem(MGCItems.IRON_MESH.get());
        basicItem(MGCItems.FINE_COPPER_WIRE.get());
        basicItem(MGCItems.MOTOR.get());
        basicItem(MGCItems.ALTERNATOR.get());

        basicItem(MGCItems.STONE_HAMMER.get());
        basicItem(MGCItems.IRON_HAMMER.get());
        basicItem(MGCItems.STEEL_HAMMER.get());
    }
}
