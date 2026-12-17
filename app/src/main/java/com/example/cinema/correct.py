import re
from pathlib import Path

# === настройки ===
ROOT = Path.cwd()
JAVA = ROOT / "app" / "src" / "main" / "java" / "com" / "example" / "cinema"
SRC = JAVA / "lab44" / "screens" / "Auth44.kt"
TARGETS = [40, 41, 42, 43]   # 38 и 39 пока не трогаем — там SharedPreferences-версия auth

def log(m): print(f"[AUTH] {m}")

def main():
    if not SRC.exists():
        print(f"[ERR] нет файла: {SRC}"); return

    content = SRC.read_text(encoding="utf-8")

    for n in TARGETS:
        dst = JAVA / f"lab{n}" / "screens" / f"Auth{n}.kt"
        if not dst.parent.exists():
            log(f"пропуск lab{n} — нет папки screens"); continue

        new = content
        new = new.replace("lab44", f"lab{n}")
        new = new.replace("Auth44", f"Auth{n}")
        new = new.replace("authRepository44", f"authRepository{n}")

        dst.write_text(new, encoding="utf-8")
        log(f"lab{n}: Auth{n}.kt ← Auth44.kt")

    log("Готово. Проверь сборку. Auth38/Auth39 — отдельно (там SharedPreferences).")

if __name__ == "__main__":
    main()