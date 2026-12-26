package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.compat.M;
import pl.zorza.client.fx.Combat;
import pl.zorza.client.fx.View;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.HudModule;
import pl.zorza.client.module.Setting;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Karta przeciwnika: skin, życie, odległość i ekwipunek. */
public class TargetHud extends HudModule {
    private final Setting.Bool track = add(new Setting.Bool("track", "Follow the player", false));
    private final Setting.Bool hearts = add(new Setting.Bool("hearts", "Health in hearts", true));
    private final Setting.Bool gear = add(new Setting.Bool("gear", "Armor and weapon", true));
    private final Setting.Color color = add(new Setting.Color("color", "Color", 0xFF2F6BFF));

    private LivingEntity drawn;
    private float appear = 0, shown = 0, trail = 0;
    private long lastNs = System.nanoTime();

    public TargetHud() {
        super("target_hud", "Target HUD", "Health, distance and gear of the player you look at or fight.", Category.COMBAT, false, 0.56, 0.55);
    }

    public String icon() { return "m_target_hud"; }

    @Override
    public int width(MinecraftClient mc) { return 172; }

    @Override
    public int height(MinecraftClient mc) { return gear.value ? 72 : 48; }

    @Override
    public void render(DrawContext ctx, MinecraftClient mc, boolean editor) {
        long ns = System.nanoTime();
        float dt = Math.min(0.1f, (ns - lastNs) / 1e9f);
        lastNs = ns;
        LivingEntity t = editor ? null : Combat.target();
        appear = editor ? 1 : appear + ((t != null ? 1 : 0) - appear) * Math.min(1, dt * 14);
        if (t != null && t != drawn) shown = trail = t.getHealth();
        if (t != null) drawn = t;
        if (appear < 0.05f || (!editor && (drawn == null || drawn.isRemoved()))) return;
        float hp = editor ? 13 : Math.max(0, drawn.getHealth()), max = editor ? 20 : Math.max(1, drawn.getMaxHealth());
        if (editor) shown = trail = hp;
        shown += (hp - shown) * Math.min(1, dt * 10);
        trail = hp >= trail ? hp : Math.max(hp, trail - dt * max * 0.35f);

        double ofx = fx, ofy = fy;
        if (track.value && !editor) {
            Vec3d p = drawn.getLerpedPos(Gfx.frameDelta(mc));
            float[] s = View.project(p.x, p.y + drawn.getHeight() + 0.45, p.z);
            if (s != null) {
                fx = (s[0] - width(mc) * scale() / 2) / ctx.getScaledWindowWidth();
                fy = (s[1] - height(mc) * scale()) / ctx.getScaledWindowHeight();
            }
        }
        super.render(ctx, mc, editor);
        fx = ofx;
        fy = ofy;
    }

    private static int hpColor(float r) {
        return r < 0.5f ? R.mix(0xFFFF4D4E, 0xFFFFB547, r * 2) : R.mix(0xFFFFB547, 0xFF4ADE80, (r - 0.5f) * 2);
    }

    private static String fmt(float v) { return String.format(Locale.ROOT, "%.1f", v); }

    @Override
    public void draw(DrawContext c, MinecraftClient mc, boolean editor) {
        LivingEntity e = editor ? mc.player : drawn;
        float max = editor ? 20 : Math.max(1, drawn.getMaxHealth()), ratio = Math.max(0, Math.min(1, shown / max));
        int hc = hpColor(ratio), acc = color.value | 0xFF000000;
        R.round(c, 6, 6, 36, 36, 8, R.alpha(acc, 0.45f));
        if (e instanceof AbstractClientPlayerEntity p) {
            var skin = Gfx.skin(p);
            M.push(c);
            M.translate(c, 8, 8);
            M.scale(c, 4, 4);
            Gfx.texture(c, skin, 0, 0, 8, 8, 8, 8, 64, 64, -1);
            Gfx.texture(c, skin, 0, 0, 40, 8, 8, 8, 64, 64, -1);
            M.pop(c);
        }
        if (!editor && e.hurtTime > 0) R.round(c, 6, 6, 36, 36, 8, R.alpha(0xFFFF3B4D, 0.45f * e.hurtTime / 10f));
        String hp = fmt(hearts.value ? shown / 2 : shown), unit = hearts.value ? "" : " HP";
        float hw = R.width(hp + unit, 11, R.BOLD) + (hearts.value ? 11 : 0), hx = 164 - hw;
        R.text(c, hp + unit, hx, 8, 11, hc, R.BOLD);
        if (hearts.value) R.icon(c, "heart_fill", 156, 9, 8, hc);
        String name = editor ? "Player" : e.getName().getString();
        while (name.length() > 3 && R.width(name, 11, R.BOLD) > hx - 56) name = name.substring(0, name.length() - 1);
        R.text(c, name, 50, 8, 11, textColor.value, R.BOLD);
        String dist = fmt(editor || mc.player == null ? 3.4f : mc.player.distanceTo(e)) + " m";
        R.text(c, dist, 50, 21, 8, R.alpha(textColor.value, 0.6f), R.MEDIUM);
        float abs = editor ? 0 : e.getAbsorptionAmount();
        if (abs > 0.05f) R.text(c, "+" + fmt(hearts.value ? abs / 2 : abs), 56 + R.width(dist, 8, R.MEDIUM), 21, 8, 0xFFFFC73D, R.SEMI);
        M.push(c);
        M.translate(c, 50, 34);
        M.scale(c, 0.25f, 0.25f);
        int bw = 114 * 4, tr = (int) (bw * Math.min(1, trail / max)), fw = (int) (bw * ratio);
        R.round(c, 0, 0, bw, 22, 11, 0x20FFFFFF);
        if (tr > fw) R.round(c, 0, 0, Math.max(22, tr), 22, 11, R.alpha(0xFFFFFFFF, 0.35f));
        if (fw > 0) R.round(c, 0, 0, Math.max(22, fw), 22, 11, hc);
        M.pop(c);
        if (!gear.value) return;
        int x = 7;
        for (ItemStack st : items(e, editor)) {
            R.round(c, x, 48, 20, 20, 5, 0x14FFFFFF);
            c.drawItem(st, x + 2, 50);
            if (st.isDamageable() && st.isDamaged()) {
                float d = 1 - (float) st.getDamage() / st.getMaxDamage();
                c.fill(x + 3, 66, x + 17, 67, 0x80000000);
                c.fill(x + 3, 66, x + 3 + Math.max(1, Math.round(14 * d)), 67, hpColor(d));
            }
            x += 23;
        }
    }

    private static List<ItemStack> items(LivingEntity e, boolean editor) {
        if (editor) return List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
                new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS), new ItemStack(Items.TOTEM_OF_UNDYING));
        List<ItemStack> l = new ArrayList<>();
        l.add(e.getMainHandStack());
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) l.add(e.getEquippedStack(s));
        l.add(e.getOffHandStack());
        l.removeIf(ItemStack::isEmpty);
        return l;
    }
}
