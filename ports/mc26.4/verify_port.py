"""Read-only artifact and actual Minecraft bytecode verification; run after build."""
import hashlib
import json
from pathlib import Path
import re
import struct
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parent
GAME = Path('C:/Users/Administrator/.gradle/caches/fabric-loom/26.4/minecraft-merged.jar')
JAR = ROOT / 'build/libs/yogurgui-1.0.32+mc26.4.jar'
TARGETS = {
    'InGameHudMixin': 'net.minecraft.client.gui.Hud',
    'StatusEffectHudMixin': 'net.minecraft.client.gui.Hud',
    'PlayerListHudMixin': 'net.minecraft.client.gui.components.PlayerTabOverlay',
    'BossBarHudMixin': 'net.minecraft.client.gui.components.BossHealthOverlay',
}

def javap(path, name, *flags):
    return subprocess.check_output(['javap', '-J-Dfile.encoding=UTF-8', '-J-Dstdout.encoding=UTF-8', '-p', *flags, '-classpath', str(path), name], text=True, encoding='utf-8')

with zipfile.ZipFile(JAR) as jar:
    assert jar.testzip() is None
    meta = json.loads(jar.read('fabric.mod.json'))
    assert meta['id'] == 'yogurgui' and meta['version'] == '1.0.32+mc26.4'
    assert meta['depends']['minecraft'] == '=26.4' and meta['depends']['java'] == '>=25'
    mixins = json.loads(jar.read('yogurgui.mixins.json'))
    assert mixins['required'] and mixins['compatibilityLevel'] == 'JAVA_25'
    assert mixins['injectors']['defaultRequire'] == 1
    assert set(TARGETS).issubset(set(mixins['client']))
    assert 'AppleSkinHudOverlayHandlerMixin' in mixins['client']
    for name in ('LICENSE', 'LICENSE-ArmorHUD'):
        license_text = jar.read(name).decode()
        assert 'Permission is hereby granted' in license_text
    assert 'BerdinskiyBear' in jar.read('LICENSE-ArmorHUD').decode()
    classes = [name for name in jar.namelist() if name.endswith('.class')]
    for name in classes:
        assert struct.unpack('>H', jar.read(name)[6:8])[0] == 69, name
    print(f'PASS metadata, ZIP integrity, licenses, {len(classes)} Java 25 classes')

checks = 0
for mixin, target in TARGETS.items():
    compiled = javap(JAR, 'com.yogur.gui.mixin.' + mixin, '-v')
    game = javap(GAME, target, '-c')
    declarations = list(re.finditer(r'^  (?:public|private|protected)[^\n]*? ([\w$]+)\([^\n]*\);\r?$', game, re.M))
    bodies = {}
    for i, match in enumerate(declarations):
        end = declarations[i + 1].start() if i + 1 < len(declarations) else len(game)
        bodies.setdefault(match[1], []).append(game[match.end():end])
    annotations = re.findall(r'org\.spongepowered\.asm\.mixin\.injection\.(?:Inject|Redirect|ModifyArg)\(\n(.*?)\n        \)', compiled, re.S)
    assert annotations, mixin
    for annotation in annotations:
        assert 'require=1' in annotation, (mixin, annotation)
        methods = re.search(r'method=\[([^\]]+)\]', annotation)
        assert methods, annotation
        invoke = re.search(r'target="L([^;]+);([^\"]+)"', annotation)
        for method in re.findall(r'"([^\"]+)"', methods[1]):
            assert method in bodies, (target, method)
            if invoke:
                owner, member = invoke.groups()
                name, descriptor = member.split('(', 1)
                member_ref = name + ':(' + descriptor
                needle = 'Method ' + ('' if owner == target.replace('.', '/') else owner + '.') + member_ref
                assert any(needle in body for body in bodies[method]), (target, method, owner, member)
            checks += 1
    print('PASS actual bytecode targets:', mixin)
print(f'PASS {checks} required method/invoke targets')
print('SHA256', hashlib.sha256(JAR.read_bytes()).hexdigest())
print('Artifact:', JAR)
