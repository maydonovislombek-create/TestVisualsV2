package com.testvisuals.core;

import com.testvisuals.modules.hud.*;
import com.testvisuals.modules.player.*;
import com.testvisuals.modules.render.*;
import com.testvisuals.modules.world.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<>();

    private ModuleManager() {}

    public static ModuleManager getInstance() {
        return INSTANCE;
    }

    public void init() {
        modules.clear();

        // HUD (5)
        modules.add(new WatermarkModule());
        modules.add(new TargetHudModule());
        modules.add(new KeystrokesModule());
        modules.add(new ArmorHudModule());
        modules.add(new CustomCrosshairModule());

        // World (5)
        modules.add(new JumpCirclesModule());
        modules.add(new HitParticlesModule());
        modules.add(new TrailsModule());
        modules.add(new TargetEspModule());
        modules.add(new BlockOverlayModule());

        // Player (3)
        modules.add(new ChinaHatModule());
        modules.add(new ViewModelModule());
        modules.add(new SmoothZoomModule());

        // Render (3)
        modules.add(new FullbrightModule());
        modules.add(new TimeChangerModule());
        modules.add(new NoHurtCamModule());
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> getModulesByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) {
                return (T) m;
            }
        }
        return null;
    }

    public Module getModuleByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    public void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }

    public void onRender2D(DrawContext context, float tickDelta) {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender2D(context, tickDelta);
            }
        }
    }

    public void onRender3D(WorldRenderContext context) {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender3D(context);
            }
        }
    }

    public void onAttackEntity(Entity target) {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onAttackEntity(target);
            }
        }
    }
}
