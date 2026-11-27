#!/usr/bin/env python3
"""Generate a mock Chat Notes backup (JSON) used to take store screenshots.

The output matches app/src/main/java/com/chatnotes/app/backup/BackupModels.kt and can be
imported with "Backup > Import from Backup" in the app. All content is invented.

Usage: make_mock_backup.py [output.json]
"""
import json
import sys
import time

NOW = int(time.time() * 1000)
MIN = 60 * 1000
HOUR = 60 * MIN
DAY = 24 * HOUR


def argb(hex_rgb: str) -> int:
    """0xRRGGBB -> signed 32-bit ARGB int, as Kotlin's Int / Color.toArgb() stores it."""
    v = 0xFF000000 | int(hex_rgb, 16)
    return v - (1 << 32) if v >= 1 << 31 else v


TAGS = {
    "Personal": {"name": "Personal", "color": argb("4CAF50")},
    "Work": {"name": "Work", "color": argb("2196F3")},
    "Ideas": {"name": "Ideas", "color": argb("FF9800")},
    "Travel": {"name": "Travel", "color": argb("9C27B0")},
}


def msg(text, ago_ms, thread=None, checked=False, edited=False):
    t = NOW - ago_ms
    return {
        "text": text,
        "createdAt": t,
        "editedAt": t + MIN if edited else None,
        "thread": thread,
        "checked": checked,
    }


def chat(title, emoji, seed, ago_ms, messages, type="NOTE", pinned=False, tags=(),
         columns=(), folder=None, archived=False):
    return {
        "title": title,
        "emoji": emoji,
        "colorSeed": seed,
        "createdAt": NOW - ago_ms,
        "pinned": pinned,
        "messages": messages,
        "type": type,
        "archived": archived,
        "tags": [TAGS[t] for t in tags],
        "tableColumns": [
            {"name": n, "columnType": ct} for n, ct in columns
        ],
        "folder": folder,
    }


def row(*cells):
    return json.dumps(list(cells), ensure_ascii=False, separators=(",", ":"))


def thread(title, ago_ms, messages, type="NOTE"):
    return chat(title, "\U0001F9F5", 0, ago_ms, messages, type=type)


chats = []

# ---- Notes -------------------------------------------------------------------------
chats.append(chat(
    "Ideas", "\U0001F4A1", 3, 20 * DAY, pinned=True, tags=("Ideas",),
    messages=[
        msg("App idea: a tiny habit tracker that lives in a chat", 3 * DAY + 2 * HOUR),
        msg("Keep it offline, no accounts, no tracking", 3 * DAY + HOUR),
        msg("Maybe export to markdown so notes are never locked in", 2 * DAY),
        msg("Look into: https://f-droid.org", 5 * HOUR),
        msg("Sketch the icon tonight ✏️", 25 * MIN),
    ]))

chats.append(chat(
    "Trip to Lisbon", "\U0001F4CC", 7, 30 * DAY, tags=("Travel", "Personal"),
    messages=[
        msg("Flights: Thursday morning, back on Sunday evening", 6 * DAY),
        msg("Hotel near Alfama, breakfast included", 6 * DAY - HOUR),
        msg("Must see: Belém Tower, LX Factory, Tram 28", 4 * DAY,
            thread=thread("Must see: Belém Tower, LX Factory, Tram 28", 4 * DAY, [
                msg("Belém Tower: go early to avoid the queue", 4 * DAY - HOUR),
                msg("Try the pastries at the bakery next door", 4 * DAY - 2 * HOUR),
            ])),
        msg("Book the day trip to Sintra", 2 * DAY),
        msg("Pack: charger, comfortable shoes, rain jacket", 3 * HOUR, edited=True),
    ]))

chats.append(chat(
    "Book notes", "\U0001F4DA", 11, 45 * DAY, tags=("Personal",), folder="Personal",
    messages=[
        msg("Atomic Habits: small changes, remarkable results", 9 * DAY),
        msg("“You do not rise to the level of your goals. You fall to the level of your systems.”", 9 * DAY - HOUR),
        msg("Next up: Deep Work", 1 * DAY),
    ]))

chats.append(chat(
    "Project kickoff", "\U0001F3AF", 5, 12 * DAY, tags=("Work",), folder="Work",
    messages=[
        msg("Goals for Q1: ship the beta, collect feedback", 5 * DAY),
        msg("Owner: me. Review every Friday", 5 * DAY - 2 * HOUR),
        msg("Open question: how to handle migrations?", 6 * HOUR),
    ]))

chats.append(chat(
    "Pancakes", "\U0001F373", 2, 60 * DAY, folder="Recipes", tags=("Personal",),
    messages=[
        msg("200 g flour, 2 eggs, 300 ml milk, a pinch of salt", 14 * DAY),
        msg("Rest the batter for 15 minutes, medium heat", 14 * DAY - HOUR),
        msg("Serve with lemon and sugar, or maple syrup", 14 * DAY - 2 * HOUR),
    ]))

chats.append(chat(
    "Lasagna", "\U0001F373", 10, 35 * DAY, folder="Recipes", tags=("Personal",),
    messages=[
        msg("Ragu: beef and pork mince, carrot, celery, onion, red wine", 9 * DAY),
        msg("Simmer the ragu for at least 2 hours, stirring now and then", 9 * DAY - HOUR),
        msg("Layers: pasta sheets, ragu, bechamel, parmesan. Repeat 4 times", 9 * DAY - 2 * HOUR),
        msg("Bake at 190 \u00b0C for 40 minutes, rest 10 before cutting", 9 * DAY - 3 * HOUR),
    ]))

