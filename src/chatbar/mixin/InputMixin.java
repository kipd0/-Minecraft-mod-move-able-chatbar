package chatbar.mixin;

import chatbar.Settings;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChatScreen.class)
abstract class InputMixin {
    @Redirect(method = {"init", "extractRenderState"}, require = 3,
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/ChatScreen;height:I"))
    private int chatbar$height(ChatScreen screen) {
        return Settings.current.top(screen.height) + 14;
    }
}
