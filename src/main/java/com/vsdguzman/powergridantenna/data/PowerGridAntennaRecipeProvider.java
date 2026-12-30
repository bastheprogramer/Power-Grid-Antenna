package com.vsdguzman.powergridantenna.data;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.vsdguzman.powergridantenna.Collections.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import java.util.concurrent.CompletableFuture;

import static net.minecraft.data.recipes.ShapedRecipeBuilder.shaped;

public class PowerGridAntennaRecipeProvider extends RecipeProvider {

    public PowerGridAntennaRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {
        shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RADIATOR_BEAM.get())
                .pattern("SGS")
                .pattern("SGS")
                .pattern("SGS")
                .define('S', AllItems.IRON_SHEET)
                .define('G', AllBlocks.METAL_GIRDER.asItem())
                .unlockedBy("has_iron_sheet", has(AllItems.IRON_SHEET))
                .unlockedBy("has_metal_grinder", has(AllBlocks.METAL_GIRDER.asItem()))
                .save(recipeOutput);


    }
}
