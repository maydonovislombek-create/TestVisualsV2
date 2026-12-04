package com.testvisuals.mixin;

import com.testvisuals.core.ModuleManager;
import com.testvisuals.modules.render.FullbrightModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.LightmapTextureManager;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Shadow @Final private SimpleFramebuffer lightmapFramebuffer;
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "update", at = @At("TAIL"))
    private void onUpdateTail(float delta, CallbackInfo ci) {
        FullbrightModule fb = ModuleManager.getInstance().getModule(FullbrightModule.class);
        if (fb != null && fb.isEnabled()) {
            float b = fb.brightness.getFloat();
            this.lightmapFramebuffer.beginWrite(false);
            GL11.glClearColor(b, b, b, 1.0f);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
            this.lightmapFramebuffer.endWrite();
            this.client.getFramebuffer().beginWrite(false);
        }
    }
}
