"""Minecraft 1.21 uses obfuscated clients and Fabric intermediary names."""
from zipfile import ZipFile
import subprocess


def prepare(version, cache, game, download, libs):
    tiny = download('tiny.jar', 'https://maven.fabricmc.net/net/fabricmc/tiny-remapper/0.12.3/tiny-remapper-0.12.3-fat.jar',
                    'b79b15fadacb745ca29fdda16486851af71cb2f1')
    mappings = game['downloads']['client_mappings']
    mojang = download('mojang.map', mappings['url'], mappings['sha1'])
    fabric = download('intermediary.jar', f'https://maven.fabricmc.net/net/fabricmc/intermediary/{version}/intermediary-{version}-v2.jar')
    joined = cache / 'joined.tiny'
    if not joined.exists():
        with ZipFile(fabric) as z:
            source = z.extract('mappings/mappings.tiny', cache)
        subprocess.run(['java', '-cp', tiny, 'tools/Mappings.java', source, mojang, joined], check=True)

    def remap(source, output, start, end, *args):
        subprocess.run(['java', '-jar', tiny, source, output, joined, start, end, *args], check=True)

    for index, namespace in [(0, 'official'), (-1, 'intermediary')]:
        target = cache / ('named-' + libs[index].name)
        if not target.exists():
            remap(libs[index], target, namespace, 'named', '--ignoreConflicts')
        libs[index] = target
    return remap


def adapt(version, source):
    for path in source.rglob('*.java'):
        code = (path.read_text().replace('GuiGraphicsExtractor', 'GuiGraphics')
                .replace('extractRenderState', 'render').replace('extractUsage', 'renderUsage')
                .replace('g.centeredText(', 'g.drawCenteredString(').replace('g.text(', 'g.drawString(')
                .replace('minecraft.gui.setScreen', 'minecraft.setScreen')
                .replace('getInstance().gui.screen()', 'getInstance().screen'))
        code = code.replace('render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V', 'render')
        if version == '1.21.4':
            code = (code.replace('import net.minecraft.client.input.MouseButtonEvent;', '')
                    .replace('MouseButtonEvent event, boolean twice', 'MouseButtonEvent event')
                    .replace('MouseButtonEvent event', 'double x, double y, int button')
                    .replace('event.y()', 'y').replace('event.button()', 'button'))
            if path.name == 'MessagesMixin.java':
                code = code.rstrip()[:-1] + """
    @ModifyConstant(method = {"handleChatQueueClicked", "screenToChatY"},
            constant = @Constant(doubleValue = 40.0), require = 2)
    private double chatbar$clickMargin(double original) {
        return chatbar$margin((int)original);
    }
}
"""
        elif path.name == 'MessagesMixin.java':
            # Select the internal renderer shared by drawing and hit testing.
            code = code.replace('method = "render"', 'method = "render(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IIZ)V"')
        path.write_text(code)
