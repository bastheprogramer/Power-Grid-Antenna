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
    public int girderHeight;

    public static final Codec<Antenna> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockPos.CODEC.fieldOf("position").forGetter(a -> a.position),
                    Codec.BOOL.fieldOf("is_transmitter").forGetter(a -> a.isTransmitter),
                    Codec.DOUBLE.fieldOf("signal").forGetter(a -> a.signal),
                    Codec.BOOL.fieldOf("directional").forGetter(a -> a.directional),
                    Codec.FLOAT.fieldOf("direction_angle").forGetter(a -> a.directionAngle),
                    Codec.DOUBLE.fieldOf("frequency_khz").forGetter(a -> a.frequencyKHz),
                    Codec.INT.fieldOf("girder_height").forGetter(a -> a.girderHeight)
            ).apply(instance, Antenna::new)
    );

    public Antenna(BlockPos position, boolean isTransmitter, double signal, boolean directional, float directionAngle, Double frequencyKHz, int girderHeight) {

        this.position = position;
        this.isTransmitter = isTransmitter;
        this.signal = signal;
        this.directional = directional;
        this.directionAngle = directionAngle;
        this.frequencyKHz = frequencyKHz;
        this.girderHeight = girderHeight;
    }
    public Antenna(BlockPos position) {
        this.position = position;
        this.isTransmitter = false;
        this.signal = 0.0;
        this.directional = false;
        this.directionAngle = 0.0f;
        this.frequencyKHz = 0.0f;
        this.girderHeight = 10;
    }


    double distanceTo(Antenna other) {
        return Math.sqrt(this.position.distSqr(other.position));
    }

    double calculateHightGain() {
        // Assuming a simple model where gain increases with height
        return 1.0f + ((girderHeight - MINIMUM_GIRDER_HEIGHT.get()) * HEIGHT_GAIN_PER_GIRDER.get()); // Example: 10% gain per block of height
    }

    double calculateFrequencyBlend(Antenna other) {
        // Assuming a simple model where frequency blend is based on the difference in frequencies
        return Math.exp(
                -((this.frequencyKHz - other.frequencyKHz) * (this.frequencyKHz - other.frequencyKHz)) /
                        (2 * Math.pow(BANDWIDTH_KHZ.get(), 2))
        );
    }

    double calculateDistanceLoss(Antenna other) {
        double distance = this.distanceTo(other);
        if (distance == 0) {
            return 1.0; // No loss if antennas are at the same position
        }

        double effectiveDistance = distance / (this.calculateHightGain() * REFERENCE_DISTANCE.get());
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

    double transmitTo(Antenna other) {
        if (!this.isTransmitter || other.isTransmitter) {
            return 0.0;
        }
        return (
                this.signal *
                        this.calculateDistanceLoss(other) *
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
