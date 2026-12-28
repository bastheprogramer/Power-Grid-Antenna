package com.vsdguzman.powergridantenna.core;


public final class DistanceLossCalculation {
    private static final double MIN_FREQ_KHZ = 50.0;
    private static final double MAX_FREQ_KHZ = 10_050.0;
    private static final double LOG_FREQ_RANGE = Math.log(MAX_FREQ_KHZ / MIN_FREQ_KHZ);
    private static final long TICKS_PER_DAY = 24_000L;


    private static final double MAX_NIGHT_HF_GAIN   = 22.00; // 23.00x at midnight -> ~40.0 km
    private static final double MAX_DAY_HF_GAIN     = 34.50; // 57.50x at noon     -> ~100.0 km
    private static final double HF_GAIN_EXPONENT    = 3.0;

    private static final double MAX_D_LAYER_PENALTY = 800.0; // Noon penalty at 50 kHz
    private static final double MAX_MUF_PENALTY     = 0.0;
    private static final double PENALTY_EXPONENT = 2.0;



    /**
     * Gives higher frequencies dramatically longer skywave reach during the day,
     * peaking at ~30.12x gain at noon for 10,050 kHz.
     */
    public static double calculatePropagationGain(double frequencyKHz, long worldTime) {
        double dayFactor = getDaylightFactor(worldTime);
        double u = getNormalizedFrequency(frequencyKHz);
        double hfCurve = Math.pow(u, HF_GAIN_EXPONENT);

        return 1.0 + ((MAX_NIGHT_HF_GAIN + (MAX_DAY_HF_GAIN * dayFactor)) * hfCurve);
    }

    /**
     * Returns an additional distance penalty (in blocks):
     * - Low frequencies suffer D-layer absorption during the day.
     * - High frequencies suffer MUF loss at night.
     */
    public static double calculatePropagationLoss(double frequencyKHz, long worldTime) {
        double dayFactor = getDaylightFactor(worldTime);
        double u = getNormalizedFrequency(frequencyKHz);

        double dLayerPenalty = MAX_D_LAYER_PENALTY * dayFactor * Math.pow(1.0 - u, PENALTY_EXPONENT);
        double mufPenalty = MAX_MUF_PENALTY * (1.0 - dayFactor) * Math.pow(u, PENALTY_EXPONENT);

        return dLayerPenalty + mufPenalty;
    }

    /**
     * Maps Minecraft worldTime smoothly to [0.0, 1.0]:
     * 0.0 = midnight (18000), 0.5 = dawn/dusk (0 / 12000), 1.0 = noon (6000).
     */
    private static double getDaylightFactor(long worldTime) {
        double tick = Math.floorMod(worldTime, TICKS_PER_DAY);
        double angle = 2.0 * Math.PI * (tick / TICKS_PER_DAY);
        return (1.0 + Math.sin(angle)) * 0.5;
    }

    /**
     * Log-scales frequencyKHz from [50, 10050] onto [0.0, 1.0].
     */
    private static double getNormalizedFrequency(double frequencyKHz) {
        double clamped = Math.max(MIN_FREQ_KHZ, Math.min(MAX_FREQ_KHZ, frequencyKHz));
        return Math.log(clamped / MIN_FREQ_KHZ) / LOG_FREQ_RANGE;
    }
}
