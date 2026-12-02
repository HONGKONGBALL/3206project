# Tower Climb balance report

The **v2.8 release candidate passed the difficulty ladder and all four mandatory combat checks**. Among competent Knight runs, 92 of 200 won and their median active combat time was 19.80 minutes. An independent rerun reproduced all 1,200 rows byte-for-byte. Across 52 individual options, 29 passed, 8 failed and 15 had insufficient evidence. The five Standard carrier verdicts contribute to those counts. Section 9 shipping approval requires a shipping-interface run on the same release bundle.

## Reference policy and paired-test registration

The candidate uses the on-disk v2.8 rules. The main cohort plays seeds 0–199 on each difficulty with the naive and competent players. The ordinary seed streams, draws and pools follow §11.1. Supplemental seeds 200–2199 are considered in increasing order for sparse options. All reported combat durations count active game ticks at 60 Hz.

For each disputed option, use the first 30 distinct eligible seeds, in ascending order. Reach the first legal affordable opportunity by replaying the same policy, seed and choices in both branches. Force the option in one branch. In the other, choose the highest-ranked legal alternative and hold the declined option at every equivalent site and parent order through the next wave, separately for each Standard carrier. Rank placements by estimated gain per gold, then by the frozen normal action, roster, row and column tie breaks. A reward fork takes the card or chooses the next card in normal priority order. With no alternative, skip a free pick or retain the shop funds. Resume the reference policy.

For Quartermaster use the next floor's first opening Ballista. For Scrap Dealer sell the lowest-row, then lowest-column, eligible paid level-one attacker from an earlier countdown and rebuild its type on the highest-coverage other site. Check funds including the quoted refund before selling. For Early Bird reserve the next countdown in both branches and call exactly at the half-countdown deadline after the policy’s countdown purchases. For Ember Purse compare the next floor settlement. For Apprentice and Master Smith exercise the first structurally legal mastery or ordered fusion in roster/recipe and coordinate order, paying the branch's quoted cost or holding if unaffordable. Require matching transaction identities, an actual use and a funded ledger for economic evidence.

Compare wins, floor, total waves cleared, fewer leaks and remaining lives in that order. A difference in spending alone is a gameplay tie. For the six economic relics and Tithe, resolve that tie by lower net shard spend, then lower net gold spend. Each branch needs three decisions in its favour and the difference in whole-run wins must be at most six.

For a Standard, the take branch forces the eligible carrier on the best legal ordered pair. The hold branch keeps its parents and defers that carrier at either destination and on every equivalent pair through wave clearance. Count each carrier independently and each run once in the aggregate. Ballista and Tesla Coil also receive paired tests as suspected dominant choices.

For Tithe, the first affordable plain level-three Banner forks to the named mastery or retains the plain Banner. The tested Banners stay in their forked states on the same tiles throughout the floor. Count the fee once and subtract credited income on the tested mastery once. Tithe also receives a paired test regardless of adoption. Test adoption and the taker/decliner win-rate gap separately, first on the main cohort and then on its ascending-seed expansion.


## Candidate and reproduction

Numbers and policy in the published run rows identify the actual compiled classes. Final numeric SHA-256 is `642a57ec2c62b11dc62917e74ab9ea254bc15b2282fbdc4a5ec2f3cea417d667`. Frozen policy SHA-256 is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. The 50-state × 13-enemy [action-value table](../balance/pack-d/reference.tsv) has SHA-256 `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055`. The [support and residual calibrations](../balance/pack-d/support.tsv) have SHA-256 `8bb76b8a2736d808ae05267cdd5be4fe318a1bb617ca7e6d0d70c67dc12278cd`. The [untuned numeric manifest](../balance/pack-d/untuned-stats-sha256.txt), [rankings](../balance/pack-d/rankings.tsv), and [scoring ledgers](../balance/pack-d/reference-ledgers.tsv.gz) preserve the calibration. Rules document v2.8 SHA-256 is `2b4d588a09b6f9e30d4e05f665d0dcf11e8fe0aaa8f65fca3aeb61d4f72850ed`.

The naive player follows the first Calm door, buys Ballistas and makes its prescribed free choices. The competent player uses the published opening, scores reachable road tiles with wave-weighted encounter values, credits each Banner receiver once and uses the prescribed tie orders. Both submit recorded commands. Each run owns its RNG streams and executes on one worker. Batch output follows seed order.

```sh
javac -d bin $(find src -name '*.java')
java -ea -cp bin towerdefense.test.HeadlessSimulation
java -ea -cp bin towerdefense.test.ClimbSimulation
java -Xmx1800m -cp bin towerdefense.climb.sim.BalanceRun all all 0 199 8 > main.tsv
java -Xmx1800m -cp bin towerdefense.climb.sim.BalanceRun competent knight 200 2199 8 > supplemental.tsv
java -Xmx1800m -cp bin towerdefense.climb.sim.PairedRuns main.tsv supplemental.tsv pairs.tsv 8
```


## Main cohort

| Player | Difficulty | Wins | Median floor | Target | Verdict | Median minutes per win |
| --- | --- | --- | --- | --- | --- | --- |
| naive | Squire | 28/200 (14%) | 5.0 | Descriptive | — | 21.33 |
| naive | Knight | 2/200 (1%) | 4.0 | <5%, median floor 4–6 | PASS | 19.79 |
| naive | Warlord | 0/200 (0%) | 2.0 | Descriptive | — | — |
| competent | Squire | 156/200 (78%) | 10.0 | 75–90% | PASS | 18.70 |
| competent | Knight | 92/200 (46%) | 10.0 | 40–65% | PASS | 19.80 |
| competent | Warlord | 43/200 (21.5%) | 4.0 | 10–30% | PASS | 20.66 |

A second run took 390.307 seconds and reproduced the entire ordered 1,200-row TSV byte-for-byte. Repeating the ladder using the retained checkpoint JAR also produced precisely those rows in 126.692 seconds. The separate 2,000-seed competent Knight expansion took 466.350 seconds and produced 890 wins. [Rerun hashes](../balance/pack-d/cohort-rerun.tsv)

