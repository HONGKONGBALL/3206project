"""Recompute the reported site choices, floor medians and WAV inventory from the build."""
import csv
import statistics
import sys
import wave
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path

cohort = Path(sys.argv[1])
acts = [
    ("Greenwood", ["mill_stream", "old_crossroads"]),
    ("Frostpass", ["frozen_lake", "twin_passes"]),
    ("Cinderlands", ["lava_switchback", "caldera_fork"]),
    ("Summit", ["spire_gate"]),
]
def opening_grid(name: str) -> list[str]:
    lines = (Path("data/maps/climb") / (name + ".txt")).read_text().splitlines()
    if lines[0].startswith("size:"):
        rows = int(lines[0].split()[2])
        return lines[1:1 + rows]
    return lines[:12]


print("act\tBallistaXY\tTeslaXY\tminimumCentres\tsummedCentres")
for act, names in acts:
    grids = [opening_grid(name) for name in names]
    rows, cols = len(grids[0]), len(grids[0][0])
    free = [(x, y) for y in range(rows) for x in range(cols) if all(g[y][x] == "." for g in grids)]
    roads = [[(x, y) for y in range(rows) for x in range(cols) if g[y][x] in "#SB"] for g in grids]

    def rank(pair):
        counts = [sum((x-a)**2 + (y-b)**2 <= radius**2 for x, y in lane)
                  for lane in roads for (a, b), radius in zip(pair, (3.5, 4.0))]
        return min(counts), sum(counts)

    # free is in row/column order for each weapon; max retains the first tie.
    best = max(((a, b) for a in free for b in free if abs(a[0]-b[0])+abs(a[1]-b[1]) == 1), key=rank)
    print(act, *best, *rank(best), sep="\t")

with cohort.open() as f:
    rows = list(csv.DictReader(f, delimiter="\t"))
print("competentDifficulty\tfloor\tentered\tmiddleTicks\tseconds\thalfUpSeconds")
for difficulty, floor in [("SQUIRE", 10), ("WARLORD", 8)]:
    ticks = [int(r["floorTicks"].split(",")[floor-1]) for r in rows
             if r["player"] == "competent" and r["difficulty"] == difficulty and int(r["floor"]) >= floor]
    ticks.sort()
    seconds = Decimal(str(statistics.median(ticks))) / 60
    print(difficulty, floor, len(ticks), ticks[(len(ticks)-1)//2:len(ticks)//2+1], seconds,
          seconds.quantize(Decimal("0.01"), rounding=ROUND_HALF_UP), sep="\t")
print("servedFile\tchannels\tbits\thertz\tframes\tseconds")
for path in sorted(Path("web/assets/music").glob("*.wav")):
    with wave.open(str(path)) as wav:
        print(path, wav.getnchannels(), 8*wav.getsampwidth(), wav.getframerate(), wav.getnframes(),
              round(wav.getnframes()/wav.getframerate(), 3), sep="\t")
