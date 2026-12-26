package pl.zorza.client.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import pl.zorza.client.Modules;
import pl.zorza.client.compat.M;
import pl.zorza.client.gui.R;
import pl.zorza.client.modules.CustomHitboxes;
import pl.zorza.client.modules.CustomSky;
import pl.zorza.client.modules.Halo;
import pl.zorza.client.modules.HitShapes;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Kształty i liczby po trafieniu, aureola, hitboxy z wypełnieniem i własne niebo. */
public final class HitFx {
    private HitFx() {}

    private static final Random RND = new Random();

    // ------------------------------------------------------------ kształty z trafienia
    private static final class P {
        double x, y, z, vx, vy, vz;
        float rot, spin, size, life, age;
        int type, color;
    }

    private static final List<P> SHAPES = new ArrayList<>();

    public static void shapes(LivingEntity e) {
        HitShapes c = Modules.HIT_SHAPES;
        if (!c.enabled) return;
        int type = HitShapes.TYPES.indexOf(c.type.value);
        for (int i = 0; i < (int) c.amount.value && SHAPES.size() < 320; i++) {
            P q = new P();
            q.type = type < 0 || type == 4 ? RND.nextInt(4) : type;
            double a = RND.nextDouble() * Math.PI * 2, up = 0.2 + RND.nextDouble() * 0.9, sp = 1.6 + RND.nextDouble() * 2.6;
            q.x = e.getX() + (RND.nextDouble() - 0.5) * e.getWidth();
            q.y = e.getY() + e.getHeight() * (0.6 + (RND.nextDouble() - 0.5) * 0.5);
            q.z = e.getZ() + (RND.nextDouble() - 0.5) * e.getWidth();
            q.vx = Math.cos(a) * sp * (1 - up * 0.4);
            q.vz = Math.sin(a) * sp * (1 - up * 0.4);
            q.vy = up * sp * (q.type == 2 ? 0.5 : 1);
            q.rot = RND.nextFloat() * 6.28f;
            q.spin = (RND.nextFloat() - 0.5f) * 9.4f;
            q.size = (0.10f + RND.nextFloat() * 0.09f) * (float) c.size.value;
            q.life = 0.7f + RND.nextFloat() * 0.6f;
            q.color = c.random.value ? net.minecraft.util.math.MathHelper.hsvToRgb(RND.nextFloat(), 0.55f, 1f) : c.color.value;
            SHAPES.add(q);
        }
    }

    private static void drawShapes(float dt) {
        double drag = Math.pow(0.18, dt);
        for (int i = SHAPES.size() - 1; i >= 0; i--) {
            P p = SHAPES.get(i);
            p.age += dt;
            if (p.age >= p.life) {
                SHAPES.remove(i);
                continue;
            }
            p.vx *= drag;
            p.vz *= drag;
            p.vy = p.vy * drag + (p.type == 2 ? 0.9 : -2.2) * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.z += p.vz * dt;
            p.rot += p.spin * dt;
            float k = p.age / p.life, pop = k < 0.12f ? 1.25f * k / 0.12f : k < 0.25f ? 1.25f - (k - 0.12f) / 0.52f : 1f;
            float fade = k > 0.65f ? 1 - (k - 0.65f) / 0.35f : 1f;
            int col = WorldFx.argb(p.color & 0xFFFFFF, fade), none = col & 0xFFFFFF;
            Matrix4f m = View.billboard(p.x, p.y, p.z, p.size * pop).rotateZ(p.type == 2 ? 0 : p.rot);
            switch (p.type) {
                case 0 -> fan(m, star(), col, col);
                case 1 -> fan(m, heart(), col, col);
                case 2 -> {
                    ring(m, 0.78f, 1f, col);
                    fan(m, circle(), WorldFx.argb(p.color & 0xFFFFFF, fade * 0.12f), WorldFx.argb(p.color & 0xFFFFFF, fade * 0.3f));
                }
                default -> fan(m, circle(), col, none);
            }
        }
    }

    private static float[][] circle() { return pts(16, 0); }

    private static float[][] star() { return pts(10, 1); }

    private static float[][] heart() { return pts(24, 2); }

    private static final float[][][] CACHE = new float[3][][];

