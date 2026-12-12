package io.github.magneticraft.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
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

public class SluiceBoxRecipe implements Recipe<SimpleContainer> {
    private final Ingredient inputItem;
    private final NonNullList<ImmutablePair<ItemStack, Float>> results;
    private final ResourceLocation id;

    public static final String TYPE_STRING = "sluice_box";

    public SluiceBoxRecipe(Ingredient inputItem, NonNullList<ImmutablePair<ItemStack, Float>> results, ResourceLocation id) {
        this.inputItem = inputItem;
        this.results = results;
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
        return results.get(0).left.copy();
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
        return results.get(0).left.copy();
    }

    public NonNullList<ImmutablePair<ItemStack, Float>> getResults() {
        return results;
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
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "ingredient"), false);

            NonNullList<ImmutablePair<ItemStack, Float>> results = NonNullList.create();
            JsonArray resultsArray = GsonHelper.getAsJsonArray(pSerializedRecipe, "results");
            for (JsonElement resultArrayElement : resultsArray.asList()) {
                JsonObject resultPair = resultArrayElement.getAsJsonObject();
                ItemStack item = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(resultPair, "result"));
                float chance;
                if (resultPair.has("chance")) {
                    chance = GsonHelper.getAsFloat(resultPair, "chance");
                } else {
                    chance = 1.0F;
                }
                results.add(ImmutablePair.of(item, chance));
            }

            return new SluiceBoxRecipe(input, results, pRecipeId);
        }

        @Override
        public @Nullable SluiceBoxRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient input = Ingredient.fromNetwork(pBuffer);

            NonNullList<ImmutablePair<ItemStack, Float>> results = NonNullList.create();
            int resultCount = pBuffer.readInt();
            for (int i = 0; i < resultCount; i ++) {
                ItemStack item = pBuffer.readItem();
                Float chance = pBuffer.readFloat();
                results.add(ImmutablePair.of(item, chance));
            }

            return new SluiceBoxRecipe(input, results, pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, SluiceBoxRecipe pRecipe) {
            pRecipe.inputItem.toNetwork(pBuffer);

            int resultCount = pRecipe.getResults().size();
            pBuffer.writeInt(resultCount);
            for (ImmutablePair<ItemStack, Float> itemChancePair : pRecipe.getResults()) {
                pBuffer.writeItemStack(itemChancePair.left, false);
                pBuffer.writeFloat(itemChancePair.right);
            }
        }
    }
}
