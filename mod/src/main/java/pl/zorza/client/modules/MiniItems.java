package pl.zorza.client.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;

/** Mini Items: osobny rozmiar przedmiotów w prawej i lewej ręce (pierwsza osoba). */
public class MiniItems extends Module {
    private static final String RIGHT = "Right hand", LEFT = "Left hand";

    public final Setting.Info mainHand = add(new Setting.Info("main", "Your main hand", () -> mainArm() == Arm.LEFT ? "Left" : "Right"));
    public final Setting.Choice edit = add(new Setting.Choice("edit", "Hand", RIGHT, () -> List.of(RIGHT, LEFT)));
    public final Setting.Num right = add(new Setting.Num("right", "Right hand · item size", 0.7, 0.2, 1.5, 0.05))
            .when(() -> !LEFT.equals(edit.value));
    public final Setting.Num left = add(new Setting.Num("left", "Left hand · item size", 0.7, 0.2, 1.5, 0.05))
            .when(() -> LEFT.equals(edit.value));

    public MiniItems() {
        super("mini_items", "Mini Items", "Smaller (or bigger) items in your right and left hand.", Category.VISUAL, false);
    }

    public String icon() { return "m_items"; }

    private static Arm mainArm() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.options == null ? Arm.RIGHT : mc.options.getMainArm().getValue();
    }

    /** right = ręka po prawej stronie ekranu. */
    public void apply(MatrixStack m, boolean right) {
        float s = (float) (right ? this.right.value : left.value);
        if (s != 1f) m.scale(s, s, s);
    }
}
