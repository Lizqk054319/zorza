package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import pl.zorza.client.fx.Buf;
import pl.zorza.client.fx.WorldFx;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;

/** Własny nóż zamiast miecza w ręce (pierwsza osoba, tylko wygląd). Modele i malowania są nasze, rysowane z kodu. */
public class Knife extends Module {
    private static final List<String> SWORDS = List.of("All swords", "Diamond", "Netherite", "Iron", "Golden", "Stone", "Wooden");
    private static final List<String> FINISH = List.of("Steel", "Aurora", "Lava", "Frost", "Midnight");
    /** ciemny, główny, jasny, linie */
    private static final int[][] PAL = {{0x5B636E, 0xAEB6C0, 0xF1F4F8, 0x7D8692}, {0x0B2A4A, 0x1FBFA5, 0xB98CFF, 0xE8FFF8},
            {0x2A0B08, 0xD8431A, 0xFFC24A, 0xFFF0B0}, {0x3C6E94, 0x9FD9F2, 0xF4FDFF, 0xFFFFFF}, {0x0A0C1C, 0x232A55, 0x6E7BD8, 0xC9D2FF}};

    public final Setting.Choice type = add(new Setting.Choice("type", "Knife", "Crescent", () -> List.of("Crescent", "Fang", "Needle")));
    public final Setting.Choice finish = add(new Setting.Choice("finish", "Finish", "Aurora", () -> FINISH));
    public final Setting.Choice item = add(new Setting.Choice("item", "Replaces", "All swords", () -> SWORDS));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.4, 2.0, 0.05));

    public Knife() {
        super("knife", "Knife", "A knife instead of the sword in your hand. Looks only, first person.", Category.VISUAL, false);
    }

    public String icon() { return "m_knife"; }

    public boolean replaces(ItemStack st) {
        if (!enabled || st.isEmpty()) return false;
        String p = Registries.ITEM.getId(st.getItem()).getPath();
        return p.endsWith("_sword") && (item.value.equals("All swords") || p.startsWith(item.value.toLowerCase(java.util.Locale.ROOT)));
    }

    /** Ta sama animacja zamachu i wyciągania co zwykły miecz. */
    public void drawHand(MatrixStack ms, boolean right, float swing, float equip) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int l = right ? 1 : -1;
        float sq = (float) Math.sqrt(swing), a = (float) Math.sin(sq * Math.PI), b = (float) Math.sin(swing * swing * Math.PI);
        ms.push();
        ms.translate(l * -0.4f * a, 0.2f * (float) Math.sin(sq * Math.PI * 2), -0.2f * (float) Math.sin(swing * Math.PI));
        ms.translate(l * 0.56f, -0.52f - equip * 0.6f, -0.72f);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(l * (45 - 20 * b)));
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(l * a * -20));
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(a * -80));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(l * -45));
        // ustawienie w dłoni: ostrze w górę i lekko do środka ekranu
        ms.translate(l * 0.05f, -0.02f, 0.02f);
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-22));
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(l * 16));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(l * -28));
        float s = 0.62f * (float) size.value;
        ms.scale(l * s, s, s);
        float light = 0.35f + 0.65f * mc.world.getLightLevel(BlockPos.ofFloored(mc.player.getEyePos())) / 15f;
        Matrix4f m = ms.peek().getPositionMatrix();
        switch (type.value) {
            case "Fang" -> fang(m, light);
            case "Needle" -> needle(m, light);
            default -> crescent(m, light);
        }
        ms.pop();
        var imm = mc.getBufferBuilders().getEntityVertexConsumers();
        Buf.flush(imm);
    }

    // ------------------------------------------------------------ modele
    private interface Edge { float[] at(float u); }      // {xGrzbiet, yGrzbiet, xOstrze, yOstrze}

    /** Szerokie, wygięte ostrze jak sierp księżyca; rękojeść z trzema obręczami. */
    private void crescent(Matrix4f m, float light) {
        grip(m, light, 0x2B2333, 0x7A5CFF, 0.05f, 3);
        guard(m, light, 0.12f);
        blade(m, light, 22, 0.02f, u -> {
            double a = Math.toRadians(-8 + 78 * u);
            float cx = -0.62f, r = 0.62f, x = cx + r * (float) Math.cos(a), y = 0.12f + r * (float) Math.sin(a) + 0.08f;
            float w = 0.10f * (float) Math.sin(Math.PI * Math.min(1, 0.25 + u * 0.75)) + 0.004f;
            return new float[]{x - w * (float) Math.cos(a), y - w * (float) Math.sin(a), x + w * (float) Math.cos(a), y + w * (float) Math.sin(a)};
        });
    }

    /** Krótkie, szerokie ostrze z zębem przy nasadzie. */
    private void fang(Matrix4f m, float light) {
        grip(m, light, 0x3A2418, 0xD98B4A, 0.055f, 5);
        guard(m, light, 0.09f);
        blade(m, light, 20, 0.024f, u -> {
            float w = u < 0.18f ? 0.075f + 0.28f * (0.09f - Math.abs(u - 0.09f)) : 0.075f * (float) Math.pow(1 - (u - 0.18f) / 0.82f, 0.6) + 0.002f;
            float bend = 0.10f * u * u;
            return new float[]{-0.06f + bend + 0.05f * u, 0.1f + 0.56f * u, -0.06f + bend + 0.05f * u + w * 1.7f, 0.1f + 0.56f * u};
        });
    }

    /** Wąskie, długie ostrze o przekroju rombu. */
    private void needle(Matrix4f m, float light) {
        grip(m, light, 0x1D2733, 0x4FC3F7, 0.042f, 2);
        guard(m, light, 0.16f);
        blade(m, light, 18, 0.03f, u -> {
            float w = 0.045f * (1 - (float) Math.pow(u, 3)) + 0.001f;
            return new float[]{-w, 0.1f + 0.82f * u, w, 0.1f + 0.82f * u};
        });
    }

    private static int lit(int rgb, float k) {
        int r = Math.min(255, (int) ((rgb >> 16 & 255) * k)), g = Math.min(255, (int) ((rgb >> 8 & 255) * k)), b = Math.min(255, (int) ((rgb & 255) * k));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static void box(Matrix4f m, float light, int rgb, float x, float y, float hx, float hy, float hz) {
        float x0 = x - hx, x1 = x + hx, y0 = y - hy, y1 = y + hy;
        Buf b = Buf.FLAT;
        WorldFx.quad2(b, m, lit(rgb, light), x0, y0, hz, x1, y0, hz, x1, y1, hz, x0, y1, hz);
        WorldFx.quad2(b, m, lit(rgb, light * 0.7f), x0, y0, -hz, x1, y0, -hz, x1, y1, -hz, x0, y1, -hz);
        WorldFx.quad2(b, m, lit(rgb, light * 0.8f), x0, y0, -hz, x0, y0, hz, x0, y1, hz, x0, y1, -hz);
        WorldFx.quad2(b, m, lit(rgb, light * 0.6f), x1, y0, -hz, x1, y0, hz, x1, y1, hz, x1, y1, -hz);
        WorldFx.quad2(b, m, lit(rgb, light * 1.1f), x0, y1, -hz, x1, y1, -hz, x1, y1, hz, x0, y1, hz);
        WorldFx.quad2(b, m, lit(rgb, light * 0.5f), x0, y0, -hz, x1, y0, -hz, x1, y0, hz, x0, y0, hz);
    }

    private static void grip(Matrix4f m, float light, int rgb, int band, float w, int bands) {
        box(m, light, rgb, 0, -0.1f, w, 0.17f, 0.032f);
        for (int i = 0; i < bands; i++) box(m, light, band, 0, -0.22f + 0.24f * (i + 0.5f) / bands, w + 0.004f, 0.009f, 0.036f);
        box(m, light, 0x9AA4B2, 0, -0.285f, w + 0.012f, 0.02f, 0.04f);
    }

    private static void guard(Matrix4f m, float light, float w) { box(m, light, 0x8A94A3, 0, 0.085f, w, 0.018f, 0.042f); }

    /** Ostrze: od grzbietu do krawędzi tnącej, cieniowane i z malowaniem; odblask wędruje w górę. */
    private void blade(Matrix4f m, float light, int n, float t, Edge e) {
        int[] pal = PAL[Math.max(0, FINISH.indexOf(finish.value))];
        float time = System.currentTimeMillis() % 100000L / 1000f;
        float[] cut = {0, 0.25f, 0.5f, 0.75f, 1}, thick = {1, 0.95f, 0.8f, 0.45f, 0};
        for (int i = 0; i < n; i++) {
            float u0 = (float) i / n, u1 = (float) (i + 1) / n;
            float[] a = e.at(u0), b = e.at(u1);
            float d = Math.abs((u0 * 1.3f - time * 0.4f) % 1f + (u0 * 1.3f - time * 0.4f < 0 ? 1 : 0) - 0.5f);
            float shine = Math.max(0, 1 - d * 6) * 0.35f;
            for (int k = 0; k < 4; k++) {
                float c0 = cut[k], c1 = cut[k + 1];
                for (int s = -1; s <= 1; s += 2) {
                    float z0 = t * thick[k] * s, z1 = t * thick[k + 1] * s;
                    float kLight = light * ((s > 0 ? 0.95f : 0.75f) + (k == 3 ? 0.25f : 0) + shine);
                    WorldFx.quad2(Buf.FLAT, m, lit(paint(pal, u0, (c0 + c1) / 2), kLight),
                            a[0] + (a[2] - a[0]) * c0, a[1] + (a[3] - a[1]) * c0, z0, b[0] + (b[2] - b[0]) * c0, b[1] + (b[3] - b[1]) * c0, z0,
                            b[0] + (b[2] - b[0]) * c1, b[1] + (b[3] - b[1]) * c1, z1, a[0] + (a[2] - a[0]) * c1, a[1] + (a[3] - a[1]) * c1, z1);
                }
            }
            WorldFx.quad2(Buf.FLAT, m, lit(pal[0], light), a[0], a[1], t, b[0], b[1], t, b[0], b[1], -t, a[0], a[1], -t);
        }
    }

    /** Malowanie: łagodne fale trzech kolorów z cienkimi liniami. */
    private int paint(int[] p, float u, float v) {
        float w = (float) (Math.sin(u * 9 + v * 3) + Math.sin(u * 17 - v * 5 + 1.7) * 0.5) / 3f + 0.5f;
        w = Math.max(0, Math.min(1, w));
        int c = w < 0.5f ? WorldFx.mix(p[0], p[1], w * 2) : WorldFx.mix(p[1], p[2], (w - 0.5f) * 2);
        return Math.abs(Math.sin(u * 13 + v * 4)) < 0.10 ? WorldFx.mix(c, p[3], 0.5f) : c;
    }
}
