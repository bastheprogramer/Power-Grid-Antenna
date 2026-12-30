package com.vsdguzman.powergridantenna.Collections;

import com.vsdguzman.powergridantenna.Electricity.Telegraph.TelegraphPacket;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class ModPackets {
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModPackets::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                TelegraphPacket.TYPE,
                TelegraphPacket.STREAM_CODEC,
                TelegraphPacket::handle
        );
    }
}
