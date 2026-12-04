package com.testvisuals.modules.world;

import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render3DUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCirclesModule extends Module {
    private final ColorSetting colorStart = addSetting(new ColorSetting("Color A", "Primary ring color", 0xFF7C4DFF));
    private final ColorSetting colorEnd = addSetting(new ColorSetting("Color B", "Secondary gradient color", 0xFF00E5FF));
    private final NumberSetting maxRadius = addSetting(new NumberSetting("Max Radius", "Maximum ring radius", 1.8, 0.6, 4.0, 0.1));
    private final NumberSetting duration = addSetting(new NumberSetting("Duration", "Fade duration in seconds", 1.1, 0.4, 3.0, 0.1));
    private final NumberSetting thickness = addSetting(new NumberSetting("Ring Width", "Glow ribbon width", 0.28, 0.08, 0.8, 0.02));

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCirclesModule() {
        super("JumpCircles", "Expanding, fading glowing rings with customizable gradient under the player on jump.", Category.WORLD, true);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.08) {
            circles.add(new Circle(mc.player.getX(), mc.player.getY() + 0.03, mc.player.getZ()));
        }
        wasOnGround = onGround;
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (circles.isEmpty()) return;

        MatrixStack matrices = context.matrixStack();
        Vec3d camPos = context.camera().getPos();
        long now = System.currentTimeMillis();
        long lifeMs = (long) (duration.getValue() * 1000.0);

        Render3DUtil.setup3DRender(true);
        Iterator<Circle> it = circles.iterator();
        while (it.hasNext()) {
            Circle c = it.next();
            float progress = (float) (now - c.startMs) / lifeMs;
            if (progress >= 1.0f) {
                it.remove();
                continue;
            }

            float eased = AnimationUtil.easeOutCubic(progress);
            float radius = 0.25f + eased * maxRadius.getFloat();
            float alpha = 1.0f - AnimationUtil.smoothStep(progress);

            int colA = ColorUtil.multiplyAlpha(colorStart.getColor(), alpha);
            int colB = ColorUtil.multiplyAlpha(colorEnd.getColor(500), alpha);
            Render3DUtil.drawGlowingRing(matrices, camPos, c.x, c.y, c.z, radius, thickness.getFloat(), colA, colB, 48);
        }
        Render3DUtil.restore3DRender();
    }

    private static class Circle {
        final double x, y, z;
        final long startMs = System.currentTimeMillis();

        Circle(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
