# Tower Climb balance report

**Pack D2 retains the v2.9 game numbers from `climb-fallback-1`.** Six numerical trials ran. Trial 6 passed the ladder and four of the eight disputed combat rows, but failed the integrated door-quote check. The retained configuration passes the difficulty ladder, all four mandatory combat gates and all four assertion-enabled programs. The four economic verdicts each rest on 30 matched uses. Across 52 individual options, 33 passed, 9 failed and 10 have insufficient evidence. The 53rd row is the Standard aggregate.

## Method

The source specification is **v2.9**, SHA-256 `1b56e5f29a645904901d46ef11d22bdb0645dcf0a8cb2dba55c84ae8a31e77c0`. The retained release-candidate stat manifest is `6335d6311bd44044d9bfe645ac96ccd76cf67f7eaf421f995ee151bf25aac849` and the loaded numeric classes have SHA-256 `642a57ec2c62b11dc62917e74ab9ea254bc15b2282fbdc4a5ec2f3cea417d667`. The main cohort uses seeds 0–199 for each player and difficulty. Eight workers ran each numerical trial. The retained build rerun used five workers. Runs advance independently at 60 ticks/s and submit recorded commands. [Release-candidate numbers](../balance/pack-d/stat-manifests/release-candidate.tsv) · [Ordered main runs](../balance/pack-d2/main.tsv.gz)

The naive player takes Calm, buys Ballistas and follows the fixed free choices. The competent player follows the published opening, footprint and gain-per-gold rules, including boss weights, Banner receiver credit and roster/placement ties. The compiled policy digest is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. The frozen 650-cell action-value table has SHA-256 `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055`. [Action values](../balance/pack-d/reference.tsv) · [Support calibration](../balance/pack-d/support.tsv)

For each disputed option, use the first 30 distinct eligible seeds, in ascending order. Reach the first legal affordable opportunity by replaying the same policy, seed and choices in both branches. Force the option in one branch. In the other, choose the highest-ranked legal alternative and hold the declined option at every equivalent site and parent order through the next wave, separately for each Standard carrier. Rank placements by estimated gain per gold, then by the frozen normal action, roster, row and column tie breaks. A reward fork takes the card or chooses the next card in normal priority order. With no alternative, skip a free pick or retain the shop funds. Resume the reference policy.

Compare win, floor, waves cleared, fewer leaks, then lives. Combat ties stay tied. For an economic tie use lower net shards, then lower net gold after the scripted refunds, income and settlement. Each branch needs three decisions in its favour in 30 distinct pairs. A difference of seven or more whole-run wins fails. Tithe compares the plain and mastered Banner on the original tile through the floor and credits the tested Banner’s fee and income once. Each Standard holds its carrier board-wide in either parent order.

## Pack D2 paired-use registration

The first 30 eligible seeds and both alternatives remain fixed. The additional sparse-screen seed budget is 2200–4199 in ascending order. The normal stopping rule applies separately to each screen.

On the first floor after the economic fork, Quartermaster uses a Ballista on the first registered tile. Apprentice funds the same Ballista through level 3, then attempts Siege Bolt at its actual price. Master Smith prepares that Ballista and an adjacent level-3 Tesla Coil, then attempts Railgun with the Ballista as the destination. The pairs of sites (Ballista first) are Greenwood (12,6)/(13,6), Frostpass (16,4)/(15,4), Cinderlands (14,6)/(14,7), and Summit (7,4)/(8,4). They are legal on both maps of each act. Selection maximized minimum road coverage across the two weapons and the act maps, then summed coverage, then preferred the earliest row and column. Funding uses the actual opening wallet. The purchase ledger distinguishes preparation, a funded use and a hold at the quoted fee. The ordinary recorded policy resumes after the intervention. Scrap Dealer keeps the original first eligible paid attacker, refund check, maximum footprint and row/column ties. Both branches retain their ordinary door choices.

