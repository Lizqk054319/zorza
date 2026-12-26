package pl.zorza.client.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import pl.zorza.client.Modules;
import pl.zorza.client.ZorzaClient;
import pl.zorza.client.modules.GraphicsFx;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Efekty na gotowym obrazie świata (przed ręką i HUD-em): kolory, bloom, mgła, promienie, winieta, wyostrzenie.
 * Własny shader OpenGL – cały stan karty graficznej jest zapamiętywany i przywracany, więc działa
 * tak samo w starym i nowym systemie rysowania Minecrafta. Przy pierwszym błędzie wyłącza się sam.
 */
public final class PostFx {
    private static final String VS = """
            #version 150
            out vec2 uv;
            void main() {
                vec2 p = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                uv = p;
                gl_Position = vec4(p * 2.0 - 1.0, 0.0, 1.0);
            }
            """;
    private static final int[] BLOOM_LEVELS = {3, 4, 5, 5}, RAY_SAMPLES = {12, 20, 32, 48};
    private static final int TEX = GL11.GL_TEXTURE_2D, HDR = GL30.GL_RGBA16F, N = 6;

    private static boolean inited, failed;
    private static int prog, vao;
    private static int uMode, uFlags, uIters, uMix, uStep, uSunUv, uGrade, uProj, uCam, uHaze, uHeight, uSun, uSunCol, uFx, uViewInv;
    private static int fw, fh, compTex, compFbo, raysTex, raysFbo, rw, rh, mainFbo, mainTexOfFbo;
    private static final int[] dnTex = new int[N], dnFbo = new int[N], upTex = new int[N], upFbo = new int[N], lvW = new int[N], lvH = new int[N];
    /** Kolor mgły podany przez grę (z mixinów mgły). */
    public static float fogR = 0.7f, fogG = 0.8f, fogB = 1f;
    private static float skyVis = 1;
    private static long lastNs = System.nanoTime();

    private PostFx() {}

    public static void fog(float r, float g, float b) {
        fogR = r;
        fogG = g;
        fogB = b;
    }

    public static String status() { return failed ? "Not supported here" : shaderPack() ? "Off (shader pack)" : "OK"; }

    // ------------------------------------------------------------ Iris
    private static long irisCheck;
    private static boolean irisOn;

