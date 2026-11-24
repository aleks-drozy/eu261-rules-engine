# Cheat sheet: EU261 Rules Engine

For Alex, to read before you talk about this project. It was written last, from the finished code, by the AI
agent that wrote the docs. Every number in it comes from a command you can run yourself (section 7). Run the
command before you quote the number, because a later change to the code can move it.

How to read it: sections 1 to 3 first. Section 4 is the "core walk", the three classes you must be able to
explain line by line. For everything else, knowing what it is for is enough.

## 1. What it does

In one sentence: it turns the EU rules on flight delays and cancellations into tables of data that a Java
program reads, so the same facts always get the same answer, with the article of the law behind it.

In five sentences:

1. You give it the facts of one flight: where it flew from and to, when it was meant to leave and arrive, and
   when it really did, or that it was cancelled and how much notice was given.
2. It works out the distance, sorts each fact into a named group (for example "arrival delay under 3 hours"),
   and looks up four small tables: is the flight covered, how much compensation, what care, and is there a
   right to a refund.
3. Every answer comes with an explain trail: the table row that decided each part, with the article of the law
   or the court ruling paragraph it rests on.
4. 123 checks test it in five ways. One of the five, the table check, tries every combination of inputs to
   show that no table has a hole or two rows that clash.
5. Then the tests themselves were tested: 22 bugs were planted on purpose, and a scoreboard shows which ones
   the checks caught and which got through.

It is not a claims tool and not legal advice. It helps a support team answer the same way every time. It does
not decide whether anyone gets paid.

## 2. How it works, step by step

Follow one flight, case C001: Dublin to Madrid, arriving 3 hours 10 minutes late. To see every step printed,
run `java src/main/java/rights/Main.java check --case C001 --explain` from the repo root.

1. **Facts in.** A flight is a `CaseFacts` record: DELAY or CANCELLATION, the two airport codes, whether the
   airline is licensed in the EU, the scheduled and actual times (each with its UTC offset, such as `+01:00`),
   the days of notice for a cancellation, the times of the replacement flight if there was one, and an
   "extraordinary circumstances" flag that a person sets.
2. **Distance.** `GreatCircle` works out the shortest distance over the Earth between the two airports, from
   their latitude and longitude in `airports/airports.csv`. For C001 it prints 1452.5 km. A check can skip this
   and give a distance directly (an injected distance).
3. **Buckets.** `StandardBucketer` turns numbers into words. 1452.5 km is 1500 or less, so the band is SHORT.
   The arrival was 190 minutes late: at least 180 and under 240, so the delay bucket is `3H_TO_LT_4H`. Every
   limit (1500, 180, 240 and the rest) is read by name from `rules/eu261-2004/thresholds.csv`. No limit is
   written in the engine code.
4. **Four tables.** `Engine.decide` asks the scope table first. Dublin is in the EU, so row SC1 says "covered"
   (Art 3(1)(a)). Then it asks compensation (row CP03: SHORT, 3 hours or more, EUR 250), care (row CA04: meals
   and calls) and refund (row RF1: no refund, the delay at departure was under 5 hours). Had the scope row said
   "not covered", it would stop there with nothing owed.
5. **Exactly one row.** For each table, `ExactlyOneEvaluator` looks at every row. No match throws
   `RuleGapException`. Two matches throw `RuleOverlapException`. A hole or a clash stops the run loudly
   instead of giving a quiet wrong answer.
6. **Answer out.** The result is an `Outcome` record: covered yes, EUR 250, MEALS_AND_CALLS, refund NONE, the
   distance, and the trail of the four rows that fired, each with its article and a note in plain words.

Around this core sit the checks (`rights.checks`), the table check (`TableAudit`), the planted bugs
(`rights.planted`) and the reports and commands (`rights.report`, `rights.Main`).

## 3. Glossary

### The law

- **EU261**: short name for Regulation (EC) No 261/2004, the EU law on passenger rights when a flight is
  delayed or cancelled, or a passenger is refused boarding.
- **Article (Art)**: a numbered section of a law. "Art 7(1)(a)" means Article 7, paragraph 1, point a.
- **Official Journal**: where the EU publishes its laws. The rule pack is written from the 2004 Official
  Journal text only, not from any later combined ("consolidated") version.
- **EUR-Lex**: the EU's public website for laws and court rulings. A **CELEX number** is its id for one
  document. An **ELI** (European Legislation Identifier) is a permanent web address for a law.
- **Sturgeon and Nelson**: two rulings of the Court of Justice of the EU (2009 and 2012). The 2004 text pays
  compensation for cancellations, not for delays. These rulings said an arrival 3 hours or more late is paid
  like a cancellation. That is where the 3 hour rule comes from.
- **Compensation**: a fixed sum of EUR 250, 400 or 600 by distance, sometimes halved to 125, 200 or 300.
- **Care**: what the airline must give while you wait: meals and refreshments, two calls or messages, and a
  hotel with transport when the new departure is on a later day.
- **Refund**: the ticket price back. Owed after a delay of 5 hours or more at departure. After a cancellation
  the passenger chooses a refund or a replacement flight.
- **Re-routing**: putting the passenger on another flight to the same place.
- **Notice**: how many days before the flight the passenger was told it was cancelled.
- **Extraordinary circumstances**: events the airline could not control. They remove compensation but not care
  or a refund. Here a person decides it and sets a flag. The engine does not judge it.
- **Scope**: whether the law covers the flight at all.
- **Zone (`EU_EEA_CH`)**: the engine's word for airports in the EU, the EEA (the EU plus Norway, Iceland and
  Liechtenstein) and Switzerland. Everything else is `OTHER`.
- **Carrier**: the airline flying the plane. An "EU carrier" is one licensed in the EU.
- **Band**: SHORT is 1500 km or less. MEDIUM is over 1500 and up to 3500 km, and also any flight over 1500 km
  with both airports in the zone. LONG is the rest. The band sets the amount.
