package com.testvisuals.render;

import java.awt.Color;

public final class ColorUtil {
    private ColorUtil() {}

    public static int rgba(int r, int g, int b, int a) {
        return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    public static int withAlpha(int argb, int alpha) {
        return (argb & 0x00FFFFFF) | ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24);
    }

    public static int multiplyAlpha(int argb, float alphaFactor) {
        int a = (argb >> 24) & 0xFF;
        int newA = Math.max(0, Math.min(255, Math.round(a * alphaFactor)));
        return (argb & 0x00FFFFFF) | (newA << 24);
    }

    public static float alphaF(int argb) {
        return ((argb >> 24) & 0xFF) / 255.0f;
    }

    public static float redF(int argb) {
        return ((argb >> 16) & 0xFF) / 255.0f;
    }

    public static float greenF(int argb) {
        return ((argb >> 8) & 0xFF) / 255.0f;
    }

    public static float blueF(int argb) {
        return (argb & 0xFF) / 255.0f;
    }

    public static int interpolate(int colorA, int colorB, float t) {
        float factor = AnimationUtil.clamp(t, 0.0f, 1.0f);
        int a1 = (colorA >> 24) & 0xFF;
        int r1 = (colorA >> 16) & 0xFF;
        int g1 = (colorA >> 8) & 0xFF;
        int b1 = colorA & 0xFF;

        int a2 = (colorB >> 24) & 0xFF;
        int r2 = (colorB >> 16) & 0xFF;
        int g2 = (colorB >> 8) & 0xFF;
        int b2 = colorB & 0xFF;

        int a = Math.round(a1 + (a2 - a1) * factor);
        int r = Math.round(r1 + (r2 - r1) * factor);
        int g = Math.round(g1 + (g2 - g1) * factor);
        int b = Math.round(b1 + (b2 - b1) * factor);
        return rgba(r, g, b, a);
    }

    public static int rainbow(long offsetMs, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 4500L) / 4500.0f;
        return Color.HSBtoRGB(hue, saturation, brightness) | 0xFF000000;
    }
}