For the Scrap Dealer matched-use run, reserve the first countdown to establish the sale inventory. Build a Chill Beacon on the second registered tile, a fully paid Ballista on the first and a Tesla Coil on the act’s reserve tile, then upgrade the Coil to level 2. The reserve tiles are (7,3), (15,7), (11,5) and (9,4), chosen for Tesla coverage across the act maps. Reserve the full Ballista replacement price. Spend surplus on the Coil’s last upgrade, then Beacon upgrades in level order, and bank the balance for the first later countdown. The Ballista is the only fully paid level-1 attacker. Use the normal footprint ranking for its replacement at the time of sale, then resume ordinary purchases. This measures one funded redeployment independently of the alternative relic’s effect on the opening shopping list.

The prescribed purchase preparations are exclusive to the economic forks. Each uses normal prices, funds and recorded commands. The frozen opening queue resumes with its next unconsumed item. In the Scrap Dealer pilot on trial 3, banking all remaining gold left 28 matched uses and one mismatched pair. The registered reserve and defensive upgrades preceded the final forks. The main and supplemental players ran the ordinary opening.

## Main cohort

| Player | Difficulty | Wins | Median floor | Target | Verdict | Median minutes per win |
| --- | --- | --- | --- | --- | --- | --- |
| naive | Squire | 28/200 (14%) | 5.0 | Descriptive | — | 21.33 |
| naive | Knight | 2/200 (1%) | 4.0 | <5%, median floor 4–6 | passed | 19.79 |
| naive | Warlord | 0/200 (0%) | 2.0 | Descriptive | — | — |
| competent | Squire | 156/200 (78%) | 10.0 | 75–90% | passed | 18.70 |
| competent | Knight | 92/200 (46%) | 10.0 | 40–65% | passed | 19.80 |
| competent | Warlord | 43/200 (21.5%) | 4.0 | 10–30% | passed | 20.66 |

The retained 1,200-run batch took **243.284 s**. Its outcome, timings, choices, policy, numeric digest and stat manifest matched all 1,200 accepted rows field-for-field. A second full run on the final source produced the identical D2 TSV in 193.845 s. The document-version column advanced from v2.8 to v2.9. The fresh 200–2199 expansion reproduced all 2,000 accepted rows on the same comparison. The two 2,000-run supplemental batches took 576.425 s and 457.461 s respectively while sharing the host. [4,000 supplemental runs](../balance/pack-d2/supplemental.tsv.gz)

### Active combat time

Median active seconds among runs entering each floor. The competent Knight win median meets the 30-minute ceiling. Human Knight timings remain open for the 25–35 minute total and the 8–12 minute choice-screen median.

| Player | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| naive Squire | 55.95 | 62.71 | 72.73 | 118.03 | 202.35 | 131.33 | 116.52 | 127.78 | 120.75 | 139.68 |
| naive Knight | 64.48 | 64.37 | 72.16 | 130.35 | 240.00 | 73.23 | 123.87 | 133.49 | 131.50 | 39.03 |
| naive Warlord | 71.82 | 65.12 | 74.59 | 69.58 | 241.28 | 44.80 | 135.85 | 42.22 | — | — |
| competent Squire | 81.43 | 70.12 | 78.73 | 106.58 | 154.50 | 137.77 | 115.46 | 119.98 | 94.17 | 140.90 |
| competent Knight | 77.79 | 71.28 | 83.58 | 118.02 | 163.93 | 146.92 | 118.61 | 127.72 | 98.24 | 148.07 |
| competent Warlord | 70.32 | 74.62 | 82.23 | 114.03 | 183.91 | 142.00 | 119.33 | 131.23 | 101.83 | 152.10 |

## Pack D tuning history

The design was v2.7 at the start of this handoff. The archived checkpoint contains its rules, executable, full report, 990 paired comparisons and a replay of every historical numeric candidate under the same v2.7 reference player. Its final competent Squire result was 149/200. The accepted v2.8 cohort supplied the control for D2. [Frozen v2.7 checkpoint](../balance/pack-d-v2.7-checkpoint.zip)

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

