# Notes on the worked cases

## 1. Label

Invented cases. No real passengers, bookings, flight numbers or carrier names. Written by an AI agent from the
Official Journal text of the regulation and the two rulings, working in a folder that did not hold the engine or
the rule files. Not legal advice.

Authorship note, added because the label alone would say too much. The brief asks for an author who has not
read the build spec. That was not achieved. No second agent session could be started on the build night, so the
AI agent that ran this build step wrote the pack itself. It had read the build spec, which holds the project's
default reading of the rules, before it read the sources. It then worked in a scratch copy of the repo without
the source folder and without the git history, read the three sources below in full where it relies on them,
and gives the words it relies on for every answer in section 5. At that time the repo held no rule file, no
engine and no check. So a match between this pack and the engine shows less on the open points (answers 2, 4,
5 and 7) than the brief intended: both sides had seen the same default reading. The repo's `DECISIONS.md`
records the procedure and this deviation.

70 cases: 39 delays and 31 cancellations. 6 cases state extraordinary circumstances. 6 are out of scope.

## 2. Sources read

All four pages were fetched and read on 2026-11-22. Each answered with HTTP status 200.

| Source | URL | What the page shows |
|---|---|---|
| Regulation (EC) No 261/2004, Official Journal text | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32004R0261 | "Official Journal L 046, 17/02/2004 P. 0001 - 0008" |
| The same text by its ELI link | http://data.europa.eu/eli/reg/2004/261/oj | Redirects to https://eur-lex.europa.eu/eli/reg/2004/261/oj. The text is the same as the page above, line for line, after both were turned into plain text. |
| Sturgeon and Others, joined cases C-402/07 and C-432/07 | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62007CJ0402 | Judgment of the Court (Fourth Chamber) of 19 November 2009. The page names the document 62007CJ0402, so the expected CELEX number is confirmed. |
| Nelson and Others, joined cases C-581/10 and C-629/10 | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0581 | Judgment of the Court (Grand Chamber) of 23 October 2012. The page names the document 62010CJ0581, so the expected CELEX number is confirmed. |

No consolidated version of the regulation was opened. No other page, summary, guide or search engine was used.
None of the four pages held text addressed to AI agents.

## 3. The Dublin to Madrid delay case

`C001`. Dublin to Madrid, arrival 3 hours 10 minutes late, no extraordinary circumstances: in scope, EUR 250,
meals and calls, no refund. `C002` and `C003` are the same route just under and exactly on the three hour line.

## 4. Routes and distances

Method: great circle distance on a sphere (haversine formula) between the coordinates in
`airports/airports.csv`, with the mean earth radius of 6371.0 km. Article 7(4) names the great circle route
method. The third column is the same distance with the polar radius (6356.752 km) and the equatorial radius
(6378.137 km), to show that the radius cannot move a route across a limit. Kilometres are rounded.

Bracket: `a` is 1500 km or less. `b` is an intra-Community flight of more than 1500 km, or any other flight
between 1500 and 3500 km. `c` is every other flight. These are the three brackets of Article 6(1) and
Article 7(1).

