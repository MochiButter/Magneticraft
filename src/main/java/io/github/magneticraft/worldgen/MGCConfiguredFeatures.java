package io.github.magneticraft.worldgen;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;

public class MGCConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_COBALT = createKey("ore_cobalt");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LEAD = createKey("ore_lead");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_PYRITE = createKey("ore_pyrite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_TUNGSTEN = createKey("ore_tungsten");

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_LIMESTONE = createKey("ore_limestone");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        context.register(ORE_COBALT, new ConfiguredFeature<>(Feature.ORE, oreReplaceConfig(MGCResource.COBALT, 7, 0.0F)));
        context.register(ORE_PYRITE, new ConfiguredFeature<>(Feature.ORE, oreReplaceConfig(MGCResource.PYRITE, 9, 0.0F)));
        context.register(ORE_LEAD, new ConfiguredFeature<>(Feature.ORE, oreReplaceConfig(MGCResource.LEAD, 8, 0.0F)));
        context.register(ORE_TUNGSTEN, new ConfiguredFeature<>(Feature.ORE, oreReplaceConfig(MGCResource.TUNGSTEN, 8, 0.0F)));

        context.register(ORE_LIMESTONE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.BASE_STONE_OVERWORLD), MGCBlocks.LIMESTONE.get().defaultBlockState())
        ), 64)));
    }

    private static OreConfiguration oreReplaceConfig(MGCResource resource, int size, float airDiscardChance) {
        return new OreConfiguration(List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES), MGCBlocks.ORES.get(resource).get().defaultBlockState()),
                /* TODO add deepslate variants to ore blocks */
                OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES), MGCBlocks.ORES.get(resource).get().defaultBlockState())
        ), size, airDiscardChance);
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> createKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name));
    }
}
