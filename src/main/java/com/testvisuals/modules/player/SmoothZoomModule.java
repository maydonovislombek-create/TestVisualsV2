package com.testvisuals.modules.player;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SmoothZoomModule extends Module {
    private final NumberSetting zoomLevel = addSetting(new NumberSetting("Zoom Factor", "Target zoom divisor", 3.2, 1.5, 10.0, 0.2));
    private final NumberSetting smoothSpeed = addSetting(new NumberSetting("Smooth Speed", "Camera interpolation speed", 10.0, 3.0, 25.0, 0.5));
    private final BooleanSetting scrollAdjust = addSetting(new BooleanSetting("Scroll Adjust", "Adjust zoom with mouse wheel", true));

    private float currentFactor = 1.0f;
    private double scrollOffset = 0.0;

    public SmoothZoomModule() {
        super("SmoothZoom", "Smooth cinematic camera zoom on keybind (C) with scroll-wheel adjustment.", Category.PLAYER, true);
        setKeybind(GLFW.GLFW_KEY_C);
    }

    public boolean isZooming() {
        if (!isEnabled() || mc.currentScreen != null) return false;
        int key = getKeybind();
        if (key == GLFW.GLFW_KEY_UNKNOWN) return false;
        return InputUtil.isKeyPressed(mc.getWindow().getHandle(), key);
    }

    public void onScroll(double vertical) {
        if (isZooming() && scrollAdjust.isEnabled()) {
            scrollOffset = Math.max(-1.5, Math.min(8.0, scrollOffset + vertical * 0.45));
        }
    }

    public float modifyFov(float baseFov) {
        boolean zooming = isZooming();
        if (!zooming) {
            scrollOffset = AnimationUtil.lerp(scrollOffset, 0.0, Math.min(1.0, AnimationUtil.getDeltaSeconds() * 6.0));
        }
        float target = zooming ? (float) Math.max(1.2, zoomLevel.getValue() + scrollOffset) : 1.0f;
        currentFactor = AnimationUtil.damp(currentFactor, target, smoothSpeed.getFloat());
        if (Math.abs(currentFactor - 1.0f) < 0.005f) {
            return baseFov;
        }
        return baseFov / currentFactor;
    }
}
