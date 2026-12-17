# chatbar

Client-side Fabric mod for Minecraft Java 1.21.4, 1.21.11, 26.2, 26.3 and 26.4. Install Fabric Loader, Mod Menu and its dependencies, then put the matching chatbar jar in your mods folder.

Open **Mods → chatbar → Configure → Edit position**. Drag the full-width bar up or down. Esc saves and returns to settings. Toggle messages above or below the bar, then click Done. Reset restores 48% height and messages above. No keybind is registered.

The new layout applies while typing. Closed chat stays in its usual HUD location. Settings are saved in `config/chatbar.properties`.

Build with JDK 25, Python 3.10+ and curl. Run `python3 build.py 26.2` from the repository root with your desired version. This downloads compile dependencies, compiles the client mod, runs layout assertions, checks mixin loading through Fabric and writes `build/26.2/chatbar-26.2.jar`. The loading check runs without a game window. It does not exercise the interactive UI.
