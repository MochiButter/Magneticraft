package io.github.magneticraft.worldgen;

import io.github.magneticraft.Magneticraft;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.registries.ForgeRegistries;

public class MGCBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_ORE_COBALT = createKey("add_ore_cobalt");
    public static final ResourceKey<BiomeModifier> ADD_ORE_PYRITE = createKey("add_ore_pyrite");
    public static final ResourceKey<BiomeModifier> ADD_ORE_LEAD = createKey("add_ore_lead");
    public static final ResourceKey<BiomeModifier> ADD_ORE_TUNGSTEN = createKey("add_ore_tungsten");

    public static final ResourceKey<BiomeModifier> ADD_ORE_LIMESTONE_UPPER = createKey("add_ore_limestone_upper");
    public static final ResourceKey<BiomeModifier> ADD_ORE_LIMESTONE_LOWER = createKey("add_ore_limestone_lower");

    public static void bootstrap(BootstapContext<BiomeModifier> context) {
        HolderGetter<Biome> biomeHolderGetter = context.lookup(Registries.BIOME);
        HolderSet<Biome> overworld = biomeHolderGetter.getOrThrow(BiomeTags.IS_OVERWORLD);

        HolderGetter<PlacedFeature> placedFeatureHolderGetter = context.lookup(Registries.PLACED_FEATURE);
        HolderSet<PlacedFeature> oreCobalt = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_COBALT));
        HolderSet<PlacedFeature> orePyrite = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_PYRITE));
        HolderSet<PlacedFeature> oreLead = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_LEAD));
        HolderSet<PlacedFeature> oreTungsten = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_TUNGSTEN));

        HolderSet<PlacedFeature> oreLimestoneUpper = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_LIMESTONE_UPPER));
        HolderSet<PlacedFeature> oreLimestoneLower = HolderSet.direct(placedFeatureHolderGetter.getOrThrow(MGCPlacedFeatures.ORE_LIMESTONE_LOWER));

        context.register(ADD_ORE_COBALT, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, oreCobalt, GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_ORE_PYRITE, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, orePyrite, GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_ORE_LEAD, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, oreLead, GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_ORE_TUNGSTEN, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, oreTungsten, GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_ORE_LIMESTONE_UPPER, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, oreLimestoneUpper, GenerationStep.Decoration.UNDERGROUND_ORES));
        context.register(ADD_ORE_LIMESTONE_LOWER, new ForgeBiomeModifiers.AddFeaturesBiomeModifier(overworld, oreLimestoneLower, GenerationStep.Decoration.UNDERGROUND_ORES));
    }

    private static ResourceKey<BiomeModifier> createKey(String name) {
        return ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, name));
    }
}
