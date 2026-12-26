package pl.zorza.client.fx;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import pl.zorza.client.Modules;
import pl.zorza.client.modules.TargetEffect;


/** Świetlny efekt wokół gracza, z którym walczysz (z projektu Kosa Visuals). */
public final class TargetFx {
    private static final Vector3f R = new Vector3f();
    private static final Vector3f U = new Vector3f();

    private TargetFx() {
    }

    private static int add(int rgb, float a) {
        return WorldFx.argb(rgb, a);
    }

    private static void sprite(Buf vc, Matrix4f m, float x, float y, float z, float s, int col) {
        // miękka kropka: jasny środek, przezroczysty brzeg
        int edge = col & 0xFFFFFF, seg = s > 0.12f ? 12 : 8;
        for (int i = 0; i < seg; i++) {
            float a1 = i * 6.2831855f / seg, a2 = (i + 1) * 6.2831855f / seg;
            float c1 = MathHelper.cos(a1) * s, s1 = MathHelper.sin(a1) * s, c2 = MathHelper.cos(a2) * s, s2 = MathHelper.sin(a2) * s;
            KillEffects.quadL(Buf.FLAT, m, x, y, z, col, x + R.x * c1 + U.x * s1, y + R.y * c1 + U.y * s1, z + R.z * c1 + U.z * s1, edge,
                    x + R.x * c2 + U.x * s2, y + R.y * c2 + U.y * s2, z + R.z * c2 + U.z * s2, edge, x, y, z, col);
        }
    }

    private static void streak(Buf vc, Matrix4f m, float x, float y0, float z, float hw, float h, int col) {
        float l = Math.max(0.001f, (float) Math.sqrt(R.x * R.x + R.z * R.z));
        float rx = R.x / l * hw, rz = R.z / l * hw, y1 = y0 + h;
        int none = col & 0xFFFFFF;
        KillEffects.quadL(Buf.FLAT, m, x, y0, z, col, x + rx, y0, z + rz, none, x + rx, y1, z + rz, none, x, y1, z, none);
        KillEffects.quadL(Buf.FLAT, m, x, y0, z, col, x - rx, y0, z - rz, none, x - rx, y1, z - rz, none, x, y1, z, none);
    }

    public static void render(LivingEntity t, float td) {
        TargetEffect cfg = Modules.TARGET_EFFECT;
        R.set(View.rx, View.ry, View.rz);
        U.set(View.ux, View.uy, View.uz);
        Vec3d lp = t.getLerpedPos(td), cam = View.pos;
        float speed = (float) cfg.speed.value;
        double time = (System.nanoTime() / 1_000_000L) / 1000.0 * speed;
        int c1 = cfg.color.value & 0xFFFFFF;
        int c2 = cfg.gradient.value ? cfg.color2.value & 0xFFFFFF : c1;
        float size = (float) cfg.size.value, glow = (float) cfg.glow.value;
        float h = t.getHeight(), w = Math.max(0.5f, t.getWidth());
        Matrix4f m = new Matrix4f().translate((float) (lp.x - cam.x), (float) (lp.y - cam.y), (float) (lp.z - cam.z));
        switch (cfg.style.value) {
            case "Ghosts" -> wisps(null, m, cfg, time, h, w, c1, c2, size, glow, speed);
            case "Circle" -> ground(null, m, time, w, c1, c2, size, glow);
            case "Aura" -> aura(m, time, h, w, c1, c2, size, glow);
            default -> ring(null, m, time, h, w, c1, c2, size, glow);
        }
    }

