package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;
public class KillEffect extends Module {
    public final Setting.Choice mode = add(new Setting.Choice("mode", "Mode", "Ghost",
            () -> List.of("Ghost", "Lightning", "Ghost + Lightning", "Reaper")));
    public final Setting.Num ghostTime = add(new Setting.Num("ghost_time", "Ghost time (seconds)", 3.0, 0.8, 8.0, 0.1)).when(() -> modeId() == 0 || modeId() == 2);
    public final Setting.Num height = add(new Setting.Num("height", "Launch height (blocks)", 12, 1, 40, 1)).when(() -> modeId() == 1 || modeId() == 2);
    public final Setting.Num speed = add(new Setting.Num("speed", "Launch speed", 0.5, 0.15, 2.0, 0.05)).when(() -> modeId() != 0);
    public final Setting.Color ghostColor = add(new Setting.Color("ghost_color", "Ghost color", 0xFF9AD8FF)).when(() -> modeId() != 1);
    public final Setting.Color boltColor = add(new Setting.Color("bolt_color", "Lightning color", 0xFFB9A5FF)).when(() -> modeId() == 1 || modeId() == 2);
    public final Setting.Bool mobs = add(new Setting.Bool("mobs", "Also for mobs", false));
    public final Setting.Action test = add(new Setting.Action("test", "Show the effect in front of you", "Test", pl.zorza.client.fx.KillEffects::spawnTest));

    public KillEffect() {
        super("kill_effect", "Kill Effect", "A ghost, lightning or the Reaper when you kill someone.", Category.COMBAT, false);
    }

    public String icon() { return "m_skull"; }

    /** 0 duch, 1 piorun, 2 oba, 3 kosiarz. */
    public int modeId() {
        return switch (mode.value) {
            case "Lightning" -> 1;
            case "Ghost + Lightning" -> 2;
            case "Reaper" -> 3;
            default -> 0;
        };
    }
}
