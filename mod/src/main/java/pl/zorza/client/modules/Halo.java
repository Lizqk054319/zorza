package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

public class Halo extends Module {
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFFFFC83C));
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.5, 2.5, 0.05));
    public final Setting.Num height = add(new Setting.Num("height", "Height", 0.12, 0.0, 0.8, 0.02));
    public final Setting.Bool others = add(new Setting.Bool("others", "Other players too", true));

    public Halo() {
        super("halo", "Halo", "A halo above your head. You can see yours in F5.", Category.VISUAL, false);
    }

    public String icon() { return "m_halo"; }
}
