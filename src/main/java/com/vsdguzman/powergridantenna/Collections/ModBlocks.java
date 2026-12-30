package com.vsdguzman.powergridantenna.Collections;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlock;
import com.vsdguzman.powergridantenna.Electricity.RadiatorBeam.RadiatorBeamBlock;
import com.vsdguzman.powergridantenna.Electricity.Telegraph.TelegraphBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.vsdguzman.powergridantenna.PowerGridAntenna.MODID;

public class ModBlocks {

    public static final String ANTENNA_CONTROLLER_REGISTRY_NAME = "antenna_controller";

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(MODID);

    public static final DeferredBlock<AntennaControllerBlock> ANTENNA_CONTROLLER =
            BLOCKS.register(
                    ANTENNA_CONTROLLER_REGISTRY_NAME,
                    () -> new AntennaControllerBlock(BlockBehaviour.Properties.of()
                            .pushReaction(PushReaction.BLOCK)
                            .destroyTime(5.0f)
                            .explosionResistance(10.0f))
            );

    public static final DeferredBlock<RadiatorBeamBlock> RADIATOR_BEAM =
            BLOCKS.register(
                    "radiator_beam",
                    () -> new RadiatorBeamBlock(BlockBehaviour.Properties.of()
                            .pushReaction(PushReaction.PUSH_ONLY)
                            .destroyTime(1.0f)
                            .explosionResistance(10.0f))
            );

    public static final String TELEGRAPH_REGISTRY_NAME = "telegraph";
    public static final DeferredBlock<TelegraphBlock> TELEGRAPH =
            BLOCKS.register(
                    TELEGRAPH_REGISTRY_NAME,
                    () -> new TelegraphBlock(BlockBehaviour.Properties.of()
                            .explosionResistance(2.5f)
                            .pushReaction(PushReaction.DESTROY)
                            .instabreak())
            );
    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}