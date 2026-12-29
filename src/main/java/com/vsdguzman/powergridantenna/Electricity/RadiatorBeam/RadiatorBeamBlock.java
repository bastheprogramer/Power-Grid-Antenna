package com.vsdguzman.powergridantenna.Electricity.RadiatorBeam;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlock;
import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;


public class RadiatorBeamBlock extends Block {

    public static final BooleanProperty CONNECTED = BooleanProperty.create("connected");
    public static final VoxelShape SHAPE = Shapes.or(Block.box(4, 0, 4, 12, 16, 12));

    public RadiatorBeamBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(CONNECTED, false));
    }

    private void connectToOthers(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {        // Check if the block below is an AntennaControllerBlock
        BlockPos antennaPos = pos.below();
        BlockState bottomBlockState = level.getBlockState(antennaPos);
        BlockState myState = level.getBlockState(pos);
        if (bottomBlockState.getBlock() instanceof AntennaControllerBlock) {
            // if the block below is an AntennaControllerBlock, set the CONNECTED property to true
            myState = myState.setValue(RadiatorBeamBlock.CONNECTED, true);
        }
        else if (bottomBlockState.getBlock() instanceof RadiatorBeamBlock) {
            // if the block below is a RadiatorBeamBlock, check if it is connected to an AntennaControllerBlock
            if (bottomBlockState.getValue(RadiatorBeamBlock.CONNECTED)) {
                myState = myState.setValue(RadiatorBeamBlock.CONNECTED, true);
            }
            else {
                myState = myState.setValue(RadiatorBeamBlock.CONNECTED, false);
            }
        }
        else {
            // if the block below is neither an AntennaControllerBlock nor a RadiatorBeamBlock, set the CONNECTED property to false

            myState = myState.setValue(RadiatorBeamBlock.CONNECTED, false);
            if (level.getBlockState(pos.above()).getBlock() instanceof RadiatorBeamBlock) {
                level.neighborChanged(pos.above(), this, pos);
            }
        }
        level.setBlock(pos, myState, Block.UPDATE_CLIENTS);
    }
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        connectToOthers(state, level, pos, oldState, movedByPiston);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        connectToOthers(state, level, pos, state, movedByPiston);

        // If block is connected then there must be a antenna controller
        BlockPos below = pos.below();
        while (true) {
            BlockState stateBelow = level.getBlockState(below);
            if (stateBelow.getBlock() instanceof AntennaControllerBlock) {
                AntennaControllerBlockEntity blockEntity = (AntennaControllerBlockEntity) level.getBlockEntity(below);
                assert blockEntity != null;
                blockEntity.updateHeight();
                break;
            } else if (stateBelow.getBlock() instanceof RadiatorBeamBlock) {
                below = below.below();
            } else {
                break;
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);

        if (level.getBlockState(pos.below()).getBlock() instanceof AntennaControllerBlock) {
            AntennaControllerBlockEntity antennaControllerBlockEntity = (AntennaControllerBlockEntity) level.getBlockEntity(pos.below());
            assert antennaControllerBlockEntity != null;
            antennaControllerBlockEntity.updateHeight();
        }
        if (level.getBlockState(pos.above()).getBlock() instanceof RadiatorBeamBlock) {
            level.neighborChanged(pos.above(), this, pos);
        }
    }


    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

}
