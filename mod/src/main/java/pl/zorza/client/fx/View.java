package pl.zorza.client.fx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import pl.zorza.client.compat.Gfx;

/**
 * Kamera z ostatniej klatki: kierunki (prawo/góra/przód) i rzutowanie punktu świata na ekran.
 * Liczone z kąta kamery, więc działa tak samo w każdej wersji gry.
 */
public final class View {
    public static Vec3d pos = Vec3d.ZERO;
    public static float rx, ry, rz, ux, uy, uz, fx, fy, fz;
    private static final Matrix4f PROJ = new Matrix4f();
    private static boolean projFresh = false, hasProj = false;
    private static long at = 0;

    private View() {}

    /** Pierwsza macierz w klatce to ta od świata (potem gra pyta jeszcze o rękę i kadrowanie). */
    public static void onProjection(Matrix4f m) {
        if (projFresh || m == null) return;
        PROJ.set(m);
        projFresh = hasProj = true;
    }

    public static void endFrame() { projFresh = false; }

    public static void capture(Camera cam) {
        pos = Gfx.camPos(cam);
        double yaw = Math.toRadians(cam.getYaw()), pitch = Math.toRadians(cam.getPitch());
        fx = (float) (-Math.sin(yaw) * Math.cos(pitch));
        fy = (float) -Math.sin(pitch);
        fz = (float) (Math.cos(yaw) * Math.cos(pitch));
        rx = (float) -Math.cos(yaw);
        ry = 0;
        rz = (float) -Math.sin(yaw);
        ux = -rz * fy;
        uy = rz * fx - rx * fz;
        uz = rx * fy;
        at = System.nanoTime();
    }

    public static boolean ready() { return hasProj && System.nanoTime() - at < 500_000_000L; }

    /** Najważniejsze liczby macierzy rzutowania: skala x, skala y, głębia. */
    public static float[] proj() { return new float[]{PROJ.m00(), PROJ.m11(), PROJ.m22(), PROJ.m32()}; }

    /** Kierunek w układzie kamery -> współrzędne ekranu -1..1. */
    public static float[] ndc(float x, float y, float z) {
        Vector4f v = PROJ.transform(new Vector4f(x, y, z, 1f));
        return v.w <= 0.0001f ? null : new float[]{v.x / v.w, v.y / v.w};
    }

    /** Punkt świata -> {x, y (w jednostkach GUI), odległość wzdłuż kamery}; null, gdy jest za plecami. */
    public static float[] project(double wx, double wy, double wz) {
        if (!ready()) return null;
        float dx = (float) (wx - pos.x), dy = (float) (wy - pos.y), dz = (float) (wz - pos.z);
        float x = dx * rx + dy * ry + dz * rz, y = dx * ux + dy * uy + dz * uz, d = dx * fx + dy * fy + dz * fz;
        if (d < 0.05f) return null;
        Vector4f v = PROJ.transform(new Vector4f(x, y, -d, 1f));
        if (v.w <= 0.01f) return null;
        var w = MinecraftClient.getInstance().getWindow();
        return new float[]{(v.x / v.w * 0.5f + 0.5f) * w.getScaledWidth(), (0.5f - v.y / v.w * 0.5f) * w.getScaledHeight(), d};
    }

    /** Macierz płaskiego napisu/obrazka zwróconego do kamery (y w dół, jak w GUI). */
    public static Matrix4f billboard(double wx, double wy, double wz, float s) {
        return new Matrix4f().translate((float) (wx - pos.x), (float) (wy - pos.y), (float) (wz - pos.z))
                .mul(new Matrix4f(rx * s, ry * s, rz * s, 0f, -ux * s, -uy * s, -uz * s, 0f, -fx * s, -fy * s, -fz * s, 0f, 0f, 0f, 0f, 1f));
    }
}
