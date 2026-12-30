package com.vsdguzman.powergridantenna.Electricity.Telegraph;

import com.mojang.blaze3d.platform.InputConstants;
import com.vsdguzman.powergridantenna.Collections.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public class TelegraphClientHandler {
    private static BlockPos telegraphPos = null;
    private static boolean wasSpacePressed = false;

    public static void toggle(BlockPos pos) {
        if (pos.equals(telegraphPos)) {
            deactivate();
            return;
        }
        // Switch cleanly if activating a different telegraph
        deactivate();
        telegraphPos = pos;
        wasSpacePressed = false;
    }

    public static void deactivate() {
        if (telegraphPos != null) {
            if (wasSpacePressed) {
                sendKeyPacket(telegraphPos, false); // release key on exit
            }
            telegraphPos = null;
            wasSpacePressed = false;
        }
    }

    public static boolean isActive() {
        return telegraphPos != null;
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || telegraphPos == null) {
            deactivate();
            return;
        }

        // Release if player opens chat/inventory/pause menu, walks away, or block breaks
        if (mc.screen != null
                || !mc.player.blockPosition().closerThan(telegraphPos, 5.0)
                || !mc.level.getBlockState(telegraphPos).is(ModBlocks.TELEGRAPH.get())) {
            deactivate();
            return;
        }

        boolean isSpaceDown = InputConstants.isKeyDown(
                mc.getWindow().getWindow(),
                GLFW.GLFW_KEY_SPACE
        );

        if (isSpaceDown != wasSpacePressed) {
            wasSpacePressed = isSpaceDown;
            sendKeyPacket(telegraphPos, isSpaceDown);
        }
    }

    public static void onMovementInput(Input input) {
        if (telegraphPos != null) {
            input.jumping = false; // prevent hopping while keying
        }
    }

    private static void sendKeyPacket(BlockPos pos, boolean pressed) {
        // Send your serverbound packet here (e.g. PacketDistributor.sendToServer(...))
        TelegraphPacket telegraphPacket = new TelegraphPacket(pos, pressed);

        PacketDistributor.sendToServer(telegraphPacket);
    }
}