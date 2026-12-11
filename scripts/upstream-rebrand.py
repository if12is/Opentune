"""Re-apply OpenTune Arabic's identity after merging changes from the original repository.

The upstream sync (.github/workflows/upstream-sync.yml) merges justshivv/Opentune into this
fork. New upstream code can bring back the original project's name (it calls the app "NepTune"
since its 1.2.0), its links, telemetry hosts, community-milestone workflows or signing keys.
This script puts the fork's identity back, removes what the fork deliberately dropped, and
prints anything that needs a person to look at (for example a new Discord invite).

It is safe to run twice: a second run changes nothing.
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
    # Upstream's lossless add-on Worker -> the fork's own (services/lossless-addon).
    ("opentune-lossless-addon.create-a-new-site-with-sites.workers.dev", "opentune-arabic-lossless.if12is.workers.dev"),
]

# Upstream renamed the app to NepTune in everything people read. Identifiers, storage keys and
# package ids kept the OpenTune spelling, so only the capitalised word is mapped, and only where
# it stands alone (not inside NepTuneSomething or beside a letter). File names come first.
BRAND = [
    (re.compile(r"(?<![A-Za-z])NepTune-(TV|Wear|iOS)(?![A-Za-z])"), r"OpenTune-Arabic-\1"),
    (re.compile(r"(?<![A-Za-z])NepTune-(?=[A-Za-z0-9])"), "OpenTune-Arabic-"),
    (re.compile(r"(?<![A-Za-z])NepTune(?![A-Za-z])"), "OpenTune Arabic"),
]


# Lines that name the upstream app on purpose, as data other devices already use: a Connect
# playlist is recognised by the title upstream's phones gave it, so it must keep matching.
KEEP_LINES = ("NepTune Connect",)


def brand(text: str) -> str:
    if any(k in text for k in KEEP_LINES):
        return "\n".join(line if any(k in line for k in KEEP_LINES) else brand_line(line) for line in text.split("\n"))
    return brand_line(text)


def brand_line(text: str) -> str:
    text = re.sub(r"(?<![A-Za-z])NepTune-Classic(?![A-Za-z])", "OpenTune-Arabic", text)
    text = re.sub(r"(?<![A-Za-z])NepTune Classic(?![A-Za-z])", "OpenTune Arabic", text)
    for pattern, repl in BRAND:
        text = pattern.sub(repl, text)
    return text.replace(" a OpenTune Arabic", " an OpenTune Arabic")


# Paths the fork removed (or never took) on purpose; upstream may add them back.
DROPPED = [
    "usage-api",
    # services/lossless-addon is ours (Cloudflare Worker); only the upstream VPS/usage/dashboard parts are dropped.
    "services/lossless-addon/vps",
    "services/lossless-addon/reports",
    "services/lossless-addon/server.mjs",
    "services/lossless-addon/server.test.mjs",
    "services/lossless-addon/usage-server.mjs",
    "services/lossless-addon/usage-server.test.mjs",
    "services/lossless-addon/control.mjs",
    "services/lossless-addon/control.test.mjs",
    "services/lossless-addon/control-ui.test.mjs",
    "services/lossless-addon/control.js",
    "services/lossless-addon/control.css",
    "services/lossless-addon/control.html",
    "services/lossless-addon/pool.mjs",
    "services/lossless-addon/pool.test.mjs",
    # Workflows that serve the original project's community, infrastructure or signing identity.
    ".github/workflows/usage-api.yml",
    ".github/workflows/usage-insights.yml",
    ".github/workflows/addon-probe.yml",
    ".github/workflows/addon-verification-clients.yml",
    ".github/workflows/store-package.yml",
    ".github/workflows/discord-milestone.yml",  # releases when the upstream Discord reaches a member count
    ".github/workflows/electron-desktop.yml",  # builds the Electron desktop app, which this fork doesn't ship
    "scripts/check-app-controls.py",
    "scripts/check-hostinger-package.mjs",
    "scripts/check-published-usage.py",
    "scripts/prepare-usage-assets.py",
    "scripts/probe-audio-addons.py",
    "app/src/main/java/com/opentune/ui/components/Support.kt",
    "app/src/main/java/com/opentune/ui/settings/CommunityBanner.kt",
    "site/usage-config.json",
    "site/download-tracking.js",
    # The upstream NepTune website look: the fork keeps its own bilingual site.
    "site/assets/cursor.js",
    "site/assets/glass.js",
    "site/assets/looks.js",
    "site/assets/player3d.js",
    "site/assets/splash.css",
    "site/assets/splash.js",
    "site/img/aertune.webp",
    # Upstream's README art and planning notes.
    "docs/banner.webp",
    "docs/wave-loop.webp",
    "docs/cards",
    "docs/icons",
    "docs/superpowers",
    "docs/desktop-upgrade-plan.md",
    "docs/addon-access-security.md",
    "docs/remote-configuration.md",
    "docs/usage-counts.md",
]

# Upstream's public key for desktop update signatures. The fork signs with its own key (see
# docs/desktop-updates.md); a copy of upstream's must never end up as the one the app trusts.
UPSTREAM_UPDATE_KEY = "MCowBQYDK2VwAyEAcrwaMeAVRxoaioaLhpOW923vWbhq+3/0UkuvRlYdu2k="

# Workflows this fork runs. Any other one is reported so a person decides.
KNOWN_WORKFLOWS = {
    "ci.yml", "desktop-release.yml", "ios.yml", "lossless-addon-deploy.yml", "lossless-addon.yml",
    "pages.yml", "preview.yml", "release.yml", "tdlib.yml", "upstream-sync.yml", "web-preview.yml",
}

# (file, pattern, replacement): ids and names that must stay the fork's whatever upstream says.
ENFORCE = [
    ("app/build.gradle.kts", r'applicationId = "[^"]*"', 'applicationId = "com.opentune.arabic"'),
    ("tv/build.gradle.kts", r'applicationId = "[^"]*"', 'applicationId = "com.opentune.arabic.tv"'),
    # The watch shares the phone's package name, as Wear OS's data layer needs.
    ("wear/build.gradle.kts", r'applicationId = "[^"]*"', 'applicationId = "com.opentune.arabic"'),
    ("app/src/main/res/values/strings.xml", r'(<string name="app_name"[^>]*>)[^<]*(</string>)', r"\1OpenTune Arabic\2"),
    ("desktop/build.gradle.kts", r'packageName = "[^"]*"\n(\s+// Installers need)', r'packageName = "OpenTune-Arabic"\n\1'),
]

SKIP_DIRS = {".git", "build", "node_modules", "dist", ".gradle", "fixtures"}
TEXT_SUFFIXES = {
    ".kt", ".kts", ".java", ".ts", ".tsx", ".js", ".mjs", ".cjs", ".json", ".md", ".html",
    ".css", ".xml", ".yml", ".yaml", ".py", ".sh", ".txt", ".toml", ".properties", ".swift", ".plist",
    ".webmanifest",
}
# Never rewritten: licences, and this script and the sync workflow that talk about the original.
SKIP_NAMES = {"LICENSE", "THIRD_PARTY_NOTICES.md", "upstream-rebrand.py", "upstream-sync.yml"}

WATCH = [
    (re.compile(r"discord\.gg/|discord\.com/invite", re.I), "Discord invite link"),
    (re.compile(r"workers\.dev", re.I), "Cloudflare Worker host (possibly upstream telemetry)"),
    (re.compile(r"opentune-lossless-addon|rethinknow", re.I), "upstream add-on identity (the fork uses opentune-arabic-lossless)"),
    (re.compile(r"justshivv", re.I), "mention of the original developer"),
    (re.compile(r"neptune|نبتون|نيبتيون", re.I), "the upstream app name in a place the rebrand leaves alone (an identifier or a file name)"),
    (re.compile(r"trendshift|buymeacoffee|ko-fi|patreon|liberapay|paypal\.me|github\.com/sponsors", re.I), "badge, donation or sponsorship link (the fork removed these)"),
]
# Lines that are allowed to name the original developer.
ALLOWED = ("if12is.workers.dev", "Originally created by justshivv", "في الأصل من تطوير", "justshivv if12is", "creator justshivv")


def files():
    for path in ROOT.rglob("*"):
        if path.is_file() and path.suffix in TEXT_SUFFIXES and not (set(path.relative_to(ROOT).parts) & SKIP_DIRS):
            yield path


def drop(rel: str) -> bool:
    target = ROOT / rel
    if target.is_dir():
        shutil.rmtree(target)
        return True
    if target.exists():
        target.unlink()
        return True
    return False


def main() -> int:
    changed: list[str] = []
    notes: list[str] = []

    for rel in DROPPED:
        if drop(rel):
            changed.append(f"removed {rel}")

    # Upstream's release notes and store changelogs use its own version numbers and its own name.
    for note in sorted((ROOT / "docs/releases").glob("*.md")):
        if "Originally created by justshivv as OpenTune" not in note.read_text(encoding="utf-8"):
            note.unlink()
            changed.append(f"removed docs/releases/{note.name} (upstream release notes)")
    for log in sorted((ROOT / "fastlane/metadata/android").glob("*/changelogs/*.txt")):
        if log.stem.isdigit() and int(log.stem) < 100:  # the fork's version codes start at 100
            log.unlink()
            changed.append(f"removed {log.relative_to(ROOT)} (upstream version code)")

    workflows = ROOT / ".github/workflows"
    if workflows.is_dir():
        for wf in sorted(workflows.glob("*.yml")):
            if wf.name not in KNOWN_WORKFLOWS:
                notes.append(f".github/workflows/{wf.name}: a workflow the fork doesn't have; keep it only if it builds something the fork ships and needs no upstream secret")

    for rel, pattern, repl in ENFORCE:
        path = ROOT / rel
        if not path.exists():
            continue
        text = path.read_text(encoding="utf-8")
        new = re.sub(pattern, repl, text, count=1)
        if new != text:
            path.write_text(new, encoding="utf-8")
            changed.append(f"restored identity in {rel}")

    key = ROOT / "keys/desktop-update-ed25519.pem"
    if key.exists() and UPSTREAM_UPDATE_KEY in key.read_text(encoding="utf-8"):
        key.unlink()
        changed.append("removed keys/desktop-update-ed25519.pem (upstream's key); generate the fork's with scripts/release/new-desktop-update-key.sh")

    for path in files():
        if path.name in SKIP_NAMES:
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except (UnicodeDecodeError, OSError):
            continue
        new = text
        for old, repl in REPLACEMENTS:
            new = new.replace(old, repl)
        new = brand(new)
        rel = path.relative_to(ROOT)
        if new != text:
            path.write_text(new, encoding="utf-8")
            changed.append(f"rebranded {rel}")
        if "test/resources" in rel.as_posix():  # recorded network answers: never worth reading for links
            continue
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
