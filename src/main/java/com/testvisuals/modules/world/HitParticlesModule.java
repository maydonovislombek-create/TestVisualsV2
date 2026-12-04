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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class HitParticlesModule extends Module {
    private final ModeSetting shape = addSetting(new ModeSetting("Shape", "Particle geometry", "Orb", "Orb", "Star"));
    private final ColorSetting colorA = addSetting(new ColorSetting("Color A", "Primary particle color", 0xFF7C4DFF));
    private final ColorSetting colorB = addSetting(new ColorSetting("Color B", "Secondary particle color", 0xFF00E5FF));
    private final NumberSetting amount = addSetting(new NumberSetting("Amount", "Particles spawned per hit", 16.0, 4.0, 40.0, 1.0));
    private final NumberSetting size = addSetting(new NumberSetting("Size", "Particle size", 0.14, 0.05, 0.4, 0.01));
    private final NumberSetting gravity = addSetting(new NumberSetting("Gravity", "Downward acceleration", 1.2, 0.2, 3.0, 0.1));

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    public HitParticlesModule() {
        super("HitParticles", "Glowing 3D orb/star particles with gravity, bounce, and fade-out physics.", Category.WORLD, true);
    }

    @Override
    public void onAttackEntity(Entity target) {
        if (mc.world == null || target == null) return;
        double cx = target.getX();
        double cy = target.getY() + target.getHeight() * 0.55;
        double cz = target.getZ();

        int count = amount.getInt();
        for (int i = 0; i < count; i++) {
            double vx = (random.nextDouble() - 0.5) * 0.26;
            double vy = random.nextDouble() * 0.18 + 0.04;
            double vz = (random.nextDouble() - 0.5) * 0.26;
            int col = ColorUtil.interpolate(colorA.getColor(), colorB.getColor(400), random.nextFloat());
            particles.add(new Particle(cx, cy, cz, vx, vy, vz, col));
        }
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (particles.isEmpty() || mc.world == null) return;

        float dt = AnimationUtil.getDeltaSeconds();
        float g = gravity.getFloat() * 0.018f;
        float rad = size.getFloat();
        boolean starMode = shape.is("Star");

        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();
        Quaternionf camRot = new Quaternionf(camera.getRotation());
        MatrixStack matrices = context.matrixStack();

        Render3DUtil.setup3DRender(true);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        long now = System.currentTimeMillis();
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            float age = (now - p.startMs) / 1400.0f;
            if (age >= 1.0f) {
                it.remove();
                continue;
            }

            // Physics step scaled by delta time
            float step = dt * 32.0f;
            p.vy -= g * step;
            double nx = p.x + p.vx * step;
            double ny = p.y + p.vy * step;
            double nz = p.z + p.vz * step;

            BlockPos below = BlockPos.ofFloored(nx, ny - 0.05, nz);
            if (!mc.world.getBlockState(below).isAir() && p.vy < 0) {
                p.vy = -p.vy * 0.55;
                p.vx *= 0.82;
                p.vz *= 0.82;
                ny = below.getY() + 1.05;
            }
            p.x = nx;
            p.y = ny;
            p.z = nz;

            float alpha = 1.0f - AnimationUtil.smoothStep(age);
            int col = ColorUtil.multiplyAlpha(p.color, alpha);
            int coreCol = ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha * 0.9f);

            matrices.push();
            matrices.translate(p.x - camPos.x, p.y - camPos.y, p.z - camPos.z);
            matrices.multiply(camRot);
            Matrix4f mat = matrices.peek().getPositionMatrix();

            if (starMode) {
                drawStar(mat, rad, col, coreCol);
            } else {
                drawOrb(mat, rad, col, coreCol);
            }
            matrices.pop();
        }

        Render3DUtil.restore3DRender();
    }

    private void drawOrb(Matrix4f mat, float r, int outerCol, int coreCol) {
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        Render3DUtil.putVertex(buf, mat, 0.0f, 0.0f, 0.0f, coreCol);
        int edge = ColorUtil.multiplyAlpha(outerCol, 0.0f);
        int segs = 12;
        for (int i = 0; i <= segs; i++) {
            double a = (Math.PI * 2.0 * i) / segs;
            Render3DUtil.putVertex(buf, mat, (float) Math.cos(a) * r, (float) Math.sin(a) * r, 0.0f, edge);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private void drawStar(Matrix4f mat, float r, int outerCol, int coreCol) {
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        Render3DUtil.putVertex(buf, mat, 0.0f, 0.0f, 0.0f, coreCol);
        int pts = 8;
        for (int i = 0; i <= pts; i++) {
            double a = (Math.PI * 2.0 * i) / pts;
            float rad = (i % 2 == 0) ? r * 1.25f : r * 0.4f;
            int c = (i % 2 == 0) ? ColorUtil.multiplyAlpha(outerCol, 0.15f) : outerCol;
            Render3DUtil.putVertex(buf, mat, (float) Math.cos(a) * rad, (float) Math.sin(a) * rad, 0.0f, c);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static class Particle {
        double x, y, z, vx, vy, vz;
        final int color;
        final long startMs = System.currentTimeMillis();

        Particle(double x, double y, double z, double vx, double vy, double vz, int color) {
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.color = color;
        }
    }
}
