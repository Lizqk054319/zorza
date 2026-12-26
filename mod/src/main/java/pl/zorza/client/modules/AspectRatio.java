package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;
public class AspectRatio extends Module {
    public final Setting.Choice preset = add(new Setting.Choice("preset", "Aspect ratio", "4:3",
            () -> List.of("4:3", "5:4", "16:10", "3:2", "1:1", "21:9", "16:9", "Custom")));
    public final Setting.Num custom = add(new Setting.Num("custom", "Custom ratio", 1.33, 0.4, 3.5, 0.01)).when(() -> preset.value.equals("Custom"));

    public AspectRatio() {
        super("aspect_ratio", "Aspect Ratio", "Stretches the game image, for example 4:3.", Category.VISUAL, false);
    }

    public String icon() { return "m_resize"; }

    /** Rozciąga macierz rzutowania świata (HUD zostaje bez zmian). */
    public void apply(org.joml.Matrix4f proj) {
        if (!enabled || proj == null) return;
        double t = custom.value;
        if (!preset.value.equals("Custom")) {
            String[] p = preset.value.split(":");
            t = Double.parseDouble(p[0]) / Double.parseDouble(p[1]);
        }
        var w = net.minecraft.client.MinecraftClient.getInstance().getWindow();
        float cur = (float) w.getFramebufferWidth() / Math.max(1, w.getFramebufferHeight());
        proj.m00((float) (proj.m00() * cur / t));
    }
}
