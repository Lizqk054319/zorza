package pl.zorza.client.fx;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


/** Kosiarz – postać w szacie z kosą, złożona z prostych brył. */
public final class Reaper {
    private static final List<Snd> SOUNDS = new ArrayList<>();
    private static final int ROBE_TOP = 2235182;
    private static final int ROBE_BOTTOM = 723216;
    private static final int BONE = 14209214;
    private static final int WOOD = 3022871;
    private static final int STEEL_DARK = 6185840;
    private static final int STEEL_LIGHT = 15002099;
    private static final float PX = 0.36f;
    private static final float PY = 1.12f;

    private Reaper() {
    }

    public static void sounds(long start) {
        SOUNDS.add(new Snd(start + 80L, "entity.wither.ambient", 1.6f, 0.35f));
        SOUNDS.add(new Snd(start + 600L, "entity.player.attack.sweep", 0.8f, 1.0f));
        SOUNDS.add(new Snd(start + 720L, "entity.player.attack.strong", 0.9f, 1.0f));
        SOUNDS.add(new Snd(start + 730L, "entity.player.attack.knockback", 1.0f, 1.0f));
    }

    public static void tickSounds(long ignored) {
        if (SOUNDS.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Snd> it = SOUNDS.iterator();
        while (it.hasNext()) {
            Snd s = it.next();
            if (now < s.at()) continue;
            it.remove();
            if (now - s.at() > 500L) continue;
            KillEffects.sound(s.id(), s.pitch(), s.vol());
        }
    }

    private static int shade(int rgb, float k) {
        int r = Math.min((int) 255, (int)((int)((float)(rgb >> 16 & 0xFF) * k)));
        int g = Math.min((int) 255, (int)((int)((float)(rgb >> 8 & 0xFF) * k)));
        int b = Math.min((int) 255, (int)((int)((float)(rgb & 0xFF) * k)));
        return r << 16 | g << 8 | b;
    }

    private static void robe(Buf vc, Matrix4f m, float ox, float oz, float y0, float r0, float y1, float r1, int cBottom, int cTop, float a, int seg, float ragged, float flutter, float el) {
        for (int i = 0; i < seg; ++i) {
            double a1 = i * Math.PI * 2.0 / seg;
            double a2 = (i + 1) * Math.PI * 2.0 / seg;
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            float c2 = (float)Math.cos(a2);
            float s2 = (float)Math.sin(a2);
            float k = 0.5f + 0.5f * Math.max((float) 0.0f, (float)((float)Math.cos(((a1 + a2) / 2.0 - 0.6))));
            float h1 = Reaper.hem(i, seg, ragged, flutter, el);
            float h2 = Reaper.hem(i + 1, seg, ragged, flutter, el);
            float w1 = 1.0f + flutter * 0.5f * (float)Math.sin((el * 4.2 + i * 0.9));
            float w2 = 1.0f + flutter * 0.5f * (float)Math.sin((el * 4.2 + (i + 1) * 0.9));
            int cb = WorldFx.argb(Reaper.shade(cBottom, k), a);
            int ct = WorldFx.argb(Reaper.shade(cTop, k), a);
            WorldFx.vtx(vc, m, ox + c1 * r0 * w1, y0 + h1, oz + s1 * r0 * w1, cb, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c2 * r0 * w2, y0 + h2, oz + s2 * r0 * w2, cb, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c2 * r1, y1, oz + s2 * r1, ct, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c1 * r1, y1, oz + s1 * r1, ct, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c1 * r1, y1, oz + s1 * r1, ct, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c2 * r1, y1, oz + s2 * r1, ct, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c2 * r0 * w2, y0 + h2, oz + s2 * r0 * w2, cb, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, ox + c1 * r0 * w1, y0 + h1, oz + s1 * r0 * w1, cb, 0.5f, 0.5f);
        }
    }

    private static float hem(int i, int seg, float ragged, float flutter, float el) {
        int j = i % seg;
        float tear = ragged * ((float)((j * 37 + 11) % 7) / 7.0f) * (j % 2 == 0 ? 1.0f : 0.35f);
        return tear + flutter * 0.06f * (float)Math.sin((el * 5.0 + j * 1.3));
    }

    private static void box(Buf vc, Matrix4f m, float cx, float cy, float cz, float hx, float hy, float hz, int rgb, float a) {
        int top = WorldFx.argb(Reaper.shade(rgb, 1.0f), a);
        int side = WorldFx.argb(Reaper.shade(rgb, 0.8f), a);
        int bot = WorldFx.argb(Reaper.shade(rgb, 0.6f), a);
        float x0 = cx - hx;
        float x1 = cx + hx;
        float y0 = cy - hy;
        float y1 = cy + hy;
        float z0 = cz - hz;
        float z1 = cz + hz;
        WorldFx.quad2(vc, m, top, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
        WorldFx.quad2(vc, m, bot, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        WorldFx.quad2(vc, m, side, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
        WorldFx.quad2(vc, m, side, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        WorldFx.quad2(vc, m, side, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        WorldFx.quad2(vc, m, side, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
    }

    private static void rod(Buf vc, Matrix4f m, float x1, float y1, float x2, float y2, float w, int argb) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float l = (float)Math.sqrt((dx * dx + dy * dy));
        if (l < 1.0E-5f) {
            return;
        }
        float nx = -dy / l * w;
        float ny = dx / l * w;
        WorldFx.quad2(vc, m, argb, x1 + nx, y1 + ny, 0.0f, x2 + nx, y2 + ny, 0.0f, x2 - nx, y2 - ny, 0.0f, x1 - nx, y1 - ny, 0.0f);
        WorldFx.quad2(vc, m, argb, x1, y1, w, x2, y2, w, x2, y2, -w, x1, y1, -w);
    }

    private static float ease(float t) {
        t = Math.max((float) 0.0f, (float)Math.min((float) 1.0f, (float)t));
        return t * t * (3.0f - 2.0f * t);
    }

    private static float angle(float el) {
        if (el < 0.3f) {
            return -15.0f;
        }
        if (el < 0.6f) {
            return -15.0f - 60.0f * Reaper.ease((el - 0.3f) / 0.3f);
        }
        if (el < 0.76f) {
            return -75.0f + 195.0f * Reaper.ease((el - 0.6f) / 0.16f);
        }
        if (el < 2.2f) {
            return 120.0f - 70.0f * Reaper.ease((el - 0.76f) / 1.2f);
        }
        return 50.0f;
    }

    public static float[] bladeTip(float el) {
        float ang = (float)Math.toRadians(Reaper.angle(el));
        float dx = (float)Math.sin(ang);
        float dy = (float)Math.cos(ang);
        float tx = 0.36f + dx * 1.5f;
        float ty = 1.12f + dy * 1.5f;
        return new float[]{tx + dy * 1.0f - dx * 0.4f, ty - dx * 1.0f - dy * 0.4f};
    }

    public static void draw(MatrixStack ms, float el, float alpha, int glow) {
        int i;
        Matrix4f m = ms.peek().getPositionMatrix();
        Buf vc = Buf.FLAT;
        WorldFx.flatRing(vc, m, 0.0f, 0.9f, 0.02f, WorldFx.argb(0, 0.45f * alpha), WorldFx.argb(0, 0.0f), 28);
        WorldFx.flatRing(vc, m, 0.2f, 1.0f, 0.03f, WorldFx.argb(glow, 0.0f), WorldFx.argb(glow, 0.22f * alpha), 28);
        Reaper.robe(vc, m, 0.0f, 0.0f, -0.04f, 0.44f, 1.3f, 0.23f, 328711, 1314586, alpha, 24, 0.0f, 0.4f, el);
        Reaper.robe(vc, m, 0.0f, 0.0f, 0.0f, 0.52f, 1.45f, 0.23f, 723216, 2235182, alpha, 24, 0.16f, 1.0f, el);
        Reaper.robe(vc, m, 0.0f, 0.0f, 1.38f, 0.25f, 1.62f, 0.3f, 2235182, Reaper.shade(2235182, 1.15f), alpha, 20, 0.0f, 0.0f, el);
        Reaper.robe(vc, m, -0.05f, 0.0f, 1.58f, 0.3f, 1.95f, 0.18f, Reaper.shade(2235182, 1.1f), Reaper.shade(2235182, 1.2f), alpha, 20, 0.0f, 0.0f, el);
        Reaper.robe(vc, m, -0.1f, 0.0f, 1.94f, 0.18f, 2.16f, 0.02f, Reaper.shade(2235182, 1.2f), Reaper.shade(2235182, 1.05f), alpha, 20, 0.0f, 0.0f, el);
        WorldFx.quad2(vc, m, WorldFx.argb(0, alpha), 0.265f, 1.6f, -0.15f, 0.265f, 1.6f, 0.15f, 0.215f, 1.93f, 0.11f, 0.215f, 1.93f, -0.11f);
        for (int s = -1; s <= 1; s += 2) {
            float z = (float)s * 0.065f;
            WorldFx.quad2(vc, m, WorldFx.argb(WorldFx.mix(glow, 0xFFFFFF, 0.55f), alpha), 0.27f, 1.735f, z - 0.024f, 0.27f, 1.735f, z + 0.024f, 0.27f, 1.775f, z + 0.024f, 0.27f, 1.775f, z - 0.024f);
        }
        float ang = (float)Math.toRadians(Reaper.angle(el));
        float dx = (float)Math.sin(ang);
        float dy = (float)Math.cos(ang);
        for (int s = -1; s <= 1; s += 2) {
            ms.push();
            ms.translate(0.0f, 0.0f, (float)s * 0.14f);
            Matrix4f ma = ms.peek().getPositionMatrix();
            float hx = 0.36f + dx * 0.12f * (float)s;
            float hy = 1.12f + dy * 0.12f * (float)s;
            Reaper.rod(vc, ma, 0.04f, 1.44f, hx - 0.05f, hy, 0.075f, WorldFx.argb(2235182, alpha));
            Reaper.box(vc, ma, hx, hy, 0.0f, 0.045f, 0.05f, 0.04f, 14209214, alpha);
            ms.pop();
        }
        float bx = 0.36f - dx * 0.75f;
        float by = 1.12f - dy * 0.75f;
        float tx = 0.36f + dx * 1.5f;
        float ty = 1.12f + dy * 1.5f;
        Reaper.rod(vc, m, bx, by, tx, ty, 0.034f, WorldFx.argb(3022871, alpha));
        Reaper.rod(vc, m, bx + dy * 0.012f, by - dx * 0.012f, tx + dy * 0.012f, ty - dx * 0.012f, 0.01f, WorldFx.argb(Reaper.shade(3022871, 1.6f), alpha));
        Reaper.box(vc, m, tx - dx * 0.06f, ty - dy * 0.06f, 0.0f, 0.05f, 0.05f, 0.05f, 6185840, alpha);
        Reaper.box(vc, m, bx + dx * 0.03f, by + dy * 0.03f, 0.0f, 0.042f, 0.042f, 0.042f, 6185840, alpha);
        float nx = dy;
        float ny = -dx;
        int segs = 14;
        float[] ex = new float[segs + 1];
        float[] ey = new float[segs + 1];
        float[] ix = new float[segs + 1];
        float[] iy = new float[segs + 1];
        for (i = 0; i <= segs; ++i) {
            float sN = (float)i / (float)segs;
            float cx = tx + nx * 1.0f * sN - dx * 0.4f * sN * sN;
            float cy = ty + ny * 1.0f * sN - dy * 0.4f * sN * sN;
            float w = 0.17f * (1.0f - sN * sN) + 0.006f;
            ex[i] = cx;
            ey[i] = cy;
            ix[i] = cx - dx * w;
            iy[i] = cy - dy * w;
        }
        for (i = 0; i < segs; ++i) {
            float sh = 0.85f + 0.15f * (float)Math.sin((i * 0.8 + el * 5.0));
            int edge = WorldFx.argb(Reaper.shade(15002099, sh), alpha);
            int spine = WorldFx.argb(Reaper.shade(6185840, sh), alpha);
            for (int side = -1; side <= 1; side += 2) {
                float zz = (float)side * 0.011f;
                WorldFx.vtx(vc, m, ex[i], ey[i], zz, edge, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ex[i + 1], ey[i + 1], zz, edge, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ix[i + 1], iy[i + 1], zz, spine, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ix[i], iy[i], zz, spine, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ix[i], iy[i], zz, spine, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ix[i + 1], iy[i + 1], zz, spine, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ex[i + 1], ey[i + 1], zz, edge, 0.5f, 0.5f);
                WorldFx.vtx(vc, m, ex[i], ey[i], zz, edge, 0.5f, 0.5f);
            }
        }
        Vector3f camL = WorldFx.cameraLocal(m);
        float cxv = -camL.x;
        float cyv = -camL.y;
        float czv = -camL.z;
        float swing = el > 0.58f && el < 0.85f ? 1.0f : 0.0f;
        float[] zz = new float[segs + 1];
        float[] fk = new float[segs + 1];
        for (int i2 = 0; i2 <= segs; ++i2) {
            zz[i2] = 0.02f;
            fk[i2] = 0.5f + 0.5f * (1.0f - (float)i2 / (float)segs);
        }
        KillEffects.strip(m, ex, ey, zz, segs + 1, 0.05f + 0.05f * swing, KillEffects.add(glow, (0.35f + 0.5f * swing) * alpha), fk, cxv, cyv, czv);
        if (el > 0.58f && el < 1.1f) {
            float ta = el < 0.76f ? 1.0f : 1.0f - (el - 0.76f) / 0.34f;
            float a0 = (float)Math.toRadians((double) -75.0);
            float a1 = ang;
            int n = 24;
            float[] ax = new float[n + 1];
            float[] ay = new float[n + 1];
            float[] az = new float[n + 1];
            float[] af = new float[n + 1];
            for (int ring = 0; ring < 3; ++ring) {
                float rr = 1.75f + (float)ring * 0.28f;
                for (int i3 = 0; i3 <= n; ++i3) {
                    float u = a0 + (a1 - a0) * (float)i3 / (float)n;
                    float f0 = (float)i3 / (float)n;
                    ax[i3] = 0.36f + (float)Math.sin(u) * rr;
                    ay[i3] = 1.12f + (float)Math.cos(u) * rr;
                    az[i3] = 0.0f;
                    af[i3] = f0 * f0;
                }
                KillEffects.strip(m, ax, ay, az, n + 1, ring == 1 ? 0.22f : 0.09f, KillEffects.add(ring == 1 ? WorldFx.mix(glow, 0xFFFFFF, 0.4f) : glow, 0.8f * ta * alpha), af, cxv, cyv, czv);
            }
        }
    }

    private record Snd(long at, String id, float pitch, float vol) {
    }
}
