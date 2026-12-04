package com.testvisuals.modules.world;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.AnimationUtil;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render3DUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public class BlockOverlayModule extends Module {
    private final ColorSetting outlineColor = addSetting(new ColorSetting("Outline Color", "Block outline color", 0xFF7C4DFF));
    private final ColorSetting fillColor = addSetting(new ColorSetting("Fill Color", "Block fill color", 0x3A00E5FF));
    private final NumberSetting lineWidth = addSetting(new NumberSetting("Line Width", "Outline thickness", 2.0, 1.0, 5.0, 0.25));
    private final BooleanSetting fill = addSetting(new BooleanSetting("Fill", "Render translucent block fill", true));

    private Box animatedBox = null;

    public BlockOverlayModule() {
        super("BlockOverlay", "Custom smooth glowing outline and fill for the targeted block.", Category.WORLD, true);
    }

    @Override
    public void onRender3D(WorldRenderContext context) {
        if (mc.world == null || mc.crosshairTarget == null || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) {
            animatedBox = null;
            return;
        }

        BlockHitResult hit = (BlockHitResult) mc.crosshairTarget;
        BlockPos pos = hit.getBlockPos();
        BlockState state = mc.world.getBlockState(pos);
        if (state.isAir()) {
            animatedBox = null;
            return;
        }

        VoxelShape shape = state.getOutlineShape(mc.world, pos);
        if (shape.isEmpty()) return;

        Box targetBox = shape.getBoundingBox().offset(pos).expand(0.002);
        if (animatedBox == null) {
            animatedBox = targetBox;
        } else {
            double speed = Math.min(1.0, AnimationUtil.getDeltaSeconds() * 18.0);
            animatedBox = new Box(
                    AnimationUtil.lerp(animatedBox.minX, targetBox.minX, speed),
                    AnimationUtil.lerp(animatedBox.minY, targetBox.minY, speed),
                    AnimationUtil.lerp(animatedBox.minZ, targetBox.minZ, speed),
                    AnimationUtil.lerp(animatedBox.maxX, targetBox.maxX, speed),
                    AnimationUtil.lerp(animatedBox.maxY, targetBox.maxY, speed),
                    AnimationUtil.lerp(animatedBox.maxZ, targetBox.maxZ, speed)
            );
        }

        MatrixStack matrices = context.matrixStack();
        Vec3d camPos = context.camera().getPos();

        Render3DUtil.setup3DRender(true);
        if (fill.isEnabled()) {
            Render3DUtil.drawFilledBox(matrices, camPos, animatedBox, ColorUtil.withAlpha(fillColor.getColor(), 65));
        }
        Render3DUtil.drawBoxOutline(matrices, camPos, animatedBox, lineWidth.getFloat(), outlineColor.getColor());
        Render3DUtil.restore3DRender();
    }
}
