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
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public class TargetHudModule extends Module {
    private final ColorSetting healthColorLeft = addSetting(new ColorSetting("Health Left", "Gradient start color", 0xFF7C4DFF));
    private final ColorSetting healthColorRight = addSetting(new ColorSetting("Health Right", "Gradient end color", 0xFF00E5FF));
    private final ColorSetting absorptionColor = addSetting(new ColorSetting("Absorption Color", "Absorption bar color", 0xFFFFD54F));
    private final BooleanSetting showDistance = addSetting(new BooleanSetting("Show Distance", "Display distance to target", true));
    private final NumberSetting holdSeconds = addSetting(new NumberSetting("Hold Time", "Seconds before hiding", 3.5, 1.0, 10.0, 0.5));
    private final NumberSetting posX = addSetting(new NumberSetting("Pos X", "Card X position", 20.0, 0.0, 1200.0, 1.0));
    private final NumberSetting posY = addSetting(new NumberSetting("Pos Y", "Card Y position", 220.0, 0.0, 800.0, 1.0));

    private PlayerEntity currentTarget;
    private long lastAttackMs = 0L;
    private float popProgress = 0.0f;
    private float animatedHealth = 0.0f;
    private float animatedAbsorption = 0.0f;

    public TargetHudModule() {
        super("TargetHUD", "Smooth pop-in card showing 2D player face, name, distance, and health.", Category.HUD, true);
    }

    @Override
    public void onAttackEntity(Entity target) {
        if (target instanceof PlayerEntity player && target != mc.player) {
            this.currentTarget = player;
            this.lastAttackMs = System.currentTimeMillis();
        }
    }

    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (mc.player == null) return;

        long elapsed = System.currentTimeMillis() - lastAttackMs;
        boolean active = currentTarget != null
                && currentTarget.isAlive()
                && !currentTarget.isRemoved()
                && elapsed < (long) (holdSeconds.getValue() * 1000.0);

        float dt = AnimationUtil.getDeltaSeconds();
        popProgress = AnimationUtil.lerp(popProgress, active ? 1.0f : 0.0f, Math.min(1.0f, dt * 11.0f));
        if (popProgress <= 0.01f || currentTarget == null) {
            return;
        }

        float eased = AnimationUtil.easeOutBack(popProgress);
        float alpha = AnimationUtil.clamp(popProgress, 0.0f, 1.0f);

        float maxHp = Math.max(1.0f, currentTarget.getMaxHealth());
        float hpRatio = AnimationUtil.clamp(currentTarget.getHealth() / maxHp, 0.0f, 1.0f);
        float absRatio = AnimationUtil.clamp(currentTarget.getAbsorptionAmount() / maxHp, 0.0f, 1.0f);

        animatedHealth = AnimationUtil.damp(animatedHealth, hpRatio, 10.0f);
        animatedAbsorption = AnimationUtil.damp(animatedAbsorption, absRatio, 10.0f);

        float cardW = 152.0f;
        float cardH = 48.0f;
        float x = posX.getFloat();
        float y = posY.getFloat();

        context.getMatrices().push();
        float cx = x + cardW * 0.5f;
        float cy = y + cardH * 0.5f;
        context.getMatrices().translate(cx, cy, 0.0f);
        context.getMatrices().scale(eased, eased, 1.0f);
        context.getMatrices().translate(-cx, -cy, 0.0f);

        int cLeft = healthColorLeft.getColor();
        int cRight = healthColorRight.getColor(600);
        Render2DUtil.drawGlassPanel(context, x, y, cardW, cardH, 7.0f, cLeft, cRight, alpha);

        // 2D Player face
        int headX = Math.round(x + 8.0f);
        int headY = Math.round(y + 8.0f);
        if (currentTarget instanceof AbstractClientPlayerEntity clientPlayer) {
            PlayerSkinDrawer.draw(context, clientPlayer.getSkinTextures(), headX, headY, 32);
        } else {
            Render2DUtil.drawRoundedRect(context, headX, headY, 32, 32, 4.0f, ColorUtil.multiplyAlpha(0xFF282E42, alpha));
        }

        String name = currentTarget.getName().getString();
        context.drawTextWithShadow(mc.textRenderer, name, Math.round(x + 46.0f), Math.round(y + 9.0f), ColorUtil.multiplyAlpha(0xFFF5F7FF, alpha));

        String hpText = String.format("%.1f HP", currentTarget.getHealth() + currentTarget.getAbsorptionAmount());
        String subText = showDistance.isEnabled()
                ? String.format("%s  •  %.1fm", hpText, mc.player.distanceTo(currentTarget))
                : hpText;
        context.drawTextWithShadow(mc.textRenderer, subText, Math.round(x + 46.0f), Math.round(y + 20.0f), ColorUtil.multiplyAlpha(0xFFB4BCD0, alpha));

        // Health bar track
        float barX = x + 46.0f;
        float barY = y + 34.0f;
        float barW = cardW - 54.0f;
        float barH = 6.0f;
        Render2DUtil.drawRoundedRect(context, barX, barY, barW, barH, 3.0f, ColorUtil.multiplyAlpha(0x881A1F2E, alpha));

        float fillW = Math.max(barH, barW * animatedHealth);
        if (animatedHealth > 0.005f) {
            int barL = ColorUtil.multiplyAlpha(cLeft, alpha);
            int barR = ColorUtil.multiplyAlpha(cRight, alpha);
            Render2DUtil.drawRoundedGradientRect(context, barX, barY, fillW, barH, 3.0f, barL, barR, barR, barL);
        }

        if (animatedAbsorption > 0.005f) {
            float absW = Math.min(barW, Math.max(4.0f, barW * animatedAbsorption));
            int absCol = ColorUtil.multiplyAlpha(absorptionColor.getColor(), alpha);
            Render2DUtil.drawRoundedRect(context, barX, barY - 3.0f, absW, 2.0f, 1.0f, absCol);
        }

        context.getMatrices().pop();
    }
}
