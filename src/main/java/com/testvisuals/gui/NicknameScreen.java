package com.testvisuals.gui;

import com.testvisuals.core.ClientSession;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class NicknameScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget nameField;
    private float openAnim = 0.0f;

    public NicknameScreen(Screen parent) {
        super(Text.literal("Смена никнейма"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        openAnim = 0.0f;
        int boxW = 240;
        int cx = width / 2;
        int cy = height / 2;

        nameField = new TextFieldWidget(textRenderer, cx - boxW / 2 + 16, cy - 10, boxW - 32, 22, Text.literal("Никнейм"));
        nameField.setMaxLength(16);
        nameField.setText(ClientSession.getDisplayNickname());
        addDrawableChild(nameField);
        setInitialFocus(nameField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateFrame();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, Math.min(1.0f, AnimationUtil.getDeltaSeconds() * 12.0f));

        Render2DUtil.drawRect(context, 0, 0, width, height, 0xCC090B10);

        float panelW = 240.0f;
        float panelH = 128.0f;
        float px = (width - panelW) * 0.5f;
        float py = (height - panelH) * 0.5f - 10.0f;

        Render2DUtil.drawGlassPanel(context, px, py, panelW, panelH, 8.0f, 0xFFE53935, 0xFFB71C1C, openAnim);
        String title = "Смена никнейма";
        context.drawTextWithShadow(textRenderer, title, Math.round(px + (panelW - textRenderer.getWidth(title)) * 0.5f), Math.round(py + 12.0f), 0xFFFFFFFF);

        super.render(context, mouseX, mouseY, delta);

        // Save & Back buttons
        float btnW = (panelW - 40.0f) * 0.5f;
        float btnY = py + panelH - 34.0f;
        drawActionButton(context, px + 16.0f, btnY, btnW, 22.0f, "Применить", mouseX, mouseY, 0xFFE53935);
        drawActionButton(context, px + 24.0f + btnW, btnY, btnW, 22.0f, "Назад", mouseX, mouseY, 0xFF394258);
    }

    private void drawActionButton(DrawContext context, float x, float y, float w, float h, String text, int mx, int my, int accent) {
        boolean hov = mx >= x && mx <= x + w && my >= y && my <= y + h;
        int bg = hov ? ColorUtil.withAlpha(accent, 210) : 0xB8141824;
        Render2DUtil.drawRoundedRect(context, x, y, w, h, 5.0f, bg);
        Render2DUtil.drawRoundedOutline(context, x, y, w, h, 5.0f, 1.0f, accent, accent);
        context.drawTextWithShadow(textRenderer, text, Math.round(x + (w - textRenderer.getWidth(text)) * 0.5f), Math.round(y + 7.0f), 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            float panelW = 240.0f;
            float panelH = 128.0f;
            float px = (width - panelW) * 0.5f;
            float py = (height - panelH) * 0.5f - 10.0f;
            float btnW = (panelW - 40.0f) * 0.5f;
            float btnY = py + panelH - 34.0f;

            if (mouseX >= px + 16.0f && mouseX <= px + 16.0f + btnW && mouseY >= btnY && mouseY <= btnY + 22.0f) {
                ClientSession.setCustomNickname(nameField.getText());
                if (client != null) client.setScreen(parent);
                return true;
            }
            if (mouseX >= px + 24.0f + btnW && mouseX <= px + 24.0f + btnW * 2 && mouseY >= btnY && mouseY <= btnY + 22.0f) {
                if (client != null) client.setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
