package com.vsdguzman.powergridantenna.data;

import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.Collections.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class PowerGridAntennaItemModelProvider extends ItemModelProvider {
    public PowerGridAntennaItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, PowerGridAntenna.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        withExistingParent(
                ModItems.INCOMPLETE_ANTENNA_CONTROLLER.getId().getPath(),
                modLoc("block/antenna_controller")
        );
    }
}