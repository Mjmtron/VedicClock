# Features

## 1. Vedic Time System

- All 6 units (Nimesha, Kashtha, Kala, Muhurta, Prahara, Ahoratra) update
  live via a `kotlinx.coroutines` 100ms ticker in `VedicClockViewModel`
  (`viewModelScope.launch { while (true) { delay(100); ... } }`) — not a
  UI-thread `Handler`.
- Each unit is rendered as a circular progress ring
  (`ui/components/VedicTimeRing.kt`) using Compose `Canvas.drawArc`, with
  a background track arc and a foreground progress arc, animated with
  `animateFloatAsState`.
- Each ring shows its live progress percentage in the center, plus the
  wall-clock time (`HH:mm:ss`) at which the current unit instance began.
- Dark navy background with gold/cyan accent rings, alternating by unit.

## 2. Loka Selector

- **All 14 traditional Lokas** — defined in `data/Lokas.kt`: the 7 upper
  realms (Satyaloka, Tapoloka, Janaloka, Maharloka, Swarloka,
  Bhuvarloka, and Bhuloka/Earth) and the 7 Patalas below Bhuloka (Atala,
  Vitala, Sutala, Talatala, Mahatala, Rasatala, Patala).
- Picker UI is a Material3 `ModalBottomSheet`
  (`ui/components/LokaPickerSheet.kt`), now a scrollable `LazyColumn` of
  all 14 realms with **Bhuloka/Prithvi rendered front-and-center** —
  literally positioned between an "▲ Upper Lokas" section header (6
  realms above) and a "▼ Patalas — Lower Lokas" section header (7
  realms below), with its row given a distinct gold border to mark it
  as the center realm, matching the classical cosmology where Earth is
  the boundary world between the six heavens and the seven
  netherworlds.
