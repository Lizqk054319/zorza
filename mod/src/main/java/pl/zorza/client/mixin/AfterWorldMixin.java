package pl.zorza.client.mixin;

import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zaraz po narysowaniu świata (przed ręką): efekty grafiki, a w 1.21.9 także efekty w świecie (Fabric API nie ma tam zdarzenia). */
@Mixin(GameRenderer.class)
public class AfterWorldMixin {
    //#if MC >= 1.21.9
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render";
    //#elseif MC >= 1.21.6
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V";
    //#elseif MC >= 1.21.4
    private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V";
    //#elseif MC >= 1.21.2
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V";
    //#elseif MC >= 1.21
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V";
    //#elseif MC >= 1.20.5
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(FJZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V";
    //#else
    //$$ private static final String RENDER = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/math/MatrixStack;FJZLnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/GameRenderer;Lnet/minecraft/client/render/LightmapTextureManager;Lorg/joml/Matrix4f;)V";
    //#endif

    @Inject(method = "renderWorld", at = @At(value = "INVOKE", target = RENDER, shift = At.Shift.AFTER))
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
