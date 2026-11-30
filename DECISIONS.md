# Decisions: eu261-rules-engine

Non-obvious calls made while building this repo, with the date. Written by the AI agents that built it.
Sections are added as the build goes on. Every figure here comes from a command run in this repo.

## Build and toolchain log

### B1. Skeleton spike: rung 1 of the fallback ladder is green (2026-11-22)

- Result: JUnit Jupiter 5.14.4 with Surefire 3.6.1 passed first time. Rungs 2, 3 and 4 were not needed and not tried.
- Command that passed, in Windows PowerShell from the repo root: `.\mvnw.cmd -B verify`
- Also green in Git Bash: `bash ./mvnw -B verify`
- Toolchain as printed by `.\mvnw.cmd -v`: Apache Maven 3.9.16, Java 26.0.1 (Oracle), Windows 11, amd64.
- The pom compiles at release level 21. No JDK 21 run was made. Only JDK 26.0.1 is installed here.
- The first run started with no `~/.m2` folder, so it also warmed the Maven cache for this machine.

### B2. Maven Wrapper written by hand, hashes checked (2026-11-22)

Maven is not installed, so the wrapper files were fetched from Maven Central and checked by hand.

- `mvnw` and `mvnw.cmd` come unchanged from
  `https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper-distribution/3.3.4/maven-wrapper-distribution-3.3.4-only-script.zip`.
  SHA-1 of the zip as downloaded: `640f7c39ee902b630ada7e77086a6ddb9fceae56`. It equals the `.sha1` file beside it.
  The two debug scripts in the zip (`mvnwDebug`, `mvnwDebug.cmd`) are not copied.
- Maven itself: `apache-maven-3.9.16-bin.zip` was downloaded once to a scratch folder outside the repo.
  Its SHA-512 equals the published `.sha512` file
  (`ed41650d42485cfc243fad22158caf9cbb5dc408ce7a09ddb94dd42a019de929ca43065bfa450612cf12bf78b5cafa3884b96c090de326ff590448c933454af3`).
  Maven Central publishes no SHA-256 for it, so the SHA-256 of that same checked file was computed here with
  `sha256sum` and written into `distributionSha256Sum`:
  `5af3b743dd8b876b5c45da33b676251e5f1687712644abb4ee519ca56e1d89ce`.
  The wrapper scripts check the download against that value on every first use.
- `.mvn/wrapper/maven-wrapper.properties` has `distributionType=only-script`, so no wrapper jar is committed.

### B3. Plugins the pom does not pin (2026-11-22)

The pom pins the two plugins the spec names: `maven-compiler-plugin` 3.16.0 and `maven-surefire-plugin` 3.6.1.
The spec allows no other plugin in the pom. The `verify` lifecycle still runs the resources and jar plugins,
at the versions Maven 3.9.16 binds by default. As printed by the build here: resources 3.4.0 and jar 3.5.0.
They are fixed for as long as the wrapper pins Maven 3.9.16.

### B4. Workflow file: action versions (2026-11-22)

- `.github/workflows/ci.yml` uses `actions/checkout@v6`, `actions/setup-java@v5` and `actions/upload-artifact@v6`.
- Each tag was confirmed to exist on 2026-11-22 with `git ls-remote --tags https://github.com/actions/<name>`.
  That is a read-only listing of public tags. No account or token was used.
- Newer major tags were also listed (checkout v7, setup-java v6, upload-artifact v7). They were not chosen,
  because their inputs were not read at source tonight. Moving to them is a job for whoever first runs the workflow.
- The workflow has not been run. Nothing in this repo may say that it has.
- The artifact name carries the matrix operating system, because two legs may not upload under one name.
- Added beyond the spec's step list: `permissions: contents: read` and `fail-fast: false`.

### B5. Demo scripts (2026-11-22)

- `demo.cmd` is the four lines in the spec. `demo.sh` is the same with a `#!/bin/sh` first line added, so it can
  be started as `./demo.sh` on Linux.
- `tools/JavaCheck.java` exits 0 on this machine (JDK 26.0.1). The message for JDK 21 and older was not run,
  because no older JDK is installed here.
- Line endings and the executable bit follow `.gitattributes` and `git update-index --chmod=+x mvnw demo.sh`.

### B6. Deviation from the spec: ignore rules are anchored to the repo root (2026-11-22)

- The spec lists the ignore lines as `target/`, `out/`, `report/` and `tools/lib/`.
- A line `report/` with no leading slash matches a folder of that name at any depth. It matched the Java package
  folder `src/main/java/rights/report/`, so `Counts.java` and `LineCounter.java` were left out of `git status`.
  `git check-ignore -v src/main/java/rights/report/Counts.java` named `.gitignore` line 3 as the cause.
  A fresh clone would not have compiled.
- Fix: the three top-level lines are written `/target/`, `/out/` and `/report/`. `tools/lib/` already has a slash
  in the middle, so git anchors it without help. The generated `report/` folder at the repo root is still ignored.
- Projects that copy the skeleton get the anchored lines, so a package named `report` or `out` is safe there too.

### B7. The line counter behind `counts` (2026-11-22)

- `rights.report.LineCounter` counts Java files under `src/` (main plus test). One file is treated as one class.
- A line is code unless, after trimming, it is empty, starts with `//`, or sits inside a block comment that opened
  at the start of a trimmed line. Code after the closing marker on the same line counts. A comment that trails
  code does not remove the line.
- Known limits, kept on purpose so the class stays small: a block comment opened after code on a line is not
  tracked (the lines after it count as code), and a text block line that starts with a comment marker is read
  as a comment.
- The longest line is measured over every line, comments included.
- The three limits (4000 lines, 120 characters, 200 lines per class) are constants in `LineCounter`, so
  `StructureTest` can use the same numbers when it is written. `StructureTest` is not part of the skeleton.
- Figures printed by `java src\main\java\rights\Main.java counts` on 2026-11-22, at the commit tagged
  `skeleton-green`: 291 Java lines in 6 files, longest line 119 characters, largest class 102 lines.
  A separate shell count over the same files (`grep -v` for blank and comment lines, `wc -l`) gave 291 as well.
  These figures go out of date with the next commit. Run the command for current ones.

### B8. Where the `skeleton-green` tag sits (2026-11-22)

The spec tags the skeleton and builds the line counter next. The plan, section (d) step 1, builds the counter
and then tags. The tag is placed after the counter, so the tag carries the wrapper, the pom, the scripts and the
counter together. The bare skeleton, before the counter, is the first commit in the history.

## Manager log

### G1. Build plan and three calls made in it (2026-11-22)

The module plan is the build plan, kept outside this repo: eight modules, M1 to M8, each mapped to the
acceptance criteria it must meet. Planted bugs, the review passes, the CI rehearsal and the cheat sheet are left
to their own teams.

- The worked case pack is module 2, straight after the data types, the CSV reader and the airport file.
  Reason: at that point the repo and its git history hold no rule file, no engine and no check, so the case
  author's copy has nothing of that kind in it. The separation procedure of the spec is still run and
  recorded. This shows order and folder content only. It does not show what an agent read.
- The case author's copy also has its `.git` folder removed. The spec lists `src` and `rules`. A clone
  carries history, and history would bring deleted folders back, so the plan adds this step.
- Public additions beyond the spec's signature list are named in the plan so later teams can rely on them:
  `DataPaths`, `AirportTable.with`, accessors on `RulePack` and `Thresholds`, `TableSchemas`,
  `EngineFactory`, `Engine.rulePack()`, `Engine.airports()`, `Engine.withAirports`, `CheckRunner`,
  `PlantedSection`, and a fixed format for `Check.requirement`. Each exists so that a check can test a
  planted engine as a whole and so the trace file can be built without changing a check after the freeze.
- The size checkpoint and the `checks-frozen` tag sit after module 6. The demo, the reports and the README
  are modules 7 and 8, after the freeze, and do not touch `src/main/java/rights/checks` or `cases/`.
- The line budgets in the plan are targets. The only measured figure in it is the one printed by `counts`
  at `skeleton-green`.

### G2. Size checkpoint before the freeze, and the cut order applied (2026-11-22)

- Checkpoint figure. `java src\main\java\rights\Main.java counts`, run on 2026-11-22 at commit `9a7a8c8` (the
  end of module 6), printed: 3349 Java lines in 70 files, longest line 120 characters, largest class 160 lines
  (`RulePack.java`). The checkpoint line of spec section 8 is 2,600, so the figure is over it by 749. 651 lines
  were left under the cap of 4,000.
- What still has to fit: the rest of module 7, module 8, and the planted classes, the scoreboard and its test.
  The plan's budgets for them were 520, 230 and about 700, more than twice what is left. Five of the six
  modules so far went over their budget. So the cut order of spec section 16 is applied now, in its own order,
  and every item on it is cut.
- Cut 1, HTML report polish. `report/index.html` stays, because the demo ends with its path (criterion 2). It is
  one plain static page: the meta charset tag, the status statement, the decision tables, the worked cases and
  the planted-bug section. No styling work, and no section for an item cut below (two rounds side by side, the
  what-if list, the traceability table).
- Cut 2, the what-if command. Not built: no `rules/hypothetical-care-90min/`, no `WhatIf`, no `what-if`
  command, no `WhatIfTest`. Criterion 11 is not met. The status statement will be in three of the four files
  criterion 23 lists, because the fourth is the what-if pack's `PACK.md`. Part 6 of the demo becomes one line
  saying the what-if pack was cut at the size checkpoint, with no figure. W1 stays as the record of the value
  that was checked.
- Cut 3, the traceability file. Not built: no `Traceability`, no `trace` command, no
  `evidence/traceability.csv`, no `TraceabilityTest`. Criterion 13 is not met. `Check.requirement` and
  `Check.requirementIds()` stay in the frozen checks, so the file can be added later without changing a check.
- Cut 4, round 2. Round 1 is run and kept as it comes out. No tests for survivors and no
  `evidence/round2.txt`. The demo, the report and the README say round 2 is not done. Round 1b of spec section
  8, step 5 (harder bugs when nothing survives) is a rerun of round 1 and is not cut, but under cut 5 any bug it
  adds is a data bug.
- Cut 5, code bugs beyond the four required kinds. Exactly four code bugs in `rights.planted`, one of each kind
  spec section 8 requires: a comparison operator at a threshold, a distance calculation error, local-time
  arithmetic in place of instants, and an evaluator that takes the first matching row. Spec section 8 asks for
  at least 5 code bugs; this is the deviation the cut order allows. The total stays at 18 or more, so at least
  14 are data bugs (rows in `planted/table-mutants.csv`, which add no Java lines).
- Cut 6, unit tests beyond the ones named in spec section 11. From here on no team adds a unit test outside the
  named list: CSV reader with malformed rows, airport loader, bucketer, evaluator exceptions, rule pack loader
  on a broken pack, command line golden outputs, exit codes, the great circle cross-check. Module 7 keeps
  `ConsoleReportTest`, `HtmlReportTest` and `MainUsageTest`, which test command output and exit codes. Module
  8's tests are the honesty and structure tests of section 11, not unit tests, and stay. The planted team
  writes the one test per planted bug of section 11 and no other.
- Cut 6 applied to the tests already written. Each test class was sorted against the layers of section 11.
  One class is outside the named list, is tied to no acceptance criterion, and has every claim but one still
  tested elsewhere: `EngineTest` (4 tests, 63 counted lines). It is removed in the commit tagged
  `checks-frozen`. Where its claims are still tested:
  - four rows fired in table order, each with its article, and the worked-out distance: `ExplainTest` (the
    golden text of case C001) and `WC-C001`.
  - an out of scope flight is owed nothing: `PR-04`, `WC-C039` and `WC-C070`. The claim that the trail stops
    after the scope row is no longer tested. It is a detail of the trail, not of the answer.
  - an injected distance sets the band: `BV-01` to `BV-04`.
  - `withAirports` changes nothing for a flight that does not use the new airport: `PR-08`. An unknown airport
    code is refused: `AirportTableTest`.
- Kept on purpose, though outside the named unit test list: `LineCounterTest` (the counter is how criterion 20
  is measured and what the README numbers block rests on), `RealPackTest` (criterion 20 asks for an article on
  every row and a source on every threshold; module 8 should move those tests into `StructureTest` rather than
  write them again, and may then drop its audit test, which `TB-scope` to `TB-refund` repeat), `CasePackTest`
  (the worked cases, never cut), `CheckRunnerTest` (FAIL against ERROR, which the scoring rule of spec section
  6 rests on), `TableAuditTest` (the table audit, never cut).
- Not cut: the table audit, the worked cases, round 1 as it comes out, the README drift tests, the status
  statement, the ASCII tests.
- After the cut, `java src\main\java\rights\Main.java counts` printed: 3286 Java lines in 69 files, longest line
  120 characters, largest class 160 lines (`RulePack.java`). This is the figure at the commit tagged
  `checks-frozen`. 714 lines are left under the cap.
- Budgets from here, as targets and not figures from a run: module 7 260, module 8 150, and 300 for the planted
  classes, the scoreboard, the `scoreboard` command and their test. That is 710 of the 714, so there is almost
  no margin and the cut order has nothing left in it. A team whose work would pass the cap stops and reports to
  the manager. It does not cut a never-cut item, and it does not remove another test without a manager
  decision logged here.
- The build plan, kept outside this repo, gets a short note under the gate and in modules 7 and 8 pointing here.
  Their text is otherwise left as written, so where it and this entry differ, this entry wins.
- The planted-bug work that follows needs a separate agent under the separation procedure of spec section 8.
  This gate did not start one.

### G3. Checkpoint after module 8, the line budget for the planted work, and the freeze tag moved (2026-11-22)

- Run at commit `a964d62` (end of module 8), clean working tree, `target` deleted first.
  - `.\mvnw.cmd -B verify`: 220 tests, 0 failures, 0 errors, 1 skipped, exit 0.
  - `Measure-Command { .\demo.cmd }`: 6.04 seconds, exit 0, 28 lines, last line `report/index.html`. It printed
    `Worked cases: 70 ran, 70 match`, `All checks: 123 ran, 123 PASS`, and gaps 0, overlaps 0 for each table.
  - `java src\main\java\rights\Main.java counts`: 3853 Java lines in 81 files (cap 4000), longest line 120
    characters (`PropertyChecks.java`), largest class 160 lines (`RulePack.java`), 123 checks, 70 worked cases,
    0 planted bugs registered.
- Checkpoint figure: 3853. That is 1,253 over the 2,600 line of spec section 8, and 147 under the cap. The
  commit that adds this entry changes no Java file, and `counts` printed the same 3853 before it was made.
- Cut order: all six items of spec section 16 were cut at G2. Nothing is left in it to cut. The never-cut items
  stay.
- Line budget for the planted work, left open in M7.9 and M8.8. G2 gave it 300 lines and 147 are left.
  Decision:
  - Rejected: the change M7.9 offers (part 3 of the demo running only the worked cases). Spec section 11 says
    the demo runs every check.
  - The planted work is built in its smallest form and nothing more: the four code bug classes of G2 cut 5, the
    data bugs as rows of `planted/table-mutants.csv`, `PlantedBug`, `PlantedCatalogue`, `Scoreboard` with
    `ScoreRow`, the `scoreboard` command with `--round`, `--frozen-at` and `--write`, `PlantedSection` reading
    the latest evidence file, `scoreboard` added to `AsciiOutputTest`, and one parameterised test that compares
    each bug's status with the latest evidence file.
  - If that does not fit, the team that writes the scoreboard may give lines back under cut 6, from this list
    only, in this order, and stops as soon as `counts` is at or under 4,000: (1) the three accessor tests of
    `ThresholdsTest`, keeping its test of a broken thresholds file; (2) `RealPackTest`; (3) `CaseFileTest`,
    keeping its test that a timestamp without an offset is refused, the guard against local-time arithmetic.
    Whole-class figures from a per-file run of `LineCounter` at `a964d62` (a helper in
    `C:\scratch\eu261-checkpoint`, not in the repo): `ThresholdsTest` 63, `RealPackTest` 43, `CaseFileTest` 97.
    Each removal is logged in this file with where its claims are still tested, as G2 did for `EngineTest`.
  - Not on that list, and not to be removed: the never-cut items, `CheckCatalogueTest`, `CasePackTest`,
    `TableAuditTest`, `CheckRunnerTest`, `LineCounterTest`, `GreatCircleTest`, the honesty and structure tests,
    `DeniedBoardingStubTest`, and every test of `RulePack.withPatch`, which the data bugs rest on.
  - If it still does not fit, the team stops and reports. The cap is not raised.
