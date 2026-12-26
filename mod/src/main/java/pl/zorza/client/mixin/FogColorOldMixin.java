//#file-if MC < 1.21.2
package pl.zorza.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BackgroundRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.zorza.client.Modules;

/** Custom Sky: kolor mgły w oddali (starsze wersje). */
@Mixin(BackgroundRenderer.class)
public class FogColorOldMixin {
    @Shadow
    private static float red;
    @Shadow
    private static float green;
    @Shadow
    private static float blue;

    @Inject(method = "render", at = @At("TAIL"))
    private static void zorza$fog(CallbackInfo ci) {
        int c = Modules.CUSTOM_SKY == null ? -1 : Modules.CUSTOM_SKY.fogColor();
        if (c < 0) {
            pl.zorza.client.fx.PostFx.fog(red, green, blue);
            return;
        }
        red = ((c >> 16) & 255) / 255f;
        green = ((c >> 8) & 255) / 255f;
        blue = (c & 255) / 255f;
        pl.zorza.client.fx.PostFx.fog(red, green, blue);
        RenderSystem.clearColor(red, green, blue, 0f);
    }
}