    private static void wisps(Buf vc, Matrix4f m, TargetEffect cfg, double time, float h, float w, int c1, int c2, float size, float glow, float speed) {
        int n = MathHelper.clamp((int) cfg.count.value, (int) 1, (int) 4);
        float rad = w * 0.5f + 0.5f;
        int trail = Math.max((int) 4, (int)Math.round((float)(24.0f * MathHelper.clamp((float)(float) cfg.trail.value, (float) 0.2f, (float) 2.5f))));
        double stepT = 0.028;
        for (int o = 0; o < n; ++o) {
            double off = o * Math.PI * 2.0 / n;
            int col = n == 1 ? c1 : WorldFx.mix(c1, c2, (float)o / (float)(n - 1));
            for (int k = trail; k >= 0; --k) {
                double tt = time - k * stepT;
                float ang = (float)(tt * 3.0 + off);
                float up = (float)(0.5 + 0.5 * Math.sin((tt * 1.6 + off * 1.3)));
                float x = MathHelper.cos((float)ang) * rad;
                float z = MathHelper.sin((float)ang) * rad;
                float y = 0.15f + up * Math.max((float) 0.2f, (float)(h - 0.25f));
                float f = (float)k / (float)trail;
                if (k == 0) {
                    TargetFx.sprite(vc, m, x, y, z, 0.6f * size, TargetFx.add(col, 0.75f * glow));
                    TargetFx.sprite(vc, m, x, y, z, 0.26f * size, TargetFx.add(WorldFx.mix(col, 0xFFFFFF, 0.45f), 1.2f * glow));
                    TargetFx.sprite(vc, m, x, y, z, 0.1f * size, TargetFx.add(0xFFFFFF, 1.3f * glow));
                    continue;
                }
                float fade = (float)Math.pow((1.0f - f), 1.4);
                int tc = cfg.gradient.value ? WorldFx.mix(col, c2 == col ? c1 : c2, f) : col;
                TargetFx.sprite(vc, m, x, y, z, (0.07f + 0.24f * (1.0f - f)) * size, TargetFx.add(WorldFx.mix(tc, 0xFFFFFF, 0.2f * (1.0f - f)), 0.95f * fade * glow));
            }
        }
    }

    private static void ring(Buf vc, Matrix4f m, double time, float h, float w, int c1, int c2, float size, float glow) {
        float r = w * 0.5f + 0.35f;
        int N = 36;
        for (int echo = 3; echo >= 0; --echo) {
            double p = time * 0.6 - echo * 0.035;
            float y = (float)(0.5 + 0.5 * Math.sin((p * Math.PI * 2.0))) * (h - 0.1f) + 0.05f;
            float a = echo == 0 ? 1.0f : 0.45f / (float)echo;
            for (int i = 0; i < 36; ++i) {
                float ang = (float)(i * Math.PI * 2.0 / 36.0 + time * 0.8);
                int col = WorldFx.mix(c1, c2, 0.5f + 0.5f * MathHelper.sin((float)ang));
                float s = (echo == 0 ? 0.16f : 0.12f) * size;
                TargetFx.sprite(vc, m, MathHelper.cos((float)ang) * r, y, MathHelper.sin((float)ang) * r, s, TargetFx.add(WorldFx.mix(col, 0xFFFFFF, echo == 0 ? 0.25f : 0.0f), 0.95f * a * glow));
            }
        }
    }

    private static void ground(Buf vc, Matrix4f m, double time, float w, int c1, int c2, float size, float glow) {
        float ang;
        int i;
        float pulse = (float)(0.5 + 0.5 * Math.sin((time * 2.6)));
        float r = w * 0.5f + 0.45f + 0.08f * pulse;
        int N = 44;
        for (i = 0; i < 44; ++i) {
            ang = (float)(i * Math.PI * 2.0 / 44.0);
            int col = WorldFx.mix(c1, c2, 0.5f + 0.5f * MathHelper.sin((float)(ang + (float)time)));
            TargetFx.sprite(vc, m, MathHelper.cos((float)ang) * r, 0.1f, MathHelper.sin((float)ang) * r, 0.16f * size, TargetFx.add(WorldFx.mix(col, 0xFFFFFF, 0.2f), 0.95f * glow));
        }
        for (i = 0; i < 6; ++i) {
            ang = (float)(time * 1.8 + i * Math.PI / 3.0);
            TargetFx.sprite(vc, m, MathHelper.cos((float)ang) * r, 0.14f, MathHelper.sin((float)ang) * r, 0.26f * size, TargetFx.add(WorldFx.mix(c1, 0xFFFFFF, 0.5f), 1.2f * glow));
        }
    }

    private static void aura(Matrix4f m, double time, float h, float w, int c1, int c2, float size, float glow) {
        Buf vc = Buf.FLAT;
        float r = w * 0.5f + 0.25f;
        int N = 10;
        for (int i = 0; i < 10; ++i) {
            float ang = (float)(i * Math.PI * 2.0 / 10.0 + time * 0.9);
            float flick = (float)(0.6 + 0.4 * Math.sin((time * 3.1 + i * 1.7)));
            int col = WorldFx.mix(c1, c2, (float)i / 9.0f);
            float hh = (h + 0.5f) * (0.75f + 0.25f * flick);
            TargetFx.streak(vc, m, MathHelper.cos((float)ang) * r, -0.05f, MathHelper.sin((float)ang) * r, 0.22f * size, hh, TargetFx.add(WorldFx.mix(col, 0xFFFFFF, 0.2f), 0.9f * flick * glow));
        }
    }
}
