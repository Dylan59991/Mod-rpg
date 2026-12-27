"""Cross-check the packaged Citadel catalogues using only the standard library."""
from pathlib import Path
import json
import struct
import zlib

root = Path(__file__).resolve().parents[1] / 'src/main/resources'
assets = root / 'assets/starling'
data = root / 'data/starling'


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def png(path, size=None):
    raw = path.read_bytes()
    assert raw.startswith(b'\x89PNG\r\n\x1a\n'), path
    if size:
        assert struct.unpack_from('>II', raw, 16) == size, path
    i = 8
    while i < len(raw):
        n = struct.unpack_from('>I', raw, i)[0]
        chunk = raw[i + 4:i + 8 + n]
        assert zlib.crc32(chunk) == struct.unpack_from('>I', raw, i+8+n)[0], path
        i += n+12


items, blocks = [read(root / f'citadel/{key}.json') for key in ('items', 'blocks')]
assert len(items) == 50 and len(blocks) == 52 and len(set(items+blocks)) == 102
assert not set(read(root / 'battlepass/items.json')).intersection(items+blocks)
fr, en = [read(root / f'assets/starling_void/lang/{lang}.json') for lang in ('fr_fr', 'en_us')]
assert fr.keys() == en.keys()
for n, key in enumerate(items, 1):
    assert f'item.starling.{key}' in fr
    model = read(assets / f'models/item/{key}.json')
    assert model['textures']['layer0'] == f'starling:item/void/i{n}'
    png(assets / f'textures/item/void/i{n}.png', (32, 32))
    png(assets / f'textures/gui/void/i{n}.png', (72, 72))
for n, key in enumerate(blocks, 1):
    assert f'block.starling.{key}' in fr
    read(assets / f'models/block/{key}.json')
    read(assets / f'models/item/{key}.json')
    state = read(assets / f'blockstates/{key}.json')
    for variants in state['variants'].values():
        for variant in variants if isinstance(variants, list) else [variants]:
            model = variant['model'].removeprefix('starling:')
            assert (assets / f'models/{model}.json').is_file(), model
    assert read(data / f'loot_tables/blocks/{key}.json')['pools']
    for suffix in ('', '_top'):
        path = assets / f'textures/block/void/b{n}{suffix}.png'
        meta = path.with_suffix('.png.mcmeta')
        png(path, (16, 32 if meta.exists() else 16))
        if meta.exists():
            assert read(meta)['animation']['frametime'] > 0
for n in range(1,31):
    png(assets / f'textures/entity/void/r{n}.png', (64,64))
for n in range(11,19):
    png(assets / f'textures/models/armor/void_{n}.png', (64,32))
for prefix,count in [('page',15),('zone',15),('lore',15),('npc',12),('role',12),
                     ('boss',18),('hidden',25),('achievement',10),('event',7),('talk',12),('detail',50)]:
    for n in range(1,count+1):
        assert fr[f'vc.{prefix}{n}'] and en[f'vc.{prefix}{n}']
for sound in ['void_ambient','void_battle','void_chime']:
    assert read(assets / 'sounds.json')[sound]['sounds']
    assert (assets / f'sounds/{sound}.ogg').read_bytes().startswith(b'OggS')
assert read(root / 'data/starlingrpg/dimension/void.json')['generator']['type']=='starlingrpg:void_citadel'
print(f'OK: {len(items)} items, {len(blocks)} blocks, {len(fr)} FR/EN keys, 30 skins, 8 armor layers, 3 Ogg files')