## Pack D2 tuning history

Every row below used a complete 1,200-run cohort and eight paired comparisons of 30 seeds each. The first four proposals are independent changes from v2.9. Trials 5 and 6 each start from trial 3. Figures are wins per 200, ordered Squire / Knight / Warlord. Each trial directory contains its full numerical manifest, cohort and both branches’ actions. Trial 1 used the inherited v2.8 runner label while testing the v2.9 source numbers. [Trial evidence](../balance/pack-d2/iterations/)

| Trial | Numbers changed | Naive | Competent | Disputed options passing | Seconds |
| --- | --- | --- | --- | --- | --- |
| 1 | Ballista upgrades 45/70 → 35/55 gold, Tesla interval .38 → .40 s, Venom build 75 → 70 gold, Deep Freeze interval 6 → 4 s, Siege Bolt interval 1.4 → 1.15 s, Bombard masteries 75 → 50 gold. | 28 / 2 / 0 | 115 / 61 / 40 | Ballista, Tesla Coil | 37.457 |
| 2 | Ballista L2/L3 damage 76/104 → 80/112, Tesla L1 damage 14 → 13, Venom dose 8/12/17 → 12/16/22 per second, Siege Bolt interval 1.4 → 1.1 s, Deep Freeze 6 → 3 s, Cluster factor .55 → .85, Napalm 12 → 24/s, Bombard masteries 75 → 45 gold. | 28 / 2 / 0 | 177 / 116 / 62 | Ballista, Venom Spire, Deep Freeze | 40.498 |
| 3 | Ballista L2 damage 76 → 80, Tesla interval .38 → .40 s, Venom dose 8/12/17 → 12/16/22 per second, Siege Bolt interval 1.4 → 1.05 s, Ballista masteries 90 → 45 gold, Deep Freeze interval 6 → 3 s, Cluster factor .55 → .85, Napalm 12 → 24/s, Bombard masteries 75 → 35 gold and Bombard upgrades 55/65 → 40/40 gold. | 28 / 2 / 0 | 181 / 129 / 63 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 85.136 |
| 4 | Ballista L2 damage 76 → 80, Tesla interval .38 → .40 s, Venom dose 8/12/17 → 10/14/19 per second, Siege Bolt factor 1.5 → 2.25, Ballista masteries 90 → 60 gold, boss pulse freeze .4 → .8 s, Bombard build 110 → 95 gold, Cluster factor .55 → .70, Napalm 12 → 20/s, Bombard masteries 75 → 50 gold. | 28 / 2 / 0 | 150 / 70 / 28 | Ballista, Tesla Coil, Venom Spire | 79.529 |
| 5 | From trial 3, Treant HP 2,400 → 3,400, Ballista masteries 45 → 80 gold, Deep Freeze interval 3 → 4 s. | 28 / 2 / 0 | 181 / 129 / 63 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 100.427 |
| 6 | From trial 3, enemy HP multiplier .85 → .88 on Squire and 1.20 → 1.25 on Warlord. | 12 / 2 / 0 | 175 / 129 / 55 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 145.926 |

The Ballista and Venom take branches originally lost too often. Trials raised their damage or reduced their costs. Tesla’s take branch won too often, so the trials reduced its first hit or slowed its cadence. Cheaper Bombard upgrades brought its Standard fork forward, with three distinct gameplay decisions on each side in trials 3, 5 and 6. The late masteries often cleared the same wave with the same leaks and lives. Different spending or clear times do not decide a combat fork.

Trials 1 and 4 missed the competent Knight band. Trial 2 exceeded the Warlord ceiling by two wins. Trials 3 and 5 exceeded the Squire and Warlord ceilings by one and three wins respectively. Trial 6 won 175/129/55, but its 1.25 Warlord multiplier gives 185.625% HP and shield with Giant’s Rime and Thick Hides. The integrated quote fixture requires 178.2%, the product of 1.20 × 1.10 × 1.35. The release priority and six-trial cap select the accepted v2.9 numbers.

