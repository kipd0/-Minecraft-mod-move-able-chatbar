"""Run with Python 3.10+, curl and JDK 25 on PATH."""
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys

version = sys.argv[1] if len(sys.argv) > 1 else '26.2'
menus = {'26.2': '20.0.5', '26.3': '21.0.3', '26.4': '22.0.0-rc.1',
         '1.21.4': '13.0.4', '1.21.11': '17.0.1'}
menu = menus[version]
root = Path('build') / version
cache = root / 'deps'
cache.mkdir(parents=True, exist_ok=True)


def download(name, url, sha=None):
    path = cache / name
    if not path.exists() or (sha and hashlib.sha1(path.read_bytes()).hexdigest() != sha):
        subprocess.run(['curl', '-fsSL', '--retry', '3', url, '-o', path], check=True)
        if sha and hashlib.sha1(path.read_bytes()).hexdigest() != sha:
            raise ValueError(f'Invalid checksum for {path}')
    return path


manifest = json.loads(download('versions.json', 'https://piston-meta.mojang.com/mc/game/version_manifest_v2.json').read_text())
entry = next(x for x in manifest['versions'] if x['id'] == version)
game = json.loads(download('game.json', entry['url'], entry['sha1']).read_text())
client = game['downloads']['client']
jar = download('client.jar', client['url'], client['sha1'])
libs = [jar]
for lib in game['libraries']:
    name = lib['name'].split(':')[1]
    if name in ('brigadier', 'datafixerupper', 'joml', 'slf4j-api', 'gson', 'guava', 'authlib', 'jspecify'):
        artifact = lib['downloads']['artifact']
        libs.append(download(name + '.jar', artifact['url'], artifact['sha1']))
runtime = libs.copy()
profile = json.loads(download('loader.json', f'https://meta.fabricmc.net/v2/versions/loader/{version}/0.20.1/profile/json').read_text())
for lib in profile['libraries']:
    group, name, release = lib['name'].split(':')
    if group == 'org.ow2.asm' or name in ('fabric-loader', 'sponge-mixin'):
        url = lib['url'] + group.replace('.', '/') + f'/{name}/{release}/{name}-{release}.jar'
        dep = download(name + '.jar', url, lib.get('sha1'))
        runtime.append(dep)
        libs.append(dep)
mod = json.loads(download('menu.json', 'https://api.modrinth.com/v2/project/modmenu/version').read_text())
file = next(x for x in mod if x['version_number'] == menu)['files'][0]
libs.append(download('modmenu.jar', file['url'], file['hashes']['sha1']))

classes = root / 'classes'
if classes.exists():
    shutil.rmtree(classes)
shutil.copytree('resources', classes)
metadata = classes / 'fabric.mod.json'
data = json.loads(metadata.read_text())
data['depends']['minecraft'] = version
metadata.write_text(json.dumps(data, indent=2))
source = root / 'src'
shutil.copytree('src', source, dirs_exist_ok=True)
ui = source / 'chatbar/Menu.java'
if version == '26.4':
    ui.write_text(ui.read_text().replace(', int x, int y, float tick', '').replace('g, x, y, tick', 'g'))
old = version.startswith('1.')
if old:
    import legacy
    remap = legacy.prepare(version, cache, game, download, libs)
    legacy.adapt(version, source)
sources = list(source.rglob('*.java'))
subprocess.run(['javac', '-proc:none', '--release', str(game['javaVersion']['majorVersion']),
                '-cp', os.pathsep.join(map(str, libs)), '-d', classes, *sources], check=True)
subprocess.run(['javac', '-cp', classes, '-d', root, 'test/LayoutTest.java'], check=True)
subprocess.run(['java', '-ea', '-cp', os.pathsep.join(map(str, [root, classes])), 'chatbar.LayoutTest'], check=True)
output = root / f'chatbar-{version}.jar'
subprocess.run(['jar', 'cf', root / 'named.jar' if old else output, '-C', classes, '.'], check=True)
if old:
    remap(root / 'named.jar', output, 'named', 'intermediary', libs[0], '--mixin')
    runtime.append(cache / 'intermediary.jar')
smoke = root / 'smoke'
mods = smoke / 'mods'
mods.mkdir(parents=True, exist_ok=True)
shutil.copy(output, mods)
runner = root / 'runner'
subprocess.run(['javac', '-cp', cache / 'fabric-loader.jar', '-d', runner, 'test/Smoke.java'], check=True)
cp = os.pathsep.join(str(p.resolve()) for p in [runner, *runtime])
subprocess.run(['java', '-cp', cp, 'Smoke', version], cwd=smoke, check=True)
print(output)
