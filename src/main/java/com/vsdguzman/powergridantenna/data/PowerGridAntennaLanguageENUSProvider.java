package com.vsdguzman.powergridantenna.data;

import com.vsdguzman.powergridantenna.Config;
import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaMode;
import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaModeBehavior;
import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.core.ModBlocks;
import com.vsdguzman.powergridantenna.core.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class PowerGridAntennaLanguageENUSProvider extends LanguageProvider {

    public PowerGridAntennaLanguageENUSProvider(PackOutput output) {
        super(output, PowerGridAntenna.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        this.add(ModBlocks.ANTENNA_CONTROLLER.get(), "Antenna Controller");
        this.add(ModItems.CREATIVE_MODE_TABS.getNamespace(), "Power Grid Antenna");
        this.add(AntennaMode.RECEIVER.getTranslationKey(), "Receiver");
        this.add(AntennaMode.TRANSMITTER.getTranslationKey(), "Transmitter");
        this.add("powergridantenna.antenna_controller.mode", "Antenna Mode");
    }
}
