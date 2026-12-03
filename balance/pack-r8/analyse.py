"""Recompute cohort statistics, changed rows and independent fork totals."""
import csv
import gzip
import sys
from collections import Counter, defaultdict
from decimal import Decimal, ROUND_HALF_UP
from pathlib import Path
from statistics import median

csv.field_size_limit(20_000_000)
out = Path(sys.argv[1])
d3, d4 = Path("balance/pack-d3"), Path("balance/pack-d4")


def read(path):
    with (gzip.open(path, "rt") if path.suffix == ".gz" else path.open()) as stream:
        return list(csv.DictReader(stream, delimiter="\t"))


def save(name, columns, rows):
    with (out / name).open("w") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(columns.split())
        writer.writerows(rows)


def minutes_or_seconds(values, divisor):
    if not values:
        return "—"
    return str((Decimal(str(median(values))) / divisor).quantize(Decimal(".01"), rounding=ROUND_HALF_UP))


main = read(out / "main.tsv")
def cohort_summary(main):
    cohorts = []
    for player in ("naive", "competent"):
        for difficulty in ("SQUIRE", "KNIGHT", "WARLORD"):
            rows = [r for r in main if (r["player"], r["difficulty"]) == (player, difficulty)]
            assert [int(r["seed"]) for r in rows] == list(range(200))
            wins = [r for r in rows if r["result"] == "WIN"]
            floors = [minutes_or_seconds([int(r["floorTicks"].split(",")[i]) for r in rows
                                         if int(r["floor"]) > i], 60) for i in range(10)]
            cohorts.append([player, difficulty, len(wins), len(rows), median(int(r["floor"]) for r in rows),
                            minutes_or_seconds([int(r["combatTicks"]) for r in wins], 3600), *floors])
    return cohorts

cohorts = cohort_summary(main)
save("cohort-summary.tsv", "player difficulty wins runs medianFloor winCombatMinutes " +
     " ".join("F" + str(n) for n in range(1, 11)), cohorts)

prior = cohort_summary(read(d3 / "main.tsv.gz"))
fields = "player difficulty wins runs medianFloor winCombatMinutes".split() + ["F" + str(n) for n in range(1, 11)]
save("cohort-summary-changes.tsv", "player difficulty field D4 R8",
     [[new[0],new[1],key,a,b] for old,new in zip(prior,cohorts)
      for key,a,b in zip(fields,old,new) if a != b])

changes, totals = [], []
for name in ("main", "supplemental"):
    current = read(out / (name + ".tsv"))
    previous = read(d3 / (name + ".tsv.gz"))
    counts = Counter()
    assert len(current) == len(previous)
    for r, p in zip(current, previous):
        assert all(r[k] == p[k] for k in ("player", "difficulty", "seed"))
        fields = [k for k in r if r[k] != p[k]]
        counts["cartographer"] += "CARTOGRAPHER" in r["relics"].split(",")
        if fields:
            counts["bothOwned"] += all("CARTOGRAPHER" in x["relics"].split(",") for x in (r, p))
            counts["doorChanged"] += r["doors"] != p["doors"]
            changes.append([name, r["player"], r["difficulty"], r["seed"], p["result"], r["result"], ",".join(fields)])
            counts["changed"] += 1
            counts["flipped"] += r["result"] != p["result"]
    totals.append([name, len(current), sum(r["result"] == "WIN" for r in previous),
                   sum(r["result"] == "WIN" for r in current), counts["changed"], counts["flipped"], counts["cartographer"], counts["bothOwned"], counts["doorChanged"]])
save("cohort-changes.tsv", "cohort player difficulty seed D4result R8result changedFields", changes)
save("cohort-comparison.tsv", "cohort rows D4wins R8wins changedRows flippedResults R8CartographerOwners changedOwnedBoth changedDoors", totals)

