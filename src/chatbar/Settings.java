package chatbar;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Settings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatbar.properties");
    public static Layout current = read();

    private static Layout read() {
        Properties data = new Properties();
        if (Files.exists(FILE)) {
            try (var in = Files.newInputStream(FILE)) {
                data.load(in);
                return new Layout(Double.parseDouble(data.getProperty("position", "0.48")),
                        Boolean.parseBoolean(data.getProperty("below")));
            } catch (IOException | IllegalArgumentException ex) {
                System.err.println("[chatbar] Cannot read settings " + ex);
            }
        }
        return Layout.DEFAULT;
    }

    static void save() {
        Properties data = new Properties();
        data.setProperty("position", Double.toString(current.position()));
        data.setProperty("below", Boolean.toString(current.below()));
        try (var out = Files.newOutputStream(FILE)) {
            data.store(out, "chatbar");
        } catch (IOException ex) {
            System.err.println("[chatbar] Cannot save settings " + ex);
        }
    }
}