    private static float[][] pts(int n, int kind) {
        if (CACHE[kind] != null) return CACHE[kind];
        float[] xs = new float[n], ys = new float[n];
        for (int i = 0; i < n; i++) {
            double t = i * Math.PI * 2 / n;
            if (kind == 2) {
                xs[i] = (float) (Math.pow(Math.sin(t), 3) * 0.95);
                ys[i] = (float) (-(13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 17 - 0.1);
            } else {
                float r = kind == 1 && i % 2 == 1 ? 0.45f : 1f;
                xs[i] = (float) Math.sin(t) * r;
                ys[i] = (float) -Math.cos(t) * r;
            }
        }
        return CACHE[kind] = new float[][]{xs, ys};
    }

    private static void fan(Matrix4f m, float[][] p, int center, int edge) {
        int n = p[0].length;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            Buf.FLAT.p(m, 0, 0, 0, center);
            Buf.FLAT.p(m, p[0][i], p[1][i], 0, edge);
            Buf.FLAT.p(m, p[0][j], p[1][j], 0, edge);
            Buf.FLAT.p(m, p[0][j], p[1][j], 0, edge);
        }
    }

    private static void ring(Matrix4f m, float r0, float r1, int col) {
        float[][] p = circle();
        int n = p[0].length;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            Buf.FLAT.p(m, p[0][i] * r0, p[1][i] * r0, 0, col);
            Buf.FLAT.p(m, p[0][i] * r1, p[1][i] * r1, 0, col);
            Buf.FLAT.p(m, p[0][j] * r1, p[1][j] * r1, 0, col);
            Buf.FLAT.p(m, p[0][j] * r0, p[1][j] * r0, 0, col);
        }
    }

    // ------------------------------------------------------------ liczby obrażeń (na ekranie, nad celem)
    private record Num(Vec3d pos, String text, long at, boolean crit) {}

    private static final List<Num> NUMS = new ArrayList<>();

    public static void number(LivingEntity e, float dmg, boolean crit) {
        var c = Modules.DAMAGE_NUMBERS;
        if (!c.enabled || dmg <= 0 || (c.onlyCrit.value && !crit)) return;
        float r = Math.round(dmg * 10) / 10f;
        String s = r == Math.round(r) ? String.valueOf(Math.round(r)) : String.format(Locale.ROOT, "%.1f", r);
        NUMS.add(new Num(new Vec3d(e.getX() + (RND.nextDouble() - 0.5) * 0.6, e.getY() + e.getHeight() + 0.25, e.getZ() + (RND.nextDouble() - 0.5) * 0.6),
                s, System.currentTimeMillis(), crit));
        if (NUMS.size() > 40) NUMS.remove(0);
    }

    public static void hud(DrawContext ctx, MinecraftClient mc) {
        if (NUMS.isEmpty()) return;
        var c = Modules.DAMAGE_NUMBERS;
        long now = System.currentTimeMillis();
        NUMS.removeIf(n -> now - n.at() >= 1100);
        for (Num n : NUMS) {
            float age = (now - n.at()) / 1100f;
            float[] s = View.project(n.pos().x, n.pos().y + age * 0.9, n.pos().z);
            if (s == null || s[2] > 48) continue;
            float pop = 1 + 0.5f * Math.max(0, 1 - age / 0.15f), a = age < 0.6f ? 1 : 1 - (age - 0.6f) / 0.4f;
            float size = 16f * (float) c.size.value * pop * (n.crit() ? 1.3f : 1f) * worldScale(s[2]);
            int col = n.crit() && c.critOn.value ? c.critColor.value : c.color.value;
            R.pxPerUnit = (float) mc.getWindow().getScaleFactor();
            R.shadowText(ctx, n.text(), s[0] - R.width(n.text(), size, R.BOLD) / 2f, s[1] - size / 2f, size, R.alpha(col | 0xFF000000, a), R.BOLD);
        }
    }

    /** Wielkość napisu zależna od odległości: blisko duży, daleko mniejszy, ale czytelny. */
    public static float worldScale(float dist) {
        return Math.max(0.45f, Math.min(1.6f, 5f / Math.max(1f, dist)));
    }

    // ------------------------------------------------------------ aureola
    private static void halo(MinecraftClient mc, float delta) {
        Halo h = Modules.HALO;
        if (!h.enabled) return;
        boolean first = mc.options.getPerspective().isFirstPerson();
        float s = (float) h.size.value;
        for (PlayerEntity p : mc.world.getPlayers()) {
            boolean self = p == mc.player;
            if (p.isRemoved() || p.isInvisible() || p.isSpectator() || (self && first) || (!self && !h.others.value)) continue;
            Vec3d lp = p.getLerpedPos(delta);
            if (lp.squaredDistanceTo(View.pos) > 4096) continue;
            float bob = (float) Math.sin(System.currentTimeMillis() % 3_267_000L / 520.0 + p.getId()) * 0.018f;
            Matrix4f m = new Matrix4f().translate((float) (lp.x - View.pos.x),
                    (float) (lp.y - View.pos.y) + p.getHeight() + (float) h.height.value + bob, (float) (lp.z - View.pos.z));
            tube(m, 0.26f * s, 0.028f * s * 1.9f, h.color.value & 0xFFFFFF, 0.16f);
            tube(m, 0.26f * s, 0.028f * s, h.color.value & 0xFFFFFF, 0.98f);
        }
    }

    private static void tube(Matrix4f m, float big, float r, int rgb, float alpha) {
        int lo = WorldFx.mix(rgb, 0, 0.45f);
        for (int i = 0; i < 32; i++) {
            float a1 = i * 6.2831855f / 32, a2 = (i + 1) * 6.2831855f / 32;
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1), c2 = (float) Math.cos(a2), s2 = (float) Math.sin(a2);
            for (int k = 0; k < 6; k++) {
                float b1 = k * 6.2831855f / 6, b2 = (k + 1) * 6.2831855f / 6;
                float r1 = big + (float) Math.cos(b1) * r, y1 = (float) Math.sin(b1) * r, r2 = big + (float) Math.cos(b2) * r, y2 = (float) Math.sin(b2) * r;
                int col = WorldFx.argb(WorldFx.mix(lo, rgb, (float) Math.sin((b1 + b2) / 2) * 0.5f + 0.5f), alpha);
                Buf.FLAT.p(m, c1 * r1, y1, s1 * r1, col);
                Buf.FLAT.p(m, c2 * r1, y1, s2 * r1, col);
                Buf.FLAT.p(m, c2 * r2, y2, s2 * r2, col);
                Buf.FLAT.p(m, c1 * r2, y2, s1 * r2, col);
            }
        }
    }

    // ------------------------------------------------------------ hitboxy: wypełnione i hologram
    private static void hitboxes(MinecraftClient mc, float delta) {
        CustomHitboxes h = Modules.CUSTOM_HITBOXES;
        if (!h.enabled || h.style.value.equals("Outline")) return;
        boolean holo = h.style.value.equals("Hologram"), first = mc.options.getPerspective().isFirstPerson();
        double t = (System.nanoTime() / 1_000_000L) / 1000.0;
        int rgb = h.color.value & 0xFFFFFF, i = 0;
        for (Entity e : mc.world.getEntities()) {
            if (e.isRemoved() || e.isInvisibleTo(mc.player) || (e == mc.getCameraEntity() && first) || !h.shows(e)) continue;
            Vec3d lp = e.getLerpedPos(delta);
            if (lp.squaredDistanceTo(View.pos) > 9216) continue;
            Box b = e.getBoundingBox().offset(lp.x - e.getX() - View.pos.x, lp.y - e.getY() - View.pos.y, lp.z - e.getZ() - View.pos.z);
            float fill = (float) h.fill.value / 100f, pulse = holo ? 0.65f + 0.35f * (float) Math.sin(t * 3.3 + i) : 1f;
            box(b, WorldFx.argb(rgb, fill * (holo ? pulse * 0.6f : 1f)));
            if (holo) for (int k = 0; k < 2; k++) {
                float f = (float) ((t / 1.8 + k * 0.5) % 1.0);
                float y = (float) (b.minY + f * (b.maxY - b.minY));
                WorldFx.quad2(Buf.FLAT, ID, WorldFx.argb(rgb, (float) Math.sin(Math.PI * f) * 0.45f), (float) b.minX, y, (float) b.minZ,
                        (float) b.maxX, y, (float) b.minZ, (float) b.maxX, y, (float) b.maxZ, (float) b.minX, y, (float) b.maxZ);
            }
            i++;
        }
    }

    private static final Matrix4f ID = new Matrix4f();

    private static void box(Box b, int c) {
        float x1 = (float) b.minX, y1 = (float) b.minY, z1 = (float) b.minZ, x2 = (float) b.maxX, y2 = (float) b.maxY, z2 = (float) b.maxZ;
        float[][] f = {{x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2}, {x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2},
                {x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1}, {x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2},
                {x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1}, {x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1}};
        for (float[] q : f) for (int i = 0; i < 12; i += 3) Buf.FLAT.p(ID, q[i], q[i + 1], q[i + 2], c);
    }

    // ------------------------------------------------------------ niebo: kopuła za całym światem
    private static void sky(MinecraftClient mc, float delta) {
        CustomSky s = Modules.CUSTOM_SKY;
        if (!s.active(mc)) return;
        float r = Math.max(96f, mc.options.getClampedViewDistance() * 16f * 3f);
        int top = s.top(mc, delta), hor = s.horizon(mc, delta);
        float a = (float) s.opacity.value / 100f;
        float[] el = {-90, -12, 0, 10, 22, 40, 62, 90}, mix = {1, 1, 1, 0.75f, 0.45f, 0.18f, 0.04f, 0};
        int seg = 24;
        for (int k = 0; k < el.length - 1; k++) {
            float y0 = (float) Math.sin(Math.toRadians(el[k])) * r, r0 = (float) Math.cos(Math.toRadians(el[k])) * r;
            float y1 = (float) Math.sin(Math.toRadians(el[k + 1])) * r, r1 = (float) Math.cos(Math.toRadians(el[k + 1])) * r;
            int c0 = WorldFx.argb(WorldFx.mix(top, hor, mix[k]), a), c1 = WorldFx.argb(WorldFx.mix(top, hor, mix[k + 1]), a);
            for (int i = 0; i < seg; i++) {
                double a1 = i * Math.PI * 2 / seg, a2 = (i + 1) * Math.PI * 2 / seg;
                float x1 = (float) Math.cos(a1), z1 = (float) Math.sin(a1), x2 = (float) Math.cos(a2), z2 = (float) Math.sin(a2);
                Buf.FLAT.p(ID, x1 * r0, y0, z1 * r0, c0);
                Buf.FLAT.p(ID, x2 * r0, y0, z2 * r0, c0);
                Buf.FLAT.p(ID, x2 * r1, y1, z2 * r1, c1);
                Buf.FLAT.p(ID, x1 * r1, y1, z1 * r1, c1);
            }
        }
    }

    private static long lastFrame = System.nanoTime();

    /** Wszystkie efekty świata z tego pliku i sąsiednich – co klatkę. */
    public static void render(MinecraftClient mc, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        sky(mc, delta);
        hitboxes(mc, delta);
        halo(mc, delta);
        if (!SHAPES.isEmpty()) drawShapes(dt);
        KillEffects.render();
        if (Modules.TARGET_EFFECT.enabled) {
            LivingEntity t = Combat.target();
            if (t == null && Modules.TARGET_EFFECT.preview.value && !mc.options.getPerspective().isFirstPerson()) t = mc.player;
            if (t != null) TargetFx.render(t, delta);
        }
    }

    /** Znacznik trafienia przy celowniku. */
    public static void marker(DrawContext c, MinecraftClient mc) {
        var h = Modules.HIT_MARKER;
        if (!h.enabled || !mc.options.getPerspective().isFirstPerson()) return;
        long now = System.currentTimeMillis();
        float dur = (float) h.time.value;
        boolean kill = h.kill.value && now - Combat.killAt < dur * 2;
        float t = kill ? (now - Combat.killAt) / (dur * 2) : (now - Combat.hitAt) / dur;
        if (t < 0 || t >= 1) return;
        float a = 1 - t * t, size = (float) h.size.value * (kill ? 1.35f : 1f);
        int col = R.alpha((kill ? h.killColor.value : h.color.value) | 0xFF000000, a);
        float gap = (3.2f + 1.8f * t) * size, len = 3.6f * size, w = (kill ? 1.6f : 1.25f) * Math.max(0.8f, size * 0.85f);
        for (int i = 0; i < 4; i++) {
            M.push(c);
            M.translate(c, c.getScaledWindowWidth() / 2f, c.getScaledWindowHeight() / 2f);
            M.rotate(c, 45 + 90 * i);
            M.translate(c, gap, -w / 2f);
            M.scale(c, 0.1f, 0.1f);
            c.fill(-3, -3, Math.round(len * 10) + 3, Math.round(w * 10) + 3, R.alpha(0xFF000000, 0.45f * a));
            c.fill(0, 0, Math.round(len * 10), Math.round(w * 10), col);
            M.pop(c);
        }
    }
}
