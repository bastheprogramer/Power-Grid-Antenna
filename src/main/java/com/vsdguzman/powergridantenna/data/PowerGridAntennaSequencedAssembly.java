package com.vsdguzman.powergridantenna.data;

import com.simibubi.create.AllItems;
import com.simibubi.create.api.data.recipe.SequencedAssemblyRecipeGen;
import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.Collections.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import org.patryk3211.powergrid.collections.ModdedBlocks;
import org.patryk3211.powergrid.collections.ModdedItems;

import java.util.concurrent.CompletableFuture;

public class PowerGridAntennaSequencedAssembly extends SequencedAssemblyRecipeGen {
    public PowerGridAntennaSequencedAssembly(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, PowerGridAntenna.MODID);
    }

    GeneratedRecipe ANTENNA_CONTROLLER_RECIPE = create("antenna_controller", b -> b
            .require(ModdedBlocks.CONDUCTIVE_CASING.get().asItem())
            .transitionTo(ModItems.INCOMPLETE_ANTENNA_CONTROLLER.get())
            .addOutput(ModItems.ANTENNA_CONTROLLER_ITEM.get(), 1)
            .loops(1)
            .addStep(DeployerApplicationRecipe::new, rb -> rb.require(AllItems.TRANSMITTER.get()))
            .addStep(DeployerApplicationRecipe::new, rb -> rb.require(AllItems.ELECTRON_TUBE.get()))
            .addStep(DeployerApplicationRecipe::new, rb -> rb.require(ModdedItems.ELECTRICAL_GIZMO.get()))
            .addStep(DeployerApplicationRecipe::new, rb -> rb.require(ModItems.RADIATOR_BEAM_ITEM.get()))
    );
}
