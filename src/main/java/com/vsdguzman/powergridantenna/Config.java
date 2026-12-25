package com.vsdguzman.powergridantenna;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue REFERENCE_DISTANCE = BUILDER
                    .comment("The reference distance for signal strength calculations.")
                    .defineInRange("reference_distance", 250.0, 1.0, 100000.0);

    public static final ModConfigSpec.DoubleValue BANDWIDTH_KHZ = BUILDER
                    .comment("The bandwidth of each radio transmission.")
                    .defineInRange("reference_signal_strength", 5.0, 0.1, 100.0);

    public static final ModConfigSpec.DoubleValue NOISE_STDDEV = BUILDER
                    .comment("The standard deviation of the noise in the signal strength.")
                    .defineInRange("noise_stddev", 0.5, 0.0, 10.0);

    public static final ModConfigSpec.DoubleValue HEIGHT_GAIN_PER_GIRDER = BUILDER
                    .comment("The percent gain in signal strength per girder height.")
                    .defineInRange("height_gain_per_girder", 0.1, 0.0, 10.0);

    public static final ModConfigSpec.IntValue MINIMUM_GIRDER_HEIGHT = BUILDER
                    .comment("The minimum girder height for an antenna to function.")
                    .defineInRange("minimum_girder_height", 2, 0, 100);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
