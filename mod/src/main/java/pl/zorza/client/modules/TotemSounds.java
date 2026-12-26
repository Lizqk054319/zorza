package pl.zorza.client.modules;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import pl.zorza.client.CustomSounds;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.Map;

public class TotemSounds extends Module implements SoundModule {
    private static final Map<String, SoundEvent> BUILTIN = CustomSounds.map(
            "Totem", SoundEvents.ITEM_TOTEM_USE,
            "Cat", SoundEvents.ENTITY_CAT_AMBIENT,
            "Level up", SoundEvents.ENTITY_PLAYER_LEVELUP,
            "Bell", SoundEvents.BLOCK_BELL_USE);
    private final Setting.Choice sound = add(new Setting.Choice("sound", "Sound", "Cat", () -> CustomSounds.options(BUILTIN)));
    private final Setting.Num volume = add(new Setting.Num("volume", "Volume", 0.8, 0.1, 1.0, 0.05));
    private final Setting.Num pitch = add(new Setting.Num("pitch", "Pitch", 1.55, 0.5, 2.0, 0.05));

    public TotemSounds() {
        super("totem_sounds", "Totem Sounds", "Your own sound when a totem pops (yours and others). Own sounds: sounds folder.", Category.SOUND, false);
    }

    public String icon() { return "m_sound"; }

    public void preview() { CustomSounds.play(sound.value, BUILTIN, (float) volume.value, (float) pitch.value); }
}
