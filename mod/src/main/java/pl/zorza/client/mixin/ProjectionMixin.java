package pl.zorza.client.mixin;

import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.zorza.client.Modules;
import pl.zorza.client.fx.View;

/** Aspect Ratio + zapamiętanie rzutowania (napisy nad postaciami). */
@Mixin(GameRenderer.class)
public class ProjectionMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void zorza$aspect(CallbackInfoReturnable<Matrix4f> cir) {
        if (Modules.ASPECT != null) Modules.ASPECT.apply(cir.getReturnValue());
        View.onProjection(cir.getReturnValue());
    }
}
