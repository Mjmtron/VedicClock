# Advanced Guide

## Swapping in a higher-precision astronomical engine

`AstronomicalEngine.kt` currently implements a low-precision Meeus-style
truncated series (the fallback explicitly allowed by the original spec,
since the referenced "JyotishVeda" engine source wasn't available when
this project was built). Everything downstream (`Panchang.kt`,
`HistoricalConverterCard.kt`, the Nakshatra wheel) only depends on 4
functions:

```kotlin
object AstronomicalEngine {
    fun toJulianDay(epochMillis: Long): Double
    fun sunEclipticLongitude(jd: Double): Double   // tropical, degrees
    fun moonEclipticLongitude(jd: Double): Double  // tropical, degrees
    fun lahiriAyanamsa(jd: Double): Double         // degrees
}
```

To swap in a higher-precision engine (VSOP87 for the Sun, ELP2000 or a
fuller Meeus series for the Moon, or a ported JyotishVeda engine if you
have that source available):

1. Keep the same function signatures (or add new ones and adapt
   `sunSiderealLongitude`/`moonSiderealLongitude`/`elongation`, which are
   thin wrappers around the two `*EclipticLongitude` functions).
2. Replace the bodies of `sunEclipticLongitude` / `moonEclipticLongitude`
   with calls into your new engine.
3. Everything else — `Panchang`, the Nakshatra wheel, the historical
   converter — will pick up the improved precision automatically, since
   they never touch the raw series terms directly.
4. If your new engine returns geocentric apparent longitude with nutation
   already applied, you can simplify/remove the aberration-adjustment
   comments in this file — but functionally nothing else needs to change.

If you're integrating an actual JyotishVeda module as a separate Gradle
module (e.g. `:jyotishveda-core`), add it to `settings.gradle.kts`
(`include(":app", ":jyotishveda-core")`) and add
`implementation(project(":jyotishveda-core"))` to `app/build.gradle.kts`,
then have `AstronomicalEngine` delegate to it.

## Customization

- **Colors**: everything routes through `ui/theme/Color.kt` — change
  `PrimaryGold`/`AccentCyan`/`BackgroundNavy` there and it propagates
  everywhere (cards, rings, wheel highlight, nav bar).
- **Festivals**: add/remove entries in `data/Festivals.kt`; the list
  renders automatically in `FestivalListCard`.
- **Historical dates**: add/remove entries in `data/HistoricalDates.kt`
  (`bceYear` uses the traditional "N BCE" label; the class converts to
  astronomical year numbering internally).
- **Loka multipliers**: edit `data/Lokas.kt`. The ViewModel picks up any
  new/changed multiplier automatically — no other code changes needed.
- **minSdk**: currently 24. Compose itself supports API 21+, but some of
  the Material3 components used here (e.g. `ModalBottomSheet`) may have
  slightly different behavior on very old API levels — test on a real
  API 24 device/emulator if you lower this further.

## Adding the optional enhancements

The spec's optional-enhancement list (custom adaptive icon, settings via
DataStore, share intent, Room-backed favorites, WorkManager festival
notifications, multi-language `values-<locale>` resources) was **not**
implemented in this delivery beyond the placeholder adaptive icon —
implementing all of them would roughly double the codebase. Suggested
entry points if you want to add them yourself:

- **Settings/DataStore**: create `data/SettingsRepository.kt` wrapping
  `androidx.datastore:datastore-preferences`, inject into
  `VedicClockViewModel` via its constructor (swap the no-arg
  `viewModel()` call in `VedicClockNavHost` for a factory).
- **Share**: add an `Intent.ACTION_SEND` call from a new button on
  `PanchangCard`, building the share text from the current
  `PanchangState`.
- **Room favorites**: add a `:data` module or local `AppDatabase.kt` with
  a `FavoriteDateDao`; surface a star/save button on
  `HistoricalConverterCard`.
- **WorkManager festival reminders**: schedule a periodic
  `CoroutineWorker` that walks `Festivals.all`, computes the next
  occurrence via `Panchang`, and posts a notification a day ahead.
- **Multi-language**: duplicate `res/values/strings.xml` into
  `res/values-hi/strings.xml` (Hindi), `res/values-<locale>/strings.xml`,
  etc., translating each `<string>` value — no code changes required,
  Android's resource system handles locale selection automatically.