These rows use the **release candidate** stat manifest `6335d6311bd44044d9bfe645ac96ccd76cf67f7eaf421f995ee151bf25aac849`. The [v2.8 baseline manifest](../balance/pack-d/stat-manifests/v2.8-baseline.tsv) and [release candidate manifest](../balance/pack-d/stat-manifests/release-candidate.tsv) distinguish original fixtures from tuned gates. The rules cutoff for the final evidence is the v2.8 document identified above.

The [1,200 outcome rows](../balance/pack-d/main.tsv.gz) include each run’s floor, settled score, seed, ticks, decisions and option sets. Supplemental runs have a [separate ledger](../balance/pack-d/supplemental.tsv.gz).

## Combat time

Median active seconds among runs that entered combat on each floor. Per-win medians above include all ten floors.

| Player and difficulty | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| naive Squire | 55.95 | 62.71 | 72.73 | 118.03 | 202.35 | 131.33 | 116.52 | 127.78 | 120.75 | 139.68 |
| naive Knight | 64.48 | 64.37 | 72.16 | 130.35 | 240.00 | 73.23 | 123.87 | 133.49 | 131.50 | 39.03 |
| naive Warlord | 71.82 | 65.12 | 74.59 | 69.58 | 241.28 | 44.80 | 135.85 | 42.22 | — | — |
| competent Squire | 81.43 | 70.12 | 78.73 | 106.58 | 154.50 | 137.77 | 115.46 | 119.98 | 94.17 | 140.90 |
| competent Knight | 77.79 | 71.28 | 83.58 | 118.02 | 163.93 | 146.92 | 118.61 | 127.72 | 98.24 | 148.07 |
| competent Warlord | 70.32 | 74.62 | 82.23 | 114.03 | 183.91 | 142.00 | 119.33 | 131.23 | 101.83 | 152.10 |

The competent Knight win median was 19.80 minutes at 1× against the 30-minute ceiling. The final 1,200-run batch ran on Temurin 21 with eight workers alongside other verification jobs and took 243.092 seconds. Human timing has insufficient evidence for both the 25–35 minute total and the 8–12 minute median spent on choices. Start with seeds 0 and 1 and retain losses, speed changes, pauses and per-floor timing partitions.

## Tuning log

The design was v2.7 at the start of this handoff. The archived checkpoint contains its rules, executable, full report, 990 paired comparisons and a replay of every historical numeric candidate under the same v2.7 reference player. Its final competent Squire result was 149/200. The main table above gives the separately measured v2.8 results. [Frozen v2.7 checkpoint](../balance/pack-d-v2.7-checkpoint.zip)

Wins are out of 200, in Squire / Knight / Warlord order. An earlier v2.5 pilot changed base gold 240 → 420, per-floor gold 30 → 115 and Warden HP 4,500 → 2,200. It produced naive 175/106/18 and competent 44/13/0. The v2.6 revision changed the reference policy. We restored baseline numbers, recalibrated, and treated that pilot as one of eight tuning iterations.

| v2.6 round | Changes | Naive wins | Competent wins | Naive Knight median floor | Batch seconds |
| --- | --- | --- | --- | --- | --- |
| 0 | Untuned v2.6 | 0 / 0 / 0 | 0 / 0 / 0 | 2.0 | 3.990 |
| 1 | Starting gold 240 → 345, per-floor increase 30 → 65, Warden HP 4,500 → 2,200, Tesla interval 0.80 → 0.32 s, Ballista L2/L3 damage 38/52 → 76/104 | 41 / 5 / 0 | 51 / 10 / 1 | 4.0 | 17.827 |
| 2 | Starting gold 345 → 420, Raider HP 110 → 220, Tesla ranges 2.5/2.75/3 → 4.5/4.75/5, Beacon ranges 2/2.25/2.5 → 3/3.25/3.5 | 24 / 5 / 0 | 197 / 179 / 139 | 4.0 | 49.789 |
| 3 | Starting gold 420 → 390, Tesla ranges 4.5/4.75/5 → 3.8/4.1/4.4 | 16 / 3 / 0 | 141 / 64 / 28 | 4.0 | 45.624 |
| 4 | Starting gold 390 → 405, Tesla ranges 3.8/4.1/4.4 → 4/4.25/4.5 | 17 / 3 / 0 | 157 / 94 / 41 | 4.0 | 64.937 |
| 5 | Raider HP 220 → 190, Tesla interval 0.32 → 0.38 s, Beacon and Venom L2/L3 upgrade costs 55/85 → 30/35 | 35 / 5 / 0 | 167 / 115 / 56 | 4.0 | 185.202 |
| 6 | Bombard L2/L3 upgrade costs 85/130 → 55/65, either Bombard mastery 140 → 75 | 35 / 5 / 0 | 168 / 112 / 54 | 4.0 | 262.506 |
| 7 | Camp uncommon/rare relic prices 12/18 → 15/24 shards | 35 / 5 / 0 | 161 / 103 / 53 | 4.0 | 209.931 |

A separate [untuned v2.7 control cohort](../balance/pack-d/iterations/v27-baseline.tsv.gz) won zero of 1,200. Its naive medians were 2/2/1 and competent medians 1/1/1. [Historical iteration rows](../balance/pack-d/iterations/) preserve the earlier rules and numeric digests.

The v2.8 revision landed after calibration and the v2.7 cohort. It restores the independent wave-call payment, changes the signed-seed mixer, adds Railgun ray credit and changes the Warden settlement score. The candidate game numbers stayed fixed. The measured 650 reference values, support calibrations and example rankings reproduced on the new baseline. The [untuned v2.8 control](../balance/pack-d/iterations/v28-baseline.tsv.gz) won zero of 1,200. The [v2.7 candidate rows](../balance/pack-d/iterations/v27-candidate.tsv.gz) provide a separate record of the intermediate version.

Round 7 raised uncommon and rare relic prices to reduce automatic purchases. The v2.7 revision landed after the eighth tuning pass and changed when a wave call earns gold. We regenerated the reference inputs on untuned numbers and remeasured the final numerical candidate on all cohorts. The only changed action-table cell was Siege Engine / Snow Stalker, from 22.628571428571426 to 40.628571428571426. The two published rankings and all support calibrations reproduced. Rounds 1–4 tested whether more starting capital and coverage could separate the two players while preserving the Knight median. Round 5 addressed the paired Tesla win-gap and sparse Beacon/Venom opportunities. Round 6 made Bombard masteries available earlier after candidate 4 produced thirty tied Napalm/Cluster comparisons.

