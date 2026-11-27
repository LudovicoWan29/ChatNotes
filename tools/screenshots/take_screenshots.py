#!/usr/bin/env python3
"""Take the F-Droid / README screenshots automatically on an Android EMULATOR.

What it does:
  1. generates the mock backup (make_mock_backup.py) and pushes it to the emulator,
  2. installs the debug APK on a clean app state (intro skipped),
  3. imports the mock backup through the app's own "Import from Backup" flow,
  4. drives the UI (adb + uiautomator) and saves PNGs into
     fastlane/metadata/android/en-US/images/phoneScreenshots/ (1.png, 2.png, ...).

Safety: it only talks to a device whose serial starts with "emulator-", and it clears the
app's data there. It refuses to run against a real phone.

Usage:
  ./gradlew assembleDebug
  emulator -avd Pixel_7 -no-snapshot &        # or any emulator, started beforehand
  tools/screenshots/take_screenshots.py [--serial emulator-5554] [--out DIR] [--light]

Needs: adb in PATH, python3. The UI is located by visible text / content description, so a
change of labels in the app may require adjusting the STEPS below.
"""
import argparse
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parent.parent
PKG = "io.github.ludovicowan29.chatnotes"
APK = REPO / "app/build/outputs/apk/debug/app-debug.apk"
DEFAULT_OUT = REPO / "fastlane/metadata/android/en-US/images/phoneScreenshots"


class Device:
    def __init__(self, serial):
        if not serial.startswith("emulator-"):
            sys.exit(f"Refusing to run on '{serial}': only emulators are allowed.")
        self.serial = serial

    def adb(self, *args, check=True, binary=False):
        r = subprocess.run(["adb", "-s", self.serial, *args], capture_output=True, check=False)
        if check and r.returncode != 0:
            sys.exit(f"adb {' '.join(args)} failed: {r.stderr.decode(errors='replace')}")
        return r.stdout if binary else r.stdout.decode(errors="replace")

    def shell(self, cmd, **kw):
        return self.adb("shell", cmd, **kw)

    # ---- UI inspection -------------------------------------------------------------
    def nodes(self):
        for _ in range(5):
            self.shell("uiautomator dump /sdcard/ui.xml >/dev/null 2>&1", check=False)
            xml = self.adb("exec-out", "cat", "/sdcard/ui.xml", check=False)
            try:
                root = ET.fromstring(xml)
                break
            except ET.ParseError:
                time.sleep(0.5)
        else:
            return []
        out = []
        for n in root.iter("node"):
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", n.get("bounds", ""))
            if not m:
                continue
            x1, y1, x2, y2 = map(int, m.groups())
            out.append({
                "text": n.get("text", ""),
                "desc": n.get("content-desc", ""),
                "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
                "w": x2 - x1, "h": y2 - y1,
            })
        return out

    def find(self, label, exact=True):
        def hit(n):
            vals = (n["text"], n["desc"])
            return any((v == label) if exact else (label.lower() in v.lower()) for v in vals if v)
        for n in self.nodes():
            if hit(n):
                return n
        return None

    def wait(self, label, timeout=15, exact=True):
        end = time.time() + timeout
        while time.time() < end:
            n = self.find(label, exact)
            if n:
                return n
            time.sleep(0.7)
        sys.exit(f"Timed out waiting for '{label}'. Is the app's label text different?")

    def tap_xy(self, x, y):
        self.shell(f"input tap {x} {y}")
        time.sleep(0.8)

    def tap(self, label, timeout=15, exact=True):
        n = self.wait(label, timeout, exact)
        self.tap_xy(n["cx"], n["cy"])

    def back(self):
        self.shell("input keyevent KEYCODE_BACK")
        time.sleep(0.8)

    def go_home(self):
        """Press back until the chat list (bottom tab bar) is showing."""
        for _ in range(4):
            if self.find("Checklists"):
                return
            self.back()
            time.sleep(0.5)
        sys.exit("Could not get back to the chat list")

    def hide_keyboard(self):
        """Close the on-screen keyboard if it is showing (the thread screen focuses its input)."""
        if "mInputShown=true" in self.shell("dumpsys input_method | grep mInputShown", check=False):
            self.shell("input keyevent KEYCODE_BACK")
            time.sleep(0.8)

    def swipe_up(self):
        self.shell("input swipe 540 1700 540 800 300")
        time.sleep(0.6)

    def hold_swipe(self, x, y, dx, steps=6):
        """Press at (x, y) and drag right by dx px, leaving the finger down. Call release() after."""
        self.shell(f"input motionevent DOWN {x} {y}")
        for i in range(1, steps + 1):
            self.shell(f"input motionevent MOVE {x + dx * i // steps} {y}")
        time.sleep(0.6)

    def release(self, x, y, back_to=None):
        """Lift the finger. back_to: drag back first so the swipe is cancelled, not completed."""
        if back_to is not None:
            self.shell(f"input motionevent MOVE {back_to} {y}")
        self.shell(f"input motionevent UP {x if back_to is None else back_to} {y}")
        time.sleep(0.8)

    def screenshot(self, path: Path):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(self.adb("exec-out", "screencap", "-p", binary=True))
        print("  saved", path.relative_to(REPO) if path.is_relative_to(REPO) else path)


