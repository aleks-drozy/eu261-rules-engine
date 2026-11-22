# Where the airport data comes from

Written by the AI agent that built this part of the repo, on 2026-11-22.

`airports.csv` holds only the airports the worked cases may use. The codes, names, country codes and
coordinates are copied from one public data file. Nothing in it was typed from memory.

## Source

| What | Value |
|---|---|
| Data file | https://davidmegginson.github.io/ourairports-data/airports.csv |
| Licence | https://github.com/davidmegginson/ourairports-data/blob/main/LICENSE |
| Licence name | The Unlicense (a public domain dedication) |
| Date both were opened | 2026-11-22 |
| Result of the data download | HTTP 200, 12,762,265 bytes |
| SHA-256 of the downloaded file | `60259f22797bf86a11e7ad2e074a91c97cf0e9b5e3ae899f4796ecc15a96e1ee` |
| Result of opening the licence page | HTTP 200, the page holds the Unlicense text |
| Rows copied | 28 |

The full file was saved to a scratch folder outside this repo (`C:\scratch\eu261-airports\`). It is not
committed and must not be. Only the 28 rows below were copied.

The data project's main site, https://ourairports.com/data/, was not used and was not opened by this build.
The build brief records that its certificate expired on 6 November 2026 and that the page failed TLS when a
reviewer opened it on 2026-11-22. No certificate check was disabled to get round that. The data file and the
licence were read from the two GitHub addresses in the table instead.

## Columns kept

| Column here | Column in the source file | Changed? |
|---|---|---|
| `code` | `iata_code` | no |
| `name` | `name` | only where the source name holds a character outside ASCII, see below |
| `country` | `iso_country` | no |
| `lat` | `latitude_deg` | no, copied as text, digit for digit |
| `lon` | `longitude_deg` | no, copied as text, digit for digit |
| `zone` | not in the source | the builder's own column, see below |

The other source columns were dropped. Each code was checked to match exactly one source row.

## Names changed to plain ASCII

Every text file in this repo is ASCII only, so four names lost an accent or a special dash. Nothing else in a
name was changed.

| Code | Change |
|---|---|
| FCO | the dash between "Rome" and "Fiumicino" (U+2013) became a hyphen |
| IST | the first letter (U+0130, a capital I with a dot) became a plain I |
| MAD | the accented a in "Suarez" (U+00E1) became a plain a, and the dash before "Barajas" (U+2013) became a hyphen |
| ZRH | the u with two dots (U+00FC) became a plain u |

## The zone column (the builder's own column)

`zone` is not source data. The builder added it from the country code alone:

- `EU_EEA_CH` when the country code is in the list below.
- `OTHER` for every other country code.

Country codes that give `EU_EEA_CH`, 31 in all:

- EU member states (27): AT, BE, BG, HR, CY, CZ, DK, EE, FI, FR, DE, GR, HU, IE, IT, LV, LT, LU, MT, NL, PL, PT,
  RO, SK, SI, ES, SE.
- EEA states outside the EU (3): IS, LI, NO.
- Switzerland (1): CH.

This list was written by the builder from general knowledge of which states are in the EU and the EEA on the
build date. It was not checked against an official list tonight, so check it before relying on it. A test
(`AirportTableTest`) compares the zone of every row in `airports.csv` with this list.

The rule is by country code and nothing else. The file holds no airport whose country code is a territory code
of its own (for example an overseas territory of a member state), so that question does not arise for these
rows. Whether a country code is the right test for the regulation's wording is a matter for the interpretation
log in `DECISIONS.md`, not for this file.

## The rows and where to find each in the source

`id` and `ident` are the first two columns of the source file.

| Code | Source `id` | Source `ident` | Country | Zone |
|---|---|---|---|---|
| AMS | 2513 | EHAM | NL | EU_EEA_CH |
| ARN | 2701 | ESSA | SE | EU_EEA_CH |
| ATH | 4251 | LGAV | GR | EU_EEA_CH |
| BCN | 4004 | LEBL | ES | EU_EEA_CH |
| CDG | 4185 | LFPG | FR | EU_EEA_CH |
| CMN | 3113 | GMMN | MA | OTHER |
| CPH | 2542 | EKCH | DK | EU_EEA_CH |
| DUB | 2533 | EIDW | IE | EU_EEA_CH |
| DXB | 5235 | OMDB | AE | OTHER |
| EDI | 2462 | EGPH | GB | OTHER |
| FCO | 4372 | LIRF | IT | EU_EEA_CH |
| FRA | 2212 | EDDF | DE | EU_EEA_CH |
| HEL | 2307 | EFHK | FI | EU_EEA_CH |
| IST | 317457 | LTFM | TR | OTHER |
| JFK | 3622 | KJFK | US | OTHER |
| KEF | 123 | BIKF | IS | EU_EEA_CH |
| LCA | 3980 | LCLK | CY | EU_EEA_CH |
| LHR | 2434 | EGLL | GB | OTHER |
| LIS | 4461 | LPPT | PT | EU_EEA_CH |
| MAD | 4019 | LEMD | ES | EU_EEA_CH |
| NRT | 5531 | RJAA | JP | OTHER |
| OSL | 2578 | ENGM | NO | EU_EEA_CH |
| SIN | 26887 | WSSS | SG | OTHER |
| TFS | 3083 | GCTS | ES | EU_EEA_CH |
| VIE | 4434 | LOWW | AT | EU_EEA_CH |
| WAW | 2637 | EPWA | PL | EU_EEA_CH |
| YYZ | 1990 | CYYZ | CA | OTHER |
| ZRH | 4505 | LSZH | CH | EU_EEA_CH |

19 rows are `EU_EEA_CH` and 9 are `OTHER`.

## Why these airports

They were picked so the worked cases can cover what the build brief asks for: short, medium and long routes,
flights into and out of the zone, two airports in the United Kingdom, airports in Norway, Iceland and
Switzerland, Dublin and Madrid, and pairs that are far apart with both ends in the zone (Helsinki or Dublin
with Tenerife South or Larnaca). No distance is written in this file. Distances are worked out from the
coordinates by the code.

The case pack was settled on 2026-11-22, when the engine was first run over it. Every one of the 28 rows is
used by at least one case, so no row was removed and the row count above stands.

## How the copy was made

A short script, kept outside the repo, read the downloaded file with a CSV parser, picked the rows by
`iata_code`, wrote the six columns above with line feed endings, and stopped if a code was missing, appeared
twice, or left a name outside ASCII. The repo limit is 40 rows.
