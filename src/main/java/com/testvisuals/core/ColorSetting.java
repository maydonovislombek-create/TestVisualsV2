package com.testvisuals.core;

import com.testvisuals.render.ColorUtil;

import java.awt.Color;

public class ColorSetting extends Setting<Integer> {
    private boolean rainbow;

    public ColorSetting(String name, String description, int defaultArgb) {
        super(name, description, defaultArgb);
        this.rainbow = false;
    }

    public ColorSetting(String name, String description, int defaultArgb, boolean rainbow) {
        super(name, description, defaultArgb);
        this.rainbow = rainbow;
    }

    public int getColor() {
        if (rainbow) {
            int alpha = (value >> 24) & 0xFF;
            int rgb = ColorUtil.rainbow(0, 0.78f, 1.0f);
            return (alpha << 24) | (rgb & 0x00FFFFFF);
        }
        return value;
    }

    public int getColor(long offsetMs) {
        if (rainbow) {
            int alpha = (value >> 24) & 0xFF;
            int rgb = ColorUtil.rainbow(offsetMs, 0.78f, 1.0f);
            return (alpha << 24) | (rgb & 0x00FFFFFF);
        }
        return value;
    }

    public int getRawColor() {
        return value;
    }

    public boolean isRainbow() {
        return rainbow;
    }

    public void setRainbow(boolean rainbow) {
        this.rainbow = rainbow;
    }

    public float[] getHsb() {
        int r = (value >> 16) & 0xFF;
        int g = (value >> 8) & 0xFF;
        int b = value & 0xFF;
        return Color.RGBtoHSB(r, g, b, null);
    }

    public int getAlpha() {
        return (value >> 24) & 0xFF;
    }

    public void setFromHsb(float hue, float saturation, float brightness, int alpha) {
        int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0x00FFFFFF;
        this.value = ((alpha & 0xFF) << 24) | rgb;
    }
}