## Option adoption and paired results

Main counts use all 200 competent Knight runs. For each option the supplemental sample stops when there are at least 30 eligible wins, 30 takers and 30 decliners, or when the list is exhausted. Both the adoption band and the 20-point win-rate gap are checked separately on the main and expanded samples. The final column includes the paired verdict when required. Ballista, Tesla Coil and Chill Beacon are the starting roster. The five Standard carriers are assessed independently. The aggregate describes distinct runs.

| Option | Eligible | Picked | Eligible wins | Picked wins | Extra eligible wins | Adoption | Verdict |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Ballista | 200 | 200 | 92 | 92 | 890 | 100.0% | FAIL_WIN_GAP |
| Tesla Coil | 200 | 178 | 92 | 92 | 11 | 100.0% | FAIL_WIN_GAP |
| Chill Beacon | 200 | 184 | 92 | 92 | 65 | 100.0% | PASS |
| Bombard | 155 | 129 | 92 | 92 | 3 | 100.0% | PASS |
| Venom Spire | 173 | 156 | 92 | 78 | 71 | 85.3% | FAIL_WIN_GAP |
| War Banner | 163 | 151 | 92 | 92 | 174 | 100.0% | PASS |
| Railgun | 0 | 0 | 0 | 0 | 0 | — | OPEN_SCREEN_DENOMINATOR |
| Siege Engine | 0 | 0 | 0 | 0 | 0 | — | OPEN_SCREEN_DENOMINATOR |
| Arc Blight | 0 | 0 | 0 | 0 | 0 | — | OPEN_SCREEN_DENOMINATOR |
| Cryo Mortar | 1 | 0 | 1 | 0 | 0 | 0.0% | OPEN_SCREEN_DENOMINATOR |
| Frostbite Spire | 3 | 0 | 2 | 0 | 24 | 0.0% | OPEN_SCREEN_DENOMINATOR |
| Standard Ballista | 0 | 0 | 0 | 0 | 0 | — | OPEN_SCREEN_DENOMINATOR |
| Standard Tesla Coil | 0 | 0 | 0 | 0 | 0 | — | OPEN_SCREEN_DENOMINATOR |
| Standard Chill Beacon | 0 | 0 | 0 | 0 | 2 | 0.0% | OPEN_SCREEN_DENOMINATOR |
| Standard Bombard | 94 | 0 | 92 | 0 | 876 | 0.0% | FAIL_BRANCH_DECISIONS |
| Standard Venom Spire | 0 | 0 | 0 | 0 | 4 | 25.0% | OPEN_SCREEN_DENOMINATOR |
| Standard | 94 | 0 | 92 | 0 | 876 | 0.1% | AGGREGATE |
| Siege Bolt | 38 | 0 | 23 | 0 | 189 | 0.0% | FAIL_BRANCH_DECISIONS |
| Repeater | 38 | 11 | 23 | 6 | 56 | 22.8% | WITHIN_SCREENS |
| Storm Coil | 0 | 0 | 0 | 0 | 2 | 0.0% | OPEN_SCREEN_DENOMINATOR |
| Overload | 0 | 0 | 0 | 0 | 2 | 100.0% | OPEN_SCREEN_DENOMINATOR |
| Deep Freeze | 110 | 3 | 63 | 2 | 670 | 1.2% | FAIL_BRANCH_DECISIONS |
| Brittle | 110 | 3 | 63 | 1 | 670 | 1.1% | PASS |
| Napalm | 117 | 87 | 92 | 82 | 0 | 89.1% | FAIL_BRANCH_DECISIONS |
| Cluster | 117 | 109 | 92 | 92 | 309 | 100.0% | FAIL_BRANCH_DECISIONS |
| Plague | 87 | 0 | 58 | 0 | 541 | 0.0% | PASS |
| Corrosion | 87 | 5 | 58 | 4 | 541 | 3.2% | PASS |
| War Drums | 100 | 85 | 83 | 74 | 58 | 85.8% | PASS |
| Tithe | 115 | 44 | 92 | 35 | 0 | 38.0% | PASS |
| Whetstone | 171 | 127 | 92 | 90 | 0 | 97.8% | PASS |
| Lone Watch | 176 | 138 | 92 | 90 | 0 | 97.8% | PASS |
| Tight Ranks | 170 | 125 | 92 | 90 | 0 | 97.8% | PASS |
| Quartermaster | 171 | 152 | 92 | 92 | 44 | 100.0% | OPEN_TRANSACTION_MISMATCH |
| Scrap Dealer | 171 | 154 | 92 | 92 | 72 | 100.0% | OPEN_TRANSACTION_MISMATCH |
| Early Bird | 168 | 151 | 92 | 92 | 85 | 100.0% | PASS |
| Field Rations | 170 | 132 | 92 | 89 | 0 | 96.7% | PASS |
| Ember Purse | 161 | 149 | 92 | 92 | 106 | 100.0% | PASS |
| Barbed Bolts | 150 | 147 | 90 | 90 | 313 | 99.8% | PASS |
| Conductor | 154 | 84 | 92 | 65 | 0 | 70.7% | PASS |
| Wide Beacon | 153 | 87 | 91 | 72 | 0 | 79.1% | PASS |
| Heavy Powder | 128 | 83 | 91 | 72 | 0 | 79.1% | PASS |
| Lingering Venom | 128 | 80 | 90 | 66 | 0 | 73.3% | PASS |
| Gilded Banner | 125 | 73 | 90 | 65 | 0 | 72.2% | PASS |
| Apprentice | 159 | 130 | 92 | 88 | 1 | 95.7% | OPEN_TRANSACTION_MISMATCH |
| Master Smith | 154 | 125 | 91 | 85 | 0 | 93.4% | OPEN_TRANSACTION_MISMATCH |
| Executioner | 114 | 101 | 85 | 79 | 79 | 91.5% | PASS |
| Chain Reaction | 112 | 97 | 83 | 75 | 123 | 92.7% | PASS |
| Overtime | 108 | 90 | 86 | 74 | 92 | 88.8% | PASS |
| Second Wind | 117 | 98 | 81 | 75 | 94 | 93.1% | PASS |
| Cartographer | 123 | 104 | 86 | 74 | 67 | 88.9% | PASS |
| Glass Spire | 102 | 91 | 82 | 76 | 126 | 93.3% | PASS |
| Treant Heart | 134 | 130 | 92 | 91 | 748 | 99.9% | PASS |
| Giants Rime | 150 | 148 | 92 | 92 | 888 | 99.4% | PASS |

