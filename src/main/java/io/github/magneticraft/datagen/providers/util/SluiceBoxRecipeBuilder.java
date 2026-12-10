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
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class SluiceBoxRecipeBuilder implements RecipeBuilder {
    private final Ingredient ingredient;
    private final Item result;
    private final List<ImmutablePair<Item, Float>> optionalResults = Lists.newArrayList();
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    public SluiceBoxRecipeBuilder(Ingredient ingredient, ItemLike result) {
        this.ingredient = ingredient;
        this.result = result.asItem();
    }

    public static SluiceBoxRecipeBuilder sluiceBox(Ingredient ingredient, ItemLike result) {
        return new SluiceBoxRecipeBuilder(ingredient, result);
    }

    public SluiceBoxRecipeBuilder addOptional(Item stack, float chance) {
        this.optionalResults.add(ImmutablePair.of(stack, chance));
        return this;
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
        pFinishedRecipeConsumer.accept(new SluiceBoxRecipeBuilder.Result(pRecipeId, this.ingredient, this.result, this.optionalResults, this.advancement, pRecipeId.withPrefix("recipes/sluice_box")));
    }

    static class Result implements FinishedRecipe {
        private final ResourceLocation id;
        private final Ingredient ingredient;
        private final Item result;
        private final List<ImmutablePair<Item, Float>> optionalResults;
        private final Advancement.Builder advancement;
        private final ResourceLocation advancementId;

        Result(ResourceLocation id, Ingredient ingredient, Item result, List<ImmutablePair<Item, Float>> optionalResults, Advancement.Builder advancement, ResourceLocation advancementId) {
            this.id = id;
            this.ingredient = ingredient;
            this.result = result;
            this.optionalResults = optionalResults;
            this.advancement = advancement;
            this.advancementId = advancementId;
        }

        @Override
        public void serializeRecipeData(JsonObject pJson) {
            pJson.add("ingredient", this.ingredient.toJson());

            JsonObject resultJson = new JsonObject();
            resultJson.addProperty("item", ForgeRegistries.ITEMS.getKey(this.result).toString());
            pJson.add("result", resultJson);

            JsonArray optionalResultsJson = new JsonArray();
            for (ImmutablePair<Item, Float> optionalItem : optionalResults) {
                JsonObject optionalItemJson = new JsonObject();

                JsonObject optionalResultJson = new JsonObject();
                optionalResultJson.addProperty("item", ForgeRegistries.ITEMS.getKey(optionalItem.left).toString());
                optionalItemJson.add("result", optionalResultJson);

                optionalItemJson.addProperty("chance", optionalItem.right);
                optionalResultsJson.add(optionalItemJson);
            }
            if (!optionalResultsJson.isEmpty()) {
                pJson.add("optional_results", optionalResultsJson);
            }
        }

        @Override
        public ResourceLocation getId() {
            return this.id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return MGCRecipes.MANUAL_SLUICING.get();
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
