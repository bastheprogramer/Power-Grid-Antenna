package com.vsdguzman.powergridantenna.data;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaMode;
import com.vsdguzman.powergridantenna.Electricity.RadiatorBeam.RadiatorBeamBlock;
import com.vsdguzman.powergridantenna.core.ModBlocks;
import com.vsdguzman.powergridantenna.core.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import static com.vsdguzman.powergridantenna.PowerGridAntenna.MODID;

public class PowerGridAntennaLanguageENUSProvider extends LanguageProvider {

    public PowerGridAntennaLanguageENUSProvider(PackOutput output) {
        super(output, MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(ModBlocks.ANTENNA_CONTROLLER.get(), "Antenna Controller");
        add(MODID + ".itemGroup.powergridantenna",  "Power Grid Antenna");
        add(AntennaMode.RECEIVER.getTranslationKey(), "Receiver");
        add(AntennaMode.TRANSMITTER.getTranslationKey(), "Transmitter");
        add(MODID + ".antenna_controller.mode", "Antenna Mode");

        add(MODID + ".antenna_controller.tooltip.header", "Antenna Status:");
        add(MODID + ".antenna_controller.tooltip.frequency", "Frequency:");
        add(MODID + ".antenna_controller.tooltip.radiator_height", "Radiator Height:");
        add(MODID + ".antenna_controller.tooltip.blocks", " %s blocks");
        add(MODID + ".antenna_controller.tooltip.signal_boost", "Signal Boost:");

        add(MODID + ".powergridantenna.configuration.title", "Power Grid Antenna Configs");
        add(MODID + ".configuration.section." + MODID + "common.toml", "Power Grid Antenna Configs");
        add(MODID + ".configuration.section." + MODID + "common.toml.title", "Power Grid Antenna Configs");

        add(ModBlocks.RADIATOR_BEAM.get(), "Radiator Beam");
        add(ModItems.INCOMPLETE_ANTENNA_CONTROLLER.get(), "Incomplete Antenna Controller");

    }
}