Wins / runs in each eligible group follow. The two screens in each verdict cell are winning-run adoption and the taker/decliner win-rate gap. A referral on either sample triggers thirty forks.

| Option | Main take | Main decline | Extra take | Extra decline | Main screens | Expanded screens |
| --- | --- | --- | --- | --- | --- | --- |
| Ballista | 92/200 | 0/0 | 890/2000 | 0/0 | Refer / Insufficient decliners | Refer / Insufficient decliners |
| Tesla Coil | 92/178 | 0/22 | 11/31 | 0/8 | Refer / Insufficient decliners | Refer / Refer |
| Chill Beacon | 92/184 | 0/16 | 65/132 | 0/14 | Refer / Insufficient decliners | Refer / Refer |
| Bombard | 92/129 | 0/26 | 3/8 | 0/4 | Refer / Insufficient decliners | Refer / Refer |
| Venom Spire | 78/156 | 14/17 | 61/113 | 10/13 | Refer / Insufficient decliners | Refer / Refer |
| War Banner | 92/151 | 0/12 | 174/284 | 0/18 | Refer / Insufficient decliners | Refer / Refer |
| Railgun | 0/0 | 0/0 | 0/0 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Siege Engine | 0/0 | 0/0 | 0/0 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Arc Blight | 0/0 | 0/0 | 0/0 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Cryo Mortar | 0/0 | 1/1 | 0/0 | 0/1 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Frostbite Spire | 0/0 | 2/3 | 0/0 | 24/29 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers |
| Standard Ballista | 0/0 | 0/0 | 0/0 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Standard Tesla Coil | 0/0 | 0/0 | 0/0 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Standard Chill Beacon | 0/0 | 0/0 | 0/0 | 2/2 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Standard Bombard | 0/0 | 92/94 | 0/0 | 876/922 | Refer / Insufficient takers | Refer / Insufficient takers |
| Standard Venom Spire | 0/0 | 0/0 | 1/1 | 3/5 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Standard | 0/0 | 92/94 | 1/1 | 875/923 | Refer / Insufficient takers | Refer / Insufficient takers |
| Siege Bolt | 0/0 | 23/38 | 0/0 | 189/328 | Insufficient wins / Insufficient takers | Refer / Insufficient takers |
| Repeater | 6/11 | 17/27 | 12/19 | 44/69 | Insufficient wins / Insufficient takers and decliners | In band / Below 20 pp |
| Storm Coil | 0/0 | 0/0 | 0/0 | 2/4 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Overload | 0/0 | 0/0 | 2/4 | 0/0 | Insufficient wins / Insufficient takers and decliners | Insufficient wins / Insufficient takers and decliners |
| Deep Freeze | 2/3 | 61/107 | 7/12 | 663/1025 | Refer / Insufficient takers | Refer / Insufficient takers |
| Brittle | 1/3 | 62/107 | 7/8 | 663/1029 | Refer / Insufficient takers | Refer / Insufficient takers |
| Napalm | 82/87 | 10/30 | 0/0 | 0/0 | Refer / Refer | Refer / Refer |
| Cluster | 92/109 | 0/8 | 309/347 | 0/22 | Refer / Insufficient decliners | Refer / Refer |
| Plague | 0/0 | 58/87 | 0/0 | 541/773 | Refer / Insufficient takers | Refer / Insufficient takers |
| Corrosion | 4/5 | 54/82 | 15/19 | 526/754 | Refer / Insufficient takers | Refer / Insufficient takers |
| War Drums | 74/85 | 9/15 | 47/51 | 11/15 | Refer / Insufficient decliners | Refer / Refer |
| Tithe | 35/44 | 57/71 | 0/0 | 0/0 | In band / Below 20 pp | In band / Below 20 pp |
| Whetstone | 90/127 | 2/44 | 0/0 | 0/0 | Refer / Refer | Refer / Refer |
| Lone Watch | 90/138 | 2/38 | 0/0 | 0/0 | Refer / Refer | Refer / Refer |
| Tight Ranks | 90/125 | 2/45 | 0/0 | 0/0 | Refer / Refer | Refer / Refer |
| Quartermaster | 92/152 | 0/19 | 44/72 | 0/11 | Refer / Insufficient decliners | Refer / Refer |
| Scrap Dealer | 92/154 | 0/17 | 72/116 | 0/13 | Refer / Insufficient decliners | Refer / Refer |
| Early Bird | 92/151 | 0/17 | 85/136 | 0/13 | Refer / Insufficient decliners | Refer / Refer |
| Field Rations | 89/132 | 3/38 | 0/0 | 0/0 | Refer / Refer | Refer / Refer |
| Ember Purse | 92/149 | 0/12 | 106/163 | 0/18 | Refer / Insufficient decliners | Refer / Refer |
| Barbed Bolts | 90/147 | 0/3 | 312/482 | 1/27 | Refer / Insufficient decliners | Refer / Refer |
| Conductor | 65/84 | 27/70 | 0/0 | 0/0 | In band / Refer | In band / Refer |
| Wide Beacon | 72/87 | 19/66 | 0/0 | 0/0 | In band / Refer | In band / Refer |
| Heavy Powder | 72/83 | 19/45 | 0/0 | 0/0 | In band / Refer | In band / Refer |
| Lingering Venom | 66/80 | 24/48 | 0/0 | 0/0 | In band / Refer | In band / Refer |
| Gilded Banner | 65/73 | 25/52 | 0/0 | 0/0 | In band / Refer | In band / Refer |
| Apprentice | 88/130 | 4/29 | 1/4 | 0/1 | Refer / Insufficient decliners | Refer / Refer |
| Master Smith | 85/125 | 6/29 | 0/0 | 0/1 | Refer / Insufficient decliners | Refer / Refer |
| Executioner | 79/101 | 6/13 | 71/79 | 8/17 | Refer / Insufficient decliners | Refer / Refer |
| Chain Reaction | 75/97 | 8/15 | 116/137 | 7/15 | Refer / Insufficient decliners | Refer / Refer |
| Overtime | 74/90 | 12/18 | 84/101 | 8/12 | Refer / Insufficient decliners | Refer / Below 20 pp |
| Second Wind | 75/98 | 6/19 | 88/106 | 6/11 | Refer / Insufficient decliners | Refer / Refer |
| Cartographer | 74/104 | 12/19 | 62/84 | 5/11 | Refer / Insufficient decliners | Refer / Below 20 pp |
| Glass Spire | 76/91 | 6/11 | 118/130 | 8/19 | Refer / Insufficient decliners | Refer / Refer |
| Treant Heart | 91/130 | 1/4 | 748/1064 | 0/26 | Refer / Insufficient decliners | Refer / Refer |
| Giants Rime | 92/148 | 0/2 | 882/1409 | 6/18 | Refer / Insufficient decliners | Refer / Insufficient decliners |

