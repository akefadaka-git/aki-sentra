#!/usr/bin/env python3
"""Validate AKI SENTRA A2 documentation structure; no Android build is performed."""
from pathlib import Path
import os
import re
import sys

ROOT = Path(__file__).resolve().parents[1]
PLAN = ROOT / "docs/validation/A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md"
REGISTER = ROOT / "docs/validation/A2-OWNER-DECISION-AND-EVIDENCE-REGISTER.md"
MATRIX = ROOT / "docs/validation/A2-REMEDIATION-AND-ACCEPTANCE-MATRIX.md"
errors = []
checks = []

def require(condition, message):
    (checks if condition else errors).append(("PASS: " if condition else "FAIL: ") + message)

for path in (PLAN, REGISTER, MATRIX):
    require(path.is_file(), f"required document exists: {path.relative_to(ROOT)}")

if PLAN.is_file():
    plan = PLAN.read_text(encoding="utf-8")
    ids = re.findall(r"\| (DEV-\d{2}) \|", plan)
    expected = [f"DEV-{i:02d}" for i in range(1, 15)]
    require(ids == expected, "DEV-01 through DEV-14 appear exactly once and in order")
    for token, description in [
        ("minSdk", "minSdk policy present"),
        ("26 (Android 8.0)", "provisional minSdk 26 is explicit"),
        ("compileSdk", "compileSdk policy present"),
        ("37 (Android 17)", "compileSdk/API 37 is explicit"),
        ("targetSdk", "targetSdk policy present"),
        ("36 (Android 16)", "initial targetSdk/API 36 is explicit"),
        ("SM-A165F", "reference handset model is explicit"),
        ("NOT RUN", "unexecuted device tests are not represented as passed"),
        (bool(re.search(r"A2 (?:status )?remains \\*{0,2}OPEN\\*{0,2}", plan, re.IGNORECASE)), "A2 remains open"),
    ]:
        require(token in plan, description)

if REGISTER.is_file():
    reg = REGISTER.read_text(encoding="utf-8")
    require("minSdk 26 (provisional)" in reg and "compileSdk 37" in reg and "targetSdk 36" in reg,
            "owner register matches proposed SDK policy")
    require("SM-A165F" in reg and "Android 17" in reg, "owner register records confirmed device")
    require("A2 remains **OPEN**" in reg, "owner register preserves A2 open state")

if MATRIX.is_file():
    matrix = MATRIX.read_text(encoding="utf-8")
    require("A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md" in matrix,
            "acceptance matrix links SDK/device plan")
    require("DEV-01–DEV-14" in matrix, "acceptance matrix tracks all 14 device tests")

# Validate relative Markdown links in the three controlling documents.
for path in (PLAN, REGISTER, MATRIX):
    if not path.is_file():
        continue
    content = path.read_text(encoding="utf-8")
    for target in re.findall(r"\[[^\]]+\]\(([^)]+)\)", content):
        if target.startswith(("https://", "http://", "mailto:", "#")):
            continue
        rel = target.split("#", 1)[0]
        if rel:
            require((path.parent / rel).resolve().is_file(),
                    f"relative link resolves: {path.relative_to(ROOT)} -> {rel}")

sha = os.environ.get("GITHUB_SHA", "local-unpinned")
lines = [
    "AKI SENTRA A2 documentation validation",
    f"tested_sha={sha}",
    f"checks_passed={len(checks)}",
    f"checks_failed={len(errors)}",
    *checks,
    *errors,
]
report = "\n".join(lines) + "\n"
(ROOT / "a2-documentation-validation.txt").write_text(report, encoding="utf-8")
print(report, end="")
sys.exit(1 if errors else 0)