- Items the module workers left open, and what happens to each:
  - Planted bugs, round 1, the `scoreboard` command, the `planted-registered` and `round1` tags: they need a
    separate agent under the separation procedure of spec section 8. This checkpoint cannot start one, so they
    are left to the orchestrator. Criteria 7 (two of its four tags), 8, 9 and 10 are not met yet.
  - Criteria 11 and 13 (what-if, trace): cut at G2 and not restored. The 147 lines left are needed above.
  - `demo --open`: not run, because it opens a browser on this machine and nobody is at it. Only its argument
    handling is tested. Left as it is.
  - Status statement, criterion 23: in `rules/eu261-2004/PACK.md` and `README.md`. The cheat sheet is written
    last by its own team. The what-if pack's `PACK.md` was cut at G2, so criterion 23 can show at most three of
    its four files.
  - The cheat sheet (criterion 19, and its part of 23 and 24): its own team, last, from the finished code. It was
    in the repo from DOC1 and is kept outside it since the publish-readiness pass.
  - Measured times in the README: the CI rehearsal team, from `evidence/timings.txt`. The README keeps "not run
    yet" until then.
  - Module 4's open points (the `GreatCircle` class, the engine's distances for C021, C022 and C056) were done
    in module 5 (M5.1, M5.6). Module 5's open point (time checks across different UTC offsets) was done in
    module 6 (M6.6). Nothing is left of either.
  - Scratch folders under `C:\scratch\` from modules 6 and 8, the gate and this checkpoint are outside the repo
    and left in place.
- Second-opinion check, the repair named in M2.2. The step that was to run it reported that it did not
  complete: the EUR-Lex page of the regulation (CELEX 32004R0261), its ELI link and the pages of both rulings
  (CELEX 62007CJ0402 and 62010CJ0581) returned an AWS WAF challenge with an empty page, so its agent could not
  read the sources and the step delivered no answers. Recorded as not done under "Disagreements" in
  `cases/CASES_NOTES.md`. No case and no rule changed.
- What this checkpoint found in `C:\scratch\eu261-second-opinion`, read and not changed: the brief and the fact
  rows (written 09:25 to 09:26), an empty `sources/reg261.html` (09:27), and, written 10:08 to 10:16, a
  `sources` folder, an answers file, notes and a comparison note. `sha256sum` gave the same value for each saved
  `.html` page there as for the page of the same name in `C:\scratch\eu261-case-author\sources`, so the pages
  were copied from the case author's folder. The brief told the second agent to open no other folder on this
  machine. Who copied the pages in, and under what instructions the answers were written, could not be
  confirmed here, so the files are not used as a second opinion and no figure from them goes into the README
  or an evidence file. For the record only: a compare of that answers file with `cases/cases.csv`, run at this
  checkpoint, found the four outcome cells equal in 66 rows and different in 4 (C036, C052, C055, C068). In
  each of the 4 the pack says in scope and the answers file says out of scope, and each is a flight to or from
  Iceland, Norway or Switzerland, the point of I5. A clean rerun, with the source pages saved by a person and
  the copy step recorded, would settle it.
- Fixed at this checkpoint: M8.7 quoted the grep of criterion 23 for the id of the consolidated version with
  its pattern written out, so `DECISIONS.md` matched that grep and criterion 23 failed. The line is reworded and
  says so. The grep now prints nothing. Spec section 3 keeps such patterns out of the repo for this reason.
- The `checks-frozen` tag was at `9e420a7` (G2). This checkpoint adds a paragraph to `cases/CASES_NOTES.md`,
  inside a folder that criterion 8 compares between `checks-frozen` and `round1`. Before the edit, `git diff
  --quiet checks-frozen a964d62 -- src/main/java/rights/checks cases` exited 0 in Git Bash: modules 7 and 8
  changed neither. No planted file and no `planted-registered` tag exist. So the tag is moved to the commit that
  adds this entry, with `git tag -f checks-frozen`, and the freeze runs from there. The G2 figure of 3286 is the
  count at `9e420a7`. The count at the new tagged commit is 3853. Tags are local and show order only.

## Interpretation log

The reading choices behind `rules/eu261-2004`, each with the article or ruling it rests on and the date the
source was read. Every source was read on 2026-11-22, at the addresses listed in `rules/eu261-2004/PACK.md`.
Entries I1 to I12 follow the twelve minimum entries of the build spec, section 5, in the same order. I13 to I15
are added. Words in quotation marks are the exact words of the source.

### I1. The 3 hour delay right comes from the rulings, not from the 2004 text (read 2026-11-22)

- Choice: an arrival delay of 3 hours or more is compensated at the amounts of Art 7. Rows CP02 to CP06,
  threshold `comp_delay_min`.
- Source: in the 2004 text, Art 6 (delay) gives care and a refund only. Compensation is given for a
  cancellation (Art 5(1)(c)) and for denied boarding (Art 4(3)). The delay right comes from Sturgeon,
  paragraphs 61 and 69 and point 2 of the operative part, confirmed by Nelson, paragraph 40 and point 1 of the
  operative part. Nelson paragraph 29 says that no provision of the regulation expressly gives that right.

### I2. A delay on the long band: half under 4 hours, full from exactly 4h00 (read 2026-11-22)

- Choice: on the LONG band an arrival delay of 3h00 to 3h59 pays EUR 300 (CP05) and a delay of 4h00 or more
  pays EUR 600 (CP06). Exactly 4h00 is paid in full. Threshold `comp_delay_full_long_min`, "at or above".
- Source: Sturgeon paragraph 63 allows the half amount of Art 7(2)(c) for a delay that is "less than four
  hours". Nelson paragraph 78 repeats it.
- The cancellation side points the other way, and the pack follows the text there too. Art 7(2) halves when the
  re-routed arrival "does not exceed" the scheduled arrival by two, three or four hours. So a re-routed arrival
  exactly 4h00 late on the LONG band is halved (CP15, `reduction_long_max`, "at or below"). The two 240 minute
  lines differ on purpose.
- On the SHORT and MEDIUM bands a delay is never halved (CP03, CP04). Paragraph 63 applies only point (c) of
  Art 7(2) to delays. A MEDIUM delay of exactly 3h00 therefore pays EUR 400, although applying point (b) to
  delays in the same way could be argued to halve it.

### I3. Whether each threshold is inclusive, one line per threshold (read 2026-11-22)

1. `band_short_max_km` 1500: inclusive, 1500 km is SHORT. Art 7(1)(a) and Art 6(1)(a): "1500 kilometres or less".
2. `band_medium_max_km` 3500: inclusive, 3500 km is MEDIUM. Art 7(1)(b) and Art 6(1)(b) say "between 1500 and
   3500 kilometres", which does not settle the end point. Reading it as inclusive is a choice. The zone part of
   the band rule is in I5.
3. `comp_delay_min` 180: inclusive. Sturgeon paragraph 61: "equal to or in excess of three hours".
4. `comp_delay_full_long_min` 240: inclusive for the full amount, and below it is half. Sturgeon paragraph 63:
   "less than four hours" is halved. See I2.
5. `care_delay_short_min` 120: inclusive. Art 6(1)(a): "two hours or more".
6. `care_delay_medium_min` 180: inclusive. Art 6(1)(b): "three hours or more".
7. `care_delay_long_min` 240: inclusive. Art 6(1)(c): "four hours or more".
8. `refund_delay_min` 300: inclusive. Art 6(1)(iii): "at least five hours".
9. `notice_full_days` 14: inclusive, 14 days of notice means no compensation. Art 5(1)(c)(i): "at least two
   weeks". Two weeks is read as 14 days.
10. `notice_mid_days` 7: inclusive, 7 days is in the middle window. Art 5(1)(c)(iii) covers "less than seven
    days", so 7 days falls under point (ii), "between two weeks and seven days".
11. `reroute_mid_early_max` 120: inclusive. Art 5(1)(c)(ii): "no more than two hours before".
12. `reroute_mid_late_lt` 240: exclusive, so a re-routed arrival exactly 4h00 late is outside the window. Art
    5(1)(c)(ii): "less than four hours after".
13. `reroute_short_early_max` 60: inclusive. Art 5(1)(c)(iii): "no more than one hour before".
14. `reroute_short_late_lt` 120: exclusive. Art 5(1)(c)(iii): "less than two hours after".
15. `reduction_short_max` 120: inclusive. Art 7(2)(a): the arrival "does not exceed" the scheduled arrival "by
    two hours".
16. `reduction_medium_max` 180: inclusive. Art 7(2)(b): "by three hours", under the same "does not exceed".
17. `reduction_long_max` 240: inclusive. Art 7(2)(c): "by four hours", under the same "does not exceed".

### I4. Care after a cancellation, whatever the notice (read 2026-11-22)

- Choice: every cancellation gets meals and calls, whatever the notice period. Hotel and transport are added
  when the passenger is re-routed and the new departure is at least the day after the planned one. Rows CA10
  to CA12, which have no notice column.
- Source: Art 5(1)(b). Unlike Art 5(1)(c), it has no notice condition. Art 9(1)(a) gives meals and
  refreshments "in a reasonable relation to the waiting time", so with long notice the care actually owed may
  be nothing. The engine reports the right, not its size, and the notes of CA10 and CA11 say "whatever the
  notice period". A planning sample that gave no care at 15 days of notice is arguable and is not followed.

### I5. Airports in the EEA states and Switzerland are treated as inside the zone (read 2026-11-22)

- Choice: an airport in Norway, Iceland or Switzerland (or another EEA state) counts as `EU_EEA_CH`, both for
  scope (Art 3(1)(a) and (b)) and for the band rule. The band rule puts any flight of more than 1500 km with
  both airports in the zone in MEDIUM, from "all intra-Community flights of more than 1500 kilometres" in Art
  6(1)(b), Art 7(1)(b) and Art 7(2)(b).
- Source: the Official Journal text says "the territory of a Member State to which the Treaty applies" and
  "intra-Community". Its title carries "Text with EEA relevance". The extension to the EEA states and to
  Switzerland comes from agreements outside the 2004 text, and none of them was opened on the build date. So
  this choice rests on general knowledge, not on a page read here. The country list behind the zone column is
  in `airports/AIRPORTS_SOURCE.md` (see M1.4).
- Cases that depend on the band part: C021 and C056 (Helsinki to Tenerife South, a delay and a cancellation)
  and C022 (Dublin to Larnaca, a delay). Each has both airports in the zone and more than 3500 km, and expects
  the MEDIUM amount. This confirms the list in M2.3. A scratch great circle calculation over the rows of
  `airports/airports.csv` (outside the repo, not committed) found no other case with both ends in the zone
  above 3500 km. The engine's own distances arrive with M5.
- Cases with an airport in Norway, Iceland or Switzerland, whose scope or band depends on the EEA and Swiss
  part of this choice: C006, C007, C011, C012, C017, C020, C036, C041, C052, C054, C055 and C068. The list comes
  from an `awk` join of `airports/airports.csv` (country NO, IS or CH: OSL, KEF, ZRH) with `cases/cases.csv`.

### I6. Notice is an input in whole days (read 2026-11-22)

- Choice: `noticeDays` is a whole number given with the case. The engine does not work it out from
  timestamps, and it does not decide how days are counted. Two weeks is 14 days.
- Source: Art 5(1)(c)(i) to (iii), "two weeks" and "seven days". Art 5(4) puts the burden of proving whether
  and when the passenger was told on the carrier, which is a matter of evidence outside the engine.

### I7. "Overnight" is a change of local calendar date (read 2026-11-22)

- Choice: `overnight` is Y when the local calendar date of the new departure, at the departure airport's
  offset, is later than the local date of the scheduled departure. For a delay the new departure is the actual
  departure. For a cancellation it is the re-routing departure.
- Changed at the review of 2026-11-22: the new departure is read at the UTC offset of the scheduled departure,
  not at the offset it is written with, so the same instant written in UTC gives the same answer. Before, the
  check TM-02 wrote an actual departure in UTC, and the same instant written two ways gave two care answers.
  The engine has no time zone data, so this takes the scheduled departure's offset as the airport's local
  offset. Known limit: when the clocks change between the scheduled and the new departure, a new departure
  within an hour of midnight can be put on the wrong date. docs/CASE_FORMAT.md already keeps case flights off
  clock-change days.
- Source: Art 6(1)(ii), "at least the day after the time of departure previously announced", and Art 5(1)(b),
  "at least the day after the departure as it was planned". Art 9(1)(b) ties the hotel to a stay that "becomes
  necessary". The engine does not judge necessity and uses the date test only.

### I8. Single-leg flights only (read 2026-11-22)

- Choice: no connections. The final destination is the arrival airport of the one flight, and the distance is
  the distance between its two airports.
- Source: Art 2(h) defines the final destination, including the case of directly connecting flights, and the
  last subparagraph of Art 7(1) bases the distance on the last destination. Neither is modelled beyond one leg.

### I9. The exception in Art 3(1)(b) is not modelled (read 2026-11-22)

- Choice: a flight into the zone from a third country on a Community carrier is in scope (SC2) without asking
  whether the passenger received benefits or compensation and assistance in that third country. The note of
  SC2 says so.
- Source: Art 3(1)(b). Also not modelled: the conditions of Art 3(2) to 3(6) (a confirmed reservation and
  check-in, free or reduced fares, the type of aircraft, package tours). Every case is taken to meet them.

### I10. Earth radius for the great circle distance (read 2026-11-22)

- Choice: the `GreatCircle` class of M5 uses one named constant for the Earth radius, 6371.0 km, a common
  rounded mean radius. It is written from general knowledge. No page opened on the build date gives it.
- Source: Art 7(4) asks for "the great circle route method" and names no radius.
- Effect: a distance scales with the radius. The scratch calculation of I5 found no case route whose band
  changes when the radius is moved between the polar and the equatorial value. Boundary checks inject
  distances through `distanceKmOverride` (on and just past 1500 km and 3500 km), so the radius cannot flip a
  band in those checks.
- The case author's own scratch script (M2.3) used the same radius. A match on a distance between the cases and
  the engine is therefore not two separate choices.

### I11. Which text each line was read from (read 2026-11-22)

- Every row and every threshold was checked against the Official Journal text of Regulation (EC) No 261/2004
  at https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32004R0261 (OJ L 46, 17.2.2004), and the
  delay rows also against the two rulings at the addresses in `PACK.md`.
- No line comes from a consolidated version or from the amending regulation. The EUR-Lex page of the regulation
  lists consolidated versions in its sidebar. None was opened, and none is cited in any file.
- The version test of the spec was applied: Articles 5, 6 and 7 as read speak of a "flight". The one
  "journey" in the articles read is in Art 8(1)(a), "the part or parts of the journey not made", on the same
  Official Journal page.

### I12. The exact words relied on for the 3 hour line (read 2026-11-22)

- Sturgeon paragraph 61: "a loss of time equal to or in excess of three hours", that is when passengers reach
  their final destination "three hours or more after the arrival time originally scheduled". The same words
  are in paragraph 69, in point 2 of the operative part, in Nelson paragraph 40 and in point 1 of the Nelson
  operative part.
- So 3h00 exactly is compensated, `comp_delay_min` is "at or above" 180 minutes, and the delay is measured at
  arrival, against the scheduled arrival time.

### I13. Extraordinary circumstances remove compensation and nothing else (read 2026-11-22)

- Choice: when the extraordinary flag is Y the amount is 0 (CP01). The care and refund tables have no such
  column. The flag is a human input: the engine does not decide whether circumstances were extraordinary.
- Source: Art 5(3) for a cancellation, Sturgeon paragraph 69 and Nelson paragraph 40 for a delay. Each speaks of
  compensation only. Art 5(1)(a) and (b) and Art 6(1) give care and a refund with no such exception.

### I14. Which delay each table measures (read 2026-11-22)

- Compensation uses the delay at arrival (I12). Care and refund use the delay at departure, because Art 6(1)
  speaks of a flight "delayed beyond its scheduled time of departure".
- The refund at five hours (Art 6(1)(iii)) is a point under the band lead-in of Art 6(1), which needs a delay
  of two, three or four hours by band. Five hours passes all three, so `refund.csv` needs no band column.

### I15. Spec wording that the source page states differently (read 2026-11-22)

- The build spec describes the EUR-Lex reuse terms as reuse "with the source acknowledged". The legal notice
  says that, unless otherwise specified, the legal documents in EUR-Lex may be reused for commercial or
  non-commercial purposes, under Decision 2011/833/EU. The condition to acknowledge the source is written
  there for the site's editorial content, which is under a Creative Commons Attribution licence. `PACK.md`
  states the terms as the page gives them and names EUR-Lex as the source anyway.
- No other difference was found between the spec's default reading (section 5) and the text. No row or
  threshold written by the earlier start of this module was changed by this check.

### W1. The what-if value 90 (read 2026-11-22)

The check of spec section 7 on the value 90 was run on 2026-11-22. The what-if pack was then cut at G2, so the
value is not used. (Shortened at the review of 2026-11-22: the earlier text described the content of the
amending regulation, which plan rule 13 does not allow.)

## Module log

### M1.1 CSV reader: what it accepts and what it refuses (2026-11-22)

`rights.io.Csv` is a small reader written for this repo. No CSV library is used.

- A field may be wrapped in double quotes so it can hold a comma. A quote inside a quoted field is written twice.
- A field cannot run over two lines. That keeps the rule "row N of the data is line N plus 1 of the file" true,
  so every error can name the line to fix.
- Nothing is trimmed and no line is skipped. A blank line is a ragged row and is refused.
- Refused with the file and line: a row with the wrong number of fields, a quoted field that is not closed, text
  after a closing quote, a quote in the middle of an unquoted field, a repeated or empty column name, and a
  byte order mark at the start of the file.
- Refused with the file only: a missing file, an empty file, a file that is not valid UTF-8.
- A file with a header and no rows is allowed and gives an empty list.
- Paths in messages use forward slashes on every operating system.

### M1.2 Public additions beyond the build plan (2026-11-22)

- `rights.io.CsvRow` and `Csv.rows(Path)`. A `CsvRow` is one data row with its file and line number, and it reads
  a cell as text, a whole number, a number, `Y` or `N`, a timestamp or an enum value. A bad cell throws
  `CsvException` naming the file, the line, the column and the value. The airport loader and the case loader
  use it, and the rule pack loader can use it too, so that code is written once.
- `Csv.shown(Path)`: the path as printed, with forward slashes.
- `CaseRow.matches(Outcome)`: compares in-scope, amount, care and refund. Distance and trail are not compared.
  This is the one place that holds the rule "the expected outcome has distance 0 and an empty trail".
- Enum cells are read with a plain loop over `values()`. No `Class` object is passed around.
- `AirportTable.with(Airport)` refuses a code that is already in the table, so an existing airport cannot be
  replaced by accident. `AirportTable.get` throws `IllegalArgumentException` for an unknown code.
- `AirportTable.load` also refuses a repeated code and a latitude or longitude outside the possible range.
- `DataPaths` holds two constants so far: the airport file and the case file. Each later module adds the
  constant for a data file when it adds the code that opens it. `cases/cases.csv` does not exist until the
  case pack is written, so a test over `DataPaths.all()` belongs after that.

### M1.3 Case rows are checked for shape when they are loaded (2026-11-22)

`CaseFile.load` refuses a row whose filled and empty cells do not fit its event type: a `DELAY` row needs both
actual times and has no notice and no re-routing times, a `CANCELLATION` row needs a notice of 0 or more days and
has no actual times, and the two re-routing times are filled together or not at all. A repeated case id is
refused. The loader does not check airport codes against the airport table and does not judge any answer.

### M1.4 Airport data (2026-11-22)

- The data file was downloaded once to `C:\scratch\eu261-airports\` (HTTP 200, 12,762,265 bytes, SHA-256
  `60259f22797bf86a11e7ad2e074a91c97cf0e9b5e3ae899f4796ecc15a96e1ee`). The licence page in the data repository
  was opened the same day (HTTP 200). Both addresses are in `airports/AIRPORTS_SOURCE.md`.
- The main site of the data project was not opened. The note about its certificate in `AIRPORTS_SOURCE.md`
  repeats what the build brief records. It was not re-tested here.
- 28 rows were copied by a script kept outside the repo. `wc -l airports/airports.csv` prints 29, the header
  included. No coordinate was typed.
- Four names held a character outside ASCII and were changed by one-for-one replacement. The changes are listed
  in `AIRPORTS_SOURCE.md`. This is a deviation from "copied": the names of FCO, IST, MAD and ZRH are not
  byte-for-byte the source names. Codes, country codes and coordinates are.
- The zone column follows a list of 31 country codes. The builder wrote that list from general knowledge and
  did not check it against an official list. `AirportTableTest` checks that the file agrees with the list.
- The pair asked for with both ends in the zone and a long distance is covered twice (Helsinki with Tenerife
  South, Dublin with Larnaca). A scratch calculation over the copied rows put both well past the upper limit
  of the middle band in the build brief and put Dublin to Madrid inside the shortest band. No distance from that
  scratch run is written into the repo. The engine's own figure comes later.

### M1.5 The case brief and its date window (2026-11-22)

- `docs/CASE_FORMAT.md` is the whole brief for the case author. It gives the file format, the coverage list and
  twelve open questions. It holds no limit and no amount from the regulation. The one figure in it is the
  departure delay window of 90 to 119 minutes that the what-if demo needs, and it is labelled as not coming
  from the regulation.
- Scheduled departures must fall between 2025-01-01 and 2026-06-30. Every flight is then in the past on the
  build date, and the window ends more than a year before the application date that the build brief gives for
  the amending regulation. That date is confirmed at source by a later module, not here.
- The brief tells the author to avoid days on which an airport changes its clocks and to leave
  `distance_km_override` empty. Clock changes and injected distances are the job of the checks, not the cases.

### M1.6 Size after this module (2026-11-22)

`java src\main\java\rights\Main.java counts` printed, after this module: 901 Java lines in 23 files, longest
line 119 characters, largest class 103 lines (`Csv.java`). The figure at `skeleton-green` was 291, so this
module added 610 lines against a budget of 400. A shell count of the same kind of line gives 258 for the three
test classes and 63 for `CsvRow`,
which the rule pack loader does not have to write again.

### M2.1 Separation procedure for the case author: commands and listing (2026-11-22)

Run in Windows PowerShell from the repo root, with the repo at commit `96325bd` and a clean working tree:

```
Rename-Item C:\scratch\eu261-case-author C:\scratch\eu261-case-author-attempt1
git clone . C:\scratch\eu261-case-author
Remove-Item -Recurse -Force C:\scratch\eu261-case-author\src
Remove-Item -Recurse -Force C:\scratch\eu261-case-author\.git
Test-Path C:\scratch\eu261-case-author\rules
```

- The last command printed `False`. No `rules` folder exists yet, so nothing else was removed and this file
  stayed in the copy.
- The first command is not in the plan. A folder of that name was already there from an earlier start of this
  module on the same morning. It held a copy made the same way, four saved source pages, one helper script and
  no case. It was renamed, not deleted, and nothing in it was opened.
- Listing of the copy straight after the removals. Folders: `.github`, `.github/workflows`, `.mvn`,
  `.mvn/wrapper`, `airports`, `docs`, `tools`. Files at the top: `.gitattributes`, `.gitignore`, `DECISIONS.md`,
  `LICENSE`, `demo.cmd`, `demo.sh`, `mvnw`, `mvnw.cmd`, `pom.xml`. Files below: `.github/workflows/ci.yml`,
  `.mvn/wrapper/maven-wrapper.properties`, `airports/AIRPORTS_SOURCE.md`, `airports/airports.csv`,
  the build plan (in the repo then, kept outside it since the publish-readiness pass), `docs/CASE_FORMAT.md`,
  `tools/JavaCheck.java`. No `src`, no `.git`, no `rules`, no `cases`.
- Three folders were then added inside the copy by the case author: `sources` (the four saved pages and their
  plain text), `work` (three Python scripts) and `cases` (the two delivered files).
- `cases/cases.csv` and `cases/CASES_NOTES.md` were copied back with `cp`. `sha256sum` printed the same value
  for each file on both sides. They were committed unchanged as `1c10e81`.
- What this shows: the order of the work and what was in the folder. It does not show what an agent read. The
  original folder is on the same machine.

### M2.2 Deviation: the case author was not a separate agent, and it had read the build spec (2026-11-22)

The spec asks for the cases to be written by a separate agent that is told not to read the build spec. That
did not happen. This entry says what happened instead, so that no later file claims more.

- Two ways to start a second agent session were looked at. The command line client, started in the scratch
  folder with a one-line prompt, printed "Failed to authenticate: OAuth session expired and could not be
  refreshed" (at about 08:42). The logs of the earlier start show the same message at 05:08. Signing in again is for
  the account owner, so no credential was touched. The desktop tool that opens another session needs a request
  or a click from the person at the machine, and nobody was there, so it was not used.
- The build rules say to record a deviation and carry on, and the spec lists the case pack among the things
  that are never cut. So the AI agent that ran this module wrote the cases itself.
- What that agent had read before it wrote them: the whole build spec, including its section 5 (the default
  reading of the rules: limits, amounts, the table rules and the interpretation list), the build plan (in the
  repo then, kept outside it since the publish-readiness pass), `docs/CASE_FORMAT.md`, this file,
  `airports/airports.csv`, the loader classes in `src/main/java/rights/io` with the model records, and the brief
  and draft test left in `C:\scratch\eu261-m2-handoff` by the earlier start. The code holds no rule content. The
  spec does.
- What it did after the copy was made: it worked in the copy, fetched the four pages named in
  `cases/CASES_NOTES.md` with `curl` (HTTP 200 each, no certificate option), turned them into plain text, and
  read the recitals and Articles 1 to 9 of the regulation, paragraphs 40 to 42 and 56 to 73 of the first
  ruling with its operative part, and paragraphs 28 to 40, 53, 54, 77 and 78 of the second ruling with its
  operative part. The other parts of the rulings were not read. Each answer in the notes names the words it
  relies on.
- Still true: the pack was written by an AI agent from the Official Journal text and the two rulings, in a
  folder without `src` and without git history, at a time when the repo and its history held no rule file, no
  engine and no check. The agent that wrote it wrote no rule file and no engine code.
- Not true, and not to be written anywhere: that the case author was a separate agent from the build team,
  that it was told not to read the spec, or that it had not read the spec. `docs/CASE_FORMAT.md` tells the
  author not to read the spec. That instruction came too late for this author, and the notes say so.
- What this costs: on the points the sources leave open (reduction for a delay exactly on a line, care after
  a cancellation with long notice, the treatment of Norway, Iceland and Switzerland, the hotel test), the
  cases and the engine both come from agents that had seen the same default reading. A match on those points
  shows less than the spec intended. The notes name the cases concerned (answers 2, 4, 5 and 7).
- Wording for the README and the cheat sheet, when they are written: "The worked cases and their expected
  outcomes were written by an AI agent from the regulation text and the two rulings, in a folder without the
  engine and the rule files. That agent had read the build spec first." Nothing stronger.
- A repair that is open to a later run: give a fresh agent, with no access to the spec, the 70 fact rows with
  the four expected cells and the citation removed, and the three sources. Compare its answers with the pack
  and write every difference under "Disagreements" in `cases/CASES_NOTES.md`. Case ids stay as they are.

### M2.3 The pack as delivered (2026-11-22)

Figures printed by the author's check script in the scratch copy (`python -I work/check_cases.py --coverage`)
and by `wc -l cases/cases.csv` here (71 lines, the header included).

- 70 cases: 39 delays and 31 cancellations. 6 state extraordinary circumstances. 6 are expected out of scope.
  47 routes. All 28 airports of the airport file are used.
- The Dublin to Madrid delay case for criterion 5 is `C001`. Its id is also in `cases/CASES_NOTES.md`.
- Coverage list of the spec, by case id: long routes leaving the zone C025 to C031 and six cancellations;
  inbound on an EU carrier and the same flight on a non-EU carrier C032 with C033, and C066 with C067; a UK
  departure on a non-EU carrier C037 and C069; over 3500 km with both ends in the zone C021, C022 and C056; a
  short route with a departure delay of 90 to 119 minutes C005, C008 and C009.
- The check script re-reads the written file and tests the file rules of the brief. It also works each row
  out again from its timestamps with the reading written in the notes, and it reported 0 problems. That is
  the author checking its own arithmetic. It is not a second opinion. The script holds a small function with
  that reading, so it stays in the scratch folder and is not part of this repo. The rule pack and the engine
  are to be written from the sources and the spec, not from that script.
- UTC offsets in the timestamps come from the time zone database already on this machine (Python 3.12.10
  with `tzdata` 2026.3). Nothing was installed. The zone name for each airport is the author's own choice.
  The script refuses a date within two days of a clock change at either airport.
- No text addressed to AI agents was found on the four pages.
- The pages of the two rulings name the parties, some of which are carriers. Those names are not written in
  any file of this repo. The rulings are cited by the first party and the case numbers only.
- No dash other than the plain hyphen, no byte above 127 and no carriage return is in either file
  (`grep` and the check script). The number of the amending regulation is in neither file.

### M2.4 CasePackTest (2026-11-22)

- `src/test/java/rights/io/CasePackTest.java` was written in this repo after the copy back. It loads the pack
  with `CaseFile.load` and checks: at least 60 rows, unique ids, airport codes that exist in the airport
  table, a citation of 1 to 200 characters and the author label on every row, and the coverage list as far as
  inputs can show it.
- What it cannot see: a distance band. There is no distance code yet. So "a short route" is checked as "a
  delay of 90 to 119 minutes leaving a zone airport, at least twice", and "over 3500 km inside the zone" as
  "one of the two airport pairs that were put in the airport file for that purpose". The engine run of a
  later module shows the bands.
- It judges no expected answer.
- Shown to fail: with the two UK departure rows (C037, C069) deleted from the working copy, the run reported
  "no UK departure on a non-EU carrier" and failed. The file was restored with `git checkout` and its
  `sha256sum` was the committed one again.
- It follows the shape of the draft test that the earlier start of this module had left in the handoff
  folder. The text was written again here.
- Size: `java src\main\java\rights\Main.java counts` printed 980 Java lines in 24 files after this module,
  longest line 119 characters, largest class 103 lines (`Csv.java`). The figure after module 1 was 901, so
  this module added 79 lines against a budget of 60.

### M2.5 Scratch folders left on this machine (2026-11-22)

Outside the repo and not needed to build it: `C:\scratch\eu261-case-author` (the copy, with `sources`, `work`
and `cases`), `C:\scratch\eu261-case-author-attempt1` (the earlier start, renamed) and
`C:\scratch\eu261-m2-handoff` (the earlier start's brief and draft test).

### M3.1 Design call: the table vocabulary is in code, the rules are not (2026-11-22)

`rights.rules.TableSchemas` holds the column names of the four decision tables and the bucket values each
column may hold, as constants. The rule files use these words in their cells and the bucketer of a later
module produces them, so both sides read one list.

- What it holds: file names (`scope`, `compensation`, `care`, `refund`, each plus `.csv`), condition and
  outcome column names, and bucket words such as `SHORT` or `LT_3H`. Zone, event, care and refund values are
  taken from the enums of `rights.model`, so they are written once.
- What it does not hold: any threshold value, any amount, any article, or which combination leads to which
  outcome. Those are in the rule pack files only. The hours and days inside some bucket names are labels the
  spec gives. The numbers behind them are read from `thresholds.csv`.
- The amount column is declared as "a whole number of 0 or more" (`TableSchemas.WHOLE_NUMBER`). Which amounts
  are allowed is rule content, so the loader does not know them. A test of the real pack can.
- The cost of this call: a new bucket value or a new column is a code change in `TableSchemas` and in the
  bucketer, plus the file change. A new row, a changed threshold or a changed amount is a file change only.
- Threshold names are not in code here. `Thresholds` accepts any name the file has. The bucketer asks by name
  and an unknown name throws.

### M3.2 What loading checks, and what it leaves to the audit (2026-11-22)

`RulePack.load` checks structure only:

- the five files exist, are readable CSV, and each has at least one row besides the header;
- the header of each file is exactly the expected columns (column order is free);
- thresholds: a name, a whole number of 0 or more, a unit of `minutes`, `days` or `km`, a comparison text and
  a source on every row, and no name twice;
- tables: a row id, an article and a note on every row, no row id twice, every condition cell is `*`, one
  allowed value, or allowed values joined with `|`, and every outcome cell is an allowed value.

It does not run `TableAudit`. A pack with a gap or an overlap loads, and `RulePackTest` shows that. Reason: the
audit command and the planted-bug work both need to load such a pack in order to report on it.

A broken pack throws `RulePackException`. Its message is the message of the CSV reader: the file with forward
slashes, the line number, and for a bad cell the row id, the column and the value. A file-level problem
(missing file, no rows) has the file only, and a header problem is reported at line 1.

### M3.3 Public additions and small choices beyond the plan (2026-11-22)

- `DecisionTable` is a record of a name, a list of `DecisionTable.Column(name, allowed)` and the rows. Its
  constructor refuses a row whose condition cells are not exactly the columns, because a missing cell would
  act as a silent "any".
- `DecisionTable.bucketsFor(Map)`: picks this table's columns out of the one map that holds the buckets for
  all four tables. A column with no value, or a value the column does not allow, throws
  `IllegalArgumentException`. It is not reported as a gap, so a bucketer mistake cannot be read as a hole in
  the rules.
- `Row.ANY` (the star), `Row.cellValues(String)` and `Row.matches(Map)`. Matching is written once here and is
  used by the evaluator and by the audit.
- `RuleOverlapException.rowIds()`, beside the message that names the rows.
- `TableAudit.AuditResult.clean()`: no gaps and no overlaps.
- When more than two rows match one combination, the audit pairs each further row with the first one. So
  three rows on one combination give two `Overlap` entries, and every row involved is named.
- `Thresholds.comparison(String)`: the plain words of the comparison column, for reports. The unit words are
  the constants `Thresholds.MINUTES`, `DAYS` and `KM`. All three value methods return an `int`.
- `TableSchemas.Schema(name, conditions, outcomes)` with `file()`, and `TableSchemas.all()`.
- `RulePack.rowCount()` counts the rows of the four tables. Thresholds are not counted.
- `RulePack.name()` is the name of the folder.
- `RulePack.withPatch` takes the file name (`care.csv`, `thresholds.csv`), the row id or threshold name, the
  column and the new cell text. An unknown file, key or column throws `IllegalArgumentException`, because the
  request is wrong and the pack is not. A new value that breaks the structure checks throws
  `RulePackException`. The patched pack is rebuilt from the cells as read, through the same checks as a load.
- `rights.io.DataPaths` is unchanged. This module opens no shipped data file: its tests write toy packs to a
  temp folder. The constant for the real pack folder belongs to the module that adds the folder.

### M3.4 Tests and size after this module (2026-11-22)

- Every test uses made-up content: a toy table of sizes and colours for the evaluator and the audit, and toy
  packs in a temp folder for the loader. The toy packs use the real column names because the loader checks
  them. Their rows, thresholds, amounts and articles are invented.
- `.\mvnw.cmd -B -Dtest=TableAuditTest test` ran 5 tests, and `.\mvnw.cmd -B verify` ran 56, both with 0
  failures and 0 errors. The four test classes of this module hold 22 of the 56.
- Shown to fail: with the gap test and the overlap loop in `TableAudit` switched off in the working copy,
  `TableAuditTest` reported 3 failures and 1 error out of 5. The file was put back before the runs above.
- Size: `java src\main\java\rights\Main.java counts` printed 1791 Java lines in 39 files after this module,
  longest line 120 characters, largest class 160 lines (`RulePack.java`). The figure after module 2 was 980,
  so this module added 811 lines against a budget of 480. A shell count of the same kind of line gives 494
  for the eleven main classes and 317 for the four test classes.
- Over budget by 331 lines, and the running total is now 560 over the plan target of 1,231. At the planned
  budgets for modules 4 to 6 the size checkpoint line of 2,600 would be passed, so the manager should expect
  to apply the cut order at the gate or to lower the later budgets. `RulePack.java` is over the 150 line aim
  and under the 200 line limit.

### M4.1 Sources: what was opened, when, and from which address (2026-11-22)

- The earlier start of this module saved six pages to `C:\scratch\eu261-m4-sources` at 09:12 and recorded no
  address for them. So every source was opened again here with plain `curl -L`, with no certificate option,
  into `C:\scratch\eu261-m4-sources\fetch-2`, with a log of each request (`fetch-log.txt`).
- EUR-Lex answered many requests with HTTP 202, an empty body and the header `x-amzn-waf-action: challenge`,
  which is a bot check. It was not worked around: no browser, no other user agent, no challenge solved. The
  same plain request was sent again, one at a time, three minutes apart, until it was answered with 200. The
  log holds 20 answers of 202 besides the ones below.
- Answered with HTTP 200, times in UTC, all on 2026-11-22:
  - https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32004R0261 at 09:26:45 (the Official Journal text)
  - http://data.europa.eu/eli/reg/2004/261/oj at 10:22:36, redirected to https://eur-lex.europa.eu/eli/reg/2004/261/oj
  - https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62007CJ0402 at 09:46:30 (Sturgeon)
  - https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0581 at 10:28:54 (Nelson)
  - https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32026R2202 at 09:40:29 (the amending regulation)
  - https://eur-lex.europa.eu/content/legal-notice/legal-notice.html at 10:10:34 (the legal notice)
- Each fresh page was compared with the 09:12 copy of the same document, after removing the session tokens.
  The five legal pages differ from it at most in one monitoring script tag. The legal notice differs only in attributes
  of its footer links, and its copyright text is the same. So the reading done on the 09:12 copies is a
  reading of the pages at the addresses above. The 09:12 copies of the regulation, the ELI page and the two
  rulings are also the same, apart from session tokens, as the pages the case author fetched at 08:44 from the
  addresses in `cases/CASES_NOTES.md`.
- `PACK.md` records each address with the date read. The times and the log stay in the scratch folder.

### M4.2 The status statement, confirmed at source (2026-11-22)

- On the CELEX 32026R2202 page the title names Regulation (EU) 2026/2202 of the European Parliament and of the
  Council of 16 September 2026, amending Regulation (EC) No 261/2004. Its last article says "It shall apply
  from 23 October 2027." The three facts match the spec wording, so the first line of
  `rules/eu261-2004/PACK.md` is the spec's statement word for word, and there is no difference to log.
- The page of Regulation 261/2004 shows the act as in force, which fits "as in force on 2026-11-22".
- No text addressed to AI agents was found on any of the pages (a search of their plain text for phrases such
  as "AI agent", "language model" and "ignore previous").
- The pages of the two rulings name the parties, some of which are carriers. As in M2.3, those names are not
  written in any file. The rulings are cited by the first party and the case numbers only.

### M4.3 The rule pack as finished (2026-11-22)

- The five CSV files were written by the earlier start of this module and left uncommitted. They were read
  here in full and checked line by line against the Official Journal text and the two rulings (I1 to I15). No
  line was wrong against the text, so none was changed.
- Rows, from `wc -l` less the header line: `thresholds.csv` 17, `scope.csv` 4, `compensation.csv` 15,
  `care.csv` 12, `refund.csv` 3.
- `PACK.md` was added. Its first line is the status statement. Then come "Not legal advice", the files, the
  sources with the address and the date read, the version pin, the reuse terms with the date the legal notice
  was read, and the note that the rules are in the builder's own words with no bulk copy of the legal text.
- `grep -rIl "2026/2202" . --exclude-dir=.git --exclude-dir=target --exclude-dir=report` lists
  `rules/eu261-2004/PACK.md` and this file only. The id of the consolidated version is in no file.

### M4.4 The audit command (2026-11-22)

- `rights.report.AuditCommand.run(RulePack, PrintStream)` returns the exit code. It prints one line per table,
  in the pack's order: the table name, the combinations checked, `gaps N` and `overlaps N`. Under it come the
  gaps (each uncovered combination as `column=value` pairs) and the overlaps (both row ids and the combination
  they share). The last line is `PASS` or `FAIL`.
- `MAX_SHOWN = 10`. One missing row can leave hundreds of combinations uncovered (the compensation table alone
  has 432), so at most 10 gaps and 10 overlaps are printed per table, then a line `... and N more`. The figures
  on the table line are always the full counts.
- It is its own small class and not a method on `ConsoleReport`, which does not exist yet (M7). The build plan
  leaves this to the builder.
- `Main`: `audit` checks the folder in `DataPaths.RULE_PACK`, and `audit --pack <dir>` checks another folder.
  Exit 0 when every table has no gap and no overlap. Exit 1 when any table has one, and also when the pack
  cannot be loaded, with the loader's message after `audit: the rule pack cannot be loaded: `. Exit 2 with the
  usage line for an unknown flag, a missing folder argument or an extra argument.
- Exit 1 for a pack that cannot be loaded is a choice. The spec gives 1 for a failed audit and 2 for bad usage.
  A missing or broken pack folder is a failed check of the pack, not a mistake on the command line.
- Public additions: `AuditCommand` with `run`. `Main.USAGE` now lists `audit [--pack <dir>]`.

### M4.5 `DataPaths.RULE_PACK` (2026-11-22)

`DataPaths.RULE_PACK` is `rules/eu261-2004`, a folder. The five file names inside it are fixed by the rule pack
loader. `DataPaths.all()` now returns three paths. `FixturePathCaseTest` (M8) compares each with the spelling
of `Path.toRealPath()`, which works for a folder as it does for a file. `Main` and the tests open the pack
only through this constant.

### M4.6 Tests (2026-11-22)

- `RealPackTest`, 4 tests: the folder holds exactly the five CSV files and `PACK.md`; all four tables audit
  with no gap and no overlap; every row has an article or a ruling paragraph and a note, and every threshold a
  source and a comparison; the amounts used are exactly the seven allowed amounts of spec section 5 (written
  in the test), `in_scope` is Y or N, and the care and refund cells are values of their enums.
- `MainAuditTest`, 4 tests: the shipped pack exits 0 with the exact output shape; a copy with a deleted row
  exits 1 and prints the uncovered combination; a copy with a widened row exits 1 and names both rows; a bad
  flag, a missing argument and an extra argument exit 2; a missing pack folder exits 1 with the loader's
  message.
- Shown to fail: with the amount of CP11 changed from 125 to 150 in the working copy,
  `.\mvnw.cmd -B -Dtest=RealPackTest test` reported 1 failure out of 4 tests, naming the amount set. The file
  was put back from a copy and `sha256sum` printed the same value as before the change.
- `.\mvnw.cmd -B verify` ran 64 tests with 0 failures, 0 errors and 0 skipped, 8 of them in the two new
  classes. `java src\main\java\rights\Main.java audit` exited 0 and printed, for scope, compensation, care
  and refund in that order, 8, 432, 96 and 4 combinations checked, each with gaps 0 and overlaps 0.

### M4.7 Size after this module (2026-11-22)

- `java src\main\java\rights\Main.java counts` printed, after this module: 2029 Java lines in 42 files, longest
  line 120 characters, largest class 160 lines (`RulePack.java`).
- The figure after module 3 was 1791, so this module added 238 lines against a budget of 110, over by 128. A
  shell count of the same kind of line gives 58 for `AuditCommand` and 156 for the two test classes. The other
  24 are in `Main` and `DataPaths`.
- The running total is now 688 over the plan target of 1,341 for this point. 571 lines are left under the size
  checkpoint line of 2,600 for modules 5 and 6, whose budgets add up to 1,180. The manager should expect to
  apply the cut order at the gate, or to lower the later budgets.

### M5.1 The engine package and its public additions (2026-11-22)

- `rights.engine` holds the seven types of the plan: `DistanceCalculator`, `GreatCircle`, `Bucketer`,
  `StandardBucketer`, `Engine`, `EngineFactory` and `Explain`. The signatures of spec section 6 are kept, with
  the plan additions `Engine.rulePack()`, `Engine.airports()`, `Engine.withAirports(AirportTable)`,
  `EngineFactory.standard(repoRoot)` and `EngineFactory.forPack(repoRoot, packDir)`.
- `GreatCircle.EARTH_RADIUS_KM` is 6371.0, the value of interpretation entry I10. Rounding can push the
  haversine term a hair over 1 for two points on opposite sides of the Earth, so it is capped at 1.
- `EngineFactory.forPack` reads a relative pack folder from the repo root. An absolute folder is used as given.
- `Engine.decide` asks the scope table first. When its row says out of scope, the outcome is EUR 0, care `NONE`
  and refund `NONE`, with the distance, and the trail holds the scope row only. Otherwise it asks compensation,
  care and refund, in that order. The trail holds one `Fired` per table asked, with the row's article and note.
- Addition: `Engine.buckets(CaseFacts)`, the bucket map that `decide` works out for the case. `Explain` needs it
  (M5.4), and the checks of module 6 may use it.
- Addition: `rights.report.CasesCommand` with `runAll` and `checkOne`, which return the exit code, in the same
  shape as `AuditCommand` (M4.4). `Main.USAGE` now lists `cases` and `check --case <id> [--explain]`.

### M5.2 Design call: a column the event type has no fact for gets the value of a zero fact (2026-11-22)

`DecisionTable.bucketsFor` refuses a missing column (M3.3), and the compensation and care tables have columns
that only one event type fills. So the bucketer gives every condition column of all four tables a value for
every case, by one rule: a fact the event type does not have counts as zero.

- A delay: `notice_bucket` is worked out from 0 days of notice, and `reroute_exempt`, `reroute_reduction` and
  `rerouted` are N. A delay row in the case file cannot hold re-routing times (M1.3). Given in code, they are
  ignored.
- A cancellation: `delay_bucket` and `dep_delay_bucket` are worked out from a delay of 0 minutes, and
  `dep_delay_ge_5h` is N.
- A cancellation with no re-routing: `rerouted`, `reroute_exempt`, `reroute_reduction` and `overnight` are N.
- A cancellation with notice at or above `notice_full_days`: `reroute_exempt` is N, because Art 5(1)(c) sets
  no re-routing window for that notice. Row CP07 accepts any value there.
- Every row of the shipped pack that could read one of these zero values has `*` in that column (read in
  `compensation.csv`, `care.csv` and `refund.csv`), so a zero value never decides an answer. The overnight
  flag of a delay is a real fact and is worked out (M5.3).
- `StandardBucketerTest` checks that a delay and a cancellation each give an allowed value for every column of
  every table. A cancellation with no `noticeDays` throws with a message naming the field. The case loader
  already refuses such a row.

### M5.3 How the bucketer measures (2026-11-22)

- A delay is `Duration.between` two `OffsetDateTime` values, so it is measured between instants whatever the
  two offsets are. It is counted in whole minutes, cut toward zero: 179 minutes 59 seconds counts as 179. Every
  time in the case file is given to the minute.
- `delay_bucket` compares the arrival delay with `comp_delay_min` and `comp_delay_full_long_min`.
  `dep_delay_bucket` compares the departure delay with `care_delay_short_min`, `care_delay_medium_min` and
  `care_delay_long_min`, in that order, so the hours in its bucket names are labels only (M3.1).
  `dep_delay_ge_5h` compares the departure delay with `refund_delay_min`.
- Band: at or below `band_short_max_km` is SHORT. Above it, a flight with both airports in the zone is MEDIUM
  at any distance (I5). Otherwise at or below `band_medium_max_km` is MEDIUM, and above it is LONG.
- Notice: at or above `notice_full_days` is `GE_14D`, at or above `notice_mid_days` is `D7_TO_13`, else
  `LT_7D`.
- `reroute_exempt`: with notice in the middle window, the re-routing departs no more than
  `reroute_mid_early_max` minutes before the scheduled departure and arrives less than `reroute_mid_late_lt`
  minutes after the scheduled arrival. With shorter notice, the same with the two `reroute_short_` thresholds.
  A re-routing that departs later than planned passes the first test.
- `reroute_reduction`: the re-routed arrival is at most `reduction_short_max`, `reduction_medium_max` or
  `reduction_long_max` minutes after the scheduled arrival, by band. An earlier arrival counts, as the case
  notes read it too.
- `overnight` (I7): the local date of the new departure, read at the offset written with that time, is after
  the local date of the scheduled departure. The new departure is the actual departure for a delay and the
  re-routing departure for a cancellation.
- No number is written in the bucketer. Every cut point is asked of `Thresholds` by name.

### M5.4 Deviation in form: the explain text is an instance method (2026-11-22)

- Spec section 6 writes `Explain.format(CaseFacts, Outcome)`. The band is not part of an `Outcome`, and the
  trail cannot show it either, because several rows have `*` in the band column. So `Explain` is built with the
  engine that decided the case (`new Explain(engine)`), and `format(CaseFacts, Outcome)` asks
  `engine.buckets(f)` for the band. The method keeps the spec's two arguments.
- Lines: the case and route, `Distance N.N km, band X`, two lines per fired row (`<table> row <id>: <article>`,
  then the note indented), then in scope, `Compensation: EUR n`, care and refund. Lines end with a line feed on
  every operating system, as in `Counts`.
- A character at or above 128 in the data is printed as a backslash-u escape (spec section 3). The shipped files
  are ASCII, so this shows only on a patched pack, which `ExplainTest` uses.

### M5.5 The cases and check commands (2026-11-22)

- `cases` runs every case of `cases/cases.csv` through the standard engine. It prints a `MISMATCH` line, with
  both answers, for each case whose in-scope, amount, care or refund differs, and an `ERROR` line for a case that
  throws. Then `Worked cases: N ran, M match` and `PASS` or `FAIL`. Exit 0 only when every case matches.
- `check --case <id> [--explain]` prints the expected and the engine answer, the explain text when asked, and
  `PASS` or `FAIL`. Exit 1 on a mismatch, 2 on an unknown id. Any other argument list is bad usage: exit 2 with
  the usage line.
- An engine or case file that cannot be loaded, or a case that throws under `check`, gives exit 1 with the
  message after `cases: `. This follows the choice made for `audit` (M4.4).
- Both commands open the files through `DataPaths` from the current folder, so they are run from the repo root,
  like `audit` and `counts`.

### M5.6 The case run: no disagreement to record (2026-11-22)

- First run of `java src\main\java\rights\Main.java cases` with the engine finished: `Worked cases: 70 ran,
  70 match`, exit 0. No case and no rule row was changed. `cases/CASES_NOTES.md` says so under "Disagreements".
- What the match shows is limited by M2.2: the case author had read the spec's default reading before writing
  the cases.
- The engine's distances bear out the scratch figures of I5 and M1.4. Dublin to Madrid (C001 to C003) is 1452.5
  km, 47.5 km under the SHORT limit. The three cases with both ends in the zone and over the middle band limit
  come out MEDIUM: C021 and C056 (Helsinki to Tenerife South, 4741.5 km) and C022 (Dublin to Larnaca, 3720.4
  km). No other case has both ends in the zone above that limit. These figures were printed by a scratch
  program over the 70 cases in `C:\scratch\eu261-m5`, outside the repo.
- `check --case C001 --explain` prints `Distance 1452.5 km, band SHORT`, the compensation row
  `CP03: Art 7(1)(a); Sturgeon para 61; Nelson para 40` and `Compensation: EUR 250`, with exit 0.

### M5.7 Airport rows (2026-11-22)

The plan asks to remove airport rows that no case uses once the case run is settled. A `comm` of the sorted
origin and destination codes of `cases/cases.csv` against the codes of `airports/airports.csv` printed nothing:
28 codes on each side, the same 28. No row was removed. `AIRPORTS_SOURCE.md` still says 28 rows, and its
sentence about removing rows now says this was checked.

### M5.8 Tests, and two faults tried by hand (2026-11-22)

- New test classes: `GreatCircleTest` 2, `StandardBucketerTest` 6, `EngineTest` 4, `ExplainTest` 2 and
  `MainCasesTest` 3, so 17 `@Test` methods. `.\mvnw.cmd -B verify` ran 81 tests with 0 failures, 0 errors and
  0 skipped.
- `GreatCircleTest` is a cross-check of the arithmetic: five airport pairs against the spherical law of cosines
  written in the test, to 0.1 percent. It is not a comparison with sourced distances.
- `StandardBucketerTest` reads every cut point from the shipped pack and tries one minute, one day or 0.1 km
  either side, so it holds no rule number. One test patches `comp_delay_min` and shows the bucket moves with it.
- Fault 1, a comparison flipped from `<` to `<=` at `comp_delay_min` in the working copy: `cases` printed 3
  mismatches (C003, C019 and C026, the three cases exactly 3h00 late at arrival) and exited 1. Two tests of
  `StandardBucketerTest` and one of `MainCasesTest` failed.
- Fault 2, local clock arithmetic in place of instants (`toLocalDateTime()` on both times) in the working copy:
  `cases` still printed 70 of 70. Every case compares two times written at the same airport, at the same
  offset, so no worked case can see this fault. Only the offset test of `StandardBucketerTest` failed. The time
  checks of module 6 need cases whose two times carry different offsets for this reason.
- After each fault the file was put back from a copy, and `sha256sum` printed the value it had before.

### M5.9 Size after this module (2026-11-22)

- `java src\main\java\rights\Main.java counts` printed, after this module: 2688 Java lines in 55 files,
  longest line 120 characters, largest class 160 lines (`RulePack.java`).
- The figure after module 4 was 2029, so this module added 659 lines against a budget of 500, over by 159. A
  shell count of the same kind of line gives 310 for the eight new main classes, 323 for the five test classes
  and 26 in `Main`. 109 of the new lines are imports.
- The size checkpoint line of 2,600 is passed by 88 before module 6 starts. The gate after module 6 will have to
  apply the cut order of spec section 16, as M4.7 foresaw.

### M6.1 The checks package and its public shape (2026-11-22)

- `rights.checks` holds the types of spec section 6 and the plan: `Technique`, `Status`, `CheckResult`,
  `Check`, `CheckCatalogue.all(repoRoot)` and `CheckRunner.run(check, engine)`. These are the only public
  types. The five technique classes (`WorkedCaseChecks`, `BoundaryChecks`, `PropertyChecks`, `TableChecks`,
  `TimeChecks`) and the shared case builder `Flights` are package-private, so the catalogue is the one way in.
- Public additions: `CheckResult.pass(message)` and `CheckResult.fail(message)`, and
  `Check.requirementIds()`, the requirement split at its semicolons, for the trace file of module 7.
- `CheckRunner.run` returns the check's own result, so a wrong answer is `FAIL`. A body that throws a
  `RuntimeException` gives `ERROR` with the simple class name and the message, for example
  `IllegalStateException: no distance for DUB`. A body that returns null gives `ERROR` too. An `Error` such as
  a stack overflow is not caught.
- Order: the worked cases in case file order, `BV-01` to `BV-34`, `PR-01` to `PR-08`, `TB-scope`,
  `TB-compensation`, `TB-care`, `TB-refund`, then `TM-01` to `TM-07`. Building the catalogue throws
  `IllegalStateException` on a repeated id.
- What the later teams need is in place: the demo and the scoreboard run every check through `CheckRunner`,
  module 7 counts checks by `technique()` and builds the trace from `requirementIds()`, and a planted engine
  is any `Engine` built from hand-made parts or a patched pack.

### M6.2 Design call: the checks hold the expected numbers, the engine does not (2026-11-22)

- A boundary or time check writes its facts (179 or 180 minutes, 1500 or 1500.1 km) and its expected answer
  (amount, care, refund) in code. They come from the reading in I1 to I15. A check does not read a threshold
  from the engine's pack, because a check that did would move with a planted change to `thresholds.csv` and
  could not catch it.
- The engine side is unchanged: the bucketer and the rule code still hold no rule number.
- Table checks are the one kind that reads the engine's own pack: each one audits the table of the engine it
  is given.

### M6.3 Requirement ids (2026-11-22)

- Boundary checks: `thresholds/<name>`, two checks per threshold.
- Worked cases: `general/worked-cases`. The rows a worked case fired come from its trail, which module 7 reads
  for the trace file, as the plan says.
- Property checks name the thresholds or rows that decide the claim (`PR-01` the two compensation delay lines,
  `PR-02` the two notice lines, `PR-03` `compensation/CP01`, `PR-04` `scope/SC3` and `scope/SC4`, `PR-06` the
  three care lines), and a general slug where no single row or threshold does (`PR-05`, `PR-07`, `PR-08`).
- Table checks: every row id of that table in the shipped pack, read when the catalogue is built. So each row
  of the trace file will list its table check.
- Time checks: `general/delays-on-instants` or `general/overnight-local-date`, plus the threshold or care row
  the case lands on.
- `CheckCatalogueTest` counts an id as resolved when a `thresholds/` id names a threshold of the shipped pack, a
  table id names a row of that table, or a `general/` id is a lower case slug. There is no list of general
  slugs to resolve against, so for those the test checks the shape only. The slugs in use are
  `worked-cases`, `allowed-amounts`, `same-answer-for-same-facts`, `unrelated-airport`, `delays-on-instants`
  and `overnight-local-date`.

### M6.4 Boundary checks (2026-11-22)

- 34 checks, two per threshold of `thresholds.csv`: one exactly on the line and one just past it on the
  other side, as in the pairs the brief lists (2h59 and 3h00, 1500 km and just over). The point on the line
  belongs to one side, so each threshold has both sides and the line itself covered. Just over a distance is
  0.1 km.
- Every boundary flight is Frankfurt to New York on a carrier licensed in the zone. It is in scope under
  Art 3(1)(a) and has one end outside the zone, so the injected distance alone decides the band. 1000, 2000
  and 6000 km stand for SHORT, MEDIUM and LONG. The rule that both ends in the zone means MEDIUM at any
  distance (I5) is left to the worked cases C021, C022 and C056.
- Each check compares in scope, amount, care and refund, not only the field the threshold moves.
- The four band checks use delays of 200 and 270 minutes, away from every delay line. A first version used
  180 and 240, which sit on other lines, and a fault at `comp_delay_min` then also failed the band checks.
- A re-routing is the cancelled flight shifted by N minutes at both ends. `reroute_short_late_lt` and
  `reduction_short_max` would share the same facts on SHORT at 2h00, so the two `reroute_short_late_lt`
  checks run on LONG.

### M6.5 Seeded property checks (2026-11-22)

- The eight claims of spec section 11, 2,000 trials each, `java.util.Random` with seed 20261122 plus the
  check number. A failure message gives the claim, the seed, the case number and the case as drawn. There is
  no shrinking and no generator library. The code calls them seeded property checks and nothing more.
- `Flights.random` draws two different airports from the engine's own table, a scheduled departure in 2025
  at a whole-hour UTC offset from -8 to +9, an arrival 45 to 944 minutes later at another such offset, a
  carrier flag, the extraordinary flag one time in five and an injected distance of 100 to 12,099 km one time
  in three. A delay is 0 to 599 minutes late at departure and that plus or minus an hour at arrival. A
  cancellation has 0 to 30 days of notice and is re-routed half the time.
- `PR-04` draws until the flight leaves from outside the zone and either lands outside it or flies a carrier
  not licensed in it (at most 1000 draws per trial), so it cannot pass on zero out of scope flights.
- `PR-08` adds an airport coded `ZZZ` at a random place and zone through `withAirports`.
- An exception inside a trial gives `ERROR` with the seed and the case number in front of the class and
  message.
- With the standard engine every property check printed "no failure found in 2000 seeded cases".

### M6.6 Time checks (2026-11-22)

- Seven checks: an actual arrival written in UTC and an actual departure written in UTC (two offsets in one
  case), the night the clocks go back in Madrid (2025-10-26) and the night they go forward in Dublin
  (2025-03-30), a new departure at 23:59 and at 00:01 local for the overnight flag, and a departure from New
  York at 23:30 local that is already the next day in UTC.
- The dates and offsets of the clock changes are written from general knowledge, not from a page read on the
  build date. The engine reads the offset written with each time and does not look up a time zone, so these
  checks test the arithmetic on instants and the local date rule of I7, not a time zone database.

### M6.7 DeniedBoardingStubTest (2026-11-22)

`src/test/java/rights/DeniedBoardingStubTest.java` has the exact `@Disabled` text of spec section 11 and one
test method, so Surefire reports 1 skipped. The three cases in its comments are Art 4(3) (refused against
their will), Art 4(1) (a volunteer) and Art 2(j) (refused for inadequate travel documentation, which is not
denied boarding). Their wording was checked against the copy of the Official Journal page saved on the build
date at `C:\scratch\eu261-m4-sources\fetch-2\reg-oj.html`. The page was not fetched again.

### M6.8 Tests, and faults tried against the catalogue (2026-11-22)

- `CheckCatalogueTest` runs 127 tests: one dynamic test per check (123, each named by its check id) and four
  more for unique ids and order, the minimum per technique, every threshold named by at least two boundary
  checks, and every requirement id resolving. `CheckRunnerTest` has three tests. Surefire names the dynamic
  tests by number in its XML report, and every failure message starts with the check id.
- `.\mvnw.cmd -B -Dtest=CheckCatalogueTest test` exited 0. `.\mvnw.cmd -B verify` ran 212 tests with 0
  failures, 0 errors and 1 skipped.
- Faults tried with a scratch program in `C:\scratch\eu261-m6` (`Faults.java`, not in the repo), which builds
  engines from hand-made parts and patched packs and runs the whole catalogue through `CheckRunner`. The
  standard engine passed every check. Each fault below was caught by at least one `FAIL`:
  - local clock arithmetic in place of instants: `TM-01` to `TM-04` only. No worked case has two offsets in
    one flight, as M5.8 found, so the time checks are the only catch.
  - the overnight flag read on the UTC date: three worked cases, `TM-06`, `TM-07`.
  - `comp_delay_min` 181: three worked cases, `BV-06`, `TM-01`, `TM-03`.
  - `notice_mid_days` 8: `WC-C043`, `BV-20`.
  - `CP04` paying 250: six worked cases, `BV-02`, `BV-03`.
  - `CP06` paying 250: five worked cases, `BV-04`, `BV-08`, `PR-01`, `TM-07`.
  - `CA05` giving no care: `WC-C015`, `PR-06`, `TM-06`.
  - `CP01` paying 250 when the extraordinary flag is set: six worked cases, `PR-03`.
  - `SC4` in scope: `WC-C039`, `WC-C070`, `PR-04`.
  - `RF1` widened to any departure delay, so it overlaps `RF2`: `TB-refund` fails, and the checks that reach
    the refund table give `ERROR` (`RuleOverlapException`).
  - every distance 5 percent too long: `WC-C001` to `WC-C003` and five time checks, which fly Dublin to
    Madrid. The boundary checks inject their distance and do not see it.

### M6.9 Size after this module (2026-11-22)

- `java src\main\java\rights\Main.java counts` printed, after this module: 3349 Java lines in 70 files,
  longest line 120 characters (`PropertyChecks.java`), largest class 160 lines (`RulePack.java`).
- The figure after module 5 was 2688, so this module added 661 lines against a budget of 680. A shell count of
  the same kind of line gives 491 for the twelve main classes and 170 for the three test classes.
- The size checkpoint line of 2,600 is passed by 749. 651 lines are left under the cap of 4,000, and the plan
  gives 520 to module 7, 230 to module 8 and about 700 to the planted classes and the scoreboard. The gate
  has to apply the cut order of spec section 16.

### M7.1 What module 7 built, after the cut at the gate (2026-11-22)

- Built: the `demo [--open]`, `sample` and `report` commands, and in `rights.report` the classes
  `ConsoleReport`, `HtmlReport` (plain), `SampleOutput` and `PlantedSection`, with `Counts` extended.
- Not built, as G2 cuts 1 to 3 decide: `rules/hypothetical-care-90min/`, `WhatIf`, the `what-if` command,
  `WhatIfTest`, `Traceability`, the `trace` command, `evidence/traceability.csv` and `TraceabilityTest`.
  Criteria 11 and 13 are not met. `Check.requirement` is unchanged, so the trace file can still be added later
  without changing a check.
- The plan's build order (commit after demo and sample, then after report) became one commit: the demo writes
  the page, so the two steps cannot be green apart, and the three steps after them were cut.
- `src/main/java/rights/checks` and `cases/` were not touched. `git diff --quiet checks-frozen --
  src/main/java/rights/checks cases` exited 0 in Git Bash before the commit.

### M7.2 The demo (2026-11-22)

- `ConsoleReport.demo(Engine engine, Path page, boolean open, PrintStream out)` returns the exit code. This
  signature is a public addition: the engine and the page path are parameters so a test can run the demo
  against a pack with one wrong amount and write that page to a temp folder. `Main` passes the standard
  engine and `report/index.html`.
- The parts, in the order of spec section 10: (1) one header line with the pack name, its table row count and
  "not legal advice, not a claims tool"; (2) the sample table of `SampleOutput`; (3) the whole check
  catalogue run through `CheckRunner`, one line per check that does not pass, then `Worked cases: N ran,
  M match` (from the worked case checks) and `All checks: N ran, M PASS`; (4) the table check, printed by
  `AuditCommand.run`, the same code as the `audit` command; (5) the lines of `PlantedSection`; (6) one line
  saying the what-if pack was cut, with no figure, as G2 cut 2 asks; (7) the page path as the last line.
- Part 3 runs every check, not only the worked cases, because spec section 11 says the checks are run two
  ways, by the demo and by JUnit.
- Exit 0 only when every check passes and no table has a gap or an overlap. Otherwise 1, and the page is still
  written. A data file that cannot be read or a page that cannot be written gives exit 1 with
  `demo: <message>`, the same rule M4.4 and M5.5 chose for `audit` and `cases`. A bad flag gives exit 2.
- `--open` calls `java.awt.Desktop.browse` after the page is written. Where no desktop is available it prints
  one line naming the exception class, and the exit code does not change. `--open` was not run in this
  session, because it would open a browser on this machine. Only the argument check is tested.
- Line endings: `println` writes the platform separator (CR LF on Windows) and the sample block uses LF, as
  `Counts` and `Explain` already do. The tests accept either.

### M7.3 The sample block (2026-11-22)

- `SampleOutput.block()` shows five worked cases: C001 (Dublin to Madrid, SHORT band, EUR 250), C022 (both
  ends in the zone and over the middle band limit, EUR 400), C028 (LONG band, EUR 600), C037 (a departure from
  a UK airport on a carrier not licensed in the zone, out of scope) and C044 (a cancellation with 6 days'
  notice, EUR 125). The picks are a choice of examples. Every cell is decided by the engine when it runs.
- Columns, as spec section 10 lists them: case, route, distance, event, key fact, compensation, care,
  refund, table row and article. The distance cell also carries the band, asked of the engine as `Explain`
  does. The key fact is the arrival delay for a delay and the notice in days for a cancellation, with
  ", extraordinary" added when that flag is set. The row shown is the compensation row, or the scope row for
  an out of scope flight, taken by its place in the trail (scope first, then compensation).
- Public addition: `SampleOutput.block(Engine)`. `rows` and `table` are package-private and used by
  `HtmlReport`.

### M7.4 The report page (2026-11-22)

- Plain, as G2 cut 1 asks: one static UTF-8 file with `<meta charset="utf-8">`, no script and no network
  address. One line of inline CSS draws the cell borders.
- Content: the status statement, read at run time from the first line of `rules/eu261-2004/PACK.md`, so the
  statement is kept in one file; "Not legal advice. Not a claims tool."; the five files of the shipped pack as
  HTML tables, straight from the CSV files, so the thresholds are shown as well as the four decision tables;
  every worked case with the columns of the sample block; the lines of `PlantedSection`.
- `HtmlReport.write(Path)` keeps the signature of spec section 6 and always uses the shipped engine, also
  when the demo was given another one. Only a test does that.
- The five pack file names are listed in `HtmlReport.PACK_FILES`, as `MainAuditTest` lists them. The rule pack
  loader fixes the same names. A rename has to change both places.
- `report` writes the page and prints its path, exit 0.

### M7.5 Data paths (2026-11-22)

- `DataPaths.RULE_PACK_NOTES` (`rules/eu261-2004/PACK.md`) is new and in `all()`.
- `DataPaths.PLANTED_REGISTER` (`planted/REGISTER.csv`) and `DataPaths.REPORT` (`report/index.html`) are new
  constants that are not in `all()`. The register does not exist until the planted-bug team writes it, and
  the page is generated and ignored by git, so `FixturePathCaseTest` (M8) could not call `toRealPath` on
  either in a fresh clone. The planted-bug team adds `PLANTED_REGISTER` to `all()` when it commits the file.

### M7.6 The counts block (2026-11-22)

`Counts.block()` keeps its three size lines and adds three: the checks in the catalogue with the number per
technique (the catalogue is built, not run), the worked cases in `cases/cases.csv`, and the planted bugs
registered (the data rows of `planted/REGISTER.csv`, 0 while that file does not exist). There is no JUnit test
count. Printed on 2026-11-22: `Checks in the catalogue: 123 (worked case 70, boundary 34, property 8, table 4,
time 7)`, `Worked cases: 70`, `Planted bugs registered: 0`.

### M7.7 Tests changed and added (2026-11-22)

- `MainTest` was renamed `MainUsageTest` with `git mv`, the name the plan gives. Its test
  `demoPrintsOneLineAndExitsZero` asserted the skeleton's placeholder line, which the spec's demo replaces, so
  that assertion was wrong from this module on. It was replaced by the golden structure test in
  `ConsoleReportTest`, which checks more. The counts test was kept and now also checks that `sample` prints
  `SampleOutput.block()`. The bad usage test now covers eight argument lists (no command, an unknown command,
  and bad flags or extra arguments for `demo`, `sample`, `report`, `counts` and `cases`) and checks that the
  usage line is printed.
- `CountsTest` asserted three lines. The block now has six by design (M7.6), so the test was changed to six
  lines and checks the new ones against `CheckCatalogue` and the case file. Its three old checks are kept.
- New: `ConsoleReportTest` 2 tests (the seven parts in order, the last line `report/index.html`, ASCII only,
  all worked cases matching, five sample rows with the Dublin to Madrid row at EUR 250 in the SHORT band with
  row CP03; and a demo against a pack whose row CP03 pays 300, which exits 1, names `FAIL WC-C001`, shows
  `EUR 300` in the sample and still writes the page). `HtmlReportTest` 2 tests (the head with the charset tag,
  the status statement, no script and no `http`, a table per pack file, an escaped case row, the planted
  line; and a page path whose folder is a file, which throws `UncheckedIOException`). With `MainUsageTest`,
  6 `@Test` methods for the M4 and M7 share of the unit test minimum.
- The golden structure test runs the demo with the real page path, so a test run writes `report/index.html`
  in the repo. That folder is generated and ignored by git, and the demo writes it anyway.
- Faults tried by hand, each file put back from a copy in `C:\scratch\eu261-m7` afterwards: the demo always
  returning 0 (the wrong-amount test failed); the charset tag removed (the page test failed); `demo --opne`
  accepted as `--open` (the usage test failed).

### M7.8 Results (2026-11-22)

- `.\mvnw.cmd -B verify` in PowerShell, and `./mvnw -B verify` in Git Bash: each 211 tests, 0 failures,
  0 errors, 1 skipped.
- `Measure-Command { .\demo.cmd }` in PowerShell: 5.50 seconds, exit 0, 28 lines, last line
  `report/index.html`. `./demo.sh` in Git Bash: exit 0, the same last line, no byte at or above 128.
- Git Bash greps of criteria 17, 18 and 22 printed nothing. `grep -rIl "2026/2202" . --exclude-dir=.git
  --exclude-dir=target --exclude-dir=report` listed `DECISIONS.md` and `rules/eu261-2004/PACK.md` only.

### M7.9 Size after this module (2026-11-22)

- `java src\main\java\rights\Main.java counts` printed, after this module: 3668 Java lines in 75 files,
  longest line 120 characters (`PropertyChecks.java`), largest class 160 lines (`RulePack.java`).
- The figure at `checks-frozen` was 3286, so this module added 382 lines against the G2 budget of 260, over by
  122. A shell count of the same kind of line gives: `SampleOutput` 75, `ConsoleReport` 71, `HtmlReport` 66,
  `PlantedSection` 10, and 46 more in `Main`, `Counts` and `DataPaths` (268 in main code); `ConsoleReportTest`
  64, `HtmlReportTest` 40, and 10 more in `MainUsageTest` and `CountsTest` (114 in tests).
- A first version added 428. It was cut to 382 by reading the pack CSV files for the page instead of building
  tables from `Row` objects, dropping the match count from the page, merging the sample test into the golden
  test, and a few loops written as streams.
- 332 lines are left under the cap of 4,000. G2 gives 150 to module 8 and 300 to the planted classes, the
  scoreboard and its test, 450 in all, so 118 are missing. Not decided here, for the manager: module 8 can give
  lines back as G2 already suggests (move the article and source tests of `RealPackTest` into `StructureTest`
  and drop its audit test, which `TB-scope` to `TB-refund` repeat); this module could give back about 25 by
  having part 3 of the demo run only the worked cases through `CasesCommand`, at the cost of the demo no
  longer running the checks that spec section 11 says it runs.

### M8.1 What module 8 built (2026-11-22)

- `README.md`, to the outline of spec section 12, and six tests in `src/test/java/rights`: `ReadmeDriftTest`,
  `ReadmeFirstScreenTest`, `AsciiOutputTest`, `AsciiSourceTest`, `StructureTest` and `FixturePathCaseTest`.
- Public addition: `DataPaths.README` (`README.md`), also in `all()`, so `FixturePathCaseTest` checks the letter
  case of the file the README tests open. A file saved as `readme.md` would pass on Windows and fail on Linux.
- `src/main/java/rights/checks` and `cases/` were not touched. `git diff --quiet checks-frozen --
  src/main/java/rights/checks cases` exited 0 in Git Bash before the commit.

### M8.2 README choices (2026-11-22)

- First line. The spec says the plain sentence is the first line of the README, and its outline puts the title
  with its subtitle first, then the sentence. The README follows the outline: the display name as the `#` title,
  then the plain sentence as the first line of text.
