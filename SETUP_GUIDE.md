# Setup Guide

## Prerequisites

- **Android Studio** — Koala (2024.1) or newer is recommended (anything
  that ships with AGP 8.5+ / a JDK 17 embedded runtime works).
- No manual JDK install needed — Android Studio bundles a compatible JDK.
- An internet connection the first time you open the project, so Gradle
  can download the Android Gradle Plugin, Kotlin plugin, and AndroidX/
  Compose dependencies from `google()` and `mavenCentral()`.

## Opening the project

1. Unzip `VedicClock.zip` somewhere on disk.
2. Open Android Studio → **File → Open** → select the extracted
   `VedicClock` folder (the one containing `settings.gradle.kts` at its
   root) → **Open**.
3. Android Studio will detect the Gradle project and start a sync
   automatically. If it doesn't, click the "Sync Now" banner, or
   **File → Sync Project with Gradle Files**.
4. Wait for the sync + indexing to finish (first sync can take a few
   minutes while dependencies download).

## Running the app

1. Create or select a device:
   - **Emulator**: Tools → Device Manager → Create Device (any phone
     profile, API 24+ system image — a recent API 33/34 image is a good
     default).
   - **Physical device**: enable Developer Options + USB debugging, plug
     in via USB, and accept the debugging prompt.
2. Select the `app` run configuration and your target device in the
   toolbar.
3. Click **Run ▶**. The app should build and install within a minute or
   two on a modern machine.

## Testing the home screen widget

1. After installing the app once (Run ▶ at least one time), go to your
   device/emulator's home screen.
2. Long-press an empty area → **Widgets** → find "Vedic Clock" in the
   list → drag it onto the home screen.
3. It should render with a transparent background (no card behind it),
   showing today's Tithi/Nakshatra/Maas/Moon phase.
4. Tap the "⟳" glyph in the top-right of the widget to force an
   immediate refresh; tap anywhere else on the widget to open the app.
5. The widget also auto-refreshes on a system-scheduled timer (every 30
   minutes) — Android enforces this as a practical minimum regardless of
   what's requested, so don't expect faster automatic updates than that.

## If Gradle sync fails

- **"Unsupported Gradle JDK" or similar** — make sure Android Studio's
  embedded JDK is selected under **Settings → Build, Execution,
  Deployment → Build Tools → Gradle → Gradle JDK** (should default to
  "Embedded JDK 17" or newer).
- **Dependency download errors** — check your network / proxy settings;
  Gradle needs to reach `dl.google.com` and `repo.maven.apache.org` (via
  the `google()`/`mavenCentral()` repositories declared in
  `settings.gradle.kts`).
- **Wrong AGP/Kotlin version conflict** — this project pins AGP 8.5.2 and
  Kotlin 1.9.24 (a known-compatible pairing with Gradle 8.7 and the
  Compose BOM used here). If Android Studio's automatic upgrade assistant
  suggests newer versions, accepting it should generally still work, but
  if you hit build errors after auto-upgrading, revert to the versions in
  `build.gradle.kts`/`gradle-wrapper.properties`.

## Project verification note

This project was assembled in an environment without Android Studio, the
Android SDK, or network access to Google's/Maven's dependency
repositories, so a live Gradle build was **not** performed before
delivery. See `FINAL_SUMMARY.md` for exactly what was checked instead
(syntax/brace-balance sanity checks, manual review of every file) and
what you should verify first when you open the project.
