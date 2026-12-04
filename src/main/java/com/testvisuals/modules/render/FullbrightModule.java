package com.testvisuals.modules.render;

import com.testvisuals.core.Category;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;

public class FullbrightModule extends Module {
    public final NumberSetting brightness = addSetting(new NumberSetting("Brightness", "Client-side light level boost", 1.0, 0.2, 1.0, 0.05));

    public FullbrightModule() {
        super("Fullbright", "Client-side maximum lighting so caves and night are completely bright.", Category.RENDER, true);
    }
}
