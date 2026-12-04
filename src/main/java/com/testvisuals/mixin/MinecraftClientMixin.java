package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.hud.KeystrokesModule;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void onDoAttack(CallbackInfoReturnable<Boolean> cir) {
        KeystrokesModule ks = ModuleManager.getInstance().getModule(KeystrokesModule.class);
        if (ks != null && ks.isEnabled()) {
            ks.registerClick(0);
        }
    }

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void onDoItemUse(CallbackInfo ci) {
        KeystrokesModule ks = ModuleManager.getInstance().getModule(KeystrokesModule.class);
        if (ks != null && ks.isEnabled()) {
            ks.registerClick(1);
        }
    }
}
