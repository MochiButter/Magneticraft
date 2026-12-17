package io.github.magneticraft.worldgen;

import io.github.magneticraft.Magneticraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;
import java.util.function.BiFunction;

public class MGCPlacedFeatures {
    public static final ResourceKey<PlacedFeature> ORE_COBALT = createKey("ore_cobalt");
    public static final ResourceKey<PlacedFeature> ORE_PYRITE = createKey("ore_pyrite");
    public static final ResourceKey<PlacedFeature> ORE_LEAD = createKey("ore_lead");
    public static final ResourceKey<PlacedFeature> ORE_TUNGSTEN = createKey("ore_tungsten");

    public static final ResourceKey<PlacedFeature> ORE_LIMESTONE_UPPER = createKey("ore_limestone_upper");
    public static final ResourceKey<PlacedFeature> ORE_LIMESTONE_LOWER = createKey("ore_limestone_lower");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> featureHolderGetter = context.lookup(Registries.CONFIGURED_FEATURE);
        Holder<ConfiguredFeature<?, ?>> oreCobalt = featureHolderGetter.getOrThrow(MGCConfiguredFeatures.ORE_COBALT);
        Holder<ConfiguredFeature<?, ?>> orePyrite = featureHolderGetter.getOrThrow(MGCConfiguredFeatures.ORE_PYRITE);
        Holder<ConfiguredFeature<?, ?>> oreLead = featureHolderGetter.getOrThrow(MGCConfiguredFeatures.ORE_LEAD);
        Holder<ConfiguredFeature<?, ?>> oreTungsten = featureHolderGetter.getOrThrow(MGCConfiguredFeatures.ORE_TUNGSTEN);

        Holder<ConfiguredFeature<?, ?>> oreLimestone = featureHolderGetter.getOrThrow(MGCConfiguredFeatures.ORE_LIMESTONE);

        context.register(ORE_COBALT, new PlacedFeature(oreCobalt, basicOre(CountPlacement.of(4), HeightRangePlacement::triangle, -80, 48)));
        context.register(ORE_PYRITE, new PlacedFeature(orePyrite, basicOre(CountPlacement.of(10), HeightRangePlacement::triangle, -16, 192)));
        context.register(ORE_LEAD, new PlacedFeature(oreLead, basicOre(CountPlacement.of(30), HeightRangePlacement::triangle, -64, 192)));
        context.register(ORE_TUNGSTEN, new PlacedFeature(oreTungsten, basicOre(CountPlacement.of(8), HeightRangePlacement::triangle, -32, 70)));

        context.register(ORE_LIMESTONE_UPPER, new PlacedFeature(oreLimestone, basicOre(RarityFilter.onAverageOnceEvery(18), HeightRangePlacement::uniform, 64, 128)));
        context.register(ORE_LIMESTONE_LOWER, new PlacedFeature(oreLimestone, basicOre(CountPlacement.of(6), HeightRangePlacement::uniform, 0, 60)));
    }

    private static List<PlacementModifier> basicOre(PlacementModifier placement, BiFunction<VerticalAnchor, VerticalAnchor, HeightRangePlacement> heightRangeFunction, int minHeight, int maxHeight) {
        return List.of(
                placement,
                InSquarePlacement.spread(),
                heightRangeFunction.apply(VerticalAnchor.absolute(minHeight), VerticalAnchor.absolute(maxHeight)),
                BiomeFilter.biome()
        );
    }

    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name));
    }
}