def prepare(dev: Device, dark: bool):
    if not APK.exists():
        sys.exit(f"{APK} not found. Run ./gradlew assembleDebug first.")
    dev.adb("wait-for-device")
    print("Installing debug APK on", dev.serial)
    dev.adb("install", "-r", "-g", str(APK))
    dev.shell(f"pm clear {PKG}")

    # skip the intro/demo on first launch (written via a pushed file: shell quoting mangles XML)
    prefs = Path("/tmp/chatnotes-intro_prefs.xml")
    prefs.write_text("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n"
                     "<map><boolean name=\"intro_seen\" value=\"true\" /></map>\n")
    dev.adb("push", str(prefs), "/data/local/tmp/intro_prefs.xml")
    dev.shell(f"run-as {PKG} sh -c 'mkdir -p shared_prefs && cp /data/local/tmp/intro_prefs.xml shared_prefs/intro_prefs.xml'")

    # The AVD's "pixel_7" display-emulation overlays can leave the status bar clipped
    # (half-cut clock and icons). They are re-enabled on every emulator boot, so switch them off here.
    for ov in ("com.android.systemui.emulation.pixel_7", "com.android.internal.emulation.pixel_7"):
        dev.shell(f"cmd overlay disable --user 0 {ov}", check=False)
    time.sleep(3)

    # clean status bar + fixed theme
    dev.shell("settings put global sysui_demo_allowed 1")
    # leave any demo mode left over from a previous run first, or the status bar can render clipped
    dev.shell("am broadcast -a com.android.systemui.demo -e command exit", check=False)
    time.sleep(1.5)
    for c in ("-e command enter",
              "-e command clock -e hhmm 1200",
              "-e command battery -e level 100 -e plugged false",
              "-e command network -e wifi show -e level 4 -e mobile hide",
              "-e command notifications -e visible false"):
        dev.shell(f"am broadcast -a com.android.systemui.demo {c}", check=False)
    time.sleep(1.5)
    dev.shell(f"cmd uimode night {'yes' if dark else 'no'}")
    dev.shell("settings put global window_animation_scale 0; "
              "settings put global transition_animation_scale 0; "
              "settings put global animator_duration_scale 0")

    # mock data
    mock = Path("/tmp/chatnotes-mock-backup.json")
    subprocess.run([sys.executable, str(HERE / "make_mock_backup.py"), str(mock)], check=True)
    dev.adb("push", str(mock), "/sdcard/Download/chat-notes-mock-backup.json")


def import_mock(dev: Device):
    print("Importing mock backup through the app")
    dev.shell(f"am start -n {PKG}/com.chatnotes.app.MainActivity")
    time.sleep(2)
    # top-right overflow menu -> Backup -> Import from Backup
    dev.tap("More options")
    dev.tap("Backup")
    dev.tap("Import from Backup")
    # system document picker: open Downloads, then pick ONLY the mock file by its exact name
    dev.wait("Show roots", timeout=20)
    if not dev.find("chat-notes-mock-backup.json"):
        dev.tap("Show roots")
        dev.tap("Downloads")
    dev.tap("chat-notes-mock-backup.json")
    dev.tap("Merge")
    time.sleep(2)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--serial", default="emulator-5554")
    ap.add_argument("--out", default=str(DEFAULT_OUT))
    ap.add_argument("--light", action="store_true", help="use the light theme (default: dark)")
    ap.add_argument("--skip-setup", action="store_true", help="reuse the already-imported data")
    args = ap.parse_args()

    dev = Device(args.serial)
    out = Path(args.out)

    if not args.skip_setup:
        prepare(dev, dark=not args.light)
        import_mock(dev)
    else:
        dev.shell(f"am force-stop {PKG}")
        dev.shell(f"am start -n {PKG}/com.chatnotes.app.MainActivity")
        time.sleep(2)

    # ---- Screens ------------------------------------------------------------------
    n = 0

    def snap():
        nonlocal n
        n += 1
        time.sleep(0.8)
        dev.hide_keyboard()
        dev.screenshot(out / f"{n}.png")

    print("Taking screenshots")
    # 1. chat list (notes tab)
    dev.wait("Ideas")
    snap()

    # 2. a note thread
    dev.tap("Trip to Lisbon")
    dev.wait("Book the day trip to Sintra")
    snap()

    # 3. the swipe gesture, caught half way on a message that has a thread (arrow revealed)
    node = dev.wait("Must see:", exact=False)
    y = node["cy"]
    dev.hold_swipe(60, y, dx=300)
    snap()

    # 4. ...and letting go opens that message's thread
    dev.release(360, y)
    dev.wait("Bel\u00e9m Tower: go early", exact=False, timeout=10)
    snap()
    dev.go_home()

    # 5. a checklist with a nested entry
    dev.tap("Checklists")
    dev.tap("Groceries")
    dev.wait("Coffee beans")
    snap()
    dev.go_home()

    # 6. a table
    dev.tap("Tables")
    dev.tap("Reading list")
    dev.wait("Atomic Habits", exact=False)
    snap()
    dev.go_home()

    # 7. folders (including the Recipes folder)
    dev.tap("Folders")
    dev.wait("Recipes")
    snap()

    # 8. inside the Recipes folder
    dev.tap("Recipes")
    dev.wait("Pancakes")
    snap()

    dev.shell("am broadcast -a com.android.systemui.demo -e command exit", check=False)
    print("Done:", n, "screenshots in", out)


if __name__ == "__main__":
    main()
