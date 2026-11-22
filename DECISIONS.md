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
