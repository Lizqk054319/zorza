//#file-if MC >= 1.21.9 && MC < 1.21.10
package pl.zorza.client.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.zorza.client.ZorzaClient;
import pl.zorza.client.compat.Gfx;
import pl.zorza.client.compat.WorldCtx;

/** 1.21.9: Fabric API nie ma zdarzenia rysowania świata, więc podpinamy się zaraz po nim. */
@Mixin(GameRenderer.class)
public class WorldEventMixin {
    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/WorldRenderer;render", shift = At.Shift.AFTER))
    private void zorza$world(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;
        var cam = mc.gameRenderer.getCamera();
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.rotate(new Quaternionf(cam.getRotation()).conjugate());
        ZorzaClient.world(new WorldCtx(cam, Gfx.frameDelta(mc)));
        mv.popMatrix();
    }
}
