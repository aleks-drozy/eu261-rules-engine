# EU261 Rules Engine: flight delay and cancellation entitlements as tested business rules

Turns flight delay and cancellation rules into a tested decision table, so the same facts always get the same answer, with the article behind it.

Worked cases, as the `sample` command prints them. The engine decides every cell when it runs.

<!-- sample:start -->
```text
| case | route      | distance         | event        | key fact      | compensation | care            | refund            | row  | article                                       |
+------+------------+------------------+--------------+---------------+--------------+-----------------+-------------------+------+-----------------------------------------------+
| C001 | DUB -> MAD | 1452.5 km SHORT  | DELAY        | arrival +3h10 | EUR 250      | MEALS_AND_CALLS | NONE              | CP03 | Art 7(1)(a); Sturgeon para 61; Nelson para 40 |
| C022 | DUB -> LCA | 3720.4 km MEDIUM | DELAY        | arrival +3h55 | EUR 400      | MEALS_AND_CALLS | NONE              | CP04 | Art 7(1)(b); Sturgeon para 61; Nelson para 40 |
| C028 | MAD -> YYZ | 6058.1 km LONG   | DELAY        | arrival +4h00 | EUR 600      | MEALS_AND_CALLS | NONE              | CP06 | Art 7(1)(c); Sturgeon para 61; Nelson para 40 |
| C037 | LHR -> CDG | 347.6 km SHORT   | DELAY        | arrival +4h00 | EUR 0        | NONE            | NONE              | SC3  | Art 3(1)(b)                                   |
| C044 | VIE -> WAW | 548.9 km SHORT   | CANCELLATION | notice 6 days | EUR 125      | MEALS_AND_CALLS | REFUND_OR_REROUTE | CP11 | Art 5(1)(c), Art 7(1)(a), Art 7(2)(a)         |
```
<!-- sample:end -->

**Not a claims tool. Not legal advice.**

## What this shows

- Java with no runtime dependencies: JDK only, compiled at release level 21, built and tested on JDK 26.
- Business rules as data: limits and decision tables in CSV files a non-developer can read, each row with its
  article.
- Decision table testing: a table check tries every combination of condition values against every row and
  reports gaps and overlaps.
- Boundary value testing: both sides of every threshold, and exactly on the line.
- Seeded property checks: fixed-seed random loops with no shrinking and no generator library. A failure prints
  the seed and the case.
- Measuring a test suite with hand-planted bugs: a scoreboard of which bugs the checks catch, with the
  survivors listed. See "How the tests were tested".

## Role

Draft, for Alex to confirm before any push:

> Commissioned and directed by Alex. Designed, written and tested by AI coding agents to his brief. Verified by
> the tests and the scoreboard in this repo.

The scoreboard is the `scoreboard` command. Its first round is recorded in `evidence/round1.txt`.

## How to run

Demo, from the repo root, with no Maven and no network:

```text
.\demo.cmd        (Windows PowerShell)
./demo.sh         (Linux, macOS, Git Bash)
```

It prints the sample table, runs every check in the catalogue, checks each decision table for gaps and
overlaps, and ends with the path `report/index.html`, a plain static page it writes. Add `--open` to open that
page in a browser.

Full test run:

```text
.\mvnw.cmd -B verify   (Windows PowerShell)
./mvnw -B verify       (Linux, macOS, Git Bash)
```

Measured times: not run yet. They will come from `evidence/timings.txt` once the timed runs are made.

Demo needs JDK 22 or newer. The build compiles at release level 21. Both were run on JDK 26 only. On an older
JDK the demo script stops with a message that names another way to run the demo, and that message has not been
run here.

Other commands, run from the repo root as `java src/main/java/rights/Main.java <command>`:

| Command | What it does |
|---|---|
| `cases` | Runs every worked case and says how many match. |
| `check --case C001 --explain` | One case with its explain trail: each table row that fired, with its article. C001 is the Dublin to Madrid delay. |
| `audit` | The table check: combinations, gaps and overlaps for each table. |
| `counts` | Prints the numbers block below. |
| `sample` | Prints the sample block above. |
| `report` | Writes `report/index.html` only. |

Exit codes: 0 success, 1 a failed check or audit, 2 bad usage.

## Numbers

Printed by `java src/main/java/rights/Main.java counts`, which runs without Maven. A JUnit test fails when this
block and the command output differ.

<!-- numbers:start -->
```text
Java lines (non-blank, non-comment, src/main plus src/test): 3999 in 87 files (cap 4000)
Longest line: 120 characters at src/main/java/rights/checks/PropertyChecks.java:43 (limit 120)
Largest class: 160 lines in src/main/java/rights/rules/RulePack.java (limit 200)
Checks in the catalogue: 123 (worked case 70, boundary 34, property 8, table 4, time 7)
Worked cases: 70
Planted bugs registered: 22
```
<!-- numbers:end -->

## How it works

**Rule pack.** `rules/eu261-2004/` holds `thresholds.csv`, every limit in minutes, days or km with its
comparison and its source, and four decision tables: scope, compensation, care and refund. Every row names its
article or ruling paragraph. The Java code holds no limit and no amount.

**Buckets.** `StandardBucketer` turns the facts of one flight into named buckets, such as the distance band, or
`LT_3H` for an arrival delay under the three hour line. Delays are measured between instants, so two times
written with different UTC offsets compare as they should. The distance is the great circle between the two
airports.

