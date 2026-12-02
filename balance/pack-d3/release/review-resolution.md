# Balance report review resolution

This index records the D3 review at commit `d20acb6`. The [D4 evidence index](../../../docs/climb-balance-report.md#evidence-index) identifies the corrected forks, clean-clone reproduction, updated browser bundle and current gate records.

The [revised report][report] records five mandatory passes on the retained bundle. The real-browser progression gate and the separate human timing test each have zero documented attempts and insufficient evidence.

| Review dimension | Resolution in the report and evidence |
| --- | --- |
| 1. Main cohort correctness | [Main cohort][main] gives all six counts and median floors. The [new run](main.log) reproduced all 1,200 rows. |
| 2. Determinism | [Run timings and output hashes](run-timings.tsv) identify the main, supplemental and paired reruns. [Mill replay](mill-replay.tsv) compares complete event streams. |
| 3. Reproduction instructions | The [executable sequence][repro] starts at the repository root, names the JDK and entry points, creates temporary classes, supplies the suspect list and checks the resulting files. |
| 4. Naive policy | [Method][method] identifies its spending, placement, door and countdown rules. [Source checksums](source-files.sha256) pin the implementation. |
| 5. Competent policy | [Method][method] specifies its opening, ranking, boss weight, receiver credit and call timing. [ClimbSimulation output](assertions/ClimbSimulation.log) includes policy and hold checks. |
| 6. Frozen-player identification | [Method][method] gives the full source-tree identity, checksum manifest, historical component digest and action-table digest. The [bundle verifier](bundle.py) checks compiled production classes and data. |
| 7. Governing design | [Method][method] identifies v2.9 at the tuning commit and v2.10 at the synchronization commit, gives both SHA-256 hashes and explains the row label. |
| 8. Selected constants | [Numerical changes][numbers] lists old and selected values. [Difficulty bytecode](difficulty-bytecode.txt) verifies the released multipliers. |
| 9. Difficulty ladder | [Main cohort][main] gives each target and verdict. The [gate record](gates.tsv) associates the pass with the shipping bundle. |
| 10. Tuning controls | [Pack D][history], [D2][d2] and [D3][d3] distinguish rule versions, numerical parents and repeated seeds. |
| 11. Individual tuning explanations | [D2][d2] maps each retained change to the observed problem, mechanism and comparison. [D3][d3] attributes the Knight 129→69 result to the whole trial. |
| 12. Tower and enemy identity | [Mastery comparisons][roles] measure Siege Bolt/Repeater, Napalm/Cluster and Deep Freeze/Brittle against the same wolf, Stalker, shielded and boss encounters in the two builds. [Earlier events](v2.9/role-events.tsv) · [Selected events](selected/role-events.tsv) |
| 13. Candidate selection | [D3][d3] explains the trade-offs between all four ladder-qualified candidates. The [comparison index](candidate-comparison.tsv) supplies seed-file hashes, observed outcomes and assertion evidence status. |
| 14. Loop replay parity | The [15 stamped commands](mill-commands.tsv) reach spoils after 7,067 ticks on both clocks. The [two event hashes](mill-replay.tsv) also match the existing seed-0 Calm door trace. |
| 15. Terminal and settlement gates | Both original [terminal](../fixtures/terminal.tsv) and [settlement](../fixtures/settlement.tsv) records reproduced. [Rerun checksums](fixture-rerun.tsv) |
| 16. Opening and mid-game maps | [Combat fixtures][combat] gives leak, kill, life and replay outcomes for both opening and both floor-5 maps. The selected suite reruns the four maps. |
| 17. Boss mechanics | [Combat fixtures][combat] ties the Colossus family and Giant freeze-radius arithmetic to the [boss event ledger](../fixtures/boss-fixtures.tsv). |
| 18. Affordable summit | [Standalone summit][summit] reconciles the six-wave wallet, purchases, route-0 kill and single award. The [fresh replay checksums](fixture-rerun.tsv) cover its full transcript. |
| 19. Cohort and isolated summits | [Summit evidence][summit] identifies the first actual Knight winner, its inventory and purchases, and the two isolated route-checkpoint traces. |
| 20. Door and camp coverage | [Combat fixtures][combat] gives the distinct Champions and Calm payouts and the camp purchase/reroll sequence. |
| 21. Option observation and referral | [Acceptance screen][accept] defines both thresholds. [Referral grounds][forks] names the rule or common suspect for each row. [Machine-readable counts](acceptance-screen.tsv) retain both main and combined tests. |
| 22. Registered seed limit | [Official counts through 2199](acceptance-screen.tsv) and [extended counts through 6199](extended-screen.tsv) carry their own stopping seed and short denominators. |
| 23. Fork construction and scoring | [Method][method] and [paired results][forks] specify identical initial policy, board-wide holds, decision order, 30 distinct seeds, three wins per side and a six-run cap. |
| 24. Failed options | The [paired table][forks] separates whole-run, other gameplay and spend-only decisions. Eight individual rows fail. |
| 25. Sparse options | The [acceptance table][accept] names the short group and count. The [fork table][forks] gives a fork count and verdict for each individual option and the carrier aggregate. |
| 26. Economic verdicts | [Economic use][econ] records use opportunities and actual matched transactions, including Ember Purse’s 28 matched uses. |
| 27. Simulated run length | [Main cohort][main] and its per-floor table give 19.12 active minutes per competent Knight win. The measured median passes the 30-minute ceiling. |
| 28. Human timing | [Open work][open] identifies the two testers, proposed window, seed order, time categories, speed changes, median rules and stopping condition. [Attempt status](attempt-status.tsv) |
| 29. Shipping binary | The [retained archive](served-bundle.zip) contains the entire served directory. [File hashes](web-files.sha256), [JAR bytecode](difficulty-bytecode.txt) and [gate records](gates.tsv) bind the tested classes and content to the bundle hash. |
| 30. Shipping progression | [Release decision][report] records insufficient evidence and zero real-browser attempts. [ClimbJourney](assertions/ClimbJourney.log) supplies supporting off-screen evidence. |
| 31. Traceability | [Run timings](run-timings.tsv), [suite transcripts](assertions.tsv), [fixture rerun hashes](fixture-rerun.tsv) and the [candidate comparison](candidate-comparison.tsv) distinguish measurements and their coverage by candidate. |
| 32. Shipment decision | The report opens with a [six-row decision table][report]. Five gates pass. Shipment and fallback qualification require the real-browser journey on the same hash. |
| 33. Next steps | [Open work][open] prioritizes the browser and human sessions, defines the §9 cutoff and specifies first-fork measurements and retests for Banner, Drums and the other remaining options. |

## Review errors

| Item | Corrected record |
| --- | --- |
| 1. Browser binary identity | [Release decision][report] gives the rebuilt JAR hash, verified factors 0.88/1.00/1.25, full bundle hash, candidate manifest and retained files. |
| 2. Seven short official screens | At seed 2199 the taker counts are 15 for Standard Bombard, aggregate Standard, Deep Freeze and Brittle, and 19 for Corrosion. Treant Heart and Giant’s Rime have 23 and 12 decliners. Each rate-gap screen says insufficient evidence. [Acceptance screen][accept] |
| 3. Specification version | The tuning input is v2.9 and current acceptance is v2.10. [Both digests and commits][method] |
| 4. Door quote | The production quote already used live modifiers. D3 fixed the expected Warlord/Rime/Thick Hides percentage in the assertion. The correct candidate expectation is 185.625%. [D2 disposition][d2] |
| 5. D2 trial-1 ladder | Competent Squire was 115/200 (57.5%) and Knight 61/200 (30.5%). Both were below their floors. [Trial history][d2] |
| 6. Economic site coverage | The registration covers two maps per biome and one summit map, seven total. [Registered sites][registration] |
| 7. Outstanding gate statuses | The shipping journey and human timing each record insufficient evidence and zero documented attempts. Only the shipping journey counts among the six mandatory gates. [Gate records](gates.tsv) · [Attempt status](attempt-status.tsv) |

[report]: ../../../docs/climb-balance-report.md
[method]: ../../../docs/climb-balance-report.md#method
[repro]: ../../../docs/climb-balance-report.md#reproducing-the-evidence
[history]: ../../../docs/climb-balance-report.md#pack-d-tuning-history
[d2]: ../../../docs/climb-balance-report.md#pack-d2-tuning-history
[d3]: ../../../docs/climb-balance-report.md#pack-d3-tuning-history
[numbers]: ../../../docs/climb-balance-report.md#numbers-changed-since-design-v29
[roles]: ../../../docs/climb-balance-report.md#how-the-selected-masteries-play
[main]: ../../../docs/climb-balance-report.md#main-cohort
[registration]: ../../../docs/climb-balance-report.md#paired-use-registration
[accept]: ../../../docs/climb-balance-report.md#acceptance-screen-through-seed-2199
[forks]: ../../../docs/climb-balance-report.md#referral-and-paired-decision-by-option
[econ]: ../../../docs/climb-balance-report.md#economic-use
[combat]: ../../../docs/climb-balance-report.md#combat-and-decision-fixtures
[summit]: ../../../docs/climb-balance-report.md#affordable-standalone-summit
[open]: ../../../docs/climb-balance-report.md#open-work-before-the-5-december-delivery