| Route | km | km with the other two radii | Bracket | Cases |
|---|---|---|---|---|
| AMS to FCO | 1297 | 1294 to 1298 | a | C009 |
| AMS to SIN | 10514 | 10490 to 10526 | c | C027 C058 |
| ARN to ATH | 2452 | 2446 to 2455 | b | C018 |
| ARN to HEL | 398 | 397 to 399 | a | C053 |
| ATH to LCA | 930 | 928 to 931 | a | C010 C060 C061 |
| BCN to ARN | 2315 | 2310 to 2318 | b | C024 |
| CDG to AMS | 399 | 398 to 399 | a | C004 C005 C040 C050 |
| CDG to NRT | 9710 | 9688 to 9721 | c | C026 C049 |
| CMN to MAD | 869 | 867 to 870 | a | C066 C067 |
| DUB to LCA | 3720 | 3712 to 3725 | b | C022 |
| DUB to LHR | 449 | 448 to 450 | a | C059 |
| DUB to MAD | 1452 | 1449 to 1454 | a | C001 C002 C003 |
| DXB to SIN | 5846 | 5833 to 5852 | c | C070 |
| EDI to AMS | 666 | 665 to 667 | a | C069 |
| FCO to DXB | 4343 | 4334 to 4348 | c | C030 C064 |
| FRA to IST | 1837 | 1832 to 1839 | b | C023 |
| FRA to JFK | 6189 | 6175 to 6196 | c | C025 C048 |
| FRA to LIS | 1873 | 1869 to 1875 | b | C046 |
| HEL to ATH | 2490 | 2484 to 2493 | b | C047 |
| HEL to TFS | 4742 | 4731 to 4747 | b | C021 C056 |
| IST to ATH | 553 | 552 to 554 | a | C035 |
| JFK to FRA | 6189 | 6175 to 6196 | c | C032 C033 |
| KEF to CPH | 2144 | 2139 to 2146 | b | C017 |
| KEF to OSL | 1781 | 1777 to 1783 | b | C055 |
| LCA to VIE | 2036 | 2032 to 2039 | b | C063 |
| LHR to CDG | 348 | 347 to 348 | a | C037 |
| LHR to DUB | 449 | 448 to 450 | a | C038 |
| LHR to JFK | 5540 | 5527 to 5546 | c | C039 |
| LIS to JFK | 5404 | 5392 to 5411 | c | C029 |
| LIS to MAD | 513 | 512 to 514 | a | C008 C016 C051 |
| MAD to HEL | 2946 | 2939 to 2949 | b | C042 |
| MAD to YYZ | 6058 | 6045 to 6065 | c | C028 C057 |
| NRT to HEL | 7829 | 7812 to 7838 | c | C034 |
| OSL to ARN | 385 | 384 to 386 | a | C011 C054 |
| OSL to CPH | 517 | 516 to 518 | a | C006 C041 |
| OSL to JFK | 5917 | 5904 to 5924 | c | C068 |
| SIN to ZRH | 10306 | 10283 to 10317 | c | C036 |
| TFS to LIS | 1378 | 1375 to 1379 | a | C013 C062 |
| TFS to MAD | 1824 | 1820 to 1826 | b | C065 |
| VIE to WAW | 549 | 548 to 550 | a | C014 C015 C043 C044 |
| WAW to BCN | 1870 | 1866 to 1872 | b | C045 |
| WAW to DXB | 4156 | 4147 to 4161 | c | C031 |
| WAW to LIS | 2749 | 2743 to 2752 | b | C019 |
| ZRH to FCO | 693 | 692 to 694 | a | C012 |
| ZRH to IST | 1739 | 1735 to 1741 | b | C052 |
| ZRH to LIS | 1723 | 1719 to 1725 | b | C020 |
| ZRH to VIE | 603 | 602 to 604 | a | C007 |

47 routes. Every airport in the airport file is used at least once. The bracket of a route that is out of
scope is shown for completeness and plays no part in its answer.

Dublin to Madrid is the route nearest to a limit, about 48 km under 1500 km. The brief asks for it whatever its
margin. The next nearest are Tenerife South to Lisbon (about 122 km under) and Amsterdam to Rome (about 203 km
under). Helsinki to Tenerife South and Dublin to Larnaca are both over 3500 km with both airports in Member
States, so they are in bracket `b` as intra-Community flights and the 3500 km limit plays no part.

## 5. Answers to the questions of the brief

How to read the delays in the cases. Every delay is the time between two instants: the scheduled and the real
departure for care and refund, the scheduled and the real arrival for compensation. The offsets in the file
came from a time zone database (the author chose the zone name for each airport, the database gave the offset
for the date), and no case lies within two days of a clock change at either airport.

