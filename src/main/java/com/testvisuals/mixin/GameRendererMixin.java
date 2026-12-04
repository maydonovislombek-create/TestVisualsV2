package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.player.SmoothZoomModule;
import com.testvisuals.modules.render.NoHurtCamModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        SmoothZoomModule zoom = ModuleManager.getInstance().getModule(SmoothZoomModule.class);
        if (zoom != null && zoom.isEnabled()) {
            cir.setReturnValue(zoom.modifyFov(cir.getReturnValue()));
        }
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onTiltViewWhenHurt(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        NoHurtCamModule hurtCam = ModuleManager.getInstance().getModule(NoHurtCamModule.class);
        if (hurtCam != null && hurtCam.isEnabled() && hurtCam.disableShake.isEnabled()) {
            ci.cancel();
        }
    }
}
