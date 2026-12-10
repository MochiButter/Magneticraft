package io.github.magneticraft.register;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.recipe.CrushingTableRecipe;
import io.github.magneticraft.recipe.SluiceBoxRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class MGCRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Magneticraft.MODID);

    public static final RegistryObject<RecipeSerializer<CrushingTableRecipe>> MANUAL_CRUSHING =
            SERIALIZERS.register("crushing_table", () -> CrushingTableRecipe.Serializer.INSTANCE);
    public static final RegistryObject<RecipeSerializer<SluiceBoxRecipe>> MANUAL_SLUICING =
            SERIALIZERS.register("sluice_box", () -> SluiceBoxRecipe.Serializer.INSTANCE);

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
 }