| Paired option | Seeds | Exclusive run wins take/hold | Other gameplay take/hold | Spend only take/hold | Exercised uses take/hold | Verdict |
| --- | --- | --- | --- | --- | --- | --- |
| Ballista | 30 | 1/9 | 6/9 | 4/1 | — | FAIL_WIN_GAP |
| Tesla Coil | 30 | 11/1 | 12/4 | 0/2 | — | FAIL_WIN_GAP |
| Chill Beacon | 30 | 6/2 | 8/4 | 6/4 | — | PASS |
| Bombard | 30 | 2/2 | 4/2 | 5/7 | — | PASS |
| Venom Spire | 30 | 1/8 | 2/7 | 5/5 | — | FAIL_WIN_GAP |
| War Banner | 30 | 1/0 | 2/8 | 5/8 | — | PASS |
| Standard Bombard | 30 | 0/0 | 0/2 | 11/14 | — | FAIL_BRANCH_DECISIONS |
| Siege Bolt | 30 | 0/0 | 1/0 | 7/0 | — | FAIL_BRANCH_DECISIONS |
| Deep Freeze | 30 | 0/1 | 3/1 | 13/11 | — | FAIL_BRANCH_DECISIONS |
| Brittle | 30 | 0/0 | 3/6 | 10/10 | — | PASS |
| Napalm | 30 | 0/0 | 0/0 | 5/5 | — | FAIL_BRANCH_DECISIONS |
| Cluster | 30 | 0/0 | 0/0 | 5/6 | — | FAIL_BRANCH_DECISIONS |
| Plague | 30 | 0/2 | 3/4 | 13/5 | — | PASS |
| Corrosion | 30 | 0/1 | 5/3 | 13/6 | — | PASS |
| War Drums | 30 | 0/0 | 7/7 | 13/2 | — | PASS |
| Tithe | 30 | 0/0 | 6/1 | 16/7 | 30/0 | PASS |
| Whetstone | 30 | 5/0 | 13/6 | 3/2 | — | PASS |
| Lone Watch | 30 | 3/3 | 7/10 | 2/2 | — | PASS |
| Tight Ranks | 30 | 1/3 | 11/7 | 2/2 | — | PASS |
| Quartermaster | 30 | 7/3 | 7/6 | 1/3 | 30/30 | OPEN_TRANSACTION_MISMATCH |
| Scrap Dealer | 30 | 3/2 | 10/9 | 2/3 | 30/30 | OPEN_TRANSACTION_MISMATCH |
| Early Bird | 30 | 6/0 | 8/8 | 0/8 | 30/30 | PASS |
| Field Rations | 30 | 5/4 | 12/8 | 0/0 | — | PASS |
| Ember Purse | 30 | 3/4 | 7/11 | 5/0 | 27/27 | PASS |
| Barbed Bolts | 30 | 3/3 | 10/10 | 3/0 | — | PASS |
| Conductor | 30 | 3/4 | 8/12 | 1/0 | — | PASS |
| Wide Beacon | 30 | 3/7 | 8/5 | 3/3 | — | PASS |
| Heavy Powder | 30 | 2/1 | 7/8 | 2/8 | — | PASS |
| Lingering Venom | 30 | 3/5 | 9/5 | 1/4 | — | PASS |
| Gilded Banner | 30 | 4/4 | 6/10 | 4/1 | — | PASS |
| Apprentice | 30 | 3/6 | 6/7 | 2/2 | 12/10 | OPEN_TRANSACTION_MISMATCH |
| Master Smith | 30 | 4/2 | 8/6 | 3/4 | 18/16 | OPEN_TRANSACTION_MISMATCH |
| Executioner | 30 | 0/3 | 9/7 | 3/3 | — | PASS |
| Chain Reaction | 30 | 1/1 | 9/10 | 4/0 | — | PASS |
| Overtime | 30 | 3/2 | 10/2 | 2/2 | — | PASS |
| Second Wind | 30 | 4/0 | 9/8 | 1/4 | — | PASS |
| Cartographer | 30 | 2/4 | 4/9 | 2/5 | — | PASS |
| Glass Spire | 30 | 6/0 | 15/4 | 0/1 | — | PASS |
| Treant Heart | 30 | 5/4 | 12/9 | 0/0 | — | PASS |
| Giants Rime | 30 | 3/7 | 6/8 | 1/2 | — | PASS |

The [paired summary](../balance/pack-d/paired-summary.tsv) separates run reversals, other gameplay decisions, spend-only decisions and exercised transactions. [Each branch ledger](../balance/pack-d/pairs.tsv.gz) includes seed, commands, receipts, outcomes and first point of divergence.

The competent v2.7 Squire result was one win below the 150 required. The same numbers on v2.8 passed the Squire target at 156/200. The table above shows the result after v2.8 changed the early-call rule and random streams.

For the six transaction relics and Tithe, a use opportunity and an exercised use are counted separately. A branch can hold when it cannot fund the prescribed transaction. Mismatched transaction identities leave the economic comparison open even if spending diverges.

| Option outcome | Count |
| --- | --- |
| Failed | 8 |
| Passed | 29 |
| Insufficient evidence | 15 |
| Descriptive aggregate | 1 |

