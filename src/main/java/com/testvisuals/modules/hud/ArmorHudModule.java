package com.testvisuals.modules.hud;

import com.testvisuals.core.BooleanSetting;
import com.testvisuals.core.Category;
import com.testvisuals.core.ColorSetting;
import com.testvisuals.core.Module;
import com.testvisuals.core.NumberSetting;
import com.testvisuals.render.ColorUtil;
import com.testvisuals.render.Render2DUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.item.ItemStack;

import java.util.Collection;

public class ArmorHudModule extends Module {
    private final ColorSetting accentColor = addSetting(new ColorSetting("Accent Color", "Panel border color", 0xFF00E5FF));
    private final BooleanSetting showArmor = addSetting(new BooleanSetting("Show Armor", "Display equipped armor durability", true));
    private final BooleanSetting showPotions = addSetting(new BooleanSetting("Show Potions", "Display active potion timers", true));
    private final NumberSetting posX = addSetting(new NumberSetting("Pos X", "Horizontal position", 12.0, 0.0, 1200.0, 1.0));
    private final NumberSetting posY = addSetting(new NumberSetting("Pos Y", "Vertical position", 150.0, 0.0, 800.0, 1.0));

    public ArmorHudModule() {
        super("ArmorHUD", "Clean floating display for equipped armor durability and active potion timers.", Category.HUD, true);
    }

    @Override
    public void onRender2D(DrawContext context, float tickDelta) {
        if (mc.player == null) return;

        float x = posX.getFloat();
        float y = posY.getFloat();
        int accent = accentColor.getColor();

        if (showArmor.isEnabled()) {
            float armorW = 86.0f;
            int count = 0;
            for (int i = 3; i >= 0; i--) {
                if (!mc.player.getInventory().getArmorStack(i).isEmpty()) count++;
            }
            if (count > 0) {
                float armorH = count * 20.0f + 8.0f;
                Render2DUtil.drawGlassPanel(context, x, y, armorW, armorH, 6.0f, accent, ColorUtil.interpolate(accent, 0xFF7C4DFF, 0.5f), 1.0f);

                float rowY = y + 4.0f;
                for (int i = 3; i >= 0; i--) {
                    ItemStack stack = mc.player.getInventory().getArmorStack(i);
                    if (stack.isEmpty()) continue;

                    context.drawItem(stack, Math.round(x + 5.0f), Math.round(rowY + 2.0f));

                    if (stack.isDamageable()) {
                        int max = stack.getMaxDamage();
                        int rem = max - stack.getDamage();
                        int pct = Math.max(0, Math.min(100, Math.round((rem * 100.0f) / max)));
                        int durColor = pct > 50 ? 0xFF69F0AE : (pct > 25 ? 0xFFFFD54F : 0xFFFF5252);
                        context.drawTextWithShadow(mc.textRenderer, pct + "%", Math.round(x + 26.0f), Math.round(rowY + 6.0f), durColor);
                    } else {
                        context.drawTextWithShadow(mc.textRenderer, "INF", Math.round(x + 26.0f), Math.round(rowY + 6.0f), 0xFFE6EAF5);
                    }
                    rowY += 20.0f;
                }
                y += armorH + 6.0f;
            }
        }

        if (showPotions.isEnabled()) {
            Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
            if (!effects.isEmpty()) {
                float potW = 128.0f;
                float potH = effects.size() * 14.0f + 8.0f;
                Render2DUtil.drawGlassPanel(context, x, y, potW, potH, 6.0f, accent, ColorUtil.interpolate(accent, 0xFF7C4DFF, 0.5f), 1.0f);

                float rowY = y + 5.0f;
                for (StatusEffectInstance effect : effects) {
                    String name = effect.getEffectType().value().getName().getString();
                    String duration = StatusEffectUtil.getDurationText(effect, 1.0f, mc.world != null ? mc.world.getTickManager().getTickRate() : 20.0f).getString();
                    String line = name + " " + (effect.getAmplifier() + 1);
                    context.drawTextWithShadow(mc.textRenderer, line, Math.round(x + 6.0f), Math.round(rowY), 0xFFF0F4FF);
                    int durW = mc.textRenderer.getWidth(duration);
                    context.drawTextWithShadow(mc.textRenderer, duration, Math.round(x + potW - durW - 6.0f), Math.round(rowY), accent);
                    rowY += 14.0f;
                }
            }
        }
    }
}
