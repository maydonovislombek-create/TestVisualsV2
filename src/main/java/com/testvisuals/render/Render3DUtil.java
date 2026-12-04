package com.testvisuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class Render3DUtil {
    private Render3DUtil() {}

    public static void setup3DRender(boolean depthTest) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        if (depthTest) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
        } else {
            RenderSystem.disableDepthTest();
        }
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
    }

    public static void restore3DRender() {
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawGlowingRing(
            MatrixStack matrices, Vec3d camPos,
            double cx, double cy, double cz,
            float radius, float width, int colorA, int colorB, int segments
    ) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        float rx = (float) (cx - camPos.x);
        float ry = (float) (cy - camPos.y);
        float rz = (float) (cz - camPos.z);

        float innerR = Math.max(0.0f, radius - width * 0.5f);
        float outerR = radius + width * 0.5f;

        for (int i = 0; i <= segments; i++) {
            float t = (float) i / segments;
            double angle = t * Math.PI * 2.0;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            int col = ColorUtil.interpolate(colorA, colorB, (float) (0.5 + 0.5 * Math.sin(angle * 2.0)));
            int edgeCol = ColorUtil.multiplyAlpha(col, 0.0f);

            putVertex(buffer, matrix, rx + cos * innerR, ry, rz + sin * innerR, edgeCol);
            putVertex(buffer, matrix, rx + cos * radius, ry, rz + sin * radius, col);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());

        BufferBuilder outerBuf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segments; i++) {
            float t = (float) i / segments;
            double angle = t * Math.PI * 2.0;
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            int col = ColorUtil.interpolate(colorA, colorB, (float) (0.5 + 0.5 * Math.sin(angle * 2.0)));
            int edgeCol = ColorUtil.multiplyAlpha(col, 0.0f);

            putVertex(outerBuf, matrix, rx + cos * radius, ry, rz + sin * radius, col);
            putVertex(outerBuf, matrix, rx + cos * outerR, ry, rz + sin * outerR, edgeCol);
        }
        BufferRenderer.drawWithGlobalProgram(outerBuf.end());
    }

    public static void drawFilledBox(MatrixStack matrices, Vec3d camPos, Box box, int color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        float minX = (float) (box.minX - camPos.x);
        float minY = (float) (box.minY - camPos.y);
        float minZ = (float) (box.minZ - camPos.z);
        float maxX = (float) (box.maxX - camPos.x);
        float maxY = (float) (box.maxY - camPos.y);
        float maxZ = (float) (box.maxZ - camPos.z);

        // Bottom
        putVertex(buffer, matrix, minX, minY, minZ, color);
        putVertex(buffer, matrix, maxX, minY, minZ, color);
        putVertex(buffer, matrix, maxX, minY, maxZ, color);
        putVertex(buffer, matrix, minX, minY, maxZ, color);
        // Top
        putVertex(buffer, matrix, minX, maxY, minZ, color);
        putVertex(buffer, matrix, minX, maxY, maxZ, color);
        putVertex(buffer, matrix, maxX, maxY, maxZ, color);
        putVertex(buffer, matrix, maxX, maxY, minZ, color);
        // North
        putVertex(buffer, matrix, minX, minY, minZ, color);
        putVertex(buffer, matrix, minX, maxY, minZ, color);
        putVertex(buffer, matrix, maxX, maxY, minZ, color);
        putVertex(buffer, matrix, maxX, minY, minZ, color);
        // South
        putVertex(buffer, matrix, minX, minY, maxZ, color);
        putVertex(buffer, matrix, maxX, minY, maxZ, color);
        putVertex(buffer, matrix, maxX, maxY, maxZ, color);
        putVertex(buffer, matrix, minX, maxY, maxZ, color);
        // West
        putVertex(buffer, matrix, minX, minY, minZ, color);
        putVertex(buffer, matrix, minX, minY, maxZ, color);
        putVertex(buffer, matrix, minX, maxY, maxZ, color);
        putVertex(buffer, matrix, minX, maxY, minZ, color);
        // East
        putVertex(buffer, matrix, maxX, minY, minZ, color);
        putVertex(buffer, matrix, maxX, maxY, minZ, color);
        putVertex(buffer, matrix, maxX, maxY, maxZ, color);
        putVertex(buffer, matrix, maxX, minY, maxZ, color);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void drawBoxOutline(MatrixStack matrices, Vec3d camPos, Box box, float lineWidth, int color) {
        RenderSystem.lineWidth(lineWidth);
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        float x1 = (float) (box.minX - camPos.x);
        float y1 = (float) (box.minY - camPos.y);
        float z1 = (float) (box.minZ - camPos.z);
        float x2 = (float) (box.maxX - camPos.x);
        float y2 = (float) (box.maxY - camPos.y);
        float z2 = (float) (box.maxZ - camPos.z);

        // Bottom 4 edges
        line(buffer, matrix, x1, y1, z1, x2, y1, z1, color);
        line(buffer, matrix, x2, y1, z1, x2, y1, z2, color);
        line(buffer, matrix, x2, y1, z2, x1, y1, z2, color);
        line(buffer, matrix, x1, y1, z2, x1, y1, z1, color);
        // Top 4 edges
        line(buffer, matrix, x1, y2, z1, x2, y2, z1, color);
        line(buffer, matrix, x2, y2, z1, x2, y2, z2, color);
        line(buffer, matrix, x2, y2, z2, x1, y2, z2, color);
        line(buffer, matrix, x1, y2, z2, x1, y2, z1, color);
        // Vertical 4 edges
        line(buffer, matrix, x1, y1, z1, x1, y2, z1, color);
        line(buffer, matrix, x2, y1, z1, x2, y2, z1, color);
        line(buffer, matrix, x2, y1, z2, x2, y2, z2, color);
        line(buffer, matrix, x1, y1, z2, x1, y2, z2, color);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.lineWidth(1.0f);
    }

    public static void drawCone(
            MatrixStack matrices, Vec3d camPos,
            double cx, double baseY, double cz,
            float radius, float height,
            int tipColor, int rimColor, int segments
    ) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);

        float rx = (float) (cx - camPos.x);
        float ry = (float) (baseY - camPos.y);
        float rz = (float) (cz - camPos.z);

        putVertex(buffer, matrix, rx, ry + height, rz, tipColor);
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 2.0 * i) / segments;
            float px = rx + (float) Math.cos(angle) * radius;
            float pz = rz + (float) Math.sin(angle) * radius;
            putVertex(buffer, matrix, px, ry, pz, rimColor);
        }
        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    public static void line(
            BufferBuilder buffer, Matrix4f matrix,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int color
    ) {
        putVertex(buffer, matrix, x1, y1, z1, color);
        putVertex(buffer, matrix, x2, y2, z2, color);
    }

    public static void putVertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, int color) {
        buffer.vertex(matrix, x, y, z).color(
                ColorUtil.redF(color),
                ColorUtil.greenF(color),
                ColorUtil.blueF(color),
                ColorUtil.alphaF(color)
        );
    }
}
