package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;
import pl.zorza.client.Media;
import pl.zorza.client.fx.View;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

/** Cinematic Text: duży napis stojący w świecie przed tobą, pojawia się litera po literze. */
public class SkyText extends Module {
    private final Setting.Text text = add(new Setting.Text("text", "Your text", "", 60, "Zora Client"));
    private final Setting.Bool song = add(new Setting.Bool("song", "Show the Spotify song title", false));
    private final Setting.Num size = add(new Setting.Num("size", "Letter size", 1.0, 0.3, 3.0, 0.1));
    private final Setting.Num distance = add(new Setting.Num("distance", "Distance from you (blocks)", 12, 4, 40, 1));
    private final Setting.Num height = add(new Setting.Num("height", "Height (blocks)", 2.5, -2, 15, 0.5));
    private final Setting.Num spread = add(new Setting.Num("spread", "Letter spacing", 0.1, 0, 1, 0.05));
    private final Setting.Num stay = add(new Setting.Num("stay", "Moves when you go away (seconds)", 5, 1, 30, 1));
    private final Setting.Bool glow = add(new Setting.Bool("glow", "Letter glow", true));
    private final Setting.Color color = add(new Setting.Color("color", "Text color", 0xFFFFFFFF));
    private final Setting.Color glowColor = add(new Setting.Color("glow_color", "Glow color", 0xFF7C4DFF)).when(() -> glow.value);

    private Vec3d at;
    private double dx, dz;
    private long shownAt, awaySince;
    private String last = "";

    public SkyText() {
        super("cinematic_text", "Cinematic Text", "Your text standing in the world in front of you, letter by letter.", Category.VISUAL, false);
    }

    public String icon() { return "m_text"; }

    @Override
    public void onDisable() { at = null; }

    private void place(MinecraftClient mc) {
        double yaw = Math.toRadians(mc.player.getYaw());
        dx = -Math.sin(yaw);
        dz = Math.cos(yaw);
        at = new Vec3d(mc.player.getX() + dx * distance.value, mc.player.getEyePos().y + height.value, mc.player.getZ() + dz * distance.value);
        shownAt = System.currentTimeMillis();
        awaySince = 0;
    }

    public void draw(DrawContext c, MinecraftClient mc) {
        if (!enabled) return;
        Media.Song m = Media.song;
        String s = song.value && m != null ? m.title() : text.value.isBlank() ? "Zora Client" : text.value;
        long now = System.currentTimeMillis();
        double far = at == null ? 1e9 : Math.hypot(at.x - mc.player.getX(), at.z - mc.player.getZ());
        if (at == null || far > 200 || !s.equals(last)) place(mc);
        else if (Math.abs(far - distance.value) > distance.value * 0.6 + 4) {
            if (awaySince == 0) awaySince = now;
            if (now - awaySince > stay.value * 1000) place(mc);
        } else awaySince = 0;
        last = s;
        // litery stoją w rzędzie prostopadle do kierunku, w którym patrzyłeś
        float unit = (float) size.value, gap = (float) spread.value * unit;
        float[] w = new float[s.length()];
        float total = 0;
        for (int i = 0; i < w.length; i++) total += w[i] = (s.charAt(i) == ' ' ? 0.32f : R.width(s.substring(i, i + 1), 1f, R.BOLD)) * unit + gap;
        R.pxPerUnit = (float) mc.getWindow().getScaleFactor();
        float x = -total / 2;
        for (int i = 0; i < w.length; i++) {
            float mid = x + w[i] / 2, t = Math.max(0, Math.min(1, (now - shownAt - i * 45L) / 450f));
            x += w[i];
            if (t <= 0 || s.charAt(i) == ' ') continue;
            float ease = 1 - (1 - t) * (1 - t);
            double wx = at.x - dz * mid, wz = at.z + dx * mid, wy = at.y - (1 - ease) * 0.6;
            float[] p = View.project(wx, wy, wz), q = View.project(wx, wy + unit, wz);
            if (p == null || q == null) continue;
            float px = Math.abs(p[1] - q[1]);
            if (px < 3 || px > 600) continue;
            String ch = s.substring(i, i + 1);
            float lx = p[0] - R.width(ch, px, R.BOLD) / 2;
            if (glow.value) for (int k = 0; k < 8; k++) {
                double a = k * Math.PI / 4;
                R.text(c, ch, lx + (float) Math.cos(a) * px * 0.05f, q[1] + (float) Math.sin(a) * px * 0.05f, px, R.alpha(glowColor.value | 0xFF000000, 0.16f * ease), R.BOLD);
            }
            R.text(c, ch, lx, q[1], px, R.alpha(color.value | 0xFF000000, ease), R.BOLD);
        }
    }
}