PASS and WITHIN_SCREENS count as passed. FAIL marks a measured failure. OPEN marks insufficient evidence. STANDARD is the descriptive aggregate of the five individually assessed carriers. Individual screen denominators remain visible even when a paired comparison reaches a verdict.

## Open balance decisions

Fail Win Gap (3), Pass (28), Open Screen Denominator (11), Fail Branch Decisions (5), Aggregate (1), Within Screens (1), Open Transaction Mismatch (4). Investigate sparse fusions by measuring which adjacent upgraded parents the policy can actually afford. For tied late masteries, vary the purchase price or the damage window, keeping the paired policy fixed. For one-sided economic forks, inspect the first exercised transaction before adjusting the relevant shard price.

| Open or failed option | Verdict | Next test |
| --- | --- | --- |
| Ballista | FAIL_WIN_GAP | Inspect the first damaging or economic event on opposing seeds, then retest the offer price or the affected tower stat. |
| Tesla Coil | FAIL_WIN_GAP | Test a smaller outer acquisition range, then recheck spending and difficulty across all six cohorts. |
| Venom Spire | FAIL_WIN_GAP | Inspect the first damaging or economic event on opposing seeds, then retest the offer price or the affected tower stat. |
| Railgun | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Siege Engine | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Arc Blight | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Cryo Mortar | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Frostbite Spire | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Standard Ballista | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Standard Tesla Coil | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Standard Chill Beacon | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Standard Bombard | FAIL_BRANCH_DECISIONS | Compare receivers covered, remaining parent damage and fee at the first fork, then test a cheaper investment if the fused or supported board rarely wins. |
| Standard Venom Spire | OPEN_SCREEN_DENOMINATOR | Trace the price and adjacency of the nearest eligible parent pair across the frozen cohort. |
| Siege Bolt | FAIL_BRANCH_DECISIONS | Trace first useful damage after the fork and test an earlier mastery price point against its sibling. |
| Storm Coil | OPEN_SCREEN_DENOMINATOR | Inspect when level three first becomes affordable and test the upgrade price on the same seeds. |
| Overload | OPEN_SCREEN_DENOMINATOR | Inspect when level three first becomes affordable and test the upgrade price on the same seeds. |
| Deep Freeze | FAIL_BRANCH_DECISIONS | Trace first useful damage after the fork and test an earlier mastery price point against its sibling. |
| Napalm | FAIL_BRANCH_DECISIONS | Trace first useful damage after the fork and test an earlier mastery price point against its sibling. |
| Cluster | FAIL_BRANCH_DECISIONS | Trace first useful damage after the fork and test an earlier mastery price point against its sibling. |
| Quartermaster | OPEN_TRANSACTION_MISMATCH | Preregister a common affordable transaction site or record the first common site after divergence, then replay the affected seeds. |
| Scrap Dealer | OPEN_TRANSACTION_MISMATCH | Preregister a common affordable transaction site or record the first common site after divergence, then replay the affected seeds. |
| Apprentice | OPEN_TRANSACTION_MISMATCH | Preregister a common affordable transaction site or record the first common site after divergence, then replay the affected seeds. |
| Master Smith | OPEN_TRANSACTION_MISMATCH | Preregister a common affordable transaction site or record the first common site after divergence, then replay the affected seeds. |


## Combat and decision fixtures

| Map | Seed | Cleared | Wave 1 leaks | Wave 5 Shieldbearer kills | Lives | Replay |
| --- | --- | --- | --- | --- | --- | --- |
| [Mill Stream](../balance/pack-d/fixtures/mill_stream.tsv.gz) | 0 | 4 | 0 | 0 | 11 | IDENTICAL |
| [Old Crossroads](../balance/pack-d/fixtures/old_crossroads.tsv.gz) | 1 | 4 | 0 | 0 | 20 | IDENTICAL |
| [Frozen Lake](../balance/pack-d/fixtures/frozen_lake.tsv.gz) | 0 | 5 | 0 | 6 | 20 | IDENTICAL |
| [Twin Passes](../balance/pack-d/fixtures/twin_passes.tsv.gz) | 1 | 5 | 0 | 6 | 20 | IDENTICAL |

The signed high-bit draw vectors are pinned to the original stat manifest. Seed 0 draws omens 5,0 and seed 2^56 draws 4,1 under the same floor-one door fields. [Ordered draw vectors](../balance/pack-d/draw-vectors.tsv)

Each fixed trace includes spawns, health and shield changes, targets, impacts, range changes, escapes, purchases and wallet balances. Four level-one Ballistas supply 94.55 raw DPS and 3.64 shots/s against 68.75 incoming Goblin HP/s and 3.75 hits/s required. On floor 5, 568 HP plus 262 shield requires eight 104-damage hits before refill. The Colossus family weighs 9,760 HP. The Giant froze only the Standard at distance 2.5 from tick 420 through 569. Its personal clock and aura resumed on 570. [Opening and shield arithmetic](../balance/pack-d/fixtures/fixed-map-arithmetic.tsv) · [Boss events](../balance/pack-d/fixtures/boss-fixtures.tsv)

On seed 0 the competent Knight cleared both Mill Stream branches. Champions paid 11 shards, including two for the omen and three for the kills. Calm paid six. The separate fourth kill left the kill award at three. The camp fork bought its 14-shard blueprint from 17, then rerolled for three. The purchased slot stayed sold. [Door settlements](../balance/pack-d/fixtures/champions-summary.tsv) · [Per-wave Champions](../balance/pack-d/fixtures/champions-waves.tsv) · [Camp cards and wallets](../balance/pack-d/fixtures/camp.tsv)

The Warden scoring fixture recorded 800 points for 40 previously killed Imps and 960 score-only points for eight living and forty queued scheduled Imps. The two escaped Imps contributed zero. A summoned Wraith killed under Tithe left 190 eligible gold and four savings shards. The stored outgoing Lone Watch bolt hit for 31.2 after adjacency changed. Isolated Napalm retained 108 shell damage and a 14.4/s patch. A phased Wraith refused Plague transfers on ticks 120 and 191, accepting the new dose on tick 192.

## Affordable standalone summit

