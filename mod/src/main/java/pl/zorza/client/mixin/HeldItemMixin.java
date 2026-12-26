package pl.zorza.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.zorza.client.Modules;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    //#if MC >= 1.21.9
    //$$ // 1.21.9+: renderItem rysuje przez kolejkę poleceń – wystarczy nazwa metody (wołana jest tylko jedna wersja)
    //$$ private static final String RENDER_ITEM = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem";
    //#elseif MC >= 1.21.5
    //$$ private static final String RENDER_ITEM = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    //#elseif MC >= 1.21.2
    private static final String RENDER_ITEM = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    //#else
    //$$ private static final String RENDER_ITEM = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";
    //#endif

    @Inject(method = "renderFirstPersonItem", at = @At(value = "INVOKE",
            target = RENDER_ITEM))
    private void zorza$viewModel(CallbackInfo ci, @Local(argsOnly = true) AbstractClientPlayerEntity player,
                                 @Local(argsOnly = true) Hand hand, @Local(argsOnly = true) MatrixStack matrices,
                                 @Local(argsOnly = true) net.minecraft.item.ItemStack stack) {
        boolean main = hand == Hand.MAIN_HAND;
        Arm arm = main ? player.getMainArm() : player.getMainArm().getOpposite();
        if (Modules.VIEW_MODEL != null && Modules.VIEW_MODEL.enabled
                && (!Modules.VIEW_MODEL.onlySwords.value || net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_sword"))) Modules.VIEW_MODEL.apply(matrices, main, arm == Arm.RIGHT);
        if (Modules.MINI_ITEMS != null && Modules.MINI_ITEMS.enabled) Modules.MINI_ITEMS.apply(matrices, arm == Arm.RIGHT);
    }

    /** Knife: zamiast miecza rysujemy nóż (ta sama animacja, ViewModel też działa). */
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void zorza$knife(CallbackInfo ci, @Local(argsOnly = true) AbstractClientPlayerEntity player, @Local(argsOnly = true) Hand hand,
                             @Local(argsOnly = true) MatrixStack matrices, @Local(argsOnly = true) net.minecraft.item.ItemStack stack,
                             @Local(argsOnly = true, ordinal = 2) float swing, @Local(argsOnly = true, ordinal = 3) float equip) {
        if (Modules.KNIFE == null || !Modules.KNIFE.replaces(stack)) return;
        ci.cancel();
        boolean main = hand == Hand.MAIN_HAND;
        boolean right = (main ? player.getMainArm() : player.getMainArm().getOpposite()) == Arm.RIGHT;
        matrices.push();
        if (Modules.VIEW_MODEL != null && Modules.VIEW_MODEL.enabled) Modules.VIEW_MODEL.apply(matrices, main, right);
        Modules.KNIFE.drawHand(matrices, right, swing, equip);
        matrices.pop();
    }
}
