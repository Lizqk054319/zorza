package pl.zorza.client.fx;

import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import pl.zorza.client.compat.Ids;

/** Klocki do budowania efektów w świecie: pierścienie, wstęgi, model gracza ze skinem (z projektu Kosa Visuals). */
public final class WorldFx {
    public static final Identifier STEVE = Ids.mc("textures/entity/player/wide/steve.png");
    public static final float PX = 0.05625f;

    private WorldFx() {
    }

    public static int mix(int a, int b, float t) {
        int r = (int) ((a >> 16 & 255) * (1f - t) + (b >> 16 & 255) * t);
        int g = (int) ((a >> 8 & 255) * (1f - t) + (b >> 8 & 255) * t);
        int l = (int) ((a & 255) * (1f - t) + (b & 255) * t);
        return r << 16 | g << 8 | l;
    }

    public static int argb(int rgb, float a) {
        return (int)(Math.max((float) 0.0f, (float)Math.min((float) 1.0f, (float)a)) * 255.0f) << 24 | rgb & 0xFFFFFF;
    }

    private static int shade(int argb, float k) {
        int a = argb >>> 24;
        int r = (int)((float)(argb >> 16 & 0xFF) * k);
        int g = (int)((float)(argb >> 8 & 0xFF) * k);
        int b = (int)((float)(argb & 0xFF) * k);
        return a << 24 | r << 16 | g << 8 | b;
    }

    public static void vtx(Buf vc, Matrix4f m, float x, float y, float z, int argb, float u, float v) {
        vc.p(m, x, y, z, argb, u, v);
    }

    public static void quad2(Buf vc, Matrix4f m, int c, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
        WorldFx.vtx(vc, m, x1, y1, z1, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x2, y2, z2, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x3, y3, z3, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x4, y4, z4, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x4, y4, z4, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x3, y3, z3, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x2, y2, z2, c, 0.5f, 0.5f);
        WorldFx.vtx(vc, m, x1, y1, z1, c, 0.5f, 0.5f);
    }

    public static void band(Buf vc, Matrix4f m, float r, float y, float h, int c, int segs) {
        for (int i = 0; i < segs; ++i) {
            double a1 = i * Math.PI * 2.0 / segs;
            double a2 = (i + 1) * Math.PI * 2.0 / segs;
            float x1 = (float)Math.cos(a1) * r;
            float z1 = (float)Math.sin(a1) * r;
            float x2 = (float)Math.cos(a2) * r;
            float z2 = (float)Math.sin(a2) * r;
            WorldFx.quad2(vc, m, c, x1, y, z1, x2, y, z2, x2, y + h, z2, x1, y + h, z1);
        }
    }

    public static void flatRing(Buf vc, Matrix4f m, float r0, float r1, float y, int cInner, int cOuter, int segs) {
        for (int i = 0; i < segs; ++i) {
            double a1 = i * Math.PI * 2.0 / segs;
            double a2 = (i + 1) * Math.PI * 2.0 / segs;
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            float c2 = (float)Math.cos(a2);
            float s2 = (float)Math.sin(a2);
            WorldFx.vtx(vc, m, c1 * r0, y, s1 * r0, cInner, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c1 * r1, y, s1 * r1, cOuter, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c2 * r1, y, s2 * r1, cOuter, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c2 * r0, y, s2 * r0, cInner, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c2 * r0, y, s2 * r0, cInner, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c2 * r1, y, s2 * r1, cOuter, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c1 * r1, y, s1 * r1, cOuter, 0.5f, 0.5f);
            WorldFx.vtx(vc, m, c1 * r0, y, s1 * r0, cInner, 0.5f, 0.5f);
        }
    }

    public static Vector3f cameraLocal(Matrix4f model) {
        return new Matrix4f(model).invert().transformPosition(new Vector3f());
    }

