import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.impl.launch.knot.Knot;

// Start Fabric without starting the game loop or opening a window.
public class Smoke {
    public static void main(String[] args) throws Exception {
        var loader = new Knot(EnvType.CLIENT).init(new String[]{"--version", args[0], "--gameDir", "."});
        if (!FabricLoader.getInstance().isModLoaded("chatbar")) {
            throw new IllegalStateException("Fabric did not discover chatbar");
        }
        String[] targets = args[0].startsWith("26")
                ? new String[]{"client.gui.screens.ChatScreen", "client.gui.components.ChatComponent",
                               "client.gui.components.CommandSuggestions"}
                : new String[]{"class_408", "class_338", "class_4717"};
        for (String name : targets) {
            Class.forName("net.minecraft." + name, false, loader);
        }
        Class.forName("chatbar.Menu$Editor", false, loader);
        System.out.println("Fabric mixin loading passed for " + args[0]);
    }
}
