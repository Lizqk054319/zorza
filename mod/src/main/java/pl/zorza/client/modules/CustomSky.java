package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;
import pl.zorza.client.fx.WorldFx;

import java.util.List;
public class CustomSky extends Module {
    private static final String[] NAMES = {"Custom", "Sakura", "Sunset", "Neon", "Galaxy", "Violet", "Ice", "Toxic", "Blood", "Mint", "Golden hour"};
    private static final int[][] COLORS = {{0, 0}, {15630256, 16766694}, {5978764, 16747084}, {2755166, 16722902}, {722480, 6960592}, {9055202, 13144319},
            {4886754, 0xDDF4FF}, {1006122, 11075388}, {4851206, 16726827}, {2074778, 13238255}, {15237178, 16771496}};
    public final Setting.Choice preset = add(new Setting.Choice("preset", "Sky", "Sakura",
            () -> List.of(NAMES)));
    public final Setting.Color sky = add(new Setting.Color("sky", "Sky color", 0xFF8A2BE2)).when(() -> preset.value.equals("Custom"));
    public final Setting.Color hor = add(new Setting.Color("horizon", "Horizon color", 0xFFC890FF)).when(() -> preset.value.equals("Custom"));
    public final Setting.Num opacity = add(new Setting.Num("opacity", "Strength %", 85, 20, 100, 5));
    public final Setting.Bool night = add(new Setting.Bool("night", "Darker at night", true));
    public final Setting.Bool fog = add(new Setting.Bool("fog", "Color distant fog too", true));

    public CustomSky() {
        super("custom_sky", "Custom Sky", "Your own colors of the sky and the horizon.", Category.VISUAL, false);
    }

    public String icon() { return "m_sky"; }

    public boolean active(MinecraftClient mc) {
        return enabled && mc.world != null && mc.world.getRegistryKey() == World.OVERWORLD;
    }

    private int pick(int i, Setting.Color own) {
        int k = List.of(NAMES).indexOf(preset.value);
        return k <= 0 ? own.value & 0xFFFFFF : COLORS[k][i];
    }

    private int dim(MinecraftClient mc, int rgb) {
        if (!night.value) return rgb;
        // pora dnia z zegara świata: 6000 = południe, 18000 = północ
        double t = Math.floorMod(mc.world.getTimeOfDay() - 6000L, 24000L) / 24000.0;
        float f = (float) Math.max(0, Math.min(1, Math.cos(t * Math.PI * 2) * 2 + 0.5));
        return WorldFx.mix(0, rgb, 0.12f + 0.88f * f);
    }

    public int top(MinecraftClient mc, float delta) { return dim(mc, pick(0, sky)); }

    public int horizon(MinecraftClient mc, float delta) { return dim(mc, pick(1, hor)); }

    /** Kolor mgły w oddali albo -1, gdy gra ma użyć swojego. */
    public int fogColor() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!active(mc) || !fog.value || mc.player == null || mc.player.isSubmergedInWater() || mc.player.isInLava()) return -1;
        return horizon(mc, 0);
    }
}
