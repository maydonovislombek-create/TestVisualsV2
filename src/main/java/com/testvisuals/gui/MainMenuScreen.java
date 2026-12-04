package com.testvisuals.gui;

import com.testvisuals.core.ClientSession;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainMenuScreen extends Screen {
    private static final int ACCENT_RED = 0xFFE53935;
    private static final int ACCENT_RED_BRIGHT = 0xFFFF5252;

    private final List<MenuButton> mainButtons = new ArrayList<>();
    private final List<MenuButton> bottomButtons = new ArrayList<>();
    private final List<EmberParticle> particles = new ArrayList<>();
    private final Random random = new Random(2026L);

    private float openAnim = 0.0f;

    public MainMenuScreen() {
        super(Text.literal("T Test"));
    }

    @Override
    protected void init() {
        openAnim = 0.0f;
        mainButtons.clear();
        bottomButtons.clear();

        mainButtons.add(new MenuButton("Мультиплеер", IconType.MULTIPLAYER, () -> {
            if (client != null) client.setScreen(new MultiplayerScreen(this));
        }));
        mainButtons.add(new MenuButton("Одиночная игра", IconType.SINGLEPLAYER, () -> {
            if (client != null) client.setScreen(new SelectWorldScreen(this));
        }));
        mainButtons.add(new MenuButton("Смена никнейма", IconType.NICKNAME, () -> {
            if (client != null) client.setScreen(new NicknameScreen(this));
        }));
        mainButtons.add(new MenuButton("Смена прокси", IconType.PROXY, () -> {
            if (client != null) client.setScreen(new ProxyScreen(this));
        }));

        bottomButtons.add(new MenuButton("Настройки", IconType.SETTINGS, () -> {
            if (client != null) client.setScreen(new OptionsScreen(this, client.options));
        }));
        bottomButtons.add(new MenuButton("Выход", IconType.EXIT, () -> {
            if (client != null) client.scheduleStop();
        }));

        if (particles.isEmpty()) {
            for (int i = 0; i < 42; i++) {
                particles.add(new EmberParticle(
                        random.nextFloat(),
                        random.nextFloat(),
                        0.008f + random.nextFloat() * 0.018f,
                        (random.nextFloat() - 0.5f) * 0.012f,
                        1.0f + random.nextFloat() * 2.0f,
                        random.nextFloat() * 6.28f
                ));
            }
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateFrame();
        float dt = AnimationUtil.getDeltaSeconds();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, Math.min(1.0f, dt * 6.5f));
        float easedOpen = AnimationUtil.easeOutCubic(openAnim);

        renderShaderSavannaBackground(context, dt);
        renderLogo(context, easedOpen);
        renderButtons(context, mouseX, mouseY, dt, easedOpen);
        renderFooterInfo(context, easedOpen);
    }

    private void renderShaderSavannaBackground(DrawContext context, float dt) {
        float w = width;
        float h = height;
        float time = (System.currentTimeMillis() % 100000L) / 1000.0f;

        // 1. Multi-stop sunset sky gradient (deep twilight -> warm crimson -> golden horizon)
        float horizonY = h * 0.62f;
        Render2DUtil.drawGradientRect(context, 0, 0, w, horizonY * 0.55f, 0xFF0E1022, 0xFF14132B, 0xFF4A1D32, 0xFF3E192E);
        Render2DUtil.drawGradientRect(context, 0, horizonY * 0.55f, w, horizonY * 0.45f, 0xFF3E192E, 0xFF4A1D32, 0xFFE67E35, 0xFFD9642E);

        // 2. Glowing Sun & Bloom
        float sunX = w * 0.66f;
        float sunY = horizonY - h * 0.08f;
        for (int i = 6; i >= 1; i--) {
            float rad = 26.0f + i * 24.0f;
            int glow = ColorUtil.withAlpha(0xFFFF9838, Math.round(18.0f * (1.0f - i / 7.5f)));
            Render2DUtil.drawCircle(context, sunX, sunY, rad, glow);
        }
        Render2DUtil.drawCircle(context, sunX, sunY, 24.0f, 0xFFFFE082);
        Render2DUtil.drawCircle(context, sunX, sunY, 15.0f, 0xFFFFF8E1);

        // 3. Volumetric God Rays from sun
        for (int r = 0; r < 5; r++) {
            float sway = (float) Math.sin(time * 0.35 + r * 1.3) * 18.0f;
            float rayX = sunX - 240.0f + r * 115.0f + sway;
            Render2DUtil.drawGradientRect(
                    context, rayX, 0, 56.0f, horizonY + 30.0f,
                    0x00FFB74D, 0x00FFB74D, 0x16FFB74D, 0x08FFB74D
            );
        }

        // 4. Volumetric Clouds lit by sunset
        drawVolumetricCloud(context, w * 0.14f + (float) Math.sin(time * 0.08) * 14.0f, h * 0.16f, 150, 26);
        drawVolumetricCloud(context, w * 0.46f + (float) Math.cos(time * 0.06) * 18.0f, h * 0.12f, 190, 30);
        drawVolumetricCloud(context, w * 0.76f + (float) Math.sin(time * 0.07 + 2.0) * 12.0f, h * 0.22f, 140, 24);

        // 5. Distant savanna hills + volumetric horizon fog
        Render2DUtil.drawRoundedGradientRect(context, -40, horizonY - 26, w * 0.58f, 90, 42, 0xFF3A2424, 0xFF472A24, 0xFF261718, 0xFF261718);
        Render2DUtil.drawRoundedGradientRect(context, w * 0.44f, horizonY - 34, w * 0.64f, 100, 46, 0xFF472A24, 0xFF362022, 0xFF231416, 0xFF231416);
        Render2DUtil.drawGradientRect(context, 0, horizonY - 24, w, 46, 0x00F59E42, 0x00F59E42, 0x48F59E42, 0x48F59E42);

        // 6. Savanna ground + reflective sunset river
        float groundH = h - horizonY;
        Render2DUtil.drawGradientRect(context, 0, horizonY, w, groundH, 0xFF241A15, 0xFF2B1D16, 0xFF0E0B0A, 0xFF100C0B);

        // Reflective river band
        float riverY = horizonY + groundH * 0.26f;
        float riverH = groundH * 0.30f;
        Render2DUtil.drawGradientRect(context, 0, riverY, w, riverH, 0xCC1E1824, 0xCC2A1F28, 0xCC120F18, 0xCC120F18);
        // Sun reflection shimmer on water
        for (int s = 0; s < 14; s++) {
            float ry = riverY + (s / 14.0f) * riverH;
            float rw = 42.0f + s * 6.0f + (float) Math.sin(time * 2.5 + s) * 10.0f;
            float rx = sunX - rw * 0.5f + (float) Math.cos(time * 1.8 + s) * 6.0f;
            int reflCol = ColorUtil.withAlpha(0xFFFFB74D, 55 - s * 3);
            Render2DUtil.drawRoundedRect(context, rx, ry, rw, 2.5f, 1.2f, reflCol);
        }

        // 7. Acacia-style savanna trees (silhouettes with warm rim)
        drawAcaciaTree(context, w * 0.11f, horizonY + 18.0f, 1.05f);
        drawAcaciaTree(context, w * 0.23f, horizonY + 8.0f, 0.72f);
        drawAcaciaTree(context, w * 0.84f, horizonY + 14.0f, 1.15f);

        // 8. Floating glowing air particles
        for (EmberParticle p : particles) {
            p.y -= p.speedY * dt;
            p.x += p.speedX * dt;
            if (p.y < -0.05f) {
                p.y = 1.05f;
                p.x = random.nextFloat();
            }
            float px = p.x * w;
            float py = p.y * h;
            float pulse = 0.55f + 0.45f * (float) Math.sin(time * 2.6f + p.phase);
            int glowCol = ColorUtil.multiplyAlpha(0xFFFFB74D, pulse * 0.45f);
            int coreCol = ColorUtil.multiplyAlpha(0xFFFFF3E0, pulse * 0.85f);
            Render2DUtil.drawCircle(context, px, py, p.size * 2.2f, glowCol);
            Render2DUtil.drawCircle(context, px, py, p.size, coreCol);
        }

        // 9. Cinematic dark vignette around edges
        Render2DUtil.drawGradientRect(context, 0, 0, w, h * 0.24f, 0xAA05060A, 0xAA05060A, 0x0005060A, 0x0005060A);
        Render2DUtil.drawGradientRect(context, 0, h * 0.72f, w, h * 0.28f, 0x0005060A, 0x0005060A, 0xCC05060A, 0xCC05060A);
        Render2DUtil.drawGradientRect(context, 0, 0, w * 0.16f, h, 0x9905060A, 0x0005060A, 0x0005060A, 0x9905060A);
        Render2DUtil.drawGradientRect(context, w * 0.84f, 0, w * 0.16f, h, 0x0005060A, 0x9905060A, 0x9905060A, 0x0005060A);
    }

    private void drawVolumetricCloud(DrawContext context, float x, float y, float w, float h) {
        Render2DUtil.drawRoundedGradientRect(context, x, y, w, h, h * 0.5f, 0x44FFD0A8, 0x38FFAB76, 0x55E67E45, 0x44D9643A);
        Render2DUtil.drawRoundedGradientRect(context, x + w * 0.18f, y - h * 0.38f, w * 0.58f, h * 0.85f, h * 0.4f, 0x4CEAE0FF, 0x38FFD0A8, 0x44FFAB76, 0x44FFAB76);
    }

    private void drawAcaciaTree(DrawContext context, float x, float groundY, float scale) {
        float trunkH = 38.0f * scale;
        float trunkW = 5.0f * scale;
        Render2DUtil.drawRect(context, x - trunkW * 0.5f, groundY - trunkH, trunkW, trunkH, 0xFF16100F);
        Render2DUtil.drawRoundedGradientRect(
                context,
                x - 30.0f * scale, groundY - trunkH - 10.0f * scale,
                60.0f * scale, 13.0f * scale, 6.0f * scale,
                0xFF281915, 0xFF2D1C16, 0xFF140D0C, 0xFF140D0C
        );
    }

    private void renderLogo(DrawContext context, float alpha) {
        float centerX = width * 0.5f;
        float logoY = height * 0.21f;

        // Red "T" badge + bold "Test" text with soft red glow
        float badgeSize = 26.0f;
        String word = "Test";
        float wordScale = 2.15f;
        float wordW = textRenderer.getWidth(word) * wordScale;
        float totalW = badgeSize + 10.0f + wordW;
        float startX = centerX - totalW * 0.5f;

        // Soft outer red glow behind badge & title
        Render2DUtil.drawSoftGlow(context, startX, logoY, badgeSize, badgeSize, 6.0f, 8.0f,
                ColorUtil.multiplyAlpha(ACCENT_RED, alpha), ColorUtil.multiplyAlpha(ACCENT_RED_BRIGHT, alpha));
        Render2DUtil.drawRoundedGradientRect(
                context, startX, logoY, badgeSize, badgeSize, 6.0f,
                ColorUtil.multiplyAlpha(ACCENT_RED_BRIGHT, alpha),
                ColorUtil.multiplyAlpha(ACCENT_RED, alpha),
                ColorUtil.multiplyAlpha(0xFFB71C1C, alpha),
                ColorUtil.multiplyAlpha(ACCENT_RED, alpha)
        );
        // Geometric "T" inside badge
        Render2DUtil.drawRect(context, startX + 6.0f, logoY + 6.0f, 14.0f, 3.2f, ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha));
        Render2DUtil.drawRect(context, startX + 11.4f, logoY + 9.0f, 3.2f, 11.0f, ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha));

        // Bold "Test" with red glow shadow
        context.getMatrices().push();
        context.getMatrices().translate(startX + badgeSize + 10.0f, logoY + 3.5f, 0.0f);
        context.getMatrices().scale(wordScale, wordScale, 1.0f);
        context.drawText(textRenderer, word, 1, 1, ColorUtil.multiplyAlpha(0xAAFF2A2A, alpha), false);
        context.drawTextWithShadow(textRenderer, word, 0, 0, ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha));
        context.getMatrices().pop();
    }

    private void renderButtons(DrawContext context, int mouseX, int mouseY, float dt, float alpha) {
        float btnW = 206.0f;
        float btnH = 27.0f;
        float gap = 7.0f;
        float startX = (width - btnW) * 0.5f;
        float startY = height * 0.34f;

        float curY = startY;
        for (MenuButton btn : mainButtons) {
            renderGlassMenuButton(context, btn, startX, curY, btnW, btnH, mouseX, mouseY, dt, alpha);
            curY += btnH + gap;
        }

        float smallW = (btnW - gap) * 0.5f;
        float smallH = 25.0f;
        renderGlassMenuButton(context, bottomButtons.get(0), startX, curY + 2.0f, smallW, smallH, mouseX, mouseY, dt, alpha);
        renderGlassMenuButton(context, bottomButtons.get(1), startX + smallW + gap, curY + 2.0f, smallW, smallH, mouseX, mouseY, dt, alpha);
    }

    private void renderGlassMenuButton(
            DrawContext context, MenuButton btn,
            float x, float y, float w, float h,
            int mouseX, int mouseY, float dt, float alpha
    ) {
        btn.x = x; btn.y = y; btn.w = w; btn.h = h;
        boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
        btn.hoverAnim = AnimationUtil.lerp(btn.hoverAnim, hovered ? 1.0f : 0.0f, Math.min(1.0f, dt * 14.0f));

        float scale = 1.0f + 0.022f * btn.hoverAnim;
        context.getMatrices().push();
        float cx = x + w * 0.5f;
        float cy = y + h * 0.5f;
        context.getMatrices().translate(cx, cy, 0.0f);
        context.getMatrices().scale(scale, scale, 1.0f);
        context.getMatrices().translate(-cx, -cy, 0.0f);

        // Soft drop shadow + red hover glow
        if (btn.hoverAnim > 0.02f) {
            int glowCol = ColorUtil.multiplyAlpha(ACCENT_RED, btn.hoverAnim * 0.75f * alpha);
            Render2DUtil.drawSoftGlow(context, x, y, w, h, 7.0f, 6.0f, glowCol, glowCol);
        }

        int bgCol = ColorUtil.interpolate(
                ColorUtil.multiplyAlpha(0xB80E1118, alpha),
                ColorUtil.multiplyAlpha(0xCC241216, alpha),
                btn.hoverAnim
        );
        int borderCol = ColorUtil.interpolate(
                ColorUtil.multiplyAlpha(0x55FFFFFF, alpha),
                ColorUtil.multiplyAlpha(ACCENT_RED_BRIGHT, alpha),
                btn.hoverAnim
        );

        Render2DUtil.drawRoundedRect(context, x, y, w, h, 7.0f, bgCol);
        Render2DUtil.drawRoundedOutline(context, x, y, w, h, 7.0f, 1.0f, borderCol, borderCol);

        // Red left icon
        drawButtonIcon(context, btn.icon, x + 13.0f, y + h * 0.5f, ColorUtil.multiplyAlpha(ACCENT_RED_BRIGHT, alpha));

        // White Russian label
        int textX = Math.round(x + 28.0f + btn.hoverAnim * 2.0f);
        int textY = Math.round(y + (h - textRenderer.fontHeight) * 0.5f);
        context.drawTextWithShadow(textRenderer, btn.label, textX, textY, ColorUtil.multiplyAlpha(0xFFFFFFFF, alpha));

        context.getMatrices().pop();
    }

    private void drawButtonIcon(DrawContext context, IconType type, float cx, float cy, int color) {
        switch (type) {
            case MULTIPLAYER -> {
                Render2DUtil.drawCircle(context, cx, cy, 4.2f, ColorUtil.multiplyAlpha(color, 0.25f));
                Render2DUtil.drawCircle(context, cx - 1.5f, cy - 1.0f, 1.6f, color);
                Render2DUtil.drawCircle(context, cx + 1.8f, cy + 1.2f, 1.4f, color);
            }
            case SINGLEPLAYER -> {
                Render2DUtil.drawRoundedRect(context, cx - 4.0f, cy - 4.0f, 8.0f, 8.0f, 2.0f, color);
            }
            case NICKNAME -> {
                Render2DUtil.drawCircle(context, cx, cy - 2.2f, 2.1f, color);
                Render2DUtil.drawRoundedRect(context, cx - 3.6f, cy + 0.8f, 7.2f, 3.4f, 1.7f, color);
            }
            case PROXY -> {
                Render2DUtil.drawRoundedRect(context, cx - 4.0f, cy - 4.2f, 8.0f, 3.0f, 1.0f, color);
                Render2DUtil.drawRoundedRect(context, cx - 4.0f, cy + 0.8f, 8.0f, 3.0f, 1.0f, color);
            }
            case SETTINGS -> {
                Render2DUtil.drawCircle(context, cx, cy, 3.8f, color);
                Render2DUtil.drawCircle(context, cx, cy, 1.5f, 0xFF11131A);
            }
            case EXIT -> {
                Render2DUtil.drawLine(context, cx - 3.2f, cy - 3.2f, cx + 3.2f, cy + 3.2f, 1.8f, color);
                Render2DUtil.drawLine(context, cx + 3.2f, cy - 3.2f, cx - 3.2f, cy + 3.2f, 1.8f, color);
            }
        }
    }

    private void renderFooterInfo(DrawContext context, float alpha) {
        String leftText = "T Test Client - Minecraft 1.21.4";
        context.drawTextWithShadow(textRenderer, leftText, 12, height - 18, ColorUtil.multiplyAlpha(0xFFD8DEE9, alpha));

        String rightText = "Ник: " + ClientSession.getDisplayNickname() + "  •  " + ClientSession.getProxyStatusText();
        int rw = textRenderer.getWidth(rightText);
        context.drawTextWithShadow(textRenderer, rightText, width - rw - 12, height - 18, ColorUtil.multiplyAlpha(0xFFD8DEE9, alpha));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (MenuButton btn : mainButtons) {
                if (btn.isHovered(mouseX, mouseY)) {
                    btn.action.run();
                    return true;
                }
            }
            for (MenuButton btn : bottomButtons) {
                if (btn.isHovered(mouseX, mouseY)) {
                    btn.action.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private enum IconType {
        MULTIPLAYER, SINGLEPLAYER, NICKNAME, PROXY, SETTINGS, EXIT
    }

    private static class MenuButton {
        final String label;
        final IconType icon;
        final Runnable action;
        float x, y, w, h;
        float hoverAnim = 0.0f;

        MenuButton(String label, IconType icon, Runnable action) {
            this.label = label;
            this.icon = icon;
            this.action = action;
        }

        boolean isHovered(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private static class EmberParticle {
        float x, y, speedY, speedX, size, phase;

        EmberParticle(float x, float y, float speedY, float speedX, float size, float phase) {
            this.x = x; this.y = y;
            this.speedY = speedY; this.speedX = speedX;
            this.size = size; this.phase = phase;
        }
    }
}