- The sample block and the numbers block are the output of `sample` and `counts`, unchanged, inside a `text`
  code fence between HTML comment markers (`<!-- sample:start -->`, `<!-- numbers:end -->` and so on), which
  GitHub does not show.
- The role line is the draft of spec section 12, word for word, under the words "Draft, for Alex to confirm
  before any push". One sentence is added under it: the scoreboard does not exist yet, so that part of the line
  holds only once round 1 has been run and recorded. Without it the line would claim something untrue today.
- "What this shows" lists the six items of the outline. The last, measuring a test suite with hand-planted bugs,
  is marked "Not run yet". CI is not in the list. The CI section says "Workflow file included, not yet run."
- Times: "Measured times: not run yet", with no figure. Planted bugs: no figure. The README says no planted bug
  has been written, round 1 has not been run, and round 2 was cut (G2).
- The case wording is the one fixed in M2.2. The limit of spec section 11 is added in plain words: AI agents
  wrote the engine on the same day from the same public text, so a match is agreement between two AI-written
  things and not a lawyer's check.
- "Which text is implemented" quotes the first line of `rules/eu261-2004/PACK.md`, then the one next-step line
  of spec section 12. Nothing else about the amending regulation.
- The only figures in the prose are exit codes, the release level and JDK versions, the read date taken from
  `PACK.md` and the case id C001. Every count is in the two generated blocks.
