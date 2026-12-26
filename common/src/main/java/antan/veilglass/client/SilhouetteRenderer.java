package antan.veilglass.client;

import antan.veilglass.config.ClientConfig;
import antan.veilglass.config.Configs;
import antan.veilglass.net.Target;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class SilhouetteRenderer {
    private static final int SEGMENTS = 20;

    private SilhouetteRenderer() {
    }

    public static void render(Camera camera, float partialTick) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || ClientState.shown().isEmpty()) {
            return;
        }
        ClientConfig config = Configs.client();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (ClientState.Shown shown : ClientState.shown()) {
            draw(client, config, buffer, camera, shown, partialTick);
        }
        MeshData mesh = buffer.build();
        if (mesh == null) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void draw(Minecraft client, ClientConfig config, BufferBuilder buffer, Camera camera, ClientState.Shown shown, float partialTick) {
        Target target = shown.target();
        boolean echo = target.kind() == Target.Kind.ECHO;
        Vec3 base = new Vec3(target.x(), target.y(), target.z());
        if (!echo) {
            Entity entity = client.level.getEntity(target.entityId());
            if (entity == null) {
                return;
            }
            base = entity.getPosition(partialTick);
        }
        float time = ClientState.ticks() + partialTick;
        float age = Mth.clamp((time - shown.born()) / 16.0F, 0.0F, 1.0F);
        double alpha = echo ? config.opacity * (1.0F - age)
                : config.opacity * (1.0 - config.pulseIntensity * 0.5 * (1.0 + Math.sin(time * config.pulseSpeed * 2.0)));
        int color = switch (target.kind()) {
            case INFRARED -> ClientConfig.rgb(config.infraredColor, 0xFF7A33);
            case ECHO -> ClientConfig.rgb(config.echoColor, 0x4FD8E0);
            case MARK -> ClientConfig.rgb(config.markColor, 0xFFE04A);
            case FOCUS -> ClientConfig.rgb(config.focusColor, 0xFFFFFF);
        };
        int argb = Mth.clamp((int) (alpha * 255), 1, 255) << 24 | color;
        Vec3 center = base.add(0, target.height() / 2.0, 0).subtract(camera.getPosition());
        float halfWidth = target.width() / 2.0F;
        float height = target.height();
        switch (target.kind()) {
            case ECHO -> ellipse(buffer, camera, center, 0, halfWidth * (1 + age * 2), height / 2 * (1 + age), 0.88F, argb);
            case MARK -> ellipse(buffer, camera, center, height / 2 + 0.3F, 0.18F, 0.18F, 0.55F, argb);
            case FOCUS -> ellipse(buffer, camera, center, height / 2 + 0.3F, 0.3F, 0.3F, 0.85F, argb);
            case INFRARED -> {
                float inner = "OUTLINE".equals(config.style) ? 0.82F : 0.0F;
                ellipse(buffer, camera, center, height * 0.33F, halfWidth * 0.65F, height * 0.16F, inner, argb);
                ellipse(buffer, camera, center, -height * 0.16F, halfWidth, height * 0.34F, inner, argb);
            }
        }
    }

    private static void ellipse(BufferBuilder buffer, Camera camera, Vec3 center, float offset, float rx, float ry, float inner, int argb) {
        for (int i = 0; i < SEGMENTS; i++) {
            float a = Mth.TWO_PI * i / SEGMENTS;
            float b = Mth.TWO_PI * (i + 1) / SEGMENTS;
            vertex(buffer, camera, center, offset, rx * inner, ry * inner, a, argb);
            vertex(buffer, camera, center, offset, rx, ry, a, argb);
            vertex(buffer, camera, center, offset, rx, ry, b, argb);
            if (inner > 0) {
                vertex(buffer, camera, center, offset, rx * inner, ry * inner, a, argb);
                vertex(buffer, camera, center, offset, rx, ry, b, argb);
                vertex(buffer, camera, center, offset, rx * inner, ry * inner, b, argb);
            }
        }
    }

    private static void vertex(BufferBuilder buffer, Camera camera, Vec3 center, float offset, float rx, float ry, float angle, int argb) {
        Vector3f left = camera.getLeftVector();
        Vector3f up = camera.getUpVector();
        float side = Mth.cos(angle) * rx;
        float rise = Mth.sin(angle) * ry;
        buffer.addVertex(
                        (float) center.x + left.x() * side + up.x() * rise,
                        (float) center.y + offset + left.y() * side + up.y() * rise,
                        (float) center.z + left.z() * side + up.z() * rise)
                .setColor(argb);
    }
}
