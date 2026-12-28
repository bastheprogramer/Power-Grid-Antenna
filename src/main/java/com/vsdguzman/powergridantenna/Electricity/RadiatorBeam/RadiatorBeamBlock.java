package com.vsdguzman.powergridantenna.Electricity.RadiatorBeam;

import com.vsdguzman.powergridantenna.Electricity.AntennaController.AntennaControllerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
        if (bottomBlockState.getBlock() instanceof AntennaControllerBlock) {
            // if the block below is an AntennaControllerBlock, set the CONNECTED property to true
            level.setBlock(pos, state.setValue(RadiatorBeamBlock.CONNECTED, true), 3);
        }
        else if (bottomBlockState.getBlock() instanceof RadiatorBeamBlock) {
            // if the block below is a RadiatorBeamBlock, check if it is connected to an AntennaControllerBlock
            if (bottomBlockState.getValue(RadiatorBeamBlock.CONNECTED)) {
                level.setBlock(pos, state.setValue(RadiatorBeamBlock.CONNECTED, true), 3);
            }
        }
        else {
            // if the block below is neither an AntennaControllerBlock nor a RadiatorBeamBlock, set the CONNECTED property to false
            level.setBlock(pos, state.setValue(RadiatorBeamBlock.CONNECTED, false), 3);
        }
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
