# ZodiTalis

ZodiTalis is an offline Android prototype for exploring the sky and traditions associated with a birthday. It uses a midnight-blue and gold Compose interface with translucent glass panels, alternative palettes, and layouts that adapt to narrow, wide, and separating foldable displays.

Enter a birthday in **Profile** to see Western and Chinese zodiac traditions, a life path number, gemstone and talisman symbolism, and a daily reflection. **Compatibility** compares two birthdays as a conversation starter. **Birth chart** uses an exact local birth time and a selected city to plot a tropical natal wheel. Drag it to rotate, tap a planet or its chip to inspect it, and switch between Placidus, Equal, and Whole Sign houses. If Placidus is unavailable at high latitude, select another system instead of accepting a substituted chart.

Interpretations are symbolic, not scientific personality assessments or predictions. The birthday-only Western sign uses conventional dates; the birth chart calculates the actual Sun longitude for the selected time. A local time that never occurred during a clock change is rejected. When a local time occurred twice, the user must select its UTC offset. Birth details are not sent to a service or saved as a persistent profile.

## Run locally

Open the project in Android Studio and run `app` on Android 10 or later. Building requires the Android SDK platform configured in `app/build.gradle.kts` (API 37). On Windows:

```powershell
.\gradlew.bat :app:assembleDebug :astronomy:test :birthdata:test :traditions:test
```

With one Android emulator connected, run `.\gradlew.bat :app:connectedDebugAndroidTest` for the end-to-end UI test.

## Modules and sources

| Module | Responsibility |
|---|---|
| `app` | Adaptive Jetpack Compose screens and interactive natal wheel |
| `astronomy` | [Astronomy Engine](https://github.com/cosinekitty/astronomy/tree/v2.1.19/source/kotlin) geocentric tropical ephemeris, house calculations, aspects, and reference fixtures |
| `birthdata` | Offline [GeoNames](https://www.geonames.org/export/) city index and historical local-time resolution using platform IANA rules |
| `traditions` | Original interpretations and entry-level source notes, including [Hong Kong Observatory](https://www.hko.gov.hk/en/gts/time/12animals.htm) calendar references and [GIA](https://www.gia.edu/birthstones) birthstone references |

Astronomy Engine is MIT-licensed. Swiss Ephemeris is a validation reference, not an app dependency. GeoNames data is licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/); cities are selected manually rather than using device location.
