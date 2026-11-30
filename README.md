# EU261 Rules Engine: flight delay and cancellation entitlements as tested business rules

Turns flight delay and cancellation rules into a tested decision table, so the same facts always get the same answer, with the article behind it.

The problem: these rules flip at exact lines of hours, days and kilometres, and a support team must give the same answer every time.

What it shows: rules in tables anyone can read, an article behind every answer, and tests measured against bugs planted on purpose.

Run it with one command, with no Maven and no network: `.\demo.cmd` on Windows, `./demo.sh` elsewhere. It needs JDK 22 or newer.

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

Commissioned by Alex. Researched, chosen, designed, written and tested by AI agents. Verified by the tests and
the scoreboard in this repo.

The scoreboard is the `scoreboard` command. Its first round is recorded in `evidence/round1.txt`.

Commits are recorded under the machine owner's git identity. The Co-Authored-By line on each names the AI model
that wrote it.

## How to run

Demo, from the repo root, with no Maven and no network:

```text
.\demo.cmd        (Windows PowerShell)
./demo.sh         (Linux, macOS, Git Bash)
```

It prints the sample table, runs every check in the catalogue, checks each decision table for gaps and
overlaps, prints the planted-bug results of round 1, and ends with the path `report/index.html`, a plain static
page it writes. Add `--open` to open that page in a browser.

Full test run:

```text
.\mvnw.cmd -B verify   (Windows PowerShell)
./mvnw -B verify       (Linux, macOS, Git Bash)
```

Measured times, from `evidence/timings.txt`, in a fresh clone on Windows 11 with JDK 26.0.1, timed with
`Measure-Command` and rounded here to one decimal place:

- Demo: 6.8, 7.1 and 7.2 seconds over three runs. Timed again on 2026-11-26 with other programs open: 10.3
  seconds for the first run, then a median of 11.3 seconds over the next three (`evidence/timings-2026-11-26.txt`).
- Full test run with an empty Maven repository folder (`"-Dmaven.repo.local=..."`): 37.9 seconds. Maven itself
  was already downloaded. With an empty wrapper folder as well, so that Maven was downloaded too: 39.8 seconds.
- Full test run with a warm cache: green five times in a row, 16.5 to 20.6 seconds each.

Demo needs JDK 22 or newer. The build compiles at release level 21. Both were run on JDK 26 only. On an older
JDK the demo script stops with a message that names another way to run the demo, and that message has not been
run here.

Other commands, run from the repo root as `java src/main/java/rights/Main.java <command>`:

| Command | What it does |
|---|---|
| `cases` | Runs every worked case and says how many match. |
| `check --case C001 --explain` | One case with its explain trail: each table row that fired, with its article. C001 is the Dublin to Madrid delay. |
| `audit` | The table check: combinations, gaps and overlaps for each table. `audit --pack <dir>` checks another rule pack folder. |
| `scoreboard` | Runs every check against every planted bug and prints the result, survivors first. With `--round N --frozen-at <hash> --write <file>` it also writes an evidence file, and it refuses a file that exists already. |
| `counts` | Prints the numbers block below. |
| `sample` | Prints the sample block above. |
| `report` | Writes `report/index.html` only. |

Exit codes: 0 success, 1 a failed check or audit, 2 bad usage.

## Numbers

Printed by `java src/main/java/rights/Main.java counts`, which runs without Maven. A JUnit test fails when this
block and the command output differ.

<!-- numbers:start -->
```text
Java lines (non-blank, non-comment, src/main plus src/test): 3999 in 84 files (cap 4000)
Longest line: 120 characters at src/main/java/rights/checks/PropertyChecks.java:43 (limit 120)
Largest class: 158 lines in src/main/java/rights/rules/RulePack.java (limit 200)
Checks in the catalogue: 123 (worked case 70, boundary 34, property 8, table 4, time 7)
Worked cases: 70
Planted bugs registered: 22
```
<!-- numbers:end -->

## How it works

