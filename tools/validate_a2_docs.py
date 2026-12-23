#!/usr/bin/env python3
"""Validate AKI SENTRA A2 documentation structure; no Android build is performed."""
from pathlib import Path
import os
import re
import subprocess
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
        ("31 (Android 12)", "owner-approved minSdk 31 is explicit"),
        ("compileSdk", "compileSdk policy present"),
        ("37 (Android 17)", "compileSdk/API 37 is explicit"),
        ("targetSdk", "targetSdk policy present"),
        ("36 (Android 16)", "initial targetSdk/API 36 is explicit"),
        ("Owner-approved 2026-12-22", "initial targetSdk 36 owner disposition is recorded"),
        ("Android Gradle Plugin | 9.4.0", "API-37-capable AGP baseline is documented"),
        ("Gradle wrapper | 9.6.0", "compatible Gradle baseline is documented"),
        ("JDK | 17", "compatible JDK baseline is documented"),
        ("Android SDK Build Tools | 36.0.0", "compatible Android SDK Build Tools baseline is documented"),
        ("Kotlin / Compose compiler / KSP / Room / other plugins", "dependency/plugin versions remain an explicit pre-build compatibility gate"),
        ("SM-A165F", "reference handset model is explicit"),
        ("ro.build.version.sdk=37", "actual handset API property is recorded"),
        ("samsung/a16nsxx/a16:17/CP2A.260605.016/A165FXXSCEZL2:user/release-keys", "full handset fingerprint is recorded"),
        ("NOT RUN", "unexecuted device tests are not represented as passed"),
    ]:
        require(token in plan, description)
    require("26 (Android 8.0)" not in plan, "obsolete minSdk 26 proposal is absent")
    require("A2 is CLOSED by explicit owner acceptance recorded 2026-12-22." in plan,
            "SDK/device plan records explicit A2 closure decision")

if REGISTER.is_file():
    reg = REGISTER.read_text(encoding="utf-8")
    require("minSdk 31 (Android 12)" in reg and "compileSdk 37" in reg and "targetSdk 36" in reg and "initial targetSdk 36 approved 2026-12-22" in reg,
            "owner register matches approved SDK policy")
    require("SM-A165F" in reg and "Android 17" in reg, "owner register records confirmed device")
    require("ro.build.version.sdk" in reg and "A165FXXSCEZL2:user/release-keys" in reg,
            "owner register records ADB API/fingerprint evidence")
    require("A2 status is CLOSED effective 2026-12-22." in reg, "owner register records explicit A2 closure decision")
    require("minSdk 26" not in reg, "obsolete minSdk 26 proposal is absent")

if MATRIX.is_file():
    matrix = MATRIX.read_text(encoding="utf-8")
    require("A2-ANDROID-SDK-AND-DEVICE-ACCEPTANCE.md" in matrix,
            "acceptance matrix links SDK/device plan")
    require("DEV-01–DEV-14" in matrix, "acceptance matrix tracks all 14 device tests")
    require("minSdk 31" in matrix and "API 37" in matrix and "PR-only" in matrix and "separate push-event run is not an acceptance requirement" in matrix,
            "acceptance matrix reflects approved minSdk and verified handset API")
    require("A2 status: CLOSED — owner acceptance recorded 2026-12-22." in matrix, "acceptance matrix records explicit A2 closure decision")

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

sha = subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT, text=True).strip()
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
