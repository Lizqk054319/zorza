package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

public class LowHp extends Module {
    public final Setting.Num threshold = add(new Setting.Num("threshold", "Below % of health", 35, 10, 60, 5));
    public final Setting.Num strength = add(new Setting.Num("strength", "Strength %", 80, 10, 100, 5));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFF2B3D));

    public LowHp() {
        super("low_hp", "Low HP", "Screen edges pulse when you are low on health.", Category.COMBAT, false);
    }

    public String icon() { return "m_heart"; }

    private float shown = 0;
    private long lastFrame = System.nanoTime();

    public void draw(net.minecraft.client.gui.DrawContext c, net.minecraft.client.MinecraftClient mc) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f), target = 0;
        lastFrame = now;
        var p = mc.player;
        if (enabled && !p.isCreative() && !p.isSpectator() && p.isAlive()) {
            float r = p.getHealth() / Math.max(1f, p.getMaxHealth()), thr = (float) threshold.value / 100f;
            if (r <= thr) target = 1 - r / thr * 0.6f;
        }
        shown += (target - shown) * Math.min(1, dt * 7);
        if (shown < 0.01f) return;
        float pulse = 0.75f + 0.25f * (float) Math.sin(now / 1e9 % 1000 * 5);
        int col = pl.zorza.client.gui.R.alpha((color.value & 0xFFFFFF) | 0xC8000000, shown * pulse * (float) strength.value / 100f), none = col & 0xFFFFFF;
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight(), ev = Math.round(h * 0.22f), eh = Math.round(w * 0.14f);
        c.fillGradient(0, 0, w, ev, col, none);
        c.fillGradient(0, h - ev, w, h, none, col);
        for (int i = 0; i < 24; i++) {
            int a = eh * i / 24, b = eh * (i + 1) / 24, k = pl.zorza.client.gui.R.alpha(col, 1 - (i + 0.5f) / 24);
            c.fill(a, 0, b, h, k);
            c.fill(w - b, 0, w - a, h, k);
        }
    }
}
