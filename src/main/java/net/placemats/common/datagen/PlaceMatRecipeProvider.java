package net.placemats.common.datagen;

import java.util.function.Consumer;

import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.ConditionalRecipe;
import net.minecraftforge.common.crafting.DifferenceIngredient;
import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.common.crafting.conditions.NotCondition;
import net.minecraftforge.common.crafting.conditions.TrueCondition;
import net.minecraftforge.registries.ForgeRegistries;

import net.placemats.PlaceMatMain;
import net.placemats.common.block.PlaceMatBlock;
import net.placemats.common.data.PlaceMatBlocks;
import net.placemats.common.data.PlaceMatItems;
import net.placemats.common.data.PlaceMatTags;
import net.placemats.common.data.RecipeSerializers;
import org.jetbrains.annotations.NotNull;

public class PlaceMatRecipeProvider extends RecipeProvider {
    public PlaceMatRecipeProvider(PackOutput packOutput) {
        super(packOutput);
    }

    @Override
    protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer) {

        Ingredient tfcIronBars = Ingredient.of(ForgeRegistries.ITEMS.getValue(ResourceLocation.fromNamespaceAndPath("tfc", "metal/bars/wrought_iron")));
        TagKey<Item> chests = TagKey.create(ForgeRegistries.Keys.ITEMS, ResourceLocation.fromNamespaceAndPath("forge", "chests"));
        TagKey<Item> axles = TagKey.create(ForgeRegistries.Keys.ITEMS, ResourceLocation.fromNamespaceAndPath("tfc", "axles"));
        TagKey<Item> copperBlocks = TagKey.create(ForgeRegistries.Keys.ITEMS, ResourceLocation.fromNamespaceAndPath("forge", "storage_blocks/copper"));
        TagKey<Item> copperIngots = TagKey.create(ForgeRegistries.Keys.ITEMS, ResourceLocation.fromNamespaceAndPath("forge", "ingots/copper"));

        // Cabinetmaker's Table
        ConditionalRecipe.builder()
                .addCondition(TrueCondition.INSTANCE)
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.CABINETMAKER_TABLE.get())
                        .pattern("III")
                        .pattern("WWW")
                        .pattern("W W")
                        .define('I', Tags.Items.INGOTS_IRON)
                        .define('W', ItemTags.PLANKS)
                        .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.CABINETMAKER_TABLE.getId());

        //Key
        ConditionalRecipe.builder()
                .addCondition(new NotCondition(new ModLoadedCondition("tfc")))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatItems.KEY.get())
                        .pattern("  I")
                        .pattern(" I ")
                        .pattern("B  ")
                        .define('B', copperBlocks)
                        .define('I', copperIngots)
                        .unlockedBy("has_copper", has(copperIngots))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatItems.KEY.getId());

        // Place Mat
        ConditionalRecipe.builder()
                .addCondition(TrueCondition.INSTANCE)
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.PLACE_MAT.get())
                        .pattern("C")
                        .pattern("P")
                        .define('P', Items.HEAVY_WEIGHTED_PRESSURE_PLATE)
                        .define('C', chests)
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.PLACE_MAT.getId());

        // TFC Storage Rack
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.STORAGE_RACK.get(), 2)
                        .pattern("IMI")
                        .pattern("IMI")
                        .define('M', PlaceMatBlocks.PLACE_MAT.get())
                        .define('I', tfcIronBars)
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.STORAGE_RACK.getId());

        // TFC Ornate Shelf
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.ORNATE_SHELF.get())
                        .pattern("IMI")
                        .define('M', PlaceMatBlocks.PLACE_MAT.get())
                        .define('I', tfcIronBars)
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.ORNATE_SHELF.getId());

        // TFC Floating Shelf
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.FLOATING_SHELF.get())
                        .requires(PlaceMatBlocks.ORNATE_SHELF.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.FLOATING_SHELF.getId());

        // TFC Ornate Double Shelf
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.ORNATE_DOUBLE_SHELF.get(), 2)
                        .pattern("M")
                        .pattern("M")
                        .define('M', PlaceMatBlocks.ORNATE_SHELF.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.ORNATE_DOUBLE_SHELF.getId());

        // TFC Basic Coffee Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.COFFEE_TABLE.get())
                        .pattern("AMA")
                        .pattern("A A")
                        .define('M', PlaceMatBlocks.PLACE_MAT.get())
                        .define('A', axles)
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.COFFEE_TABLE.getId());

        // TFC Ornate Coffee Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.COFFEE_TABLE_FLUTED.get())
                        .requires(PlaceMatBlocks.COFFEE_TABLE.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.COFFEE_TABLE_FLUTED.getId());

        // TFC Modern Coffee Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.COFFEE_TABLE_MODERN.get())
                        .requires(PlaceMatBlocks.COFFEE_TABLE_FLUTED.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.COFFEE_TABLE_MODERN.getId());

        // TFC Apron Coffee Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.COFFEE_TABLE_APRON.get())
                        .requires(PlaceMatBlocks.COFFEE_TABLE_MODERN.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.COFFEE_TABLE_APRON.getId());

        // TFC Apron Dining Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PlaceMatBlocks.DINING_TABLE_APRON.get())
                        .pattern("AMA")
                        .pattern("A A")
                        .pattern("A A")
                        .define('M', PlaceMatBlocks.PLACE_MAT.get())
                        .define('A', axles)
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.DINING_TABLE_APRON.getId());

        // TFC Panel Dining Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.DINING_TABLE_PANEL.get())
                        .requires(PlaceMatBlocks.DINING_TABLE_APRON.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.DINING_TABLE_PANEL.getId());

        // TFC Cloth Dining Table
        ConditionalRecipe.builder()
                .addCondition(new ModLoadedCondition("tfc"))
                .addRecipe(consumer1 -> ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlaceMatBlocks.DINING_TABLE_CLOTH.get())
                        .requires(PlaceMatBlocks.DINING_TABLE_PANEL.get())
                        .unlockedBy("has_chest", has(chests))
                        .save(consumer1))
                .generateAdvancement()
                .build(consumer, PlaceMatBlocks.DINING_TABLE_CLOTH.getId());

        SpecialRecipeBuilder.special(RecipeSerializers.CLEAR_DYNAMIC_COLOR.get())
                .save(consumer, "place_mats:clear_dynamic_color");

        SpecialRecipeBuilder.special(RecipeSerializers.COPY_DYNAMIC_COLOR.get())
                .save(consumer, "place_mats:copy_dynamic_color");

        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            if (block instanceof PlaceMatBlock && block.asItem() != Items.AIR) {
                Ingredient input = DifferenceIngredient.of(Ingredient.of(PlaceMatTags.Items.PLACE_MATS), Ingredient.of(block));
                String recipeName = getItemName(block) + "_from_" + PlaceMatTags.Items.PLACE_MATS.location().getPath() + "_stonecutting";

                stonecutter(consumer, input, block, recipeName);
            }
        }
    }

    protected static void stonecutter(Consumer<FinishedRecipe> consumer, Ingredient input, ItemLike output, String recipeName) {
        SingleItemRecipeBuilder.stonecutting(input, RecipeCategory.BUILDING_BLOCKS, output, 1)
                .unlockedBy("has_input", has(output))
                .save(consumer, ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, recipeName));
    }
}
