package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import com.vsdguzman.powergridantenna.Config;
import com.vsdguzman.powergridantenna.Electricity.RadiatorBeam.RadiatorBeamBlock;
import com.vsdguzman.powergridantenna.core.Antenna;
import com.vsdguzman.powergridantenna.core.AntennaRegistry;
import com.vsdguzman.powergridantenna.Collections.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.sim.node.OwnedFloatingNode;
import org.patryk3211.powergrid.electricity.sim.node.VoltageSourceCoupling;

import java.util.List;

import static com.vsdguzman.powergridantenna.Config.HEIGHT_GAIN_PER_RADIATOR;
import static com.vsdguzman.powergridantenna.Config.MINIMUM_RADIATOR_HEIGHT;

public class AntennaControllerBlockEntity extends ElectricBlockEntity implements IHaveGoggleInformation {

    private Antenna antenna;
    private ScrollOptionBehaviour<AntennaMode> modeBehaviour;
    private VoltageSourceCoupling receiverSource;
    private ThermalBehaviour thermal;
    private int radiatorHeight = 0;

    private static final float SMALL_POWER_RESISTANCE = 40_000f;  // This value makes it such that once voltage = 10,000, power is 2500W

    private static final float LARGE_POWER_RESISTANCE = 10_000f;  // This value is for the signal and frequency terminals

    private static final double MAX_OPERATING_VOLTAGE = 10_000;
    private static final double MAX_SIGNAL_VOLTAGE = 10;
    private static final double HEAT_LOSS_FACTOR = 0.05;



