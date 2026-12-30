package com.vsdguzman.powergridantenna.core;

import com.mojang.serialization.Codec;
import com.vsdguzman.powergridantenna.Collections.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.List;

public class AntennaRegistry {

    public static final Codec<AntennaRegistry> CODEC =
            Antenna.CODEC.listOf().xmap(
                    antennas -> {
                        AntennaRegistry registry = new AntennaRegistry();
                        registry.antennas.addAll(antennas);
                        return registry;
                    },
                    registry -> registry.antennas
            );

    private final List<Antenna> antennas = new java.util.ArrayList<>();

    public List<Antenna> getAntennas() {
        return antennas;
    }

    public void registerAntenna(Antenna antenna) {
        antennas.add(antenna);
    }

    public void unregisterAntenna(Antenna antenna) {
        antennas.remove(antenna);
    }

    public void clearRegistry() {
        antennas.clear();
    }

    public Antenna getAntennaFromPosition(BlockPos position) {
        for (Antenna a : antennas) {
            if (a.position.equals(position)) {
                return a;
            }
        }
        return null;
    }
    public static AntennaRegistry get(Level level) {
        return level.getData(ModAttachments.ANTENNA_REGISTRY);
    }

    public List<Antenna> getTransmitters() {
        return antennas.stream().filter(a -> a.isTransmitter).toList();
    }

    public List<Antenna> getReceivers() {
        return antennas.stream().filter(a -> !a.isTransmitter).toList();
    }
}
