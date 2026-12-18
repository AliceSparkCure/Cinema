from pathlib import Path
root = Path(r"C:\Users\ggg84\OneDrive\Desktop\Projects\AndroidProjects\Cinema\app\src\main\java\com\example\cinema")
for n in [40, 41, 42, 43, 44]:
    f = root / f"lab{n}" / "core" / "SessionManager.kt"
    if not f.exists(): continue
    t = f.read_text(encoding="utf-8")
    t2 = t.replace('"cinema_prefs"', f'"cinema_prefs_{n}"')
    if t != t2:
        f.write_text(t2, encoding="utf-8")
        print(f"✓ lab{n}")
    else:
        print(f"— lab{n}: не нашёл")