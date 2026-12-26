package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.zorza.client.Media;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.HudModule;
import pl.zorza.client.module.Setting;

/** Aktualny utwór ze Spotify z paskiem postępu i sterowaniem klawiszami. */
public class SpotifyHud extends HudModule {
    private final Setting.Color color = add(new Setting.Color("color", "Color", 0xFF22C55E));
    private final Setting.Bool gradient = add(new Setting.Bool("gradient", "Gradient", false));
    private final Setting.Color color2 = add(new Setting.Color("color2", "Second color", 0xFF7CFFB0)).when(() -> gradient.value);

    public SpotifyHud() {
        super("spotify", "Spotify", "Current song with progress. Keys: [ previous, ] next, \\\\ pause. Windows only.", Category.HUD, false, 0.80, 0.30);
        add(new Setting.Info("state", "Status", () -> !Media.SUPPORTED ? "Windows only" : Media.song == null ? "Spotify not detected" : Media.song.playing() ? "Playing" : "Paused"));
        add(new Setting.Action("prev", "Previous song", "Previous", () -> Media.command("prev")));
        add(new Setting.Action("toggle", "Play / pause", "Pause", () -> Media.command("toggle")));
        add(new Setting.Action("next", "Next song", "Next", () -> Media.command("next")));
    }

    public String icon() { return "m_music"; }

    @Override
    public int width(MinecraftClient mc) { return 160; }

    @Override
    public int height(MinecraftClient mc) { return 40; }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc, boolean editor) {
        if (editor || Media.song != null) super.render(ctx, mc, editor);
    }

    private static String time(long ms) { return ms / 60000 + ":" + String.format("%02d", ms / 1000 % 60); }

    private static String cut(String s, float max, float size, net.minecraft.util.Identifier f) {
        if (R.width(s, size, f) <= max) return s;
        while (s.length() > 1 && R.width(s + "…", size, f) > max) s = s.substring(0, s.length() - 1);
        return s + "…";
    }

    @Override
    public void draw(DrawContext c, MinecraftClient mc, boolean editor) {
        Media.Song s = Media.song != null ? Media.song : new Media.Song("Song title", "Artist", true, 74000, 200000, System.currentTimeMillis());
        int col = color.value | 0xFF000000, end = gradient.value ? color2.value | 0xFF000000 : col;
        R.round(c, 6, 6, 22, 22, 6, R.alpha(col, 0.22f));
        // cztery skaczące słupki (stoją, gdy pauza)
        for (int i = 0; i < 4; i++) {
            float h = s.playing() ? 4 + 5 * (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() % 1000000 / 140.0 + i * 1.7)) : 3;
            c.fill(10 + i * 4, Math.round(23 - h), 12 + i * 4, 23, R.mix(col, end, i / 3f));
        }
        R.shadowText(c, cut(s.title(), 120, 10, R.SEMI), 34, 7, 10, textColor.value, R.SEMI);
        R.text(c, cut(s.artist(), 120, 8, R.MEDIUM), 34, 19, 8, R.alpha(textColor.value, 0.65f), R.MEDIUM);
        long pos = s.now();
        if (s.dur() <= 0) return;
        String a = time(pos), b = time(s.dur());
        float wa = R.width(a, 7, R.MEDIUM), wb = R.width(b, 7, R.MEDIUM);
        R.text(c, a, 6, 31, 7, R.alpha(textColor.value, 0.6f), R.MEDIUM);
        R.text(c, b, 154 - wb, 31, 7, R.alpha(textColor.value, 0.6f), R.MEDIUM);
        int x0 = Math.round(10 + wa), x1 = Math.round(150 - wb), n = Math.round((x1 - x0) * Math.min(1f, (float) pos / s.dur()));
        c.fill(x0, 33, x1, 35, 0x24FFFFFF);
        for (int i = 0; i < n; i++) c.fill(x0 + i, 33, x0 + i + 1, 35, R.mix(col, end, (float) i / Math.max(1, x1 - x0)));
    }
}
