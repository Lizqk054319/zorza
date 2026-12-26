package pl.zorza.client.modules;

import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.List;
public class HitParticles extends Module {
    public final Setting.Choice type = add(new Setting.Choice("type", "Type", "Critical",
            () -> List.of("Critical", "Magic", "Both")));
    public final Setting.Num amount = add(new Setting.Num("amount", "Amount", 2, 1, 4, 1));

    public HitParticles() {
        super("hit_particles", "Hit Particles", "Extra particles when you hit. Only you can see them.", Category.COMBAT, false);
    }

    public String icon() { return "m_jump_particles"; }
}
