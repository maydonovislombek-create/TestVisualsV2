package com.testvisuals.gui;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.ConfigManager;
import com.testvisuals.core.ModeSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.ModuleManager;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.core.Setting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClickGuiScreen extends Screen {
    public enum GuiTheme {
        HYTALE("Hytale", 0xFFE8B954, 0xFF38BDF8, 0xD80D121D, 0xC8141B29),
        CRIMSON("T Test", 0xFFE53935, 0xFFFF7043, 0xD80F1016, 0xC8181922),
        ARCANE("Arcane", 0xFF7C4DFF, 0xFF00E5FF, 0xD80E111B, 0xC8151A28);

        final String name;
        final int primary;
        final int secondary;
        final int bgOuter;
        final int bgCard;

        GuiTheme(String name, int primary, int secondary, int bgOuter, int bgCard) {
            this.name = name;
            this.primary = primary;
            this.secondary = secondary;
            this.bgOuter = bgOuter;
            this.bgCard = bgCard;
        }
    }

    private static final float WIN_W = 540.0f;
    private static final float WIN_H = 340.0f;
    private static final float SIDEBAR_W = 124.0f;

    private float winX = -1.0f;
    private float winY = -1.0f;
    private boolean draggingWindow = false;
    private float dragOffX, dragOffY;

    private Category selectedCategory = Category.HUD;
    private GuiTheme currentTheme = GuiTheme.HYTALE;
    private String searchQuery = "";
    private boolean searchFocused = false;
    private float scrollOffset = 0.0f;
    private float targetScroll = 0.0f;
    private float maxScroll = 0.0f;

    private final Map<Module, Boolean> expandedModules = new HashMap<>();
    private final Map<Module, Float> expandAnims = new HashMap<>();

    private NumberSetting draggingSlider = null;
    private float sliderX, sliderW;

    private ColorSetting activeColorSetting = null;
    private int colorDragMode = 0;
    private float pickerX, pickerY;

    private Module bindingModule = null;
    private float openAnim = 0.0f;

    public ClickGuiScreen() {
        super(Text.literal("T Test ClickGUI"));
    }

    @Override
    protected void init() {
        openAnim = 0.0f;
        if (winX < 0 || winY < 0) {
            winX = (width - WIN_W) * 0.5f;
            winY = (height - WIN_H) * 0.5f;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        ConfigManager.getInstance().save();
        super.close();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateFrame();
        float dt = AnimationUtil.getDeltaSeconds();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, Math.min(1.0f, dt * 11.0f));
        float easedOpen = AnimationUtil.easeOutBack(openAnim);
        scrollOffset = AnimationUtil.lerp(scrollOffset, targetScroll, Math.min(1.0f, dt * 14.0f));

        // Frosted blur backdrop + translucent dark tint (modern 1.21 Russian client style)
        try {
            this.applyBlur();
        } catch (IllegalStateException ignored) {
        }
        Render2DUtil.drawRect(context, 0, 0, width, height, ColorUtil.multiplyAlpha(0x66060912, openAnim));

        if (draggingWindow) {
            winX = AnimationUtil.clamp(mouseX - dragOffX, 8.0f, Math.max(8.0f, width - WIN_W - 8.0f));
            winY = AnimationUtil.clamp(mouseY - dragOffY, 8.0f, Math.max(8.0f, height - WIN_H - 8.0f));
        }
        if (draggingSlider != null) {
            updateSlider(mouseX);
        }
        if (activeColorSetting != null && colorDragMode != 0) {
            updateColorPicker(mouseX, mouseY);
        }

        context.getMatrices().push();
        float cx = winX + WIN_W * 0.5f;
        float cy = winY + WIN_H * 0.5f;
        context.getMatrices().translate(cx, cy, 0.0f);
        context.getMatrices().scale(0.93f + 0.07f * easedOpen, 0.93f + 0.07f * easedOpen, 1.0f);
        context.getMatrices().translate(-cx, -cy, 0.0f);

        renderWindow(context, mouseX, mouseY, dt);

        if (activeColorSetting != null) {
            renderColorPickerPopup(context);
        }

        context.getMatrices().pop();
    }

    private void renderWindow(DrawContext context, int mouseX, int mouseY, float dt) {
        int primary = currentTheme.primary;
        int secondary = currentTheme.secondary;

        // Outer ambient glow + frosted dark glass shell
        Render2DUtil.drawSoftGlow(context, winX, winY, WIN_W, WIN_H, 11.0f, 9.0f,
                ColorUtil.multiplyAlpha(primary, 0.35f * openAnim),
                ColorUtil.multiplyAlpha(secondary, 0.35f * openAnim));
        Render2DUtil.drawRoundedGradientRect(context, winX, winY, WIN_W, WIN_H, 11.0f,
                ColorUtil.multiplyAlpha(currentTheme.bgOuter, openAnim),
                ColorUtil.multiplyAlpha(currentTheme.bgOuter, openAnim),
                ColorUtil.multiplyAlpha(0xE2080B12, openAnim),
                ColorUtil.multiplyAlpha(0xE2080B12, openAnim));
        // Subtle Hytale-style 1px crisp rim border
        Render2DUtil.drawRoundedOutline(context, winX, winY, WIN_W, WIN_H, 11.0f, 1.0f,
                ColorUtil.multiplyAlpha(primary, 0.65f * openAnim),
                ColorUtil.multiplyAlpha(secondary, 0.65f * openAnim));

        // Left Sidebar
        Render2DUtil.drawRoundedGradientRect(context, winX + 1, winY + 1, SIDEBAR_W, WIN_H - 2, 10.0f,
                ColorUtil.multiplyAlpha(0x900A0E17, openAnim),
                ColorUtil.multiplyAlpha(0x900A0E17, openAnim),
                ColorUtil.multiplyAlpha(0xA8070A10, openAnim),
                ColorUtil.multiplyAlpha(0xA8070A10, openAnim));
        Render2DUtil.drawRect(context, winX + SIDEBAR_W, winY + 10, 1.0f, WIN_H - 20, 0x26FFFFFF);

        // Brand badge in sidebar
        Render2DUtil.drawRoundedGradientRect(context, winX + 12, winY + 12, 20, 20, 5.0f, primary, secondary, secondary, primary);
        Render2DUtil.drawRect(context, winX + 17, winY + 17, 10, 2.2f, 0xFFFFFFFF);
        Render2DUtil.drawRect(context, winX + 20.9f, winY + 19.0f, 2.2f, 8.0f, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, "T Test", Math.round(winX + 38), Math.round(winY + 18), 0xFFF8FAFC);

        // Category tabs
        float catY = winY + 50.0f;
        for (Category cat : Category.values()) {
            boolean active = (cat == selectedCategory);
            boolean hov = isHovered(mouseX, mouseY, winX + 8, catY, SIDEBAR_W - 16, 24.0f);
            if (active) {
                Render2DUtil.drawRoundedGradientRect(context, winX + 8, catY, SIDEBAR_W - 16, 24.0f, 6.0f,
                        ColorUtil.multiplyAlpha(primary, 0.28f), ColorUtil.multiplyAlpha(secondary, 0.14f),
                        ColorUtil.multiplyAlpha(secondary, 0.10f), ColorUtil.multiplyAlpha(primary, 0.22f));
                Render2DUtil.drawRoundedRect(context, winX + 8, catY + 5, 2.5f, 14.0f, 1.2f, primary);
            } else if (hov) {
                Render2DUtil.drawRoundedRect(context, winX + 8, catY, SIDEBAR_W - 16, 24.0f, 6.0f, 0x22FFFFFF);
            }
            int txtCol = active ? 0xFFFFFFFF : 0xFFA5B0C5;
            context.drawTextWithShadow(textRenderer, cat.getDisplayName(), Math.round(winX + 18), Math.round(catY + 8), txtCol);
            catY += 29.0f;
        }

        // Theme switcher at bottom of sidebar
        float themeY = winY + WIN_H - 36.0f;
        Render2DUtil.drawRoundedRect(context, winX + 10, themeY, SIDEBAR_W - 20, 24.0f, 6.0f, 0x40182032);
        Render2DUtil.drawRoundedOutline(context, winX + 10, themeY, SIDEBAR_W - 20, 24.0f, 6.0f, 1.0f, primary, secondary);
        Render2DUtil.drawCircle(context, winX + 20, themeY + 12, 4.0f, primary);
        context.drawTextWithShadow(textRenderer, currentTheme.name, Math.round(winX + 29), Math.round(themeY + 8), 0xFFE2E8F0);

        // Top Header Bar (Search + Hint)
        float contentX = winX + SIDEBAR_W + 12.0f;
        float contentW = WIN_W - SIDEBAR_W - 24.0f;
        float searchW = 175.0f;
        Render2DUtil.drawRoundedRect(context, contentX, winY + 11, searchW, 22.0f, 6.0f, 0x55121826);
        Render2DUtil.drawRoundedOutline(context, contentX, winY + 11, searchW, 22.0f, 6.0f, 1.0f,
                searchFocused ? primary : 0x33FFFFFF, searchFocused ? secondary : 0x33FFFFFF);
        String searchDisp = searchQuery.isEmpty() ? (searchFocused ? "|" : "Поиск модуля...") : searchQuery + (searchFocused ? "|" : "");
        context.drawTextWithShadow(textRenderer, searchDisp, Math.round(contentX + 8), Math.round(winY + 18),
                searchQuery.isEmpty() ? 0xFF7D89A1 : 0xFFF1F5F9);

        String hint = bindingModule != null ? "Нажмите клавишу..." : "ПКМ: Настройки  •  СКМ: Бинд";
        int hw = textRenderer.getWidth(hint);
        context.drawTextWithShadow(textRenderer, hint, Math.round(winX + WIN_W - hw - 14), Math.round(winY + 18), 0xFF8E9BB2);

        // 2-Column Module Card Grid
        float listY = winY + 42.0f;
        float listH = WIN_H - 52.0f;
        List<Module> modules = getFilteredModules();

        Render2DUtil.enableScissor(context, contentX - 2, listY, contentW + 4, listH);

        float colGap = 10.0f;
        float colW = (contentW - colGap) * 0.5f;
        float[] colHeights = {0.0f, 0.0f};

        for (int i = 0; i < modules.size(); i++) {
            Module mod = modules.get(i);
            int col = colHeights[0] <= colHeights[1] ? 0 : 1;
            float cardX = contentX + col * (colW + colGap);
            float cardY = listY + colHeights[col] - scrollOffset;

            boolean exp = expandedModules.getOrDefault(mod, false);
            float expAnim = AnimationUtil.lerp(expandAnims.getOrDefault(mod, 0.0f), exp ? 1.0f : 0.0f, Math.min(1.0f, dt * 14.0f));
            expandAnims.put(mod, expAnim);

            float settingsH = getSettingsHeight(mod) * expAnim;
            float cardH = 40.0f + settingsH;

            renderModuleCard(context, mod, cardX, cardY, colW, cardH, settingsH, mouseX, mouseY, dt);
            colHeights[col] += cardH + 8.0f;
        }

        maxScroll = Math.max(0.0f, Math.max(colHeights[0], colHeights[1]) - listH);
        targetScroll = AnimationUtil.clamp(targetScroll, 0.0f, maxScroll);

        Render2DUtil.disableScissor(context);
    }

    private void renderModuleCard(
            DrawContext context, Module mod,
            float x, float y, float w, float h, float settingsH,
            int mouseX, int mouseY, float dt
    ) {
        float toggleAnim = mod.getToggleAnimation(dt);
        int primary = currentTheme.primary;
        int secondary = currentTheme.secondary;

        int cardBg = ColorUtil.interpolate(currentTheme.bgCard, ColorUtil.withAlpha(primary, 38), toggleAnim * 0.35f);
        int border = ColorUtil.interpolate(0x2EFFFFFF, primary, toggleAnim);
        Render2DUtil.drawRoundedRect(context, x, y, w, h, 8.0f, cardBg);
        Render2DUtil.drawRoundedOutline(context, x, y, w, h, 8.0f, 1.0f, border, ColorUtil.interpolate(border, secondary, toggleAnim));

        String title = bindingModule == mod ? "Нажмите клавишу..." : mod.getName();
        context.drawTextWithShadow(textRenderer, title, Math.round(x + 10), Math.round(y + 9),
                ColorUtil.interpolate(0xFFCBD5E1, 0xFFFFFFFF, toggleAnim));

        // Short subtitle / keybind
        String keyLabel = mod.getKeybind() == GLFW.GLFW_KEY_UNKNOWN ? "Нет бинда" : GLFW.glfwGetKeyName(mod.getKeybind(), 0);
        if (keyLabel == null) keyLabel = "KEY " + mod.getKeybind();
        context.drawTextWithShadow(textRenderer, keyLabel.toUpperCase(), Math.round(x + 10), Math.round(y + 22), 0xFF7B879E);

        // Smooth pill toggle
        float swW = 26.0f;
        float swH = 12.0f;
        float swX = x + w - swW - 10.0f;
        float swY = y + 10.0f;
        Render2DUtil.drawRoundedRect(context, swX, swY, swW, swH, 6.0f, ColorUtil.interpolate(0xFF232C3F, primary, toggleAnim));
        float knobX = swX + 2.5f + toggleAnim * (swW - 12.0f);
        Render2DUtil.drawCircle(context, knobX + 3.5f, swY + 6.0f, 4.0f, 0xFFFFFFFF);

        if (settingsH > 1.0f) {
            Render2DUtil.drawRect(context, x + 8, y + 36, w - 16, 1.0f, 0x22FFFFFF);
            Render2DUtil.enableScissor(context, x + 2, y + 38, w - 4, settingsH);
            float sy = y + 40.0f;
            for (Setting<?> s : mod.getSettings()) {
                if (!s.isVisible()) continue;
                sy += renderSetting(context, s, x + 8.0f, sy, w - 16.0f);
            }
            Render2DUtil.disableScissor(context);
        }
    }

    private float renderSetting(DrawContext context, Setting<?> setting, float x, float y, float w) {
        int primary = currentTheme.primary;
        int secondary = currentTheme.secondary;

        if (setting instanceof BooleanSetting bs) {
            context.drawTextWithShadow(textRenderer, bs.getName(), Math.round(x + 2), Math.round(y + 4), 0xFFD2DBE9);
            int boxCol = bs.isEnabled() ? primary : 0xFF283246;
            Render2DUtil.drawRoundedRect(context, x + w - 12, y + 3, 10, 10, 3.0f, boxCol);
            return 17.0f;
        } else if (setting instanceof NumberSetting ns) {
            String valStr = String.format("%.2f", ns.getValue());
            context.drawTextWithShadow(textRenderer, ns.getName(), Math.round(x + 2), Math.round(y + 2), 0xFFD2DBE9);
            int vw = textRenderer.getWidth(valStr);
            context.drawTextWithShadow(textRenderer, valStr, Math.round(x + w - vw - 2), Math.round(y + 2), secondary);

            float barX = x + 2.0f;
            float barY = y + 14.0f;
            float barW = w - 4.0f;
            double ratio = (ns.getValue() - ns.getMin()) / Math.max(0.0001, ns.getMax() - ns.getMin());
            float fillW = (float) (barW * AnimationUtil.clamp((float) ratio, 0.0f, 1.0f));
            Render2DUtil.drawRoundedRect(context, barX, barY, barW, 3.5f, 1.75f, 0xFF232C3F);
            if (fillW > 1.0f) {
                Render2DUtil.drawRoundedGradientRect(context, barX, barY, Math.max(3.5f, fillW), 3.5f, 1.75f, primary, secondary, secondary, primary);
            }
            Render2DUtil.drawCircle(context, barX + fillW, barY + 1.75f, 3.2f, 0xFFFFFFFF);
            return 23.0f;
        } else if (setting instanceof ModeSetting ms) {
            context.drawTextWithShadow(textRenderer, ms.getName(), Math.round(x + 2), Math.round(y + 4), 0xFFD2DBE9);
            String val = ms.getValue();
            int vw = textRenderer.getWidth(val);
            context.drawTextWithShadow(textRenderer, val, Math.round(x + w - vw - 2), Math.round(y + 4), primary);
            return 17.0f;
        } else if (setting instanceof ColorSetting cs) {
            context.drawTextWithShadow(textRenderer, cs.getName(), Math.round(x + 2), Math.round(y + 4), 0xFFD2DBE9);
            Render2DUtil.drawRoundedRect(context, x + w - 16, y + 3, 14, 10, 3.0f, cs.getColor());
            Render2DUtil.drawRoundedOutline(context, x + w - 16, y + 3, 14, 10, 3.0f, 1.0f, 0x88FFFFFF, 0x88FFFFFF);
            return 17.0f;
        }
        return 0.0f;
    }

    private void renderColorPickerPopup(DrawContext context) {
        float pw = 128.0f;
        float ph = 132.0f;
        pickerX = AnimationUtil.clamp(pickerX, 8.0f, width - pw - 8.0f);
        pickerY = AnimationUtil.clamp(pickerY, 8.0f, height - ph - 8.0f);

        Render2DUtil.drawGlassPanel(context, pickerX, pickerY, pw, ph, 8.0f, currentTheme.primary, currentTheme.secondary, 1.0f);
        context.drawTextWithShadow(textRenderer, activeColorSetting.getName(), Math.round(pickerX + 8.0f), Math.round(pickerY + 6.0f), 0xFFF5F7FF);

        float[] hsb = activeColorSetting.getHsb();
        float sqX = pickerX + 8.0f;
        float sqY = pickerY + 19.0f;
        float sqSize = 84.0f;

        int hueRgb = Color.HSBtoRGB(hsb[0], 1.0f, 1.0f) | 0xFF000000;
        Render2DUtil.drawGradientRect(context, sqX, sqY, sqSize, sqSize, 0xFFFFFFFF, hueRgb, hueRgb, 0xFFFFFFFF);
        Render2DUtil.drawGradientRect(context, sqX, sqY, sqSize, sqSize, 0x00000000, 0x00000000, 0xFF000000, 0xFF000000);
        Render2DUtil.drawCircle(context, sqX + hsb[1] * sqSize, sqY + (1.0f - hsb[2]) * sqSize, 3.5f, 0xFFFFFFFF);

        float hueX = sqX + sqSize + 6.0f;
        float segH = sqSize / 6.0f;
        for (int i = 0; i < 6; i++) {
            int cTop = Color.HSBtoRGB(i / 6.0f, 1.0f, 1.0f) | 0xFF000000;
            int cBot = Color.HSBtoRGB((i + 1) / 6.0f, 1.0f, 1.0f) | 0xFF000000;
            Render2DUtil.drawGradientRect(context, hueX, sqY + i * segH, 10.0f, segH, cTop, cTop, cBot, cBot);
        }
        Render2DUtil.drawRect(context, hueX - 1.0f, sqY + hsb[0] * sqSize - 1.0f, 12.0f, 2.0f, 0xFFFFFFFF);

        float alphaX = hueX + 15.0f;
        Render2DUtil.drawGradientRect(context, alphaX, sqY, 10.0f, sqSize, hueRgb, hueRgb, 0x00000000, 0x00000000);
        float aNorm = activeColorSetting.getAlpha() / 255.0f;
        Render2DUtil.drawRect(context, alphaX - 1.0f, sqY + (1.0f - aNorm) * sqSize - 1.0f, 12.0f, 2.0f, 0xFFFFFFFF);

        float rbY = sqY + sqSize + 6.0f;
        int rbCol = activeColorSetting.isRainbow() ? currentTheme.primary : 0xFF23293A;
        Render2DUtil.drawRoundedRect(context, sqX, rbY, pw - 16.0f, 16.0f, 4.0f, rbCol);
        String rbText = activeColorSetting.isRainbow() ? "Rainbow: ВКЛ" : "Rainbow: ВЫКЛ";
        int rbw = textRenderer.getWidth(rbText);
        context.drawTextWithShadow(textRenderer, rbText, Math.round(sqX + (pw - 16.0f - rbw) * 0.5f), Math.round(rbY + 4.0f), 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (activeColorSetting != null) {
            float sqX = pickerX + 8.0f;
            float sqY = pickerY + 19.0f;
            float sqSize = 84.0f;
            float hueX = sqX + sqSize + 6.0f;
            float alphaX = hueX + 15.0f;
            float rbY = sqY + sqSize + 6.0f;

            if (isHovered(mouseX, mouseY, sqX, sqY, sqSize, sqSize)) {
                colorDragMode = 1;
                updateColorPicker(mouseX, mouseY);
                return true;
            }
            if (isHovered(mouseX, mouseY, hueX, sqY, 10.0f, sqSize)) {
                colorDragMode = 2;
                updateColorPicker(mouseX, mouseY);
                return true;
            }
            if (isHovered(mouseX, mouseY, alphaX, sqY, 10.0f, sqSize)) {
                colorDragMode = 3;
                updateColorPicker(mouseX, mouseY);
                return true;
            }
            if (isHovered(mouseX, mouseY, sqX, rbY, 112.0f, 16.0f)) {
                activeColorSetting.setRainbow(!activeColorSetting.isRainbow());
                return true;
            }
            if (!isHovered(mouseX, mouseY, pickerX, pickerY, 128.0f, 132.0f)) {
                activeColorSetting = null;
            } else {
                return true;
            }
        }

        // Sidebar category clicks
        float catY = winY + 50.0f;
        for (Category cat : Category.values()) {
            if (isHovered(mouseX, mouseY, winX + 8, catY, SIDEBAR_W - 16, 24.0f) && button == 0) {
                selectedCategory = cat;
                targetScroll = 0.0f;
                return true;
            }
            catY += 29.0f;
        }

        // Theme switcher click
        float themeY = winY + WIN_H - 36.0f;
        if (isHovered(mouseX, mouseY, winX + 10, themeY, SIDEBAR_W - 20, 24.0f) && button == 0) {
            GuiTheme[] all = GuiTheme.values();
            currentTheme = all[(currentTheme.ordinal() + 1) % all.length];
            return true;
        }

        // Search box focus
        float contentX = winX + SIDEBAR_W + 12.0f;
        if (isHovered(mouseX, mouseY, contentX, winY + 11, 175.0f, 22.0f) && button == 0) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        // Module cards interaction
        float contentW = WIN_W - SIDEBAR_W - 24.0f;
        float listY = winY + 42.0f;
        float listH = WIN_H - 52.0f;
        if (isHovered(mouseX, mouseY, contentX, listY, contentW, listH)) {
            float colGap = 10.0f;
            float colW = (contentW - colGap) * 0.5f;
            float[] colHeights = {0.0f, 0.0f};
            for (Module mod : getFilteredModules()) {
                int col = colHeights[0] <= colHeights[1] ? 0 : 1;
                float cardX = contentX + col * (colW + colGap);
                float cardY = listY + colHeights[col] - scrollOffset;
                float expAnim = expandAnims.getOrDefault(mod, 0.0f);
                float settingsH = getSettingsHeight(mod) * expAnim;

                if (isHovered(mouseX, mouseY, cardX, cardY, colW, 36.0f)) {
                    if (button == 0) mod.toggle();
                    else if (button == 1) expandedModules.put(mod, !expandedModules.getOrDefault(mod, false));
                    else if (button == 2) bindingModule = mod;
                    return true;
                }

                if (expandedModules.getOrDefault(mod, false)) {
                    float sy = cardY + 40.0f;
                    for (Setting<?> s : mod.getSettings()) {
                        if (!s.isVisible()) continue;
                        float sh = getSettingHeight(s);
                        if (isHovered(mouseX, mouseY, cardX + 8.0f, sy, colW - 16.0f, sh)) {
                            if (s instanceof BooleanSetting bs && button == 0) {
                                bs.toggle();
                            } else if (s instanceof ModeSetting ms && button == 0) {
                                ms.cycle();
                            } else if (s instanceof NumberSetting ns && button == 0) {
                                draggingSlider = ns;
                                sliderX = cardX + 10.0f;
                                sliderW = colW - 20.0f;
                                updateSlider(mouseX);
                            } else if (s instanceof ColorSetting cs && button == 0) {
                                activeColorSetting = cs;
                                pickerX = (float) mouseX + 8.0f;
                                pickerY = (float) mouseY;
                            }
                            return true;
                        }
                        sy += sh;
                    }
                }
                colHeights[col] += 40.0f + settingsH + 8.0f;
            }
        }

        // Drag window by top area or sidebar
        if (isHovered(mouseX, mouseY, winX, winY, WIN_W, 40.0f) || isHovered(mouseX, mouseY, winX, winY, SIDEBAR_W, WIN_H)) {
            if (button == 0) {
                draggingWindow = true;
                dragOffX = (float) mouseX - winX;
                dragOffY = (float) mouseY - winY;
                return true;
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingWindow = false;
        draggingSlider = null;
        colorDragMode = 0;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        targetScroll = AnimationUtil.clamp(targetScroll - (float) verticalAmount * 22.0f, 0.0f, maxScroll);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE) {
                bindingModule.setKeybind(GLFW.GLFW_KEY_UNKNOWN);
            } else {
                bindingModule.setKeybind(keyCode);
            }
            bindingModule = null;
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32) {
            searchQuery += chr;
            targetScroll = 0.0f;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    private List<Module> getFilteredModules() {
        if (searchQuery.isBlank()) {
            return ModuleManager.getInstance().getModulesByCategory(selectedCategory);
        }
        String q = searchQuery.toLowerCase();
        return ModuleManager.getInstance().getModules().stream()
                .filter(m -> m.getName().toLowerCase().contains(q))
                .toList();
    }

    private void updateSlider(double mouseX) {
        if (draggingSlider == null) return;
        float t = AnimationUtil.clamp((float) ((mouseX - sliderX) / Math.max(1.0f, sliderW)), 0.0f, 1.0f);
        draggingSlider.setValue(draggingSlider.getMin() + t * (draggingSlider.getMax() - draggingSlider.getMin()));
    }

    private void updateColorPicker(double mouseX, double mouseY) {
        if (activeColorSetting == null) return;
        float sqX = pickerX + 8.0f;
        float sqY = pickerY + 19.0f;
        float sqSize = 84.0f;
        float[] hsb = activeColorSetting.getHsb();
        int alpha = activeColorSetting.getAlpha();

        if (colorDragMode == 1) {
            float sat = AnimationUtil.clamp((float) ((mouseX - sqX) / sqSize), 0.0f, 1.0f);
            float bri = 1.0f - AnimationUtil.clamp((float) ((mouseY - sqY) / sqSize), 0.0f, 1.0f);
            activeColorSetting.setFromHsb(hsb[0], sat, bri, alpha);
        } else if (colorDragMode == 2) {
            float hue = AnimationUtil.clamp((float) ((mouseY - sqY) / sqSize), 0.0f, 0.999f);
            activeColorSetting.setFromHsb(hue, hsb[1], hsb[2], alpha);
        } else if (colorDragMode == 3) {
            float a = 1.0f - AnimationUtil.clamp((float) ((mouseY - sqY) / sqSize), 0.0f, 1.0f);
            activeColorSetting.setFromHsb(hsb[0], hsb[1], hsb[2], Math.round(a * 255.0f));
        }
    }

    private float getSettingsHeight(Module mod) {
        float h = 0.0f;
        for (Setting<?> s : mod.getSettings()) {
            if (s.isVisible()) h += getSettingHeight(s);
        }
        return h;
    }

    private float getSettingHeight(Setting<?> s) {
        return (s instanceof NumberSetting) ? 23.0f : 17.0f;
    }

    private boolean isHovered(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
