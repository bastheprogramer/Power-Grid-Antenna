package com.vsdguzman.powergridantenna.Collections;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.vsdguzman.powergridantenna.PowerGridAntenna.MODID;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final Supplier<BlockEntityType<AntennaControllerBlockEntity>> ANTENNA_CONTROLLER =
            BLOCK_ENTITY_TYPES.register(
                    ModBlocks.ANTENNA_CONTROLLER_REGISTRY_NAME,
                    () -> BlockEntityType.Builder.of(
                            AntennaControllerBlockEntity::new,
                            ModBlocks.ANTENNA_CONTROLLER.get()
                    ).build(null)
            );

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntennaControllerBlockEntity>> TELEGRAPH =
            BLOCK_ENTITY_TYPES.register(
                    ModBlocks.TELEGRAPH_REGISTRY_NAME,
                    () -> BlockEntityType.Builder.of(
                            AntennaControllerBlockEntity::new,
                            ModBlocks.TELEGRAPH.get()
                    ).build(null)
            );
    public static void register(IEventBus eventBus) {
        BLOCK_ENTITY_TYPES.register(eventBus);
    }
}