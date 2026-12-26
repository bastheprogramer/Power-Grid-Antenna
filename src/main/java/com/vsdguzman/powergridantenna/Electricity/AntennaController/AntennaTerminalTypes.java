package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.patryk3211.powergrid.utility.Lang;

public interface AntennaTerminalTypes {
    Component SIGNAL = Lang.builder()
            .translate("antenna.signal", new Object[0])
            .style(ChatFormatting.GREEN)
            .component();

    Component FREQUENCY = Lang.builder()
            .translate("antenna.frequency", new Object[0])
            .style(ChatFormatting.BLUE)
            .component();
}