- **Great circle**: the shortest path between two points on a ball. The law says distance is measured this way
  (Art 7(4)).

### The rules as data

- **Rule pack**: the folder `rules/eu261-2004/`: five CSV files (the thresholds and four decision tables) and
  `PACK.md`, which names the sources.
- **CSV**: comma separated values, a plain text table you can open in Excel or a text editor.
- **Threshold**: a named limit, such as `comp_delay_min` = 180 minutes. All 17 are in `thresholds.csv` with
  their unit, which way the comparison goes, and the article they come from.
- **Inclusive / exclusive**: whether a value exactly on the line counts. "180 or more" is inclusive: 180
  counts. "Less than 240" is exclusive: 240 does not.
- **Bucket**: a word for a range, such as `LT_3H` (less than 3 hours) or `GE_4H` (4 hours or more). The tables
  match buckets, not raw numbers.
- **Decision table**: a table where each row says "if these conditions, then this answer". Here every row also
  carries an article and a note.
- **Condition cell**: one value, several values joined with `|` (any of these), or `*` (anything).
- **Outcome cell**: what the row answers, such as `250` or `MEALS_AND_CALLS`.
- **Gap**: a combination of inputs that no row matches. **Overlap**: one that two rows match.
- **Explain trail**: the rows that fired for one answer, in order, each with its article.

### Testing words

- **Check**: one test, written once in plain Java and run by the demo, by JUnit and by the scoreboard.
- **Worked case**: an invented flight with its answer written down in advance and a citation. 70 of them are
  in `cases/cases.csv`.
- **Boundary value testing**: testing just below, exactly on and just above a limit, because that is where
  mistakes hide. 2h59 against 3h00 is the classic example.
- **Seeded property check**: a loop that makes 2,000 random flights from a fixed starting number and checks a
  rule that should hold for all of them, such as "a later arrival does not lower the amount".
- **Seed**: the starting number of a random number generator. The same seed gives the same flights every run,
  so a failure can be repeated exactly.
- **Shrinking**: after a failure, a property-testing library cuts the failing input down to the smallest one
  that still fails. These checks do not shrink.
- **Property-based testing**: testing with a library (jqwik is the usual one in Java) that generates inputs
  and shrinks failures. This repo does not use one.
- **Table check (audit)**: trying every combination of bucket values against every row of a table, to find
  gaps and overlaps.
- **UTC offset**: how far a local clock is from UTC, such as `+01:00`. An **instant** is one exact moment,
  whatever clock it is written on.
- **Time check**: a check with times written on different clocks or across a clock change.
- **PASS / FAIL / ERROR**: the check passed, found a wrong answer (FAIL), or crashed (ERROR).
- **Planted bug**: a mistake put in on purpose, to see if the checks notice. A **data bug** changes one cell of
  the rule pack. A **code bug** swaps a wrong Java class in for a right one.
- **Scoreboard**: the command that runs every check against every planted bug.
- **CAUGHT**: at least one check failed for that bug. **SURVIVED**: none failed. **DID_NOT_RUN**: none failed
  but at least one crashed. **EQUIVALENT**: the change cannot alter any answer, with a written reason.
- **Killing check**: a check that failed against a bug, and so caught it.
- **Prediction**: which check should catch each bug, written down before the scoreboard first ran.
- **Freeze**: the point after which the checks could not change until round 1 was recorded, marked by a git
  tag.
- **Round 1**: the first scoreboard run, kept unchanged in `evidence/round1.txt`. Round 2 (new checks for the
  bugs that got through, then a second run) was not done.
- **Mutation testing**: a tool (PIT is the usual one in Java) that makes hundreds of small changes to the code
  by itself and counts how many the tests catch. The 22 bugs here were written by hand, so this is not that.
- **Separation procedure**: copying the repo and deleting some folders from the copy, so a second AI agent can
  write cases or bugs without the files it should not see in its folder.

### Java and build words

- **Record**: a short way to write a class that only holds values, such as
  `record Fired(String table, String rowId, String article, String note)`. Java writes the constructor and the
  getters for you.
- **Enum**: a type with a fixed list of values, such as `Care { NONE, MEALS_AND_CALLS, MEALS_CALLS_AND_HOTEL }`.
- **Interface**: a promise of which methods a class has, with no code. `Bucketer`, `DistanceCalculator` and
  `TableEvaluator` are interfaces, so a planted bug can swap in a wrong class.
- **Lambda**: a small function written in place, such as `engine -> engine.decide(flight)`.
- **`Function<Engine, CheckResult>`**: the Java type for "a function that takes an Engine and gives back a
  CheckResult".
- **JUnit**: the standard Java testing library, version 5 here.
- **Maven**: a Java build tool that downloads libraries, compiles and runs the tests. The **Maven Wrapper**
  (`mvnw`, `mvnw.cmd`) is a script in the repo that fetches the right Maven, so nobody has to install it.
- **Surefire**: the Maven part that runs the JUnit tests and prints the "Tests run" line.
- **JDK**: the Java Development Kit, the compiler and the runtime. **Release level 21** means the code is
  compiled to run on Java 21 or newer, though it was built on JDK 26.
- **Source launcher**: `java SomeFile.java` runs Java source with no separate compile step. The demo uses it,
  and that needs JDK 22 or newer.
- **CI (continuous integration)**: a server that builds and tests the code on every push. **GitHub Actions** is
  GitHub's CI, and the **workflow file** is `.github/workflows/ci.yml`. It has not run yet.
- **Git tag**: a name stuck on one commit. The tags here are lightweight: local, movable, and not sent by a
  plain `git push`.
- **ASCII**: the basic 128 characters of English text. All source and console output here are ASCII, so
  nothing prints as `?` on Windows.
- **Line cap**: the limit of 4,000 counted Java lines (blank and comment lines are not counted). The repo is at
  3,999.