- Banned words of spec section 15: a case-insensitive whole-word grep of `README.md` for proves, never,
  guarantees, "correct every time", property-based and perfect printed nothing.

### M8.3 The tests (2026-11-22)

- `ReadmeDriftTest` runs `counts` and `sample` through `Main.run`, so it compares with what the command prints
  and checks exit 0. Normalising: line endings, trailing spaces, the code fence lines, and blank lines at either
  end. A second test checks that the README holds the first line of `PACK.md` word for word, so the status
  statement cannot drift apart between the two files.
- `ReadmeFirstScreenTest` takes the text above the first line that starts with `## `. Code blocks, HTML comments
  and headings are not prose. A sentence ends at `.`, `!` or `?` before a space, or at a blank line. More than 25
  words fails. A test count is a number followed by "tests" or "JUnit tests", or Surefire's "Tests run:", anywhere
  in the README. The first version of the pattern allowed a comma after the number, and it flagged "Round 2,
  tests added" in the README, a false positive. The pattern now allows only thousands groups such as 1,024, and
  the made-up README in the second test of the class holds that phrase, so the fix stays in place.
- `AsciiOutputTest` runs `demo`, `sample` and `counts` through `Main.run` and removes every ASCII character from
  the output. Anything left fails the test and is shown. The planted-bug team adds `scoreboard` to the list.
