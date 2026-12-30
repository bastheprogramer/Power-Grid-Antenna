package com.vsdguzman.powergridantenna.core;

import com.vsdguzman.powergridantenna.Collections.ModAttachments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.List;

@EventBusSubscriber
public class AntennaTicker {

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }


        AntennaRegistry registry =
                level.getData(ModAttachments.ANTENNA_REGISTRY);

        List<Antenna> transmitters = registry.getTransmitters();
        List<Antenna> receivers = registry.getReceivers();
        for (Antenna receiver : receivers) {
            receiver.signal = 0.0;
        }
        for (Antenna transmitter : transmitters) {
            for (Antenna receiver : receivers) {

                double signalStrength = transmitter.transmitTo(receiver, level.getDayTime());
                receiver.signal += signalStrength;
            }
        }
    }
}