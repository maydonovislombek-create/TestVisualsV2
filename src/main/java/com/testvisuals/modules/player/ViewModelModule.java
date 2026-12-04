package com.testvisuals.modules.player;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;

public class ViewModelModule extends Module {
    public final NumberSetting posX = addSetting(new NumberSetting("Offset X", "Horizontal hand offset", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting posY = addSetting(new NumberSetting("Offset Y", "Vertical hand offset", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting posZ = addSetting(new NumberSetting("Offset Z", "Depth hand offset", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting scale = addSetting(new NumberSetting("Scale", "Item scale multiplier", 1.0, 0.4, 1.8, 0.05));
    public final NumberSetting rotX = addSetting(new NumberSetting("Rotate X", "Pitch rotation in degrees", 0.0, -90.0, 90.0, 1.0));
    public final NumberSetting rotY = addSetting(new NumberSetting("Rotate Y", "Yaw rotation in degrees", 0.0, -90.0, 90.0, 1.0));
    public final NumberSetting rotZ = addSetting(new NumberSetting("Rotate Z", "Roll rotation in degrees", 0.0, -90.0, 90.0, 1.0));
    public final NumberSetting swingSpeed = addSetting(new NumberSetting("Swing Speed", "1.7-style swing speed multiplier", 1.0, 0.3, 2.5, 0.05));
    public final BooleanSetting oldSwing = addSetting(new BooleanSetting("1.7 Swing", "Classic 1.7-style item swing tilt", true));

    public ViewModelModule() {
        super("ViewModel", "Customize hand item position, scale, rotation, and 1.7-style swing animation.", Category.PLAYER, false);
    }
}
