package com.vsdguzman.powergridantenna.data;

import com.vsdguzman.powergridantenna.Electricity.RadiatorBeam.RadiatorBeamBlock;
import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.Collections.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class PowerGridAntennaBlockStateProvider extends BlockStateProvider {
    public PowerGridAntennaBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, PowerGridAntenna.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {

        var model = models().getExistingFile(modLoc("block/antenna_controller"));
        horizontalBlock(ModBlocks.ANTENNA_CONTROLLER.get(), model);
        simpleBlockItem(ModBlocks.ANTENNA_CONTROLLER.get(), model);


        ModelFile unconnected = models().withExistingParent(
                        "radiator_beam",
                        modLoc("block/radiator_beam_base"))
                .texture("0", modLoc("block/radiator_beam_block"))
                .texture("particle", modLoc("block/radiator_beam_block"));

        ModelFile connected = models().withExistingParent(
                        "radiator_beam_connected",
                        modLoc("block/radiator_beam_base"))
                .texture("0", modLoc("block/radiator_beam_block_connected"))
                .texture("particle", modLoc("block/radiator_beam_block_connected"));

        // Blockstate mapping connected=true/false
        getVariantBuilder(ModBlocks.RADIATOR_BEAM.get())
                .partialState().with(RadiatorBeamBlock.CONNECTED, false)
                .modelForState().modelFile(unconnected).addModel()
                .partialState().with(RadiatorBeamBlock.CONNECTED, true)
                .modelForState().modelFile(connected).addModel();

        simpleBlockItem(ModBlocks.RADIATOR_BEAM.get(), unconnected);

        model = models().getExistingFile(modLoc("block/telegraph"));
        horizontalBlock(ModBlocks.TELEGRAPH.get(), model);
        simpleBlockItem(ModBlocks.TELEGRAPH.get(), model);
    }
}
