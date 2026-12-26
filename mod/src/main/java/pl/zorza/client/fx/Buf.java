package pl.zorza.client.fx;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import pl.zorza.client.compat.Gfx;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Zbiera czworokąty efektów (kolorowe i z teksturą) i rysuje je naraz na końcu klatki.
 * Dzięki temu efekty nie muszą znać warstw rysowania – różnią się one między wersjami gry.
 */
public final class Buf {
    public static final Buf FLAT = new Buf(null);
    private static final Map<Identifier, Buf> TEX = new LinkedHashMap<>();
    private static final Vector3f T = new Vector3f();

    private final Identifier tex;
    private float[] pos = new float[5 * 512];
    private int[] col = new int[512];
    private int n = 0;

    private Buf(Identifier tex) {
        this.tex = tex;
    }

    public static Buf tex(Identifier id) {
        return TEX.computeIfAbsent(id, Buf::new);
    }

    public void p(Matrix4f m, float x, float y, float z, int argb) {
        p(m, x, y, z, argb, 0.5f, 0.5f);
    }

    public void p(Matrix4f m, float x, float y, float z, int argb, float u, float v) {
        if (n == col.length) {
            col = Arrays.copyOf(col, n * 2);
            pos = Arrays.copyOf(pos, n * 10);
        }
        m.transformPosition(T.set(x, y, z));
        int i = n * 5;
        pos[i] = T.x;
        pos[i + 1] = T.y;
        pos[i + 2] = T.z;
        pos[i + 3] = u;
        pos[i + 4] = v;
        col[n++] = argb;
    }

    private static final Matrix4f ID = new Matrix4f();

    private void draw(VertexConsumerProvider.Immediate imm) {
        if (n < 4) {
            n = 0;
            return;
        }
        RenderLayer layer = tex == null ? Gfx.debugQuads() : Gfx.textLayer(tex);
        VertexConsumer vc = imm.getBuffer(layer);
        int cnt = n - n % 4;
        for (int k = 0; k < cnt; k++) {
            int i = k * 5, c = col[k];
            int a = c >>> 24, r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
            //#if MC >= 1.21
            VertexConsumer q = vc.vertex(ID, pos[i], pos[i + 1], pos[i + 2]).color(r, g, b, a);
            if (tex != null) q.texture(pos[i + 3], pos[i + 4]).light(0xF000F0);
            //#else
            //$$ VertexConsumer q = vc.vertex(ID, pos[i], pos[i + 1], pos[i + 2]).color(r, g, b, a);
            //$$ if (tex != null) q = q.texture(pos[i + 3], pos[i + 4]).light(0xF000F0);
            //$$ q.next();
            //#endif
        }
        n = 0;
        imm.draw(layer);
    }

    /** Najpierw tekstury (modele), potem kolorowe poświaty. */
    public static void flush(VertexConsumerProvider.Immediate imm) {
        for (Buf b : TEX.values()) b.draw(imm);
        if (TEX.size() > 64) TEX.clear();
        FLAT.draw(imm);
    }
}
