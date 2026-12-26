package pl.zorza.client.mixin;

import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
//#if MC >= 1.21.6
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#else
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif
import pl.zorza.client.Modules;

/** Totem Sounds: podmienia dźwięk zbicia totemu. */
@Mixin(SoundManager.class)
public class TotemSoundMixin {
    private static boolean zorza$own = false;

    //#if MC >= 1.21.6
    //$$ @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;", at = @At("HEAD"), cancellable = true)
    //$$ private void zorza$totem(SoundInstance s, CallbackInfoReturnable<?> ci) {
    //#else
    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void zorza$totem(SoundInstance s, CallbackInfo ci) {
    //#endif
        if (zorza$own || s == null || Modules.TOTEM_SOUNDS == null || !Modules.TOTEM_SOUNDS.enabled) return;
        if (!s.getId().getPath().equals("item.totem.use")) return;
        ci.cancel();
        zorza$own = true;
        try {
            Modules.TOTEM_SOUNDS.preview();
        } finally {
            zorza$own = false;
        }
    }
}
