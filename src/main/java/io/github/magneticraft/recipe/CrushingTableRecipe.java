package io.github.magneticraft.recipe;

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
import org.jetbrains.annotations.Nullable;

public class CrushingTableRecipe implements Recipe<SimpleContainer> {
    private final Ingredient inputItem;
    private final ItemStack output;
    private final int minLevel;
    private final ResourceLocation id;

    public static final String TYPE_STRING = "crushing_table";

    public CrushingTableRecipe(Ingredient inputItems, int minLevel, ItemStack output, ResourceLocation id) {
        this.inputItem = inputItems;
        this.minLevel = minLevel;
        this.output = output;
        this.id = id;
    }

    @Override
    public boolean matches(SimpleContainer pContainer, Level pLevel) {
        if (pLevel.isClientSide()) {
            return false;
        }
        return inputItem.test(pContainer.getItem(0));
    }

    @Override
    public ItemStack assemble(SimpleContainer pContainer, RegistryAccess pRegistryAccess) {
        return output.copy();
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
        return output.copy();
    }

    public int getMinLevel() {
        return minLevel;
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

    public static class Type implements RecipeType<CrushingTableRecipe> {
        public static final Type INSTANCE = new Type();
        public static final String ID = TYPE_STRING;
    }

    public static class Serializer implements RecipeSerializer<CrushingTableRecipe> {
        public static final Serializer INSTANCE = new Serializer();
        public static final ResourceLocation ID =
                ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, TYPE_STRING);

        @Override
        public CrushingTableRecipe fromJson(ResourceLocation pRecipeId, JsonObject pSerializedRecipe) {
            ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "result"));
            Ingredient input = Ingredient.fromJson(GsonHelper.getAsJsonObject(pSerializedRecipe, "ingredient"), false);
            int minLevel = GsonHelper.getAsInt(pSerializedRecipe, "minimum_level");
            return new CrushingTableRecipe(input, minLevel, result, pRecipeId);
        }

        @Override
        public @Nullable CrushingTableRecipe fromNetwork(ResourceLocation pRecipeId, FriendlyByteBuf pBuffer) {
            Ingredient input = Ingredient.fromNetwork(pBuffer);
            int minLevel = pBuffer.readInt();
            ItemStack result = pBuffer.readItem();
            return new CrushingTableRecipe(input, minLevel, result, pRecipeId);
        }

        @Override
        public void toNetwork(FriendlyByteBuf pBuffer, CrushingTableRecipe pRecipe) {
            pRecipe.inputItem.toNetwork(pBuffer);
            pBuffer.writeInt(pRecipe.minLevel);
            pBuffer.writeItemStack(pRecipe.getResultItem(null), false);

        }
    }
}
