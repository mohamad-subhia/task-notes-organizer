# Task & Notes Organizer · Android

Native Android app for tasks, notes and reminders, written in Java with a local SQLite database.
Built at the Syrian Virtual University in 2025 as a team project of four. I did the analysis, planning, UI design and the whole implementation. The team gathered requirements through surveys, tested the app and wrote the test reports.

> **DE** Native Android-App für Aufgaben, Notizen und Erinnerungen (Java, SQLite). Teamprojekt an der Syrian Virtual University, 2025. Analyse, Planung, UI-Design und die gesamte Umsetzung habe ich übernommen. Das Team hat die Anforderungen per Fragebogen erhoben, die App getestet und die Testberichte geschrieben.

| Home | Notes | Tasks |
|---|---|---|
| ![Home](docs/screenshots/home.png) | ![Notes](docs/screenshots/notes.png) | ![Tasks](docs/screenshots/tasks.png) |

| Edit task | Reports | Settings |
|---|---|---|
| ![Edit task](docs/screenshots/edit-task.png) | ![Reports](docs/screenshots/reports.png) | ![Settings](docs/screenshots/settings.png) |

*Screenshots from the debug build on the Android emulator (API 37). Debug builds start with sample data. Release builds start empty.*

## Features

- Tasks with title, description, priority (normal, important, urgent), due date and time
- Exact reminders through `AlarmManager`, delivered as notifications and restored after a reboot (`BOOT_COMPLETED`)
- Notes with tags and live search
- Home screen with greeting, week strip, animated progress ring, live counters and the next open tasks
- Reports with totals and lists of urgent and completed tasks
- Three accent themes and optional button sounds, saved per user
- English, German and Arabic (RTL), following the device language
- Edge-to-edge layout with proper system-bar insets for Android 15+

## Design

- Plus Jakarta Sans as the app typeface and Material Symbols (rounded) icons
- Neutral surfaces with one accent colour per theme and a dark hero card for today's progress
- Cards that show what they contain: a mini checklist for tasks, a tilted sticky note with a folded corner for notes, small bars for reports
- Notes in a two-column board, each tinted by its tag; tasks with a round checkbox and a coloured priority strip
- Motion: staggered entry on the home screen, progress ring and counters animate in, lists slide up item by item, cards react to touch, screens slide in and out

All colours, sizes, texts and animations live in resources, so a theme or a new language is a resource change, not a code change.

## Architecture

```
activities/   UI screens (Main, Tasks, AddEditTask, Notes, AddEditNote, Reports, Settings, Splash)
adapters/     RecyclerView adapters for tasks and notes
services/     business logic (TaskService, NoteService, ReminderService, SettingsService, SoundService)
database/     DatabaseHelper (singleton) and DatabaseContract with 5 tables
models/       Task, Note, Reminder, User, AppSettings
receivers/    ReminderReceiver for alarms and reboot
utils/        constants, date formatting, UI helpers, demo data for debug builds
```

Screens never talk to SQLite directly. Each one calls a service, and the services use the single `DatabaseHelper`.
Tables: `users`, `tasks`, `notes`, `reminders`, `app_settings`. Dates are stored in a fixed ISO format and shown in the device locale.

## Build

Requirements: Android Studio (Otter or newer), JDK 17, Android SDK 36.

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Min SDK 24 (Android 7.0), target SDK 36.

## Stack

Java · Android SDK · SQLite · AlarmManager · Notifications · RecyclerView · Material Components · Gradle (version catalog)
