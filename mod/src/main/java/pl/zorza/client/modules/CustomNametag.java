package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.fx.View;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;

/** Własny napis nad twoją głową (widzisz go w F5). */
public class CustomNametag extends Module {
    public final Setting.Text line1 = add(new Setting.Text("line1", "First line", "", 32, "your nick"));
    public final Setting.Text line2 = add(new Setting.Text("line2", "Second line", "", 32, "empty"));
    public final Setting.Choice icon = add(new Setting.Choice("icon", "Icon", "Zora", () -> List.of("None", "Zora", "Heart", "Sparkles", "Skull", "Halo")));
    public final Setting.Choice font = add(new Setting.Choice("font", "Font", "Bold", () -> List.of("Bold", "Semibold", "Medium")));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFFFFFF));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.5, 3.0, 0.1));
    public final Setting.Num height = add(new Setting.Num("height", "Height", 0.5, 0.0, 2.0, 0.05));
    public final Setting.Bool background = add(new Setting.Bool("background", "Background", true));

    public CustomNametag() {
        super("custom_nametag", "Name Tag", "Your own text with an icon above your head (F5). Only you see it.", Category.VISUAL, false);
    }

    public String icon() { return "m_nametag"; }

    public void draw(DrawContext c, MinecraftClient mc) {
        if (!enabled || mc.options.getPerspective().isFirstPerson()) return;
        Vec3d p = mc.player.getLerpedPos(Gfx.frameDelta(mc));
        float[] s = View.project(p.x, p.y + mc.player.getHeight() + height.value, p.z);
        if (s == null) return;
        float k = 14f * (float) size.value * Math.max(0.6f, Math.min(2f, 4f / s[2])), k2 = k * 0.72f;
        var f = switch (font.value) {
            case "Semibold" -> R.SEMI;
            case "Medium" -> R.MEDIUM;
            default -> R.BOLD;
        };
        R.pxPerUnit = (float) mc.getWindow().getScaleFactor();
        String a = line1.value.isBlank() ? mc.player.getName().getString() : line1.value, b = line2.value.trim();
        boolean ic = !icon.value.equals("None");
        float w1 = R.width(a, k, f) + (ic ? k * 1.25f : 0), w2 = b.isEmpty() ? 0 : R.width(b, k2, R.MEDIUM);
        int w = Math.round(Math.max(w1, w2)), h = Math.round(k + (b.isEmpty() ? 0 : k2 * 1.25f));
        int x = Math.round(s[0] - w / 2f), y = Math.round(s[1] - h);
        if (background.value) R.round(c, x - 6, y - 4, w + 12, h + 7, 5, 0x990C0C10);
        int col = color.value | 0xFF000000, is = Math.round(k);
        float tx = s[0] - w1 / 2f;
        if (ic) {
            if (icon.value.equals("Zora")) R.logo(c, Math.round(tx), y, is, col);
            else R.icon(c, switch (icon.value) {
                case "Heart" -> "heart_fill";
                case "Skull" -> "m_skull";
                case "Halo" -> "m_halo";
                default -> "sparkles";
            }, Math.round(tx), y, is, col);
            tx += k * 1.25f;
        }
        R.shadowText(c, a, tx, y + k * 0.08f, k, col, f);
        if (!b.isEmpty()) R.shadowText(c, b, s[0] - w2 / 2f, y + k * 1.15f, k2, R.alpha(col, 0.75f), R.MEDIUM);
    }
}
