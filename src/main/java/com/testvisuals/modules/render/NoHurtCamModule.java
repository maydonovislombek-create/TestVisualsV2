package com.testvisuals.modules.render;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;

public class NoHurtCamModule extends Module {
    public final BooleanSetting disableShake = addSetting(new BooleanSetting("No Hurt Shake", "Disable camera tilt when damaged", true));
    public final BooleanSetting customHitColor = addSetting(new BooleanSetting("Custom HitColor", "Tint damaged entities with custom color", false));
    public final ColorSetting hitColor = addSetting(new ColorSetting("Hit Color", "Entity hurt flash tint", 0x997C4DFF));

    public NoHurtCamModule() {
        super("NoHurtCam", "Disables camera shake on damage and customizes entity HitColor tint.", Category.RENDER, true);
    }
}
