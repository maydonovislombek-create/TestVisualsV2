package com.testvisuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class Render2DUtil {
    private static final int CORNER_SEGMENTS = 10;

    private Render2DUtil() {}

    public static void setupBlend() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
    }

    public static void restoreBlend() {
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void enableScissor(DrawContext context, float x, float y, float width, float height) {
        int x1 = Math.round(x);
        int y1 = Math.round(y);
        int x2 = Math.round(x + Math.max(0, width));
        int y2 = Math.round(y + Math.max(0, height));
        context.enableScissor(x1, y1, x2, y2);
    }

    public static void disableScissor(DrawContext context) {
        context.disableScissor();
    }

    public static void drawRect(DrawContext context, float x, float y, float width, float height, int color) {
        if (width <= 0 || height <= 0) return;
        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float a = ColorUtil.alphaF(color);
        float r = ColorUtil.redF(color);
        float g = ColorUtil.greenF(color);
        float b = ColorUtil.blueF(color);

        buffer.vertex(matrix, x, y + height, 0.0f).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y + height, 0.0f).color(r, g, b, a);
        buffer.vertex(matrix, x + width, y, 0.0f).color(r, g, b, a);
        buffer.vertex(matrix, x, y, 0.0f).color(r, g, b, a);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    public static void drawRoundedRect(DrawContext context, float x, float y, float width, float height, float radius, int color) {
        drawRoundedGradientRect(context, x, y, width, height, radius, color, color, color, color);
    }

    public static void drawRoundedGradientRect(
            DrawContext context,
            float x, float y, float width, float height,
            float radius,
            int topLeft, int topRight, int bottomRight, int bottomLeft
    ) {
        if (width <= 0 || height <= 0) return;
        float r = Math.min(radius, Math.min(width, height) * 0.5f);
        if (r <= 0.5f) {
            drawGradientRect(context, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft);
            return;
        }

        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        float cx = x + width * 0.5f;
        float cy = y + height * 0.5f;
        int centerColor = ColorUtil.interpolate(
                ColorUtil.interpolate(topLeft, topRight, 0.5f),
                ColorUtil.interpolate(bottomLeft, bottomRight, 0.5f),
                0.5f
        );
        putVertex(buffer, matrix, cx, cy, centerColor);

        // Top-right corner
        addArc(buffer, matrix, x + width - r, y + r, r, -90.0f, 0.0f, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft);
        // Bottom-right corner
        addArc(buffer, matrix, x + width - r, y + height - r, r, 0.0f, 90.0f, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft);
        // Bottom-left corner
        addArc(buffer, matrix, x + r, y + height - r, r, 90.0f, 180.0f, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft);
        // Top-left corner
        addArc(buffer, matrix, x + r, y + r, r, 180.0f, 270.0f, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft);

        // Close fan at top-right start
        putVertex(buffer, matrix, x + width - r, y, sampleBilinear(x + width - r, y, x, y, width, height, topLeft, topRight, bottomRight, bottomLeft));

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    public static void drawRoundedOutline(
            DrawContext context,
            float x, float y, float width, float height,
            float radius, float thickness,
            int colorLeft, int colorRight
    ) {
        if (width <= 0 || height <= 0 || thickness <= 0) return;
        float r = Math.min(radius, Math.min(width, height) * 0.5f);

        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        float halfT = thickness * 0.5f;
        float innerR = Math.max(0.0f, r - halfT);
        float outerR = r + halfT;

        addOutlineArc(buffer, matrix, x + width - r, y + r, innerR, outerR, -90.0f, 0.0f, x, width, colorLeft, colorRight);
        addOutlineArc(buffer, matrix, x + width - r, y + height - r, innerR, outerR, 0.0f, 90.0f, x, width, colorLeft, colorRight);
        addOutlineArc(buffer, matrix, x + r, y + height - r, innerR, outerR, 90.0f, 180.0f, x, width, colorLeft, colorRight);
        addOutlineArc(buffer, matrix, x + r, y + r, innerR, outerR, 180.0f, 270.0f, x, width, colorLeft, colorRight);

        // Close strip
        float startX = x + width - r;
        int c = ColorUtil.interpolate(colorLeft, colorRight, (startX - x) / Math.max(1.0f, width));
        putVertex(buffer, matrix, startX, y + halfT, c);
        putVertex(buffer, matrix, startX, y - halfT, c);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    public static void drawSoftGlow(
            DrawContext context,
            float x, float y, float width, float height,
            float radius, float glowSize,
            int colorLeft, int colorRight
    ) {
        if (glowSize <= 0 || width <= 0 || height <= 0) return;
        int layers = 6;
        for (int i = layers; i >= 1; i--) {
            float t = (float) i / layers;
            float expand = glowSize * t;
            float alphaFactor = (1.0f - t * 0.88f) * 0.22f;
            int left = ColorUtil.multiplyAlpha(colorLeft, alphaFactor);
            int right = ColorUtil.multiplyAlpha(colorRight, alphaFactor);
            drawRoundedGradientRect(
                    context,
                    x - expand, y - expand,
                    width + expand * 2.0f, height + expand * 2.0f,
                    radius + expand * 0.65f,
                    left, right, right, left
            );
        }
    }

    public static void drawGlassPanel(
            DrawContext context,
            float x, float y, float width, float height,
            float radius, int accentLeft, int accentRight, float alphaScale
    ) {
        int bgTop = ColorUtil.multiplyAlpha(0xD610131C, alphaScale);
        int bgBot = ColorUtil.multiplyAlpha(0xDE0B0D14, alphaScale);
        int glowL = ColorUtil.multiplyAlpha(accentLeft, 0.55f * alphaScale);
        int glowR = ColorUtil.multiplyAlpha(accentRight, 0.55f * alphaScale);

        drawSoftGlow(context, x, y, width, height, radius, 6.0f, glowL, glowR);
        drawRoundedGradientRect(context, x, y, width, height, radius, bgTop, bgTop, bgBot, bgBot);
        drawRoundedOutline(
                context, x, y, width, height, radius, 1.0f,
                ColorUtil.multiplyAlpha(accentLeft, 0.72f * alphaScale),
                ColorUtil.multiplyAlpha(accentRight, 0.72f * alphaScale)
        );
    }

    public static void drawCircle(DrawContext context, float cx, float cy, float radius, int color) {
        if (radius <= 0) return;
        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        putVertex(buffer, matrix, cx, cy, color);
        int segments = 28;
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2.0 * i) / segments;
            float px = cx + (float) Math.cos(angle) * radius;
            float py = cy + (float) Math.sin(angle) * radius;
            putVertex(buffer, matrix, px, py, color);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    public static void drawLine(DrawContext context, float x1, float y1, float x2, float y2, float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len <= 0.001f) return;

        float nx = (-dy / len) * (thickness * 0.5f);
        float ny = (dx / len) * (thickness * 0.5f);

        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        putVertex(buffer, matrix, x1 + nx, y1 + ny, color);
        putVertex(buffer, matrix, x2 + nx, y2 + ny, color);
        putVertex(buffer, matrix, x2 - nx, y2 - ny, color);
        putVertex(buffer, matrix, x1 - nx, y1 - ny, color);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    public static void drawGradientRect(
            DrawContext context,
            float x, float y, float width, float height,
            int topLeft, int topRight, int bottomRight, int bottomLeft
    ) {
        setupBlend();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        Matrix4f matrix = context.getMatrices().peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        putVertex(buffer, matrix, x, y + height, bottomLeft);
        putVertex(buffer, matrix, x + width, y + height, bottomRight);
        putVertex(buffer, matrix, x + width, y, topRight);
        putVertex(buffer, matrix, x, y, topLeft);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        restoreBlend();
    }

    private static void addArc(
            BufferBuilder buffer, Matrix4f matrix,
            float cx, float cy, float r, float startDeg, float endDeg,
            float rx, float ry, float rw, float rh,
            int tl, int tr, int br, int bl
    ) {
        for (int i = 0; i <= CORNER_SEGMENTS; i++) {
            float deg = startDeg + (endDeg - startDeg) * ((float) i / CORNER_SEGMENTS);
            double rad = Math.toRadians(deg);
            float px = cx + (float) Math.cos(rad) * r;
            float py = cy + (float) Math.sin(rad) * r;
            int col = sampleBilinear(px, py, rx, ry, rw, rh, tl, tr, br, bl);
            putVertex(buffer, matrix, px, py, col);
        }
    }

    private static void addOutlineArc(
            BufferBuilder buffer, Matrix4f matrix,
            float cx, float cy, float innerR, float outerR, float startDeg, float endDeg,
            float rx, float rw, int colorLeft, int colorRight
    ) {
        for (int i = 0; i <= CORNER_SEGMENTS; i++) {
            float deg = startDeg + (endDeg - startDeg) * ((float) i / CORNER_SEGMENTS);
            double rad = Math.toRadians(deg);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);

            float ix = cx + cos * innerR;
            float iy = cy + sin * innerR;
            float ox = cx + cos * outerR;
            float oy = cy + sin * outerR;

            int col = ColorUtil.interpolate(colorLeft, colorRight, (ox - rx) / Math.max(1.0f, rw));
            putVertex(buffer, matrix, ix, iy, col);
            putVertex(buffer, matrix, ox, oy, col);
        }
    }

    private static int sampleBilinear(
            float px, float py,
            float x, float y, float w, float h,
            int tl, int tr, int br, int bl
    ) {
        float tx = AnimationUtil.clamp((px - x) / Math.max(1.0f, w), 0.0f, 1.0f);
        float ty = AnimationUtil.clamp((py - y) / Math.max(1.0f, h), 0.0f, 1.0f);
        int top = ColorUtil.interpolate(tl, tr, tx);
        int bot = ColorUtil.interpolate(bl, br, tx);
        return ColorUtil.interpolate(top, bot, ty);
    }

    private static void putVertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, int color) {
        buffer.vertex(matrix, x, y, 0.0f).color(
                ColorUtil.redF(color),
                ColorUtil.greenF(color),
                ColorUtil.blueF(color),
                ColorUtil.alphaF(color)
        );
    }
}
