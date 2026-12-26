package pl.zorza.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;
import pl.zorza.client.Modules;
import pl.zorza.client.module.Setting;
import pl.zorza.client.modules.Waypoints;

import java.util.List;

/** Lista punktów: dodawanie, nazwa, współrzędne, kolor, ukrywanie i usuwanie. */
public class WaypointScreen extends ZScreen {
    private static final int ROW = 74;
    private int x, y, w, h;
    private double scroll = 0, target = 0;
    /** Edytowane pole: punkt i kolumna (0 nazwa, 1–3 x/y/z). */
    private Waypoints.Point edit;
    private int field = -1;
    private String buf = "";
    private final boolean pl = MinecraftClient.getInstance().getLanguageManager().getLanguage().startsWith("pl");

    public WaypointScreen() {
        super("Waypoints");
    }

    private String s(String a, String b) { return pl ? a : b; }

    private void layout() {
        w = Math.min(1180, W - 120);
        h = Math.min(820, H - 120);
        x = (W - w) / 2;
        y = (H - h) / 2;
    }

    private List<Waypoints.Point> list() { return Modules.WAYPOINTS.here(); }

    private double maxScroll() { return Math.max(0, list().size() * ROW - (h - 130)); }

    private int[] col(int f) {
        return f == 0 ? new int[]{x + 62, 330} : new int[]{x + 410 + (f - 1) * 118, 108};
    }

    @Override
    protected void draw(DrawContext c, double mx, double my, float delta) {
        layout();
        R.round(c, x, y, w, h, 22, R.PANEL);
        R.text(c, "Waypoints", x + 34, y + 30, 28, 0xFFFFFFFF, R.BOLD);
        boolean on = Modules.WAYPOINTS.enabled;
        button(c, mx, my, "add", x + w - 34 - 220, s("Dodaj tutaj", "Add here"), 220, R.ACCENT, R.onAccent());
        button(c, mx, my, "on", x + w - 34 - 400, on ? s("Włączone", "Enabled") : s("Wyłączone", "Disabled"), 168, on ? 0xFF1E6B2C : 0xFF2A2A33, 0xFFFFFFFF);
        List<Waypoints.Point> l = list();
        if (l.isEmpty()) R.centered(c, s("Nie masz tu jeszcze żadnych punktów", "You have no points here yet"), x + w / 2f, y + h / 2f, 18, R.MUTED, R.SEMI);
        scroll = smoothTo(scroll, Math.min(target, maxScroll()));
        scissor(c, x, y + 100, w, h - 124);
        for (int i = 0; i < l.size(); i++) {
            Waypoints.Point p = l.get(i);
            int ry = y + 104 + i * ROW - (int) scroll;
            if (ry > y + h || ry < y + 20) continue;
            R.round(c, x + 28, ry, w - 56, ROW - 10, 12, 0xFF18181D);
            R.round(c, x + 42, ry + 26, 12, 12, 6, p.on ? p.color | 0xFF000000 : 0xFF3A3A44);
            for (int f = 0; f < 4; f++) {
                int[] k = col(f);
                boolean ed = edit == p && field == f;
                R.round(c, k[0], ry + 12, k[1], 40, 9, ed ? 0xFF2A2A36 : 0xFF202027);
                String v = ed ? buf + (System.currentTimeMillis() / 500 % 2 == 0 ? "|" : "") : f == 0 ? p.name : String.valueOf(f == 1 ? p.x : f == 2 ? p.y : p.z);
                if (f > 0) R.text(c, f == 1 ? "X" : f == 2 ? "Y" : "Z", k[0] + 10, R.midY(ry + 12, 40, 13), 13, R.MUTED, R.SEMI);
                R.text(c, v, k[0] + (f == 0 ? 14 : 28), R.midY(ry + 12, 40, 15), 15, p.on ? 0xFFFFFFFF : 0xFF8C8C96, R.SEMI);
            }
            int sx = x + 776;
            for (int q = 0; q < 6; q++) R.round(c, sx + q * 30, ry + 20, 24, 24, 7, Setting.Color.PALETTE[2 + q] );
            mini(c, mx, my, x + w - 200, ry + 12, p.on ? s("Ukryj", "Hide") : s("Pokaż", "Show"), "v" + i, 82);
            mini(c, mx, my, x + w - 110, ry + 12, "✕", "d" + i, 44);
        }
        endScissor(c);
    }

