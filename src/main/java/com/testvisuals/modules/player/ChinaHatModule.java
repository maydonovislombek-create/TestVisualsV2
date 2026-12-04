package com.testvisuals.modules.player;

import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render3DUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public class ChinaHatModule extends Module {
    private final ColorSetting tipColor = addSetting(new ColorSetting("Tip Color", "Top cone color", 0xCC7C4DFF));
    private final ColorSetting rimColor = addSetting(new ColorSetting("Rim Color", "Bottom rim color", 0x9900E5FF));
    private final NumberSetting radius = addSetting(new NumberSetting("Radius", "Hat cone radius", 0.58, 0.3, 1.0, 0.02));
    private final NumberSetting height = addSetting(new NumberSetting("Height", "Hat cone height", 0.34, 0.15, 0.65, 0.02));
    private final NumberSetting yOffset = addSetting(new NumberSetting("Y Offset", "Vertical offset above head", 0.04, -0.1, 0.35, 0.01));

    public ChinaHatModule() {
        super("ChinaHat", "Sleek translucent glowing cone hat above the local player's head in third-person.", Category.PLAYER, true);
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float tickDelta = context.tickCounter().getTickDelta(true);
        double px = AnimationUtil.lerp(mc.player.prevX, mc.player.getX(), tickDelta);
        double py = AnimationUtil.lerp(mc.player.prevY, mc.player.getY(), tickDelta);
        double pz = AnimationUtil.lerp(mc.player.prevZ, mc.player.getZ(), tickDelta);

        double headY = py + mc.player.getStandingEyeHeight() + 0.18 + yOffset.getValue();
        MatrixStack matrices = context.matrixStack();
        Vec3d camPos = context.camera().getPos();

        Render3DUtil.setup3DRender(true);
        int topCol = ColorUtil.withAlpha(tipColor.getColor(), 195);
        int botCol = ColorUtil.withAlpha(rimColor.getColor(600), 155);
        Render3DUtil.drawCone(matrices, camPos, px, headY, pz, radius.getFloat(), height.getFloat(), topCol, botCol, 36);
        Render3DUtil.drawGlowingRing(matrices, camPos, px, headY, pz, radius.getFloat(), 0.06f, botCol, topCol, 36);
        Render3DUtil.restore3DRender();
    }
}
