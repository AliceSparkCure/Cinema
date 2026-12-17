"""
dump_rest.py — собирает все .kt файлы из lab42 и lab43 в один файл rest_dump.txt.
Результат сохраняется в текущую директорию (откуда запущен скрипт).
"""
import sys
from pathlib import Path
from datetime import datetime

LABS = ["lab42", "lab43"]
OUTPUT = "rest_dump.txt"


def find_root(start: Path) -> Path | None:
    cur = start.resolve()
    for _ in range(10):
        if (cur / "settings.gradle.kts").exists() or (cur / "settings.gradle").exists():
            return cur
        if cur.parent == cur:
            break
        cur = cur.parent
    return None


def log(m): print(f"[{datetime.now().strftime('%H:%M:%S')}] {m}")


def main():
    cwd = Path.cwd()
    log(f"CWD: {cwd}")

    root = find_root(cwd)
    if root is None:
        log("ERR: не нашёл settings.gradle.kts — запусти из проекта")
        sys.exit(1)

    java_root = root / "app" / "src" / "main" / "java" / "com" / "example" / "cinema"
    if not java_root.exists():
        log(f"ERR: нет папки {java_root}")
        sys.exit(1)

    files = []
    for lab in LABS:
        lab_dir = java_root / lab
        if not lab_dir.exists():
            log(f"WARN: нет папки {lab}")
            continue
        for fp in sorted(lab_dir.rglob("*.kt")):
            files.append(fp)

    if not files:
        log("ERR: ни одного .kt файла не найдено")
        sys.exit(1)

    out_path = cwd / OUTPUT
    total = 0

    with open(out_path, "w", encoding="utf-8") as out:
        out.write("# REST dump — lab42 + lab43\n")
        out.write(f"# Generated: {datetime.now().isoformat(timespec='seconds')}\n")
        out.write(f"# Project root: {root}\n")
        out.write(f"# Files: {len(files)}\n")
        out.write("#" + "=" * 79 + "\n")

        for i, fp in enumerate(files, 1):
            try:
                content = fp.read_text(encoding="utf-8")
            except Exception as e:
                log(f"WARN: не прочитать {fp}: {e}")
                continue
            rel = fp.relative_to(root)
            total += len(content.encode("utf-8"))
            out.write("\n" + "=" * 80 + "\n")
            out.write(f"### FILE {i}/{len(files)}: {rel}\n")
            out.write("=" * 80 + "\n")
            out.write(content)
            if not content.endswith("\n"):
                out.write("\n")
            log(f"[{i}/{len(files)}] {rel}")

    log(f"Готово: {out_path}")
    log(f"Файлов: {len(files)}, размер: {total / 1024:.1f} KB")


if __name__ == "__main__":
    main()