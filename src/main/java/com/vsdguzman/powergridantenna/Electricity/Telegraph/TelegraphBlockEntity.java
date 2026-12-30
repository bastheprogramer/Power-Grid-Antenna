package com.vsdguzman.powergridantenna.Electricity.Telegraph;

import com.vsdguzman.powergridantenna.Collections.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.sim.SwitchedWire;

public class TelegraphBlockEntity extends ElectricBlockEntity {

    private SwitchedWire switchedWire;
    private boolean switchState = false;

    public TelegraphBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEGRAPH.get(), pos, state);
    }

    /**
     * Changes the electrical connection state.
     *
     * true  = connected
     * false = disconnected
     */
    public void setState(boolean state) {
        if (this.switchState == state) {
            return;
        }

        this.switchState = state;

        if (switchedWire != null) {
            switchedWire.setState(state);
        }

        if (level != null && !level.isClientSide) {
            notifyUpdate();
        }
    }

    public boolean getState() {
        return switchState;
    }

    @Override
    public void electricalTick() {
        if (switchedWire != null) {
            applyPower(switchedWire);
        }
    }

    @Override
    public void buildCircuit(CircuitBuilder circuitBuilder) {
        circuitBuilder.setTerminalCount(2);

        switchedWire = circuitBuilder.connectSwitch(
                0.1f,
                circuitBuilder.terminalNode(0),
                circuitBuilder.terminalNode(1),
                switchState
        );
    }
}
