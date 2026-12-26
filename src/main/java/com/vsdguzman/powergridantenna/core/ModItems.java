package com.vsdguzman.powergridantenna.core;


import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.vsdguzman.powergridantenna.PowerGridAntenna.MODID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredItem<BlockItem> ANTENNA_CONTROLLER_ITEM =
            ITEMS.registerSimpleBlockItem(
                    "antenna_controller",
                    ModBlocks.ANTENNA_CONTROLLER
            );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register("power_grid_antenna", () ->
                CreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.powergridantenna"))
                        .icon(() -> ANTENNA_CONTROLLER_ITEM.get().getDefaultInstance())
                        .displayItems((parameters, output) -> {
                            output.accept(ANTENNA_CONTROLLER_ITEM.get());
                        })
                        .build()
        );

        ITEMS.register(eventBus);
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
