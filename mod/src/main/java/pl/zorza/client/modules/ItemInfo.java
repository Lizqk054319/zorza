package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.fx.HitFx;
import pl.zorza.client.fx.View;
import pl.zorza.client.gui.R;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

/** Nazwa i liczba sztuk leżącego przedmiotu, na który patrzysz. */
public class ItemInfo extends Module {
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.5, 3.0, 0.1));
    private ItemEntity shown;
    private float alpha = 0;

    public ItemInfo() {
        super("item_info", "Item Info", "Name and amount of the dropped item you look at.", Category.UTILITY, false);
    }

    public String icon() { return "m_items"; }

    public void draw(DrawContext c, MinecraftClient mc) {
        ItemEntity best = null;
        if (enabled && View.ready()) {
            double bestDot = 0.985;
            for (Entity e : mc.world.getEntities()) {
                if (!(e instanceof ItemEntity it) || it.squaredDistanceTo(View.pos) > 144) continue;
                Vec3d d = new Vec3d(e.getX(), e.getY() + 0.25, e.getZ()).subtract(View.pos).normalize();
                double dot = d.x * View.fx + d.y * View.fy + d.z * View.fz;
                if (dot > bestDot && mc.player.canSee(e)) {
                    bestDot = dot;
                    best = it;
                }
            }
        }
        if (best != null) shown = best;
        alpha = R.approach(alpha, best != null ? 1 : 0, 0.2f);
        if (alpha < 0.05f || shown == null || shown.isRemoved()) return;
        Vec3d p = shown.getLerpedPos(Gfx.frameDelta(mc));
        float[] s = View.project(p.x, p.y + 0.75, p.z);
        if (s == null) return;
        ItemStack st = shown.getStack();
        String t = st.getName().getString(), n = st.getCount() > 1 ? "  ×" + st.getCount() : "";
        R.pxPerUnit = (float) mc.getWindow().getScaleFactor();
        float k = 10f * (float) size.value * Math.max(0.8f, HitFx.worldScale(s[2]));
        float w = R.width(t, k, R.SEMI) + R.width(n, k, R.MEDIUM);
        int x = Math.round(s[0] - w / 2), y = Math.round(s[1] - k);
        R.round(c, x - 5, y - 3, Math.round(w) + 10, Math.round(k) + 5, 4, R.alpha(0xB30C0C10, alpha));
        //#if MC >= 1.20.5
        Integer rc = st.getRarity().getFormatting().getColorValue();
        //#else
        //$$ Integer rc = st.getRarity().formatting.getColorValue();
        //#endif
        R.text(c, t, x, y, k, R.alpha(0xFF000000 | (rc == null ? 0xFFFFFF : rc), alpha), R.SEMI);
        R.text(c, n, x + R.width(t, k, R.SEMI), y, k, R.alpha(0xFFB8B8C4, alpha), R.MEDIUM);
    }
}
