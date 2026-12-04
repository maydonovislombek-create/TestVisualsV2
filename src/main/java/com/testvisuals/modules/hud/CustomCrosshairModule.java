package com.testvisuals.modules.hud;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

public class CustomCrosshairModule extends Module {
    private final ColorSetting crosshairColor = addSetting(new ColorSetting("Crosshair Color", "Main crosshair color", 0xFFF2F5FF));
    private final ColorSetting hitmarkerColor = addSetting(new ColorSetting("Hitmarker Color", "Hitmarker X color", 0xFFFF5252));
    private final NumberSetting lineLength = addSetting(new NumberSetting("Length", "Crosshair line length", 5.0, 2.0, 14.0, 0.5));
    private final NumberSetting thickness = addSetting(new NumberSetting("Thickness", "Crosshair line thickness", 1.5, 0.5, 4.0, 0.25));
    private final NumberSetting baseGap = addSetting(new NumberSetting("Gap", "Base center gap", 3.0, 0.0, 10.0, 0.5));
    private final BooleanSetting centerDot = addSetting(new BooleanSetting("Center Dot", "Draw dot in center", true));
    private final BooleanSetting dynamicExpand = addSetting(new BooleanSetting("Dynamic Expand", "Expand while moving or jumping", true));
    private final BooleanSetting hitmarker = addSetting(new BooleanSetting("Hitmarker", "Show animated X on hit", true));

    private float animatedGap = 3.0f;
    private long lastHitMs = 0L;

    public CustomCrosshairModule() {
        super("CustomCrosshair", "Dynamic expanding crosshair with a crisp animated 'X' hitmarker.", Category.HUD, true);
    }

    @Override
    public void onAttackEntity(Entity target) {
        this.lastHitMs = System.currentTimeMillis();
    }

    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;

        float cx = mc.getWindow().getScaledWidth() * 0.5f;
        float cy = mc.getWindow().getScaledHeight() * 0.5f;

        float targetGap = baseGap.getFloat();
        if (dynamicExpand.isEnabled()) {
            double speed = Math.hypot(mc.player.getVelocity().x, mc.player.getVelocity().z);
            targetGap += (float) Math.min(6.0, speed * 16.0);
            if (!mc.player.isOnGround()) {
                targetGap += 2.5f;
            }
            if (mc.player.handSwinging) {
                targetGap += 2.0f;
            }
        }

        animatedGap = AnimationUtil.damp(animatedGap, targetGap, 14.0f);

        float len = lineLength.getFloat();
        float thick = thickness.getFloat();
        int col = crosshairColor.getColor();

        // Top, Bottom, Left, Right
        Render2DUtil.drawRect(context, cx - thick * 0.5f, cy - animatedGap - len, thick, len, col);
        Render2DUtil.drawRect(context, cx - thick * 0.5f, cy + animatedGap, thick, len, col);
        Render2DUtil.drawRect(context, cx - animatedGap - len, cy - thick * 0.5f, len, thick, col);
        Render2DUtil.drawRect(context, cx + animatedGap, cy - thick * 0.5f, len, thick, col);

        if (centerDot.isEnabled()) {
            Render2DUtil.drawCircle(context, cx, cy, Math.max(1.0f, thick * 0.75f), col);
        }

        if (hitmarker.isEnabled()) {
            long elapsed = System.currentTimeMillis() - lastHitMs;
            if (elapsed < 280L) {
                float progress = elapsed / 280.0f;
                float alpha = 1.0f - AnimationUtil.easeOutCubic(progress);
                float spread = 3.0f + AnimationUtil.easeOutCubic(progress) * 4.0f;
                float arm = 4.5f;
                int hmCol = ColorUtil.multiplyAlpha(hitmarkerColor.getColor(), alpha);

                Render2DUtil.drawLine(context, cx - spread, cy - spread, cx - spread - arm, cy - spread - arm, 1.4f, hmCol);
                Render2DUtil.drawLine(context, cx + spread, cy - spread, cx + spread + arm, cy - spread - arm, 1.4f, hmCol);
                Render2DUtil.drawLine(context, cx - spread, cy + spread, cx - spread - arm, cy + spread + arm, 1.4f, hmCol);
                Render2DUtil.drawLine(context, cx + spread, cy + spread, cx + spread + arm, cy + spread + arm, 1.4f, hmCol);
            }
        }
    }
}