Knight/Calm seed 0 entered with 20 lives, three blueprints, 990 gold and zero relics. The normal route, both escort lanes and all six waves were active. The run had 249 kills, 1 escapes and one floor settlement. The cash identity was **990 + 105 early-call gold + 1079 kill gold + 255 wave gold − 2060 paid = 369**. It ended with 19 lives, 20 shards and score 15690. The replay reproduced the event ledger. [Full event trace](../balance/pack-d/fixtures/summit-standalone.tsv.gz) · [Every input and purchase](../balance/pack-d/fixtures/summit-summary.tsv)

| Wave | Purchases in order with gold paid | Wallet after clearance |
| --- | --- | --- |
| 1 | build BOMBARD 8 4 (110), upgrade 8 4 (55), upgrade 8 4 (65), master 8 4 CLUSTER (75), build TESLA_COIL 14 4 (80), upgrade 14 4 (60), upgrade 14 4 (90), master 14 4 OVERLOAD (110), build TESLA_COIL 12 7 (80), upgrade 12 7 (60), upgrade 12 7 (90), master 12 7 OVERLOAD (110), build BOMBARD 14 7 (110) | 75 |
| 2 | upgrade 14 7 (55), upgrade 14 7 (65), master 14 7 CLUSTER (75) | 71 |
| 3 | build TESLA_COIL 10 4 (80), upgrade 10 4 (60), upgrade 10 4 (90) | 70 |
| 4 | master 10 4 OVERLOAD (110), build TESLA_COIL 7 4 (80), upgrade 7 4 (60) | 98 |
| 5 | upgrade 7 4 (90), build VENOM_SPIRE 7 3 (75), upgrade 7 3 (30), upgrade 7 3 (35), fuse 7 4 7 3 (60) | 119 |
| 6 | Held | 369 |

| Tick | Warden event | Tower | Position | HP |
| --- | --- | --- | --- | --- |
| 7942 | spawn | — | (0.000, 1.000) | 2200.000 |
| 8315 | enter | BOMBARD@8,4 | (2.805, 1.000) | 2149.478 |
| 8764 | enter | ARC_BLIGHT@7,4 | (6.000, 1.173) | 2110.978 |
| 8867 | enter | TESLA_COIL@10,4 | (6.000, 1.945) | 2110.978 |
| 9157 | warden-phase-two | — | (6.000, 3.573) | 1021.533 |
| 9362 | exit | BOMBARD@8,4 | (6.890, 5.000) | 211.006 |
| 9458 | enter | TESLA_COIL@12,7 | (7.970, 5.000) | 51.831 |
| 9492 | enter | BOMBARD@14,7 | (8.353, 5.000) | 13.898 |
| 9504 | death | TESLA_COIL@12,7 | (8.476, 5.000) | 0.000 |

At six tiles of travel the two route positions were (6,1) and (6,10), at √13 and √40 tiles from the Railgun at (8,4). Its 4.5-tile disk contains the first point. Route 0 died at (8.429,5) on tick 1706. The route-1 override died at (11.00825,6) on tick 2100. [Placement shots, HP, exits and per-source damage](../balance/pack-d/fixtures/warden-events.tsv) · [Route 0](../balance/pack-d/fixtures/placement-0.tsv.gz) · [Route 1](../balance/pack-d/fixtures/placement-1.tsv.gz)

The lowest winning main competent Knight seed was 0. It entered Spire Gate through Horde door 2 with 38 lives, 5 shards, 990 gold and 23 relics. It spent 2571 gold on the summit. The Warden died on route 0 at (3.3573,1.0000). Final score was 91350 with 41 lives and 36 shards. [Door, inventory and result](../balance/pack-d/fixtures/winning-summit-summary.tsv) · [Purchases](../balance/pack-d/fixtures/winning-summit-purchases.tsv) · [Warden range trace](../balance/pack-d/fixtures/winning-warden.tsv) · [Full winning summit](../balance/pack-d/fixtures/winning-summit.tsv.gz) · [Ten-floor commands](../balance/pack-d/fixtures/winning-run-commands.tsv.gz)

## Fixture updates for the design document

The [original rule checks](../balance/pack-d/baseline-fixtures/original-rule-checks.tsv) retain the v2.8 baseline arithmetic. The [fixture expectations](../balance/pack-d/stat-manifests/fixture-expectations.tsv) separate those inputs from the release candidate. The [ledger index](../balance/pack-d/fixture-ledger-index.tsv) identifies each evidence set. The fixed bot rankings use the original reference inputs. Candidate combat examples that use current purchase prices, damage or enemy health should use these values.

| Fixture or table | Updated arithmetic |
| --- | --- |
| §3 and §5.1 | Raider base 110 → 190. Warden 4,500 → 2,200, phase threshold 2,250 → 1,100. Ordinary floor gold 240 + 30(f−1) → 405 + 65(f−1). Floor 5 starts at 665, floor 10 at 990. |
| §4 tower and mastery tables | Ballista L2/L3 38/52 → 76/104. Repeater L3 deals 62.4 and Siege Bolt 156 before defenses. Tesla cooldown 48 → 23 ticks before bonuses, range 2.5/2.75/3 → 4/4.25/4.5. Beacon range 2/2.25/2.5 → 3/3.25/3.5. |
| §4.3 damage examples | Keep literal 52-damage worked examples for shield/armor arithmetic. For a tuned level-3 Ballista use 104. At +10% vulnerability 114.4 enters a shield. At +10% against armor 3 the hit removes 111.1. The 53.9 Raider result uses a 52 raw hit. With Whetstone and 120 shield, 208 clears shield and reaches HP for 88 on the first shot. The following unmodified shot deals 104. |
| §4.3 shared-input wallet | Either purchase order pays 30 and leaves 405 + 30 − 60 = 375 on the candidate, and the original-stat fixture leaves 210. First combat shots still occur on ticks 0 or 66. |
| §4.1 and §5.1 cost / refund examples | Beacon and Venom upgrades 55/85 → 30/35. Bombard upgrades 85/130 → 55/65 and either mastery 140 → 75. A fully paid Brittle now costs 235, returns 164 in combat, and costs 71 net to rebuild. |
| §5.4 camp | Common/uncommon/rare relics now cost 8/15/24. Blueprint → reroll wallet still reads 17 → 3 → 0. |
| §11.2 fixed shield wave | Eight actual tuned L3 hits in place of 16 reference hits. Opening L1 remains 26. |
| §11.3 summit ledger | 905 theoretical kill gold and 200 in five wave awards give 2,095 gold before wave 6 from ordinary 990, excluding early calls. Isolated placement board costs 1,365 (two Railguns at 465, Brittle 235, Venom 140, Ballista 60), leaving 730 of the theoretical 2,095. Railgun singles remain 64.55/90.36 and 68.18/95.45 DPS. The unarmored L3 parents reach about 167.59 single-target DPS with tick rounding. Actual live six-wave purchases and source outcomes appear above. |

