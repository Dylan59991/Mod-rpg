"""Verify the NBT structures emitted by tools/export-citadel.sh with seed 41."""
import csv
import gzip
import struct
import sys
from pathlib import Path


def verify(path, count):
    payload = gzip.decompress(path.read_bytes())
    header = (b'\x0a\0\0\x03\0\x0bDataVersion' + struct.pack('>i', 3465)
              + b'\x09\0\x04size\x03' + struct.pack('>iiii', 3, 16, 32, 16))
    assert payload.startswith(header), path
    palette, records = payload.split(b'\x09\0\x06blocks\x0a')
    assert palette.count(b'\x08\x00\x04Name') == 58, path
    assert struct.unpack_from('>i', records)[0] == count, path
    end = b'\x09\0\x08entities\x0a\0\0\0\0\0'
    assert records.endswith(end), path
    positions = set()
    for pos, x, y, z, tag, state, zero in struct.iter_unpack('>11siii8siB', records[4:-len(end)]):
        assert pos == b'\x09\0\x03pos\x03\0\0\0\x03' and tag == b'\x03\0\x05state', path
        assert 0 <= state < 58 and zero == 0, path
        assert 0 <= x < 16 and 0 <= y < 32 and 0 <= z < 16, path
        assert (x, y, z) not in positions, path
        positions.add((x, y, z))
    assert len(positions) == count, path


def main(directory):
    total = 0
    files = set()
    with (directory / 'manifest.csv').open(encoding='utf-8', newline='') as stream:
        for row in csv.DictReader(stream):
            x, y, z, count = [int(row[k]) for k in ('x', 'y', 'z', 'blocks')]
            assert x % 16 == y % 32 == z % 16 == 0
            assert -256 <= x < 256 and -256 <= z < 256 and 0 <= y < 256
            name = f'void_{x // 16}_{y // 32}_{z // 16}.nbt'
            assert name == row['file'] and name not in files
            files.add(name)
            verify(directory / name, count)
            total += count
    assert files == {file.name for file in directory.glob('*.nbt')}
    assert len(files) == 2164 and total == 4885899
    print(f'OK: {len(files)} NBT structures, {total} unique block positions')


if __name__ == '__main__':
    if not __debug__ or len(sys.argv) != 2:
        sys.exit('Usage: python3 tools/check-citadel-export.py <export directory>')
    main(Path(sys.argv[1]))