chats.append(chat(
    "Hummus", "\U0001F373", 3, 28 * DAY, folder="Recipes",
    messages=[
        msg("1 tin of chickpeas, 2 tbsp tahini, 1 lemon, 1 garlic clove", 8 * DAY),
        msg("Blend with 3 tbsp ice-cold water until very smooth", 8 * DAY - HOUR),
        msg("Top with olive oil and paprika", 8 * DAY - 2 * HOUR),
    ]))

chats.append(chat(
    "Pinsa", "\U0001F373", 6, 21 * DAY, folder="Recipes", tags=("Personal",),
    messages=[
        msg("Dough: 70% hydration, 24 h in the fridge", 6 * DAY),
        msg("Shape it oval and stretch gently, don't use a rolling pin", 6 * DAY - HOUR),
        msg("Very hot oven, 5 minutes, toppings after the first bake", 6 * DAY - 2 * HOUR),
    ]))

chats.append(chat(
    "Focaccia", "\U0001F373", 8, 14 * DAY, folder="Recipes",
    messages=[
        msg("500 g flour, 400 ml water, 10 g salt, 3 g yeast", 4 * DAY),
        msg("Fold the dough every 30 minutes, 3 times", 4 * DAY - HOUR),
        msg("Dimple with oil and brine, flaky salt and rosemary on top", 4 * DAY - 2 * HOUR),
    ]))

# ---- Checklists --------------------------------------------------------------------
chats.append(chat(
    "Groceries", "\U0001F6D2", 9, 6 * DAY, type="CHECKLIST", pinned=True, tags=("Personal",),
    messages=[
        msg("Milk", 3 * HOUR, checked=True),
        msg("Bread", 3 * HOUR - MIN, checked=True),
        msg("Vegetables for the week", 2 * HOUR,
            thread=thread("Vegetables for the week", 2 * HOUR, [
                msg("Tomatoes", 2 * HOUR - MIN, checked=True),
                msg("Zucchini", 2 * HOUR - 2 * MIN, checked=True),
                msg("Spinach", 2 * HOUR - 3 * MIN),
            ], type="CHECKLIST")),
        msg("Coffee beans", HOUR),
        msg("Olive oil", 50 * MIN),
    ]))

chats.append(chat(
    "Weekend plan", "\U0001F3AF", 4, 4 * DAY, type="CHECKLIST", tags=("Personal",),
    messages=[
        msg("Laundry", 2 * DAY, checked=True),
        msg("Call the family", 2 * DAY - HOUR, checked=True),
        msg("Clean the bike", DAY),
        msg("Plan next week", 20 * HOUR),
    ]))

chats.append(chat(
    "Release v0.1", "\U0001F4CC", 6, 8 * DAY, type="CHECKLIST", tags=("Work",), folder="Work",
    messages=[
        msg("Write the README", 3 * DAY, checked=True),
        msg("Take screenshots", 3 * DAY - HOUR),
        msg("Tag the release", 2 * DAY),
    ]))

chats.append(chat(
    "Dinner ideas", "\U0001F6D2", 12, 7 * DAY, type="CHECKLIST", folder="Recipes", tags=("Personal",),
    messages=[
        msg("Veggie curry with rice", 2 * DAY, checked=True),
        msg("Homemade pizza", 2 * DAY - HOUR),
        msg("Lentil soup", DAY),
        msg("Tacos night", 20 * HOUR),
    ]))

# ---- Tables ------------------------------------------------------------------------
chats.append(chat(
    "Reading list", "\U0001F4DA", 8, 40 * DAY, type="TABLE", pinned=True, tags=("Personal",),
    columns=[("Title", "TEXT"), ("Finished", "DATE"), ("Rating", "STARS")],
    messages=[
        msg(row("Atomic Habits", "2026-09-12", "5"), 40 * DAY),
        msg(row("Deep Work", "2026-10-03", "4"), 30 * DAY),
        msg(row("The Pragmatic Programmer", "2026-10-28", "5"), 20 * DAY),
        msg(row("Thinking, Fast and Slow", "2026-11-09", "3"), 10 * DAY),
        msg(row("Four Thousand Weeks", "2026-11-21", "4"), 3 * DAY),
    ]))

chats.append(chat(
    "Workouts", "\U0001F4AA", 1, 25 * DAY, type="TABLE", tags=("Personal",),
    columns=[("Exercise", "TEXT"), ("Date", "DATE"), ("Effort", "STARS")],
    messages=[
        msg(row("Running 5 km", "2026-11-18", "3"), 8 * DAY),
        msg(row("Push-ups 4x15", "2026-11-20", "4"), 6 * DAY),
        msg(row("Cycling 20 km", "2026-11-22", "4"), 4 * DAY),
        msg(row("Yoga", "2026-11-24", "2"), 2 * DAY),
    ]))

folders = [
    {"title": "Work", "emoji": "\U0001F4C1", "colorSeed": 0, "createdAt": NOW - 40 * DAY,
     "pinned": True, "showInMainLists": True},
    {"title": "Recipes", "emoji": "\U0001F4C1", "colorSeed": 0, "createdAt": NOW - 55 * DAY,
     "pinned": False, "showInMainLists": True},
    {"title": "Personal", "emoji": "\U0001F4C1", "colorSeed": 0, "createdAt": NOW - 50 * DAY,
     "pinned": False, "showInMainLists": True},
]

payload = {"version": 1, "exportedAt": NOW, "chats": chats, "folders": folders}

out = sys.argv[1] if len(sys.argv) > 1 else "mock-backup.json"
with open(out, "w", encoding="utf-8") as f:
    json.dump(payload, f, ensure_ascii=False, indent=2)
print(f"wrote {out}: {len(chats)} chats, {len(folders)} folders")