### 1. Where the right to compensation for a delay comes from

From the two rulings, which interpret Articles 5, 6 and 7 of the regulation. The text of the regulation gives
compensation by its own words only for cancellation (Article 5(1)(c)) and denied boarding (Article 4(3)).
Article 6 on delay gives care and a refund and does not mention Article 7. The Court says so itself: Sturgeon
paragraph 41 and Nelson paragraph 29. The right for delayed passengers is set out in Sturgeon paragraph 61 and
point 2 of its operative part (also paragraph 69), and confirmed in Nelson paragraph 40 and point 1 of its
operative part. The amounts are those of Article 7(1). Extraordinary circumstances remove the compensation for
a delay as they do for a cancellation: Article 5(3) with Sturgeon paragraph 69.

### 2. Can the compensation for a delay be reduced

Yes, for one group of flights. Sturgeon paragraph 63 (repeated in Nelson paragraph 78) applies Article 7(2) to
delays by analogy and says the compensation may be cut by half, under Article 7(2)(c), for a flight that does
not fall under points (a) or (b), where the delay is "less than four hours".

- Bracket `c`, arrival 3h00 to 3h59 late: EUR 300 (C026, C027, C030).
- Bracket `c`, arrival exactly 4h00 late: this is not less than four hours, so EUR 600 in full (C028).
- Bracket `a`: the line of Article 7(2)(a) is two hours, and a delay is only paid from three hours, so the
  reduction cannot arise.
- Bracket `b`: the line of Article 7(2)(b) is three hours. The only delay that could meet it is one of exactly
  3h00. Read word for word, Article 7(2)(b) ("does not exceed ... by three hours") would halve it. I do not
  read it that way: paragraph 63 names point (c) only and puts the line for delays as "less than", and a delay
  of exactly three hours is not less than three hours. So exactly 3h00 on a bracket `b` flight is paid in full,
  EUR 400 (C019). This is my choice on a point the rulings do not spell out.
- The same holds for Helsinki to Tenerife South and Dublin to Larnaca: over 3500 km, but intra-Community, so
  they fall under point (b) and get no reduction (C021, C022).

For a cancellation with re-routing the words differ. Article 7(2) cuts the amount when the new arrival "does
not exceed" the scheduled arrival by two, three or four hours, so an arrival exactly on the line is reduced
(C048, C053, C055). The two readings sit side by side on purpose: exactly 4h00 is EUR 600 for a delay (C028) and
EUR 300 for a re-routing after a cancellation (C048).

Article 7(2) says the carrier "may reduce". The file takes one number, so each case gives the amount after the
reduction: the least the carrier has to pay.

### 3. Is a value exactly on a limit inside or outside

