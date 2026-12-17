package chatbar.mixin;

import chatbar.Settings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChatComponent.class)
abstract class MessagesMixin {
    @Shadow public abstract boolean isChatFocused();
    @Shadow public abstract int getLinesPerPage();
    @Shadow protected abstract double getScale();
    @Shadow protected abstract int getLineHeight();

    @Inject(method = "getLinesPerPage", at = @At("RETURN"), cancellable = true)
    private void chatbar$limit(CallbackInfoReturnable<Integer> result) {
        if (isChatFocused()) {
            int height = Minecraft.getInstance().gui.screen().height;
            result.setReturnValue(Settings.current.lines(height, result.getReturnValue(), getScale() * getLineHeight()));
        }
    }

    // Both rendering and clickable text collection use this margin.
    @ModifyConstant(method = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V", constant = @Constant(intValue = 40))
    private int chatbar$margin(int original) {
        if (!isChatFocused()) return original;
        int height = Minecraft.getInstance().gui.screen().height;
        return height - Settings.current.bottom(height, getLinesPerPage(), getScale() * getLineHeight());
    }
}
