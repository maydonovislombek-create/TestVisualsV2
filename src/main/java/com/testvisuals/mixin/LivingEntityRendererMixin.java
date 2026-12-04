package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.render.NoHurtCamModule;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    @Inject(method = "getMixColor", at = @At("HEAD"), cancellable = true)
    private void onGetMixColor(S state, CallbackInfoReturnable<Integer> cir) {
        if (!state.hurt) return;
        NoHurtCamModule mod = ModuleManager.getInstance().getModule(NoHurtCamModule.class);
        if (mod != null && mod.isEnabled() && mod.customHitColor.isEnabled()) {
            cir.setReturnValue(mod.hitColor.getColor());
        }
    }
}