## 4. The core walk

Know these three classes line by line, plus the one Java feature in section 4.4.

### 4.1 `Engine.decide` (`src/main/java/rights/engine/Engine.java`)

```java
public Outcome decide(CaseFacts f) {
    double km = distanceKm(f);
    Map<String, String> buckets = bucketer.buckets(f, pack.thresholds(), km, airports);
    List<Fired> trail = new ArrayList<>();
    Row scope = consult(TableSchemas.SCOPE_TABLE, buckets, trail);
    if (!scope.outcomes().get(TableSchemas.IN_SCOPE).equals(TableSchemas.YES)) {
        return new Outcome(false, 0, Care.NONE, Refund.NONE, km, trail);
    }
    Row compensation = consult(TableSchemas.COMPENSATION_TABLE, buckets, trail);
    Row care = consult(TableSchemas.CARE_TABLE, buckets, trail);
    Row refund = consult(TableSchemas.REFUND_TABLE, buckets, trail);
    int amount = Integer.parseInt(compensation.outcomes().get(TableSchemas.AMOUNT_EUR));
    return new Outcome(true, amount, Care.valueOf(care.outcomes().get(TableSchemas.CARE)),
            Refund.valueOf(refund.outcomes().get(TableSchemas.REFUND)), km, trail);
}
```

- `distanceKm(f)`: if the case carries an injected distance (`distanceKmOverride`), use it. Otherwise ask the
  distance calculator (normally `GreatCircle`) for the distance between the two airports.
- `bucketer.buckets(...)`: turn the facts into a map from column name to bucket word, such as
  `band -> SHORT`. The bucketer is handed the thresholds of the rule pack.
- `trail`: an empty list that collects each row that fires.
- `consult(...)`: a small private helper. It asks the evaluator for the one matching row of the named table,
  adds that row's table, id, article and note to the trail as a `Fired` record, and returns the row.
- The `if`: the scope row's `in_scope` cell is Y or N. If it is not Y, stop: not covered, EUR 0, no care, no
  refund. The distance and the one-row trail are kept.
- The next three lines ask the other tables in a fixed order, so a trail always reads scope, compensation,
  care, refund.
- `Integer.parseInt(...)`: the amount is text in the CSV, so it is turned into a number.
- `Care.valueOf(...)` and `Refund.valueOf(...)`: turn text cells into enum values. A misspelt value would fail
  here, but the loader already refuses one when the pack is read.
- Where the five parts come from: the constructor takes the rule pack, the airport table, the distance
  calculator, the bucketer and the evaluator. That is why a planted code bug can swap one part and keep the
  other four.

### 4.2 `StandardBucketer.buckets` (`src/main/java/rights/engine/StandardBucketer.java`)

It turns the facts into 14 bucket values, one per column the tables use. The parts that matter:

- `delay` is true for a DELAY and false for a CANCELLATION.
- `from` and `to`: the zone of each airport, from the airport table.
- `band(...)`: at or below `band_short_max_km` is SHORT. Otherwise, both ends in the zone, or at or below
  `band_medium_max_km`, is MEDIUM. Otherwise LONG. This is why Dublin to Larnaca (3720.4 km, both in the zone)
  is MEDIUM.
- `arrivalDelay` and `departureDelay`: minutes between the scheduled and actual times, worked out on instants.
  For a cancellation they are 0, because the tables do not read them then.
- `notice`: the days of notice. A cancellation must have one. A delay gets 0.
- `rerouted`: a cancellation with a replacement departure time.
- `reduced`: re-routed, and the replacement arrives no later than the band's limit (2, 3 or 4 hours after the
  planned arrival). This halves the amount.
- `newDeparture`: the actual departure for a delay, the replacement departure for a cancellation. Used for the
  overnight (hotel) test.
- `delayBucket`: under `comp_delay_min` (180) is `LT_3H`. Under `comp_delay_full_long_min` (240) is
  `3H_TO_LT_4H`. Otherwise `GE_4H`. The `<` in `minutes < t.minutes("comp_delay_min")` is what makes exactly
  3h00 count as "3 hours or more". Planted bug C01 changes it to `<=`.
- `noticeBucket`: 14 days or more is `GE_14D`. 7 or more is `D7_TO_13`. Otherwise `LT_7D`.
- `departureDelayBucket`: cut at the three care lines, 120, 180 and 240 minutes.
- `insideWindow`: with under 14 days of notice, is the replacement flight close enough to the planned one to
  remove compensation? 7 to 13 days: it leaves at most 2 hours early and arrives less than 4 hours late. Under
  7 days: at most 1 hour early and less than 2 hours late. `<=` stands for "no more than" and `<` for "less
  than", the words of Art 5(1)(c).
- `laterLocalDate`: overnight is Y when the new departure, read at the scheduled departure's UTC offset, falls
  on a later calendar date. Changed at the review: before, it used whatever offset the time was written with,
  so one moment written two ways gave two answers.
- `minutes`: the gap between two instants, in whole minutes. A gap with seconds in it is refused, because
  cutting it to whole minutes would put a time a few seconds over a limit inside it. Also found at the review.

### 4.3 `ExactlyOneEvaluator.evaluate` (`src/main/java/rights/rules/ExactlyOneEvaluator.java`)

```java
public Row evaluate(DecisionTable t, Map<String, String> buckets) {
    Map<String, String> asked = t.bucketsFor(buckets);
    List<Row> matching = new ArrayList<>();
    List<String> matchingIds = new ArrayList<>();
    for (Row row : t.rows()) {
        if (row.matches(asked)) {
            matching.add(row);
            matchingIds.add(row.id());
        }
    }
    if (matching.isEmpty()) {
        throw new RuleGapException(t.name(), asked);
    }
    if (matching.size() > 1) {
        throw new RuleOverlapException(t.name(), asked, matchingIds);
    }
    return matching.get(0);
}
```