    public static void player(Buf vc, Matrix4f m, Vector3f cam, int tint, float inflate, boolean outer) {
        float g = inflate;
        WorldFx.box(vc, m, cam, -4.0f - g, 0.0f - g, -2.0f - g, 0.0f + g, 12.0f + g, 2.0f + g, 4, 12, 4, 0, 16, tint);
        WorldFx.box(vc, m, cam, 0.0f - g, 0.0f - g, -2.0f - g, 4.0f + g, 12.0f + g, 2.0f + g, 4, 12, 4, 16, 48, tint);
        WorldFx.box(vc, m, cam, -8.0f - g, 12.0f - g, -2.0f - g, -4.0f + g, 24.0f + g, 2.0f + g, 4, 12, 4, 40, 16, tint);
        WorldFx.box(vc, m, cam, 4.0f - g, 12.0f - g, -2.0f - g, 8.0f + g, 24.0f + g, 2.0f + g, 4, 12, 4, 32, 48, tint);
        WorldFx.box(vc, m, cam, -4.0f - g, 12.0f - g, -2.0f - g, 4.0f + g, 24.0f + g, 2.0f + g, 8, 12, 4, 16, 16, tint);
        WorldFx.box(vc, m, cam, -4.0f - g, 24.0f - g, -4.0f - g, 4.0f + g, 32.0f + g, 4.0f + g, 8, 8, 8, 0, 0, tint);
        if (outer) {
            float o = g + 0.35f;
            WorldFx.box(vc, m, cam, -4.0f - o, 0.0f - o, -2.0f - o, 0.0f + o, 12.0f + o, 2.0f + o, 4, 12, 4, 0, 32, tint);
            WorldFx.box(vc, m, cam, 0.0f - o, 0.0f - o, -2.0f - o, 4.0f + o, 12.0f + o, 2.0f + o, 4, 12, 4, 0, 48, tint);
            WorldFx.box(vc, m, cam, -8.0f - o, 12.0f - o, -2.0f - o, -4.0f + o, 24.0f + o, 2.0f + o, 4, 12, 4, 40, 32, tint);
            WorldFx.box(vc, m, cam, 4.0f - o, 12.0f - o, -2.0f - o, 8.0f + o, 24.0f + o, 2.0f + o, 4, 12, 4, 48, 48, tint);
            WorldFx.box(vc, m, cam, -4.0f - o, 12.0f - o, -2.0f - o, 4.0f + o, 24.0f + o, 2.0f + o, 8, 12, 4, 16, 32, tint);
            WorldFx.box(vc, m, cam, -4.0f - o - 0.15f, 24.0f - o, -4.0f - o - 0.15f, 4.0f + o + 0.15f, 32.0f + o + 0.15f, 4.0f + o + 0.15f, 8, 8, 8, 32, 0, tint);
        }
    }

    private static void face(Buf vc, Matrix4f m, int c, float x1, float y1, float z1, float u1, float v1, float x2, float y2, float z2, float u2, float v2, float x3, float y3, float z3, float u3, float v3, float x4, float y4, float z4, float u4, float v4) {
        WorldFx.vtx(vc, m, x1, y1, z1, c, u1, v1);
        WorldFx.vtx(vc, m, x2, y2, z2, c, u2, v2);
        WorldFx.vtx(vc, m, x3, y3, z3, c, u3, v3);
        WorldFx.vtx(vc, m, x4, y4, z4, c, u4, v4);
    }

    private static void box(Buf vc, Matrix4f m, Vector3f cam, float x0, float y0, float z0, float x1, float y1, float z1, int w, int h, int d, int u0, int v0, int tint) {
        int c;
        float T = 64.0f;
        float uf0 = (float)(u0 + d) / 64.0f;
        float uf1 = (float)(u0 + d + w) / 64.0f;
        float vf0 = (float)(v0 + d) / 64.0f;
        float vf1 = (float)(v0 + d + h) / 64.0f;
        float vt0 = (float)v0 / 64.0f;
        float vt1 = (float)(v0 + d) / 64.0f;
        if (cam.z > z1) {
            c = WorldFx.shade(tint, 0.95f);
            WorldFx.face(vc, m, c, x0, y0, z1, uf0, vf1, x1, y0, z1, uf1, vf1, x1, y1, z1, uf1, vf0, x0, y1, z1, uf0, vf0);
        }
        if (cam.z < z0) {
            c = WorldFx.shade(tint, 0.85f);
            float ub0 = (float)(u0 + 2 * d + w) / 64.0f;
            float ub1 = (float)(u0 + 2 * d + 2 * w) / 64.0f;
            WorldFx.face(vc, m, c, x1, y0, z0, ub0, vf1, x0, y0, z0, ub1, vf1, x0, y1, z0, ub1, vf0, x1, y1, z0, ub0, vf0);
        }
        if (cam.x < x0) {
            c = WorldFx.shade(tint, 0.8f);
            float ur0 = (float)u0 / 64.0f;
            float ur1 = (float)(u0 + d) / 64.0f;
            WorldFx.face(vc, m, c, x0, y0, z0, ur0, vf1, x0, y0, z1, ur1, vf1, x0, y1, z1, ur1, vf0, x0, y1, z0, ur0, vf0);
        }
        if (cam.x > x1) {
            c = WorldFx.shade(tint, 0.8f);
            float ul0 = (float)(u0 + d + w) / 64.0f;
            float ul1 = (float)(u0 + 2 * d + w) / 64.0f;
            WorldFx.face(vc, m, c, x1, y0, z1, ul0, vf1, x1, y0, z0, ul1, vf1, x1, y1, z0, ul1, vf0, x1, y1, z1, ul0, vf0);
        }
        if (cam.y > y1) {
            c = WorldFx.shade(tint, 1.0f);
            WorldFx.face(vc, m, c, x0, y1, z1, uf0, vt1, x1, y1, z1, uf1, vt1, x1, y1, z0, uf1, vt0, x0, y1, z0, uf0, vt0);
        }
        if (cam.y < y0) {
            c = WorldFx.shade(tint, 0.6f);
            float ud0 = (float)(u0 + d + w) / 64.0f;
            float ud1 = (float)(u0 + d + 2 * w) / 64.0f;
            WorldFx.face(vc, m, c, x0, y0, z0, ud0, vt1, x1, y0, z0, ud1, vt1, x1, y0, z1, ud1, vt0, x0, y0, z1, ud0, vt0);
        }
    }
}
