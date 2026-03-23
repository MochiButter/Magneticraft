package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.datagen.providers.loot.MGCBlockLootProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;

public class MGCLootTableProvider {
    public static LootTableProvider create(PackOutput output) {
        return new LootTableProvider(output, Set.of(), List.of(
                new LootTableProvider.SubProviderEntry(MGCBlockLootProvider::new, LootContextParamSets.BLOCK)
        ));
    }
}
