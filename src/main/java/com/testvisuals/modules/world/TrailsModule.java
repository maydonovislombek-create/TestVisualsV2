package com.testvisuals.modules.world;

import com.mojang.blaze3d.systems.RenderSystem;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render3DUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TrailsModule extends Module {
    private final ColorSetting colorStart = addSetting(new ColorSetting("Color A", "Trail start color", 0xFF7C4DFF));
    private final ColorSetting colorEnd = addSetting(new ColorSetting("Color B", "Trail end color", 0xFF00E5FF));
    private final NumberSetting lifeSeconds = addSetting(new NumberSetting("Duration", "Trail fade time in seconds", 1.2, 0.3, 3.0, 0.1));
    private final NumberSetting ribbonHeight = addSetting(new NumberSetting("Height", "Ribbon vertical thickness", 0.55, 0.15, 1.6, 0.05));

    private final List<TrailPoint> points = new ArrayList<>();

    public TrailsModule() {
        super("Trails", "Smooth fading 3D glowing motion ribbon following the player's movement path.", Category.WORLD, true);
    }

    @Override
    public void onDisable() {
        points.clear();
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.player == null) return;

        long now = System.currentTimeMillis();
        long maxAgeMs = (long) (lifeSeconds.getValue() * 1000.0);

        float tickDelta = context.tickCounter().getTickDelta(true);
        double px = AnimationUtil.lerp(mc.player.prevX, mc.player.getX(), tickDelta);
        double py = AnimationUtil.lerp(mc.player.prevY, mc.player.getY(), tickDelta) + 0.12;
        double pz = AnimationUtil.lerp(mc.player.prevZ, mc.player.getZ(), tickDelta);

        if (points.isEmpty() || points.get(points.size() - 1).distSq(px, py, pz) > 0.015) {
            points.add(new TrailPoint(px, py, pz, now));
        }

        Iterator<TrailPoint> it = points.iterator();
        while (it.hasNext()) {
            if (now - it.next().timeMs > maxAgeMs) {
                it.remove();
            }
        }

        if (points.size() < 2) return;

        MatrixStack matrices = context.matrixStack();
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Vec3d camPos = context.camera().getPos();
        float h = ribbonHeight.getFloat();

        Render3DUtil.setup3DRender(true);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        int count = points.size();
        for (int i = 0; i < count; i++) {
            TrailPoint pt = points.get(i);
            float age = (float) (now - pt.timeMs) / maxAgeMs;
            float alpha = 1.0f - AnimationUtil.smoothStep(age);
            float t = (float) i / Math.max(1, count - 1);

            int baseCol = ColorUtil.interpolate(colorEnd.getColor(400), colorStart.getColor(), t);
            int botCol = ColorUtil.multiplyAlpha(baseCol, alpha * 0.72f);
            int topCol = ColorUtil.multiplyAlpha(baseCol, 0.0f);

            float rx = (float) (pt.x - camPos.x);
            float ry = (float) (pt.y - camPos.y);
            float rz = (float) (pt.z - camPos.z);

            Render3DUtil.putVertex(buffer, mat, rx, ry, rz, botCol);
            Render3DUtil.putVertex(buffer, mat, rx, ry + h, rz, topCol);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        Render3DUtil.restore3DRender();
    }

    private static class TrailPoint {
        final double x, y, z;
        final long timeMs;

        TrailPoint(double x, double y, double z, long timeMs) {
            this.x = x; this.y = y; this.z = z; this.timeMs = timeMs;
        }

        double distSq(double ox, double oy, double oz) {
            double dx = x - ox;
            double dy = y - oy;
            double dz = z - oz;
            return dx * dx + dy * dy + dz * dz;
        }
    }
}
