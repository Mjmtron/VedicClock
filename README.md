# Vedic Clock (वेदिक समय)

A native Android app (Kotlin + Jetpack Compose) for real-time Vedic
timekeeping, the Hindu luni-solar calendar (Panchangam), and a historical
Tithi converter.

## What's inside

- **Vedic time system** — live-updating rings for Nimesha, Kashtha, Kala,
  Muhurta, Prahara, and Ahoratra, each drawn with a Compose `Canvas` arc.
- **Loka selector** — all 14 traditional Lokas (7 upper realms + 7
  Patalas), with Bhuloka/Prithvi centered between them; pick any realm
  to simulate the clock at its traditional or illustrative time-flow
  speed.
- **Panchangam** — Tithi, Nakshatra (+ pada), Maas, Paksha, and Adhik Maas
  detection, plus Moon phase/illumination.
- **Hindu Months & Year** — all 12 month names with the current one
  highlighted, an Adhik Maas explainer, and the current Samvatsara
  (60-year cycle name), Vikram Samvat, and Shaka Samvat year numbers.
- **Nakshatra Chakra** — a 27-point wheel with the current Nakshatra and
  the Moon's exact position highlighted.
- **Festival calendar** — 15 major festivals with their traditional Tithi
  (or solar/Hijri) basis.
- **Your Own Conversion** — enter any date to see its Panchang, or enter
  an offset ("N years/days ago") to find the matching date.
- **Historical Tithi converter** — Rama Janma, Krishna Janma, the
  Mahabharata War, and Buddha Purnima, converted to years/days/Tithis
  elapsed from today.
- **Yugas & Kalpa** — traditional durations of each Yuga/Mahayuga/
  Manvantara/Kalpa, plus years remaining until the current Yuga and
  Kalpa end.
- **Home screen widget** — a transparent-background Glance widget
  showing today's Panchang at a glance.

## Tech stack

- Kotlin, Jetpack Compose, Material3
- MVVM: `VedicClockViewModel` exposes `StateFlow`s driven by a 100ms
  coroutine ticker
- Home screen widget via Jetpack Glance (`androidx.glance:glance-appwidget`)
- No third-party charting or astronomy libraries — all Canvas drawing and
  astronomical math is hand-written
- Gradle Kotlin DSL, AGP 8.5.2, Kotlin 1.9.24, Compose BOM 2024.06.00

## Precision note

The astronomical engine (`AstronomicalEngine.kt`) is a **low-precision
Meeus-style truncated series**, not the full JyotishVeda engine referenced
in the original spec (that source wasn't available when this project was
built — see `ADVANCED_GUIDE.md` for how to swap in a higher-precision
engine later). It's accurate enough for Tithi/Nakshatra/Paksha
classification but is not observatory-grade.

## Getting started

See `SETUP_GUIDE.md` to open and run the project, and
`BUILD_APK_INSTRUCTIONS.md` to produce a debug or signed release build.

## Verification status

See `FINAL_SUMMARY.md` for exactly what was and wasn't verified in this
environment (no live Gradle/Android SDK was available here — see that
file before your first build).
