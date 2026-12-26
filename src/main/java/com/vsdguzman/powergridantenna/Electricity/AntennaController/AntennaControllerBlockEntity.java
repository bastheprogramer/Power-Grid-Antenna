package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.vsdguzman.powergridantenna.Config;
import com.vsdguzman.powergridantenna.PowerGridAntenna;
import com.vsdguzman.powergridantenna.core.Antenna;
import com.vsdguzman.powergridantenna.core.AntennaRegistry;
import com.vsdguzman.powergridantenna.core.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.sim.node.OwnedFloatingNode;
import org.patryk3211.powergrid.electricity.sim.node.VoltageSourceCoupling;


import javax.annotation.Nullable;
import java.util.List;

public class AntennaControllerBlockEntity extends ElectricBlockEntity {

    private Antenna antenna;
    private ScrollOptionBehaviour<AntennaMode> modeBehaviour;
    private VoltageSourceCoupling receiverSource;

    public AntennaControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTENNA_CONTROLLER.get(), pos, state);

    }

    public void setAntenna(Antenna antenna) {
        this.antenna = antenna;
    }

    @Override
    public void buildCircuit(CircuitBuilder circuitBuilder) {
        // 1. Declare 4 external nodes matching your block's terminal indices:
        //    0 = POSITIVE, 1 = SIGNAL, 2 = FREQUENCY, 3 = GROUND
        circuitBuilder.setTerminalCount(4);

        // 2. Connect high-resistance load/sensing paths to GROUND (index 3)
        //    so each terminal has a defined voltage relative to ground without drawing much current.
        float senseResistance = this.resistance(); // 10 kΩ (adjust as needed)

        circuitBuilder.connect(
                senseResistance,
                circuitBuilder.terminalNode(AntennaControllerBlock.POSITIVE),
                circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
        );


        circuitBuilder.connect(
                senseResistance,
                circuitBuilder.terminalNode(AntennaControllerBlock.FREQUENCY),
                circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
        );
        if (modeBehaviour != null &&
                modeBehaviour.get() == AntennaMode.TRANSMITTER) {

            circuitBuilder.connect(
                    senseResistance,
                    circuitBuilder.terminalNode(AntennaControllerBlock.SIGNAL),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );

            receiverSource = null;

        } else {
            receiverSource = circuitBuilder.addInternalNode(
                    VoltageSourceCoupling.class,
                    circuitBuilder.terminalNode(AntennaControllerBlock.SIGNAL),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND),
                    0.5f
            );
        }
    }

    private static double voltageToFrequency(double voltage) {
        // Convert voltage to frequency using a linear mapping
        // For example, if 0V corresponds to 0Hz and 5V corresponds to 1000Hz:
        double minVoltage = 0.0;
        double maxVoltage = 500.0;
        double minFrequency = 0.0;
        double maxFrequency = 5000.0;


        // Perform linear interpolation
        return minFrequency + (voltage - minVoltage) * (maxFrequency - minFrequency) / (maxVoltage - minVoltage);
    }
    private static double voltageToSignal(double voltage) {
        // Convert voltage to signal strength using a linear mapping
        // For example, if 0V corresponds to 0 and 5V corresponds to 100:
        double minVoltage = 0.0;
        double maxVoltage = 500.0;
        double minSignal = 0.0;
        double maxSignal = 100.0;

        // Perform linear interpolation
        return minSignal + (voltage - minVoltage) * (maxSignal - minSignal) / (maxVoltage - minVoltage);
    }
    private static double SignalToVoltage(double signal) {
        // Convert signal strength back to voltage using the inverse of the linear mapping
        double minVoltage = 0.0;
        double maxVoltage = 500.0;
        double minSignal = 0.0;
        double maxSignal = 100.0;

        // Perform inverse linear interpolation
        return minVoltage + (signal - minSignal) * (maxVoltage - minVoltage) / (maxSignal - minSignal);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level == null) return;
        if (this.level.isClientSide) return;
        AntennaRegistry antennaRegistry = AntennaRegistry.get(this.level);
        Antenna existingAntenna = antennaRegistry.getAntennaFromPosition(this.worldPosition);
        if (existingAntenna == null) {
            Antenna newAntenna = new Antenna(this.worldPosition);
            antennaRegistry.registerAntenna(newAntenna);
            setAntenna(newAntenna);
        } else {
            setAntenna(existingAntenna);
        }

        this.antenna.setTransmitting(modeBehaviour.get() == AntennaMode.TRANSMITTER);
    }

    private void handleTransmitter(double signalVoltage, double freqVoltage) {
        if (this.antenna == null) return;

        // Convert voltages to signal and frequency
        double signal = voltageToSignal(signalVoltage);
        double frequency = voltageToFrequency(freqVoltage);

        // Update antenna properties
        this.antenna.signal = signal;
        this.antenna.frequencyKHz = frequency;
    }
    private void handleReceiver(double freqVoltage) {
        if (this.antenna == null) return;

        this.antenna.frequencyKHz = voltageToFrequency(freqVoltage);
        // For receiver mode, we might want to read the signal and frequency from the antenna
        double ReceivedSignal = this.antenna.signal + Math.random() * Config.NOISE_STDDEV.get(); // Add noise to the received signal
        double receivedVoltage = SignalToVoltage(ReceivedSignal); // Convert signal back to voltage and add ground reference
        if (receiverSource != null)  receiverSource.setVoltage(receivedVoltage);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null) return;
        if (this.level.isClientSide) return;
        if (this.antenna == null) return;

        // get terminals
        OwnedFloatingNode signalTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.SIGNAL);
        OwnedFloatingNode freqTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.FREQUENCY);
        OwnedFloatingNode groundTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.GROUND);
        if (signalTerminal == null || freqTerminal == null || groundTerminal == null) return;
        double groundVoltage = groundTerminal.getVoltage();
        double signalVoltage = signalTerminal.getVoltage() - groundVoltage;
        double freqVoltage = freqTerminal.getVoltage() - groundVoltage;


        if (modeBehaviour.get() == AntennaMode.TRANSMITTER) {
            handleTransmitter(signalVoltage, freqVoltage);
        } else {
            handleReceiver(freqVoltage);
        }
    }
    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        modeBehaviour = new ScrollOptionBehaviour<>(
                AntennaMode.class,
                Component.translatable("powergridantenna.antenna_controller.mode"),
                this,
                new AntennaModeBehavior()
        );


        modeBehaviour.withCallback(ordinal -> {
            AntennaMode newMode = AntennaMode.values()[ordinal];

            if (this.level != null && !this.level.isClientSide) {
                // Update your antenna state
                if (this.antenna != null) {
                    if (newMode == AntennaMode.TRANSMITTER) {
                        this.antenna.setTransmitting(true);
                    } else {
                        this.antenna.setTransmitting(false);
                    }
                }
                this.electricBehaviour.rebuildCircuit(false);


                // Save NBT and sync the change to nearby clients
                this.notifyUpdate();
            }
        });
        behaviours.add(modeBehaviour);
    }

    @Override
    public float resistance() {
        return 10_000f; // 10 kΩ (or higher, e.g., 100_000f for a near-ideal voltage sense)
    }
}