- `t.bucketsFor(buckets)`: keep only the columns this table has. It throws if a value is missing or not in that
  column's allowed list.
- The loop looks at every row, not just until the first match. `row.matches` is true when every condition cell
  is `*` or lists the bucket value.
- No match is a gap. More than one is an overlap, and the message names every matching row.
- Exactly one: return it.
- Why not "first match wins"? Then the answer would depend on the order of rows in the file, and a mistake
  would give a quiet wrong answer. Planted bug C04 is exactly that evaluator. It scored EQUIVALENT: the shipped
  tables have no overlap, so the first match is the only match. The table check is what keeps it that way.

### 4.4 A record that holds a function

`Check` is `record Check(String id, Technique technique, String requirement, Function<Engine, CheckResult> body)`.
The last part, `body`, is code: a function that takes an engine and returns PASS or FAIL with a message.
Because the engine is an input, the same check runs against the real engine and against every planted-bug
engine.

Here is one check written two ways. Both are illustrations, simplified from boundary check BV-06 (SHORT band,
arrival exactly 3h00 late, EUR 250 expected). They are not copied from the repo, which builds its boundary
checks in the lambda form through a helper in `BoundaryChecks`.

As a lambda:

```java
Check bv06 = new Check("BV-06", Technique.BOUNDARY, "thresholds/comp_delay_min",
        engine -> {
            int got = engine.decide(flight).compensationEur();
            return got == 250
                    ? CheckResult.pass("EUR 250 as expected")
                    : CheckResult.fail("expected EUR 250, got EUR " + got);
        });
```

As a small named class:

```java
final class ThreeHoursPaysShortBand implements Function<Engine, CheckResult> {

    private final CaseFacts flight;

    ThreeHoursPaysShortBand(CaseFacts flight) {
        this.flight = flight;
    }

    @Override
    public CheckResult apply(Engine engine) {
        int got = engine.decide(flight).compensationEur();
        if (got == 250) {
            return CheckResult.pass("EUR 250 as expected");
        }
        return CheckResult.fail("expected EUR 250, got EUR " + got);
    }
}

Check bv06 = new Check("BV-06", Technique.BOUNDARY, "thresholds/comp_delay_min",
        new ThreeHoursPaysShortBand(flight));
```

The lambda is the short form of the class: Java turns `engine -> { ... }` into an object with an `apply`
method. The class is longer, but it has a name and is easier to step through in a debugger. Either way,
`CheckRunner.run(check, engine)` calls `check.body().apply(engine)` and turns a runtime exception into ERROR,
so a crash is not counted as a caught bug.

### 4.5 Know by purpose

| Package | What it is for |
|---|---|
| `rights.model` | Plain data: `CaseFacts`, `Outcome`, `Fired`, `Airport` and the enums. |
| `rights.io` | A strict CSV reader that names the file and line of any bad row, the airport table, the case file loader, and `DataPaths` (every data file path in one place). |
| `rights.rules` | `RulePack` (loads the five files; `withPatch` changes one cell, used for planted data bugs), `Thresholds` (named limits, refuses limits out of order), `DecisionTable`, `Row`, `TableSchemas` (column names and allowed values), `TableAudit`. |
| `rights.engine` | `GreatCircle` (haversine formula, Earth radius 6371.0 km), `Explain` (prints the trail), `EngineFactory`. |
| `rights.checks` | The 123 checks: `WorkedCaseChecks`, `BoundaryChecks`, `PropertyChecks`, `TableChecks`, `TimeChecks`, with `Flights` (invented flights) and `CheckRunner`. |
| `rights.planted` | The four wrong classes, `PlantedCatalogue` and `Scoreboard`. |
| `rights.report` | The demo, the HTML page, the sample and numbers blocks, the line counter, and the `audit` and `cases` commands. |
| `rights.Main` | The command line: `demo`, `cases`, `check`, `audit`, `scoreboard`, `counts`, `sample`, `report`. |

## 5. The rules on one page

The thresholds, from `rules/eu261-2004/thresholds.csv`:

| Name | Value | In words | Source |
|---|---|---|---|
| `band_short_max_km` | 1500 km | 1500 km or less is SHORT | Art 7(1)(a) |
| `band_medium_max_km` | 3500 km | over 1500 and up to 3500 is MEDIUM | Art 7(1)(b) |
| `comp_delay_min` | 180 min | arriving 3h00 or more late is paid | Sturgeon para 61, Nelson para 40 |
| `comp_delay_full_long_min` | 240 min | LONG: 4h00 or more is paid in full, less is half | Sturgeon para 63, Art 7(2)(c) |
| `care_delay_short_min` | 120 min | SHORT: leaving 2h00 or more late gives care | Art 6(1)(a) |
| `care_delay_medium_min` | 180 min | MEDIUM: 3h00 or more | Art 6(1)(b) |
| `care_delay_long_min` | 240 min | LONG: 4h00 or more | Art 6(1)(c) |
| `refund_delay_min` | 300 min | leaving 5h00 or more late gives a refund | Art 6(1)(iii), Art 8(1)(a) |
| `notice_full_days` | 14 days | 14 days of notice or more: no compensation | Art 5(1)(c)(i) |
| `notice_mid_days` | 7 days | 7 to 13 days is the middle window | Art 5(1)(c)(ii) |
| `reroute_mid_early_max` | 120 min | middle window: replacement leaves at most 2h00 early | Art 5(1)(c)(ii) |
| `reroute_mid_late_lt` | 240 min | middle window: and arrives less than 4h00 late | Art 5(1)(c)(ii) |
| `reroute_short_early_max` | 60 min | under 7 days: at most 1h00 early | Art 5(1)(c)(iii) |
| `reroute_short_late_lt` | 120 min | under 7 days: and less than 2h00 late | Art 5(1)(c)(iii) |
| `reduction_short_max` | 120 min | SHORT: replacement arriving at most 2h00 late halves the amount | Art 7(2)(a) |
| `reduction_medium_max` | 180 min | MEDIUM: at most 3h00 | Art 7(2)(b) |
| `reduction_long_max` | 240 min | LONG: at most 4h00 | Art 7(2)(c) |