## Option adoption and forks

Each cell under a cohort gives taker wins/takers and decliner wins/decliners. Their denominators sum to the distinct eligible runs. Supplemental counts use an ascending prefix for each option until there are 30 eligible wins, 30 takers and 30 decliners or the list ends. A paired verdict and a short screen are recorded separately below. Winner adoption outside 10–80% or an absolute win-rate gap of at least 20 percentage points refers a choice to a fork. Main and expanded checks are independent. Referred and previously disputed options use the first 30 eligible seeds. In the decision column, the three pairs are take/hold counts for exclusive run wins, other gameplay wins and spend-only decisions. The aggregate counts each run once. [Screen and fork counts](../balance/pack-d2/paired-summary.tsv) · [Branch transactions and terminal outcomes](../balance/pack-d2/pairs.tsv.gz)

Run the following from the repository root with Java 21. The last argument retains the original disputed options in addition to the two current referral screens. The supplemental run can also be split after seed 2199 and concatenated with one header.

```sh
javac -d bin $(find src -name '*.java')
java -ea -cp bin towerdefense.test.HeadlessSimulation
java -ea -cp bin towerdefense.test.ClimbSimulation
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbUiChecks
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney
java -Xmx1600m -cp bin towerdefense.climb.sim.BalanceRun all all 0 199 5 > main.tsv
java -Xmx1600m -cp bin towerdefense.climb.sim.BalanceRun competent knight 200 4199 5 > supplemental.tsv
suspects=$(awk -F '\t' 'NR > 1 && $18 > 0 {print $1}' balance/pack-d/paired-summary.tsv | paste -sd, -)
java -Xmx1600m -cp bin towerdefense.climb.sim.PairedRuns main.tsv supplemental.tsv pairs.tsv 7 "$suspects"
```

