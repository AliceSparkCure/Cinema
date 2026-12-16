import argparse, re, shutil, sys
from pathlib import Path

def find_root(start):
    cur = start.resolve()
    for _ in range(10):
        if (cur / "settings.gradle.kts").exists(): return cur
        if cur.parent == cur: break
        cur = cur.parent
    return None

def rename(c):
    c = c.replace("lab43", "lab44")
    return re.sub(r"(\b[A-Za-z_][A-Za-z0-9_]*)43\b", r"\g<1>44", c)

def main():
    p = argparse.ArgumentParser(); p.add_argument("--dry-run", action="store_true")
    a = p.parse_args()
    root = find_root(Path.cwd())
    if not root: print("[ERR] не нашёл проект", file=sys.stderr); sys.exit(1)
    jr = root / "app" / "src" / "main" / "java" / "com" / "example" / "cinema"
    src, dst = jr / "lab43", jr / "lab44"
    if not src.exists(): print(f"[ERR] нет {src}", file=sys.stderr); sys.exit(1)
    if dst.exists(): print(f"[ERR] {dst} уже есть", file=sys.stderr); sys.exit(1)
    for f in sorted(src.rglob("*")):
        rel = f.relative_to(src)
        new_rel = re.sub(r"(\b[A-Za-z_][A-Za-z0-9_]*)43\b", r"\g<1>44", str(rel))
        tgt = dst / new_rel
        if f.is_dir():
            if not a.dry_run: tgt.mkdir(parents=True, exist_ok=True)
            continue
        if a.dry_run: print(f"[dry] {rel} -> {new_rel}"); continue
        tgt.parent.mkdir(parents=True, exist_ok=True)
        if f.suffix == ".kt":
            tgt.write_text(rename(f.read_text(encoding="utf-8")), encoding="utf-8")
        else: shutil.copy2(f, tgt)
        print(f"[ok] {rel} -> {new_rel}")

if __name__ == "__main__": main()