**Rule pack.** `rules/eu261-2004/` holds `thresholds.csv`, every limit in minutes, days or km with its
comparison and its source, and four decision tables: scope, compensation, care and refund. Every row names its
article or ruling paragraph. The engine and rules code hold no limit and no amount. The checks in
`rights.checks` hold the values they expect (`DECISIONS.md` M6.2). A pack whose limits are out of order, such
as a care line for short flights above the one for medium flights, is refused when it is loaded.

**Buckets.** `StandardBucketer` turns the facts of one flight into named buckets, such as the distance band, or
`LT_3H` for an arrival delay under the three hour line. Delays are measured between instants, so two times
written with different UTC offsets compare as they should. Times are in whole minutes, and a time with seconds
is refused rather than cut to the minute. The overnight bucket reads the new departure at the UTC offset of the
scheduled departure. The distance is the great circle between the two airports.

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

The checks were frozen at the git tag `checks-frozen`. The tag was moved once, with `git tag -f`, from `9e420a7`
to `a0c99d3`, before any planted file existed. Between the two, `src/main/java/rights/checks` did not change and
`cases/` gained one paragraph of notes (`DECISIONS.md` G3).

The planted bugs were written after the checks were frozen (tag order), by a separate agent that worked in a copy
of the repo without the checks, the tests and the cases, and was instructed not to read them. That copy still
held `DECISIONS.md` and this README, which name some check ids and give the count per technique, and the agent
read part of `DECISIONS.md` (P1). A prediction for each bug was committed before the run, and round 1 was run
against the frozen checks and committed unchanged. Tags are local and can be moved, so they show tag order and
nothing more.

The planted bugs are listed in `planted/REGISTER.csv`: rows of the rule pack changed one cell at a time, and
four wrong classes in `rights.planted`. A prediction for each bug is in `planted/PREDICTIONS.csv`, committed
before the scoreboard was first run. Round 1 ran every check against every bug engine and is in
`evidence/round1.txt`, committed as the `scoreboard` command wrote it, at the tag `round1`. Its totals line:

```text
planted 22, caught 19, survived 2, did not run 0, equivalent 1
```

The predictions were written by the checks owner after reading the frozen checks and the bug descriptions, so
they test that reading, not the checks. All 22 held (`DECISIONS.md` P6). Round 2 (new checks for the survivors,
then a second run) was cut at the size checkpoint and is not done in this build (`DECISIONS.md` G2 and P5). The
demo prints the round 1 lines, and `ScoreboardTest` fails if the scoreboard stops giving the statuses in the
evidence file.

Bugs these checks cannot catch, from round 1:

- D18, survived: the short band delay row cites the middle band article. Every worked case, boundary, property
  and time check compares in scope, amount, care and refund. The table checks compare gaps and overlaps. None
  compares the article in the explain trail. `ExplainTest` pins the explain text of one worked case for the
  shipped pack, but it is a JUnit test outside the catalogue, so the scoreboard does not run it against a bug.
- C02, survived: a slip in the distance formula uses the cosine of one latitude twice. The boundary checks
  inject their distances, and no worked case changes its answer under the slip. `GreatCircleTest` checks the
  shipped formula only.
- C04, equivalent: an evaluator that takes the first matching row. With the shipped pack every combination
  matches exactly one row, so no answer can change. It is the table checks that keep it that way. No check runs
  that evaluator on a pack with an overlap, so C04 is equivalent by construction against the shipped pack, and
  its status comes from the reason in the register.

Two property checks cannot be failed by any planted bug. PR-07 (same input, same output) asks the engine twice
about one flight, and no engine part, planted ones included, keeps any state. PR-08 adds an airport that no
drawn flight uses, so only an engine that reads the whole airport table could fail it. They are kept because
the spec names them.

These are 22 hand-planted bugs. This is not mutation testing. A mutation tool such as PIT is a natural next step.

## Which text is implemented

