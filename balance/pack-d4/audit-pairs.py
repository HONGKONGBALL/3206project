"""Join release pair receipts by option and seed and attach corrected verdicts to the reproduced screens."""
import csv
import gzip
import sys
from collections import defaultdict
from pathlib import Path

old = Path("balance/pack-d3")
fresh, screens, output = map(Path, sys.argv[1:])
output.mkdir(exist_ok=True, parents=True)


def read(path):
    with (gzip.open(path, "rt") if path.suffix == ".gz" else path.open()) as stream:
        return list(csv.DictReader(stream, delimiter="\t"))


def write(path, rows):
    with path.open("w") as stream:
        writer = csv.DictWriter(stream, list(rows[0]), delimiter="\t", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)


def keyed(rows, *columns):
    indexed = {tuple(r[k] for k in columns): r for r in rows}
    assert len(indexed) == len(rows)
    return indexed


original = keyed(read(old / "pairs.tsv.gz"), "option", "seed")
corrected = keyed(read(fresh / "pairs.tsv"), "option", "seed")
assert original.keys() == corrected.keys() and len(corrected) == 1260
summaries = {r["option"]: r for r in read(fresh / "summary.tsv")}
changed = []
for prior in read(old / "paired-summary.tsv"):
    option = prior["option"]
    counts = defaultdict(int)
    seeds = []
    for (name, seed), row in corrected.items():
        if option != name:
            continue
        other = original[name, seed]
        for prefix in ("hold_", "take_"):
            counts[prefix] += any(row[k] != other[k] for k in row if k.startswith(prefix))
        counts["outcomes"] += any(row["hold_" + k] != other["hold_" + k] for k in ("result","floor","waves","leaks","lives"))
        counts["decisions"] += row["decision"] != other["decision"]
        if row != other:
            seeds.append(seed)
    if seeds or int(prior["pairs"]):
        changed.append(dict(option=option, pairs=len([1 for name, seed in corrected if name == option]),
                            changedHolds=counts["hold_"], changedTakes=counts["take_"],
                            changedHoldGameplay=counts["outcomes"], changedDecisions=counts["decisions"],
                            oldVerdict=prior["verdict"], newVerdict=summaries[option]["verdict"],
                            changedSeeds=",".join(seeds)))
write(output / "pair-changes.tsv", changed)
for name in ("acceptance-screen.tsv", "extended-screen.tsv"):
    rows = read(screens / name)
    for row in rows:
        row["verdict"] = summaries[row["option"]]["verdict"]
        assert int(row["forks"]) == int(summaries[row["option"]]["pairs"])
    write(output / name, rows)