| Option | Main | Supplemental | Winning picks / eligible wins | Forks | Take/hold decisions | Verdict |
| --- | --- | --- | --- | --- | --- | --- |
| Ballista | 92/200 · 0/0 | 1784/4000 · 0/0 | 1876/1876 | 30 | 1/9 · 6/9 · 4/1 | failed · win gap |
| Tesla Coil | 92/178 · 0/22 | 11/31 · 0/8 | 103/103 | 30 | 11/1 · 12/4 · 0/2 | failed · win gap |
| Chill Beacon | 92/184 · 0/16 | 65/132 · 0/14 | 157/157 | 30 | 6/2 · 8/4 · 6/4 | passed |
| Bombard | 92/129 · 0/26 | 3/8 · 0/4 | 95/95 | 30 | 2/2 · 4/2 · 5/7 | passed |
| Venom Spire | 78/156 · 14/17 | 61/113 · 10/13 | 139/163 | 30 | 1/8 · 2/7 · 5/5 | failed · win gap |
| War Banner | 92/151 · 0/12 | 174/284 · 0/18 | 266/266 | 30 | 1/0 · 2/8 · 5/8 | passed |
| Railgun | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence |
| Siege Engine | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence |
| Arc Blight | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence |
| Cryo Mortar | 0/0 · 1/1 | 0/0 · 1/3 | 0/2 | 0 | — | insufficient evidence |
| Frostbite Spire | 0/0 · 2/3 | 0/0 · 57/71 | 0/59 | 30 | 0/0 · 0/1 · 7/6 | failed · branch decisions |
| Standard Ballista | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 4/4 | 0/4 | 0 | — | insufficient evidence |
| Standard Bombard | 0/0 · 92/94 | 0/0 · 1755/1856 | 0/1847 | 30 | 0/0 · 0/2 · 11/14 | failed · branch decisions |
| Standard Venom Spire | 0/0 · 0/0 | 1/1 · 4/6 | 1/5 | 0 | — | insufficient evidence |
| Standard | 0/0 · 92/94 | 1/1 · 1754/1857 | 1/1847 | 0 | — | aggregate |
| Siege Bolt | 0/0 · 23/38 | 0/0 · 411/728 | 0/434 | 30 | 0/0 · 1/0 · 7/0 | failed · branch decisions |
| Repeater | 6/11 · 17/27 | 12/19 · 44/69 | 18/79 | 0 | — | passed |
| Storm Coil | 0/0 · 0/0 | 0/0 · 3/5 | 0/3 | 0 | — | insufficient evidence |
| Overload | 0/0 · 0/0 | 3/5 · 0/0 | 3/3 | 0 | — | insufficient evidence |
| Deep Freeze | 2/3 · 61/107 | 13/24 · 1319/2052 | 15/1395 | 30 | 0/1 · 3/1 · 13/11 | failed · branch decisions |
| Brittle | 1/3 · 62/107 | 13/16 · 1319/2060 | 14/1395 | 30 | 0/0 · 3/6 · 10/10 | passed |
| Napalm | 82/87 · 10/30 | 0/0 · 0/0 | 82/92 | 30 | 0/0 · 0/0 · 5/5 | failed · branch decisions |
| Cluster | 92/109 · 0/8 | 309/347 · 0/22 | 401/401 | 30 | 0/0 · 0/0 · 5/6 | failed · branch decisions |
| Plague | 0/0 · 58/87 | 0/0 · 1115/1580 | 0/1173 | 30 | 0/2 · 3/4 · 13/5 | passed |
| Corrosion | 4/5 · 54/82 | 21/25 · 651/923 | 25/730 | 30 | 0/1 · 5/3 · 13/6 | passed |
| War Drums | 74/85 · 9/15 | 47/51 · 11/15 | 121/141 | 30 | 0/0 · 7/7 · 13/2 | passed |
| Tithe | 35/44 · 57/71 | 0/0 · 0/0 | 35/92 | 30 | 0/0 · 6/1 · 16/7 | passed |
| Whetstone | 90/127 · 2/44 | 0/0 · 0/0 | 90/92 | 30 | 5/0 · 13/6 · 3/2 | passed |
| Lone Watch | 90/138 · 2/38 | 0/0 · 0/0 | 90/92 | 30 | 3/3 · 7/10 · 2/2 | passed |
| Tight Ranks | 90/125 · 2/45 | 0/0 · 0/0 | 90/92 | 30 | 1/3 · 11/7 · 2/2 | passed |
| Quartermaster | 92/152 · 0/19 | 44/72 · 0/11 | 136/136 | 30 | 8/4 · 7/4 · 2/3 | passed |
| Scrap Dealer | 92/154 · 0/17 | 72/116 · 0/13 | 164/164 | 30 | 2/2 · 12/4 · 7/3 | passed |
| Early Bird | 92/151 · 0/17 | 85/136 · 0/13 | 177/177 | 30 | 6/0 · 8/8 · 0/8 | passed |
| Field Rations | 89/132 · 3/38 | 0/0 · 0/0 | 89/92 | 30 | 5/4 · 12/8 · 0/0 | passed |
| Ember Purse | 92/149 · 0/12 | 106/163 · 0/18 | 198/198 | 30 | 3/4 · 7/11 · 5/0 | passed |
| Barbed Bolts | 90/147 · 0/3 | 312/482 · 1/27 | 402/403 | 30 | 3/3 · 10/10 · 3/0 | passed |
| Conductor | 65/84 · 27/70 | 0/0 · 0/0 | 65/92 | 30 | 3/4 · 8/12 · 1/0 | passed |
| Wide Beacon | 72/87 · 19/66 | 0/0 · 0/0 | 72/91 | 30 | 3/7 · 8/5 · 3/3 | passed |
| Heavy Powder | 72/83 · 19/45 | 0/0 · 0/0 | 72/91 | 30 | 2/1 · 7/8 · 2/8 | passed |
| Lingering Venom | 66/80 · 24/48 | 0/0 · 0/0 | 66/90 | 30 | 3/5 · 9/5 · 1/4 | passed |
| Gilded Banner | 65/73 · 25/52 | 0/0 · 0/0 | 65/90 | 30 | 4/4 · 6/10 · 4/1 | passed |
| Apprentice | 88/130 · 4/29 | 1/4 · 0/1 | 89/93 | 30 | 5/2 · 4/9 · 4/5 | passed |
| Master Smith | 85/125 · 6/29 | 0/0 · 0/1 | 85/91 | 30 | 3/1 · 16/5 · 2/3 | passed |
| Executioner | 79/101 · 6/13 | 71/79 · 8/17 | 150/164 | 30 | 0/3 · 9/7 · 3/3 | passed |
| Chain Reaction | 75/97 · 8/15 | 116/137 · 7/15 | 191/206 | 30 | 1/1 · 9/10 · 4/0 | passed |
| Overtime | 74/90 · 12/18 | 84/101 · 8/12 | 158/178 | 30 | 3/2 · 10/2 · 2/2 | passed |
| Second Wind | 75/98 · 6/19 | 88/106 · 6/11 | 163/175 | 30 | 4/0 · 9/8 · 1/4 | passed |
| Cartographer | 74/104 · 12/19 | 62/84 · 5/11 | 136/153 | 30 | 2/4 · 4/9 · 2/5 | passed |
| Glass Spire | 76/91 · 6/11 | 118/130 · 8/19 | 194/208 | 30 | 6/0 · 15/4 · 0/1 | passed |
| Treant Heart | 91/130 · 1/4 | 748/1064 · 0/26 | 839/840 | 30 | 5/4 · 12/9 · 0/0 | passed |
| Giants Rime | 92/148 · 0/2 | 1142/1811 · 8/28 | 1234/1242 | 30 | 3/7 · 6/8 · 1/2 | passed |

