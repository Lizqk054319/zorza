package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

public class DamageNumbers extends Module {
    public final Setting.Num size = add(new Setting.Num("size", "Size", 1.0, 0.5, 3.0, 0.1));
    public final Setting.Color color = add(new Setting.Color("color", "Color", 0xFF5CFF7A));
    public final Setting.Bool onlyCrit = add(new Setting.Bool("only_crit", "Only critical hits", false));
    public final Setting.Bool critOn = add(new Setting.Bool("crit_color_on", "Separate color for criticals", true));
    public final Setting.Color critColor = add(new Setting.Color("crit_color", "Critical color", 0xFFFF9A2E)).when(() -> critOn.value);

    public DamageNumbers() {
        super("damage_numbers", "Damage Numbers", "Shows how much damage you dealt above the target.", Category.COMBAT, false);
    }

    public String icon() { return "m_damage"; }
}