The four tables in words:

- **Scope (4 rows).** Leaving an airport in the zone: covered, on any airline (SC1, Art 3(1)(a)). Coming into
  the zone from outside on an EU airline: covered (SC2, Art 3(1)(b)). The same on a non-EU airline: not covered
  (SC3). Neither end in the zone: not covered (SC4).
- **Compensation (15 rows).** Extraordinary circumstances: EUR 0 (CP01). A delay under 3 hours at arrival:
  EUR 0 (CP02). A delay of 3 hours or more: SHORT 250, MEDIUM 400, LONG 300 under 4 hours and 600 from 4 hours
  (CP03 to CP06). A cancellation with 14 days of notice or more: EUR 0 (CP07). 7 to 13 days, or under 7 days,
  with a replacement inside the window: EUR 0 (CP08, CP09). Any other cancellation: 250, 400 or 600 by band,
  halved to 125, 200 or 300 when the replacement arrives within 2, 3 or 4 hours (CP10 to CP15).
- **Care (12 rows).** A delay: care starts when the departure is 2 hours late on SHORT, 3 on MEDIUM, 4 on
  LONG: meals and calls, plus a hotel when the new departure is on a later day. A cancellation: meals and
  calls whatever the notice, plus a hotel when the passenger is re-routed onto a flight on a later day.
- **Refund (3 rows).** A delay of 5 hours or more at departure: refund (RF2). Under 5 hours: none (RF1). A
  cancellation: refund or re-routing, the passenger's choice (RF3).

Two lines that look the same and point opposite ways (`DECISIONS.md` I2). On a LONG flight, a delay of exactly
4h00 is paid in full, EUR 600 (CP06), because Sturgeon paragraph 63 halves only a delay of "less than four
hours". A cancelled LONG flight whose replacement arrives exactly 4h00 late is halved to EUR 300 (CP15),
because Art 7(2) halves when the arrival "does not exceed" four hours. Both 240 minute lines follow their own
words. A delay on SHORT or MEDIUM is not halved at all.

## 6. Three stories from the build

These come from the repo's own record, `DECISIONS.md` and `git log`. The build ran on 2026-11-22 and was done
by AI agents, so tell each one as what the build did, not as what you did by hand.

### Story 1: the limits, and the bug the review found on them

- **Why it matters.** These rules flip at exact lines, and the first thing a reader from an airline tests is
  2h59 against 3h00.
- **What was built.** Every one of the 17 thresholds has two boundary checks, one exactly on the line and one
  just past it, 34 in all. BV-05 is a SHORT flight arriving 2h59 late (EUR 0). BV-06 is the same at 3h00
  (EUR 250). The direction comes from Sturgeon paragraph 61: "equal to or in excess of three hours". The
  distance checks use injected distances (1500 km and 1500.1 km), so the Earth radius chosen cannot move a
  band. The table check tries every combination in all four tables: 0 gaps, 0 overlaps.
- **The twist.** A review on the same day tried to break the engine (findings R2 and R27 in `DECISIONS.md`). It
  found that times were cut down to whole minutes, so a delay of 2 hours and 30 seconds counted as exactly
  2h00, and a time a few seconds over an "at most" limit landed inside it. The fix: a time with seconds is
  refused when a case is read, and the engine refuses a gap that is not whole minutes. A test was added that
  fails on the old code.
- **A second twist (R28).** Nothing stopped someone setting the SHORT care line above the MEDIUM one. Every
  table was still complete, so the table check passed, while answers for another band went wrong. Now the
  loader refuses limits that are out of order.
- **How to tell it.** "Every limit is tested on both sides. Even so, a review found that seconds were being
  dropped, so 2 hours and 30 seconds counted as 2 hours. The fix refuses those inputs, and a test fails on the
  old code."

### Story 2: testing the tests

- **Why.** 123 passing checks say nothing about whether they would notice a mistake.
- **What was done.** The checks were frozen at the git tag `checks-frozen`. A separate AI agent then worked in
  a copy of the repo with the checks, the tests and the cases deleted, and wrote 22 bugs: 18 single-cell
  changes to the rule files and 4 wrong Java classes (a `<=` where a `<` belongs, a slip in the distance
  formula, delays worked out on local clocks, and a "first match wins" evaluator). The checks owner wrote a
  prediction for each bug and committed it before the scoreboard code existed. Round 1 ran once and was
  committed unchanged (tag `round1`).
- **Result.** 19 caught, 2 survived, 1 equivalent, 0 did not run.
- **The two that got through are the interesting part.** D18 changes only the article cited for the SHORT
  delay row. Every check compares the answer (covered, amount, care, refund) and none compares the citation.
  C02 is a slip in the distance formula: the boundary checks inject their distances, and no worked case sits
  close enough to a band edge to flip. So the checks cannot see a wrong citation or a slightly wrong distance.
- **Why they were not fixed.** Round 2 (a new check for each, then a second run) was cut: the repo was at 3,999
  of its 4,000 line cap. The README lists both as bugs these checks cannot catch, instead of hiding them.
- **The honest small print.** The freeze tag was moved once, from `9e420a7` to `a0c99d3`, before any planted
  file existed; in between only one paragraph of the case notes changed. The bug author's copy still held
  `DECISIONS.md` and the README, which name some check ids, and it read part of `DECISIONS.md`. Tags are local
  and movable, so they show order only. All 22 predictions held, but whoever wrote them had read the checks,
  so that tests the reading, not the checks.