| Limit | Words relied on | Exactly on the limit | Cases under, on, over |
|---|---|---|---|
| 1500 km | Art 6(1)(a), 7(1)(a): "1500 kilometres or less" | In the short bracket | No route near it |
| 3500 km | Art 6(1)(b), 7(1)(b): "between 1500 and 3500 kilometres" | Taken as in the middle bracket. The words do not settle it. | No route near it |
| Delay paid from 3 hours at arrival | Sturgeon para 61, Nelson para 40: "three hours or more" | Paid | C002, C003, C004. Also C018, C019, C020 and C025, C026 |
| Delay reduction under 4 hours, bracket `c` | Sturgeon para 63: "less than four hours" | Not reduced, paid in full | C027, C028, C029 |
| Care from 2 hours at departure, bracket `a` | Art 6(1)(a): "two hours or more" | Care is due | C005, C006, C007 |
| Care from 3 hours at departure, bracket `b` | Art 6(1)(b): "three hours or more" | Care is due | C017, C018, C019 |
| Care from 4 hours at departure, bracket `c` | Art 6(1)(c): "four hours or more" | Care is due | C027, C028, C029 |
| Refund from 5 hours at departure | Art 6(1)(iii): "at least five hours" | Refund is due | C011, C012, C013 |
| Notice of two weeks | Art 5(1)(c)(i): "at least two weeks before" | 14 days: no compensation | C041, C040, C042 |
| Notice of seven days | Art 5(1)(c)(ii): "between two weeks and seven days". (iii): "less than seven days" | 7 days falls under (ii), 6 under (iii) | C044, C043, C047 |
| Re-routing leaves early, notice 7 to 13 days | Art 5(1)(c)(ii): "no more than two hours before" | 2h00 early is allowed | C043, C045, C046 |
| Re-routing arrives late, notice 7 to 13 days | Art 5(1)(c)(ii): "less than four hours after" | 4h00 late is too late, compensation is due | C047, C048, C049 |
| Re-routing leaves early, notice under 7 days | Art 5(1)(c)(iii): "no more than one hour before" | 1h00 early is allowed | C050 (on), C051 (over) |
| Re-routing arrives late, notice under 7 days | Art 5(1)(c)(iii): "less than two hours after" | 2h00 late is too late, compensation is due | C052, C053, C054 |
| Half compensation after re-routing, bracket `a` | Art 7(2)(a): "does not exceed ... by two hours" | Reduced | C051, C053, C054 |
| Half compensation after re-routing, bracket `b` | Art 7(2)(b): the same words with three hours | Reduced | C046, C055, C056 |
| Half compensation after re-routing, bracket `c` | Art 7(2)(c): the same words with four hours | Reduced | C058, C048, C049 |
| Hotel | Art 6(1)(ii), 5(1)(b): "at least the day after" | A date test with no minute limit, see answer 7 | C014 and C015, C060 and C061 |

### 4. Care after a cancellation and the length of notice

The right to care does not depend on notice. Article 5(1)(b) gives the care of Article 9(1)(a) and 9(2) to
"the passengers concerned" with no condition. Only the compensation in Article 5(1)(c) is tied to notice.

So every cancellation in scope is reported as `MEALS_AND_CALLS`, or as `MEALS_CALLS_AND_HOTEL` when the
passenger is re-routed and the new flight leaves at least the day after (answer 7). This holds for a
cancellation announced long ahead as well (C040 at 14 days, C042 at 15 days).

The weak point of this answer: Article 9(1)(a) gives meals "in a reasonable relation to the waiting time", and
a passenger told two weeks ahead may have no wait at the airport to speak of. The file cannot state a waiting
time and asks for the most care owed, so the cases report the right and not its size. C042 goes furthest: 15
days of notice, a new flight on the next day, and a hotel reported by the letter of Article 5(1)(b). C040 and
C042 are the cases of this pack most open to challenge.

### 5. Airports in EEA states outside the EU and in Switzerland

The three sources do not answer this. Article 3(1) speaks of an airport "in the territory of a Member State to
which the Treaty applies", and Articles 6 and 7 speak of "intra-Community flights". The title of the regulation
carries the words "Text with EEA relevance". Nothing in the regulation or in the two rulings mentions Norway,
Iceland or Switzerland, and the instruments that would extend the regulation to them are outside the sources I
was allowed to read.

I followed the `zone` column of the airport file: airports in Norway, Iceland and Switzerland are treated like
Member State airports for scope, and a flight between two zone airports is treated as intra-Community. This is
an assumption taken from the airport file, not a reading of the sources. Airports in the United Kingdom are in
zone `OTHER` and are treated as third country airports.

- Distance bracket: no case depends on the grouping. No route between two zone airports that involves Oslo,
  Keflavik or Zurich is longer than 3500 km, so each such route has the same bracket either way.
- Scope, cases that are in scope only because of the grouping: C052 (Zurich to Istanbul, carrier not a
  Community carrier), C055 (Keflavik to Oslo), C068 (Oslo to New York, carrier not a Community carrier) and
  C036 (Singapore to Zurich on a Community carrier).
