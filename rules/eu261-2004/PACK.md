Implements Regulation (EC) No 261/2004 as in force on 2026-11-22 (Official Journal text, ELI data.europa.eu/eli/reg/2004/261/oj) together with the Sturgeon and Nelson rulings. Regulation 261/2004 has been amended by Regulation (EU) 2026/2202, which applies from 23 October 2027 and is not implemented here.

Not legal advice. Not a claims tool. No lawyer has checked this pack.

# Rule pack eu261-2004

This folder holds the rules the engine runs: one file of named thresholds and four decision tables. A business
reader can change a threshold or a row here without touching the Java code.

| File | What it holds |
|---|---|
| `thresholds.csv` | Every limit the rules use (minutes, days or km), with the comparison in words and its source. |
| `scope.csv` | Whether the regulation covers the flight at all. |
| `compensation.csv` | The amount in euro. |
| `care.csv` | Meals and calls, and hotel and transport. |
| `refund.csv` | Refund, or the choice of refund or re-routing. |

Every table row has an article or a ruling paragraph in its `article` cell, and every threshold has one in its
`source` cell. The table conditions use named buckets such as `LT_3H`, not raw numbers. Every limit is in
`thresholds.csv`, and the amounts are in `compensation.csv`. `java src/main/java/rights/Main.java audit` checks that each table covers every
combination of its conditions with exactly one row.

## Sources

Each source was opened at the address below and read on the date shown. The pages were fetched with `curl`,
with the normal certificate check.

| Source | Address | Read on | Used for |
|---|---|---|---|
| Regulation (EC) No 261/2004, text as published in the Official Journal (OJ L 46, 17.2.2004, p. 1) | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32004R0261 | 2026-11-22 | Every row and every threshold. |
| The same text by its ELI | http://data.europa.eu/eli/reg/2004/261/oj (redirects to https://eur-lex.europa.eu/eli/reg/2004/261/oj) | 2026-11-22 | The identifier in the statement above. |
| Sturgeon and Others, joined cases C-402/07 and C-432/07, judgment of 19 November 2009 (CELEX 62007CJ0402) | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62007CJ0402 | 2026-11-22 | The 3 hour arrival delay line (paragraphs 61 and 69), the half amount on the long band under 4 hours (paragraph 63). |
| Nelson and Others, joined cases C-581/10 and C-629/10, judgment of 23 October 2012 (CELEX 62010CJ0581) | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:62010CJ0581 | 2026-11-22 | Confirms both points (paragraphs 40 and 78). |
| Regulation (EU) 2026/2202 (CELEX 32026R2202) | https://eur-lex.europa.eu/legal-content/EN/TXT/?uri=CELEX:32026R2202 | 2026-11-22 | Only its number, its date and its date of application, for the statement at the top. Nothing in this pack is taken from it. |
| EUR-Lex legal notice | https://eur-lex.europa.eu/content/legal-notice/legal-notice.html | 2026-11-22 | The reuse terms below. |

Version pin: every row and threshold was checked against the Official Journal text at the first address. The
EUR-Lex page of the regulation also lists consolidated versions. None of them was opened, used or cited.

## Reuse and wording

The EUR-Lex legal notice, read on 2026-11-22, says that, unless otherwise specified, the legal documents
published in EUR-Lex may be reused for commercial or non-commercial purposes, under the Commission's reuse
policy (Decision 2011/833/EU). Source of the legal texts: EUR-Lex, https://eur-lex.europa.eu, European Union.

The rules, notes and comparisons in this folder are written in the builder's own words. The folder holds no
bulk copy of the legal text. Where the exact words of a source matter, the repo's `DECISIONS.md` quotes the
short phrase relied on, under "Interpretation log".

## Who wrote it and what it leaves out

Written on 2026-11-22 by the AI agents that built this repo, from the sources above. The reading choices an
airline reader could challenge, one per line, are in `DECISIONS.md` under "Interpretation log".

Not covered: denied boarding, downgrading, connecting flights (single-leg flights only), and the Art 3(1)(b)
exception for passengers who already received benefits in the third country. Whether circumstances were
extraordinary is a human input, not something the pack decides.