### Economic use

| Relic | Take uses/opportunities | Hold uses/opportunities | Matched identities | Decisions take/hold | Verdict |
| --- | --- | --- | --- | --- | --- |
| Quartermaster | 30/30 | 30/30 | 30 | 8/4 · 7/4 · 2/3 | passed |
| Scrap Dealer | 30/30 | 30/30 | 30 | 2/2 · 12/4 · 7/3 | passed |
| Apprentice | 30/30 | 30/30 | 30 | 5/2 · 4/9 · 4/5 | passed |
| Master Smith | 30/30 | 30/30 | 30 | 3/1 · 16/5 · 2/3 | passed |

On seed 0 the opening Ballista at (12,6) cost 0/60 gold. Selling the Ballista at (16,4) returned 60/42, and each branch paid 60 to rebuild at (4,3). Siege Bolt at (16,4) cost 45/90. Railgun at (16,4) with the partner at (15,4) cost 0/60. Amounts are take/hold. The complete comparisons include later spending, refunds, leaks, lives and terminal outcomes.

### Sparse evidence

Counts below cover each option’s expanded population. The last column records short screens separately from paired outcomes. [Expanded screen status by option](../balance/pack-d2/paired-summary.tsv)

| Option | Eligible wins through 2199 | Expanded eligible runs | Expanded eligible wins | Takers | Decliners | Forks | Short screens · verdict |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Ballista | 982 | 4200 | 1876 | 4200 | 0 | 30 | insufficient evidence (decliners) · failed |
| Railgun | 0 | 0 | 0 | 0 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Siege Engine | 0 | 0 | 0 | 0 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Arc Blight | 0 | 0 | 0 | 0 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Cryo Mortar | 1 | 4 | 2 | 0 | 4 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Frostbite Spire | 26 | 74 | 59 | 0 | 74 | 30 | insufficient evidence (takers) · failed |
| Standard Ballista | 0 | 0 | 0 | 0 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Standard Tesla Coil | 0 | 0 | 0 | 0 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Standard Chill Beacon | 2 | 4 | 4 | 0 | 4 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Standard Bombard | 968 | 1950 | 1847 | 0 | 1950 | 30 | insufficient evidence (takers) · failed |
| Standard Venom Spire | 4 | 7 | 5 | 1 | 6 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Standard | 968 | 1952 | 1847 | 1 | 1951 | 0 | insufficient evidence (takers) · aggregate |
| Siege Bolt | 212 | 766 | 434 | 0 | 766 | 30 | insufficient evidence (takers) · failed |
| Storm Coil | 2 | 5 | 3 | 0 | 5 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Overload | 2 | 5 | 3 | 5 | 0 | 0 | insufficient evidence (wins, takers, decliners) · insufficient evidence |
| Deep Freeze | 733 | 2186 | 1395 | 27 | 2159 | 30 | insufficient evidence (takers) · failed |
| Brittle | 733 | 2186 | 1395 | 19 | 2167 | 30 | insufficient evidence (takers) · passed |
| Plague | 599 | 1667 | 1173 | 0 | 1667 | 30 | insufficient evidence (takers) · passed |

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