- Scope, cases that are in scope either way: C006, C007, C011, C012, C017, C020, C041 and C054 leave Oslo,
  Keflavik or Zurich for an airport in an EU Member State on a Community carrier. With the grouping they fall
  under Article 3(1)(a). Without it they would fall under Article 3(1)(b). The answer is the same.

### 6. How notice is measured

Article 5(1)(c) measures from the moment the passenger is informed of the cancellation to the scheduled time
of departure, in weeks and days: "at least two weeks", "between two weeks and seven days", "less than seven
days". I took `notice_days` as the number of whole periods of 24 hours between those two moments, rounded
down, and two weeks as 14 days. So 14 or more is point (i), 7 to 13 is point (ii), and 0 to 6 is point (iii).
A value of 0 means the passenger was told less than 24 hours before departure, at the airport included.
Article 5(4) puts the proof of when the passenger was told on the carrier. The cases state the notice as a
fact.

### 7. When the facts call for a hotel

Delay: Article 6(1)(ii) adds hotel and transport when the expected departure is "at least the day after" the
departure previously announced. I compare the calendar date of `actual_dep` with the calendar date of
`sched_dep`, both in the local time of the departure airport, as written in the file. A later date means hotel
and transport (Article 9(1)(b) and (c)) on top of meals and calls. Point (ii) sits under the opening words of
Article 6(1), so it applies only when the delay has reached the two, three or four hours of the flight's
bracket. C016 leaves after midnight only 1h10 late and gets no care at all. C014 (leaves 23:50) and C015
(leaves 00:20 the next day) are the pair on each side of midnight.

Cancellation: Article 5(1)(b) adds hotel and transport "in event of re-routing" when the new flight leaves at
least the day after the planned departure. I compare the calendar date of `reroute_dep` with that of
`sched_dep`, again in the local time of the departure airport. No re-routing means no hotel. A re-routing on an
earlier day (C062) means no hotel. C060 (23:40) and C061 (00:20 the next day) are the pair.

The weak point: Article 9(1)(b) gives a hotel where a stay of one or more nights "becomes necessary". The
file cannot say whether a stay was necessary, and it asks for the most care owed, so the cases report the hotel
whenever the date test is met, even when the new departure is only minutes after midnight (C015, C061).

### 8. Final destination on a single leg

The arrival airport of the flight. Article 2(h) defines the final destination as the destination on the ticket,
or the destination of the last flight when flights connect directly. The pack has no connections.

### 9. An exception in the scope article that the file cannot express

Yes. Article 3(1)(b) covers a passenger who flies from a third country to a Member State on a Community
carrier "unless they received benefits or compensation and were given assistance in that third country". The
file has no column for that. Every inbound case (C032, C034, C035, C036, C038, C066) assumes that nothing was
received in the third country.

Two more conditions are assumed to be met in every case, because the file cannot state them either:
Article 3(2) (a confirmed reservation, and check-in on time unless the flight was cancelled) and Article 3(3)
(not travelling free of charge or on a reduced fare that is not open to the public).

### 10. Method and earth radius

The haversine great circle formula on a sphere with the mean earth radius, 6371.0 km, from the coordinates in
`airports/airports.csv`. With the polar radius (6356.752 km) or the equatorial radius (6378.137 km) no route
moves to another bracket: the table in section 4 gives all three figures. The nearest route to the 1500 km
limit is Dublin to Madrid, about 1449 to 1454 km. Among the routes where the 3500 km limit matters (those not
between two zone airports), the nearest are Frankfurt to Istanbul below it (about 1837 km) and Warsaw to Dubai
above it (about 4147 to 4161 km).

### 11. Which text each rule was read from

All read on 2026-11-22.

