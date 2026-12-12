package io.github.magneticraft.datagen.providers;

import io.github.magneticraft.Magneticraft;
import io.github.magneticraft.datagen.providers.util.CrushingTableRecipeBuilder;
import io.github.magneticraft.datagen.providers.util.FurnaceMultiRecipeBuilder;
import io.github.magneticraft.datagen.providers.util.SluiceBoxRecipeBuilder;
import io.github.magneticraft.register.MGCBlocks;
import io.github.magneticraft.register.MGCItems;
import io.github.magneticraft.util.MGCResource;
import io.github.magneticraft.util.MGCTags;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class RecipeProvider extends net.minecraft.data.recipes.RecipeProvider implements IConditionBuilder {
    public RecipeProvider(PackOutput pOutput) {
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

    private void hammerRecipe(Consumer<FinishedRecipe> consumer, ItemLike hammer, ItemLike material) {
        ResourceLocation recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(hammer));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, hammer)
                .pattern("MM ")
                .pattern("MSM")
                .pattern(" S ")
                .define('S', Items.STICK)
                .define('M', material)
                .unlockedBy(getHasName(material), has(material))
                .save(consumer, recipeLoc);
    }

    private void crushingTable(Consumer<FinishedRecipe> consumer, Ingredient in, ItemLike out, int outCount, int minLevel, String suffix) {
        ResourceLocation recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "manual_crushing/" + getItemName(out) + "_from_" + suffix);
        CrushingTableRecipeBuilder.crushingTable(in, out, outCount, minLevel)
                .save(consumer, recipeLoc);
    }

    private void crushingTable(Consumer<FinishedRecipe> consumer, Ingredient in, ItemLike out, int minLevel, String suffix) {
        crushingTable(consumer, in, out, 1, minLevel, suffix);
    }

    private void sluiceChunk(Consumer<FinishedRecipe> consumer, MGCResource input, MGCResource...dusts) {
        ResourceLocation recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "manual_sluicing/" + getItemName(MGCItems.CHUNKS.get(input).get()));
        SluiceBoxRecipeBuilder builder =  SluiceBoxRecipeBuilder.sluiceBox(
                Ingredient.of(MGCItems.ROCKY_CHUNKS.get(input).get()), MGCItems.CHUNKS.get(input).get());
        for (MGCResource resource : dusts) {
            builder = builder.additionalResult(MGCItems.DUSTS.get(resource).get(), 0.15F);
        }
        builder = builder.additionalResult(Items.COBBLESTONE, 0.15F);
        builder.save(consumer, recipeLoc);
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

        crushingTable(consumer, Ingredient.of(MGCTags.Items.ORES.get(MGCResource.LEAD)), MGCItems.ROCKY_CHUNKS.get(MGCResource.LEAD).get(), 0, "ore");
        crushingTable(consumer, Ingredient.of(MGCTags.Items.ORES.get(MGCResource.COBALT)), MGCItems.ROCKY_CHUNKS.get(MGCResource.COBALT).get(), 1, "ore");
        crushingTable(consumer, Ingredient.of(MGCTags.Items.ORES.get(MGCResource.TUNGSTEN)), MGCItems.ROCKY_CHUNKS.get(MGCResource.TUNGSTEN).get(), 1, "ore");

        crushingTable(consumer, Ingredient.of(ItemTags.COPPER_ORES), MGCItems.ROCKY_CHUNKS.get(MGCResource.COPPER).get(), 0, "ore");
        crushingTable(consumer, Ingredient.of(Tags.Items.RAW_MATERIALS_COPPER), MGCItems.ROCKY_CHUNKS.get(MGCResource.COPPER).get(), 0, "raw");
        crushingTable(consumer, Ingredient.of(Tags.Items.ORES_IRON), MGCItems.ROCKY_CHUNKS.get(MGCResource.IRON).get(), 0, "ore");
        crushingTable(consumer, Ingredient.of(Tags.Items.RAW_MATERIALS_IRON), MGCItems.ROCKY_CHUNKS.get(MGCResource.IRON).get(), 0, "raw");
        crushingTable(consumer, Ingredient.of(Tags.Items.ORES_GOLD), MGCItems.ROCKY_CHUNKS.get(MGCResource.GOLD).get(), 1, "ore");
        crushingTable(consumer, Ingredient.of(Tags.Items.RAW_MATERIALS_GOLD), MGCItems.ROCKY_CHUNKS.get(MGCResource.GOLD).get(), 1, "raw");

        crushingTable(consumer, Ingredient.of(MGCTags.Items.ORES.get(MGCResource.PYRITE)), MGCItems.SULFUR.get(), 2, 0, "ore");

        crushingTable(consumer, Ingredient.of(Items.CREEPER_HEAD), Items.GUNPOWDER, 8, 0, "head");
        crushingTable(consumer, Ingredient.of(Items.SKELETON_SKULL), Items.BONE_MEAL, 8, 0, "head");
        crushingTable(consumer, Ingredient.of(Items.ZOMBIE_HEAD), Items.ROTTEN_FLESH, 4, 0, "head");
        crushingTable(consumer, Ingredient.of(Tags.Items.RODS_BLAZE), Items.BLAZE_POWDER, 5, 0, "rod");
        crushingTable(consumer, Ingredient.of(Tags.Items.BONES), Items.BONE_MEAL, 4, 0, "bones");

        crushingTable(consumer, Ingredient.of(Items.STONE), Items.COBBLESTONE, 0, "stone");
        crushingTable(consumer, Ingredient.of(Items.POLISHED_ANDESITE), Items.ANDESITE, 0, "polished");
        crushingTable(consumer, Ingredient.of(Items.POLISHED_DIORITE), Items.DIORITE, 0, "polished");
        crushingTable(consumer, Ingredient.of(Items.POLISHED_GRANITE), Items.GRANITE, 0, "polished");
        crushingTable(consumer, Ingredient.of(Items.STONE_BRICKS), Items.CRACKED_STONE_BRICKS, 0, "bricks");
        crushingTable(consumer, Ingredient.of(Items.MOSSY_STONE_BRICKS), Items.MOSSY_COBBLESTONE, 0, "bricks");
        crushingTable(consumer, Ingredient.of(Items.PRISMARINE_BRICKS), Items.PRISMARINE, 0, "bricks");
        crushingTable(consumer, Ingredient.of(Items.END_STONE_BRICKS), Items.END_STONE, 0, "bricks");
        crushingTable(consumer, Ingredient.of(MGCBlocks.LIMESTONE.get()), MGCBlocks.LIMESTONE_COBBLE.get(), 0, "limestone");
        crushingTable(consumer, Ingredient.of(MGCBlocks.BURNT_LIMESTONE.get()), MGCBlocks.BURNT_LIMESTONE_COBBLE.get(), 0, "burnt_limestone");

        crushingTable(consumer, Ingredient.of(Tags.Items.STORAGE_BLOCKS_COPPER), MGCItems.PLATES.get(MGCResource.COPPER).get(), 5, 1, "block");
        crushingTable(consumer, Ingredient.of(Tags.Items.STORAGE_BLOCKS_IRON), MGCItems.PLATES.get(MGCResource.IRON).get(), 5, 0, "block");
        crushingTable(consumer, Ingredient.of(Tags.Items.STORAGE_BLOCKS_GOLD), MGCItems.PLATES.get(MGCResource.GOLD).get(), 5, 1, "block");
        crushingTable(consumer, Ingredient.of(MGCTags.Items.STORAGE_BLOCKS.get(MGCResource.LEAD)), MGCItems.PLATES.get(MGCResource.LEAD).get(), 5, 0, "block");
        crushingTable(consumer, Ingredient.of(MGCTags.Items.STORAGE_BLOCKS.get(MGCResource.TUNGSTEN)), MGCItems.PLATES.get(MGCResource.TUNGSTEN).get(), 5, 1, "block");
        crushingTable(consumer, Ingredient.of(MGCTags.Items.INGOTS.get(MGCResource.STEEL)), MGCItems.PLATES.get(MGCResource.STEEL).get(), 2, "ingot");

        ResourceLocation recipeLoc;

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getSmeltingRecipeName(MGCBlocks.BURNT_LIMESTONE.get()));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(MGCBlocks.LIMESTONE.get()), RecipeCategory.BUILDING_BLOCKS,
                MGCBlocks.BURNT_LIMESTONE.get(), 0.1F, 200)
                .unlockedBy(getHasName(MGCBlocks.LIMESTONE.get()), has(MGCBlocks.LIMESTONE.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "smelting/" + getSmeltingRecipeName(MGCBlocks.BURNT_LIMESTONE_COBBLE.get()));
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(MGCBlocks.LIMESTONE_COBBLE.get()), RecipeCategory.BUILDING_BLOCKS,
                        MGCBlocks.BURNT_LIMESTONE_COBBLE.get(), 0.1F, 200)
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

        hammerRecipe(consumer, MGCItems.STONE_HAMMER.get(), Items.COBBLESTONE);
        hammerRecipe(consumer, MGCItems.IRON_HAMMER.get(), Items.IRON_INGOT);
        hammerRecipe(consumer, MGCItems.STEEL_HAMMER.get(), MGCItems.INGOTS.get(MGCResource.STEEL).get());

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCBlocks.CRUSHING_TABLE.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCBlocks.CRUSHING_TABLE.get())
                .pattern("SSS")
                .pattern("RPR")
                .pattern("PLP")
                .define('S', Items.SMOOTH_STONE_SLAB)
                .define('R', Tags.Items.RODS_WOODEN)
                .define('P', ItemTags.PLANKS)
                .define('L', ItemTags.LOGS)
                .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "crafting/" + getItemName(MGCBlocks.SLUICE_BOX.get()));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MGCBlocks.SLUICE_BOX.get())
                .pattern("PR ")
                .pattern("MPR")
                .pattern("SSS")
                .define('S', Items.SMOOTH_STONE_SLAB)
                .define('R', Tags.Items.RODS_WOODEN)
                .define('P', ItemTags.PLANKS)
                .define('M', MGCItems.IRON_MESH.get())
                .unlockedBy(getHasName(MGCItems.IRON_MESH.get()), has(MGCItems.IRON_MESH.get()))
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "manual_sluicing/" + getItemName(Items.FLINT));
        SluiceBoxRecipeBuilder.sluiceBox(Ingredient.of(Items.GRAVEL), Items.FLINT)
                .additionalResult(Items.FLINT, 0.15F)
                .save(consumer, recipeLoc);

        recipeLoc = ResourceLocation.fromNamespaceAndPath(
                Magneticraft.MODID, "manual_sluicing/" + getItemName(Items.GOLD_NUGGET));
        SluiceBoxRecipeBuilder builder = SluiceBoxRecipeBuilder.sluiceBox(Ingredient.of(ItemTags.SAND), Items.GOLD_NUGGET.getDefaultInstance(), 0.01F);
        for (int i = 1; i < 9; i ++) {
            builder.additionalResult(Items.GOLD_NUGGET, 1.0F / ( (1 << i) * 100 ) );
        }
        builder.save(consumer, recipeLoc);

        sluiceChunk(consumer, MGCResource.IRON, MGCResource.NICKEL, MGCResource.ALUMINIUM);
        sluiceChunk(consumer, MGCResource.GOLD, MGCResource.COPPER, MGCResource.SILVER);
        sluiceChunk(consumer, MGCResource.COPPER, MGCResource.GOLD, MGCResource.IRON);
        sluiceChunk(consumer, MGCResource.LEAD, MGCResource.SILVER);
        sluiceChunk(consumer, MGCResource.COBALT, MGCResource.MITHRIL, MGCResource.OSMIUM);
        sluiceChunk(consumer, MGCResource.TUNGSTEN, MGCResource.IRON);
        sluiceChunk(consumer, MGCResource.ALUMINIUM, MGCResource.NICKEL, MGCResource.IRON);
        sluiceChunk(consumer, MGCResource.MITHRIL, MGCResource.OSMIUM, MGCResource.ZINC);
        sluiceChunk(consumer, MGCResource.NICKEL, MGCResource.IRON, MGCResource.TIN);
        sluiceChunk(consumer, MGCResource.OSMIUM, MGCResource.NICKEL, MGCResource.MITHRIL);
        sluiceChunk(consumer, MGCResource.SILVER, MGCResource.LEAD);
        sluiceChunk(consumer, MGCResource.TIN, MGCResource.IRON, MGCResource.ALUMINIUM);
        sluiceChunk(consumer, MGCResource.ZINC, MGCResource.NICKEL, MGCResource.TIN);
    }
}