- `AsciiSourceTest` reads every file of the eight types and reports the first byte at or above 128 in each. Only
  `target/`, `.git/` and `report/` at the repo root are skipped. The Java package folder
  `src/main/java/rights/report` has the same name as the generated folder (see B6), so the test also asserts that
  `Counts.java` in it was read, and that `README.md` and `cases/cases.csv` were read.
- `StructureTest` checks the three limits of `LineCounter` against its own constants, at most 40 airport rows,
  an article and a note on every table row, and a source and a comparison on every threshold. There is one rule
  pack, because the what-if pack was cut at the gate (G2), so the test checks that one, as the build plan's note
  on this module says.
- `FixturePathCaseTest` compares each entry of `DataPaths.all()` with the spelling `toRealPath()` returns,
  relative to the repo root with forward slashes. A second test shows that `cases/cases.csv` written in capitals
  does not match on this machine. Windows opens a file whatever the case, so a check with `Files.exists` would
  pass here.
- The tests of this module hold no unicode escape. The file-writing tool of this session turned one typed into a
  first draft into the character itself, and `AsciiSourceTest` caught it on its first run.

### M8.4 How to refresh the two README blocks (2026-11-22)

`ReadmeDriftTest` fails when either block differs from its command. Any change to a Java file under `src` moves
the line figures, and a change to the checks, the cases, the planted register or the engine can move the rest.

1. Finish every Java and data change of the commit first.
2. From the repo root run `java src/main/java/rights/Main.java counts` and
   `java src/main/java/rights/Main.java sample`.
3. In `README.md`, replace the lines between the opening fence line (three backticks and `text`) and the closing
   fence line inside the `numbers:start` and `numbers:end` markers with the `counts` output, and inside the
   `sample:start` and `sample:end` markers with the `sample` output. Copy the text unchanged. Leave the markers
   and the fence lines as they are.
4. Save with an editor as UTF-8 with no byte order mark, or with a script that writes ASCII. Do not redirect a
   command into the README with `>`: Windows PowerShell 5.1 writes UTF-16.
