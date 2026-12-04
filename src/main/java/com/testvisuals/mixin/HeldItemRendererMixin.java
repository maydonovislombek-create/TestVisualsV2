package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.player.ViewModelModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float modifySwingProgress(float swingProgress) {
        ViewModelModule vm = ModuleManager.getInstance().getModule(ViewModelModule.class);
        if (vm != null && vm.isEnabled() && swingProgress > 0.0f) {
            return Math.min(1.0f, swingProgress * vm.swingSpeed.getFloat());
        }
        return swingProgress;
    }

    @Inject(
            method = "renderFirstPersonItem",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V")
    )
    private void onBeforeRenderItem(
            AbstractClientPlayerEntity player,
            float tickDelta,
            float pitch,
            Hand hand,
            float swingProgress,
            ItemStack item,
            float equipProgress,
            MatrixStack matrices,
            VertexConsumerProvider vertexConsumers,
            int light,
            CallbackInfo ci
    ) {
        ViewModelModule vm = ModuleManager.getInstance().getModule(ViewModelModule.class);
        if (vm == null || !vm.isEnabled()) return;

        float side = (hand == Hand.MAIN_HAND) ? 1.0f : -1.0f;
        matrices.translate(vm.posX.getFloat() * side, vm.posY.getFloat(), vm.posZ.getFloat());

        if (vm.oldSwing.isEnabled() && swingProgress > 0.0f) {
            float swingSin = (float) Math.sin(Math.sqrt(swingProgress) * Math.PI);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * swingSin * 18.0f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(side * swingSin * -10.0f));
        }

        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(vm.rotX.getFloat()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(vm.rotY.getFloat() * side));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(vm.rotZ.getFloat() * side));

        float s = vm.scale.getFloat();
        matrices.scale(s, s, s);
    }
}
