"""Apply both v2.13 referral rules at the acceptance and diagnostic seed ceilings."""
import csv
import importlib.util
import sys
from dataclasses import replace
from pathlib import Path

# Reuse the historical screen's independent count, threshold and seed-range checks.
spec = importlib.util.spec_from_file_location("screens", "balance/pack-d3/release/screens.py")
screens = importlib.util.module_from_spec(spec)
spec.loader.exec_module(screens)
output = Path(sys.argv[1])
main = screens.cohort(output / "main.tsv", range(200))
extra = screens.cohort(output / "supplemental.tsv", range(200, 6200))
old = Path("balance/pack-d4")
fixed = set((old / "suspects.txt").read_text().strip().split(","))
suspects = fixed.copy()
for cap, name in [(2199, "acceptance-screen"), (6199, "extended-screen")]:
    rows = []
    for prior in screens.read(old / (name + ".tsv")):
        option = prior["option"]
        first = screens.Counts()
        for _, won, offers, picks in main:
            if option in offers:
                first.add(option in picks, won)
        combined = replace(first)
        last = 199
        for seed, won, offers, picks in extra:
            if seed > cap or combined.complete():
                break
            last = seed
            if option in offers:
                combined.add(option in picks, won)
        row = dict(option=option, seedCap=cap, lastScreenedSeed=last)
        for field in vars(first):
            row["main_" + field] = getattr(first, field)
            row["extra_" + field] = getattr(combined, field) - getattr(first, field)
        grounds = []
        for window, count in [("main", first), ("combined", combined)]:
            for label, value in [("adoption", count.adoption()), ("rate gap", count.rates())]:
                if value == "refer":
                    grounds.append(window + " " + label)
        if grounds and option != "STANDARD":
            suspects.add(option)
        row.update(winningTakes=combined.take_wins, eligibleWins=combined.wins,
                   mainAdoption=first.adoption(), mainRateGap=first.rates(),
                   combinedAdoption=combined.adoption(), combinedRateGap=combined.rates(),
                   screenTriggers=", ".join(grounds), registered=option in fixed,
                   fixtureLabel=prior["fixtureLabel"], statManifest=prior["statManifest"])
        rows.append(row)
    with (output / (name + ".tsv")).open("w") as stream:
        writer = csv.DictWriter(stream, rows[0], delimiter="\t", lineterminator="\n")
        writer.writeheader()
        writer.writerows(rows)
print(",".join(sorted(suspects)))
