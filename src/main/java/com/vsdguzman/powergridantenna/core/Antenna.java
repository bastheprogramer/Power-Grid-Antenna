package com.vsdguzman.powergridantenna.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;

import static com.vsdguzman.powergridantenna.Config.*;

public class Antenna {
    public BlockPos position;
    public boolean isTransmitter;
    public double signal;
    public boolean directional;
    public float directionAngle;
    public double frequencyKHz;
    public double signalBoost;

    public static final Codec<Antenna> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockPos.CODEC.fieldOf("position").forGetter(a -> a.position),
                    Codec.BOOL.fieldOf("is_transmitter").forGetter(a -> a.isTransmitter),
                    Codec.DOUBLE.fieldOf("signal").forGetter(a -> a.signal),
                    Codec.BOOL.fieldOf("directional").forGetter(a -> a.directional),
                    Codec.FLOAT.fieldOf("direction_angle").forGetter(a -> a.directionAngle),
                    Codec.DOUBLE.fieldOf("frequency_khz").forGetter(a -> a.frequencyKHz),
                    Codec.DOUBLE.fieldOf("signal_boost").forGetter(a -> a.signalBoost)
            ).apply(instance, Antenna::new)
    );

    public Antenna(BlockPos position, boolean isTransmitter, double signal, boolean directional, float directionAngle, double frequencyKHz, double signalBoost) {

        this.position = position;
        this.isTransmitter = isTransmitter;
        this.signal = signal;
        this.directional = directional;
        this.directionAngle = directionAngle;
        this.frequencyKHz = frequencyKHz;
        this.signalBoost = signalBoost;
    }
    public Antenna(BlockPos position) {
        this.position = position;
        this.isTransmitter = false;
        this.signal = 0.0;
        this.directional = false;
        this.directionAngle = 0.0f;
        this.frequencyKHz = 50.0f;
        this.signalBoost = 0.0;
    }


    double distanceTo(Antenna other) {
        return Math.sqrt(this.position.distSqr(other.position));
    }

    double calculateHightGain() {
        // Assuming a simple model where gain increases with height
        return 1.0f + ((signalBoost - MINIMUM_RADIATOR_HEIGHT.get()) * HEIGHT_GAIN_PER_RADIATOR.get()); // Example: 10% gain per block of height
    }

    double calculateFrequencyBlend(Antenna other) {
        // Assuming a simple model where frequency blend is based on the difference in frequencies
        return Math.exp(
                -((this.frequencyKHz - other.frequencyKHz) * (this.frequencyKHz - other.frequencyKHz)) /
                        (2 * Math.pow(BANDWIDTH_KHZ.get(), 2))
        );
    }

    double calculateDistanceLoss(Antenna other, long worldTime) {
        double distance = this.distanceTo(other);
        if (distance == 0) {
            return 1.0; // No loss if antennas are at the same position
        }

        double propagationLoss = DistanceLossCalculation.calculatePropagationLoss(this.frequencyKHz, worldTime);
        double propagationGain = DistanceLossCalculation.calculatePropagationGain(this.frequencyKHz, worldTime);

        double effectiveDistance =
                (distance + propagationLoss)
                        / (this.signalBoost * propagationGain * REFERENCE_DISTANCE.get());

        return Math.min(1.0d / (effectiveDistance * effectiveDistance), 1.0d); // Cap the loss to a maximum of 1.0
    }

    double calculateDirectionalGain(Antenna other) {
        if (!this.directional) {
            return 1.0; // No directional gain if the antenna is not directional
        }
        double dx = other.position.getX() - this.position.getX();
        double dz = other.position.getZ() - this.position.getZ();

        double angleToOther = Math.toDegrees(Math.atan2(dz, dx));

        double angleDifference = (angleToOther - this.directionAngle + 180) % 360 - 180; // Normalize to [-180, 180]

        return Math.max(0.0, Math.cos(Math.toRadians(angleDifference)));
    }

    double transmitTo(Antenna other, long worldTime) {
        if (!this.isTransmitter || other.isTransmitter) {
            return 0.0;
        }
        return (
                this.signal *
                        this.calculateDistanceLoss(other, worldTime) *
                        this.calculateDirectionalGain(other) *
                        this.calculateFrequencyBlend(other) *
                        other.calculateDirectionalGain(this)
                );
    }

    public void setTransmitting(boolean transmitting) {
        this.isTransmitter = transmitting;
    }
}
/*
 * This class is for representing an antenna while being separate from the physical blocks in the world.
 */