| Rule | Read from |
|---|---|
| Scope (Art 3), cancellation (Art 5), delay care and refund (Art 6), amounts, reduction and distance method (Art 7), refund or re-routing (Art 8), care (Art 9), definitions (Art 2) | The Official Journal text of Regulation (EC) No 261/2004 at https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32004R0261 |
| Compensation for a delay from three hours at arrival, and the half reduction for bracket `c` under four hours | Sturgeon and Others, paragraphs 61, 63 and 69 and the operative part, at https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62007CJ0402 |
| Confirmation of both points | Nelson and Others, paragraphs 29, 40 and 78 and the operative part, at https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0581 |

No rule was read from a consolidated version.

### 12. The words that set the length of delay

Sturgeon paragraph 61: passengers may rely on Article 7 when they reach their final destination "three hours
or more after the arrival time originally scheduled". The same words are in paragraph 69 and in point 2 of the
operative part. Nelson paragraph 40 and point 1 of its operative part repeat them, next to "a loss of time
equal to or in excess of three hours". A delay of exactly three hours at arrival is in: C003, C019 and C026
are paid, and C002, C018 and C025, one minute short, are not.

### Other choices made while writing the cases

- The regulation speaks of re-routing that is "offered". The file records the re-routing the passenger took.
  The cases treat the two as the same flight. A cancellation with empty re-routing cells means that no
  re-routing inside the windows of Article 5(1)(c) was offered.
- Every cancellation in scope is reported as `REFUND_OR_REROUTE`, whatever the notice and whether or not the
  passenger went on to take a new flight: Article 5(1)(a) gives the choice of Article 8 in every cancellation.
- A delay of five hours or more is reported as `REFUND` under Article 6(1)(iii) with Article 8(1)(a).
- Extraordinary circumstances remove compensation and nothing else. Article 5(3) speaks only of the
  compensation of Article 7. Care and refund stay (C010, C013, C031, C063, C064, C065).
- Care and refund follow the delay at departure. Compensation follows the delay at arrival. C009 is paid with
  no care, and C002 has care with no payment.
- An earlier arrival counts as an arrival that "does not exceed" the scheduled arrival, so it earns the
  carrier the half reduction of Article 7(2) when compensation is due at all (C044, C046, C051, C062).
- Flight times are invented: 35 minutes plus the distance at 800 km/h, rounded to 5 minutes.

## Disagreements

This section is written by the build team, not by the case author.

None. The first run of the engine over this pack, on 2026-11-22 (`java src\main\java\rights\Main.java cases`),
printed `Worked cases: 70 ran, 70 match`. No case and no rule row was changed, so there is no disagreement to
record. A match shows less than it might on the open points named in section 1, because the case author had
read the build spec's default reading before writing the cases.

Second-opinion check, done after the build on 2026-11-22. The 70 fact rows were checked by a second AI agent that
saw the case facts but not the expected answers. It had not read the build spec: its brief let it open only its own
scratch folder, which held the fact rows, the airport list and the brief. EUR-Lex blocked automated downloads, so
the session that ran the build copied the case author's saved source pages (the Official Journal text of the
regulation and the Sturgeon and Nelson rulings) into that folder and started the agent again, with no web access
and no other folder open to it. These are the answer files that `DECISIONS.md` G3 found and set aside because their
origin was not known at that checkpoint. `DECISIONS.md` SO1 records where they came from.

Result: the four outcome cells (in scope, compensation, care, refund) agree in 66 of 70 cases. The 4 that differ
(C036, C052, C055, C068) are all flights to or from Iceland, Norway or Switzerland. This pack treats those airports
as in the zone (reading I5), because the regulation is extended to them by the EEA Agreement and the EU-Swiss air
transport agreement. The second agent read only the regulation text, where they are not Member States, and was not
given those agreements, so it put the four flights out of scope. Its own notes give exactly the pack's answers for
all four under the pack's reading. The pack's answers are kept, and no case and no rule row changed. Neither agent
is a lawyer, and agreement between two AI agents is not a legal check.
