package com.vsdguzman.powergridantenna.Electricity;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final String MODID = "powergridantenna"; // use your actual modid constant
    public static final String ANTENNA_CONTROLLER_REGISTRY_NAME = "antenna_controller";

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MODID);

    public static final DeferredBlock<AntennaControllerBlock> ANTENNA_CONTROLLER =
            BLOCKS.register(
                    ANTENNA_CONTROLLER_REGISTRY_NAME,
                    () -> new AntennaControllerBlock(BlockBehaviour.Properties.of())
            );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}