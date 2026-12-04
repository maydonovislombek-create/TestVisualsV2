package com.testvisuals.modules.render;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.ModeSetting;
import com.testvisuals.core.Module;

public class TimeChangerModule extends Module {
    public final ModeSetting timePreset = addSetting(new ModeSetting("Time", "Client-side world time", "Day", "Day", "Sunset", "Midnight"));
    public final BooleanSetting customFog = addSetting(new BooleanSetting("Custom Fog", "Override world fog color", false));
    public final ColorSetting fogColor = addSetting(new ColorSetting("Fog Color", "Custom fog tint", 0xFF2B224C));

    public TimeChangerModule() {
        super("TimeChanger", "Client-side world time selector (Day, Sunset, Midnight) and custom fog color.", Category.RENDER, false);
    }

    public long getTargetTime() {
        return switch (timePreset.getValue()) {
            case "Sunset" -> 12500L;
            case "Midnight" -> 18000L;
            default -> 6000L;
        };
    }
}
