//#file-if MC >= 1.21.2
package pl.zorza.client.mixin;

//#if MC >= 1.21.6
//$$ import net.minecraft.client.render.fog.FogRenderer;
//#else
import net.minecraft.client.render.BackgroundRenderer;
//#endif
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.zorza.client.Modules;

/** Custom Sky: kolor mgły w oddali. */
//#if MC >= 1.21.6
//$$ @Mixin(FogRenderer.class)
//#else
@Mixin(BackgroundRenderer.class)
//#endif
public class FogColorMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true)
    //#if MC >= 1.21.6
    //$$ private void zorza$fog(CallbackInfoReturnable<Vector4f> cir) {
    //#else
    private static void zorza$fog(CallbackInfoReturnable<Vector4f> cir) {
    //#endif
        int c = Modules.CUSTOM_SKY == null ? -1 : Modules.CUSTOM_SKY.fogColor();
        Vector4f v = cir.getReturnValue();
        if (v != null) pl.zorza.client.fx.PostFx.fog(v.x, v.y, v.z);
        if (c >= 0) cir.setReturnValue(new Vector4f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f));
            if (c >= 0) pl.zorza.client.fx.PostFx.fog(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f);
    }
}
