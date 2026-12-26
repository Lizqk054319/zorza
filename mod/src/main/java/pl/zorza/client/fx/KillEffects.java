package pl.zorza.client.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import pl.zorza.client.Modules;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.compat.Ids;
import pl.zorza.client.modules.KillEffect;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;


/** Efekty po zabójstwie: duch, piorun, kosiarz (z projektu Kosa Visuals). */
public final class KillEffects {
    private static final List<Fx> LIST = new ArrayList<>();
    private static final Random RND = new Random();
    private static float skyFlash;
    private static int skyFlashColor;
    private static final Vector3f CAM_R;
    private static final Vector3f CAM_U;

    private KillEffects() {
    }

    public static void spawn(Vec3d pos, float yaw, Identifier skin) {
        if (!Modules.KILL_EFFECT.enabled) {
            return;
        }
        KillEffects.add(pos, yaw, skin);
    }

    private static void add(Vec3d pos, float yaw, Identifier skin) {
        KillEffect c = Modules.KILL_EFFECT;
        int mode = c.modeId();
        Identifier sk = skin == null ? WorldFx.STEVE : skin;
        long now = System.currentTimeMillis();
        long seed = now ^ RND.nextLong();
        if (mode == 0 || mode == 2) {
            LIST.add(new Fx(pos, yaw, now, 0, Math.max((float) 0.8f, (float) c.ghostTime.value), (c.ghostColor.value & 0xFFFFFF), 0.0f, seed, sk, 1.0f));
        }
        if (mode == 3) {
            float camYaw = MinecraftClient.getInstance().gameRenderer.getCamera().getYaw();
            float spd = Math.max((float) 0.15f, (float) c.speed.value);
            LIST.add(new Fx(pos, camYaw, now, 2, 3.0f, (c.ghostColor.value & 0xFFFFFF), 0.0f, seed, sk, spd));
            Reaper.sounds(now);
        }
        if (mode == 1 || mode == 2) {
            float spd = Math.max((float) 0.15f, (float) c.speed.value);
            float secs = Math.max((float) 2.2f, (float)(0.2f + 1.55f / spd + 0.3f));
            LIST.add(new Fx(pos, yaw, now, 1, secs, (c.boltColor.value & 0xFFFFFF), Math.max((float) 1.0f, (float) c.height.value), seed, sk, spd));
            KillEffects.sound("entity.lightning_bolt.thunder", 1.0f, 0.8f);
            KillEffects.sound("entity.lightning_bolt.impact", 1.0f, 0.9f);
        }
        if (LIST.size() > 12) {
            LIST.remove(0);
        }
    }

    static void sound(String id, float pitch, float vol) {
        SoundEvent ev = Registries.SOUND_EVENT.get(Ids.mc(id));
        if (ev != null) MinecraftClient.getInstance().getSoundManager().play(Gfx.uiSound(ev, pitch, vol));
    }

