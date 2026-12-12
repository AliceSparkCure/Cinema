"""
project_dump.py — собирает все текстовые файлы Android-проекта в один файл.

Автоопределение корня: ищет settings.gradle.kts вверх от текущей директории.

Запуск (из корня проекта или любой подпапки):
    python project_dump.py

Результат: project_dump.txt в текущей директории.
"""

import os
import sys
from pathlib import Path
from datetime import datetime

# === НАСТРОЙКИ ===

INCLUDE_FROM_SRC_MAIN = ["java", "res"]
FILES_FROM_SRC_MAIN = ["AndroidManifest.xml"]
FILES_FROM_APP = ["build.gradle.kts", "build.gradle", "proguard-rules.pro"]
FILES_FROM_ROOT = [
    "build.gradle.kts",
    "build.gradle",
    "settings.gradle.kts",
    "settings.gradle",
    "gradle.properties",
    "gradle/libs.versions.toml",
]

TEXT_EXTS = {".kt", ".kts", ".xml", ".gradle", ".properties", ".toml", ".pro", ".json", ".txt", ".md"}
SKIP_EXTS = {
    ".png", ".jpg", ".jpeg", ".webp", ".gif", ".ico", ".svg",
    ".jar", ".aar", ".so", ".class", ".dex", ".apk",
    ".zip", ".tar", ".gz", ".mp3", ".mp4", ".wav",
}
SKIP_DIRS = {"build", ".gradle", ".idea", ".git", "node_modules", ".kotlin"}

OUTPUT_NAME = "project_dump.txt"


def log(m):      print(f"[{datetime.now().strftime('%H:%M:%S')}] {m}")
def log_warn(m): print(f"[{datetime.now().strftime('%H:%M:%S')}] [WARN] {m}")
def log_skip(m): print(f"[{datetime.now().strftime('%H:%M:%S')}] [SKIP] {m}")
def log_err(m):  print(f"[{datetime.now().strftime('%H:%M:%S')}] [ERR] {m}", file=sys.stderr)


def find_project_root(start: Path) -> Path | None:
    cur = start.resolve()
    for _ in range(10):
        if (cur / "settings.gradle.kts").exists() or (cur / "settings.gradle").exists():
            return cur
        if cur.parent == cur:
            break
        cur = cur.parent
    return None


def walk_dir(base: Path, files: list, stats: dict, root: Path):
    for dirpath, dirs, filenames in os.walk(base):
        dirs[:] = [d for d in dirs if d not in SKIP_DIRS]
        for fname in sorted(filenames):
            fp = Path(dirpath) / fname
            ext = fp.suffix.lower()
            if ext in SKIP_EXTS:
                stats["skipped_binary"] += 1
                log_skip(f"{fp.relative_to(root)} — бинарник ({ext})")
                continue
            if ext not in TEXT_EXTS:
                stats["skipped_unknown"] += 1
                log_skip(f"{fp.relative_to(root)} — неизвестный тип ({ext or 'no ext'})")
                continue
            files.append(fp)


def add_file(fp: Path, files: list, stats: dict, root: Path, optional: bool = False):
    if fp.exists():
        files.append(fp)
    else:
        if optional:
            stats["skipped_optional"] += 1
            log(f"[INFO] нет (необязательно): {fp}")
        else:
            stats["missing"] += 1
            log_warn(f"НЕ НАЙДЕН: {fp}")


def collect_files(root: Path) -> tuple[list, dict]:
    src_main = root / "app" / "src" / "main"
    app_dir = root / "app"

    files = []
    stats = {
        "skipped_binary": 0,
        "skipped_unknown": 0,
        "skipped_optional": 0,
        "missing": 0,
        "read_errors": 0,
    }

    if not src_main.exists():
        log_err(f"Нет папки: {src_main}")
        return files, stats

    for sub in INCLUDE_FROM_SRC_MAIN:
        base = src_main / sub
        if not base.exists():
            log_warn(f"Нет папки: {base}")
            continue
        log(f"Обход: {base}")
        walk_dir(base, files, stats, root)

    for fname in FILES_FROM_SRC_MAIN:
        add_file(src_main / fname, files, stats, root)

    for fname in FILES_FROM_APP:
        add_file(app_dir / fname, files, stats, root, optional=True)

    for fname in FILES_FROM_ROOT:
        add_file(root / fname, files, stats, root, optional=True)

    return files, stats


def dump(files: list, stats: dict, root: Path):
    out_path = Path.cwd() / OUTPUT_NAME
    total_bytes = 0
    written = 0

    with open(out_path, "w", encoding="utf-8") as out:
        out.write("# Project dump\n")
        out.write(f"# Generated: {datetime.now().isoformat(timespec='seconds')}\n")
        out.write(f"# Project root: {root}\n")
        out.write(f"# Files: {len(files)}\n")
        out.write("#" + "=" * 79 + "\n\n")

        for i, fp in enumerate(files, 1):
            try:
                content = fp.read_text(encoding="utf-8")
            except UnicodeDecodeError:
                stats["read_errors"] += 1
                log_skip(f"{fp.relative_to(root)} — не UTF-8")
                continue
            except Exception as e:
                stats["read_errors"] += 1
                log_warn(f"Ошибка чтения {fp}: {e}")
                continue

            try:
                rel = fp.relative_to(root)
            except ValueError:
                rel = fp

            size_kb = len(content.encode("utf-8")) / 1024
            total_bytes += len(content.encode("utf-8"))
            written += 1

            out.write("\n" + "=" * 80 + "\n")
            out.write(f"### FILE {i}/{len(files)}: {rel}\n")
            out.write("=" * 80 + "\n")
            out.write(content)
            if not content.endswith("\n"):
                out.write("\n")

            log(f"[{i}/{len(files)}] {rel}  ({size_kb:.1f} KB)")

    log("=" * 60)
    log(f"Готово: {out_path}")
    log(f"Записано файлов: {written}")
    log(f"Общий размер: {total_bytes / 1024:.1f} KB")
    if stats["skipped_binary"]:
        log(f"Пропущено бинарников: {stats['skipped_binary']}")
    if stats["skipped_unknown"]:
        log(f"Пропущено неизвестных типов: {stats['skipped_unknown']}")
    if stats["skipped_optional"]:
        log(f"Отсутствует опциональных: {stats['skipped_optional']}")
    if stats["missing"]:
        log_warn(f"ОТСУТСТВУЕТ важных файлов: {stats['missing']}")
    if stats["read_errors"]:
        log_warn(f"Ошибок чтения: {stats['read_errors']}")


def main():
    cwd = Path.cwd()
    log(f"Текущая директория: {cwd}")

    root = find_project_root(cwd)
    if root is None:
        log_err("Не нашёл settings.gradle.kts ни в текущей директории, ни выше.")
        log_err("Запусти из корня проекта (...\\Cinema) или любой подпапки.")
        sys.exit(1)

    log(f"Корень проекта:  {root}")
    log(f"app:             {root / 'app'}")
    log(f"src/main:        {root / 'app' / 'src' / 'main'}")

    files, stats = collect_files(root)
    files = sorted(files, key=lambda p: str(p).lower())

    if not files:
        log_warn("Ни одного файла не собрано")
        sys.exit(1)

    log(f"Собрано файлов: {len(files)}")
    dump(files, stats, root)


if __name__ == "__main__":
    main()