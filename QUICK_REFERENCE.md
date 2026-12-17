# Quick Reference

## Tabs

| Tab | Screen file | Contents |
|---|---|---|
| ⏰ TIME | `TimeScreen.kt` | 6 Vedic time rings + Loka picker button |
| 📅 CALENDAR | `CalendarScreen.kt` | Panchang card + Nakshatra wheel + Festival list |
| 🔮 CONVERTER | `ConverterScreen.kt` | 4 historical-date conversion cards |

## Vedic time units (Ahoratra subdivision)

| Unit | Length | Notes |
|---|---|---|
| Nimesha | derived from Kashtha/15 | smallest ring |
| Kashtha | 15 Nimesha | |
| Kala | 30 Kashtha | |
| Muhurta | 2 Kala = 48 min | anchored to modern convention |
| Prahara | 3 Muhurta = 3 h | 8 Prahara/day |
| Ahoratra | 8 Prahara = 24 h | full day |

See the doc comment at the top of `VedicTimeCalculator.kt` for why
Muhurta/Prahara/Ahoratra are anchored to clean modern durations rather
than telescoped purely from the 0.213s Nimesha seed.

## Lokas

| Loka | Multiplier |
|---|---|
| Prithvi (Earth) | 1× |
| Swarg (Heaven) | 360× |
| Patal (Netherworld) | 0.5× |
| Brahmaloka (Divine Realm) | 43,200× |

## Panchang elements

- **Tithi** — 1–30, derived from Moon–Sun elongation ÷ 12°.
- **Nakshatra** — 27 lunar mansions (13°20′ each), from sidereal Moon
  longitude (Lahiri ayanamsa).
- **Maas** — Amanta lunar month, approximated from the Sun's sidereal
  rashi (see `Panchang.calculateMaas`).
- **Paksha** — Shukla (Tithi 1–15) or Krishna (Tithi 16–30).
- **Adhik Maas** — flagged when the Sun stays in the same rashi across an
  entire synodic month (approximate detection — see doc comment on
  `Panchang.isAdhikMaas`).

## Key files

- `calc/AstronomicalEngine.kt` — Sun/Moon longitude, ayanamsa, JD
  conversion (low-precision Meeus series).
- `calc/VedicTimeCalculator.kt` — Nimesha..Ahoratra ring math.
- `calc/Panchang.kt` — Tithi/Nakshatra/Maas/Paksha/AdhikMaas/MoonPhase.
- `viewmodel/VedicClockViewModel.kt` — 100ms tick loop, Loka multiplier,
  1s-throttled Panchang refresh.
- `ui/components/VedicTimeRing.kt` — the Canvas progress ring used by all
  6 time-unit cards.
- `ui/components/NakshatraWheel.kt` — the 27-point Canvas wheel.
- `ui/components/CustomConverterCard.kt` — user-driven date ↔ Panchang
  conversion tool (CONVERTER tab).
- `calc/YugaKalpa.kt` / `ui/components/YugaKalpaCard.kt` — traditional
  Yuga/Kalpa durations and time remaining (CONVERTER tab).

## Colors

| Name | Hex |
|---|---|
| Background (navy) | `#0A0E27` |
| Primary (gold) | `#FFD700` |
| Accent (cyan) | `#4ECDC4` |
| Text | `#FFFFFF` |
| Muted | `#888888` |
