package chatbar.mixin;

import chatbar.Settings;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandSuggestions.class)
abstract class SuggestionsMixin {
    @Redirect(method = {"showSuggestions", "extractUsage"}, require = 2,
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/Screen;height:I"))
    private int chatbar$height(Screen screen) {
        return screen instanceof ChatScreen ? Settings.current.top(screen.height) + 14 : screen.height;
    }
}
