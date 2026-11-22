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

The module plan is `docs/BUILD_PLAN.md`: eight modules, M1 to M8, each mapped to the acceptance criteria it
must meet. Planted bugs, the review passes, the CI rehearsal and the cheat sheet are left to their own teams.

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
  `docs/BUILD_PLAN.md`, `docs/CASE_FORMAT.md`, `tools/JavaCheck.java`. No `src`, no `.git`, no `rules`, no
  `cases`.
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
  reading of the rules: limits, amounts, the table rules and the interpretation list), `docs/BUILD_PLAN.md`,
  `docs/CASE_FORMAT.md`, this file, `airports/airports.csv`, the loader classes in `src/main/java/rights/io`
  with the model records, and the brief and draft test left in `C:\scratch\eu261-m2-handoff` by the earlier
  start. The code holds no rule content. The spec does.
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
