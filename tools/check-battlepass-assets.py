"""Static checks independent of Forge. Run from any working directory with Python 3."""
import json
from pathlib import Path
from struct import unpack

R = Path(__file__).resolve().parents[1] / 'src/main/resources'
A = R / 'assets/starling'
D = R / 'data/starling'


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def png(name, size):
    raw = (A / 'textures' / (name + '.png')).read_bytes()
    assert raw.startswith(b'\x89PNG\r\n\x1a\n') and unpack('>II', raw[16:24]) == size, name
    if name.startswith('item/'):
        assert raw[25] == 6, name


if not __debug__:
    raise RuntimeError("Run with assertions enabled")
for path in R.rglob('*.json'):
    load(path)
ids = load(R / 'battlepass/items.json')
assert len(ids) == len(set(ids)) == 50
locales = [load(R / f'assets/starling_battlepass/lang/{code}.json') for code in ('fr_fr', 'en_us')]
assert locales[0].keys() == locales[1].keys()
assert set(load(R / 'battlepass/collections.json')['complete']) == set(ids)
assert load(D / 'tags/items/battlepass.json')['values'] == ['starling:' + i for i in ids]
for number, item in enumerate(ids, 1):
    model = load(A / f'models/item/{item}.json')
    kind = 'block' if 23 <= number <= 30 else 'item'
    assert all(lang[f'{kind}.starling.{item}'] for lang in locales)
    if kind == 'item':
        assert model['textures']['layer0'] == 'starling:item/' + item
        png('item/' + item, (32, 32))
    else:
        state = load(A / f'blockstates/{item}.json')
        assert state['variants']['']['model'] == model['parent'] == 'starling:block/' + item
        for tex in load(A / f'models/block/{item}.json')['textures'].values():
            png(tex.split(':')[1], (16, 16))
        drop = load(D / f'loot_tables/blocks/{item}.json')['pools'][0]['entries'][0]['name']
        assert drop in ['starling:' + i for i in ids]
for suit in ('seasonal', 'draconic', 'eternal'):
    for layer in (1, 2):
        png(f'models/armor/{suit}_layer_{layer}', (64, 32))
print('OK: 50 models, 8 blockstates and loot tables, 6 armour layers, FR/EN keys, JSON')