Knight/Calm seed 0 entered with 20 lives, three blueprints, 990 gold and zero relics. The normal route, both escort lanes and all six waves were active. The run had 249 kills, one escape and one floor settlement. The cash identity was **990 + 105 early-call gold + 1079 kill gold + 255 wave gold − 2060 paid = 369**. It ended with 19 lives, 20 shards and score 15690. The replay reproduced the event ledger. [Full event trace](../balance/pack-d/fixtures/summit-standalone.tsv.gz) · [Every input and purchase](../balance/pack-d/fixtures/summit-summary.tsv)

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

## Release gates and open work

The retained build preserves all 28 previous paired passes and Repeater’s screen pass. The original eight debts remain measured failures. Ballista, Tesla Coil and Venom Spire exceed the whole-run win-gap limit. Bombard Standard, Siege Bolt, Deep Freeze, Napalm and Cluster miss the three-gameplay-decisions-per-branch threshold.

The new Frostbite Spire sample grew from 26 to 59 eligible winners, with 0 takers and 74 decliners. That triggered a 30-seed fork. Holding won one gameplay comparison, taking won zero, and the other 29 tied. Its paired verdict is failed. Its observational taker win rate still has insufficient evidence. The other ten sparse choices are individually identified in the table above. The final experiment compared 1,230 pairs in 379.34 wall-clock seconds using seven workers.

The campaign suite, climb suite, headless interface checks and headless shipping journey ran with assertions. The journey reached floors 1–10 and verified the qualifying score across a restart. The production-loop/headless input ledgers replayed identically. The Warden kill and living-gate defeat, exactly-once settlement and affordable six-wave Knight/Calm win passed on the retained numbers. [Fresh fixture verification](../balance/pack-d2/fixture-verification.tsv) · [Both terminal outcomes](../balance/pack-d/fixtures/terminal.tsv) · [Settlement ledger](../balance/pack-d/fixtures/settlement.tsv)

For the next numeric pass, start from trial 3’s tower changes. Keep the door quote fixture and difficulty multipliers synchronized before retesting. For Siege Bolt compare line pierce against single-target boss damage on the first affordable wave. For Napalm and Cluster, inspect the first eligible fork’s enemy spacing and positions at impact. For Deep Freeze, compare pulse arrival against leaks on both lanes. Budget sparse hybrid investigations around the level-three parents and their adjacency. Each candidate still needs the main ladder, full option screen and the independent interface gate.

Human total and choice-screen timings remain open pending wins on two distinct seeds. The release data here concern the measured checkout. The lead retains the signed bundle decision.

## Numbers changed since design v2.9

The retained game uses the v2.9 numbers. There are zero numerical changes to synchronize. The six trial manifests above preserve every proposed change.
