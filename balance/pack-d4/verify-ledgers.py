"""Compare regenerated ledger payloads and independent replays with the published archive."""
import csv
import gzip
import hashlib
import sys
from pathlib import Path

work = Path(sys.argv[1])
archive = Path("balance/pack-d3/fixtures")
stat = hashlib.sha256(Path("balance/pack-d3/stat-manifests/release-candidate.tsv").read_bytes()).hexdigest()
bundle = hashlib.sha256((work / "identity/served-bundle.zip").read_bytes()).hexdigest()


def payload(path):
    data = path.read_bytes()
    return gzip.decompress(data) if path.suffix == ".gz" else data


def labelled(path):
    lines = payload(path).splitlines(keepends=True)
    suffix = ("\trelease candidate\t" + stat).encode()
    return b"".join(line.removesuffix(b"\n") + (suffix if i else b"\tfixtureLabel\tstatManifest") + b"\n"
                    for i, line in enumerate(lines))


def verify(name, original, replay, expected, replay_expected):
    digest = lambda data: hashlib.sha256(data).hexdigest()
    if original != payload(archive / name) or digest(original) != expected:
        raise ValueError(f"{name}: original or archived payload differs")
    if replay is not None and (replay != original or digest(replay) != replay_expected):
        raise ValueError(f"{name}: replay differs")
    print(name, expected, digest(original), digest(replay) if replay is not None else "-", stat, bundle, sep="\t")


print("archiveFile", "publishedSha256", "regeneratedSha256", "replaySha256", "statManifest", "servedBundleSha256", sep="\t")
with Path("balance/pack-d3/release/fixture-rerun.tsv").open() as source:
    rows = list(csv.DictReader(source, delimiter="\t"))
    assert len(rows) == 18
    for row in rows:
        name = row["archiveFile"]
        verify(name, payload(work / "combat" / name), None, row["uncompressedSha256"], None)
with (archive / "replay-digests.tsv").open() as source:
    for row in csv.DictReader(source, delimiter="\t"):
        name = row["ledger"]
        if name.startswith("door-"):
            directory, stem = "doors", name[5:].upper()
        elif name == "winning-summit":
            directory, stem = "winner", name
        else:
            directory, stem = "maps", name
        root = work / directory
        verify(name + ".tsv.gz", labelled(root / (stem + ".tsv")), labelled(root / (stem + "-replay.tsv")),
               row["originalSha256"], row["replaySha256"])
for group, name in [("winner", "winning-run-commands.tsv.gz"), ("winner", "winning-summit-towers.tsv"),
                    ("maps", "fixed-maps.tsv"), ("doors", "champions-summary.tsv")]:
    verify(name, labelled(work / group / name.removesuffix(".gz")), None,
           hashlib.sha256(payload(archive / name)).hexdigest(), None)