**Exactly one row.** `ExactlyOneEvaluator` looks up each table with those buckets. No matching row throws
`RuleGapException` and more than one throws `RuleOverlapException`, so a hole or a clash in a table stops the
run instead of giving a quiet answer.

**Explain trail.** Every answer keeps the rows that fired, in table order, each with its article and a note in
plain words. `check --case C001 --explain` prints the trail of the Dublin to Madrid case.

**Table check.** `audit` builds every combination of each table's condition values and counts the rows that
match it. None is a gap, two or more is an overlap. The demo, the `audit` command and the JUnit run use the
same code.

## How the tests were tested

The checks live in `rights.checks`, each written once in plain Java. The demo runs them, and JUnit runs them as
one test per check. They are the worked cases, boundary values, seeded property checks, the table check, and
time checks (delays across different UTC offsets and clock changes). The numbers block gives the count for each
technique.

The checks were frozen at the git tag `checks-frozen`. The plan from there: planted bugs written after the
freeze by a separate agent that works in a copy of the repo without the checks, the tests and the cases, and is
instructed not to read them; a prediction for each bug, committed before the run; round 1 run against the
frozen checks and committed unchanged. Tags are local and can be moved, so they show tag order and nothing more.

The planted bugs are listed in `planted/REGISTER.csv`: rows of the rule pack changed one cell at a time, and
four wrong classes in `rights.planted`. A prediction for each bug is in `planted/PREDICTIONS.csv`, committed
before the scoreboard was first run. Round 1 ran every check against every bug engine and is in
`evidence/round1.txt`, committed as the `scoreboard` command wrote it, at the tag `round1`. Its totals line:

```text
planted 22, caught 19, survived 2, did not run 0, equivalent 1
```

Each prediction held: the predicted check is among the checks that caught the bug, or the bug was predicted not
to be caught and was not. Round 2 (new checks for the survivors, then a second run) was cut at the size
checkpoint and is not done in this build (`DECISIONS.md` G2 and P5). The demo prints the round 1 lines, and
`ScoreboardTest` fails if the scoreboard stops giving the statuses in the evidence file.

Bugs these checks cannot catch, from round 1:

- D18, survived: the short band delay row cites the middle band article. Every check compares in scope,
  amount, care and refund, and none compares the article in the explain trail. `ExplainTest` pins the explain
  text of one worked case for the shipped pack, but it is a JUnit test outside the catalogue, so the scoreboard
  does not run it against a bug.
- C02, survived: a slip in the distance formula uses the cosine of one latitude twice. The boundary checks
  inject their distances, and no worked case changes its answer under the slip. `GreatCircleTest` checks the
  shipped formula only.
- C04, equivalent: an evaluator that takes the first matching row. With the shipped pack every combination
  matches exactly one row, so no answer can change. It is the table checks that keep it that way.

The bugs are hand-planted. This is not mutation testing. A mutation tool such as PIT is a natural next step.

## Which text is implemented

> Implements Regulation (EC) No 261/2004 as in force on 2026-11-22 (Official Journal text, ELI data.europa.eu/eli/reg/2004/261/oj) together with the Sturgeon and Nelson rulings. Regulation 261/2004 has been amended by Regulation (EU) 2026/2202, which applies from 23 October 2027 and is not implemented here.

Next step: a second rule pack for Regulation (EU) 2026/2202, so the two can be compared case by case.

## Limits

- Single-leg flights only. Connecting flights are not modelled.
- No denied boarding yet: `DeniedBoardingStubTest` is a skipped stub, left to be written by hand. No downgrades.
- Extraordinary circumstances is a human input. The engine does not decide it.
- The worked cases and their expected outcomes were written by an AI agent from the regulation text and the two
  rulings, in a folder without the engine and the rule files. That agent had read the build spec first. AI
  agents wrote the engine on the same day from the same public text, so a match shows agreement between two
  AI-written things. It is not a lawyer's check.
- The property checks are seeded random loops with no shrinking and no generator library.
- The demo was run on JDK 26 only. No JDK 21 run was made.
- The great circle test compares the engine's formula with a second formula written in the test. It checks the
  arithmetic, not distances from a reference.
- The what-if command and the traceability file were cut at the size checkpoint (`DECISIONS.md` G2) and are
  not built.
- Two planted bugs survive round 1 and round 2 is not done, so the checks do not compare the article cited in
  the explain trail, and no check tests the distance formula on its own (see "How the tests were tested").

## CI

`.github/workflows/ci.yml` runs `./mvnw -B verify` and `./demo.sh` on Ubuntu and Windows with Temurin 25.
Workflow file included, not yet run.

## Licence and sources

- Code: MIT licence, see `LICENSE`.
- Rules: written in the builders' own words from Regulation (EC) No 261/2004 (Official Journal text) and the
  Sturgeon and Nelson rulings, read on EUR-Lex on 2026-11-22. Addresses, dates and reuse terms are in
  `rules/eu261-2004/PACK.md`. Source of the legal texts: EUR-Lex, https://eur-lex.europa.eu, European Union.
- Airports: codes, names and coordinates copied from the OurAirports data file (the Unlicense). The address,
  the date and the number of rows are in `airports/AIRPORTS_SOURCE.md`.
- Reading choices and build decisions: `DECISIONS.md`. Notes on the worked cases: `cases/CASES_NOTES.md`.
