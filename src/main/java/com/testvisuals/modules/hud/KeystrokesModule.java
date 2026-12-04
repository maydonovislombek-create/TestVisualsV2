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
import net.minecraft.client.option.KeyBinding;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class KeystrokesModule extends Module {
    private final ColorSetting accentColor = addSetting(new ColorSetting("Accent Color", "Active key highlight color", 0xFF7C4DFF));
    private final BooleanSetting showCps = addSetting(new BooleanSetting("Show CPS", "Display LMB/RMB CPS counters", true));
    private final BooleanSetting ripples = addSetting(new BooleanSetting("Click Ripples", "Smooth ripple effect on press", true));
    private final NumberSetting posX = addSetting(new NumberSetting("Pos X", "Horizontal position", 12.0, 0.0, 1200.0, 1.0));
    private final NumberSetting posY = addSetting(new NumberSetting("Pos Y", "Vertical position", 42.0, 0.0, 800.0, 1.0));

    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private final List<Ripple> activeRipples = new ArrayList<>();

    private float wAnim, aAnim, sAnim, dAnim, spaceAnim, lmbAnim, rmbAnim;
    private boolean prevW, prevA, prevS, prevD, prevSpace, prevLmb, prevRmb;

    public KeystrokesModule() {
        super("Keystrokes", "Minimalist animated WASD, Space, and LMB/RMB CPS counter with ripples.", Category.HUD, true);
    }

    public void registerClick(int button) {
        long now = System.currentTimeMillis();
        float x = posX.getFloat();
        float y = posY.getFloat();
        float box = 24.0f;
        float gap = 3.0f;
        float mouseW = (box * 3.0f + gap * 2.0f - gap) * 0.5f;
        float mouseY = y + (box + gap) * 2.0f;

        if (button == 0) {
            leftClicks.add(now);
            if (ripples.isEnabled()) {
                activeRipples.add(new Ripple(x + mouseW * 0.5f, mouseY + 11.0f, mouseW));
            }
        } else if (button == 1) {
            rightClicks.add(now);
            if (ripples.isEnabled()) {
                activeRipples.add(new Ripple(x + mouseW + gap + mouseW * 0.5f, mouseY + 11.0f, mouseW));
            }
        }
    }

    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (mc.player == null) return;

        long now = System.currentTimeMillis();
        leftClicks.removeIf(t -> now - t > 1000L);
        rightClicks.removeIf(t -> now - t > 1000L);

        float x = posX.getFloat();
        float y = posY.getFloat();
        float size = 24.0f;
        float gap = 3.0f;

        boolean wDown = mc.options.forwardKey.isPressed();
        boolean aDown = mc.options.leftKey.isPressed();
        boolean sDown = mc.options.backKey.isPressed();
        boolean dDown = mc.options.rightKey.isPressed();
        boolean spaceDown = mc.options.jumpKey.isPressed();
        boolean lmbDown = mc.options.attackKey.isPressed();
        boolean rmbDown = mc.options.useKey.isPressed();

        if (ripples.isEnabled()) {
            if (wDown && !prevW) activeRipples.add(new Ripple(x + size + gap + size * 0.5f, y + size * 0.5f, size));
            if (aDown && !prevA) activeRipples.add(new Ripple(x + size * 0.5f, y + size + gap + size * 0.5f, size));
            if (sDown && !prevS) activeRipples.add(new Ripple(x + size + gap + size * 0.5f, y + size + gap + size * 0.5f, size));
            if (dDown && !prevD) activeRipples.add(new Ripple(x + (size + gap) * 2 + size * 0.5f, y + size + gap + size * 0.5f, size));
            if (spaceDown && !prevSpace) activeRipples.add(new Ripple(x + (size * 3 + gap * 2) * 0.5f, y + (size + gap) * 2 + 25.0f + 9.0f, size * 3));
        }

        prevW = wDown; prevA = aDown; prevS = sDown; prevD = dDown;
        prevSpace = spaceDown; prevLmb = lmbDown; prevRmb = rmbDown;

        wAnim = AnimationUtil.damp(wAnim, wDown ? 1.0f : 0.0f, 16.0f);
        aAnim = AnimationUtil.damp(aAnim, aDown ? 1.0f : 0.0f, 16.0f);
        sAnim = AnimationUtil.damp(sAnim, sDown ? 1.0f : 0.0f, 16.0f);
        dAnim = AnimationUtil.damp(dAnim, dDown ? 1.0f : 0.0f, 16.0f);
        spaceAnim = AnimationUtil.damp(spaceAnim, spaceDown ? 1.0f : 0.0f, 16.0f);
        lmbAnim = AnimationUtil.damp(lmbAnim, lmbDown ? 1.0f : 0.0f, 16.0f);
        rmbAnim = AnimationUtil.damp(rmbAnim, rmbDown ? 1.0f : 0.0f, 16.0f);

        drawKey(context, getKeyLabel(mc.options.forwardKey, "W"), x + size + gap, y, size, size, wAnim);
        drawKey(context, getKeyLabel(mc.options.leftKey, "A"), x, y + size + gap, size, size, aAnim);
        drawKey(context, getKeyLabel(mc.options.backKey, "S"), x + size + gap, y + size + gap, size, size, sAnim);
        drawKey(context, getKeyLabel(mc.options.rightKey, "D"), x + (size + gap) * 2, y + size + gap, size, size, dAnim);

        float row3Y = y + (size + gap) * 2;
        float totalW = size * 3 + gap * 2;
        float mouseW = (totalW - gap) * 0.5f;
        float mouseH = 22.0f;

        String lmbLabel = showCps.isEnabled() ? "LMB " + leftClicks.size() : "LMB";
        String rmbLabel = showCps.isEnabled() ? "RMB " + rightClicks.size() : "RMB";
        drawKey(context, lmbLabel, x, row3Y, mouseW, mouseH, lmbAnim);
        drawKey(context, rmbLabel, x + mouseW + gap, row3Y, mouseW, mouseH, rmbAnim);

        float spaceY = row3Y + mouseH + gap;
        drawKey(context, "SPACE", x, spaceY, totalW, 16.0f, spaceAnim);

        // Render ripples clipped inside the keystrokes area
        if (!activeRipples.isEmpty()) {
            int accent = accentColor.getColor();
            Render2DUtil.enableScissor(context, x, y, totalW, spaceY + 16.0f - y);
            Iterator<Ripple> it = activeRipples.iterator();
            while (it.hasNext()) {
                Ripple r = it.next();
                float age = (now - r.startMs) / 380.0f;
                if (age >= 1.0f) {
                    it.remove();
                    continue;
                }
                float eased = AnimationUtil.easeOutCubic(age);
                float rad = r.maxRadius * eased;
                int col = ColorUtil.multiplyAlpha(accent, (1.0f - age) * 0.45f);
                Render2DUtil.drawCircle(context, r.cx, r.cy, rad, col);
            }
            Render2DUtil.disableScissor(context);
        }
    }

    private void drawKey(DrawContext context, String label, float x, float y, float w, float h, float pressAnim) {
        int accent = accentColor.getColor();
        int bg = ColorUtil.interpolate(0xC810131C, ColorUtil.withAlpha(accent, 210), pressAnim);
        int border = ColorUtil.interpolate(0x6630384D, accent, pressAnim);

        Render2DUtil.drawRoundedRect(context, x, y, w, h, 5.0f, bg);
        Render2DUtil.drawRoundedOutline(context, x, y, w, h, 5.0f, 1.0f, border, border);

        int textW = mc.textRenderer.getWidth(label);
        int tx = Math.round(x + (w - textW) * 0.5f);
        int ty = Math.round(y + (h - mc.textRenderer.fontHeight) * 0.5f);
        int textColor = ColorUtil.interpolate(0xFFDCE2F2, 0xFFFFFFFF, pressAnim);
        context.drawTextWithShadow(mc.textRenderer, label, tx, ty, textColor);
    }

    private String getKeyLabel(KeyBinding binding, String fallback) {
        String s = binding.getBoundKeyLocalizedText().getString();
        return s.length() <= 2 ? s.toUpperCase() : fallback;
    }

    private static class Ripple {
        final float cx, cy, maxRadius;
        final long startMs = System.currentTimeMillis();

        Ripple(float cx, float cy, float maxRadius) {
            this.cx = cx;
            this.cy = cy;
            this.maxRadius = maxRadius;
        }
    }
}
