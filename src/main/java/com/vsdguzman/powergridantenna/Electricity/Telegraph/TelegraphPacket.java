package com.vsdguzman.powergridantenna.Electricity.Telegraph;

import com.vsdguzman.powergridantenna.Collections.ModBlocks;
import com.vsdguzman.powergridantenna.PowerGridAntenna;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record TelegraphPacket(BlockPos pos, boolean pressed) implements CustomPacketPayload {

    public static final Type<TelegraphPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(PowerGridAntenna.MODID, "telegraph_key")
    );

    public static final StreamCodec<ByteBuf, TelegraphPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, TelegraphPacket::pos,
            ByteBufCodecs.BOOL, TelegraphPacket::pressed,
            TelegraphPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TelegraphPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;

            Level level = player.level();
            BlockPos pos = packet.pos();

            // Basic safety checks (loaded chunk, close enough, right block)
            if (!level.isLoaded(pos) || !player.blockPosition().closerThan(pos, 6.0)) return;

            BlockEntity block = level.getBlockEntity(pos);
            if (!(block instanceof TelegraphBlockEntity telegraphBlockEntity)) return;

            telegraphBlockEntity.setState(packet.pressed());
        });
    }
}