package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

public class HitMarker extends Module {
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.2, 0.6, 1.8, 0.05));
    public final Setting.Num time = add(new Setting.Num("time", "Time (ms)", 350, 150, 600, 10));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFFFFFF));
    public final Setting.Bool kill = add(new Setting.Bool("kill", "Kill marker", true));
    public final Setting.Color killColor = add(new Setting.Color("kill_color", "Kill color", 0xFFFF3B4D)).when(() -> kill.value);

    public HitMarker() {
        super("hit_marker", "Hit Marker", "An X on your crosshair when a hit really deals damage.", Category.COMBAT, false);
    }

    public String icon() { return "m_marker"; }
}
