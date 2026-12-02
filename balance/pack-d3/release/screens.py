"""Build separate option screens from the main and supplemental BalanceRun TSVs."""
import argparse
import csv
import gzip
from dataclasses import dataclass, replace
from pathlib import Path


def read(path):
    with (gzip.open(path, "rt") if path.suffix == ".gz" else path.open()) as stream:
        return list(csv.DictReader(stream, delimiter="\t"))


@dataclass
class Counts:
    takers: int = 0
    take_wins: int = 0
    decliners: int = 0
    decline_wins: int = 0

    def add(self, took, won):
        if took:
            self.takers += 1
            self.take_wins += won
        else:
            self.decliners += 1
            self.decline_wins += won

    @property
    def wins(self):
        return self.take_wins + self.decline_wins

    def complete(self):
        return min(self.takers, self.decliners, self.wins) >= 30

    def adoption(self):
        if self.wins < 30:
            return f"insufficient evidence (wins {self.wins}/30)"
        if self.take_wins * 10 < self.wins or self.take_wins * 10 > self.wins * 8:
            return "refer"
        return "within band"

    def rates(self):
        short = [f"{group} {getattr(self, group)}/30" for group in ("takers", "decliners")
                 if getattr(self, group) < 30]
        if short:
            return "insufficient evidence (" + ", ".join(short) + ")"
        gap = abs(self.take_wins * self.decliners - self.decline_wins * self.takers)
        return "refer" if gap * 5 >= self.takers * self.decliners else "below threshold"


def cohort(path, expected):
    rows = [(int(r["seed"]), r["result"] == "WIN", set(r["opportunities"].split(",")),
             set(r["picks"].split(","))) for r in read(path)
            if r["player"] == "competent" and r["difficulty"] == "KNIGHT"]
    assert [r[0] for r in rows] == list(expected)
    return rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for arg in ("main", "supplemental", "output"):
        parser.add_argument(arg, type=Path)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    pack = Path("balance/pack-d3")
    main_rows = cohort(args.main, range(200))
    extra = cohort(args.supplemental, range(200, 6200))
    summaries = read(pack / "paired-summary.tsv")
    registered = set((pack / "suspects.txt").read_text().strip().split(","))
    d2 = {r["option"] for r in read(Path("balance/pack-d2/paired-summary.tsv")) if int(r["pairs"])}
    comparisons = {n: read(pack / "iterations" / str(n) / "full-paired-summary.tsv") for n in (2, 3, 4)}
    pairs = read(pack / "pairs.tsv.gz")
    fork_seeds = {r["option"]: [] for r in summaries}
    for r in pairs:
        fork_seeds[r["option"]].append(int(r["seed"]))
    for cap, file in ((2199, "acceptance-screen.tsv"), (6199, "extended-screen.tsv")):
        results = []
        for summary in summaries:
            option = summary["option"]
            first = Counts()
            for seed, won, offered, picks in main_rows:
                if option in offered:
                    first.add(option in picks, won)
            combined = replace(first)
            last = 199
            for seed, won, offered, picks in extra:
                if seed > cap or combined.complete():
                    break
                last = seed
                if option in offered:
                    combined.add(option in picks, won)
            grounds = []
            for window, counts in (("main", first), ("combined", combined)):
                if counts.adoption() == "refer":
                    grounds.append(window + " adoption")
                if counts.rates() == "refer":
                    grounds.append(window + " rate gap")
            origins = []
            if option in d2:
                origins.append("D2 paired")
            for trial, rows in comparisons.items():
                r = next(r for r in rows if r["option"] == option)
                if ("OUTSIDE_BAND" in (r["mainAdoptionStatus"], r["adoptionStatus"])
                        or "GAP_AT_LEAST_20PP" in (r["mainRateStatus"], r["expandedRateStatus"])):
                    origins.append("D3 trial " + str(trial))
            seeds = fork_seeds[option]
            if seeds:
                eligible = [s for s, _, offers, _ in main_rows + extra if option in offers and s <= cap]
                assert seeds == eligible[:30] and len(seeds) == 30
            if cap == 6199:
                assert bool(seeds) == (option != "STANDARD" and (bool(grounds) or option in registered))
                assert combined.take_wins == int(summary["winningTakes"])
                for k, f in (("takers", "Takers"), ("decliners", "Decliners"),
                             ("take_wins", "TakerWins"), ("decline_wins", "DeclinerWins")):
                    assert getattr(first, k) == int(summary["main" + f])
                    assert getattr(combined, k) - getattr(first, k) == int(summary["extra" + f])
            row = dict(option=option, seedCap=cap, lastScreenedSeed=last)
            for k in ("takers", "take_wins", "decliners", "decline_wins"):
                row["main_" + k] = getattr(first, k)
                row["extra_" + k] = getattr(combined, k) - getattr(first, k)
            row.update(winningTakes=combined.take_wins, eligibleWins=combined.wins,
                       mainAdoption=first.adoption(), mainRateGap=first.rates(),
                       combinedAdoption=combined.adoption(), combinedRateGap=combined.rates(),
                       screenTriggers=", ".join(grounds), commonSuspect=option in registered,
                       comparisonOrigins=", ".join(origins), forks=len(seeds),
                       lastForkSeed=max(seeds) if seeds else "", verdict=summary["verdict"],
                       fixtureLabel=summary["fixtureLabel"], statManifest=summary["statManifestDigest"])
            results.append(row)
        with (args.output / file).open("w") as stream:
            writer = csv.DictWriter(stream, list(results[0]), delimiter="\t", lineterminator="\n")
            writer.writeheader()
            writer.writerows(results)


if __name__ == "__main__":
    main()
