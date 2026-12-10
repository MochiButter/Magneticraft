package io.github.magneticraft.compat;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.recipe.SluiceBoxRecipe;
import io.github.magneticraft.register.MGCBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SluiceBoxCategory implements IRecipeCategory<SluiceBoxRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID, "sluice_box");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(Magneticraft.MODID,
            "textures/gui/jei/sluice_box.png");

    public static final RecipeType<SluiceBoxRecipe> SLUICE_BOX_RECIPE_TYPE =
            new RecipeType<>(UID, SluiceBoxRecipe.class);

    private final IDrawable background;
    private final IDrawable icon;

    private final int IMAGE_HEIGHT = 64;
    private final int IMAGE_WIDTH = 64;
    private final int HEIGHT = IMAGE_HEIGHT + 10;
    private final int WIDTH = IMAGE_WIDTH + 50;
    private final int IMAGE_OFF_X = (WIDTH - IMAGE_WIDTH) / 2;
    private final int IMAGE_OFF_Y = (HEIGHT - IMAGE_HEIGHT) / 2;

    public SluiceBoxCategory (IGuiHelper helper) {
        this.background = helper.drawableBuilder(TEXTURE, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT)
                .setTextureSize(IMAGE_WIDTH, IMAGE_HEIGHT)
                .build();
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(MGCBlocks.SLUICE_BOX.get()));
    }

    @Override
    public RecipeType<SluiceBoxRecipe> getRecipeType() {
        return SLUICE_BOX_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.magneticraft.sluice_box");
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
    public void draw(SluiceBoxRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics, IMAGE_OFF_X, IMAGE_OFF_Y);
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SluiceBoxRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, IMAGE_OFF_X + 17, IMAGE_OFF_Y + 8)
                .addIngredients(recipe.getIngredients().get(0));

        List<ImmutablePair<ItemStack, Float>> optionalResults = recipe.getOptionalResults();
        int outputCount = optionalResults.size() + 1;
        int resultsWidth = (outputCount * 18 + (outputCount - 1) * 1) / 2;
        int x = WIDTH / 2 - resultsWidth;
        int y = 50;
        builder.addSlot(RecipeIngredientRole.OUTPUT, x, y).addItemStack(recipe.getResultItem(null)).addRichTooltipCallback(tooltipCallback(1.0F));
        x += 18 + 1;

        for (ImmutablePair<ItemStack, Float> optional : optionalResults) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, y).addItemStack(optional.left).addRichTooltipCallback(tooltipCallback(optional.right));
            x += 18 + 1;
        }
    }

    public static IRecipeSlotRichTooltipCallback tooltipCallback(float chance) {
        return (recipeSlotView, tooltip) -> {
            tooltip.add(FormattedText.of("%.2f%%".formatted(chance * 100), Style.EMPTY.withItalic(true).withColor(ChatFormatting.DARK_PURPLE)));
        };
    }
}