5. Run `.\mvnw.cmd -B "-Dtest=Readme*Test" test`, then `.\mvnw.cmd -B verify`, then commit.

This module filled the blocks with a short Python script kept in its session scratch folder, outside the repo.
It did steps 2 and 3 and nothing else.

### M8.5 Tests moved and removed (2026-11-22)

- G2 asked this module to move the article and source test of `RealPackTest` into `StructureTest` rather than
  write it again. `RealPackTest.everyRowHasAnArticleAndEveryThresholdHasASource` was moved with the same
  assertions. Only its messages changed.
- G2 allowed this module to drop `RealPackTest.everyTableCoversEveryCombinationExactlyOnce`, and it is dropped.
  The same audit of each table is run by the checks `TB-scope`, `TB-compensation`, `TB-care` and `TB-refund`,
  which `CheckCatalogueTest` runs as one JUnit test each. The table names and their order are still asserted by
  `RulePackTest` and `MainAuditTest`. `RealPackTest` keeps its file name test and its allowed values test.
- Cut 6 of G2 (no unit tests beyond those named) was applied to this module's own tests. A first version had a
  test of its helper on made-up input in five of the six classes. The ones in `AsciiOutputTest` and
  `ReadmeDriftTest` were removed, and the one in `AsciiSourceTest` became two assertions on the real walk. The
  faults tried by hand below cover them. Two stayed, because each is a few lines and without it the class could
  pass while checking nothing: the made-up README in `ReadmeFirstScreenTest` and the capitals path in
  `FixturePathCaseTest`.

### M8.6 Faults tried by hand (2026-11-22)

Each fault was applied to the working tree by a script in `C:\scratch\eu261-m8` (`fault.py`, not in the repo),
the named test was run with `.\mvnw.cmd -B "-Dtest=<name>" test`, and the files were copied back from a backup in
the same folder. `diff -r` against the backup was empty afterwards. Every run exited 1, for the reason shown.

| Fault | Test | Reported |
|---|---|---|
| `Worked cases: 70` changed to 71 in the numbers block | `ReadmeDriftTest` | the counts block differs |
| "All 5 tests pass." added above the first heading | `ReadmeFirstScreenTest` | `test count: 5 tests` |
| a sentence of 26 words added above the first heading | `ReadmeFirstScreenTest` | `26 words: ...` |
| a `.md` file holding the byte 0x96 put in `src/main/java/rights/report` | `AsciiSourceTest` | `src/main/java/rights/report/notes.md: byte 150 at offset 2` |
| the sample printing a euro sign after `EUR` | `AsciiOutputTest` | `demo printed characters at or above 128` |
| `DataPaths.CASES` spelled `Cases/cases.csv` | `FixturePathCaseTest` | expected `Cases/cases.csv` but was `cases/cases.csv` |
| the article of scope row SC1 written without `Art` | `StructureTest` | `scope row SC1: 3(1)(a)` |
| the date in the README's status statement changed | `ReadmeDriftTest` | README.md does not quote the first line of PACK.md |

A file copied back keeps a modified time older than the class compiled from the fault, so Maven did not compile
it again, and the next full verify failed on a fault already undone (a stale `DataPaths` class). The `target`
folder was deleted and the build run again from clean. After restoring files by copy, delete `target` before
trusting a run.

### M8.7 Results (2026-11-22)

- `.\mvnw.cmd -B "-Dtest=Ascii*Test" test`, `.\mvnw.cmd -B -Dtest=StructureTest test`,
  `.\mvnw.cmd -B -Dtest=FixturePathCaseTest test` and `.\mvnw.cmd -B "-Dtest=Readme*Test" test`: each exit 0.
- `.\mvnw.cmd -B verify`, run with no `target` folder: 220 tests, 0 failures, 0 errors, 1 skipped, exit 0.
- `Measure-Command { .\demo.cmd }`: 5.05 seconds, exit 0, 28 lines, last line `report/index.html`.
- Git Bash: the greps of criteria 17, 18, 22 and 24 printed nothing. `grep -c "Regulation (EU) 2026/2202"
  README.md` printed 2. `grep -rIl "2026/2202" . --exclude-dir=.git --exclude-dir=target --exclude-dir=report`
  listed `DECISIONS.md`, `README.md` and `rules/eu261-2004/PACK.md`. The grep of criterion 23 for the id of the
  consolidated version printed nothing. (Reworded at G3: this line first quoted that grep with its pattern,
  which made this file match it.)

### M8.8 Size after this module (2026-11-22)

- `java src\main\java\rights\Main.java counts` printed, after this module: 3853 Java lines in 81 files, longest
  line 120 characters (`PropertyChecks.java`), largest class 160 lines (`RulePack.java`).
- The figure after module 7 was 3668, so this module added 185 against the G2 budget of 150, over by 35. A shell
  count of the same kind of line gives: `StructureTest` 45, `ReadmeFirstScreenTest` 43, `ReadmeDriftTest` 41,
  `AsciiSourceTest` 36, `FixturePathCaseTest` 29, `AsciiOutputTest` 20 (214 in new tests), `DataPaths` 1 more,
  and `RealPackTest` 30 fewer (73 to 43).
- A first version added 250. It was cut to 185 by removing the helper tests named in M8.5, writing the
  first-screen rule with two regular expressions instead of a loop, and checking the one pack there is.
- 147 lines are left under the cap of 4,000. G2 gives 300 to the planted classes, the scoreboard, the
  `scoreboard` command and their test, so 153 are missing. Not decided here, for the manager. M7.9 names one
  more place to give back about 25 lines.

## Planted-bug log

### P1. Separation procedure for the planted-bug author: commands and listing (2026-11-22)

The planted bugs were written by an AI agent started by the orchestrator for this step only, not by the agents
that wrote the checks. It was told to work in a scratch copy from which the checks, the tests and the cases had
been removed, not to read the tests while authoring, and not to run round 1.

Run in Windows PowerShell, with the repo at commit `a0c99d3` (tag `checks-frozen`) and a clean working tree:

```
git clone --no-hardlinks C:\Users\Alex\Projects\eu261-rules-engine C:\scratch\eu261-planted-author
Remove-Item -Recurse -Force C:\scratch\eu261-planted-author\src\main\java\rights\checks
Remove-Item -Recurse -Force C:\scratch\eu261-planted-author\src\test
Remove-Item -Recurse -Force C:\scratch\eu261-planted-author\cases
Remove-Item -Recurse -Force C:\scratch\eu261-planted-author\.git
Get-ChildItem -Recurse -Directory -Name C:\scratch\eu261-planted-author
```

- The last command printed these folders: `.github`, `.mvn`, `airports`, `docs`, `rules`, `src`, `tools`,
  `.github\workflows`, `.mvn\wrapper`, `rules\eu261-2004`, `src\main`, `src\main\java`, `src\main\java\rights`,
  `src\main\java\rights\engine`, `src\main\java\rights\io`, `src\main\java\rights\model`,
  `src\main\java\rights\report`, `src\main\java\rights\rules`. No `src\main\java\rights\checks`, no `src\test`,
  no `cases`, no `.git`.
- Files at the top of the copy: `.gitattributes`, `.gitignore`, `DECISIONS.md`, `LICENSE`, `README.md`,
  `demo.cmd`, `demo.sh`, `mvnw`, `mvnw.cmd`, `pom.xml`.
- `.git` is removed for the reason G1 gives for the case author: history would bring the removed folders back.
- The procedure removes folders only. `DECISIONS.md` (the M6 entries) and the README numbers block in the copy
  still name checks by id and give the count per technique. The author read G1 to G3 and M8.4 of this file and
  not the M6 entries.
- Read in the original folder before the copy existed: `git status`, `git log --oneline`, `git tag -l`, the top
  level listing, the first 200 lines of the build plan (in the repo then, kept outside it since the
  publish-readiness pass) and the headings of this file. The last two are also in the copy. Nothing under
  `src/test`, `src/main/java/rights/checks` or `cases` was opened at any point.
- Read in the copy while authoring: the `engine`, `rules`, `io` and `model` sources,
  `report/PlantedSection.java`, `report/Counts.java`, `report/LineCounter.java`, and the five CSV files of
  `rules/eu261-2004`.
- Files written in the copy and copied back with `Copy-Item`: `planted/table-mutants.csv`, `planted/REGISTER.csv`
  and the four classes in `src/main/java/rights/planted`. `cmp` found each copied file the same as its source.
- What this shows: the order of the work and what was in the folder. It does not show what an agent read. The
  original folder is on the same machine, and the git tags show order only.

### P2. The planted bugs as written (2026-11-22)

- `planted/table-mutants.csv`: one data bug per row, columns `id,file,key,column,value`, each meant for
  `RulePack.withPatch(file, key, column, value)` on the shipped pack. `planted/REGISTER.csv`: one row per bug,
  columns `id,kind,description,authoring,equivalent_reason`. `kind` is `data` or `code`. `authoring` is
  `separate-copy` for every row. `equivalent_reason` is empty unless the bug is listed as equivalent.
- Read back with `Csv.read` from the copy, the register has 22 rows and the data file 18. `counts` in the repo
  printed `Planted bugs registered: 22`.
- Data bugs D01 to D18: eight threshold values (a "more than" reading at 4h00 on the long band and at 14 days of
  notice, a value copied from the wrong band or window four times, a value in hours in a minutes column, 1499 for
  "1500 km or less"), two amounts, one condition cell that makes an overlap, one that makes a gap, one wrong
  citation, two care outcomes, two scope outcomes and one refund outcome. Each is described in the register.
- Code bugs C01 to C04: exactly four, one of each kind spec section 8 requires, as G2 cut 5 decided.
  `StrictThreeHourBucketer` (comparison operator at a threshold), `LatitudeTypoGreatCircle` (distance error),
  `LocalClockBucketer` (local-time arithmetic in place of instants), `FirstMatchEvaluator` (first matching row).
- Deviation in form. C02 and C04 are full copies of `GreatCircle` and `ExactlyOneEvaluator` with one change.
  C01 and C03 call the normal `StandardBucketer` and change one thing, because a full copy of the bucketer is
  about 90 counted lines and G3 left 147 for all of the planted work. C01 behaves as the normal code with `<=` in
  place of `<` at `comp_delay_min`. C03 behaves as the normal code with the minutes taken between
  `toLocalDateTime()` values.
- C04 is listed as equivalent in the register, with its reason. The shipped pack has no gap and no overlap, so
  the first matching row is the only one, and the bug engine uses the shipped pack only. Spec section 6 allows
  EQUIVALENT set by hand only when the change cannot alter any outcome. P3 found no outcome it changed.
- No prediction was written by the author. `planted/PREDICTIONS.csv` is for the checks owner.

### P3. A liveness check of each bug, run by the author (2026-11-22)

A helper in `C:\scratch\eu261-planted-harness` (outside the repo, not committed) compiled the `model`, `io`,
`rules`, `engine` and `planted` packages of the copy with `javac --release 21`, built the normal engine with
`EngineFactory.standard` and one engine per bug, ran `TableAudit` on each patched pack, and compared `decide`
over 200,000 random flights with seed 20261122. The flights use the shipped airports, random UTC offsets, delays
and re-routing gaps drawn often at the threshold edges, distances injected near 1,500 and 3,500 km, and one later
time in four written one hour later at the same instant, as after a clock change. It reads none of the checks
and is not a check of this repo. It says nothing about which frozen check catches which bug.

Printed by that run:

- Audit: D11 overlaps 12, D12 gaps 12, every other patched pack gaps 0 and overlaps 0.
- Answer changed (in scope, amount, care or refund) in this many of the 200,000 flights: D01 225, D02 2266,
  D03 5945, D04 58192, D05 1942, D06 1561, D07 718, D08 6217, D09 18768, D10 2716, D13 3393, D14 23888,
  D15 22735, D16 22440, D17 20179, C01 1092, C02 872, C03 10932.
- Trail changed with the answer the same: D18 11861 (the cited article only), and also D02 800, D08 2227,
  C02 330.
- Bug engine threw where the normal engine did not: D11 5596 (overlap), D12 3420 (gap).
- No change at all: C04.
- A first run had every pair of times at one airport written at the same offset. In it C03 changed nothing,
  because every delay the bucketer measures is between two times at the same airport. Local-time arithmetic is
  wrong only when those two times carry different offsets. The run above adds that case.

### P4. Other changes in this step (2026-11-22)

- `DataPaths`: `PLANTED_REGISTER` added to `all()`, as its comment asked the planted-bug team, and the comment
  reworded. `FixturePathCaseTest` now walks it.
- `README.md`: the numbers block refreshed from `counts` by script (M8.4, steps 2 and 3). The status line under
  "How the tests were tested" now says the bugs are written and round 1 has not been run.
- `java src\main\java\rights\Main.java counts` after this step: 3932 Java lines in 85 files (cap 4000), longest
  line 120, largest class 160 lines. 68 lines are left for `PlantedBug`, `PlantedCatalogue`, `Scoreboard`, the
  `scoreboard` command, `PlantedSection` and the one test per bug. G3 names the tests that may give lines back.
  Not decided here.
- `.\mvnw.cmd -B verify`: 220 tests, 0 failures, 0 errors, 1 skipped, exit 0. The author read only its summary
  lines. Git Bash: the greps of criteria 17, 18, 22 and 24 printed nothing, and
  `git diff --quiet checks-frozen -- src/main/java/rights/checks cases` exited 0.
- Not done in this step: `planted/PREDICTIONS.csv`, the tag `planted-registered`, `PlantedBug`,
  `PlantedCatalogue`, `Scoreboard`, the `scoreboard` command and round 1.
- Scratch folders left on this machine: `C:\scratch\eu261-planted-author`, `C:\scratch\eu261-planted-harness`.

### P5. Predictions, the scoreboard, and the lines given back for it (2026-11-22)

This step was done by the testing team lead of the build, acting as the checks owner. It is not the agent that
wrote the planted bugs.

- Predictions. `planted/PREDICTIONS.csv` (columns `id,predicted,why`) was written from a reading of the frozen
  checks and of `planted/REGISTER.csv`, before any bug engine had been run against a check. It was committed on
  its own, as `a2d48ca`, before the scoreboard code existed in the repo. That commit changes one CSV file that no
  code read at that commit, so `mvnw verify` was not run for it. Three bugs are predicted not to be caught: D18
  (no check compares the article in the trail), C02 (the boundary checks inject their distances) and C04
  (registered equivalent).
- C04 is accepted as equivalent. With the shipped pack every set of buckets matches exactly one row, which the
  table checks show, so the first matching row is the only one. The table audit is what guards an
  exactly-one evaluator against row order. No change to the register.
- Scoreboard. `PlantedCatalogue.all(root)` reads the register, the data rows and the predictions. A data bug is
  the shipped pack through `RulePack.withPatch` with the normal parts; a code bug swaps one part of the normal
  engine (`C01` and `C03` the bucketer, `C02` the distance, `C04` the evaluator). `Scoreboard.run` runs every
  check of the catalogue through `CheckRunner` against each bug engine and applies the scoring rule of spec
  section 6: CAUGHT when a check returns FAIL; when none does, EQUIVALENT if the register gives a reason, else
  DID_NOT_RUN if a check returned ERROR, else SURVIVED. A register reason never hides a FAIL. `scoreboard`
  prints the round; `scoreboard --round N --frozen-at <hash> --write <file>`, flags in that order, also writes it
  as UTF-8. Bug lines are `id | status | killing checks | predicted`, survivors first, with every killing check.
- Deviation in form. `PlantedBug` is a record nested in `PlantedCatalogue`, as `ScoreRow` is in `Scoreboard`, and
  it has two parts beyond the spec's five: `equivalentReason` and `predicted`. `Scoreboard.run(checks, bugs)`
  needs both and has no other way to get them. Nesting saves the lines of a separate file.
