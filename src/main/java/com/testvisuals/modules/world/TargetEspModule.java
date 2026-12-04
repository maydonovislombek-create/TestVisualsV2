package com.testvisuals.modules.world;

import com.mojang.blaze3d.systems.RenderSystem;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.ModeSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render3DUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class TargetEspModule extends Module {
    private final ModeSetting mode = addSetting(new ModeSetting("Style", "ESP visual style", "Orbs", "Orbs", "Ring"));
    private final ColorSetting colorA = addSetting(new ColorSetting("Color A", "Primary ESP color", 0xFF7C4DFF));
    private final ColorSetting colorB = addSetting(new ColorSetting("Color B", "Secondary ESP color", 0xFF00E5FF));
    private final NumberSetting speed = addSetting(new NumberSetting("Speed", "Orbit/pulse speed", 1.5, 0.5, 4.0, 0.1));
    private final NumberSetting holdSeconds = addSetting(new NumberSetting("Hold Time", "Seconds to track target", 4.0, 1.0, 10.0, 0.5));

    private LivingEntity target;
    private long lastAttackMs = 0L;

    public TargetEspModule() {
        super("TargetESP", "Animated rotating 3D glowing ring or spirit orbs orbiting the attacked target.", Category.WORLD, true);
    }

    @Override
    public void onAttackEntity(Entity entity) {
        if (entity instanceof LivingEntity living && entity != mc.player) {
            this.target = living;
            this.lastAttackMs = System.currentTimeMillis();
        }
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (target == null || !target.isAlive() || target.isRemoved()) return;
        long elapsed = System.currentTimeMillis() - lastAttackMs;
        if (elapsed > (long) (holdSeconds.getValue() * 1000.0)) return;

        float tickDelta = context.tickCounter().getTickDelta(true);
        double tx = AnimationUtil.lerp(target.prevX, target.getX(), tickDelta);
        double ty = AnimationUtil.lerp(target.prevY, target.getY(), tickDelta);
        double tz = AnimationUtil.lerp(target.prevZ, target.getZ(), tickDelta);

        MatrixStack matrices = context.matrixStack();
        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();

        double time = (System.currentTimeMillis() % 100000L) / 1000.0 * speed.getValue();
        float fade = elapsed > (holdSeconds.getValue() * 1000.0 - 400.0)
                ? (float) ((holdSeconds.getValue() * 1000.0 - elapsed) / 400.0)
                : 1.0f;
        fade = AnimationUtil.clamp(fade, 0.0f, 1.0f);

        Render3DUtil.setup3DRender(true);

        if (mode.is("Ring")) {
            double yWave = (Math.sin(time * 2.2) * 0.5 + 0.5) * target.getHeight();
            int cA = ColorUtil.multiplyAlpha(colorA.getColor(), fade);
            int cB = ColorUtil.multiplyAlpha(colorB.getColor(500), fade);
            Render3DUtil.drawGlowingRing(matrices, camPos, tx, ty + yWave, tz, target.getWidth() * 0.95f, 0.24f, cA, cB, 42);
        } else {
            Quaternionf camRot = new Quaternionf(camera.getRotation());
            RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
            int orbCount = 3;
            float orbitRadius = target.getWidth() * 0.95f;
            for (int i = 0; i < orbCount; i++) {
                double phase = time * 2.4 + (Math.PI * 2.0 * i) / orbCount;
                double ox = tx + Math.cos(phase) * orbitRadius;
                double oz = tz + Math.sin(phase) * orbitRadius;
                double oy = ty + target.getHeight() * 0.5 + Math.sin(phase * 1.5) * (target.getHeight() * 0.35);

                int orbCol = ColorUtil.multiplyAlpha(ColorUtil.interpolate(colorA.getColor(), colorB.getColor(600), (float) i / orbCount), fade);

                matrices.push();
                matrices.translate(ox - camPos.x, oy - camPos.y, oz - camPos.z);
                matrices.multiply(camRot);
                Matrix4f mat = matrices.peek().getPositionMatrix();
                BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
                Render3DUtil.putVertex(buf, mat, 0.0f, 0.0f, 0.0f, ColorUtil.multiplyAlpha(0xFFFFFFFF, fade));
                int edge = ColorUtil.multiplyAlpha(orbCol, 0.0f);
                for (int s = 0; s <= 14; s++) {
                    double a = (Math.PI * 2.0 * s) / 14;
                    Render3DUtil.putVertex(buf, mat, (float) Math.cos(a) * 0.18f, (float) Math.sin(a) * 0.18f, 0.0f, edge);
                }
                BufferRenderer.drawWithGlobalProgram(buf.end());
                matrices.pop();
            }
        }

        Render3DUtil.restore3DRender();
    }
}
