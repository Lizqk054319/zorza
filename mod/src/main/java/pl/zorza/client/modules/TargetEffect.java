package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;
public class TargetEffect extends Module {
    public final Setting.Choice style = add(new Setting.Choice("style", "Style", "Ghosts",
            () -> List.of("Ring", "Circle", "Ghosts", "Aura")));
    public final Setting.Num speed = add(new Setting.Num("speed", "Speed", 1.0, 0.1, 4.0, 0.1));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.3, 3.0, 0.1));
    public final Setting.Num glow = add(new Setting.Num("glow", "Brightness", 1.0, 0.1, 1.5, 0.05));
    public final Setting.Num count = add(new Setting.Num("count", "Number of ghosts", 2, 1, 4, 1)).when(() -> style.value.equals("Ghosts"));
    public final Setting.Num trail = add(new Setting.Num("trail", "Trail length", 1.0, 0.2, 2.5, 0.1)).when(() -> style.value.equals("Ghosts"));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFB04EFF));
    public final Setting.Bool gradient = add(new Setting.Bool("gradient", "Gradient", false));
    public final Setting.Color color2 = add(new Setting.Color("color2", "Second color", 0xFF3DD6FF)).when(() -> gradient.value);
    public final Setting.Bool preview = add(new Setting.Bool("preview", "Preview on yourself (F5)", false));

    public TargetEffect() {
        super("target_effect", "Target Effect", "A glowing effect around the player you are fighting.", Category.COMBAT, false);
    }

    public String icon() { return "m_target"; }
}
