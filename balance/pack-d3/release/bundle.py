"""Fingerprint the served directory and the complete simulator source from the repository root."""
import argparse
import hashlib
import zipfile
from pathlib import Path


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def files(root):
    return sorted(path for path in root.rglob("*") if path.is_file())


def manifest(paths):
    return "".join(f"{digest(path)}  {path.as_posix()}\n" for path in paths)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path)
    parser.add_argument("classes", type=Path)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    web = Path("web")
    content = files(web)
    with zipfile.ZipFile(web / "game.jar") as jar:
        classes = [n for n in jar.namelist() if n.endswith(".class")]
        for name in classes:
            if jar.read(name) != (args.classes / name).read_bytes():
                raise ValueError(f"Class mismatch: {name}")
    for tree in ("data", "assets"):
        actual = {p.relative_to(web) for p in files(web / tree)}
        if actual != set(files(Path(tree))):
            raise ValueError(f"Served paths differ: {tree}")
        for p in actual:
            if digest(p) != digest(web / p):
                raise ValueError(f"Content mismatch: {p}")
    (args.output / "web-files.sha256").write_text(manifest(content))
    (args.output / "source-files.sha256").write_text(manifest(files(Path("src"))))
    archive = args.output / "served-bundle.zip"
    with zipfile.ZipFile(archive, "w") as bundle:
        for path in content:
            entry = zipfile.ZipInfo(path.as_posix(), (2000, 1, 1, 0, 0, 0))
            entry.create_system = 3
            entry.external_attr = 0o100644 << 16
            bundle.writestr(entry, path.read_bytes())
    print(f"{len(classes)} production classes and all data/assets matched the test inputs.")
    for p in [archive, args.output / "source-files.sha256", web / "game.jar"]:
        print(digest(p), p)


if __name__ == "__main__":
    main()
