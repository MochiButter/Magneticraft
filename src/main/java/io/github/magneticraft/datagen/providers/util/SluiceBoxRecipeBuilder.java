package io.github.magneticraft.datagen.providers.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.magneticraft.register.MGCRecipes;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class SluiceBoxRecipeBuilder implements RecipeBuilder {
    private final Ingredient ingredient;
    private final NonNullList<ImmutablePair<ItemStack, Float>> results = NonNullList.create();
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    public SluiceBoxRecipeBuilder(Ingredient ingredient, ItemStack result, float chance) {
        this.ingredient = ingredient;
        this.results.add(ImmutablePair.of(result, chance));
    }

    public static SluiceBoxRecipeBuilder sluiceBox(Ingredient ingredient, ItemLike result) {
        return new SluiceBoxRecipeBuilder(ingredient, new ItemStack(result), 1.0F);
    }

    public static SluiceBoxRecipeBuilder sluiceBox(Ingredient ingredient, ItemLike result, float chance) {
        return new SluiceBoxRecipeBuilder(ingredient, new ItemStack(result), chance);
    }

    public static SluiceBoxRecipeBuilder sluiceBox(Ingredient ingredient, ItemStack result, float chance) {
        return new SluiceBoxRecipeBuilder(ingredient, result, chance);
    }

    public SluiceBoxRecipeBuilder additionalResult(Item result, float chance) {
        this.results.add(ImmutablePair.of(new ItemStack(result), chance));
        return this;
    }

    public SluiceBoxRecipeBuilder additionalResult(ItemStack stack, float chance) {
        this.results.add(ImmutablePair.of(stack, chance));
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
        return this.results.get(0).left.getItem();
    }

    @Override
    public void save(Consumer<FinishedRecipe> pFinishedRecipeConsumer, ResourceLocation pRecipeId) {
        this.advancement.parent(ROOT_RECIPE_ADVANCEMENT).addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(pRecipeId)).rewards(AdvancementRewards.Builder.recipe(pRecipeId)).requirements(RequirementsStrategy.OR);
        pFinishedRecipeConsumer.accept(new SluiceBoxRecipeBuilder.Result(pRecipeId, this.ingredient, this.results, this.advancement, pRecipeId.withPrefix("recipes/sluice_box")));
    }

    static class Result implements FinishedRecipe {
        private final ResourceLocation id;
        private final Ingredient ingredient;
        private final NonNullList<ImmutablePair<ItemStack, Float>> results;
        private final Advancement.Builder advancement;
        private final ResourceLocation advancementId;

        Result(ResourceLocation id, Ingredient ingredient, NonNullList<ImmutablePair<ItemStack, Float>> results, Advancement.Builder advancement, ResourceLocation advancementId) {
            this.id = id;
            this.ingredient = ingredient;
            this.results = results;
            this.advancement = advancement;
            this.advancementId = advancementId;
        }

        @Override
        public void serializeRecipeData(JsonObject pJson) {
            pJson.add("ingredient", this.ingredient.toJson());

            JsonArray resultsJson = new JsonArray();
            for (ImmutablePair<ItemStack, Float> resultPair : results) {
                JsonObject optionalItemJson = new JsonObject();
                optionalItemJson.addProperty("chance", resultPair.right);

                JsonObject optionalResultJson = new JsonObject();
                optionalResultJson.addProperty("item", ForgeRegistries.ITEMS.getKey(resultPair.left.getItem()).toString());
                if (resultPair.left.getCount() > 1) {
                    optionalResultJson.addProperty("count", resultPair.left.getCount());
                }
                optionalItemJson.add("result", optionalResultJson);

                resultsJson.add(optionalItemJson);
            }
            pJson.add("results", resultsJson);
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
