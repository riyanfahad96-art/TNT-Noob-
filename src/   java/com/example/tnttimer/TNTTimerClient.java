package com.example.tnttimer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.TntEntity;
import org.joml.Matrix4f;

public class TNTTimerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || client.player == null) return;

            MatrixStack matrices = context.matrixStack();
            VertexConsumerProvider consumers = context.consumers();
            TextRenderer textRenderer = client.textRenderer;
            float tickDelta = context.tickCounter().getTickDelta(false);

            for (TntEntity tnt : client.world.getEntitiesByClass(TntEntity.class, client.player.getBoundingBox().expand(32), e -> true)) {
                int fuse = tnt.getFuse();
                double seconds = fuse / 20.0;
                String timeText = String.format("%.1fs", seconds);

                double x = tnt.getLerpedPos(tickDelta).x;
                double y = tnt.getLerpedPos(tickDelta).y + tnt.getHeight() + 0.5;
                double z = tnt.getLerpedPos(tickDelta).z;

                matrices.push();
                matrices.translate(x - context.camera().getPos().x, y - context.camera().getPos().y, z - context.camera().getPos().z);
                matrices.multiply(context.camera().getRotation());
                matrices.scale(-0.025f, -0.025f, 0.025f);

                Matrix4f matrix = matrices.peek().getPositionMatrix();
                float bgOpacity = client.options.getTextBackgroundOpacity(0.25f);
                int bgColor = (int)(bgOpacity * 255.0F) << 24;
                float xOffset = -textRenderer.getWidth(timeText) / 2f;
                
                textRenderer.draw(timeText, xOffset, 0, 0xFFFFFF, false, matrix, consumers, TextRenderer.TextLayerType.SEE_THROUGH, bgColor, 0xF000F0);
                matrices.pop();
            }
        });
    }
}
