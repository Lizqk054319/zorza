package pl.zorza.client.mixin;

import net.minecraft.text.TextVisitFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pl.zorza.client.Modules;

/** Nick Hider: twój nick w każdym napisie w grze (tylko u ciebie). */
@Mixin(TextVisitFactory.class)
public class TextFilterMixin {
    @ModifyVariable(method = "visitFormatted(Ljava/lang/String;ILnet/minecraft/text/Style;Lnet/minecraft/text/Style;Lnet/minecraft/text/CharacterVisitor;)Z",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static String zorza$nick(String text) {
        return Modules.NICK_HIDER == null ? text : Modules.NICK_HIDER.filter(text);
    }
}