- `PlantedSection` now reads `evidence/round1.txt` and `evidence/round2.txt`: one totals line per round ("not
  run" when the file is absent), then the bug lines of the latest round as the file has them. The demo, the HTML
  page and `ScoreboardTest` read it. `scoreboard` is added to `AsciiOutputTest`.
- Lines. After the scoreboard, the command, `PlantedSection` and the test, `counts` printed 4149, over the cap of
  4,000. The give-back list of G3 was applied in its order and all of it was needed:
  1. `ThresholdsTest`: the three accessor tests are removed and its test of a broken thresholds file stays.
     Still tested: `minutes`, `days` and `km` are how the bucketer reads every threshold, and the 34 boundary
     checks cross each one; `names`, `source` and `comparison` are read by `StructureTest` and
     `CheckCatalogueTest`. No longer tested: the messages for an unknown threshold name and for a threshold
     asked for in the wrong unit.
  2. `RealPackTest` is removed. Still tested: the folder and `PACK.md` spellings (`FixturePathCaseTest`), the five
     file names (`RulePack.load` opens each by its fixed name), a care, refund or scope value outside its list
     (refused by the loader, M3.2), and the amount being one of the seven (`PR-05`, on 2,000 drawn cases). No
     longer tested: that the folder holds no other file, and that every one of the seven amounts appears in the
     compensation table.
  3. `CaseFileTest`: its test that a timestamp without an offset is refused stays. Removed: the field by field
     round trip, the bad enum value, the row whose cells do not fit its event, and `matches` ignoring distance and
     trail. Still tested: the 70 real rows load and decide as written (`CasePackTest`, the `WC-` checks), quoted
     fields with commas (`CsvTest`), and `matches` with a real distance and trail (`MainCasesTest`, all cases
     match). No longer tested: the refusal messages for a bad enum value and for a row whose cells do not fit
     its event, and `matches` returning false for each outcome field on its own.
  Then the new code itself was made smaller (`PlantedBug` nested, the latest-round lookup inlined, one helper
  folded), which took the figure to 3999 with `ScoreboardTest` in place. G3 lets no other test be removed.
- Round 2 stays cut. G2 cut 4 cut it at the size checkpoint and the step that started this work asked for it.
  With every line G3 allows given back, one line is left under the cap. A test for a survivor is a new check in
  the catalogue, which is Java, and the smallest pair sketched for the expected survivors (an article check for
  D18 and a both-ways distance property for C02) would take about 15 lines. It was not written. So no test for a survivor is added, round
  2 is not run, and the README lists every survivor of round 1 as a bug these checks cannot catch.
- Not run until the tag: the scoreboard against any bug engine. `mvnw verify` runs `AsciiOutputTest`, which runs
  the scoreboard command and checks that its output is ASCII; that output is captured by the test and was not
  read. `ScoreboardTest` compares against the latest evidence file, so it joins in the commit that adds
  `evidence/round1.txt`.

### P6. Round 1 (2026-11-22)

- Tag `planted-registered` is on `d35669e`, the commit that adds the scoreboard. The predictions are in
  `a2d48ca`, before it. `git merge-base --is-ancestor checks-frozen planted-registered` exited 0.
- Command, run once from the repo root in Git Bash at `d35669e` with a clean tree:
  `java src/main/java/rights/Main.java scoreboard --round 1 --frozen-at a0c99d3dbdd8c9f0d76d1bf62571660243d8d3bc --write evidence/round1.txt`.
  The hash is `git rev-parse checks-frozen`. Exit 0, about 8 seconds. Java wrote the file as UTF-8; it is ASCII.
- `.\mvnw.cmd -B verify` with the file in place and nothing else changed: 211 tests, 0 failures, 0 errors, 1
  skipped, exit 0. The file was then committed alone and unchanged as the commit tagged `round1`
  (`sha256sum` of the file before the commit: `073f54c52a769a4bbc2582291f1ca5d95e29a2bd3fc8f1b9c3f023aa97e3e08f`). In Git Bash,
  `git diff --quiet checks-frozen round1 -- src/main/java/rights/checks cases` exited 0.
- Totals line of the file: `planted 22, caught 19, survived 2, did not run 0, equivalent 1`.
- Survived: D18 (wrong article in the trail of row CP03) and C02 (latitude slip in the distance formula).
  Equivalent: C04, by the register. Caught: the other 19. No bug was DID_NOT_RUN: D11 and D12 make the engine
  throw on some flights, but the table check `TB-compensation` returns FAIL for both, and a FAIL decides.
- Predictions against the file, compared by a short script in `C:\scratch\eu261-testlead` (outside the repo):
  all 22 held. For each caught bug the predicted check is among its killing checks; D18 and C02 were predicted
  to survive and did; C04 was predicted equivalent. Most bugs were also caught by checks not predicted, mostly
  worked cases; the file lists every killing check.
- What round 1 says about the checks. They compare answers only (in scope, amount, care, refund), so a fault
  that changes only the explain trail passes them all. And every boundary check injects its distance, so the
  only checks that run the distance formula are the worked cases and the time checks, on their own routes.
- Round 2 is not done (P5): no check is added for D18 or C02. Both are listed in the README as bugs these checks
  cannot catch, with C04 and the reason for it.
- Added after the tag, in the next commit: `ScoreboardTest` (one dynamic test per bug, the status now against
  the status in the latest evidence file), `ROUND1` in `DataPaths.all()`, the README status and limits, and the
  numbers block refreshed by the M8.4 steps. `counts` after it: 3999 Java lines in 87 files, cap 4000.
- Fault tried by hand on `ScoreboardTest`: with the D18 status in a copy of the evidence file changed from
  SURVIVED to CAUGHT, `.\mvnw.cmd -B -Dtest=ScoreboardTest test` exited 1 with 22 run and 1 failure, naming D18.
  The file was restored with `git checkout`. `git show round1:evidence/round1.txt | sha256sum` gives the same
  value as before the commit. On this machine `core.autocrlf` is true, so the restored working copy has CRLF
  line ends; git stores LF.

## Review findings 2026-11-22

Three review passes (code and security, honesty, adversarial) reported 29 findings on the repo at `bd6357c`. They
were fixed by the senior engineer step of the build, in commit `90494b3`, which also added this entry. Each finding is listed below
with what was done. R1 to R12 are code and security, R13 to R25 honesty, R26 to R29 adversarial. "Fixed" means
changed and, for a behaviour bug, a regression test added that fails on the old code.

### The line cap, and where the lines came from

The repo stood at 3999 Java lines, one under the cap of 4,000. The cap is not raised (G3). The fixes and their
tests needed far more lines than that, so lines were freed first, in this order, without dropping any
assertion that can fail:

- Code made shorter with the same behaviour: `EngineFactory.forPack` inlined (R7), `LineCounter.Totals.perFile`
  dropped (R7) and `javaFiles` written as one stream, `RulePack.FILES` shared by the loader, the report page and
  the audit test (R8), `AuditCommand.shown`, `TableSchemas.names`, `Csv.rows` and the row filter of
  `TableAudit.audit` written shorter, and `Main.run` rewritten as a switch (R9).
- Test classes folded together, every test kept: `MainAuditTest` and `MainCasesTest` into `MainUsageTest` (four
  bad-usage calls of `MainCasesTest` joined the bad-usage list there, which now also checks the usage line for
  each), and `CaseFileTest` into `CsvTest` (its timestamp guard of G3 kept as
  `aCaseTimestampWithoutAnOffsetOrWithABadDateIsRefused`).
- One test removed: `MainUsageTest.countsAndSamplePrintTheirBlocksAndExitZero`. It compared the output of
  `counts` and `sample` with `Counts.block()` and `SampleOutput.block()`, the very methods those commands print
  (R10). Its exit code half moved to `AsciiOutputTest`, which now asserts exit 0 for demo, sample, counts and
  scoreboard. `ReadmeDriftTest` still compares both blocks with the README.
- After every fix and test, `java src/main/java/rights/Main.java counts` printed 3999 Java lines in 84 files (cap
  4000), longest line 120, largest class 158 lines (`RulePack.java`). In Git Bash, `./mvnw -B verify`: 237
  tests, 0 failures, 0 errors, 1 skipped, BUILD SUCCESS.
- Round 1 is unchanged by the fixes. The `scoreboard` command, run after them, printed the same totals line and
  the same 22 bug lines, killing checks included, as `evidence/round1.txt` (compared with `diff`, line ends
  ignored). `git diff --quiet checks-frozen -- src/main/java/rights/checks cases` exits 0: no check changed.

### Code and security

- R1 (major), `scoreboard --write` overwrote any file, wrote `--round` and `--frozen-at` unchecked, and
  `PlantedSection` read the totals from a fixed line. Fixed. The round must be a number with at most one
  lowercase letter after it and the hash 7 to 40 lowercase hex digits, or the call is bad usage (exit 2). A file
  that exists already is refused before anything runs (exit 1, saying so), and the write itself uses
  `CREATE_NEW`. `PlantedSection` takes the first line that starts with `planted ` and shows `unreadable` when
  there is none. Tests: the bad-usage list of `MainUsageTest` (a round holding a newline and a forged bug line,
  a hash that is not hex), `MainUsageTest.theScoreboardRefusesAnEvidenceFileThatExistsBeforeItRunsAnything`, and
  `HtmlReportTest.aRoundFileWithNoTotalsLineIsShownAsUnreadable`. Probe after the fix:
  `scoreboard --round 1 --frozen-at a0c99d3 --write evidence/round1.txt` printed that the file exists, exit 1,
  and `git status` showed the file unchanged.
- R2 (major), durations cut to whole minutes, so a time a few seconds over an "at most" limit counted as inside
  it. Fixed. `StandardBucketer.minutes` refuses a gap that is not a whole number of minutes with an
  `IllegalArgumentException` naming both times, and `CsvRow.timestamp` refuses a time with seconds, as
  `docs/CASE_FORMAT.md` says. Tests: `StandardBucketerTest` (a gap of 2h00m30s is refused) and `CsvTest` (a case
  row with seconds is refused). The planted classes C01 and C03 call the normal bucketer, so they get the same
  guard; no check uses seconds.
- R3 (minor), a register reason hid an ERROR. Fixed: ERROR is tested before the reason, so the order is CAUGHT,
  DID_NOT_RUN, then EQUIVALENT or SURVIVED, as spec section 6 reads. Test:
  `CheckRunnerTest.aPlantedBugWithARegisterReasonAndAnErrorDidNotRun`. C04 had no ERROR, so round 1 is unchanged.
- R4 (minor), one bad bug stops the whole scoreboard. Partly fixed. A register id with no prediction now stops
  with the message `no prediction for bug <id>` (`Objects.requireNonNull`, so a NullPointerException with that
  message, not the IllegalStateException the finding named; one line instead of three). Declined, for the line
  cap: catching a bug that cannot be built and scoring it DID_NOT_RUN. Such a bug stops the run loudly with its
  message and exit 1, which is found when the register is written. Declined: catching StackOverflowError in
  `CheckRunner`, because `rights.checks` stays frozen until round 2.
- R5 (minor), NaN and Infinity were read as numbers, so a NaN latitude passed the range check and a NaN
  distance gave band LONG. Fixed in `CsvRow.decimal`, which now refuses a value that is not finite. That covers
  the airport file and `distance_km_override`. Test: `CsvTest` (a case row with a NaN override is refused). No
  separate airport test was added for the line cap; the airport loader reads its coordinates through the same
  method.
- R6 (minor), a path the system cannot hold crashed `audit --pack` with a stack trace, and `scoreboard --write`
  exited 1. Fixed: `InvalidPathException` is bad usage in both, exit 2 with the usage line. Test: the bad-usage
  list of `MainUsageTest`, with a NUL character in the path, which no system accepts. Probe:
  `audit --pack 'a<b'` printed the usage line, exit 2.
- R7 (minor), dead code. `EngineFactory.forPack` is inlined into `standard` and `LineCounter.Totals.perFile` is
  gone. `PlantedBug.kind`, `description` and `authoring` stay, because spec section 6 names them. The rule of
  spec section 8 that same-folder rows are scored apart is not implemented: every row of `planted/REGISTER.csv`
  is `separate-copy`, so there is nothing to score apart. Printing `authoring` in each bug line was declined: it
  would change the line format of the evidence files after round 1.
- R8 (minor), the same logic written twice. The five pack file names are now `RulePack.FILES`, built from
  `Thresholds.FILE` and the table schemas, and used by the loader, `HtmlReport`, `HtmlReportTest` and
  `MainUsageTest`. Declined until the checks next change (round 2): `Flights.compare` and `Flights.answer`
  restate `CaseRow.matches` and `CasesCommand.answer`, but they are in the frozen `rights.checks`.
  `CasesCommand.answer` is already the one formatter outside that package.
- R9 (minor), code too dense to walk through. `Main.run` is a switch with one argument check per case, with
  `check` and `usage` as small helpers. `PlantedSection.lines` uses a plain if. `StandardBucketer` names every
  column and value as `TableSchemas.X` instead of a static wildcard import. The two new conditions that mix
  `||` and `&&` have brackets.
- R10 (minor), checks and tests that cannot fail. PR-07 and PR-08 are kept, because the spec names them, and
  the README says no planted bug can fail them (the cheat sheet is not written yet; its team should say the
  same). `AsciiOutputTest` asserts exit 0. The tautological test of `MainUsageTest` is removed (see above). The
  README says C04 is equivalent by construction against the shipped pack.
- R11 (minor), `ConsoleReport.demo` prints the engine it is given while the page shows the shipped engine. A doc
  comment on `demo` now says so. The page was not changed.
- R12 (minor), an early arrival printed as `arrival +-1h-30`. Fixed: the sign and the size are written apart.
  `SampleOutput.keyFact` is now package-private so it can be tested. Test:
  `HtmlReportTest.anEarlyArrivalIsShownWithOneMinusSign`. No shipped case arrives early, so the sample block did
  not change.

### Honesty

- R13 (major), the README made the case pack look more separate than it was. The Limits bullet is replaced by
  the reviewer's wording: the cases were written before any rule file or engine code existed, by an agent that
  had first read the build spec, and the engine was written from the same spec.
- R14 (major), the planted-bug separation was in plan tense and left out the leak of P1. Rewritten in the past
  tense with the spec's wording and the caveat that the copy held `DECISIONS.md` and the README, and that the
  author read part of `DECISIONS.md`.
- R15 (major), the README did not say the `checks-frozen` tag was moved. Added, with both hashes. Checked here:
  `git diff --stat 9e420a7 a0c99d3 -- src/main/java/rights/checks cases` printed one file,
  `cases/CASES_NOTES.md`, 7 insertions.
- R16 (major), "The Java code holds no limit and no amount" was false for `rights.checks`. Changed to the engine
  and rules code, with the checks holding their expected values (M6.2). Checked here: a grep of the `engine`,
  `rules`, `model` and `io` packages for the rule figures found only article numbers in comments and the
  coordinate range in `AirportTable`. The new order rule in `Thresholds` names thresholds and holds no value.
- R17 (major), every commit carries Alex's git name and email. Not changed here: rewriting history would change
  every hash, including the `checks-frozen` hash written in `evidence/round1.txt`, and break the tag order. The
  README Role section now says commits are recorded under the machine owner's git identity and that the
  Co-Authored-By line names the AI model. The commit for these fixes uses the same repo settings; no git config
  was changed. Left for Alex to decide before any push. A later build can set a repo-local agent identity before
  its first commit.
- R18 (minor), "Each prediction held" with no qualifier. Replaced: the predictions were written by the checks
  owner after reading the frozen checks and the bug descriptions, so they test that reading. "All 22 held" was
  checked here by a short script over `evidence/round1.txt`: 22 of 22.
- R19 (minor), "Every check compares in scope, amount, care and refund" was wrong for the table checks. Fixed.
- R20 (minor), the README did not say tests were removed to stay under the cap. A Limits line now names them
  and points to G2 and P5, and to this entry for the review merges.
- R21 (minor), "Measured times: not run yet" was inaccurate. Changed to say `evidence/timings.txt` is not
  written yet and the timed runs of the CI rehearsal are still to do. No figure added.
- R22 (minor), I5 was not in the Limits. Added: airports in Norway, Iceland and Switzerland are treated like EU
  airports on general knowledge, and four worked cases depend on it (`cases/CASES_NOTES.md`, answer 5).
- R23 (minor), W1 described the content of the amending regulation. W1 and its heading are cut down to the
  status of the check.
- R24 (minor), `PACK.md` said the tables never use raw numbers, but `compensation.csv` holds the amounts.
  Reworded as the finding gave, without "never".
- R25 (minor), the cheat sheet does not exist, so criteria 19, 23 and 24 cannot pass. Not done in this step: it
  belongs to the cheat-sheet team, written last from the finished code. Open. (Closed at DOC1; the cheat sheet is
  kept outside this repo since the publish-readiness pass.)

### Adversarial

- R26 (major), the overnight flag read the date at whatever offset the new departure was written with, so the
  same instant gave two care answers. Fixed in `StandardBucketer.laterLocalDate`: the new departure is read at
  the offset of the scheduled departure. I7 is updated with the known limit (a clock change between the two
  departures, within an hour of midnight), and the README Limits say the same. Test: `StandardBucketerTest`,
  with the two breaks of the finding in the same shape (a new departure written in UTC east of UTC gives Y, and
  west of UTC gives N). Declined: refusing in `CaseFile` an actual or re-routing time whose offset differs from
  the scheduled one by more than 60 minutes. With the engine fix the answer no longer depends on that offset,
  and a check between two times of one row cannot show that the scheduled time itself is at the airport's
  offset; it would cost about 6 lines the cap does not have. Declined: the two TIME checks and the seeded
  offset property, because `rights.checks` is frozen and round 2 is cut (G2 cut 4). They are the first items for
  a round 2.
- R27 (major), the same truncation as R2, with two breaks at the re-routing window and the reduction line. Fixed
  by R2. A row with seconds is now refused at load, and the engine refuses such a gap. Declined: boundary checks
  at the limit plus 30 seconds, for the same reason as the checks of R26.
- R28 (major), nothing kept the thresholds in order, so changing one care line broke another band while the
  audit passed. Fixed in `Thresholds.fromRows`: five pairs are checked (band SHORT below MEDIUM, the two
  compensation delay lines, the three care lines as two pairs, the two notice lines), each first value not
  above the second, with a message that names both and their values. Equal is allowed so that planted data bug
  D03 still loads. D01 to D08 all load: `ScoreboardTest` passes for all 22 bugs. Test:
  `ThresholdsTest.aLimitAboveTheNextStepOfItsScaleIsRefused`. Probe: a copy of the pack with
  `care_delay_short_min` set to 200 made `audit --pack` print the refusal, exit 1.
- R29 (minor), values that break `docs/CASE_FORMAT.md` still got an answer. Fixed in `CaseFile.checkShape`: a
  `distance_km_override` of 0 or less, the same airport at both ends, and an arrival not later than its
  departure (scheduled, actual and re-routing) are refused, and NaN is refused by R5. Tests: four rows in
  `CsvTest`, beside the NaN row. All 70 shipped cases still load.

## CI rehearsal log

Step 7 of section (d) of the plan: the workflow file checked against the spec, and a clean-clone build proved
on this machine. Written by the AI agent that ran the step.

### C1. The workflow file checked against the spec (2026-11-22)

`.github/workflows/ci.yml` was read line by line against spec section 3. Every item matches:

- One job, `build`, with the matrix `ubuntu-latest` and `windows-latest`.
- `actions/setup-java` with `distribution: temurin` and `java-version: '25'`. No other JDK leg.
- Steps in the spec's order: checkout, setup-java, `./mvnw -B verify`, `./demo.sh`, then one upload of
  `target/surefire-reports` and `report/` with `if: always()`.
- Both `run` steps set `shell: bash`.
- Actions pinned to major tags: `actions/checkout@v6`, `actions/setup-java@v5`, `actions/upload-artifact@v6`.
  That these tags exist rests on the listing recorded in B4, made earlier the same day. This step did not list
  them again, so that it used no network beyond Maven Central through the wrapper.
- Beyond the spec's list, as B4 records: `permissions: contents: read`, `fail-fast: false`, and an artifact
  name that carries the operating system.

No change was made to the file. The workflow has not been run, and nothing in this repo may say it has.

### C2. Clean-clone proof and timings (2026-11-22)

- Copy: `git clone C:\Users\Alex\Projects\eu261-rules-engine C:\scratch\eu261-devops-clone`, at `fb29024`.
  This machine has `core.autocrlf true`, so `git ls-files --eol` in the clone counted 101 files with CRLF in the
  working tree and 12 with LF, as `.gitattributes` asks.
- Git Bash in the clone: `bash ./mvnw -B verify` exited 0 (criterion 14), and `./demo.sh` exited 0 with no
  byte at or above 128 in its output.
- PowerShell in the clone: the cold-cache build with `C:\scratch\eu261-cold-repo` empty exited 0, the demo
  exited 0 three times, and `.\mvnw.cmd -B verify` was green five times in a row (criterion 16). Every
  Surefire summary showed 0 failures, 0 errors and 1 skipped.
- The measured times are in `evidence/timings.txt`, written with an editor as UTF-8, and quoted in the README
  under "How to run", rounded to one decimal place. The README's CI section says the workflow is not yet run
  and that the rehearsal does not cover the Ubuntu leg or Temurin 25.
- Nothing broke on the clean clone, so no code, test, script or build file was changed in this step.
- Added beyond the plan: one more timed build with `MAVEN_USER_HOME` set to an empty folder. The spec's
  cold-cache command still takes Maven itself from the wrapper folder under `~/.m2`. This run shows that the
  wrapper downloads Maven from nothing and passes its SHA-256 check. It is recorded apart in the evidence file.

### C3. Executable bits and line ends, checked with git (2026-11-22)

In the clone:

- `git ls-files -s mvnw demo.sh`: both mode 100755 (criterion 15).
- `git ls-files --eol mvnw`: `i/lf w/lf attr/text eol=lf` (criterion 15). `demo.sh` is the same. `demo.cmd`
  and `mvnw.cmd` are `i/lf w/crlf attr/text eol=crlf`.
- All 113 tracked files are `i/lf` in the index, and all 10 `.csv` files are LF in the working tree.
- `git status --short` after the builds and the demos printed nothing. `target/` and `report/` show only as
  ignored.

### C4. What the rehearsal does not show (2026-11-22)

- The Ubuntu leg. Every run was on Windows 11. Case-sensitive paths are covered here only by
  `FixturePathCaseTest`.
- Temurin 25. Every run used JDK 26.0.1, the only JDK on this machine.
- GitHub's runners. The workflow has not been run. CI stays out of "What this shows" until it has run green.

### C5. The commit of this step, rebuilt from a fresh clone, and the scratch folders (2026-11-22)

- The commit with C1 to C4, the README times and `evidence/timings.txt` is `6ede781`. Before it,
  `.\mvnw.cmd -B verify` was green in this repo.
- A second fresh clone at `6ede781`, in `C:\scratch\eu261-devops-clone2`: `bash ./mvnw -B verify` exited 0 in
  Git Bash, and `.\mvnw.cmd -B verify` (with `target\` deleted first) and `.\demo.cmd` exited 0 in PowerShell.
  The demo's last line was `report/index.html`. Both Surefire summaries showed 0 failures, 0 errors and 1
  skipped. These runs were not timed, and `evidence/timings.txt` is left as measured at `fb29024`.
- Deleted at the end of this step, all made by it: `C:\scratch\eu261-devops-clone`,
  `C:\scratch\eu261-devops-clone2`, `C:\scratch\eu261-cold-repo`, `C:\scratch\eu261-devops-cold2` and
  `C:\scratch\eu261-devops-mvnhome`. Kept: `C:\scratch\eu261-devops-logs`, the build and demo logs the figures
  were read from. Scratch folders of earlier steps were not touched.

## Docs log

Step 8 of section (d) of the plan: the README checked against the finished code and the cheat sheet written
last. Written by the AI agent that ran the step.

### DOC1. README first screen and the cheat sheet (2026-11-22)

- Read first: the plan (sections d and e), the spec (sections 12, 13 and 15), this file in full where it bears on
  the docs, the build plan (in the repo then, kept outside it since the publish-readiness pass) by its headings,
  `cases/CASES_NOTES.md`, the core walk classes and the checks. The working tree was clean at `f7fa84b`, so no
  half-finished work from an earlier run was found.
- Run at `f7fa84b` before any change: `./demo.sh`, and `counts`, `sample`, `audit`, `cases`, `scoreboard` and
  `check --case C001 --explain`, each exit 0. The `sample` output equals the README sample block. In Git Bash,
  `./mvnw -B verify`: 237 tests, 0 failures, 0 errors, 1 skipped, BUILD SUCCESS.
- README, kept to the outline of spec section 12. Changes: three short lines on the first screen (the problem,
  what it shows, the one demo command); the role line put on one line with its words unchanged; `scoreboard`
  and `audit --pack` added to the command table, as `Main` has them; the demo description names the round 1
  lines it prints; the sentence of spec section 12 item 9 now reads "These are 22 hand-planted bugs"; a pointer
  to the cheat sheet (removed again in the publish-readiness pass). No other figure was added. The step's brief
  asked for "what it proves"; the first screen says "What it shows", because spec section 15 does not allow
  "proves".
- The cheat sheet (in the repo then, kept outside it since the publish-readiness pass), to the outline of spec
  section 13, with a glossary, a table of numbers with the command for each, and a list of what the engine does
  not do, as the step's brief asked. Deviations:
  - Spec section 13 names a third story about a rule change with the what-if command. That command was cut at
    G2, so the story cannot be told as written. The third story is how the case pack was written and
    second-checked, and the restarts of the build, as the step's brief asked. Rule change is covered as a
    practice question and in drill 2.
  - The status statement is now in three of the four files criterion 23 names: `README.md`, the cheat sheet and
    `rules/eu261-2004/PACK.md`. The fourth, the what-if pack's `PACK.md`, was cut at G2.
  - The JUnit count is quoted in the cheat sheet with its command. It is not in the README (plan rule 20).
  - The drills say plainly that any drill adding Java passes the 4,000 line cap, and that drills 2 and 3 change
    the frozen checks, so they are to be done on a practice branch.
- The split of 66 and 4 in story 3 was worked out again for the cheat sheet, by a script outside the repo
  (`C:\scratch\eu261-docs\compare.py`) over `cases/cases.csv` and the unused answers file named in G3. It gave
  the same split and the same four case ids as G3. The cheat sheet labels it as a record and not as evidence.
- The cause of the stop that led to the restarts (a usage limit) is taken from the brief for this step. The
  repo records only the earlier starts of modules 2 and 4 and the gap in commit times.
- R25 of the review findings is closed: the cheat sheet exists, so criteria 19, 23 and 24 can be checked.

### SO1. The second opinion: where the answer files came from, and the result (2026-11-22, after acceptance)

- Written after the acceptance check of `ac8eead`, by the session that ran the build, not by a build step.
- G3 found answer files in `C:\scratch\eu261-second-opinion` and set them aside because nobody at that checkpoint
  could say who copied the source pages in or under what instructions the answers were written. That session did
  both. After the first run stopped on the EUR-Lex bot check, it copied the case author's saved source pages
  (Official Journal text, Sturgeon, Nelson) from `C:\scratch\eu261-case-author\sources` into the second-opinion
  folder, which is why `sha256sum` matched, and started a fresh agent at 10:09. That agent's instructions: follow
  `BRIEF.md`; use only the saved pages; no web access; do not open, list or search any other folder (no repo, not
  the case author's folder, nothing under the user folder, no private notes); work out distances with a script in its
  own `work` folder; record every open-point reading in `ANSWER_NOTES.md`. `BRIEF.md` says it is not shown the
  other answers and must not look for them. It had not read the build spec.
- Result, run again for this entry with a script outside the repo over `cases/cases.csv` and its `answers.csv`: 70
  rows each, the four outcome cells equal in 66, different in 4 (C036, C052, C055, C068). In each the pack says in
  scope and the second agent says out of scope. Its `ANSWER_NOTES.md` OP1 reads Iceland, Norway and Switzerland as
  not Member States, because the EEA Agreement and the EU-Swiss agreement are not among its sources, and lists the
  answers it would give under the other reading. Those equal the pack's four rows cell for cell.
- Decision: keep the pack's answers. The disagreement is recorded in `cases/CASES_NOTES.md` under Disagreements,
  and `README.md` and the cheat sheet (kept outside this repo since the publish-readiness pass) name the EEA and
  Swiss extension as the one scoping assumption. No case, rule row or Java line changed. G3's text is left as it
  was written, and this entry supersedes its "could not be confirmed" point.
- Limits: both agents worked from the same saved pages, so a fault in those copies would be shared. Neither is a
  lawyer.

## Publish-readiness pass (2026-11-26)

- Run by an AI agent that wrote no module of this repo. The pass builds nothing new: it takes out of the repo what
  points at the build's private notes, hardens the workflow file and settles the findings left open for it, with no
  behaviour change. Nothing was pushed, no remote was added, no tag was moved and no history was rewritten.
- Plan step and rule numbers such as "the plan, section (d) step 1", "Step 7 of section (d) of the plan", "plan
  rule 13" and "plan rule 20", and "the plan" or "the module plan", refer to the run plan and the module build
  plan, both kept outside this repo. The build spec, cited by section number throughout this file, is kept outside
  this repo too.
- Before any edit, at `1e2417b`: `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` with `MAVEN_OPTS` `-Xmx512m` gave BUILD
  SUCCESS, `Tests run: 237, Failures: 0, Errors: 0, Skipped: 1`; `java src\main\java\rights\Main.java counts` gave
  3999 Java lines in 84 files (cap 4000); `.\demo.cmd` exited 0 with 51 lines, and its output and
  `report/index.html` were saved outside the repo for the comparison at the end. The counts command is run
  directly, because `demo.cmd` passes `demo` before any argument it is given.

### PUB1. The build plan is kept outside the repo (2026-11-26)

- `docs/BUILD_PLAN.md`, the module plan the build manager wrote (G1), was copied to a private store outside this
  repo from the committed blob (`git show HEAD:docs/BUILD_PLAN.md` at `1e2417b`), with a header added above the
  copied text. `cmp` of the copied part against the blob found no difference. The file was then removed with
  `git rm`; `docs/` keeps `CASE_FORMAT.md`. The plan stays in the git history and in the local tags
  `checks-frozen`, `planted-registered` and `round1`; whether that history is rewritten before any push is for Alex
  to decide.
- Every reference to it was changed, 6 in this file and 1 in `docs/CASE_FORMAT.md`:
  1. G1, which says what the module plan is, and the G2 bullet on the note the plan got at the gate, now name the
     build plan, kept outside this repo.
  2. M2.1 (the listing of the case author's copy), M2.2 (what the case author had read), P1 (what the planted-bug
     author read before the copy) and DOC1 (what the docs step read) record what was in a folder or was read at
     the time. Each now says "the build plan (in the repo then, kept outside it since the publish-readiness pass)",
     so the separation records keep their meaning. Only those sentences were rewrapped.
  3. Section 6 of `docs/CASE_FORMAT.md` says the date window is fixed by the build plan, kept outside this repo.
     Only that sentence was rewrapped. No code reads the file; `CaseFile` and `CsvRow` cite it in comments.
- The README, the evidence files and the code never named the file. The other mentions of "the build plan" or
  "the plan" in this file name no path and are covered by the second bullet of this section.

### PUB2. The cheat sheet is kept outside the repo (2026-11-26)

- `CHEAT_SHEET.md`, the study notes the docs step wrote last (DOC1), was copied to the same private store from the
  committed blob (`git show HEAD:CHEAT_SHEET.md` at `1e2417b`), with a header added above the copied text. `cmp`
  of the copied part against the blob found no difference. The file was then removed with `git rm`. It is in no
  tag, because it was written after `round1`, and it stays in the git history.
- README "Licence and sources" lost its last line, which pointed readers at the cheat sheet. No other README line
  named it, and no test reads that section.
- In this file, each of the 8 places that named `CHEAT_SHEET.md` now says "the cheat sheet":
  1. G3, two items left to the cheat-sheet team. The second now adds that it was in the repo from DOC1 and is kept
     outside it since this pass.
  2. R25, the finding that the cheat sheet did not exist yet. It now adds, in brackets, that DOC1 closed it and
     that the cheat sheet is kept outside this repo since this pass.
  3. DOC1, four places: the README pointer (now marked as removed again in this pass), the bullet on how the
     cheat sheet was written (in the repo then, kept outside it since this pass), the status statement bullet and
     the closing line on R25.
  4. SO1, the files that name the EEA and Swiss extension. It now says the cheat sheet is kept outside this repo
     since this pass.
- Criterion 23 of the spec asks for the status statement in four files. DOC1 found it in three: `README.md`, the
  cheat sheet and `rules/eu261-2004/PACK.md`. Since this pass two of them are in the repo, and the cheat sheet
  keeps its copy outside it. Criterion 19, that the cheat sheet exists, is met outside the repo only.
- The `@Disabled` text that named the cheat sheet is PUB4. The other mentions of "the cheat sheet" in this file
  name no path: they record who was to write it, when it was written and what it says.

### PUB3. Wording that pointed at the private notes (2026-11-26)

- The publish wording check (the patterns typed on the command line only, never written into the repo) was run
  over every tracked file. Apart from the build plan (PUB1), the cheat sheet (PUB2) and the drill message (PUB4),
  it found three places, each changed here:
  1. R17 ended on a line for a private report to Alex and a note on two other projects of the same run. It now
     says the author field is left for Alex to decide before any push, and that a later build can set a
     repo-local agent identity before its first commit.
  2. DOC1 said a rule change is covered in the cheat sheet as a question of a kind the notes prepare for. It now
     says "a practice question".
  3. SO1 listed the folders the second agent was told not to open, and named the private notes store by its kind.
     It now says "no private notes". What the agent was told is otherwise as recorded.
- Every other match is an ordinary word in its context and is left as it is.
- A company-name check over every tracked file found no airline, claims company or other company name. The names
  that are the subject of the work stay: EUR-Lex, the Official Journal, the Sturgeon and Nelson rulings, and the
  OurAirports data file.
- Kept, with Alex to decide: the README role line and the lead-in above it that marks it a draft, and the "What
  this shows" list on the first screen.

### PUB4. The drill test message names no missing file (2026-11-26)

- The `@Disabled` text of `DeniedBoardingStubTest`, the one skipped test, named Alex and pointed readers at drill 1
  of the cheat sheet, which is not in the repo (PUB2). Only the string literal changed, to "A practice exercise
  left unimplemented on purpose.". It stays on line 14, so no counted line was added or removed. No other change:
  the Javadoc above it and the three cases in its comments are as they were.
- M6.7 says the test has the exact `@Disabled` text of spec section 11. That was true when it was written and is
  left as recorded; since this pass the text is the one above. The README Limits line ("left to be written by
  hand") still holds.
- `java src\main\java\rights\Main.java counts` after the edit printed the same bytes as before the pass (`fc /b`):
  3999 Java lines in 84 files, longest line 120 characters, largest class 158 lines, so the README numbers block
  and its drift test still hold. Free memory was read before the run.

### PUB5. Workflow actions pinned to commit ids (2026-11-26)

- `.github/workflows/ci.yml` now names each action by the full 40-character commit id of the newest release tag
  in the major version it used before, with that tag in a comment:
  - `actions/checkout@d23441a48e516b6c34aea4fa41551a30e30af803 # v6.1.0`
  - `actions/setup-java@b6effb05e454b25005698d916606bdc6ffcbf961 # v5.7.0`
  - `actions/upload-artifact@b7c566a772e6b6bfb58ed0dc250532a479d7789f # v6.0.0`
- The ids come from `git ls-remote https://github.com/actions/<name> "refs/tags/v*"`, run at 16:30 and again at
  19:11 on 2026-11-26 with the same output. That is a read-only listing of public tags; no account or token was
  used. Sorted by version, v6.1.0, v5.7.0 and v6.0.0 are the newest full tags of those majors. None of the three
  is an annotated tag (the listing has no `^{}` line for them), so the id listed is the commit the tag names. The
  moving major tags (`v6` of checkout, `v5` of setup-java, `v6` of upload-artifact) pointed at the same three
  commits that day. They can move later; the pinned ids do not.
- The checkout step sets `persist-credentials: false`, so the job token is not left in the clone's git config.
  No step pushes.
- The `build` job sets `timeout-minutes: 30`. GitHub's default is 360 minutes, and every timed build in
  `evidence/timings.txt` took under a minute, so a hung step stops after half an hour.
- `permissions: contents: read` was already at the top of the file (B4). The upload step needs no more.
- The runner labels, the matrix, the steps and their order are unchanged. B4 and C1 record the major tags, as
  they were then, and are left as recorded.
- This settles B4, which listed newer major tags (checkout v7, setup-java v6, upload-artifact v7) and pinned
  nothing. The newer majors are still not chosen, for B4's reason: their inputs were not read at source. Moving
  to them is left to whoever first runs the workflow.
- The workflow has still not run, and nothing in this repo may say it has. README "CI" still says "not yet run".

### PUB6. The demo timed again (2026-11-26)

- The demo was timed again in a fresh clone at `a9f2453`, with free memory read before each run: the first run,
  then the median of the next three, beside a one-line Java baseline timed three times. The figures, the
  commands and the machine's state are in the new file `evidence/timings-2026-11-26.txt`. `evidence/timings.txt`
  is unchanged.
- First run 10.3 s, then a median of 11.3 s over the next three. The baseline's median was 0.9 s. Every run
  exited 0 and printed the same 51 lines as the demo before this pass.
- The machine was not idle: other programs were open, and the processor load read just after the runs was 18
  percent. So this is not the idle-machine figure that was wanted, and the runs do not show how much of the gap
  to the 6.8 to 7.2 s of 2026-11-22 comes from that load.
- The median is outside 6.8 to 7.2 s, so README "How to run" now gives both: the 2026-11-22 figures as before,
  and one added sentence with the 2026-11-26 figures, the open programs and the new file. No test reads that
  list.
- Not done: a re-time on an idle machine. No program was closed for these runs.

### PUB7. Checks after the pass (2026-11-26)

- At `92c13f7`, with free memory read before each run. The build waited two minutes, because the first reading
  was 1438 MB, under the floor of 1,536 MB; every run started at or above it.
  - `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` with `MAVEN_OPTS` `-Xmx512m`: BUILD SUCCESS, `Tests run: 237,
    Failures: 0, Errors: 0, Skipped: 1`, the same as before the pass. `StructureTest` and `ReadmeDriftTest`
    passed.
  - `java src\main\java\rights\Main.java counts`: the same bytes as before the pass (`fc /b`), so still 3999 Java
    lines in 84 files.
  - `.\demo.cmd`: exit 0 with 51 lines. Its output and `report/index.html` are the same bytes as before the pass
    (`fc /b`).
- After the runs `git status --short` printed nothing (`report/` and `target/` are ignored), `git remote -v`
  printed nothing, and the four local tags point where they did before the pass.
- No tracked file has a byte at or above 128, so none has an en or em dash. The publish wording check, run again
  over every tracked file, finds only ordinary words in their context, as PUB3 says, and the file names that PUB1
  and PUB2 record.
- The commit that adds this entry changes `DECISIONS.md` only.
- Left for Alex, as before: the README role line and the lead-in that marks it a draft, the "What this shows"
  list, the author field (R17), when the workflow first runs, and a re-time of the demo on an idle machine
  (PUB6). Also whether the history is rewritten before any push: the build plan is still in it and in the tags
  `checks-frozen`, `planted-registered` and `round1`, and the cheat sheet, the old drill message and the wording
  PUB3 changed are still in the history.

### PUB8. Review fix to PUB3 and PUB7 (2026-11-26)

- A review of this pass found that PUB3 quoted what the publish wording check matched, while its first bullet says
  the patterns were never written into the repo. Since `e17a99f`, PUB3 says only that every other match is an
  ordinary word in its context and is left as it is, and PUB7 refers to PUB3 the same way. Only `DECISIONS.md`
  changed. The earlier PUB3 text stays in the git history, from `afe42e2` to `c29e3c0`.
- At `c29e3c0` and again at `e17a99f`, with free memory read before each run:
  - `.\mvnw.cmd -B "-DargLine=-Xmx512m" verify` with `MAVEN_OPTS` `-Xmx512m`: BUILD SUCCESS, `Tests run: 237,
    Failures: 0, Errors: 0, Skipped: 1`. `StructureTest` and `ReadmeDriftTest` passed.
  - `java src\main\java\rights\Main.java counts`: the same bytes at both commits (`cmp`), 3999 Java lines in 84
    files.
  - `.\demo.cmd`: exit 0 with 51 lines. Its output and `report/index.html` are the same bytes at both commits
    (`cmp`).
- After the runs the tree was clean, `git remote -v` printed nothing, and the four local tags point where they did
  before the pass.

### Published (2026-11-30)

- Alex decided on 2026-11-30 to publish the repo now and to learn it later. The README role line is confirmed as
  written and its draft lead-in is removed. History, tags, branches and the author email are left as they are;
  only `main` is pushed, to github.com/aleks-drozy, as a private copy first.
- The workflow's first run on GitHub Actions passed on both legs, Ubuntu and Windows, and the repo was then made
  public. The README line that said the workflow had not run now says so.
