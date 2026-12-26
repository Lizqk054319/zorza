package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;
public class HitShapes extends Module {
    public static final List<String> TYPES = List.of("Stars", "Hearts", "Bubbles", "Sparks", "Mix");
    public final Setting.Choice type = add(new Setting.Choice("type", "Type", "Stars",
            () -> TYPES));
    public final Setting.Num amount = add(new Setting.Num("amount", "Amount", 11, 4, 24, 1));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.4, 3.0, 0.1));
    public final Setting.Bool random = add(new Setting.Bool("random", "Random colors", false));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFFD54A)).when(() -> !random.value);

    public HitShapes() {
        super("hit_shapes", "Hit Shapes", "Stars, hearts, bubbles or sparks fly out of the target.", Category.COMBAT, false);
    }

    public String icon() { return "sparkles"; }
}
