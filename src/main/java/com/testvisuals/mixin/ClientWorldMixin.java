package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.render.TimeChangerModule;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        TimeChangerModule tc = ModuleManager.getInstance().getModule(TimeChangerModule.class);
        if (tc != null && tc.isEnabled()) {
            cir.setReturnValue(tc.getTargetTime());
        }
    }
}
