package pl.zorza.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.zorza.client.Modules;

/** Nick Hider: nazwy innych graczy nad głowami. */
@Mixin(LivingEntityRenderer.class)
public class NameLabelMixin {
    //#if MC >= 1.21.2
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
    private void zorza$hide(LivingEntity e, double dist, CallbackInfoReturnable<Boolean> cir) {
    //#else
    //$$ @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    //$$ private void zorza$hide(LivingEntity e, CallbackInfoReturnable<Boolean> cir) {
    //#endif
        if (Modules.NICK_HIDER != null && Modules.NICK_HIDER.enabled && Modules.NICK_HIDER.others.value
                && e instanceof PlayerEntity && e != MinecraftClient.getInstance().player) cir.setReturnValue(false);
    }
}