    private void button(DrawContext c, double mx, double my, String key, int bx, String label, int bw, int bg, int fg) {
        float t = hover(key, R.in(mx, my, bx, y + 26, bw, 46));
        R.round(c, bx, y + 26, bw, 46, 11, R.mix(bg | 0xFF000000, 0xFFFFFFFF, t * 0.12f));
        R.centered(c, label, bx + bw / 2f, R.midY(y + 26, 46, 16), 16, fg, R.SEMI);
    }

    private void mini(DrawContext c, double mx, double my, int bx, int by, String label, String key, int bw) {
        float t = hover(key, R.in(mx, my, bx, by, bw, 40));
        R.round(c, bx, by, bw, 40, 9, R.mix(0xFF26262E, 0xFF3A3A46, t));
        R.centered(c, label.equals("✕") ? "X" : label, bx + bw / 2f, R.midY(by, 40, 14), 14, 0xFFFFFFFF, R.SEMI);
    }

    private void commit() {
        if (edit == null) return;
        if (field == 0) {
            if (!buf.isBlank()) edit.name = buf.trim();
        } else try {
            int v = Integer.parseInt(buf.trim());
            if (field == 1) edit.x = v;
            else if (field == 2) edit.y = v;
            else edit.z = v;
        } catch (NumberFormatException ignored) {
        }
        edit = null;
        Modules.WAYPOINTS.save();
    }

    @Override
    protected boolean click(double mx, double my, int button) {
        layout();
        commit();
        if (R.in(mx, my, x + w - 254, y + 26, 220, 46)) {
            Modules.WAYPOINTS.addHere(s("Punkt ", "Point ") + (list().size() + 1));
            if (!Modules.WAYPOINTS.enabled) Modules.WAYPOINTS.setEnabled(true);
            target = maxScroll();
            return true;
        }
        if (R.in(mx, my, x + w - 434, y + 26, 168, 46)) {
            Modules.WAYPOINTS.toggle();
            return true;
        }
        if (my < y + 100 || my > y + h - 24) return true;
        List<Waypoints.Point> l = list();
        for (int i = 0; i < l.size(); i++) {
            Waypoints.Point p = l.get(i);
            int ry = y + 104 + i * ROW - (int) scroll;
            if (!R.in(mx, my, x + 28, ry, w - 56, ROW - 10)) continue;
            for (int f = 0; f < 4; f++) {
                int[] k = col(f);
                if (!R.in(mx, my, k[0], ry + 12, k[1], 40)) continue;
                edit = p;
                field = f;
                buf = f == 0 ? p.name : String.valueOf(f == 1 ? p.x : f == 2 ? p.y : p.z);
                return true;
            }
            int q = (int) Math.floor((mx - x - 776) / 30);
            if (q >= 0 && q < 6) p.color = Setting.Color.PALETTE[2 + q];
            else if (R.in(mx, my, x + w - 200, ry + 12, 82, 40)) p.on = !p.on;
            else if (R.in(mx, my, x + w - 110, ry + 12, 44, 40)) l.remove(i);
            Modules.WAYPOINTS.save();
            return true;
        }
        return true;
    }

    @Override
    protected boolean scroll(double mx, double my, double v) {
        target = Math.max(0, Math.min(maxScroll(), target - v * 80));
        return true;
    }

    @Override
    protected boolean typed(char chr, int modifiers) {
        if (edit == null) return false;
        boolean ok = field == 0 ? chr >= 32 && buf.length() < 28 : (Character.isDigit(chr) || (chr == '-' && buf.isEmpty())) && buf.length() < 9;
        if (ok) buf += chr;
        return true;
    }

    @Override
    protected boolean key(int key, int scan, int mods) {
        if (edit == null) return false;
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!buf.isEmpty()) buf = buf.substring(0, buf.length() - 1);
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) commit();
        else if (key == GLFW.GLFW_KEY_ESCAPE) edit = null;
        return true;
    }

    @Override
    public void removed() { commit(); }
}
