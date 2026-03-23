package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.datagen.providers.util.FurnaceMultiRecipeBuilder;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.register.MGCItems;
import io.github.magneticraft.util.MGCResource;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class MGCRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public MGCRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    private void packUnpack(Consumer<FinishedRecipe> consumer, ItemLike unpacked, ItemLike packed) {
        ResourceLocation packing = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getConversionRecipeName(packed, unpacked));
        ResourceLocation unpacking = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getConversionRecipeName(unpacked, packed));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, packed)
                .pattern("AAA")
                .pattern("AAA")
                .pattern("AAA")
                .define('A', unpacked)
                .unlockedBy(getHasName(unpacked), has(unpacked))
                .save(consumer, packing);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, unpacked, 9)
                .requires(packed)
                .unlockedBy(getHasName(unpacked), has(unpacked))
                .save(consumer, unpacking);
    }

    private void brickRecipe(Consumer<FinishedRecipe> consumer, ItemLike in, ItemLike brick) {
        ResourceLocation recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(brick));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, brick)
                .pattern("AA")
                .pattern("AA")
                .define('A', in)
                .unlockedBy(getHasName(in), has(in))
                .save(consumer, recipeLoc);
    }

    private void smeltIngot(Consumer<FinishedRecipe> consumer, ItemLike in, ItemLike out, int count, float xp) {
        ResourceLocation smeltRecipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getItemName(in) + "_to_" + getSmeltingRecipeName(out));
        ResourceLocation blastRecipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getItemName(in) + "_to_" + getBlastingRecipeName(out));
        FurnaceMultiRecipeBuilder.smelting(Ingredient.of(in), out, count, xp, 200)
                .unlockedBy(getHasName(in), has(in)).save(consumer, smeltRecipeLoc);
        FurnaceMultiRecipeBuilder.blasting(Ingredient.of(in), out, count, xp, 100)
                .unlockedBy(getHasName(in), has(in)).save(consumer, blastRecipeLoc);
    }

    private void smeltVanilla(Consumer<FinishedRecipe> consumer, MGCResource resource, Item ingot) {
        smeltIngot(consumer, MGCItems.DUSTS.get(resource).get(), ingot, 1, 0.1f);
        smeltIngot(consumer, MGCItems.ROCKY_CHUNKS.get(resource).get(), ingot, 1, 0.3f);
        smeltIngot(consumer, MGCItems.CHUNKS.get(resource).get(), ingot, 2, 0.3f);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        for (MGCResource resource : MGCResource.values()) {
            if (resource.hasIngot() && resource.hasOre()) {
                packUnpack(consumer, MGCItems.INGOTS.get(resource).get(), MGCBlocks.STORAGE_BLOCKS.get(resource).get());
                smeltIngot(consumer, MGCBlocks.ORES.get(resource).get(), MGCItems.INGOTS.get(resource).get(), 1, 0.7f);
            }
            if (resource.hasIngot() && resource.hasNugget()) {
                packUnpack(consumer, MGCItems.NUGGETS.get(resource).get(), MGCItems.INGOTS.get(resource).get());
            }
            if (resource.hasIngot() && resource.hasChunk()) {
                smeltIngot(consumer, MGCItems.ROCKY_CHUNKS.get(resource).get(), MGCItems.INGOTS.get(resource).get(), 1, 0.3f);
                smeltIngot(consumer, MGCItems.CHUNKS.get(resource).get(), MGCItems.INGOTS.get(resource).get(), 2, 0.3f);
            }
            if (resource.hasIngot() && resource != MGCResource.PYRITE) {
                smeltIngot(consumer, MGCItems.DUSTS.get(resource).get(), MGCItems.INGOTS.get(resource).get(), 1, 0.1f);
            }
        }

        smeltVanilla(consumer, MGCResource.COPPER, Items.COPPER_INGOT);
        smeltVanilla(consumer, MGCResource.IRON, Items.IRON_INGOT);
        smeltVanilla(consumer, MGCResource.GOLD, Items.GOLD_INGOT);
        packUnpack(consumer, MGCItems.NUGGETS.get(MGCResource.COPPER).get(), Items.COPPER_INGOT);
        packUnpack(consumer, MGCItems.SULFUR.get(), MGCBlocks.STORAGE_BLOCKS.get(MGCResource.PYRITE).get());

        ResourceLocation recipeLoc;

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getSmeltingRecipeName(MGCBlocks.BURNT_LIMESTONE.get()));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(MGCBlocks.BURNT_LIMESTONE.get()), RecipeCategory.BUILDING_BLOCKS,
                MGCBlocks.LIMESTONE.get(), 0.1F, 200)
                .unlockedBy(getHasName(MGCBlocks.LIMESTONE.get()), has(MGCBlocks.LIMESTONE.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getSmeltingRecipeName(MGCBlocks.BURNT_LIMESTONE_COBBLE.get()));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(MGCBlocks.BURNT_LIMESTONE_COBBLE.get()), RecipeCategory.BUILDING_BLOCKS,
                        MGCBlocks.LIMESTONE_COBBLE.get(), 0.1F, 200)
                .unlockedBy(getHasName(MGCBlocks.LIMESTONE_COBBLE.get()), has(MGCBlocks.LIMESTONE_COBBLE.get()))
                .save(consumer, recipeLoc);

        brickRecipe(consumer, MGCBlocks.LIMESTONE.get(), MGCBlocks.LIMESTONE_BRICKS.get());
        brickRecipe(consumer, MGCBlocks.BURNT_LIMESTONE.get(), MGCBlocks.BURNT_LIMESTONE_BRICKS.get());

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCBlocks.LIMESTONE_TILES.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCBlocks.LIMESTONE_TILES.get())
                .pattern("LB")
                .pattern("BL")
                .define('L', MGCBlocks.LIMESTONE.get())
                .define('B', MGCBlocks.BURNT_LIMESTONE.get())
                .unlockedBy(getHasName(MGCBlocks.BURNT_LIMESTONE.get()), has(MGCBlocks.BURNT_LIMESTONE.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCBlocks.INVERTED_LIMESTONE_TILES.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCBlocks.INVERTED_LIMESTONE_TILES.get())
                .pattern("BL")
                .pattern("LB")
                .define('L', MGCBlocks.LIMESTONE.get())
                .define('B', MGCBlocks.BURNT_LIMESTONE.get())
                .unlockedBy(getHasName(MGCBlocks.BURNT_LIMESTONE.get()), has(MGCBlocks.BURNT_LIMESTONE.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.ALTERNATOR.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.ALTERNATOR.get())
                .pattern("LL ")
                .pattern("MRI")
                .pattern("LL ")
                .define('L', MGCItems.INGOTS.get(MGCResource.LEAD).get())
                .define('M', MGCItems.MAGNET.get())
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy(getHasName(MGCItems.MAGNET.get()), has(MGCItems.MAGNET.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.MOTOR.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.MOTOR.get())
                .pattern("LL ")
                .pattern("WRI")
                .pattern("LL ")
                .define('L', MGCItems.INGOTS.get(MGCResource.LEAD).get())
                .define('W', MGCItems.FINE_COPPER_WIRE.get())
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy(getHasName(MGCItems.FINE_COPPER_WIRE.get()), has(MGCItems.FINE_COPPER_WIRE.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.FINE_COPPER_WIRE.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.FINE_COPPER_WIRE.get())
                .pattern("CCC")
                .pattern("CIC")
                .pattern("CCC")
                .define('C', Items.COPPER_INGOT)
                .define('I', MGCItems.PLATES.get(MGCResource.IRON).get())
                .unlockedBy(getHasName(MGCItems.PLATES.get(MGCResource.IRON).get()), has(MGCItems.PLATES.get(MGCResource.IRON).get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.MAGNET.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.MAGNET.get())
                .pattern("LRL")
                .pattern("RIR")
                .pattern("LRL")
                .define('L', Items.LAPIS_LAZULI)
                .define('R', Items.REDSTONE)
                .define('I', Items.IRON_INGOT)
                .unlockedBy(getHasName(Items.REDSTONE), has(Items.REDSTONE))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.IRON_MESH.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.IRON_MESH.get())
                .pattern("SSS")
                .pattern("SIS")
                .pattern("SSS")
                .define('S', Items.STRING)
                .define('I', MGCItems.PLATES.get(MGCResource.IRON).get())
                .unlockedBy(getHasName(MGCItems.PLATES.get(MGCResource.IRON).get()), has(MGCItems.PLATES.get(MGCResource.IRON).get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCItems.FABRIC_MESH.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCItems.FABRIC_MESH.get())
                .pattern("SSS")
                .pattern("SSS")
                .pattern("SSS")
                .define('S', Items.STRING)
                .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                .save(consumer, recipeLoc);
    }
}
