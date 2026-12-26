package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Setting;
import pl.zorza.client.ZorzaClient;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.TextHud;

public class ComboCounterHud extends TextHud {
    private final Setting.Bool card = add(new Setting.Bool("card", "Big card with time bar", false));
    private final Setting.Color color = add(new Setting.Color("color", "Card color", 0xFFA78BFA)).when(() -> card.value);
    private float pop = 0;
    private int prev = 0;
    private long lastNs = System.nanoTime();

    @Override
    public int width(MinecraftClient mc) { return card.value ? 78 : super.width(mc); }

    @Override
    public int height(MinecraftClient mc) { return card.value ? 34 : super.height(mc); }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc, boolean editor) {
        if (card.value && !editor && ZorzaClient.combo < 2) return;      // karta pokazuje się od 2 trafień
        super.render(ctx, mc, editor);
    }

    @Override
    public void draw(DrawContext ctx, MinecraftClient mc, boolean editor) {
        if (!card.value) {
            super.draw(ctx, mc, editor);
            return;
        }
        long ns = System.nanoTime();
        pop = Math.max(0, pop - (ns - lastNs) / 1e9f * 4);
        lastNs = ns;
        int n = editor ? 7 : ZorzaClient.combo, col = color.value | 0xFF000000;
        if (n > prev) pop = 1;
        prev = n;
        String s = String.valueOf(n);
        float size = 17 * (1 + 0.2f * pop * pop), w = R.width(s, 17, R.BOLD);
        R.centered(ctx, s, 9 + w / 2, R.midY(0, 34, size), size, R.mix(col, 0xFFFFFFFF, 0.3f + 0.5f * pop), R.BOLD);
        R.text(ctx, "COMBO", 15 + w, 9, 9, textColor.value, R.BOLD);
        float left = editor ? 0.65f : Math.max(0, 1 - (System.currentTimeMillis() - ZorzaClient.lastHitTime) / 3000f);
        int bw = Math.round(78 - 24 - w);
        ctx.fill(Math.round(15 + w), 22, Math.round(15 + w) + bw, 24, 0x20FFFFFF);
        ctx.fill(Math.round(15 + w), 22, Math.round(15 + w) + Math.round(bw * left), 24, col);
    }

    public ComboCounterHud() {
        super("combo_counter", "Combo Counter", "Hits in a row without taking damage.", Category.COMBAT, false, 0.01, 0.73);
    }

    public String icon() { return "3x"; }

    public String text(MinecraftClient mc) { return "Combo|" + ZorzaClient.combo + "x"; }
}