    public static void spawnTest() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) {
            return;
        }
        Vec3d look = mc.player.getRotationVec(1.0f);
        Vec3d flat = new Vec3d(look.x, 0.0, look.z);
        flat = flat.lengthSquared() < 1.0E-4 ? new Vec3d(0.0, 0.0, 1.0) : flat.normalize();
        KillEffects.add(new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ()).add(flat.multiply(3.0)), mc.player.getYaw() + 180.0f, Gfx.skin(mc.player));
    }

    private static void particle(ClientWorld w, ParticleEffect p, double x, double y, double z, double vx, double vy, double vz) {
        MinecraftClient.getInstance().particleManager.addParticle(p, x, y, z, vx, vy, vz);
    }

    private static double r(double s) {
        return (RND.nextDouble() - 0.5) * 2.0 * s;
    }

    public static void tick(MinecraftClient mc) {
        if (LIST.isEmpty() || mc.world == null) {
            return;
        }
        ClientWorld w = mc.world;
        long now = System.currentTimeMillis();
        block4: for (Fx f : LIST) {
            float el = f.el(now);
            double x = f.pos.x;
            double y = f.pos.y;
            double z = f.pos.z;
            switch (f.kind) {
                case 0: {
                    int i;
                    float t = el / f.secs;
                    if (f.once(1)) {
                        for (int i2 = 0; i2 < 18; ++i2) {
                            double a = i2 / 18.0 * Math.PI * 2.0;
                            KillEffects.particle(w, ParticleTypes.SOUL, x + Math.cos(a) * 0.7, y + 0.1, z + Math.sin(a) * 0.7, 0.0, 0.04, 0.0);
                        }
                    }
                    if (t < 0.85f) {
                        float bodyY = (float)(y + KillEffects.ghostRise(f, t) + 1.0);
                        for (int i3 = 0; i3 < 2; ++i3) {
                            KillEffects.particle(w, ParticleTypes.SOUL, x + KillEffects.r(0.55), bodyY + KillEffects.r(0.8), z + KillEffects.r(0.55), 0.0, 0.03 + RND.nextDouble() * 0.03, 0.0);
                        }
                        if (!(RND.nextFloat() < 0.35f)) continue block4;
                        KillEffects.particle(w, ParticleTypes.END_ROD, x + KillEffects.r(0.6), bodyY + KillEffects.r(0.9), z + KillEffects.r(0.6), KillEffects.r(0.01), 0.02, KillEffects.r(0.01));
                        break;
                    }
                    if (!f.once(2)) continue block4;
                    float bodyY = (float)(y + KillEffects.ghostRise(f, 0.85f) + 1.0);
                    for (i = 0; i < 26; ++i) {
                        KillEffects.particle(w, ParticleTypes.SOUL_FIRE_FLAME, x + KillEffects.r(0.3), bodyY + KillEffects.r(0.6), z + KillEffects.r(0.3), KillEffects.r(0.12), KillEffects.r(0.1) + 0.03, KillEffects.r(0.12));
                    }
                    for (i = 0; i < 8; ++i) {
                        KillEffects.particle(w, ParticleTypes.SCULK_SOUL, x + KillEffects.r(0.3), bodyY + KillEffects.r(0.5), z + KillEffects.r(0.3), KillEffects.r(0.05), 0.05, KillEffects.r(0.05));
                    }
                    continue block4;
                }
                case 1: {
                    float lt;
                    if (el > 0.07f && f.once(1)) {
                        int i;
                        for (i = 0; i < 46; ++i) {
                            KillEffects.particle(w, ParticleTypes.ELECTRIC_SPARK, x + KillEffects.r(0.4), y + 0.15, z + KillEffects.r(0.4), KillEffects.r(0.45), 0.15 + RND.nextDouble() * 0.45, KillEffects.r(0.45));
                        }
                        for (i = 0; i < 10; ++i) {
                            KillEffects.particle(w, ParticleTypes.LARGE_SMOKE, x + KillEffects.r(0.8), y + 0.2, z + KillEffects.r(0.8), KillEffects.r(0.03), 0.04 + RND.nextDouble() * 0.04, KillEffects.r(0.03));
                        }
                        for (i = 0; i < 12; ++i) {
                            KillEffects.particle(w, ParticleTypes.END_ROD, x + KillEffects.r(0.3), y + 0.3, z + KillEffects.r(0.3), KillEffects.r(0.12), 0.18 + RND.nextDouble() * 0.2, KillEffects.r(0.12));
                        }
                    }
                    if (el > 0.22f && f.once(2)) {
                        for (int i = 0; i < 16; ++i) {
                            KillEffects.particle(w, ParticleTypes.ELECTRIC_SPARK, x + KillEffects.r(0.3), y + 0.2, z + KillEffects.r(0.3), KillEffects.r(0.35), 0.2 + RND.nextDouble() * 0.3, KillEffects.r(0.35));
                        }
                    }
                    if (el > 0.36f && f.once(4)) {
                        for (int i = 0; i < 10; ++i) {
                            KillEffects.particle(w, ParticleTypes.ELECTRIC_SPARK, x + KillEffects.r(0.3), y + 0.2, z + KillEffects.r(0.3), KillEffects.r(0.3), 0.15 + RND.nextDouble() * 0.25, KillEffects.r(0.3));
                        }
                    }
                    if (!((lt = MathHelper.clamp((float)((el - 0.12f) / (1.55f / f.speed)), (float) 0.0f, (float) 1.0f)) > 0.0f) || !(lt < 0.9f)) continue block4;
                    float ease = 1.0f - (1.0f - lt) * (1.0f - lt);
                    double py = y + (f.height * ease) + 0.9;
                    KillEffects.particle(w, ParticleTypes.SOUL_FIRE_FLAME, x + KillEffects.r(0.25), py + KillEffects.r(0.4), z + KillEffects.r(0.25), 0.0, -0.02, 0.0);
                    if (!(RND.nextFloat() < 0.5f)) continue block4;
                    KillEffects.particle(w, ParticleTypes.ELECTRIC_SPARK, x + KillEffects.r(0.3), py + KillEffects.r(0.5), z + KillEffects.r(0.3), KillEffects.r(0.05), 0.0, KillEffects.r(0.05));
                    break;
                }
                default: {
                    int i;
                    double yr = Math.toRadians(f.yaw);
                    double rX = -Math.cos(yr);
                    double rZ = -Math.sin(yr);
                    double bx = x + rX * 1.6;
                    double bz = z + rZ * 1.6;
                    if (f.once(1)) {
                        for (i = 0; i < 10; ++i) {
                            KillEffects.particle(w, ParticleTypes.LARGE_SMOKE, bx + KillEffects.r(0.5), y + RND.nextDouble() * 2.0, bz + KillEffects.r(0.5), KillEffects.r(0.04), 0.02, KillEffects.r(0.04));
                        }
                    }
                    if (el < 2.25f && RND.nextFloat() < 0.18f) {
                        KillEffects.particle(w, ParticleTypes.SMOKE, bx + KillEffects.r(0.45), y + 0.05, bz + KillEffects.r(0.45), KillEffects.r(0.01), 0.01, KillEffects.r(0.01));
                    }
                    if (el > 0.72f && f.once(2)) {
                        KillEffects.particle(w, ParticleTypes.SWEEP_ATTACK, x, y + 1.1, z, 0.0, 0.0, 0.0);
                        for (i = 0; i < 14; ++i) {
                            KillEffects.particle(w, ParticleTypes.CRIT, x + KillEffects.r(0.3), y + 1.0 + KillEffects.r(0.5), z + KillEffects.r(0.3), -rX * 0.4 + KillEffects.r(0.2), 0.15 + KillEffects.r(0.15), -rZ * 0.4 + KillEffects.r(0.2));
                        }
                        for (i = 0; i < 8; ++i) {
                            KillEffects.particle(w, ParticleTypes.SOUL, x + KillEffects.r(0.3), y + 1.0 + KillEffects.r(0.5), z + KillEffects.r(0.3), KillEffects.r(0.05), 0.05, KillEffects.r(0.05));
                        }
                    }
                    if (!(el > 2.2f) || !f.once(4)) continue block4;
                    for (i = 0; i < 12; ++i) {
                        KillEffects.particle(w, ParticleTypes.LARGE_SMOKE, bx + KillEffects.r(0.5), y + RND.nextDouble() * 2.1, bz + KillEffects.r(0.5), KillEffects.r(0.05), 0.03, KillEffects.r(0.05));
                    }
                    continue block4;
                }
            }
        }
    }

    private static int argb(int rgb, float a) {
        return WorldFx.argb(rgb, a);
    }

    static int add(int rgb, float k) {
        return (int)(MathHelper.clamp((float)k, (float) 0.0f, (float) 1.0f) * 255.0f) << 24 | rgb & 0xFFFFFF;
    }

    public static void render() {
        if (LIST.isEmpty()) {
            skyFlash = 0.0f;
            return;
        }
        MatrixStack ms = new MatrixStack();
        Vec3d cam = View.pos;
        CAM_R.set(View.rx, View.ry, View.rz);
        CAM_U.set(View.ux, View.uy, View.uz);
        long now = System.currentTimeMillis();
        float flash = 0.0f;
        Iterator<Fx> it = LIST.iterator();
        while (it.hasNext()) {
            Fx f = it.next();
            float t = (float)(now - f.start) / (f.secs * 1000.0f);
            if (t >= 1.0f) {
                it.remove();
                continue;
            }
            double rx = f.pos.x - cam.x;
            double ry = f.pos.y - cam.y;
            double rz = f.pos.z - cam.z;
            if (f.kind == 0) {
                KillEffects.ghost(ms, f, t, rx, ry, rz);
            } else if (f.kind == 2) {
                KillEffects.reaper(ms, f, t, rx, ry, rz);
            } else {
                flash = Math.max((float)flash, (float)KillEffects.bolt(ms, f, t, rx, ry, rz));
            }
            if (f.kind != 1) continue;
            skyFlashColor = WorldFx.mix(f.color, 0xFFFFFF, 0.6f);
        }
        skyFlash = flash;
    }

    public static void hudFlash(DrawContext c) {
        if (skyFlash < 0.01f) {
            return;
        }
        c.fill(0, 0, c.getScaledWindowWidth(), c.getScaledWindowHeight(), KillEffects.argb(skyFlashColor, 0.16f * skyFlash));
    }

    private static void glow(Matrix4f m, float x, float y, float z, float r, int addCol) {
        if (addCol >>> 24 < 2) {
            return;
        }
        Buf v = Buf.FLAT;
        int edge = addCol & 0xFFFFFF;
        int mid = (addCol >>> 24) * 45 / 100 << 24 | addCol & 0xFFFFFF;
        int seg = 20;
        for (int i = 0; i < seg; ++i) {
            double a1 = i * Math.PI * 2.0 / seg;
            double a2 = (i + 1) * Math.PI * 2.0 / seg;
            float c1 = (float)Math.cos(a1);
            float s1 = (float)Math.sin(a1);
            float c2 = (float)Math.cos(a2);
            float s2 = (float)Math.sin(a2);
            for (int ring = 0; ring < 2; ++ring) {
                float r0 = ring == 0 ? 0.0f : r * 0.4f;
                float r1 = ring == 0 ? r * 0.4f : r;
                int ci = ring == 0 ? addCol : mid;
                int co = ring == 0 ? mid : edge;
                float ax = KillEffects.CAM_R.x * c1 + KillEffects.CAM_U.x * s1;
                float ay = KillEffects.CAM_R.y * c1 + KillEffects.CAM_U.y * s1;
                float az = KillEffects.CAM_R.z * c1 + KillEffects.CAM_U.z * s1;
                float bx = KillEffects.CAM_R.x * c2 + KillEffects.CAM_U.x * s2;
                float by = KillEffects.CAM_R.y * c2 + KillEffects.CAM_U.y * s2;
                float bz = KillEffects.CAM_R.z * c2 + KillEffects.CAM_U.z * s2;
                KillEffects.quadL(v, m, x + ax * r0, y + ay * r0, z + az * r0, ci, x + ax * r1, y + ay * r1, z + az * r1, co, x + bx * r1, y + by * r1, z + bz * r1, co, x + bx * r0, y + by * r0, z + bz * r0, ci);
            }
        }
    }

    static void quadL(Buf v, Matrix4f m, float x1, float y1, float z1, int c1, float x2, float y2, float z2, int c2, float x3, float y3, float z3, int c3, float x4, float y4, float z4, int c4) {
        v.p(m, x1, y1, z1, c1);
        v.p(m, x2, y2, z2, c2);
        v.p(m, x3, y3, z3, c3);
        v.p(m, x4, y4, z4, c4);
        v.p(m, x4, y4, z4, c4);
        v.p(m, x3, y3, z3, c3);
        v.p(m, x2, y2, z2, c2);
        v.p(m, x1, y1, z1, c1);
    }

    static void strip(Matrix4f m, float[] xs, float[] ys, float[] zs, int n, float hw, int addCol, float cx, float cy, float cz) {
        KillEffects.strip(m, xs, ys, zs, n, hw, addCol, null, cx, cy, cz);
    }

    static void strip(Matrix4f m, float[] xs, float[] ys, float[] zs, int n, float hw, int addCol, float[] fade, float cx, float cy, float cz) {
        if (n < 2 || addCol >>> 24 < 2) {
            return;
        }
        Buf v = Buf.FLAT;
        float[] ox = new float[n];
        float[] oy = new float[n];
        float[] oz = new float[n];
        for (int i = 0; i < n; ++i) {
            float pz;
            float tx;
            float vx;
            float py;
            float vy;
            float tz;
            float vz;
            int a = Math.max((int) 0, (int)(i - 1));
            int b = Math.min((int)(n - 1), (int)(i + 1));
            float ty = ys[b] - ys[a];
            float px = ty * (vz = zs[i] + cz) - (tz = zs[b] - zs[a]) * (vy = ys[i] + cy);
            float l = (float)Math.sqrt((px * px + (py = tz * (vx = xs[i] + cx) - (tx = xs[b] - xs[a]) * vz) * py + (pz = tx * vy - ty * vx) * pz));
            if (l < 1.0E-6f) {
                px = 1.0f;
                py = 0.0f;
                pz = 0.0f;
                l = 1.0f;
            }
            ox[i] = px / l * hw;
            oy[i] = py / l * hw;
            oz[i] = pz / l * hw;
        }
        float near = 0.004f / (hw + 0.15f);
        xs = xs.clone();
        ys = ys.clone();
        zs = zs.clone();
        for (int q = 0; q < n; q++) {
            xs[q] -= (xs[q] + cx) * near;
            ys[q] -= (ys[q] + cy) * near;
            zs[q] -= (zs[q] + cz) * near;
        }
        int edge = addCol & 0xFFFFFF;
        int baseA = addCol >>> 24;
        int i = 0;
        while (i + 1 < n) {
            int c0 = fade == null ? addCol : (int)((float)baseA * MathHelper.clamp((float)fade[i], (float) 0.0f, (float) 1.0f)) << 24 | edge;
            int c1 = fade == null ? addCol : (int)((float)baseA * MathHelper.clamp((float)fade[i + 1], (float) 0.0f, (float) 1.0f)) << 24 | edge;
            KillEffects.quadL(v, m, xs[i] + ox[i], ys[i] + oy[i], zs[i] + oz[i], edge, xs[i], ys[i], zs[i], c0, xs[i + 1], ys[i + 1], zs[i + 1], c1, xs[i + 1] + ox[i + 1], ys[i + 1] + oy[i + 1], zs[i + 1] + oz[i + 1], edge);
            KillEffects.quadL(v, m, xs[i], ys[i], zs[i], c0, xs[i] - ox[i], ys[i] - oy[i], zs[i] - oz[i], edge, xs[i + 1] - ox[i + 1], ys[i + 1] - oy[i + 1], zs[i + 1] - oz[i + 1], edge, xs[i + 1], ys[i + 1], zs[i + 1], c1);
            ++i;
        }
    }

    private static void playerModel(MatrixStack ms, Identifier skin, int color, float skinAlpha, float skinTint, float auraAlpha) {
        Matrix4f m = ms.peek().getPositionMatrix();
        Vector3f camL = WorldFx.cameraLocal(m);
        if (skinAlpha > 0.01f) {
            Buf sv = Buf.tex(skin);
            WorldFx.player(sv, m, camL, KillEffects.argb(WorldFx.mix(0xFFFFFF, color, skinTint), skinAlpha), 0.0f, true);
        }
        if (auraAlpha > 0.01f) {
            Buf fv = Buf.FLAT;
            WorldFx.player(fv, m, camL, KillEffects.argb(color, auraAlpha), 1.1f, false);
        }
    }

    private static float ghostRise(Fx f, float t) {
        float e = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
        return e * (3.0f + f.secs * 0.9f);
    }

    private static void ghost(MatrixStack ms, Fx f, float t, double rx, double ry, double rz) {
        float ringT;
        float fadeIn = Math.min((float) 1.0f, (float)(t / 0.1f));
        float fadeOut = t < 0.62f ? 1.0f : Math.max((float) 0.0f, (float)(1.0f - (t - 0.62f) / 0.26f));
        float base = fadeIn * fadeOut;
        float rise = KillEffects.ghostRise(f, t);
        Matrix4f m0 = ms.peek().getPositionMatrix();
        float breathe = 0.85f + 0.15f * (float)Math.sin((t * 18.0));
        if (base > 0.01f) {
            KillEffects.glow(m0, (float)rx, (float)ry + rise + 1.0f, (float)rz, 1.55f, KillEffects.add(f.color, 0.42f * base * breathe));
            KillEffects.glow(m0, (float)rx, (float)ry + rise + 1.3f, (float)rz, 0.65f, KillEffects.add(WorldFx.mix(f.color, 0xFFFFFF, 0.5f), 0.35f * base));
        }
        if ((ringT = Math.min((float) 1.0f, (float)(t / 0.35f))) < 1.0f) {
            ms.push();
            ms.translate((float)rx, (float)ry + 0.03f, (float)rz);
            Buf fv = Buf.FLAT;
            float rr = 0.3f + ringT * 1.6f;
            WorldFx.flatRing(fv, ms.peek().getPositionMatrix(), Math.max((float) 0.0f, (float)(rr - 0.35f)), rr, 0.0f, KillEffects.argb(f.color, 0.0f), KillEffects.argb(f.color, 0.55f * (1.0f - ringT)), 32);
            ms.pop();
        }
        for (int k = 0; k < 3; ++k) {
            float fo;
            float tk = t - (float)k * 0.035f;
            if (tk <= 0.0f) continue;
            float fi = Math.min((float) 1.0f, (float)(tk / 0.1f));
            float f2 = fo = tk < 0.62f ? 1.0f : Math.max((float) 0.0f, (float)(1.0f - (tk - 0.62f) / 0.26f));
            float k0 = k == 0 ? 1.0f : (k == 1 ? 0.32f : 0.15f);
            float a = fi * fo * k0;
            if (a < 0.01f) continue;
            float sway = (float)Math.sin((tk * 6.0)) * 0.08f;
            ms.push();
            ms.translate((float)rx + sway, (float)ry + KillEffects.ghostRise(f, tk), (float)rz);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.yaw + tk * 50.0f));
            ms.scale(0.05625f, 0.05625f, 0.05625f);
            KillEffects.playerModel(ms, f.skin, f.color, a * 0.62f, 0.62f, a * 0.32f);
            ms.pop();
        }
    }

    private static int channel(Random r, float[] xs, float[] ys, float[] zs, int idx, float x0, float y0, float z0, float x1, float y1, float z1, float rough, int depth) {
        if (depth == 0) {
            xs[idx] = x1;
            ys[idx] = y1;
            zs[idx] = z1;
            return idx + 1;
        }
        float len = (float)Math.sqrt(((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0)));
        float mx = (x0 + x1) / 2.0f + (r.nextFloat() - 0.5f) * len * rough;
        float my = (y0 + y1) / 2.0f + (r.nextFloat() - 0.5f) * len * rough * 0.25f;
        float mz = (z0 + z1) / 2.0f + (r.nextFloat() - 0.5f) * len * rough;
        idx = KillEffects.channel(r, xs, ys, zs, idx, x0, y0, z0, mx, my, mz, rough, depth - 1);
        return KillEffects.channel(r, xs, ys, zs, idx, mx, my, mz, x1, y1, z1, rough, depth - 1);
    }

    private static float[] strokes(float el, long seed) {
        float b;
        float reveal = 1.0f;
        if (el < 0.07f) {
            reveal = el / 0.07f;
            b = 0.35f;
        } else if (el < 0.16f) {
            b = 1.0f;
        } else if (el < 0.22f) {
            b = 0.12f;
        } else if (el < 0.29f) {
            b = 0.9f;
        } else if (el < 0.36f) {
            b = 0.1f;
        } else if (el < 0.42f) {
            b = 0.75f;
        } else if (el < 0.95f) {
            Random fl = new Random(seed + (long)(el * 40.0f));
            b = (1.0f - (el - 0.42f) / 0.53f) * (0.45f + 0.35f * fl.nextFloat());
        } else {
            b = 0.0f;
        }
        return new float[]{MathHelper.clamp((float)b, (float) 0.0f, (float) 1.0f), reveal};
    }

    private static float bolt(MatrixStack ms, Fx f, float t, double rx, double ry, double rz) {
        float lt;
        Matrix4f m;
        float skyF;
        float el = t * f.secs;
        float[] sb = KillEffects.strokes(el, f.seed);
        float ba = sb[0];
        float reveal = sb[1];
        float f2 = skyF = el > 0.07f && el < 0.42f ? ba : 0.0f;
        if (ba > 0.01f) {
            ms.push();
            ms.translate((float)rx, (float)ry, (float)rz);
            m = ms.peek().getPositionMatrix();
            float cx = (float)rx;
            float cy = (float)ry;
            float cz = (float)rz;
            float topY = Math.max((float) 40.0f, (float)(f.height + 30.0f));
            Random r = new Random(f.seed * 31L + 7L);
            int N = 32;
            float[] xs = new float[N + 1];
            float[] ys = new float[N + 1];
            float[] zs = new float[N + 1];
            float tx = (r.nextFloat() - 0.5f) * 10.0f;
            float tz = (r.nextFloat() - 0.5f) * 10.0f;
            xs[0] = tx;
            ys[0] = topY;
            zs[0] = tz;
            KillEffects.channel(r, xs, ys, zs, 1, tx, topY, tz, 0.0f, 0.0f, 0.0f, 0.55f, 5);
            int core = WorldFx.mix(f.color, 0xFFFFFF, 0.75f);
            int mid = WorldFx.mix(f.color, 0xFFFFFF, 0.35f);
            float cutY = topY * (1.0f - reveal);
            int shownN = N + 1;
            if (reveal < 1.0f) {
                for (shownN = 1; shownN <= N && ys[shownN] >= cutY; ++shownN) {
                }
            }
            float w = reveal < 1.0f ? 0.55f : 1.0f;
            KillEffects.strip(m, xs, ys, zs, shownN, 1.5f * w, KillEffects.add(f.color, 0.32f * ba), cx, cy, cz);
            KillEffects.strip(m, xs, ys, zs, shownN, 0.45f * w, KillEffects.add(mid, 0.75f * ba), cx, cy, cz);
            KillEffects.strip(m, xs, ys, zs, shownN, 0.13f * w, KillEffects.add(core, ba), cx, cy, cz);
            Random br = new Random(f.seed * 17L + (long)(el < 0.22f ? 1 : (el < 0.36f ? 2 : 3)));
            float[] bxs = new float[9];
            float[] bys = new float[9];
            float[] bzs = new float[9];
            for (int bi = 0; bi < 5; ++bi) {
                int s0 = 3 + br.nextInt(N - 10);
                if (ys[s0] < cutY && reveal < 1.0f) continue;
                float sx = xs[s0];
                float sy = ys[s0];
                float sz = zs[s0];
                float lenB = 3.0f + br.nextFloat() * 5.0f;
                float ex = sx + (br.nextFloat() - 0.5f) * lenB * 1.4f;
                float ey = Math.max((float) 0.5f, (float)(sy - lenB));
                float ez = sz + (br.nextFloat() - 0.5f) * lenB * 1.4f;
                bxs[0] = sx;
                bys[0] = sy;
                bzs[0] = sz;
                KillEffects.channel(br, bxs, bys, bzs, 1, sx, sy, sz, ex, ey, ez, 0.6f, 3);
                KillEffects.strip(m, bxs, bys, bzs, 9, 0.6f, KillEffects.add(f.color, 0.2f * ba), cx, cy, cz);
                KillEffects.strip(m, bxs, bys, bzs, 9, 0.07f, KillEffects.add(core, 0.75f * ba), cx, cy, cz);
            }
            if (reveal >= 1.0f) {
                KillEffects.glow(m, 0.0f, 0.4f, 0.0f, 3.2f, KillEffects.add(f.color, 0.55f * ba));
                KillEffects.glow(m, 0.0f, 0.3f, 0.0f, 1.1f, KillEffects.add(core, 0.9f * ba));
            }
            ms.pop();
        }
        if (el > 0.07f && el < 2.4f) {
            ms.push();
            ms.translate((float)rx, (float)ry + 0.02f, (float)rz);
            m = ms.peek().getPositionMatrix();
            Buf vc = Buf.FLAT;
            float wt = (el - 0.07f) / 0.9f;
            if (wt < 1.0f) {
                float rr = 0.5f + wt * 5.5f;
                WorldFx.flatRing(vc, m, Math.max((float) 0.0f, (float)(rr - 0.6f)), rr, 0.0f, KillEffects.argb(f.color, 0.0f), KillEffects.argb(WorldFx.mix(f.color, 0xFFFFFF, 0.4f), 0.7f * (1.0f - wt)), 40);
            }
            float sc = 1.0f - MathHelper.clamp((float)((el - 1.4f) / 1.0f), (float) 0.0f, (float) 1.0f);
            WorldFx.flatRing(vc, m, 0.0f, 1.1f, -0.005f, KillEffects.argb(328965, 0.55f * sc), KillEffects.argb(328965, 0.0f), 28);
            ms.pop();
        }
        if ((lt = MathHelper.clamp((float)((el - 0.12f) / (1.55f / f.speed)), (float) 0.0f, (float) 1.0f)) > 0.0f && lt < 1.0f) {
            float ease = 1.0f - (1.0f - lt) * (1.0f - lt);
            float a = (lt < 0.08f ? lt / 0.08f : 1.0f) * (lt > 0.72f ? 1.0f - (lt - 0.72f) / 0.28f : 1.0f);
            float fl = Math.max((float) 0.0f, (float)(1.0f - lt * 4.0f));
            Matrix4f m0 = ms.peek().getPositionMatrix();
            KillEffects.glow(m0, (float)rx, (float)ry + f.height * ease + 1.0f, (float)rz, 1.2f, KillEffects.add(f.color, 0.35f * a));
            ms.push();
            ms.translate((float)rx, (float)ry + f.height * ease, (float)rz);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.yaw + lt * 160.0f));
            ms.translate(0.0f, 0.9f, 0.0f);
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(lt * 300.0f));
            ms.translate(0.0f, -0.9f, 0.0f);
            ms.scale(0.05625f, 0.05625f, 0.05625f);
            KillEffects.playerModel(ms, f.skin, f.color, a, 0.25f + 0.55f * fl, a * fl * 0.5f);
            ms.pop();
        }
        return skyF;
    }

    private static void reaper(MatrixStack ms, Fx f, float t, double rx, double ry, double rz) {
        float fly;
        float hit;
        float lt;
        float el = t * f.secs;
        double yr = Math.toRadians(f.yaw);
        float rX = (float)(-Math.cos(yr));
        float rZ = (float)(-Math.sin(yr));
        Reaper.tickSounds(f.start);
        float app = MathHelper.clamp((float)(el / 0.4f), (float) 0.0f, (float) 1.0f);
        float gone = el > 2.2f ? MathHelper.clamp((float)(1.0f - (el - 2.2f) / 0.55f), (float) 0.0f, (float) 1.0f) : 1.0f;
        float ra = app * gone;
        if (ra > 0.01f) {
            float face = (float)Math.atan2(rZ, (-rX));
            float bob = 0.12f + (float)Math.sin((el * 2.6)) * 0.06f;
            float bx = (float)rx + rX * 1.6f;
            float by = (float)ry + bob + (1.0f - app) * -0.4f;
            float bz = (float)rz + rZ * 1.6f;
            ms.push();
            ms.translate(bx, by, bz);
            ms.multiply(RotationAxis.POSITIVE_Y.rotation(face));
            Reaper.draw(ms, el, ra, f.color);
            ms.pop();
            Quaternionf rot = new Quaternionf().rotationY(face);
            Matrix4f m0 = ms.peek().getPositionMatrix();
            Vector3f p = new Vector3f();
            for (int s = -1; s <= 1; s += 2) {
                p.set(0.26f, 1.76f, (float)s * 0.065f).rotate(rot);
                KillEffects.glow(m0, bx + p.x, by + p.y, bz + p.z, 0.16f, KillEffects.add(f.color, 0.95f * ra));
                KillEffects.glow(m0, bx + p.x, by + p.y, bz + p.z, 0.05f, KillEffects.add(0xFFFFFF, 0.9f * ra));
            }
            p.set(0.2f, 1.75f, 0.0f).rotate(rot);
            KillEffects.glow(m0, bx + p.x, by + p.y, bz + p.z, 0.55f, KillEffects.add(f.color, 0.22f * ra));
            float[] tip = Reaper.bladeTip(el);
            p.set(tip[0], tip[1], 0.0f).rotate(rot);
            KillEffects.glow(m0, bx + p.x, by + p.y, bz + p.z, 0.45f, KillEffects.add(f.color, (0.25f + (el > 0.6f && el < 0.8f ? 0.5f : 0.0f)) * ra));
        }
        if ((lt = MathHelper.clamp((float)((el - (hit = 0.72f)) / (fly = 1.6f / Math.max((float) 0.3f, (float)f.speed))), (float) 0.0f, (float) 1.0f)) < 1.0f) {
            float fl;
            float dist = 9.0f * (1.0f - (1.0f - lt) * (1.0f - lt));
            float up = 3.2f * (float)Math.sin((lt * Math.PI * 0.85));
            float a = el < 0.15f ? el / 0.15f : (lt > 0.7f ? 1.0f - (lt - 0.7f) / 0.3f : 1.0f);
            float f2 = fl = el > hit ? Math.max((float) 0.0f, (float)(1.0f - (el - hit) * 4.0f)) : 0.0f;
            if (fl > 0.01f) {
                Matrix4f m0 = ms.peek().getPositionMatrix();
                KillEffects.glow(m0, (float)rx - rX * dist, (float)ry + up + 1.0f, (float)rz - rZ * dist, 1.4f, KillEffects.add(f.color, 0.6f * fl));
            }
            ms.push();
            ms.translate((float)rx - rX * dist, (float)ry + up, (float)rz - rZ * dist);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-f.yaw));
            ms.translate(0.0f, 0.9f, 0.0f);
            ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(lt * 540.0f));
            ms.translate(0.0f, -0.9f, 0.0f);
            ms.scale(0.05625f, 0.05625f, 0.05625f);
            KillEffects.playerModel(ms, f.skin, f.color, a, 0.15f + 0.6f * fl, a * fl * 0.6f);
            ms.pop();
        }
    }

    static {
        skyFlashColor = 0xFFFFFF;
        CAM_R = new Vector3f();
        CAM_U = new Vector3f();
    }

    private static final class Fx {
        final Vec3d pos;
        final float yaw;
        final long start;
        final int kind;
        final float secs;
        final int color;
        final float height;
        final long seed;
        final Identifier skin;
        final float speed;
        int fired;

        Fx(Vec3d pos, float yaw, long start, int kind, float secs, int color, float height, long seed, Identifier skin, float speed) {
            this.pos = pos;
            this.yaw = yaw;
            this.start = start;
            this.kind = kind;
            this.secs = secs;
            this.color = color;
            this.height = height;
            this.seed = seed;
            this.skin = skin;
            this.speed = speed;
        }

        float el(long now) {
            return (float)(now - this.start) / 1000.0f;
        }

        boolean once(int bit) {
            if ((this.fired & bit) != 0) {
                return false;
            }
            this.fired |= bit;
            return true;
        }
    }
}