- Only Bhuloka (1×) and Swarloka (360×, the traditional "1 deva-year =
  360 human years" ratio) reflect a real scriptural time ratio — the
  other 12 multipliers are this app's own illustrative extrapolation
  (faster the higher the Loka, slower the deeper the Patala), clearly
  labeled as such in both the picker UI and the doc comment on
  `Lokas.kt`.
- Selecting any Loka updates `VedicClockViewModel.selectedLoka`, read on
  the next 100ms tick to scale simulated-time speed live.
- A `Snackbar` confirms the change. Default on launch: Bhuloka
  (Prithvi).

## 3. Hindu Calendar (Panchangam)

- **Tithi** (1–30): from Moon–Sun elongation ÷ 12°, with traditional
  names (Pratipada..Chaturdashi, Purnima/Amavasya) and Paksha.
- **Nakshatra** (27, named): from sidereal Moon longitude (Lahiri
  ayanamsa), including which of the 4 padas (quarters) the Moon is in.
- **Maas** (12 lunar months): Amanta-system approximation from the Sun's
  sidereal rashi.
- **Paksha**: Shukla (waxing, Tithi 1–15) / Krishna (waning, Tithi
  16–30).
- **Adhik Maas**: flagged via an approximate "same rashi at both
  surrounding new moons" check.
- **Moon phase**: 8-way phase name (New Moon → Waning Crescent) plus
  illumination percentage (0–100%) from the phase angle.
- All of the above is bundled into `PanchangCard.kt` under a single
  "Today's Panchangam" card, refreshed once per second by the
  ViewModel (Sun/Moon longitude doesn't need 100ms-resolution updates).
- Sanskrit terms are transliterated to English throughout (Tithi names,
  Nakshatra names, Maas names, Paksha names).

## 3b. Hindu Months, Adhik Maas & Hindu Year (`HinduCalendarInfoCard.kt`)

- Added to the CALENDAR tab, right below the Panchang card (nothing
  existing was removed).
- **All 12 month names** (`data/HinduMonths.kt`), Chaitra through
  Phalguna, always shown, with the current month highlighted in gold.
- An explicit **Adhik Maas explainer** — states what an intercalary
  month is, and whether the *current* month is one.
- **Hindu Year info** (`calc/HinduYear.kt`): the current **Samvatsara**
  name (the 60-year named-year cycle, `data/SamvatsaraNames.kt`), plus
  the current **Vikram Samvat** and **Shaka Samvat** year numbers — the
  two most common Hindu-calendar year-numbering systems.
- The full list of all **60 Samvatsara names** is shown for reference,
  so you can see where the current year falls in the cycle.
- Documented approximation: the calendar-year rollover (Chaitra Shukla
  Pratipada, which falls in March/early April and shifts slightly every
  year) is approximated with a fixed "April 1" cutoff rather than an
  exact Tithi-based rollover — see the doc comment on `HinduYear.kt`.

## 4. Nakshatra Chakra (27-point wheel)

- Drawn entirely with Compose `Canvas` in `ui/components/NakshatraWheel.kt`
  — tick marks + abbreviated labels for all 27 Nakshatras around a
  circle, using `TextMeasurer`/`drawText` (no native-canvas fallback
  needed).
- The current Nakshatra's tick + arc segment is highlighted in red
  (`NakshatraHighlight` = `#FF5252`).
- A cyan dot marks the Moon's exact sidereal-degree position on the
  wheel, so you can see how far through the current Nakshatra it is.
- Recomputed whenever `PanchangState` updates (once per second).

## 5. Historical Tithi Converter

- 4 pre-loaded dates (`data/HistoricalDates.kt`): Rama Janma (~5114 BCE),
  Krishna Janma (~3228 BCE), Mahabharata War (~3139 BCE), Buddha Purnima
  (~623 BCE).
- For each: years ago, total days elapsed, total Tithis elapsed, and the
  Tithi/Paksha at the (nominal Jan-1-anchored) event date — all shown in
  `ui/components/HistoricalConverterCard.kt`.
- Proleptic-calendar → Julian Day conversion is implemented in
  `AstronomicalEngine.julianDayFromCalendar`.
- Every card carries an explicit note that these are approximate,
  traditional dates, not astronomically-attested events.

## 6. Festival Calendar

- 15 festivals in `data/Festivals.kt`: Makar Sankranti, Vasant Panchami,
  Maha Shivaratri, Holi, Rama Navami, Hanuman Jayanti, Mahavir Jayanti,
  Buddha Purnima, Eid-ul-Fitr, Eid-ul-Adha, Janmashtami, Ganesh
  Chaturthi, Navaratri, Dussehra, Diwali.
- Each festival records its date **basis** — `TITHI` (Maas + Paksha +
  Tithi number), `SOLAR` (Sankranti-based, e.g. Makar Sankranti), or
  `ISLAMIC_LUNAR` (Eid dates, which follow the Hijri calendar rather than
  the Hindu luni-solar calendar — flagged explicitly rather than
  mis-modeled as Tithi-based).
- Rendered as a scrollable list (`ui/components/FestivalListCard.kt`)
  inside the Calendar tab, each row showing name, Sanskrit name, basis
  label, and a one-line description.

## 7. Your Own Conversion (custom converter)

- Added to the CONVERTER tab, above the 4 pre-loaded historical dates
  (nothing existing was removed — this sits alongside them).
- `ui/components/CustomConverterCard.kt` offers two modes, chosen via
  `FilterChip`s:
  - **Enter a Date** — type any Year (with a BCE/CE toggle), Month, and
    Day, and see that date's full Panchang (Tithi, Nakshatra, Maas, Moon
    phase) plus how many days/years/Tithis separate it from today.
  - **Years/Days Ago** — type an amount, choose Years or Days, and Ago
    (past) or From now (future), and see which calendar date that lands
    on, plus that date's Panchang.
- Built on the same `AstronomicalEngine.julianDayFromCalendar` /
  `Panchang.calculate` used by the historical converter, plus a new
  inverse conversion, `AstronomicalEngine.calendarDateFromJulianDay`
  (JD → calendar date, Meeus ch. 7), for the "Years/Days Ago" mode.

## 8. Yugas & Kalpa

- Added to the CONVERTER tab, below the historical dates.
- `data`/`calc/YugaKalpa.kt` encodes the traditional (Puranic) durations
  of the 4 Yugas, the Mahayuga, the Manvantara, and the Kalpa, plus the
  traditional "current position" (7th Manvantara, 28th Mahayuga, Kali
  Yuga, traditionally begun 18 Feb 3102 BCE).
- `ui/components/YugaKalpaCard.kt` shows:
  - The duration of each Yuga, the Mahayuga, the Manvantara, and the
    Kalpa.
  - Years elapsed in the current Kali Yuga, and years remaining until it
    ends.
  - Years elapsed in the current Kalpa, and years remaining until it
    ends.

## 9. Home Screen Widget

- Built with **Jetpack Glance** (`androidx.glance:glance-appwidget`),
  Compose-based home-screen widget support — `widget/VedicClockWidget.kt`,
  `widget/VedicClockWidgetReceiver.kt`, `widget/RefreshWidgetAction.kt`.
- **Transparent background**: no `.background(...)` modifier is applied
  anywhere in the widget's layout, so it renders directly on the home
  screen wallpaper with no card/box behind it — just text in the app's
  existing gold/cyan/white palette.
- Shows the daily Panchang at a glance: Tithi + Paksha, Nakshatra, Maas
  (+ Adhik flag), Moon phase, and a last-updated timestamp.
- Tapping the widget body opens the app; tapping the "⟳" glyph forces an
  immediate refresh (`RefreshWidgetAction`) without waiting for the
  system's periodic update.
- System-scheduled refresh every 30 minutes
  (`res/xml/vedic_clock_widget_info.xml`,
  `updatePeriodMillis="1800000"` — the practical minimum Android
  enforces regardless of a shorter requested value; widgets can't run
  the in-app 100ms ticker).
- Resizable both directions, default size ~3×2 home-screen cells.

## Design system

- Dark navy (`#0A0E27`) background throughout; glassmorphic cards via
  `Modifier.background(Color.White.copy(alpha = 0.08f))` + a subtle
  border (no gradient library).
- Gold (`#FFD700`) primary / cyan (`#4ECDC4`) accent color pairing.
- Material3 `NavigationBar` for the 3-tab bottom navigation
  (`ui/screens/VedicClockNavHost.kt`), backed by
  `androidx.navigation:navigation-compose`.
- Splash screen via `androidx.core:core-splashscreen` (optional
  enhancement, included).
