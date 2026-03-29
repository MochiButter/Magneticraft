package io.github.magneticraft.compat;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.recipe.CrushingTableRecipe;
import io.github.magneticraft.register.MGCBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.gui.placement.VerticalAlignment;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CrushingTableCategory implements IRecipeCategory<CrushingTableRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "crushing_table");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID,
            "textures/gui/jei/crushing_table.png");

    public static final RecipeType<CrushingTableRecipe> CRUSHING_TABLE_RECIPE_TYPE =
            new RecipeType<>(UID, CrushingTableRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;

    private final int IMAGE_HEIGHT = 64;
    private final int IMAGE_WIDTH = 64;
    private final int HEIGHT = IMAGE_HEIGHT + 10;
    private final int WIDTH = IMAGE_WIDTH + 50;
    private final int IMAGE_OFF_X = (WIDTH - IMAGE_WIDTH) / 2;
    private final int IMAGE_OFF_Y = (HEIGHT - IMAGE_HEIGHT) / 2;


    public CrushingTableCategory(IGuiHelper helper) {
        this.background = helper.drawableBuilder(TEXTURE, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT)
                .setTextureSize(IMAGE_WIDTH, IMAGE_HEIGHT)
                .build();
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(MGCBlocks.CRUSHING_TABLE.get()));
    }

    @Override
    public RecipeType<CrushingTableRecipe> getRecipeType() {
        return CRUSHING_TABLE_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.magneticraft.crushing_table");
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, CrushingTableRecipe recipe, IFocusGroup focuses) {
        IRecipeCategory.super.createRecipeExtras(builder, recipe, focuses);
        int minLevel = recipe.getMinLevel();
        Component levelText = switch (minLevel){
            case 0 -> Component.translatable("jei.magneticraft.crushinglevel.stone");
            case 1 -> Component.translatable("jei.magneticraft.crushinglevel.iron");
            case 2 -> Component.translatable("jei.magneticraft.crushinglevel.steel");
            default ->  Component.translatable("jei.magneticraft.crushinglevel.any");
        };
        builder.addText(levelText, getWidth(), 10)
                .setPosition(0, 0, getWidth(), getHeight(), HorizontalAlignment.CENTER, VerticalAlignment.BOTTOM)
                .setTextAlignment(HorizontalAlignment.CENTER)
                .setTextAlignment(VerticalAlignment.BOTTOM)
                .setColor(0xFF808080);
    }

    @Override
    public void draw(CrushingTableRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, IMAGE_OFF_X, IMAGE_OFF_Y);
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, CrushingTableRecipe crushingTableRecipe, IFocusGroup iFocusGroup) {
        iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, IMAGE_OFF_X + 24, IMAGE_OFF_Y + 6)
                .addIngredients(crushingTableRecipe.getIngredients().get(0));
        iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.OUTPUT, IMAGE_OFF_X + 24, IMAGE_OFF_Y + 42)
                .addItemStack(crushingTableRecipe.getResultItem(null));
    }
}
