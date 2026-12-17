package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.worldgen.MGCBiomeModifiers;
import io.github.magneticraft.worldgen.MGCConfiguredFeatures;
import io.github.magneticraft.worldgen.MGCPlacedFeatures;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class WorldGenProvider extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, MGCConfiguredFeatures::bootstrap)
            .add(Registries.PLACED_FEATURE, MGCPlacedFeatures::bootstrap)
            .add(ForgeRegistries.Keys.BIOME_MODIFIERS, MGCBiomeModifiers::bootstrap);

    public WorldGenProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, BUILDER, Set.of(Magneticraft.MODID));
    }
}
