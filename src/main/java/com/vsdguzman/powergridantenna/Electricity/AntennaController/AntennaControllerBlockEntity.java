package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.vsdguzman.powergridantenna.Config;
import com.vsdguzman.powergridantenna.Electricity.RadiatorBeam.RadiatorBeamBlock;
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

import java.util.List;

import static com.vsdguzman.powergridantenna.Config.HEIGHT_GAIN_PER_RADIATOR;
import static com.vsdguzman.powergridantenna.Config.MINIMUM_RADIATOR_HEIGHT;

public class AntennaControllerBlockEntity extends ElectricBlockEntity {

    private Antenna antenna;
    private ScrollOptionBehaviour<AntennaMode> modeBehaviour;
    private VoltageSourceCoupling receiverSource;
    private int radiatorHeight = 0;

    public AntennaControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTENNA_CONTROLLER.get(), pos, state);

    }

    public void setAntenna(Antenna antenna) {
        this.antenna = antenna;
    }

    @Override
    public void buildCircuit(CircuitBuilder circuitBuilder) {
        circuitBuilder.setTerminalCount(4);

        float smallPowerResistance = 40_000f;  // This value makes it such that once voltage = 10,000, power is 2500W
        float largePowerResistance = 10_000f;  // This value is for the signal and frequency terminals
        // When voltage goes up in frequency, The power use goes up and gives more distance due to d-time absorption
        circuitBuilder.connect(
                smallPowerResistance,
                circuitBuilder.terminalNode(AntennaControllerBlock.POSITIVE),
                circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
        );


        if (modeBehaviour != null &&
                modeBehaviour.get() == AntennaMode.TRANSMITTER) {

            circuitBuilder.connect(
                    largePowerResistance,
                    circuitBuilder.terminalNode(AntennaControllerBlock.SIGNAL),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );

            receiverSource = null;
            circuitBuilder.connect(
                    largePowerResistance,
                    circuitBuilder.terminalNode(AntennaControllerBlock.FREQUENCY),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );
        } else {
            receiverSource = circuitBuilder.addInternalNode(
                    VoltageSourceCoupling.class,
                    circuitBuilder.terminalNode(AntennaControllerBlock.SIGNAL),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND),
                    0.5f
            );
            circuitBuilder.connect(
                    smallPowerResistance,
                    circuitBuilder.terminalNode(AntennaControllerBlock.FREQUENCY),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );
        }
    }

    private static double voltageToFrequency(double voltage) {
        // Convert voltage to frequency using a linear mapping
        // New mapping preparing for radio time dependence
        double minVoltage = 0.0;
        double maxVoltage = 10_000.0;
        double minFrequency = 50.0;
        double maxFrequency = 10_050.0;


        // Perform linear interpolation
        return minFrequency + (voltage - minVoltage) * (maxFrequency - minFrequency) / (maxVoltage - minVoltage);
    }

    private static double calculateVoltagePenalty(double voltage) {
        return Math.pow(voltage / 10_000, 2);
    }
    private double calculateHightGain() {
        // Assuming a simple model where gain increases with height
        return Math.max(1 + ((radiatorHeight - MINIMUM_RADIATOR_HEIGHT.get()) * HEIGHT_GAIN_PER_RADIATOR.get()), 0);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level == null) return;
        if (this.level.isClientSide) return;
        updateHeight();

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

    private void handleTransmitter(double signalVoltage, double freqVoltage, double positiveVoltage) {
        if (this.antenna == null) return;

        // Convert voltages to signal and frequency
        double frequency = voltageToFrequency(freqVoltage);

        // Update antenna properties
        this.antenna.signal = Math.max(signalVoltage, 0.0);
        this.antenna.frequencyKHz = frequency;
        this.antenna.signalBoost = calculateVoltagePenalty(positiveVoltage) * calculateHightGain();
    }
    private void handleReceiver(double freqVoltage, double positiveVoltage) {
        if (this.antenna == null) return;


        this.antenna.frequencyKHz = voltageToFrequency(freqVoltage);
        double receivedVoltage = calculateVoltagePenalty(positiveVoltage) *
                (this.antenna.signal
                 + Math.random() * Config.NOISE_STDDEV.get());
        if (receiverSource == null) return;
        if (radiatorHeight < MINIMUM_RADIATOR_HEIGHT.get()) {
            receiverSource.setVoltage(0.0);
            return;
        }

        receiverSource.setVoltage(receivedVoltage);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level == null) return;
        if (this.level.isClientSide) return;
        if (this.antenna == null) return;

        if (this.level.getGameTime() % 20 == 0) {
            updateHeight();
        }

        // get terminals
        OwnedFloatingNode signalTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.SIGNAL);
        OwnedFloatingNode freqTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.FREQUENCY);
        OwnedFloatingNode groundTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.GROUND);
        OwnedFloatingNode positiveTerminal = this.electricBehaviour.getTerminal(AntennaControllerBlock.POSITIVE);
        if (signalTerminal == null || freqTerminal == null || groundTerminal == null || positiveTerminal == null) return;
        double groundVoltage = groundTerminal.getVoltage();
        double signalVoltage = signalTerminal.getVoltage() - groundVoltage;
        double freqVoltage = freqTerminal.getVoltage() - groundVoltage;
        double positiveVoltage = positiveTerminal.getVoltage() - groundVoltage;

        if (modeBehaviour.get() == AntennaMode.TRANSMITTER) {
            handleTransmitter(signalVoltage, freqVoltage, positiveVoltage);
        } else {
            handleReceiver(freqVoltage, positiveVoltage);
        }
    }

    private void updateHeight() {
        if (this.level == null) return;
        if (this.level.isClientSide) return;

        int height = 0;
        BlockPos pos = this.getBlockPos().above();
        BlockState state = this.level.getBlockState(pos);
        while (state.getBlock() instanceof RadiatorBeamBlock) {
            if (!state.getValue(RadiatorBeamBlock.CONNECTED)) {
               break;
            }
            height++;
            pos = pos.above();
            state = this.level.getBlockState(pos);
        }
        radiatorHeight = height;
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


        // TODO: Thermal Behavior


    }
}
