package com.vsdguzman.powergridantenna.data;

import com.vsdguzman.powergridantenna.PowerGridAntenna;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = PowerGridAntenna.MODID)
public class PowerGridAntennaDataGen {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        generator.addProvider(event.includeClient(), new PowerGridAntennaLanguageENUSProvider(output));
        generator.addProvider(event.includeClient(), new PowerGridAntennaBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new PowerGridAntennaItemModelProvider(output, existingFileHelper));
        generator.addProvider(event.includeServer(), new PowerGridAntennaRecipeProvider(output, event.getLookupProvider()));
        generator.addProvider(event.includeServer(), new PowerGridAntennaSequencedAssembly(output, event.getLookupProvider()));
    }
}
