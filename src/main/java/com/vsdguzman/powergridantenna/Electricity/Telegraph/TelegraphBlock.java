
package com.vsdguzman.powergridantenna.Electricity.Telegraph;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.HorizontalElectricBlock;
import org.patryk3211.powergrid.electricity.base.IDecoratedTerminal;
import org.patryk3211.powergrid.electricity.base.TerminalBoundingBox;
import org.patryk3211.powergrid.electricity.info.IHaveElectricProperties;

import java.util.List;

public class TelegraphBlock extends HorizontalElectricBlock
        implements IHaveElectricProperties, EntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(5, 0, 4, 11, 1, 12),
            Block.box(7, 2, 5, 9, 3, 12),
            Block.box(7, 1, 10, 9, 2, 12),

            // Pins
            Block.box(7, 0, 3, 9, 1, 4),
            Block.box(7, 0, 12, 9, 1, 13)
    );

    private static final VoxelShaper SHAPER =
            VoxelShaper.forHorizontal(SHAPE, Direction.NORTH);

    private static final TerminalBoundingBox[] TERMINALS = {
            new TerminalBoundingBox(
                    IDecoratedTerminal.CONNECTOR,
                    7, 0, 3, 9, 1, 4
            ),
            new TerminalBoundingBox(
                    IDecoratedTerminal.CONNECTOR,
                    7, 0, 12, 9, 1, 13
            )
    };

    public TelegraphBlock(Properties properties) {
        super(properties);

        setTerminalCollection(
                horizontalNorthTerminals(this, TERMINALS, SHAPE)
        );
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPER.get(state.getValue(HORIZONTAL_FACING));
    }

    @Override
    public VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPER.get(state.getValue(HORIZONTAL_FACING));
    }

    @Nullable
    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(
            BlockPos pos,
            BlockState state
    ) {
        return new TelegraphBlockEntity(pos, state);
    }

    @Override
    public void appendProperties(
            ItemStack stack,
            Player player,
            List<Component> tooltip
    ) {
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (level.isClientSide) {
            TelegraphClientHandler.toggle(pos);
        }

        return InteractionResult.SUCCESS;
    }
}
