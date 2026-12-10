package io.github.magneticraft.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.github.magneticraft.Magneticraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SluiceBoxRecipe implements Recipe<SimpleContainer> {
    private final Ingredient inputItem;
    private final ItemStack result;
    private final List<ImmutablePair<ItemStack, Float>> optionalResults;
    private final ResourceLocation id;

    public static final String TYPE_STRING = "sluice_box";

    public SluiceBoxRecipe(Ingredient inputItem, ItemStack result, List<ImmutablePair<ItemStack, Float>> additionalResults, ResourceLocation id) {
        this.inputItem = inputItem;
        this.result = result;
        this.optionalResults = additionalResults;
        this.id = id;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide) {
            return false;
        }
        return inputItem.test(pContainer.getItem(0));
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        ingredients.add(this.inputItem);
        return ingredients;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess pRegistryAccess) {
        return result.copy();
    }

    public List<ImmutablePair<ItemStack, Float>> getOptionalResults() {
        return optionalResults;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    @Override
    public RecipeType<?> getType() {
        return Type.INSTANCE;
    }

    public static class Type implements RecipeType<SluiceBoxRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = TYPE_STRING;
    }

    public static class Serializer implements RecipeSerializer<SluiceBoxRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, TYPE_STRING);

        @Override
        public SluiceBoxRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "result"));
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "ingredient"), false);

            List<ImmutablePair<ItemStack, Float>> optionalResults = new ArrayList<>();
            if (pSerializedRecipe.has("optional_results")) {
                JsonArray optionalResultsJson = GsonHelper.getAsJsonArray(pSerializedRecipe, "optional_results");
                for (int i = 0; i < optionalResultsJson.size(); i ++) {
                    JsonObject itemChancePairJson = optionalResultsJson.get(i).getAsJsonObject();
                    ItemStack item = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(itemChancePairJson, "result"));
                    Float chance = GsonHelper.getAsFloat(itemChancePairJson, "chance");
                    optionalResults.add(new ImmutablePair<>(item, chance));
                }
            }
            return new SluiceBoxRecipe(input, result, optionalResults, pRecipeId);
        }

        @Override
        public @Nullable SluiceBoxRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient input = Ingredient.fromNetwork(pBuffer);
            ItemStack result = pBuffer.readItem();

            List<ImmutablePair<ItemStack, Float>> optionalResults = new ArrayList<>();
            int optionalResultCount = pBuffer.readInt();
            for (int i = 0; i < optionalResultCount; i ++) {
                ItemStack item = pBuffer.readItem();
                Float chance = pBuffer.readFloat();
                optionalResults.add(new ImmutablePair<>(item, chance));
            }
            return new SluiceBoxRecipe(input, result, optionalResults, pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, SluiceBoxRecipe pRecipe) {
            pRecipe.inputItem.toNetwork(pBuffer);
            pBuffer.writeItemStack(pRecipe.getResultItem(null), false);

            int optionalResultCount = pRecipe.optionalResults.size();
            pBuffer.writeInt(optionalResultCount);
            for (ImmutablePair<ItemStack, Float> itemChancePair : pRecipe.optionalResults) {
                pBuffer.writeItemStack(itemChancePair.left, false);
                pBuffer.writeFloat(itemChancePair.right);
            }
        }
    }
}
