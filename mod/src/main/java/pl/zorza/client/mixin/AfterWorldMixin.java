package pl.zorza.client.mixin;

import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zaraz po narysowaniu świata (przed ręką): efekty grafiki, a w 1.21.9 także efekty w świecie (Fabric API nie ma tam zdarzenia). */
@Mixin(GameRenderer.class)
public class AfterWorldMixin {
    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;render", shift = At.Shift.AFTER))
    private void zorza$after(CallbackInfo ci) {
        //#if MC >= 1.21.9 && MC < 1.21.10
        //$$ var mc = net.minecraft.client.MinecraftClient.getInstance();
        //$$ if (mc.world != null && mc.player != null) {
        //$$     var cam = mc.gameRenderer.getCamera();
        //$$     var mv = com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
        //$$     mv.pushMatrix();
        //$$     mv.rotate(new org.joml.Quaternionf(cam.getRotation()).conjugate());
        //$$     pl.zorza.client.ZorzaClient.world(new pl.zorza.client.compat.WorldCtx(cam, pl.zorza.client.compat.Gfx.frameDelta(mc)));
        //$$     mv.popMatrix();
        //$$ }
        //#endif
        pl.zorza.client.fx.PostFx.run();
    }
}
