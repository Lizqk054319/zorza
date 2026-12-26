package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;

/** Kolory gry: nasycenie, kontrast, jasność i ciepło. */
public class ColorGrade extends Module {
    private static final List<String> NAMES = List.of("Custom", "Vivid", "Cinematic", "Warm", "Cool", "Pastel", "Juicy");
    private static final float[][] SETS = {null, {1.3f, 1.07f, 0f, 0.05f}, {0.88f, 1.16f, -0.02f, 0.12f}, {1.1f, 1.04f, 0.01f, 0.45f},
            {1.05f, 1.05f, 0f, -0.45f}, {0.8f, 0.9f, 0.05f, 0.1f}, {1.6f, 1.1f, 0f, 0.05f}};

    public final Setting.Choice preset = add(new Setting.Choice("preset", "Style", "Vivid", () -> NAMES));
    public final Setting.Num sat = add(new Setting.Num("saturation", "Saturation", 1.35, 0, 2, 0.05)).when(() -> set() == null);
    public final Setting.Num contrast = add(new Setting.Num("contrast", "Contrast", 1.08, 0.5, 1.5, 0.01)).when(() -> set() == null);
    public final Setting.Num bright = add(new Setting.Num("brightness", "Brightness", 0, -0.2, 0.2, 0.01)).when(() -> set() == null);
    public final Setting.Num warm = add(new Setting.Num("warmth", "Warmth", 0.05, -1, 1, 0.05)).when(() -> set() == null);

    public ColorGrade() {
        super("color_grade", "Color Saturation", "Better game colors: saturation, contrast, brightness and warmth.", Category.VISUAL, false);
    }

    public String icon() { return "m_palette"; }

    private float[] set() { return SETS[Math.max(0, NAMES.indexOf(preset.value))]; }

    public float[] values() {
        float[] s = set();
        return s != null ? s : new float[]{(float) sat.value, (float) contrast.value, (float) bright.value, (float) warm.value};
    }
}
