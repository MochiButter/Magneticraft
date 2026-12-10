package io.github.magneticraft.compat;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.recipe.CrushingTableRecipe;
import io.github.magneticraft.recipe.SluiceBoxRecipe;
import io.github.magneticraft.register.MGCBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CrushingTableCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new SluiceBoxCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(MGCBlocks.CRUSHING_TABLE.get(), CrushingTableCategory.CRUSHING_TABLE_RECIPE_TYPE);
        registration.addRecipeCatalyst(MGCBlocks.SLUICE_BOX.get(), SluiceBoxCategory.SLUICE_BOX_RECIPE_TYPE);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipeManager = Minecraft.getInstance().level.getRecipeManager();
        List<CrushingTableRecipe> crushingRecipes = recipeManager.getAllRecipesFor(CrushingTableRecipe.Type.INSTANCE);
        registration.addRecipes(CrushingTableCategory.CRUSHING_TABLE_RECIPE_TYPE, crushingRecipes);

        List<SluiceBoxRecipe> sluiceRecipes = recipeManager.getAllRecipesFor(SluiceBoxRecipe.Type.INSTANCE);
        registration.addRecipes(SluiceBoxCategory.SLUICE_BOX_RECIPE_TYPE, sluiceRecipes);
    }
}
