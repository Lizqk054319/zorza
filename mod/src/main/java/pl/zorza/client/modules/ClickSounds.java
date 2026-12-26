package pl.zorza.client.modules;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import pl.zorza.client.CustomSounds;
import pl.zorza.client.module.Category;
import pl.zorza.client.module.Module;
import pl.zorza.client.module.Setting;

import java.util.Map;

public class ClickSounds extends Module implements SoundModule {
    private static final Map<String, SoundEvent> BUILTIN = CustomSounds.map(
            "Pling", SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(),
            "Click", SoundEvents.UI_BUTTON_CLICK.value(),
            "Orb", SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP);
    private final Setting.Choice sound = add(new Setting.Choice("sound", "Sound", "Pling", () -> CustomSounds.options(BUILTIN)));
    private final Setting.Num volume = add(new Setting.Num("volume", "Volume", 0.5, 0.1, 1.0, 0.05));
    private final Setting.Num pitch = add(new Setting.Num("pitch", "Pitch", 1.0, 0.5, 2.0, 0.05));

    public ClickSounds() {
        super("click_sounds", "Click Sounds", "A sound when you click the left mouse button in the air. Own sounds: sounds folder.", Category.SOUND, false);
    }

    public String icon() { return "m_sound"; }

    public void preview() { CustomSounds.play(sound.value, BUILTIN, (float) volume.value, (float) pitch.value); }
}
