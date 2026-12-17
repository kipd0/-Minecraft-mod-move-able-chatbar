package chatbar;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import static chatbar.Settings.current;

public final class Menu implements ModMenuApi {
    @Override public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return Options::new;
    }

    private static class Options extends Screen {
        final Screen parent;
        Options(Screen parent) {
            super(Component.literal("chatbar"));
            this.parent = parent;
        }

        private Component side() {
            return Component.literal("Messages " + (current.below() ? "below" : "above") + " chat bar");
        }

        @Override protected void init() {
            int x = width / 2 - 100, y = height / 2 - 40;
            addRenderableWidget(Button.builder(Component.literal("Edit position"), b ->
                    minecraft.gui.setScreen(new Editor(this))).bounds(x, y, 200, 20).build());
            Button toggle = addRenderableWidget(Button.builder(side(), b -> {
                current = new Layout(current.position(), !current.below());
                b.setMessage(side());
            }).bounds(x, y + 24, 200, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
                current = Layout.DEFAULT;
                toggle.setMessage(side());
            }).bounds(x, y + 48, 200, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                    .bounds(x, y + 78, 200, 20).build());
        }

        @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float tick) {
            super.extractRenderState(g, x, y, tick);
            g.centeredText(font, title, width / 2, height / 2 - 64, -1);
        }

        @Override public void onClose() {
            Settings.save();
            minecraft.gui.setScreen(parent);
        }
    }

    private static final class Editor extends Options {
        private boolean dragging;
        private double offset;

        Editor(Screen parent) { super(parent); }
        @Override protected void init() {}

        @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float tick) {
            int top = current.top(height);
            int hint = top < height / 2 ? height - 26 : 18;
            g.centeredText(font, "Drag the bar up or down   •   Esc to save", width / 2, hint, -1);
            int line = current.below() ? top + 16 : top - 14;
            g.fill(2, line, 110, line + 10, 0x88000000);
            g.text(font, "<Alex> Hello!", 4, line + 1, -1);
            g.fill(2, top, width - 2, top + 12, 0xCB000000);
            g.text(font, "Type a message here_", 4, top + 2, dragging ? 0xFF80FFFF : -1);
        }

        @Override public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
            offset = event.y() - current.top(height);
            return dragging = event.button() == 0 && offset >= 0 && offset < 12;
        }

        @Override public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
            if (dragging) current = current.move(event.y() - offset, height);
            return dragging;
        }

        @Override public boolean mouseReleased(MouseButtonEvent event) {
            dragging = false;
            return true;
        }
    }
}