ordinary = [r for r in main if r["player"] == "competent" and r["difficulty"] == "KNIGHT"] + read(out / "supplemental.tsv")
old_pairs = {(r["option"], int(r["seed"])): r for r in read(d4 / "pairs.tsv.gz")}
pairs = read(out / "forks/pairs.tsv")
fresh = {(r["option"], int(r["seed"])): r for r in pairs}
assert len(pairs) == len(fresh)
changes = []
for name, seed in sorted(old_pairs.keys() | fresh.keys()):
    key = name, seed
    prev, row = old_pairs.get(key), fresh.get(key)
    if prev != row:
        fields = ",".join(k for k in row if row[k] != prev[k]) if row and prev else ("added" if row else "retired")
        changes.append([name, seed, prev["decision"] if prev else "-", row["decision"] if row else "-", fields])
save("pair-changes.tsv", "option seed D4decision R8decision changedFields", changes)
old_summary = {r["option"]: r for r in read(d4 / "paired-summary.tsv")}
extended = {r["option"]: r for r in read(out / "extended-screen.tsv")}
decisions = {"TAKE_RUN_WIN":"takeRunOnly", "HOLD_RUN_WIN":"holdRunOnly", "TAKE_GAMEPLAY":"takeOtherGameplay",
             "HOLD_GAMEPLAY":"holdOtherGameplay", "TAKE_SPEND_ONLY":"takeSpendOnly", "HOLD_SPEND_ONLY":"holdSpendOnly"}
eligible = defaultdict(list)
for row in ordinary:
    for option in row["opportunities"].split(","):
        eligible[option].append(int(row["seed"]))
summary_changes = []
for row in read(out / "forks/summary.tsv"):
    name = row["option"]
    actual = [p for p in pairs if p["option"] == name]
    assert len(actual) == int(row["pairs"])
    if actual:
        assert [int(p["seed"]) for p in actual] == eligible[name][:30]
    counts = Counter(p["decision"] for p in actual)
    for label, field in decisions.items():
        assert counts[label] == int(row[field])
    if actual:
        economic = row["kind"] == "economic"
        take = sum(int(row[k]) for k in ("takeRunOnly", "takeOtherGameplay")) + economic * int(row["takeSpendOnly"])
        hold = sum(int(row[k]) for k in ("holdRunOnly", "holdOtherGameplay")) + economic * int(row["holdSpendOnly"])
        if len(actual) < 30:
            expected = "OPEN_FEWER_THAN_30_PAIRS"
        elif abs(int(row["takeRunOnly"]) - int(row["holdRunOnly"])) > 6:
            expected = "FAIL_WIN_GAP"
        elif economic and int(row["transactionMismatches"]):
            expected = "OPEN_TRANSACTION_MISMATCH"
        elif economic and not int(row["matchedUses"]):
            expected = "OPEN_USE"
        else:
            expected = "PASS" if min(take, hold) >= 3 else "FAIL_BRANCH_DECISIONS"
        assert row["verdict"] == expected, name
    sample = extended[name]
    assert int(sample["winningTakes"]) == int(row["winningTakes"])
    for side in ("main", "extra"):
        for a, b in [("takers","Takers"),("take_wins","TakerWins"),("decliners","Decliners"),("decline_wins","DeclinerWins")]:
            assert int(sample[side+"_"+a]) == int(row[side+b])
    summary_changes.extend([name, k, old_summary[name][k], v] for k,v in row.items() if v != old_summary[name][k])
save("option-changes.tsv", "option field D4 R8", summary_changes)
for name in ("acceptance-screen", "extended-screen"):
    previous = {r["option"]: r for r in read(d4 / (name + ".tsv"))}
    diff = []
    for row in read(out / (name + ".tsv")):
        prior = previous[row["option"]]
        diff.extend([row["option"], k, prior[k], v] for k,v in row.items() if k in prior and v != prior[k])
    save(name + "-changes.tsv", "option field D4 R8", diff)

# Keep long row-level results small and reproducible across runs.
for name in ("main.tsv", "supplemental.tsv", "forks/pairs.tsv"):
    path = out / name
    path.with_suffix(".tsv.gz").write_bytes(gzip.compress(path.read_bytes(), compresslevel=9, mtime=0))
