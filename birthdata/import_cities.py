"""Run with Python 3 from birthdata after downloading the three GeoNames extracts."""

from collections import Counter
from gzip import compress
from pathlib import Path
from unicodedata import category, normalize
from zipfile import ZipFile


def key(text):
    chars = (c for c in normalize("NFD", text.lower()) if not category(c).startswith("M"))
    return " ".join("".join(c if c.isalnum() else " " for c in chars).split())


def lookup(filename, column):
    lines = (source / filename).read_text(encoding="utf-8").splitlines()
    return {r[0]: r[column] for line in lines if line and not line.startswith("#")
            for r in [line.split("\t")]}


source = Path("build/geonames")
countries = lookup("countryInfo.txt", 4)
regions = lookup("admin1CodesASCII.txt", 1)
with ZipFile(source / "cities15000.zip") as archive:
    cities = [line.split("\t") for line in archive.read("cities15000.txt").decode().splitlines()]
cities.sort(key=lambda r: (-int(r[14]), int(r[0])))


def label(row):
    region = regions.get(f"{row[8]}.{row[10]}")
    parts = [row[1], region, countries[row[8]]]
    return ", ".join(dict.fromkeys(p for p in parts if p))


counts = Counter(map(label, cities))
output = []
for row in cities:
    place = label(row)
    if counts[place] > 1:
        place += f" ({row[4]}, {row[5]})"
    name = key(row[1])
    aliases = sorted({key(alias) for alias in [row[2], *row[3].split(",")]} - {"", name})
    location = key(f"{place} {row[8]} {row[10]}")
    assert row[17] and name
    output.append("\t".join([name, location, "|".join(aliases), row[1], place, row[4], row[5], row[17]]))

resource = Path("src/main/resources/zoditalis/cities.tsv.gz")
resource.parent.mkdir(parents=True, exist_ok=True)
resource.write_bytes(compress(("\n".join(output) + "\n").encode(), mtime=0))
print(f"{len(output):,} records, {len(set(r[17] for r in cities))} zones")
