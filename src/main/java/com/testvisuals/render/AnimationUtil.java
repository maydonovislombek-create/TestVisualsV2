package com.testvisuals.render;

public final class AnimationUtil {
    private static long lastFrameNanos = System.nanoTime();
    private static float deltaSeconds = 0.016f;

    private AnimationUtil() {}

    public static void updateFrame() {
        long now = System.nanoTime();
        float dt = (now - lastFrameNanos) / 1_000_000_000.0f;
        lastFrameNanos = now;
        deltaSeconds = clamp(dt, 0.0001f, 0.1f);
    }

    public static float getDeltaSeconds() {
        return deltaSeconds;
    }

    public static float lerp(float current, float target, float factor) {
        return current + (target - current) * clamp(factor, 0.0f, 1.0f);
    }

    public static double lerp(double current, double target, double factor) {
        return current + (target - current) * Math.max(0.0, Math.min(1.0, factor));
    }

    public static float damp(float current, float target, float speed) {
        return lerp(current, target, 1.0f - (float) Math.exp(-speed * deltaSeconds));
    }

    public static float easeOutCubic(float t) {
        float x = clamp(t, 0.0f, 1.0f);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    public static float easeOutBack(float t) {
        float x = clamp(t, 0.0f, 1.0f);
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float xm1 = x - 1.0f;
        return 1.0f + c3 * xm1 * xm1 * xm1 + c1 * xm1 * xm1;
    }

    public static float smoothStep(float t) {
        float x = clamp(t, 0.0f, 1.0f);
        return x * x * (3.0f - 2.0f * x);
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