## Verification and outstanding release work

The campaign ends with `ALL TESTS PASSED` and climb with `ALL CLIMB TESTS PASSED`. The four Pack D combat gates passed. They cover production-loop/headless input parity (including seed −1), Warden victory and gate defeat including a simultaneous lethal ordinary escape, exactly-once settlement and the affordable six-wave summit replay. The climb suite exercises the new rules, replay boundaries and scripted players. The 2× input ledgers for [build then call](../balance/pack-d/fixtures/build-then-call-game-loop.tsv) and [call then build](../balance/pack-d/fixtures/call-then-build-game-loop.tsv) match their headless counterparts. The [terminal outcomes](../balance/pack-d/fixtures/terminal.tsv) and [settlements](../balance/pack-d/fixtures/settlement.tsv) record the two Warden exits and the single award. C92 checks the five independent [draw streams](../balance/pack-d/draw-vectors.tsv) and all eight floor-1 patterns. [Fixture replay hashes](../balance/pack-d/fixtures/replay-digests.tsv) identify the compared transcripts.

For the lead’s M4 release decision, the packaged desktop/browser smoke, persisted rank prompt through the shipping interface and human timing remain open. The shared store ranks on score, floors and earlier entry and exposes `qualifies(score, floors)`. This checkout’s result panel still checks score alone for its prompt. The UI integration should use that predicate and display the effective run seed. No release cutoff or reserved tester window was supplied. A qualified v2.8 fallback requires the four combat gates, shipping-interface progression and the difficulty ladder, all on the selected bundle hash. Five of the six mandatory checks passed for the headless candidate. The shipping-interface check has insufficient evidence, so release is blocked under §9. The [gate register](../balance/pack-d/release-gates.tsv) records the tested headless identity and the status of each check. The retained [combat checkpoint JAR](../balance/pack-d/combat-checkpoint.jar) has SHA-256 `05d56a4002947ae4f827f861bbff16cc7c3eacc0e5fc3badf99ca154025e785a`. Its [manifest](../balance/pack-d/fixtures/combat-checkpoint.tsv) includes all eighteen independently reproduced candidate ledgers. The checkpoint uses its SHA-256 identifier.

Door choice records use the pre-entry stamp required by §4.3. A living Warden crossing the gate retains the displayed lives. For economic forks with different transaction identities, the verdict remains open. The eight tuning rounds include the superseded v2.5 pilot. Tuning ended at the iteration limit.

## Open questions and deviations

The human test window and shipping bundle hash remain open. Under §9 the shipping-interface gate and human timing have insufficient evidence. The two human targets apply to the same won attempts on distinct seeds. The signed release decision also needs the shipping interface on the hash that passed the difficulty ladder. All eight permitted numerical tuning rounds were complete before v2.8 arrived. We froze the numbers, replayed the final policy and measured the resulting candidate again. See the option tables for every measured failure and both referral screens’ sample gaps.

## Changed files

Every path below is relative to the repository. The evidence directory also contains the frozen tables, seed-level cohorts, adoption and branch ledgers, verification manifests and replayable combat fixtures linked above.

| Source directory | Files |
| --- | --- |
| src/towerdefense | Main.java |
| src/towerdefense/climb | ClimbConfig.java |
| src/towerdefense/climb/run | CampRerollCheck.java, ClimbLaunch.java, ClimbRun.java, DrawVectorChecks.java, RunCommands.java, RunConfig.java |
| src/towerdefense/climb/sim | BalanceRun.java, BoardValue.java, BuildIdentity.java, ChampionDoorCheck.java, DefaultTargetChecks.java, FixedMapChecks.java, FrozenSupport.java, FrozenTable.java, OptionSample.java, PairVerdict.java, PairedRuns.java, PolicyChecks.java, ReferenceEncounter.java, ReferenceGenerator.java, ReferenceRankings.java, ReferenceState.java, ReferenceValues.java, ReleaseFixtureChecks.java, ResultReplayChecks.java, RoadFootprints.java, ScreenPolicy.java, ShopHoldChecks.java, ShopMove.java, ShopPolicy.java, SupportField.java, SupportGenerator.java, TransactionProbe.java, Trial.java, WaveValues.java, WinnerSummit.java |
| src/towerdefense/climb/tower | Bolt.java, ClimbAuras.java, ClimbTower.java, ClimbTowerConfig.java, ClimbWeapons.java |
| src/towerdefense/core | ClimbEconomy.java, GameListener.java, Modifier.java, TowerActions.java, WaveManager.java, World.java, WorldCombat.java |
| src/towerdefense/entity | GameObjectManager.java |
| src/towerdefense/entity/enemy | BossFixtureChecks.java, EnemyHealth.java, EnemyStatus.java, WalkingEnemy.java |
| src/towerdefense/io | ClimbHighScoreStore.java, ClimbScore.java |
| src/towerdefense/test | BalanceExampleChecks.java, BalanceRankChecks.java, BattleLedger.java, BattleRevisionChecks.java, BoundaryEvidence.java, ClimbCombatChecks.java, ClimbScoreChecks.java, ClimbSimulation.java, CombatBoundaryChecks.java, CommerceChecks.java, FiringSnapshotChecks.java, FloorBoundaryChecks.java, PurchaseOrderChecks.java, RelicChecks.java, ReplayChecks.java, ResolverChecks.java, RunChecks.java, SummitBattleChecks.java, SummitEvidence.java, SummitReplay.java, TowerChecks.java, TowerLevelChecks.java, WardenPlacementChecks.java, WeaponChecks.java |

The written report is `docs/climb-balance-report.md`. The [artifact manifest](../balance/pack-d/manifest-sha256.tsv) lists the tables, transcripts and retained checkpoint by path and digest. The [rules snapshot](../balance/pack-d/rules-v2.8.md.gz) pins the text used for the final cohort.
