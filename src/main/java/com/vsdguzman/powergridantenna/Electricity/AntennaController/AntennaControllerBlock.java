package com.vsdguzman.powergridantenna.Electricity.AntennaController;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBlock;
import org.patryk3211.powergrid.electricity.base.HorizontalElectricBlock;
import org.patryk3211.powergrid.electricity.base.IDecoratedTerminal;
import org.patryk3211.powergrid.electricity.base.TerminalBoundingBox;
import org.patryk3211.powergrid.electricity.info.IHaveElectricProperties;

import java.util.List;

public class AntennaControllerBlock extends HorizontalElectricBlock implements IHaveElectricProperties, EntityBlock {
    public static final int POSITIVE = 0;
    public static final int SIGNAL = 1;
    public static final int FREQUENCY = 2;
    public static final int GROUND = 3;

    public static final VoxelShape SHAPE =
            Shapes.or(
                    Block.box(2, 8, 2, 14, 12, 14),
                    Block.box(0, 0, 0, 16, 8, 16),
                    Block.box(3, 12, 3, 13, 16, 13)
                    );

    private static final TerminalBoundingBox[] TERMINALS = new TerminalBoundingBox[]{
            new TerminalBoundingBox(IDecoratedTerminal.POSITIVE, 0, 8, 2, 2, 10, 4), // positive
            new TerminalBoundingBox(AntennaTerminalTypes.SIGNAL, 0, 8, 5, 2, 10, 7), // signal
            new TerminalBoundingBox(AntennaTerminalTypes.FREQUENCY, 0, 8, 9, 2, 10, 11), // frequency
            new TerminalBoundingBox(IDecoratedTerminal.NEGATIVE, 0, 8, 12, 2, 10, 14) // ground
    };

    public AntennaControllerBlock(Properties properties) {
        super(properties);
        this.setTerminalCollection(horizontalNorthTerminals(this, TERMINALS, SHAPE));
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }


    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new AntennaControllerBlockEntity(blockPos, blockState);
    }

    @Override
    public void appendProperties(ItemStack itemStack, Player player, List<Component> list) {

    }
}
