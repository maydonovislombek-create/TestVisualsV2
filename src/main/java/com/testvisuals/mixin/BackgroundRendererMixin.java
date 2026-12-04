package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.render.TimeChangerModule;
import com.testvisuals.render.ColorUtil;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    private static void onGetFogColor(
            Camera camera,
            float tickDelta,
            ClientWorld world,
            int clampedViewDistance,
            float skyDarkness,
            CallbackInfoReturnable<Vector4f> cir
    ) {
        TimeChangerModule tc = ModuleManager.getInstance().getModule(TimeChangerModule.class);
        if (tc != null && tc.isEnabled() && tc.customFog.isEnabled()) {
            int col = tc.fogColor.getColor();
            cir.setReturnValue(new Vector4f(
                    ColorUtil.redF(col),
                    ColorUtil.greenF(col),
                    ColorUtil.blueF(col),
                    1.0f
            ));
        }
    }
}
