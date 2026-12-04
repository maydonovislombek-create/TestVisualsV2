package com.testvisuals.core;

import com.testvisuals.render.AnimationUtil;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private int keybind = GLFW.GLFW_KEY_UNKNOWN;
    private final List<Setting<?>> settings = new ArrayList<>();

    private float toggleAnimation = 0.0f;

    protected Module(String name, String description, Category category) {
        this(name, description, category, false);
    }

    protected Module(String name, String description, Category category, boolean defaultEnabled) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.toggleAnimation = defaultEnabled ? 1.0f : 0.0f;
    }

    protected <T extends Setting<?>> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) {
            onEnable();
        } else {
            onDisable();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public int getKeybind() {
        return keybind;
    }

    public void setKeybind(int keybind) {
        this.keybind = keybind;
    }

    public List<Setting<?>> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public Setting<?> getSettingByName(String name) {
        for (Setting<?> s : settings) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    public float getToggleAnimation(float deltaSeconds) {
        float target = enabled ? 1.0f : 0.0f;
        toggleAnimation = AnimationUtil.lerp(toggleAnimation, target, Math.min(1.0f, deltaSeconds * 12.0f));
        return toggleAnimation;
    }

    public float getToggleAnimation() {
        return toggleAnimation;
    }

    public void onEnable() {}

    public void onDisable() {}

    public void onTick() {}

    public void onRender2D(DrawContext context, float tickDelta) {}

    public void onRender3D(WorldRenderContext context) {}

    public void onAttackEntity(Entity target) {}
}
