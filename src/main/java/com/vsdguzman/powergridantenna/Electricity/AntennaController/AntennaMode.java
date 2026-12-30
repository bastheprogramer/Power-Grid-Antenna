package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;
import net.createmod.catnip.lang.Lang;

import static com.vsdguzman.powergridantenna.Collections.ModIcons.RECEIVER_ICON;
import static com.vsdguzman.powergridantenna.Collections.ModIcons.TRANSMITTER_ICON;

public enum AntennaMode implements INamedIconOptions {
    RECEIVER(RECEIVER_ICON),
    TRANSMITTER(TRANSMITTER_ICON);


    private final String translationKey;
    private final AllIcons icon;


    AntennaMode(AllIcons icon) {
        this.icon = icon;
        this.translationKey = "powergridantenna.transceiver_mode." + Lang.asId(name());
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }
}
