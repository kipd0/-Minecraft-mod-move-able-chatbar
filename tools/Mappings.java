import java.nio.file.Path;
import java.util.Map;
import net.fabricmc.mappingio.*;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import net.fabricmc.mappingio.adapter.*;
import net.fabricmc.mappingio.format.MappingFormat;

// Join Mojang names with Fabric's runtime names via the obfuscated client namespace.
class Mappings {
    public static void main(String[] args) throws Exception {
        var tree = new MemoryMappingTree();
        MappingReader.read(Path.of(args[0]), tree);
        var rename = new MappingNsRenamer(tree, Map.of("target", "official", "source", "named"));
        MappingReader.read(Path.of(args[1]), MappingFormat.PROGUARD_FILE, new MappingSourceNsSwitch(rename, "target"));
        try (var out = MappingWriter.create(Path.of(args[2]), MappingFormat.TINY_2_FILE)) {
            tree.accept(out);
        }
    }
}
