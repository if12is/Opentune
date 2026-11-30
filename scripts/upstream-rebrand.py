"""Re-apply OpenTune Arabic's identity after merging changes from the original repository.

The upstream sync (.github/workflows/upstream-sync.yml) merges justshivv/Opentune into this
fork. New upstream code can bring back the original project's links, telemetry hosts or
workflows that only serve the original developer's infrastructure. This script points those
links at this fork again, removes what the fork deliberately dropped, and prints anything that
needs a person to look at (for example a new Discord invite).
"""
from __future__ import annotations

import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

# Upstream link -> this fork's link. Order matters: longer patterns first.
REPLACEMENTS = [
    ("api.github.com/repos/justshivv/Opentune", "api.github.com/repos/if12is/Opentune"),
    ("github.com/justshivv/Opentune", "github.com/if12is/Opentune"),
    ("justshivv.github.io/Opentune", "if12is.github.io/Opentune"),
    ("raw.githubusercontent.com/justshivv/Opentune", "raw.githubusercontent.com/if12is/Opentune"),
]

# Paths the fork removed on purpose; upstream may add them back.
DROPPED = [
    "usage-api",
    "services",
    ".github/workflows/usage-api.yml",
    ".github/workflows/usage-insights.yml",
    ".github/workflows/lossless-addon.yml",
    ".github/workflows/lossless-addon-deploy.yml",
    ".github/workflows/addon-probe.yml",
    ".github/workflows/addon-verification-clients.yml",
    ".github/workflows/store-package.yml",
    "scripts/check-app-controls.py",
    "scripts/check-hostinger-package.mjs",
    "scripts/check-published-usage.py",
    "scripts/prepare-usage-assets.py",
    "scripts/probe-audio-addons.py",
    "app/src/main/java/com/opentune/ui/components/Support.kt",
    "app/src/main/java/com/opentune/ui/settings/CommunityBanner.kt",
    "site/usage-config.json",
    "site/download-tracking.js",
]

SKIP_DIRS = {".git", "build", "node_modules", "dist", ".gradle", "fixtures"}
TEXT_SUFFIXES = {
    ".kt", ".kts", ".java", ".ts", ".tsx", ".js", ".mjs", ".cjs", ".json", ".md", ".html",
    ".css", ".xml", ".yml", ".yaml", ".py", ".sh", ".txt", ".toml", ".properties", ".swift", ".plist",
}
WATCH = [
    (re.compile(r"discord\.gg/|discord\.com/invite", re.I), "Discord invite link"),
    (re.compile(r"workers\.dev", re.I), "Cloudflare Worker host (possibly upstream telemetry)"),
    (re.compile(r"justshivv", re.I), "mention of the original developer"),
]
# Lines that are allowed to name the original developer.
ALLOWED = ("Originally created by justshivv", "في الأصل من تطوير", "justshivv if12is", "creator justshivv")


def files():
    for path in ROOT.rglob("*"):
        if path.is_file() and path.suffix in TEXT_SUFFIXES and not (set(path.relative_to(ROOT).parts) & SKIP_DIRS):
            yield path


def main() -> int:
    changed = []
    for rel in DROPPED:
        target = ROOT / rel
        if target.is_dir():
            shutil.rmtree(target)
            changed.append(f"removed {rel}/")
        elif target.exists():
            target.unlink()
            changed.append(f"removed {rel}")

    notes = []
    for path in files():
        if path.name in {"LICENSE", "THIRD_PARTY_NOTICES.md"} or path.name == "upstream-rebrand.py":
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        new = text
        for old, repl in REPLACEMENTS:
            new = new.replace(old, repl)
        rel = path.relative_to(ROOT)
        if new != text:
            path.write_text(new, encoding="utf-8")
            changed.append(f"relinked {rel}")
        for number, line in enumerate(new.splitlines(), 1):
            if any(a in line for a in ALLOWED):
                continue
            for pattern, label in WATCH:
                if pattern.search(line):
                    notes.append(f"{rel}:{number}: {label}")

    for line in changed:
        print(line)
    if notes:
        print("\nNeeds a look:")
        for line in notes[:200]:
            print("  " + line)
    report = ROOT / "upstream-rebrand-report.txt"
    report.write_text("\n".join(changed + ([""] + ["Needs a look:"] + notes if notes else [])) + "\n", encoding="utf-8")
    return 0


if __name__ == "__main__":
    sys.exit(main())
