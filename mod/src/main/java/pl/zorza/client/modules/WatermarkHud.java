package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.HudModule;
import pl.zorza.client.module.Setting;

/** Logo Zora Client z FPS i pingiem. */
public class WatermarkHud extends HudModule {
    private final Setting.Bool fps = add(new Setting.Bool("fps", "Show FPS", true));
    private final Setting.Bool ping = add(new Setting.Bool("ping", "Show ping", true));
    private final Setting.Color accent = add(new Setting.Color("accent", "Logo color", 0xFF2F6BFF));

    public WatermarkHud() {
        super("watermark", "Watermark", "Zora Client logo with FPS and ping.", Category.HUD, false, 0.01, 0.02);
    }

    public String icon() { return "m_watermark"; }

    private String info(MinecraftClient mc) {
        StringBuilder b = new StringBuilder();
        if (fps.value) b.append(mc.getCurrentFps()).append(" fps");
        if (ping.value && mc.player != null && mc.getNetworkHandler() != null) {
            var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) b.append(b.isEmpty() ? "" : "  ·  ").append(e.getLatency()).append(" ms");
        }
        return b.toString();
    }

    @Override
    public int width(MinecraftClient mc) {
        String i = info(mc);
        return (int) Math.ceil(32 + R.width("Zora Client", 10, R.BOLD) + (i.isEmpty() ? 0 : 8 + R.width(i, 9, R.MEDIUM)));
    }

    @Override
    public int height(MinecraftClient mc) { return 20; }

    @Override
    public void draw(DrawContext c, MinecraftClient mc, boolean editor) {
        R.logo(c, 6, 3, 14, accent.value | 0xFF000000);
        R.shadowText(c, "Zora Client", 24, R.midY(0, 20, 10), 10, textColor.value, R.BOLD);
        String i = info(mc);
        if (!i.isEmpty()) R.shadowText(c, i, 32 + R.width("Zora Client", 10, R.BOLD), R.midY(0, 20, 9), 9, R.alpha(textColor.value, 0.75f), R.MEDIUM);
    }
}
