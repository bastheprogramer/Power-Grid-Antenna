package com.vsdguzman.powergridantenna.Collections;


import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;

import net.minecraft.world.item.Item;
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
    public static final DeferredItem<Item> INCOMPLETE_ANTENNA_CONTROLLER =
            ITEMS.registerSimpleItem("incomplete_antenna_controller");
    public static final DeferredItem<BlockItem> RADIATOR_BEAM_ITEM =
            ITEMS.registerSimpleBlockItem(
                    "radiator_beam",
                    ModBlocks.RADIATOR_BEAM
            );

    public static final DeferredItem<BlockItem> TELEGRAPH_ITEM =
            ITEMS.registerSimpleBlockItem(
                    "telegraph",
                    ModBlocks.TELEGRAPH
            );
    public static final String CREATIVE_MODE_TAB_REGISTRY_NAME = "power_grid_antenna";

    private static void registerItemToCreativeTab(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        output.accept(ANTENNA_CONTROLLER_ITEM.get());
        output.accept(RADIATOR_BEAM_ITEM.get());
        output.accept(TELEGRAPH_ITEM.get());
    }
    public static void register(IEventBus eventBus) {

        CREATIVE_MODE_TABS.register(CREATIVE_MODE_TAB_REGISTRY_NAME, () ->
                CreativeModeTab.builder()
                        .title(Component.translatable(MODID + ".itemGroup.powergridantenna"))
                        .icon(() -> ANTENNA_CONTROLLER_ITEM.get().getDefaultInstance())
                        .displayItems(ModItems::registerItemToCreativeTab)
                        .build()
        );


        ITEMS.register(eventBus);
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
