#!/usr/bin/env python3
"""Проверяет, что все ключи переводов, достижения и id из кода существуют в ресурсах."""
import json, pathlib, re, sys
java = "\n".join(f.read_text(encoding="utf-8") for f in pathlib.Path("src/main/java").rglob("*.java"))
res = pathlib.Path("src/main/resources")
lang = json.loads((res / "assets/wtf/lang/ru_ru.json").read_text(encoding="utf-8"))
bad = []
for f in res.rglob("*.json"):
    if f.name != "fabric.mod.json": json.loads(f.read_text(encoding="utf-8"))
# line("prefix", N) и translatable("prefix." + random(N))
for prefix, n in re.findall(r'line\("([a-z0-9_.]+)", (\d+)', java):
    have = sum(1 for k in lang if re.fullmatch(re.escape(prefix) + r"\.\d+", k))
    if have != int(n): bad.append(f"{prefix}: в коде {n}, в lang {have}")
for mood in re.findall(r'[?:] "(water|hurt|sneak|run|item|idle)"', java):
    for i in range(3):
        if f"wtf.narrator.{mood}.{i}" not in lang: bad.append(f"narrator {mood}.{i}")
n = int(re.search(r"NAMES = (\d+)", java).group(1))
if sum(k.startswith("wtf.rename.") and k[-1].isdigit() for k in lang) != n: bad.append("wtf.rename count")
for key in [k for k in re.findall(r'"((?:wtf|itemGroup)\.[a-z0-9_.]*[a-z0-9_])"', java) if k != "wtf.json"]:
    if key not in lang and not any(k.startswith(key + ".") for k in lang): bad.append("нет ключа " + key)
for event in re.findall(r'add\("([a-z_]+)", \d+, WtfEvent', java):
    if f"wtf.event.{event}" not in lang: bad.append("нет названия события " + event)
for item, lines in re.findall(r'add\("([a-z_]+)", [\w:]+, Rarity\.\w+, (\d+)\)', java):
    have = sum(k.startswith(f"item.wtf.{item}.lore.") for k in lang)
    if have != int(lines): bad.append(f"lore {item}: {lines} != {have}")
    for p in (f"items/{item}.json", f"models/item/{item}.json", f"textures/item/{item}.png"):
        if not (res / "assets/wtf" / p).exists(): bad.append("нет " + p)
granted = set(re.findall(r'grant\([\w.]+, "(\w+)"\)', java))
defined = {p.stem for p in (res / "data/wtf/advancement").glob("*.json")}
if granted != defined: bad.append(f"достижения: выдаются {granted - defined} без файла, не выдаются {defined - granted}")
print("\n".join(bad) or f"OK: ключей {len(lang)}, достижений {len(defined)}")
sys.exit(bool(bad))
