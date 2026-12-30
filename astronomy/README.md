# Natal chart calculations

This Kotlin/JVM module runs offline. It uses the published [Astronomy Engine
Kotlin v2.1.19](https://github.com/cosinekitty/astronomy/tree/v2.1.19/source/kotlin)
artifact `io.github.cosinekitty:astronomy:2.1.19` from JitPack. Both the
[POM](https://jitpack.io/io/github/cosinekitty/astronomy/2.1.19/astronomy-2.1.19.pom)
and JAR resolved; the tested JAR's SHA-256 was
`d2ec1432e2d280e3bff7f776c884260bae64d0bc53c8d117b8e65a3d9cfc6646`.
The module includes the upstream MIT notice as a resource.

## Conventions

- Supply a UTC `Instant`, geographic latitude (north positive) and longitude
  (east positive). Resolve civil time, time zone and DST before calling.
  Astronomy Engine approximates UT1 by UTC and models ΔT.
- Longitudes in degrees, from 0 inclusive to 360 exclusive, are geocentric
  and tropical. `geoVector` with aberration correction followed by
  `equatorialToEcliptic` gives true ecliptic/equinox of date. The engine
  uses its geocentric lunar solution for the Moon. There is no topocentric
  parallax or atmospheric refraction.
- The true ascending node is the intersection of the instantaneous lunar
  orbital plane with the ecliptic of date. The mean node uses the polynomial
  in Meeus, *Astronomical Algorithms*, ch. 47, plus nutation in longitude.
  Each corresponding descending node is 180° away. Direction uses the
  shortest signed displacement over a two-hour interval centered on the
  instant. Very near stations this is an estimate, not a station time.
- Angles use local apparent sidereal time and true obliquity. Cusps start at
  house 1. Placidus solves the trisections of each point's own semi-arcs;
  beyond the polar-circle limit there is no substitution. Equal starts at
  the eastern horizon intersection, Whole Sign at its sign boundary. At
  either geographic pole or without a unique eastern intersection, missing
  angles are null, cusps empty and `houseWarning` explains why.
- Aspects compare each pair of the ten bodies once, excluding the two
  alternative node models and angles. Maximum absolute orbs: conjunction
  and opposition 8°, square and trine 6°, sextile 4°. Interpretations are
  symbolic reflection prompts, not scientific predictions.

## Reproducing the numeric checks

Run `.\gradlew.bat :astronomy:test`. Tests use fixed numeric observations
only. No Swiss Ephemeris library, files, or service credentials are included,
and no reference service is contacted during tests or app use.

**JPL Horizons.** For each of `10, 301, 199, 299, 499, 599, 699, 799, 899,
999` (Sun through Pluto, Moon second), read the `ObsEcLon` column at
2000-01-01 12:00 UTC. [Example Mars query](https://ssd.jpl.nasa.gov/api/horizons.api?format=json&COMMAND=%27499%27&CENTER=%27500%40399%27&TLIST=%272451545.0%27&QUANTITIES=%2731%27&CSV_FORMAT=%27YES%27&EXTRA_PREC=%27YES%27).
Change only `COMMAND`. Quantity 31 reports apparent ecliptic coordinates of
date; center `500@399` is the geocenter.

**Swiss Ephemeris 2.10.03.** Reference values were generated separately
using Python 3.12 `pysweph==2.10.3.6` (Moshier mode, not Swiss data files).
The following reproduces the tested inputs, in UT:

```python
import swisseph as swe

for jd, lat, lon in [(2451545.0, 51.4779, 0.0), (2460409.25, -33.8688, 151.2093),
                     (2451545.0, 80.0, -10.0), (swe.julday(2024, 2, 15, 0), 0, 0)]:
    for body in [*range(10), swe.TRUE_NODE, swe.MEAN_NODE]:
        data, flags, warning = swe.calc_ut(jd, body, swe.FLG_MOSEPH | swe.FLG_SPEED)
        assert not warning and flags == 260
        print(body, data[0], data[3])  # longitude, speed in degrees/day
    for system in ([b'E', b'W'] if lat == 80 else [b'P', b'E', b'W']):
        cusps, angles = swe.houses(jd, lat, lon, system)
        print(system, cusps[1:], angles[:2])  # this binding has a dummy cusp 0
```

Maximum absolute circular differences measured on the tested fixtures,
rounded up (degrees):

| Comparison | Observed | Test limit |
| --- | ---: | ---: |
| JPL, ten bodies at JD 2451545.0 | 0.00307 | 0.01 |
| Swiss, ten bodies at JD 2460409.25 | 0.00324 | 0.01 |
| Swiss, true node | 0.00316 | 0.01 |
| Swiss, mean node | 0.000038 | 0.001 |
| Swiss, angles and cusps | 0.000057 | 0.001 |

The body and osculating-node limits allow differences between independent
ephemerides; the geometric checks use tighter limits. These are regression
thresholds for these dates and locations, not universal error bounds.
