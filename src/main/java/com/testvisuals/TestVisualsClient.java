package com.testvisuals;

import com.testvisuals.core.ConfigManager;
import com.testvisuals.core.Module;
import com.testvisuals.core.ModuleManager;
import com.testvisuals.gui.ClickGuiScreen;
import com.testvisuals.modules.player.SmoothZoomModule;
import com.testvisuals.render.AnimationUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

public class TestVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "testvisuals";
    private static KeyBinding clickGuiKey;
    private static ClickGuiScreen clickGuiScreen;
    private final Map<Integer, Boolean> keyStates = new HashMap<>();

    @Override
    public void onInitializeClient() {
        ModuleManager.getInstance().init();
        ConfigManager.getInstance().load();

        clickGuiScreen = new ClickGuiScreen();
        clickGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.testvisuals.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.testvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (clickGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(clickGuiScreen);
                } else if (client.currentScreen == clickGuiScreen) {
                    clickGuiScreen.close();
                }
            }

            if (client.currentScreen == null) {
                handleModuleKeybinds(client);
            }

            ModuleManager.getInstance().onTick();
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            AnimationUtil.updateFrame();
            ModuleManager.getInstance().onRender2D(drawContext, tickCounter.getTickDelta(true));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            ModuleManager.getInstance().onRender3D(context);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && player == MinecraftClient.getInstance().player) {
                ModuleManager.getInstance().onAttackEntity(entity);
            }
            return ActionResult.PASS;
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> ConfigManager.getInstance().save()));
    }

    private void handleModuleKeybinds(MinecraftClient client) {
        long handle = client.getWindow().getHandle();
        for (Module mod : ModuleManager.getInstance().getModules()) {
            if (mod instanceof SmoothZoomModule) continue; // Hold-to-zoom handled directly
            int key = mod.getKeybind();
            if (key == GLFW.GLFW_KEY_UNKNOWN) continue;

            boolean pressed = InputUtil.isKeyPressed(handle, key);
            boolean wasPressed = keyStates.getOrDefault(key, false);
            if (pressed && !wasPressed) {
                mod.toggle();
                ConfigManager.getInstance().save();
            }
            keyStates.put(key, pressed);
        }
    }
}
