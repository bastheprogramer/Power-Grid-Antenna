package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import net.minecraft.world.level.block.Block;

public class AntennaController extends Block {
    public static final int POSITIVE = 0;
    public static final int SIGNAL = 1;
    public static final int GROUND = 2;
    public AntennaController(Properties properties) {
        super(properties);
    }
}
