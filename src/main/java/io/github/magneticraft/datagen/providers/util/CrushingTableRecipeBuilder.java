package io.github.magneticraft.datagen.providers.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.magneticraft.register.MGCRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class CrushingTableRecipeBuilder implements RecipeBuilder {
    private final Ingredient ingredient;
    private final Item result;
    private final int outCount;
    private final int level;
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    public CrushingTableRecipeBuilder(Ingredient ingredient, ItemLike result, int outCount, int level) {
        this.ingredient = ingredient;
        this.result = result.asItem();
        this.outCount = outCount;
        this.level = level;
    }

    public static CrushingTableRecipeBuilder crushingTable(Ingredient ingredient, ItemLike result, int outCount, int level) {
        return new CrushingTableRecipeBuilder(ingredient, result, outCount, level);
    }

    @Override
    public RecipeBuilder unlockedBy(String pCriterionName, CriterionTriggerInstance pCriterionTrigger) {
        this.advancement.addCriterion(pCriterionName, pCriterionTrigger);
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String pGroupName) {
        return this;
    }

    @Override
    public Item getResult() {
        return this.result;
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer, ResourceLocation pRecipeId) {
        this.advancement.parent(ROOT_RECIPE_ADVANCEMENT).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(pRecipeId)).rewards(AdvancementRewards.Builder.recipe(pRecipeId)).requirements(RequirementsStrategy.OR);
        pFinishedRecipeConsumer.accept(new CrushingTableRecipeBuilder.CrushItem(pRecipeId, this.ingredient, this.result, this.outCount, this.level, this.advancement, pRecipeId.withPrefix("recipes/crushing_table")));
    }

    static class CrushItem implements FinishedRecipe {
        private final ResourceLocation id;
        private final Ingredient ingredient;
        private final Item result;
        private final int outCount;
        private final int level;
        private final Advancement.Builder advancement;
        private final ResourceLocation advancementId;

        CrushItem(ResourceLocation id, Ingredient ingredient, Item result, int outCount, int level, Advancement.Builder advancement, ResourceLocation advancementId) {
            this.id = id;
            this.ingredient = ingredient;
            this.result = result;
            this.outCount = outCount;
            this.level = level;
            this.advancement = advancement;
            this.advancementId = advancementId;
        }

        @Override
        public void serializeRecipeData(JsonObject pJson) {
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(this.ingredient.toJson());
            pJson.add("ingredients", jsonArray);
            pJson.addProperty("minimum_level", this.level);
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("item", ForgeRegistries.ITEMS.getKey(this.result).toString());
            if (this.outCount > 1) {
                jsonObject.addProperty("count", this.outCount);
            }
            pJson.add("result", jsonObject);
        }

        @Override
        public ResourceLocation getId() {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return MGCRecipes.MANUAL_CRUSHING.get();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return this.advancement.serializeToJson();
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return this.advancementId;
        }
    }
}
