package com.testvisuals.modules.hud;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;

public class WatermarkModule extends Module {
    private final ColorSetting accentPrimary = addSetting(new ColorSetting("Primary Color", "Left accent color", 0xFF7C4DFF));
    private final ColorSetting accentSecondary = addSetting(new ColorSetting("Secondary Color", "Right accent color", 0xFF00E5FF));
    private final BooleanSetting rgbBorder = addSetting(new BooleanSetting("Animated RGB", "Animate border & glow colors", true));
    private final BooleanSetting showFps = addSetting(new BooleanSetting("Show FPS", "Display current FPS", true));
    private final BooleanSetting showPing = addSetting(new BooleanSetting("Show Ping", "Display network latency", true));
    private final BooleanSetting showIp = addSetting(new BooleanSetting("Show Server IP", "Display current server address", true));
    private final NumberSetting posX = addSetting(new NumberSetting("Pos X", "Horizontal offset", 8.0, 0.0, 800.0, 1.0));
    private final NumberSetting posY = addSetting(new NumberSetting("Pos Y", "Vertical offset", 8.0, 0.0, 500.0, 1.0));

    public WatermarkModule() {
        super("Watermark", "Sleek top-left pill showing TestVisuals, FPS, Ping, and server IP.", Category.HUD, true);
    }

    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (mc.player == null) return;

        StringBuilder info = new StringBuilder();
        info.append("TestVisuals");

        if (showFps.isEnabled()) {
            info.append("  |  ").append(mc.getCurrentFps()).append(" FPS");
        }
        if (showPing.isEnabled()) {
            int ping = getPing();
            info.append("  |  ").append(ping).append(" ms");
        }
        if (showIp.isEnabled()) {
            info.append("  |  ").append(getServerIp());
        }

        String text = info.toString();
        int textWidth = mc.textRenderer.getWidth(text);
        float x = posX.getFloat();
        float y = posY.getFloat();
        float width = textWidth + 18.0f;
        float height = 20.0f;

        int leftColor = rgbBorder.isEnabled() ? ColorUtil.rainbow(0, 0.75f, 1.0f) : accentPrimary.getColor();
        int rightColor = rgbBorder.isEnabled() ? ColorUtil.rainbow(1400, 0.75f, 1.0f) : accentSecondary.getColor(800);

        Render2DUtil.drawGlassPanel(context, x, y, width, height, 6.0f, leftColor, rightColor, 1.0f);
        Render2DUtil.drawCircle(context, x + 7.0f, y + height * 0.5f, 2.5f, leftColor);

        int textY = Math.round(y + (height - mc.textRenderer.fontHeight) * 0.5f);
        context.drawTextWithShadow(mc.textRenderer, text, Math.round(x + 13.0f), textY, 0xFFF3F5FA);
    }

    private int getPing() {
        if (mc.getNetworkHandler() == null || mc.player == null) return 0;
        PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry != null ? entry.getLatency() : 0;
    }

    private String getServerIp() {
        if (mc.isInSingleplayer()) return "Singleplayer";
        ServerInfo entry = mc.getCurrentServerEntry();
        return entry != null ? entry.address : "Multiplayer";
    }
}