- **How to tell it.** "After the checks were frozen, 22 bugs were planted. 19 were caught. The two that got
  through showed what the checks do not look at: the article cited, and the distance formula on its own. A
  check for each is the first next step."

### Story 3: how the cases were written and second-checked, and the restarts

- **The plan.** At least 60 worked cases, written by a separate agent that had not seen the engine, the rule
  files or the build spec's own reading of the rules.
- **What happened.** A second agent could not be started. The command line tool's sign-in had expired (logged
  at 05:08 and about 08:42), and the other way needed a click from a person, and nobody was at the machine. So
  the agent running that step wrote 70 cases itself, after it had read the build spec. It wrote that down
  (`DECISIONS.md` M2.2, `cases/CASES_NOTES.md` section 1), and the README says it.
- **What was still true.** The cases were written in a copy with no source code and no git history, before any
  rule file or engine existed, from the Official Journal text and the two rulings, with the words relied on
  for every answer.
- **First run of the engine.** 70 of 70 match. On the four open points (answers 2, 4, 5 and 7 in the case
  notes) that match shows less than planned, because both sides had seen the same reading.
- **The second check.** A fresh agent was to answer the 70 flights from the law alone. EUR-Lex answered with a bot
  check and an empty page, so the session running the build copied the case author's saved source pages into that
  agent's folder and started it again, with no web access and no other folder open to it. The build's own
  checkpoint found those answer files before anyone had said where they came from, and set them aside
  (`DECISIONS.md` G3). `DECISIONS.md` SO1 now records it. So the cases were checked by a second AI agent that saw
  the case facts but not the expected answers. It agrees with the pack on 66 cases and differs on 4 (C036, C052,
  C055, C068). All four are flights to or from Iceland, Norway or Switzerland, the one scoping assumption (I5): the
  pack follows the EEA Agreement and the EU-Swiss air transport agreement, and the second agent read the regulation
  text alone. Under the pack's reading its notes give the same four answers.
- **The restarts.** The build stopped part way and was picked up again. The brief for this last step says an
  earlier run stopped on a usage limit. The repo itself records "earlier starts" of modules 2 and 4 and a gap
  in commit times from 05:05 to 08:58. Each restart found half-done work. In module 2 the earlier attempt's
  folder was renamed, not deleted, and not opened (M2.1). In module 4 five rule files had been left
  uncommitted: the next agent read them in full and checked every line against the law before committing
  them, and fetched every source again, because the earlier start had saved pages without their addresses
  (M4.1, M4.3).
- **How to tell it.** "The plan wanted the test cases written by an agent that had not seen the rules. That
  could not happen on the night, so the cases were written by one that had, and the repo says so. A second
  check was tried, the law website blocked it, and its half-finished answers were left out because nobody
  could say how they were made."

## 7. Numbers you can quote

Run each command from the repo root in Git Bash (or with backslashes in PowerShell). `Main` below is short for
`java src/main/java/rights/Main.java`.

| Number | What it is | Command |
|---|---|---|
| 70 of 70 | worked cases that match | `Main cases` |
| 123 | checks: 70 worked case, 34 boundary, 8 property, 4 table, 7 time | `Main counts` |
| 123 of 123 PASS | every check on the real engine | `./demo.sh` |
| 8, 432, 96, 4 | combinations the table check tries for scope, compensation, care, refund (540 in all), each with gaps 0 and overlaps 0 | `Main audit` |
| 34 | rows in the four tables (4, 15, 12, 3) | first line of `./demo.sh` |
| 17 | thresholds | `tail -n +2 rules/eu261-2004/thresholds.csv \| wc -l` |
| 28 | airports | `tail -n +2 airports/airports.csv \| wc -l` |
| 39 and 31 | delays and cancellations among the 70 cases | `awk -F, 'NR>1{print $2}' cases/cases.csv \| sort \| uniq -c` |
| 2,000 | random flights per property check, seed 20261122 plus the check number | `grep -n "TRIALS =\|SEED =" src/main/java/rights/checks/PropertyChecks.java` |
| 22 | planted bugs, 18 data and 4 code | `Main counts`, and `cut -d, -f2 planted/REGISTER.csv \| sort \| uniq -c` |
| 19, 2, 0, 1 | round 1: caught, survived, did not run, equivalent | `Main scoreboard`, or `head -4 evidence/round1.txt` |
| 22 of 22 | predictions that held | `Main scoreboard`: in each line the last column names a check that is in the killing list, or says the bug was expected to survive or is registered equivalent |
| 1452.5 km, SHORT, EUR 250 | Dublin to Madrid, case C001 | `Main check --case C001 --explain` |
| 3,999 of 4,000 | counted Java lines | `Main counts` |
| 237 run, 0 failures, 0 errors, 1 skipped | the full JUnit build; the skipped one is the denied boarding stub | `./mvnw -B verify`, last "Tests run" line |
| 6.8 to 7.2 s | the demo in a fresh clone, three runs | `evidence/timings.txt` |
| 16.5 to 20.6 s | the full build with a warm cache, green five times in a row | `evidence/timings.txt` |
| 37.9 s | the full build with an empty Maven repository folder | `evidence/timings.txt` |

The JUnit count is in this sheet and not in the README on purpose: the README rules allow only numbers that a
command without Maven can print and a test can compare. Run the build before you quote it.

Do not quote as evidence: any figure from the plan or the spec, the 66 and 4 of story 3 (record only), and any
complaint statistic. None of those comes from a check this repo runs.

## 8. Likely interview questions, short answers

- **"Walk me through one flight."** Section 2 in four sentences: facts in, distance, buckets, four tables with
  exactly one row each, answer plus trail.
- **"Why tables in CSV and not if statements?"** A business analyst can read and change them, every row cites
  its article, and the table check can test a whole table for holes and clashes before any flight is run. A
  rule change becomes a data change, and the checks then show which answers moved.
