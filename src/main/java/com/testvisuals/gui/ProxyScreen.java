package com.testvisuals.gui;

import com.testvisuals.core.ClientSession;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ProxyScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget addressField;
    private boolean enabled;
    private String type;
    private float openAnim = 0.0f;

    public ProxyScreen(Screen parent) {
        super(Text.literal("Смена прокси"));
        this.parent = parent;
        this.enabled = ClientSession.isProxyEnabled();
        this.type = ClientSession.getProxyType();
    }

    @Override
    protected void init() {
        openAnim = 0.0f;
        int boxW = 260;
        int cx = width / 2;
        int cy = height / 2;

        addressField = new TextFieldWidget(textRenderer, cx - boxW / 2 + 16, cy - 22, boxW - 32, 22, Text.literal("IP:Port"));
        addressField.setMaxLength(64);
        if (!ClientSession.getProxyHost().isBlank()) {
            addressField.setText(ClientSession.getProxyHost() + ":" + ClientSession.getProxyPort());
        } else {
            addressField.setText("127.0.0.1:1080");
        }
        addDrawableChild(addressField);
        setInitialFocus(addressField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateFrame();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, Math.min(1.0f, AnimationUtil.getDeltaSeconds() * 12.0f));

        Render2DUtil.drawRect(context, 0, 0, width, height, 0xCC090B10);

        float panelW = 260.0f;
        float panelH = 160.0f;
        float px = (width - panelW) * 0.5f;
        float py = (height - panelH) * 0.5f - 10.0f;

        Render2DUtil.drawGlassPanel(context, px, py, panelW, panelH, 8.0f, 0xFFE53935, 0xFFB71C1C, openAnim);
        String title = "Настройка прокси";
        context.drawTextWithShadow(textRenderer, title, Math.round(px + (panelW - textRenderer.getWidth(title)) * 0.5f), Math.round(py + 12.0f), 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);

        float rowY = py + 88.0f;
        float btnW = (panelW - 40.0f) * 0.5f;
        drawActionButton(context, px + 16.0f, rowY, btnW, 20.0f, enabled ? "Статус: Вкл" : "Статус: Выкл", mouseX, mouseY, enabled ? 0xFF4CAF50 : 0xFF455068);
        drawActionButton(context, px + 24.0f + btnW, rowY, btnW, 20.0f, "Тип: " + type, mouseX, mouseY, 0xFF394258);

        float botY = py + panelH - 34.0f;
        drawActionButton(context, px + 16.0f, botY, btnW, 22.0f, "Сохранить", mouseX, mouseY, 0xFFE53935);
        drawActionButton(context, px + 24.0f + btnW, botY, btnW, 22.0f, "Назад", mouseX, mouseY, 0xFF394258);
    }

    private void drawActionButton(DrawContext context, float x, float y, float w, float h, String text, int mx, int my, int accent) {
        boolean hov = mx >= x && mx <= x + w && my >= y && my <= y + h;
        int bg = hov ? ColorUtil.withAlpha(accent, 210) : 0xB8141824;
        Render2DUtil.drawRoundedRect(context, x, y, w, h, 5.0f, bg);
        Render2DUtil.drawRoundedOutline(context, x, y, w, h, 5.0f, 1.0f, accent, accent);
        context.drawTextWithShadow(textRenderer, text, Math.round(x + (w - textRenderer.getWidth(text)) * 0.5f), Math.round(y + (h - 8.0f) * 0.5f), 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            float panelW = 260.0f;
            float panelH = 160.0f;
            float px = (width - panelW) * 0.5f;
            float py = (height - panelH) * 0.5f - 10.0f;
            float btnW = (panelW - 40.0f) * 0.5f;
            float rowY = py + 88.0f;
            float botY = py + panelH - 34.0f;

            if (isHovered(mouseX, mouseY, px + 16.0f, rowY, btnW, 20.0f)) {
                enabled = !enabled;
                return true;
            }
            if (isHovered(mouseX, mouseY, px + 24.0f + btnW, rowY, btnW, 20.0f)) {
                type = "SOCKS5".equals(type) ? "HTTP" : "SOCKS5";
                return true;
            }
            if (isHovered(mouseX, mouseY, px + 16.0f, botY, btnW, 22.0f)) {
                applyAndClose();
                return true;
            }
            if (isHovered(mouseX, mouseY, px + 24.0f + btnW, botY, btnW, 22.0f)) {
                if (client != null) client.setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void applyAndClose() {
        String raw = addressField.getText().trim();
        String host = raw;
        int port = 1080;
        int colon = raw.lastIndexOf(':');
        if (colon > 0 && colon < raw.length() - 1) {
            host = raw.substring(0, colon);
            try {
                port = Integer.parseInt(raw.substring(colon + 1));
            } catch (NumberFormatException ignored) {
            }
        }
        ClientSession.setProxyHost(host);
        ClientSession.setProxyPort(port);
        ClientSession.setProxyType(type);
        ClientSession.setProxyEnabled(enabled);
        if (client != null) client.setScreen(parent);
    }

    private boolean isHovered(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
