package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.mixin.OverlayTextureAccessor;
public class HitColor extends Module {
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFF2F6BFF));
    public final Setting.Num strength = add(new Setting.Num("strength", "Strength %", 60, 15, 95, 5));

    public HitColor() {
        super("hit_color", "Hit Color", "Changes the red flash of players and mobs that take damage.", Category.COMBAT, false);
    }

    public String icon() { return "m_palette"; }

    private int applied = 0;

    @Override
    public void onTick(MinecraftClient mc) { apply(mc, (Math.round(255 * (1 - (float) strength.value / 100f)) << 24) | (color.value & 0xFFFFFF)); }

    @Override
    public void onDisable() { apply(MinecraftClient.getInstance(), 0xB2FF0000); }

    /** Gra trzyma kolor "zranienia" w górnej połowie małej tekstury 16x16. */
    private void apply(MinecraftClient mc, int argb) {
        if (argb == applied || mc.gameRenderer == null) return;
        var tex = ((OverlayTextureAccessor) mc.gameRenderer.getOverlayTexture()).zorza$texture();
        if (tex == null || tex.getImage() == null) return;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) Gfx.pixel(tex.getImage(), x, y, argb);
        tex.upload();
        applied = argb;
    }
}