- **"How do you know the tables have no holes?"** `audit` tries all 540 combinations: 0 gaps, 0 overlaps. At
  run time the exactly-one evaluator refuses a gap or an overlap anyway.
- **"What is boundary value testing?"** Test just below, on and just above each limit: 2h59 and 3h00, 1500 km
  and 1500.1 km, 13 and 14 days of notice. 34 checks, two per threshold, and a JUnit test fails if a threshold
  has fewer than two.
- **"Why does exactly 3h00 pay?"** Sturgeon paragraph 61: "equal to or in excess of three hours".
- **"Why work on instants and not clock times?"** Dublin and Madrid are on different clocks, and clocks jump at
  a clock change. The time checks (TM-01 to TM-07) write times on different clocks, across clock changes and
  either side of midnight.
  Planted bug C03 works on local clocks and was caught by TM-01 to TM-04.
- **"What is the difference between FAIL and ERROR?"** FAIL is a wrong answer. ERROR is a crash. A bug only
  counts as caught by a FAIL, so a check that crashes is not credited.
- **"How would you handle a rule change?"** Edit the threshold or the row in the CSV. The loader refuses limits
  out of order, `audit` finds holes and clashes, and the checks fail where expected answers move, and then you
  decide whether the rule or the check is wrong. A `what-if` command that lists changed cases was planned and
  cut for size. For the 2026 amendment, the next step is a second rule pack, compared case by case.
- **"Why no rules engine library?"** 34 rows in four tables is small enough for plain Java that anyone can read,
  with no dependencies. With hundreds of rules edited every week, a rules library would be worth a look.
- **"Why compile for Java 21 on JDK 26?"** 21 is the long-term support release many companies run. Release 21
  stops newer language features from creeping in. It was built only on JDK 26, the one installed; no JDK 21
  run was made.
- **"What would you do differently in production?"** Real time zones instead of UTC offsets; connecting flights
  and denied boarding; a lawyer's review of the pack; checks for the two bugs that got through (the cited
  article and the distance formula); a mutation tool such as PIT; a property library with shrinking; CI that
  has actually run; rule packs that carry the date they apply from.

## 9. Questions that will hurt, straight answers

- **"Is this the new rules?"** No. It implements Regulation 261/2004 as in force on the build date, with the
  Sturgeon and Nelson rulings. Regulation (EU) 2026/2202 amends it and applies from 23 October 2027. It is not
  implemented here, and a second rule pack for it is the first next step. (Say what the amendment changes only
  after you have read it, section 12.)
- **"Did you write this code?"** No. AI coding agents wrote it, to a brief you set. Say what you have actually
  done on the day: read the cheat sheet, walked the core classes, done a drill. Not more.
- **"Why did AI write it?"** To get a working, tested example in this domain quickly, and to learn the rules and
  the test techniques from it. The checklist in section 12 is how it becomes yours.
- **"The commits are under your name."** They are recorded under the machine owner's git identity, and each
  commit's Co-Authored-By line names the AI model. The README says so (`DECISIONS.md` R17).
- **"The cases and the engine both came from AI on one night. What does a match show?"** That two AI-written
  things, each made from the same public text, agree. It is weaker than planned: the case author had read the
  build spec's own reading of the rules first. It is not a lawyer's check. A second AI agent later agreed on
  66 of the 70 (story 3), but that is a record, not a check this repo runs.
- **"Your CV says property-based testing. Is this that?"** No. These are seeded random loops with a fixed seed
  and a printed failing case. There is no shrinking and no generator library. A library such as jqwik would add
  both.
- **"Why are hand-planted bugs not mutation testing?"** 22 bugs chosen by one agent is not a tool making
  hundreds of small changes on a system. The set may be too easy or too narrow, and the result means "these
  22", not a mutation score.
- **"How do you know the bug author did not read the checks?"** You do not know. It worked in a copy without
  them and was told not to read them. Its copy still held `DECISIONS.md` and the README, which name some check
  ids, and it read part of `DECISIONS.md`. The tags show order only, and the freeze tag was moved once.
- **"Two bugs got through. Why not fix the checks?"** The 4,000 line cap was reached and round 2 was cut. Both
  are listed in the README as bugs these checks cannot catch. The two checks together were sketched at about
  15 lines (`DECISIONS.md` P5), and none was left under the cap.
- **"Tests were removed to fit under the cap?"** Yes. `DECISIONS.md` G2, P5 and the review section list each
  one, what is still tested elsewhere and what is no longer tested. The cap was in the brief to keep the
  project small enough to learn.
- **"3,999 of 4,000 looks squeezed."** It is. Lines were freed by removing and merging tests in a logged order,
  and a 120 character line limit stops code being packed into long lines.
- **"Has CI run?"** No. The workflow file exists and has not run. A local rehearsal built a fresh clone on
  Windows with JDK 26. It does not cover the Ubuntu leg or Temurin 25.
- **"What about connecting flights?"** Not modelled. Single leg only (`DECISIONS.md` I8).
- **"Where does the 3 hour rule come from?"** Not the 2004 text. Sturgeon (2009) and Nelson (2012). Nelson
  paragraph 29 says no provision of the regulation expressly gives that right.
- **"Are Norway, Iceland and Switzerland covered?"** The engine treats them as in the zone, on general knowledge,
  not on a source read for this build. Four cases are covered only because of that (C036, C052, C055, C068). The
  legal route is the EEA Agreement and the EU-Swiss air transport agreement, not the 2004 text itself, which is why
  the second AI agent, reading the regulation alone, put those four out of scope.
- **"Does it handle time zones?"** No time zone data. It uses the UTC offset each time is written with. When
  the clocks change between the planned and the new departure, a new departure within an hour of midnight
  can be put on the wrong day for the hotel test.

## 10. What it does not do