    private static boolean shaderPack() {
        long now = System.currentTimeMillis();
        if (now - irisCheck < 1000) return irisOn;
        irisCheck = now;
        irisOn = false;
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            irisOn = (Boolean) api.getMethod("isShaderPackInUse").invoke(inst);
        } catch (Throwable ignored) {
        }
        return irisOn;
    }

    // ------------------------------------------------------------ stan OpenGL
    private static int sDraw, sRead, sProg, sVao, sActive;
    private static final int[] sTex = new int[4], sSampler = new int[4], sVp = new int[4], sMask = new int[4];
    private static boolean sBlend, sDepth, sCull, sScissor;

    private static void save() {
        sDraw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        sRead = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        sProg = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        sVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        sActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        for (int i = 0; i < 4; i++) {
            GL13.glActiveTexture(GL13.GL_TEXTURE0 + i);
            sTex[i] = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            //#if MC >= 1.21.11
            //$$ sSampler[i] = GL11.glGetInteger(GL33.GL_SAMPLER_BINDING);
            //$$ GL33.glBindSampler(i, 0);
            //#endif
        }
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, sVp);
        GL11.glGetIntegerv(GL11.GL_COLOR_WRITEMASK, sMask);
        sBlend = GL11.glIsEnabled(GL11.GL_BLEND);
        sDepth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        sCull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        sScissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL11.glColorMask(true, true, true, true);
    }

    private static void restore() {
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, sDraw);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, sRead);
        GL20.glUseProgram(sProg);
        GL30.glBindVertexArray(sVao);
        for (int i = 0; i < 4; i++) {
            GL13.glActiveTexture(GL13.GL_TEXTURE0 + i);
            GL11.glBindTexture(TEX, sTex[i]);
            //#if MC >= 1.21.11
            //$$ GL33.glBindSampler(i, sSampler[i]);
            //#endif
        }
        GL13.glActiveTexture(sActive);
        GL11.glViewport(sVp[0], sVp[1], sVp[2], sVp[3]);
        GL11.glColorMask(sMask[0] != 0, sMask[1] != 0, sMask[2] != 0, sMask[3] != 0);
        cap(GL11.GL_BLEND, sBlend);
        cap(GL11.GL_DEPTH_TEST, sDepth);
        cap(GL11.GL_CULL_FACE, sCull);
        cap(GL11.GL_SCISSOR_TEST, sScissor);
    }

    private static void cap(int c, boolean on) {
        if (on) GL11.glEnable(c);
        else GL11.glDisable(c);
    }

    // ------------------------------------------------------------ shader i tekstury
    private static int compile(int type, String src) {
        int s = GL20.glCreateShader(type);
        GL20.glShaderSource(s, src);
        GL20.glCompileShader(s);
        if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == 0) throw new IllegalStateException("shader: " + GL20.glGetShaderInfoLog(s, 2048));
        return s;
    }

    private static int loc(String n) { return GL20.glGetUniformLocation(prog, n); }

    private static void init() throws Exception {
        if (inited) return;
        inited = true;
        String fsSrc;
        try (InputStream in = PostFx.class.getResourceAsStream("/assets/zorza/post/graphics.fsh")) {
            // komentarze mają polskie litery – niektóre sterowniki ich nie lubią
            fsSrc = new String(in.readAllBytes(), StandardCharsets.UTF_8).replaceAll("//[^\n]*", "");
        }
        int vs = compile(GL20.GL_VERTEX_SHADER, VS), fs = compile(GL20.GL_FRAGMENT_SHADER, fsSrc);
        prog = GL20.glCreateProgram();
        GL20.glAttachShader(prog, vs);
        GL20.glAttachShader(prog, fs);
        GL20.glLinkProgram(prog);
        if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == 0) throw new IllegalStateException("link: " + GL20.glGetProgramInfoLog(prog, 2048));
        GL20.glDeleteShader(vs);
        GL20.glDeleteShader(fs);
        uMode = loc("uMode");
        uFlags = loc("uFlags");
        uIters = loc("uIters");
        uMix = loc("uMix");
        uStep = loc("uStep");
        uSunUv = loc("uSunUv");
        uGrade = loc("uGrade");
        uProj = loc("uProj");
        uCam = loc("uCam");
        uHaze = loc("uHaze");
        uHeight = loc("uHeight");
        uSun = loc("uSun");
        uSunCol = loc("uSunCol");
        uFx = loc("uFx");
        uViewInv = loc("uViewInv");
        vao = GL30.glGenVertexArrays();
        GL20.glUseProgram(prog);
        GL20.glUniform1i(loc("uTex"), 0);
        GL20.glUniform1i(loc("uPrev"), 1);
        GL20.glUniform1i(loc("uDepth"), 2);
        GL20.glUniform1i(loc("uRays"), 3);
    }

    private static int texture(int w, int h, int format) {
        int t = GL11.glGenTextures();
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        GL11.glBindTexture(TEX, t);
        GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_WRAP_S, 33071);
        GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_WRAP_T, 33071);
        GL11.glTexImage2D(TEX, 0, format, w, h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, 0L);
        return t;
    }

    private static int fbo(int tex) {
        int f = GL30.glGenFramebuffers();
        GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, f);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, TEX, tex, 0);
        if (GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) throw new IllegalStateException("framebuffer incomplete");
        return f;
    }

    private static void del(int tex, int f) {
        if (tex != 0) GL11.glDeleteTextures(tex);
        if (f != 0) GL30.glDeleteFramebuffers(f);
    }

    private static void ensure(int w, int h) {
        if (compTex != 0 && w == fw && h == fh) return;
        del(compTex, compFbo);
        del(raysTex, raysFbo);
        for (int i = 0; i < N; i++) {
            del(dnTex[i], dnFbo[i]);
            del(upTex[i], upFbo[i]);
        }
        fw = w;
        fh = h;
        compTex = texture(w, h, GL11.GL_RGBA8);
        compFbo = fbo(compTex);
        int lw = w / 2, lh = h / 2;
        for (int i = 0; i < N; i++) {
            lvW[i] = lw = Math.max(1, lw / 2);
            lvH[i] = lh = Math.max(1, lh / 2);
            dnTex[i] = texture(lw, lh, HDR);
            dnFbo[i] = fbo(dnTex[i]);
            upTex[i] = texture(lw, lh, HDR);
            upFbo[i] = fbo(upTex[i]);
        }
        rw = Math.max(1, w / 4);
        rh = Math.max(1, h / 4);
        raysTex = texture(rw, rh, HDR);
        raysFbo = fbo(raysTex);
    }

    private static void bind(int unit, int tex) {
        GL13.glActiveTexture(GL13.GL_TEXTURE0 + unit);
        GL11.glBindTexture(TEX, tex);
    }

    private static void pass(int mode, int target, int tex0, int tex1, int w, int h) {
        GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target);
        GL11.glViewport(0, 0, w, h);
        GL20.glUniform1i(uMode, mode);
        bind(1, tex1);
        bind(0, tex0);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
    }

    private static int colorId(Framebuffer fb) {
        //#if MC >= 1.21.5
        //$$ return ((net.minecraft.client.texture.GlTexture) fb.getColorAttachment()).getGlId();
        //#else
        return fb.getColorAttachment();
        //#endif
    }

    private static int depthId(Framebuffer fb) {
        //#if MC >= 1.21.5
        //$$ return fb.getDepthAttachment() == null ? 0 : ((net.minecraft.client.texture.GlTexture) fb.getDepthAttachment()).getGlId();
        //#else
        return fb.getDepthAttachment();
        //#endif
    }

    // ------------------------------------------------------------ pora dnia, mgła, słońce
    private static final class Env {
        float sat = 1, contrast = 1, bright, warm, sunX, sunY, sunVis, sunR = 1, sunG = 1, sunB = 1, hazeR, hazeG, hazeB, hazeA, start, end,
                valley, scatter, sunU, sunV, raysK;
        boolean grade, haze, rays;
    }

    private static float smooth(float a, float b, float x) {
        float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    private static float lerp(float a, float b, float t) { return a + (b - a) * t; }

    private static Env env(MinecraftClient mc, float dt) {
        Env e = new Env();
        if (Modules.COLOR_GRADE.enabled) {
            float[] v = Modules.COLOR_GRADE.values();
            e.sat = v[0];
            e.contrast = v[1];
            e.bright = v[2];
            e.warm = v[3];
            e.grade = true;
        }
        GraphicsFx g = Modules.GRAPHICS;
        var p = mc.player;
        if (!g.enabled || !g.atmosphere.value || p.isSubmergedInWater() || p.isInLava() || p.hasStatusEffect(StatusEffects.BLINDNESS)
                || p.hasStatusEffect(StatusEffects.DARKNESS) || !View.ready()) return e;
        boolean over = mc.world.getRegistryKey() == World.OVERWORLD;
        float rain = mc.world.getRainGradient(1f);
        double ang = Math.floorMod(mc.world.getTimeOfDay() - 6000L, 24000L) / 24000.0 * Math.PI * 2;
        float sunH = (float) Math.cos(ang), day = smooth(-0.18f, 0.22f, sunH), night = 1 - day;
        float golden = over ? (float) Math.exp(-(sunH - 0.03f) * (sunH - 0.03f) / 0.02f) * (1 - rain) : 0;
        // w jaskini mgła znika: patrzymy, ile nieba widzi kamera
        float sky = over ? mc.world.getLightLevel(LightType.SKY, BlockPos.ofFloored(View.pos)) / 15f : 1;
        skyVis += (sky - skyVis) * Math.min(1, dt * 2.5f);
        float atm = smooth(0.2f, 0.85f, skyVis);
        if (g.dayColors.value && over) {
            float s = (float) g.dayPower.value / 100f * lerp(0.4f, 1, atm), clear = day * (1 - golden) * (1 - rain);
            e.warm += s * (golden * 0.45f - night * 0.5f);
            e.sat *= 1 + s * (clear * 0.14f + golden * 0.12f - night * 0.2f - rain * 0.12f);
            e.contrast *= 1 + s * (clear * 0.06f + golden * 0.05f + night * 0.03f);
            e.bright -= s * night * 0.015f;
            e.grade = true;
        }
        boolean moon = sunH < -0.06f;
        float sx = (float) -Math.sin(ang);
        e.sunX = moon ? -sx : sx;
        e.sunY = moon ? -sunH : sunH;
        if (moon) {
            e.sunR = 0.45f;
            e.sunG = 0.55f;
            e.sunB = 0.85f;
            e.sunVis = smooth(0.06f, 0.2f, -sunH) * 0.5f * (1 - rain);
        } else {
            float low = 1 - smooth(0, 0.45f, sunH);
            e.sunG = lerp(0.95f, 0.6f, low);
            e.sunB = lerp(0.86f, 0.3f, low);
            e.sunVis = smooth(-0.06f, 0.06f, sunH) * (1 - 0.85f * rain);
        }
        if (!over) e.sunVis = 0;
        float gt = g.dayColors.value ? golden * 0.2f : 0;
        e.hazeR = lerp(fogR, 1, gt);
        e.hazeG = lerp(fogG, 0.7f, gt);
        e.hazeB = lerp(fogB, 0.48f, gt);
        int dist = mc.options.getClampedViewDistance() * 16;
        e.start = Math.max(40, dist * 0.2f);
        e.end = Math.max(e.start + 120, dist * 0.95f);
        e.hazeA = (float) g.haze.value / 100f * 0.6f * (over ? 1 : 0.5f) * (1 + 0.35f * rain) * atm;
        e.valley = over ? (float) g.valley.value / 100f * (0.0008f + 0.0022f * golden + 0.0014f * night + 0.0028f * rain) * atm : 0;
        e.scatter = over ? (float) g.scatter.value / 100f * atm : 0;
        e.haze = e.hazeA > 0.001f || e.valley > 0;
        if (g.rays.value && over && !moon && e.sunVis > 0.02f) {
            // słońce na ekranie: kierunek w układzie kamery i rzutowanie
            float cz = e.sunX * View.fx + e.sunY * View.fy;
            float[] n = cz > 0.05f ? View.ndc(e.sunX * View.rx + e.sunY * View.ry, e.sunX * View.ux + e.sunY * View.uy, -cz) : null;
            if (n != null) {
                e.sunU = n[0] * 0.5f + 0.5f;
                e.sunV = n[1] * 0.5f + 0.5f;
                float edge = 1 - smooth(0.9f, 1.6f, Math.max(Math.abs(n[0]), Math.abs(n[1])));
                e.raysK = (float) g.raysPower.value / 100f * e.sunVis * edge * smooth(0.05f, 0.4f, cz) * (1 + 0.6f * golden) * atm;
                e.rays = e.raysK > 0.005f;
            }
        }
        return e;
    }

    /** Zaraz po narysowaniu świata, przed ręką i HUD-em. */
    public static void run() {
        long now = System.nanoTime();
        float dt = Math.max(0.001f, Math.min(0.1f, (now - lastNs) / 1e9f));
        lastNs = now;
        MinecraftClient mc = MinecraftClient.getInstance();
        GraphicsFx g = Modules.GRAPHICS;
        if (failed || g == null || mc.world == null || mc.player == null || (!g.enabled && !Modules.COLOR_GRADE.enabled) || shaderPack()) return;
        Env e = env(mc, dt);
        boolean bloom = g.enabled && g.bloom.value;
        float vig = g.enabled ? (float) g.vignette.value / 100f * 0.6f : 0, sharp = g.enabled ? (float) g.sharpen.value / 100f * 0.9f : 0;
        if (!bloom && !e.haze && !e.rays && !e.grade && vig < 0.001f && sharp < 0.001f) return;
        Framebuffer fb = mc.getFramebuffer();
        int w = fb.textureWidth, h = fb.textureHeight, q = Math.max(0, GraphicsFx.LEVELS.indexOf(g.quality.value));
        if (w < 16 || h < 16) return;
        save();
        try {
            init();
            ensure(w, h);
            int src = colorId(fb), depth = depthId(fb);
            if (mainFbo == 0 || mainTexOfFbo != src) {
                if (mainFbo != 0) GL30.glDeleteFramebuffers(mainFbo);
                mainFbo = fbo(src);
                mainTexOfFbo = src;
            }
            GL20.glUseProgram(prog);
            GL30.glBindVertexArray(vao);
            // obraz gry czytamy z wygładzaniem (potem wraca poprzednie ustawienie)
            bind(0, src);
            int oldMin = GL11.glGetTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER), oldMag = GL11.glGetTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER);
            GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            int oldDMin = 0, oldDMag = 0;
            if (depth > 0) {
                bind(2, depth);
                oldDMin = GL11.glGetTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER);
                oldDMag = GL11.glGetTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER);
                GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            } else e.haze = e.rays = false;
            GL20.glUniform1i(uFlags, depth > 0 ? 16 : 0);

            if (bloom) {
                int lv = BLOOM_LEVELS[q];
                while (lv > 2 && (lvW[lv - 1] < 4 || lvH[lv - 1] < 4)) lv--;
                GL20.glUniform1f(uMix, (float) g.bloomFrom.value / 100f);
                GL20.glUniform2f(uStep, 1.5f / w, 1.5f / h);
                pass(4, dnFbo[0], src, src, lvW[0], lvH[0]);
                for (int i = 1; i < lv; i++) {
                    GL20.glUniform2f(uStep, 1f / lvW[i - 1], 1f / lvH[i - 1]);
                    pass(6, dnFbo[i], dnTex[i - 1], dnTex[i - 1], lvW[i], lvH[i]);
                }
                GL20.glUniform1f(uMix, 1.35f);
                for (int i = lv - 2; i >= 0; i--) {
                    GL20.glUniform2f(uStep, 1f / lvW[i + 1], 1f / lvH[i + 1]);
                    pass(7, upFbo[i], dnTex[i], i == lv - 2 ? dnTex[lv - 1] : upTex[i + 1], lvW[i], lvH[i]);
                }
            }
            if (e.rays) {
                GL20.glUniform2f(uSunUv, e.sunU, e.sunV);
                GL20.glUniform1f(uMix, (float) w / h);
                GL20.glUniform1i(uIters, RAY_SAMPLES[q]);
                pass(8, raysFbo, src, src, rw, rh);
            }
            float[] pr = View.proj();
            GL20.glUniform1i(uFlags, (e.haze ? 1 : 0) | (bloom ? 2 : 0) | (e.grade ? 4 : 0) | (e.rays ? 8 : 0) | (depth > 0 ? 16 : 0));
            GL20.glUniform2f(uStep, 1f / w, 1f / h);
            GL20.glUniform4f(uGrade, e.sat, e.contrast, e.bright, e.warm);
            GL20.glUniform4f(uProj, pr[2], pr[3], e.start, e.end);
            GL20.glUniform4f(uCam, pr[0], pr[1], (float) View.pos.y - 63, 0);
            GL20.glUniform4f(uHaze, e.hazeR, e.hazeG, e.hazeB, e.hazeA);
            GL20.glUniform4f(uHeight, e.valley, 14, e.scatter, 0);
            GL20.glUniform4f(uSun, e.sunX, e.sunY, 0, e.sunVis);
            GL20.glUniform4f(uSunCol, e.sunR, e.sunG, e.sunB, 0);
            GL20.glUniformMatrix3fv(uViewInv, false, new float[]{View.rx, View.ry, View.rz, View.ux, View.uy, View.uz, -View.fx, -View.fy, -View.fz});
            GL20.glUniform4f(uFx, bloom ? (float) g.bloomPower.value / 100f * 0.6f : 0, vig, sharp, e.raysK * 0.45f);
            bind(3, e.rays ? raysTex : 0);
            pass(5, compFbo, src, bloom ? upTex[0] : src, w, h);

            // gotowy obraz z powrotem do gry
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, compFbo);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, mainFbo);
            GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
            bind(0, src);
            GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER, oldMin);
            GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER, oldMag);
            if (depth > 0) {
                bind(2, depth);
                GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MIN_FILTER, oldDMin);
                GL11.glTexParameteri(TEX, GL11.GL_TEXTURE_MAG_FILTER, oldDMag);
            }
        } catch (Throwable t) {
            failed = true;
            ZorzaClient.LOG.warn("Zorza: efekty grafiki wyłączone", t);
        } finally {
            restore();
        }
    }
}
