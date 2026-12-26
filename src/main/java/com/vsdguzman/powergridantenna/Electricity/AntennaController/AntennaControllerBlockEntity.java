package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import com.vsdguzman.powergridantenna.core.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AntennaControllerBlockEntity extends BlockEntity {


    public AntennaControllerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTENNA_CONTROLLER.get(), pos, state);

    }
}