- Give legal advice, handle claims, or say whether anyone should be paid. No lawyer has checked it.
- Implement Regulation (EU) 2026/2202.
- Denied boarding (Art 4: only a skipped stub test), downgrades, connecting flights, missed connections, UK
  rules, the Montreal Convention, package travel.
- Decide whether circumstances were extraordinary. A person sets the flag.
- Work out notice from dates. Notice is given in whole days.
- Know real time zones. It uses UTC offsets (see the last hard question).
- Model the exception in Art 3(1)(b) for benefits received in a non-EU country, or the conditions of Art 3(2) to
  3(6). Every case is taken to meet them.
- Check the article cited in the trail, or test the distance formula on its own (the two bugs that got
  through).
- The `what-if` command and the traceability file. Both were cut at the size checkpoint.
- Read real data. Every flight is invented. No airline data, name or website is used.
- Run in CI, or on JDK 21, or on Ubuntu. None of these has been done.
- Use a mutation tool, a coverage tool or a property-testing library.
- Compare its distances with published reference distances. The distance test compares two formulas.

## 11. What you can say about your role today

"I commissioned the project and set the brief: the kind of companies it is aimed at, Java, testing as the main
subject, honest numbers, and nothing pushed without my review. AI agents did the research, a board of AI
reviewers chose the scope, the rule structure, the test design and the planted-bug process, and AI agents
wrote and tested the Java and the cases. I directed the run and I decide what is published."

The README role line is a draft for you to confirm before any push: "Commissioned and directed by Alex.
Designed, written and tested by AI coding agents to his brief. Verified by the tests and the scoreboard in this
repo."

## 12. Say this only after you have done it

Each line, and the task that earns it. Nothing from this repo goes on your CV until the lines it relies on are
earned.

- [ ] "I designed the rule structure and the test design": read the build spec and the decision log, challenge
  at least one decision, and record your own change in this repo's `DECISIONS.md` with the date.
- [ ] "I checked the cases": hand-check at least 10 worked cases against the regulation text, and note which
  ones and what you found in `cases/CASES_NOTES.md`.
- [ ] "I have read the rulings": read Sturgeon and Nelson, at least the paragraphs the pack cites (Sturgeon 61,
  63 and 69; Nelson 29, 40 and 78).
- [ ] Anything about what the amendment changes: read Regulation (EU) 2026/2202 and write a list of what would
  change in the rule pack (which thresholds, which rows, which tables).
- [ ] "I extended it by hand": do drill 1 (denied boarding).
- [ ] "I can walk you through the code": walk `Engine.decide`, `StandardBucketer` and `ExactlyOneEvaluator` out
  loud once, without notes.
- [ ] "CI is green": push to a private repo, let the workflow run, and see both legs pass.
- [ ] "It runs on Java 21": run `mvnw -B verify` on a JDK 21 (the demo itself needs 22 or newer).

## 13. Three hand-coding drills

Before you start: the repo is at 3,999 of its 4,000 counted Java lines, and `StructureTest` fails the build
over 4,000. Any drill that adds Java will turn the build red for that reason alone. So do each drill on a
practice branch (`git switch -c practice-drill-1`). If you want to keep the work, you decide whether to raise
the cap, and you write why in `DECISIONS.md`. Drills 2 and 3 also change the frozen checks; on the main branch
that starts round 2, and `evidence/round1.txt` must stay as it is.

**Drill 1: denied boarding (Art 4), about 10 minutes for the test.** Open
`src/test/java/rights/DeniedBoardingStubTest.java` and read the three cases in its comments. The case format
has no denied boarding event, so start small: write a class `rights.engine.DeniedBoarding` with one method,
for example `int compensationEur(String band, boolean volunteered, boolean reasonableGrounds)`. Remove
`@Disabled`, write the three asserts from the comments, then make them pass. Run
`.\mvnw.cmd -B -Dtest=DeniedBoardingStubTest test`. Stretch: read the amounts from the rule pack instead of
writing them in code, as the rest of the engine does.

**Drill 2: add a new threshold and row, about 15 minutes.** Practise a HYPOTHETICAL house rule, "care on SHORT
flights from 90 minutes", which is not law. Add a row `house_care_short_min,90,minutes,...` to
`thresholds.csv`. In `TableSchemas` add a bucket value for "under 90 minutes" to the departure delay buckets.
In `StandardBucketer.departureDelayBucket` add the new cut point first. In `care.csv` make the SHORT "no care"
row use the new bucket, add a row that gives meals and calls between 90 and 119 minutes, and add the new
bucket to the MEDIUM and LONG "no care" rows. Then run `java src/main/java/rights/Main.java audit`: if you
missed a row, it prints the gap. Run the build and read what fails: `CheckCatalogueTest` wants two boundary
checks for the new threshold, BV-09 now disagrees, and so do the worked cases with a SHORT departure delay of
90 to 119 minutes. That list of changed answers is what the cut `what-if` command would have printed.

**Drill 3: add a new property check, about 10 minutes.** In `PropertyChecks.all()` add a ninth property, "the
distance from A to B is the distance from B to A". Hint: build two flights with the same times, swapped
airport codes and no injected distance, and compare `distanceKm()` of the two outcomes within 0.001 km. Then
run `java src/main/java/rights/Main.java scoreboard` and see whether C02, the distance slip that survived
round 1, is now caught. (Do not use `--write` on the main branch: round 2 goes in its own file.)

## 14. The status statement, word for word

> Implements Regulation (EC) No 261/2004 as in force on 2026-11-22 (Official Journal text, ELI data.europa.eu/eli/reg/2004/261/oj) together with the Sturgeon and Nelson rulings. Regulation 261/2004 has been amended by Regulation (EU) 2026/2202, which applies from 23 October 2027 and is not implemented here.

Facts to check before you quote anything beyond this: complaint numbers are not in this repo, and the content
of Regulation (EU) 2026/2202 is not in this repo beyond its number and its dates. Both must be read at source
first.