    public AntennaControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTENNA_CONTROLLER.get(), pos, state);
    }
    public void setAntenna(Antenna antenna) {
        this.antenna = antenna;
    }
    private static double voltageToFrequency(double voltage) {
        // Convert voltage to frequency using a linear mapping
        // New mapping preparing for radio time dependence
        double minVoltage = 0.0;
        double maxVoltage = MAX_OPERATING_VOLTAGE;
        double minFrequency = 50.0;
        double maxFrequency = 10_050.0;


        // Perform linear interpolation
        return minFrequency + (voltage - minVoltage) * (maxFrequency - minFrequency) / (maxVoltage - minVoltage);
    }

    private static double calculateVoltagePenalty(double voltage) {
        return Math.pow(voltage / MAX_OPERATING_VOLTAGE, 2);
    }

    private double calculateHightGain() {
        // Assuming a simple model where gain increases with height
        return Math.max(1 + ((radiatorHeight - MINIMUM_RADIATOR_HEIGHT.get()) * HEIGHT_GAIN_PER_RADIATOR.get()), 0);
    }

    private static double calculateExcessVoltagePower(double voltage, double maximumVoltage, double resistance) {
        double excessVoltage = Math.max(voltage - maximumVoltage, 0.0);
        return (excessVoltage * excessVoltage) / resistance;
    }
    private double calculateHeatGenerated(double signalVoltage, double freqVoltage, double positiveVoltage) {
        boolean isReceiver = modeBehaviour.get() == AntennaMode.RECEIVER;
            double positivePower = calculateExcessVoltagePower(
                    positiveVoltage,
                    MAX_OPERATING_VOLTAGE,
                    SMALL_POWER_RESISTANCE
            );

            double signalPower = isReceiver
                    ? calculateExcessVoltagePower(
                    signalVoltage,
                    MAX_SIGNAL_VOLTAGE,
                    LARGE_POWER_RESISTANCE
            )
                    : 0.0;

            double frequencyPower = calculateExcessVoltagePower(
                    freqVoltage,
                    MAX_OPERATING_VOLTAGE,
                    isReceiver
                            ? SMALL_POWER_RESISTANCE
                            : LARGE_POWER_RESISTANCE
            );

            double efficiencyLoss = (Math.pow(positiveVoltage, 2) / SMALL_POWER_RESISTANCE +
                    (isReceiver ? 0 : Math.pow(signalVoltage, 2) / LARGE_POWER_RESISTANCE) +
                    Math.pow(freqVoltage, 2) / (isReceiver ? SMALL_POWER_RESISTANCE : LARGE_POWER_RESISTANCE)
                    ) * HEAT_LOSS_FACTOR;
            return positivePower + signalPower + frequencyPower + efficiencyLoss;
        }

    @Override
    public void buildCircuit(CircuitBuilder circuitBuilder) {
        circuitBuilder.setTerminalCount(4);

        // When voltage goes up in frequency, The power use goes up and gives more distance due to d-time absorption
        circuitBuilder.connect(
                SMALL_POWER_RESISTANCE,
                circuitBuilder.terminalNode(AntennaControllerBlock.POSITIVE),
                circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
        );


        if (modeBehaviour != null &&
                modeBehaviour.get() == AntennaMode.TRANSMITTER) {

            circuitBuilder.connect(
                    LARGE_POWER_RESISTANCE,
                    circuitBuilder.terminalNode(AntennaControllerBlock.SIGNAL),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );

            receiverSource = null;
            circuitBuilder.connect(
                    LARGE_POWER_RESISTANCE,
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
                    SMALL_POWER_RESISTANCE,
                    circuitBuilder.terminalNode(AntennaControllerBlock.FREQUENCY),
                    circuitBuilder.terminalNode(AntennaControllerBlock.GROUND)
            );
        }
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
        this.antenna.signal = Math.clamp(signalVoltage, 0, MAX_SIGNAL_VOLTAGE);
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

        if (thermal != null)  thermal.applyTickPower(calculateHeatGenerated(signalVoltage, freqVoltage, positiveVoltage));

        syncDisplayValues(this.antenna.frequencyKHz, this.antenna.signalBoost);
    }


    public void updateHeight() {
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


        if (height != radiatorHeight) {
            radiatorHeight = height;
            sendData();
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

        thermal = ThermalBehaviour.simple(this, 100f, 7.5f, 150f);
        if (thermal != null) {
            behaviours.add(thermal);
        }
    }


    // The following is for goggle readouts
    private double syncedFrequencyKHz = 0.0;
    private double syncedSignalBoost = 0.0;

    private void syncDisplayValues(double frequencyKHz, double signalBoost) {
        boolean changed = Math.abs(this.syncedFrequencyKHz - frequencyKHz) > 0.01
                || Math.abs(this.syncedSignalBoost - signalBoost) > 0.01;
        this.syncedFrequencyKHz = frequencyKHz;
        this.syncedSignalBoost = signalBoost;
        if (changed) {
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("RadiatorHeight", radiatorHeight);
        tag.putDouble("FrequencyKHz", syncedFrequencyKHz);
        tag.putDouble("SignalBoost", syncedSignalBoost);

    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        radiatorHeight = tag.getInt("RadiatorHeight");
        syncedFrequencyKHz = tag.getDouble("FrequencyKHz");
        syncedSignalBoost = tag.getDouble("SignalBoost");
    }
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("powergridantenna.antenna_controller.tooltip.header"))
                .withStyle(ChatFormatting.WHITE));

        tooltip.add(Component.literal("    ")
                .append(Component.translatable("powergridantenna.antenna_controller.tooltip.frequency")
                        .withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.format(" %.1f kHz", syncedFrequencyKHz))
                        .withStyle(ChatFormatting.AQUA)));

        tooltip.add(Component.literal("    ")
                .append(Component.translatable("powergridantenna.antenna_controller.tooltip.radiator_height")
                        .withStyle(ChatFormatting.GRAY))
                .append(Component.translatable(
                                "powergridantenna.antenna_controller.tooltip.blocks",
                                radiatorHeight)
                        .withStyle(radiatorHeight >= MINIMUM_RADIATOR_HEIGHT.get()
                                ? ChatFormatting.GREEN
                                : ChatFormatting.RED)));

        if (modeBehaviour != null && modeBehaviour.get() == AntennaMode.TRANSMITTER) {
            tooltip.add(Component.literal("    ")
                    .append(Component.translatable("powergridantenna.antenna_controller.tooltip.signal_boost")
                            .withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(String.format(" %.2fx", syncedSignalBoost))
                            .withStyle(ChatFormatting.GOLD)));
        }
        return true;
    }
}