> Implements Regulation (EC) No 261/2004 as in force on 2026-11-22 (Official Journal text, ELI data.europa.eu/eli/reg/2004/261/oj) together with the Sturgeon and Nelson rulings. Regulation 261/2004 has been amended by Regulation (EU) 2026/2202, which applies from 23 October 2027 and is not implemented here.

Next step: a second rule pack for Regulation (EU) 2026/2202, so the two can be compared case by case.

## Limits

- Single-leg flights only. Connecting flights are not modelled.
- No denied boarding yet: `DeniedBoardingStubTest` is a skipped stub, left to be written by hand. No downgrades.
- Extraordinary circumstances is a human input. The engine does not decide it.
- The worked cases and their expected outcomes were written by an AI agent from the regulation text and the two
  rulings, before any rule file or engine code existed. That agent had first read the build spec, which holds
  the project's default reading of every limit, amount and table rule, and the engine was written from the same
  spec. A match shows that two AI-written things agree with that reading. It is weakest on the open points in
  `cases/CASES_NOTES.md` (answers 2, 4, 5 and 7) and is not a lawyer's check.
- Airports in Norway, Iceland and Switzerland are treated like EU airports. That rests on general knowledge, not on
  a source read for this build (`DECISIONS.md` I5), and four worked cases depend on it. It is the one scoping
  assumption: the regulation reaches those countries through the EEA Agreement and the EU-Swiss air transport
  agreement, which were not read for this build. A second AI agent that saw the case facts but not the expected
  answers, reading the regulation text alone, agreed with the pack on 66 of 70 cases and differed only on those
  four (`cases/CASES_NOTES.md`, Disagreements).
- The property checks are seeded random loops with no shrinking and no generator library.
- The demo was run on JDK 26 only. No JDK 21 run was made.
- The great circle test compares the engine's formula with a second formula written in the test. It checks the
  arithmetic, not distances from a reference.
- The what-if command and the traceability file were cut at the size checkpoint (`DECISIONS.md` G2) and are
  not built.
- Two planted bugs survive round 1 and round 2 is not done, so the checks do not compare the article cited in
  the explain trail, and no check tests the distance formula on its own (see "How the tests were tested").
- To stay under the 4,000 line cap, some unit tests were removed during the build (EngineTest, RealPackTest,
  three tests of ThresholdsTest and four of CaseFileTest). `DECISIONS.md` G2 and P5 list each one and what is
  no longer tested. In the review fixes, three test classes were folded into others and one test that compared
  a command's output with the method the command calls was removed (`DECISIONS.md`, review findings).
- The engine knows no time zones. The overnight bucket takes the local date at the UTC offset the scheduled
  departure is written with. When the clocks change between the scheduled and the new departure, a new
  departure within an hour of midnight can be put on the wrong date.

## CI

`.github/workflows/ci.yml` runs `./mvnw -B verify` and `./demo.sh` on Ubuntu and Windows with Temurin 25.
Workflow file included; its first run on GitHub Actions, on 2026-11-30, passed on Ubuntu and Windows.

A local rehearsal built a fresh clone on Windows, in PowerShell and in Git Bash, on JDK 26.0.1
(`evidence/timings.txt`). It does not cover the Ubuntu leg or Temurin 25.

## Licence and sources

- Code: MIT licence, see `LICENSE`.
- Rules: written in the builders' own words from Regulation (EC) No 261/2004 (Official Journal text) and the
  Sturgeon and Nelson rulings, read on EUR-Lex on 2026-11-22. Addresses, dates and reuse terms are in
  `rules/eu261-2004/PACK.md`. Source of the legal texts: EUR-Lex, https://eur-lex.europa.eu, European Union.
- Airports: codes, names and coordinates copied from the OurAirports data file (the Unlicense). The address,
  the date and the number of rows are in `airports/AIRPORTS_SOURCE.md`.
- Reading choices and build decisions: `DECISIONS.md`. Notes on the worked cases: `cases/CASES_NOTES.md`.
