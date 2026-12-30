package com.vsdguzman.powergridantenna.Collections;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.gui.AllIcons;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.awt.*;

import static com.vsdguzman.powergridantenna.PowerGridAntenna.MODID;

public class ModIcons extends AllIcons {
    public static final ResourceLocation ICON_TEXTURE_ATLAS = ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/icons.png");
    public static final int ATLAS_WIDTH = 32;
    public static final int ATLAS_HEIGHT = 16;

    public static final ModIcons RECEIVER_ICON = new ModIcons(0, 0);
    public static final ModIcons TRANSMITTER_ICON = new ModIcons(1, 0);
    private final int iconX;
    private final int iconY;

    public ModIcons(int x, int y) {
        super(0, 0); // dummy super coords since we override rendering below
        this.iconX = x * 16;
        this.iconY = y * 16;
    }

    @Override
    public void bind() {
        RenderSystem.setShaderTexture(0, ICON_TEXTURE_ATLAS);
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y) {
        graphics.blit(ICON_TEXTURE_ATLAS, x, y, 0, iconX, iconY, 16, 16, ATLAS_WIDTH, ATLAS_HEIGHT);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource buffer, int color) {
        VertexConsumer builder = buffer.getBuffer(RenderType.text(ICON_TEXTURE_ATLAS));
        Matrix4f matrix = ms.last().pose();
        Color rgb = new Color(color);
        int light = LightTexture.FULL_BRIGHT;

        Vec3 v1 = new Vec3(0, 0, 0);
        Vec3 v2 = new Vec3(0, 1, 0);
        Vec3 v3 = new Vec3(1, 1, 0);
        Vec3 v4 = new Vec3(1, 0, 0);

        float u1 = (float) iconX / ATLAS_WIDTH;
        float u2 = (float) (iconX + 16) / ATLAS_WIDTH;
        float vTop = (float) iconY / ATLAS_HEIGHT;
        float vBot = (float) (iconY + 16) / ATLAS_HEIGHT;

        vertex(builder, matrix, v1, rgb, u1, vTop, light);
        vertex(builder, matrix, v2, rgb, u1, vBot, light);
        vertex(builder, matrix, v3, rgb, u2, vBot, light);
        vertex(builder, matrix, v4, rgb, u2, vTop, light);
    }

    private void vertex(VertexConsumer builder, Matrix4f matrix, Vec3 vec, Color rgb, float u, float v, int light) {
        builder.addVertex(matrix, (float) vec.x, (float) vec.y, (float) vec.z)
                .setColor(rgb.getRed(), rgb.getGreen(), rgb.getBlue(), 255)
                .setUv(u, v)
                .setLight(light);
    }
}
