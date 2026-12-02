# Tower Climb balance report

**Pack D3 adopts D2 trial 6.** The Warlord door quote now follows the difficulty multiplier. All ladder and mandatory combat gates passed. Across 52 individual options, 34 passed, 8 failed and 10 have insufficient evidence. The 53rd row counts Standard carriers together.

## Method

Design v2.9, SHA-256 `1b56e5f29a645904901d46ef11d22bdb0645dcf0a8cb2dba55c84ae8a31e77c0`. Each main cohort comprises seeds 0–199 for both frozen players on all three difficulties. The candidate manifest is `94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123` and the compiled numbers digest is `932dd235c46e404d05cda8ba3aa4f9c18201dae211612e06ad04980f9b4b3d0e`. Each run submits recorded commands and advances at 60 ticks/s. [Candidate manifest](../balance/pack-d3/stat-manifests/release-candidate.tsv) · [Main runs](../balance/pack-d3/main.tsv.gz)

The naive player takes Calm, buys Ballistas and follows the fixed free choices. The competent player follows the published opening, footprint and gain-per-gold rules, including boss weights, Banner receiver credit and roster/placement ties. The compiled policy digest is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. The frozen 650-cell action-value table has SHA-256 `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055`. [Action values](../balance/pack-d/reference.tsv) · [Support calibration](../balance/pack-d/support.tsv)

For each disputed option, use the first 30 distinct eligible seeds, in ascending order. Reach the first legal affordable opportunity by replaying the same policy, seed and choices in both branches. Force the option in one branch. In the other, choose the highest-ranked legal alternative and hold the declined option at every equivalent site and parent order through the next wave, separately for each Standard carrier. Rank placements by estimated gain per gold, then by the frozen normal action, roster, row and column tie breaks. A reward fork takes the card or chooses the next card in normal priority order. With no alternative, skip a free pick or retain the shop funds. Resume the reference policy.

Compare win, floor, waves cleared, fewer leaks, then lives. Combat ties stay tied. For an economic tie use lower net shards, then lower net gold after the scripted refunds, income and settlement. Each branch needs three decisions in its favour in 30 distinct pairs. A difference of seven or more whole-run wins fails. Tithe compares the plain and mastered Banner on the original tile through the floor and credits the tested Banner’s fee and income once. Each Standard holds its carrier board-wide in either parent order.

## Paired-use registration

The first 30 eligible seeds and both alternatives remain fixed. D2 extended the seed budget through 4199. D3 extended it through 6199 before collecting the new samples. The normal stopping rule applies separately to each screen.

On the first floor after the economic fork, Quartermaster uses a Ballista on the first registered tile. Apprentice funds the same Ballista through level 3, then attempts Siege Bolt at its actual price. Master Smith prepares that Ballista and an adjacent level-3 Tesla Coil, then attempts Railgun with the Ballista as the destination. The pairs of sites (Ballista first) are Greenwood (12,6)/(13,6), Frostpass (16,4)/(15,4), Cinderlands (14,6)/(14,7), and Summit (7,4)/(8,4). They are legal on both maps of each act. Selection maximized minimum road coverage across the two weapons and the act maps, then summed coverage, then preferred the earliest row and column. Funding uses the actual opening wallet. The purchase ledger distinguishes preparation, a funded use and a hold at the quoted fee. The ordinary recorded policy resumes after the intervention. Scrap Dealer keeps the original first eligible paid attacker, refund check, maximum footprint and row/column ties. Both branches retain their ordinary door choices.

For the Scrap Dealer matched-use run, reserve the first countdown to establish the sale inventory. Build a Chill Beacon on the second registered tile, a fully paid Ballista on the first and a Tesla Coil on the act’s reserve tile, then upgrade the Coil to level 2. The reserve tiles are (7,3), (15,7), (11,5) and (9,4), chosen for Tesla coverage across the act maps. Reserve the full Ballista replacement price. Spend surplus on the Coil’s last upgrade, then Beacon upgrades in level order, and bank the balance for the first later countdown. The Ballista is the only fully paid level-1 attacker. Use the normal footprint ranking for its replacement at the time of sale, then resume ordinary purchases. This measures one funded redeployment independently of the alternative relic’s effect on the opening shopping list.

The prescribed purchase preparations are exclusive to the economic forks. Each uses normal prices, funds and recorded commands. The frozen opening queue resumes with its next unconsumed item. In the D2 Scrap Dealer pilot on trial 3, banking all remaining gold left 28 matched uses and one mismatched pair. The registered reserve and defensive upgrades preceded the final forks. The main and supplemental players ran the ordinary opening.

The expanded sample is a separate ascending prefix for each row, ending when it has 30 eligible wins, 30 takers and 30 decliners, or at seed 6199. Main and expanded screens both refer options to the paired test. The comparison also includes every option paired in D2 or referred on any gate-qualified D3 configuration, using the same suspect list across these candidates. [Supplemental runs](../balance/pack-d3/supplemental.tsv.gz) · [Both branches and commands](../balance/pack-d3/pairs.tsv.gz)

## Main cohort

| Player | Difficulty | Wins | Median floor | Target | Verdict | Median combat minutes per win |
| --- | --- | --- | --- | --- | --- | --- |
| naive | Squire | 12/200 (6%) | 4.0 | descriptive | descriptive | 21.38 |
| naive | Knight | 2/200 (1%) | 4.0 | <5%, median 4–6 | passed | 19.79 |
| naive | Warlord | 0/200 (0%) | 2.0 | descriptive | descriptive | — |
| competent | Squire | 175/200 (87.5%) | 10.0 | 75–90% | passed | 18.33 |
| competent | Knight | 129/200 (64.5%) | 10.0 | 40–65% | passed | 19.12 |
| competent | Warlord | 55/200 (27.5%) | 5.0 | 10–30% | passed | 20.33 |

The final checkout ran all 1,200 cases with eight workers in **34.374 seconds**. Its TSV matched the D2 trial-6 batch (145.926 s) and a four-worker D3 reproduction that shared the host with tuning jobs (1,209.007 s), byte for byte. The 6,000 supplemental runs took 2,697.280 s under concurrent load. The competent Knight median of 19.12 active minutes per win passes the 30-minute ceiling. Human Knight timings remain open for 25–35 minutes total and 8–12 minutes on choices. [Batch timings and TSV hashes](../balance/pack-d3/batch-timings.tsv)

### Median active combat seconds per entered floor

| Player | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| naive Squire | 63.37 | 62.71 | 73.77 | 137.02 | 215.20 | 130.26 | 116.28 | 127.00 | 123.61 | 71.00 |
| naive Knight | 64.48 | 64.37 | 72.16 | 130.35 | 240.00 | 73.23 | 123.87 | 133.49 | 131.50 | 39.03 |
| naive Warlord | 71.82 | 65.12 | 48.53 | 69.58 | 238.30 | 23.98 | — | — | — | — |
| competent Squire | 81.43 | 71.13 | 79.02 | 104.93 | 151.91 | 136.03 | 112.68 | 115.73 | 89.78 | 137.62 |
| competent Knight | 77.79 | 71.42 | 82.55 | 113.07 | 159.88 | 143.55 | 115.38 | 121.58 | 91.84 | 143.82 |
| competent Warlord | 70.87 | 75.37 | 82.82 | 119.57 | 181.62 | 135.92 | 118.82 | 124.12 | 94.10 | 140.87 |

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

Trials 1 and 4 missed the competent Knight band. Trial 2 exceeded the Warlord ceiling by two wins. Trials 3 and 5 exceeded the Squire and Warlord ceilings by one and three wins respectively. Trial 6 won 175/129/55, but its 1.25 Warlord multiplier gives 185.625% HP and shield with Giant’s Rime and Thick Hides. D2 retained v2.9 after its hard-coded quote check failed. D3 derives the expected Warlord quote from the difficulty multiplier. The product is 1.25 × 1.10 × 135% = 185.625%.

## Pack D3 tuning history

| Trial | Numerical change and parent | Naive S/K/W | Competent S/K/W | 30-pair passes in focused main screen | Batch seconds |
| --- | --- | --- | --- | --- | --- |
| 1 | From adopted D2 trial 6. Ballista upgrades 45/70 → 55/35 gold, Bombard build 110 → 90, ordinary pulse freeze 1.2 → .8 s, Frostbite reach 2.75 → 3.75 tiles and aura 12 → 30 HP/s, Cluster offset .8 → 1.25 tiles and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 124 / 69 / 24 | Cluster, Standard Bombard, Ballista, Tesla Coil, Venom Spire | 148.117 |
| 2 | From adopted D2 trial 6. Frostbite reach 2.75 → 4 tiles and aura 12 → 36 HP/s, ordinary pulse freeze 1.2 → .9 s, Cluster offset .8 → 1.25 and Napalm radius 1.1 → 1.5 tiles, Siege Bolt factor 1.5 → 2 and Banner build 90 → 75 gold. | 12 / 2 / 0 | 179 / 126 / 50 | Ballista, Tesla Coil, Venom Spire, War Banner | 506.068 |
| 3 | From D3 trial 1. Restore ordinary Ballista upgrades to 45/70 and Bombard build to 110. Raise Frostbite aura 30 → 64 HP/s, Ballista masteries 45 → 115 and Bombard masteries 35 → 85 gold to shift the first affordable mastery to a different wave. | 12 / 2 / 0 | 173 / 127 / 55 | Standard Bombard, Ballista, Tesla Coil, Venom Spire | 468.112 |
| 4 | From adopted D2 trial 6. Frostbite reach 2.75 → 4.25 tiles and aura 12 → 48 HP/s, Banner L1/L2 speed 15/22 → 21/25%, Deep Freeze boss freeze .4 → .2 s and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 176 / 126 / 54 | Deep Freeze, Ballista, Tesla Coil, Venom Spire | 481.609 |

Focus columns use the first eligible main seeds with a maximum of 30 per option. The trial files give each fork count and its exclusive run, gameplay and spend decisions. The selected candidate uses the complete expanded screen below. [Four trial cohorts and forks](../balance/pack-d3/iterations/)

Trial 1 made Cluster decisive in both directions, but lost the Squire and Knight ladder. Trial 3 tested the compensating ordinary-price restoration. Trial 4 concentrated power where one tower can cover several bends or a Banner can reach several receivers.

For selection among ladder- and gate-qualified candidates, compare complete individual-option passes, then the five named D3 debts on equal pass counts. On a further tie prefer fewer measured failures, then fewer numerical changes. Count a short observational screen separately from an exercised 30-pair verdict.

Trial 1 shows how the Bombard fork can matter on act II. On seed 9, buying Cluster at (14,7) entering floor 4 cleared 15 waves over the run. Buying the alternative Ballista cleared 13. On seed 20, taking Napalm at the same site instead of Cluster reduced leaks from 27 to 26 and finished with one more life. On trial 4 seed 46, buying Deep Freeze at (16,3) on floor 3 reached floor 5 and cleared 19 waves. The alternative upgrade reached floor 3 and cleared 11. On seed 8, the 45-gold Ballista upgrade on floor 2 led to a summit win, while buying Deep Freeze for 100 gold led to defeat on floor 6. These are whole-run consequences of the first fork. The seed records preserve subsequent purchases on both sides.

On the adopted trial-6 control, Frostbite was occasionally the better purchase. The first 30 forks gave it one exclusive run win and one other gameplay decision. Holding likewise won one run and one other decision. Both branches therefore fell one seed short. This differs from the earlier v2.9 result, where taking never won a gameplay comparison.

**Selected D2 trial 6.** Trial 2 closed War Banner but reopened Bombard Standard, Plague, Corrosion and Glass Spire. Trial 4 closed Deep Freeze but reopened Bombard Standard, Brittle and Plague. Trial 3 reproduced the same set of 34 individual passes as the control with seven additional changes. All three passed the ladder and four assertion programs after updating their derived fixtures. The control keeps the Ballista, Tesla Coil, Venom Spire and Bombard Standard passes. Its failures and sparse denominators are listed below.

| Qualified candidate | Passed options | Failed options | Insufficient evidence | Named D3 debts passing | Paired seeds across rows |
| --- | --- | --- | --- | --- | --- |
| adopted trial 6 | 34 | 8 | 10 | 0 | 1260 |
| D3 2 | 31 | 11 | 10 | 0 | 1260 |
| D3 3 | 34 | 8 | 10 | 0 | 1260 |
| D3 4 | 32 | 10 | 10 | 1 | 1260 |

Reproduce the main and supplemental TSVs with `BalanceRun all all 0 199 8` and `BalanceRun competent knight 200 6199 8`. Invoke `towerdefense.climb.sim.PairedRuns main.tsv supplemental.tsv pairs.tsv 8 "$suspects"`, with `suspects=$(cat balance/pack-d3/suspects.txt)` to include the common comparison set. Each fork verifies the input manifest and compiled policy.

## Option adoption and forks

Main and supplemental columns give wins/takers, then wins/decliners. Winning picks use all eligible wins in the collected prefix. Fork decisions are take/hold counts for exclusive run wins, other gameplay decisions and spend alone. The final column independently identifies each expanded screen still below its minimum. The full counts include the two main-only screen verdicts. [Screen counts and paired outcomes](../balance/pack-d3/paired-summary.tsv)

| Option | Main | Supplemental | Winning picks | Forks | Take/hold decisions | Verdict | Expanded screens |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Ballista | 129/200 · 0/0 | 3823/6000 · 0/0 | 3952/3952 | 30 | 2/5 · 5/13 · 4/1 | passed | insufficient evidence · decliners 0/30 |
| Tesla Coil | 129/179 · 0/21 | 15/32 · 0/9 | 144/144 | 30 | 7/3 · 15/4 · 0/1 | passed | complete |
| Chill Beacon | 129/184 · 0/16 | 90/132 · 0/14 | 219/219 | 30 | 4/3 · 8/3 · 7/5 | passed | complete |
| Bombard | 129/145 · 0/17 | 49/58 · 0/13 | 178/178 | 30 | 3/1 · 3/4 · 9/7 | passed | complete |
| Venom Spire | 105/146 · 24/27 | 7/17 · 2/3 | 112/138 | 30 | 3/6 · 2/5 · 5/6 | passed | complete |
| War Banner | 129/159 · 0/7 | 737/920 · 0/23 | 866/866 | 30 | 0/6 · 0/4 · 8/6 | failed · branch decisions | complete |
| Railgun | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence | insufficient evidence · wins 0/30, takers 0/30, decliners 0/30 |
| Siege Engine | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence | insufficient evidence · wins 0/30, takers 0/30, decliners 0/30 |
| Arc Blight | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence | insufficient evidence · wins 0/30, takers 0/30, decliners 0/30 |
| Cryo Mortar | 0/0 · 2/2 | 0/0 · 25/25 | 0/27 | 0 | — | insufficient evidence | insufficient evidence · wins 27/30, takers 0/30, decliners 27/30 |
| Frostbite Spire | 0/0 · 2/2 | 0/0 · 127/136 | 0/129 | 30 | 1/1 · 1/1 · 5/7 | failed · branch decisions | insufficient evidence · takers 0/30 |
| Standard Ballista | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | 0 | — | insufficient evidence | insufficient evidence · wins 0/30, takers 0/30, decliners 0/30 |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 1/1 | 0/1 | 0 | — | insufficient evidence | insufficient evidence · wins 1/30, takers 0/30, decliners 1/30 |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 6/6 | 0/6 | 0 | — | insufficient evidence | insufficient evidence · wins 6/30, takers 0/30, decliners 6/30 |
| Standard Bombard | 2/2 · 127/129 | 28/28 · 2811/2896 | 30/2968 | 30 | 0/0 · 3/3 · 17/5 | passed | complete |
| Standard Venom Spire | 0/0 · 1/1 | 0/0 · 16/19 | 0/17 | 0 | — | insufficient evidence | insufficient evidence · wins 17/30, takers 0/30, decliners 20/30 |
| Standard | 2/2 · 127/129 | 28/28 · 2811/2898 | 30/2968 | 0 | — | aggregate | complete |
| Siege Bolt | 0/0 · 43/52 | 0/0 · 1149/1463 | 0/1192 | 30 | 0/0 · 0/0 · 0/0 | failed · branch decisions | insufficient evidence · takers 0/30 |
| Repeater | 43/52 · 0/0 | 1149/1463 · 0/0 | 1192/1192 | 30 | 0/0 · 0/0 · 3/5 | failed · branch decisions | insufficient evidence · decliners 0/30 |
| Storm Coil | 0/0 · 0/0 | 0/0 · 6/6 | 0/6 | 0 | — | insufficient evidence | insufficient evidence · wins 6/30, takers 0/30, decliners 6/30 |
| Overload | 0/0 · 0/0 | 6/6 · 0/0 | 6/6 | 0 | — | insufficient evidence | insufficient evidence · wins 6/30, takers 6/30, decliners 0/30 |
| Deep Freeze | 2/3 · 81/104 | 25/27 · 1539/1949 | 27/1647 | 30 | 0/1 · 6/0 · 11/11 | failed · branch decisions | complete |
| Brittle | 1/1 · 82/106 | 27/29 · 2124/2683 | 28/2234 | 30 | 1/3 · 2/2 · 11/10 | passed | complete |
| Napalm | 129/132 · 0/10 | 392/411 · 0/20 | 521/521 | 30 | 0/0 · 1/0 · 3/2 | failed · branch decisions | complete |
| Cluster | 129/142 · 0/0 | 3823/4135 · 0/23 | 3952/3952 | 30 | 0/0 · 1/0 · 4/1 | failed · branch decisions | insufficient evidence · decliners 23/30 |
| Plague | 0/0 · 67/83 | 0/0 · 2042/2379 | 0/2109 | 30 | 0/1 · 3/4 · 9/11 | passed | insufficient evidence · takers 0/30 |
| Corrosion | 3/3 · 64/80 | 23/27 · 1051/1239 | 26/1141 | 30 | 1/1 · 3/3 · 10/11 | passed | complete |
| War Drums | 66/66 · 62/64 | 0/0 · 0/0 | 66/128 | 30 | 0/0 · 2/5 · 19/3 | failed · branch decisions | complete |
| Tithe | 79/82 · 50/52 | 0/0 · 0/0 | 79/129 | 30 | 0/0 · 0/4 · 24/2 | passed | complete |
| Whetstone | 128/145 · 1/27 | 2/3 · 0/3 | 130/131 | 30 | 3/2 · 14/5 · 4/0 | passed | complete |
| Lone Watch | 128/150 · 1/26 | 5/11 · 0/4 | 133/134 | 30 | 1/2 · 11/8 · 3/2 | passed | complete |
| Tight Ranks | 125/141 · 4/29 | 2/4 · 0/1 | 127/131 | 30 | 3/4 · 10/5 · 2/1 | passed | complete |
| Quartermaster | 129/160 · 0/13 | 144/176 · 1/17 | 273/274 | 30 | 6/2 · 10/5 · 2/3 | passed | complete |
| Scrap Dealer | 129/158 · 0/14 | 184/222 · 0/16 | 313/313 | 30 | 4/1 · 12/6 · 5/2 | passed | complete |
| Early Bird | 129/158 · 0/12 | 224/279 · 0/18 | 353/353 | 30 | 5/1 · 6/10 · 0/8 | passed | complete |
| Field Rations | 125/147 · 4/25 | 14/23 · 1/5 | 139/144 | 30 | 0/5 · 15/9 · 0/0 | passed | complete |
| Ember Purse | 129/153 · 0/11 | 230/286 · 2/19 | 359/361 | 30 | 3/1 · 11/10 · 4/1 | passed | complete |
| Barbed Bolts | 127/155 · 1/5 | 1016/1254 · 3/25 | 1143/1147 | 30 | 1/2 · 11/11 · 3/0 | passed | complete |
| Conductor | 90/93 · 36/62 | 0/0 · 0/0 | 90/126 | 30 | 2/5 · 7/13 · 0/0 | passed | complete |
| Wide Beacon | 98/104 · 31/58 | 0/0 · 0/0 | 98/129 | 30 | 3/5 · 7/9 · 2/4 | passed | complete |
| Heavy Powder | 100/102 · 28/39 | 0/0 · 0/0 | 100/128 | 30 | 2/2 · 5/7 · 7/5 | passed | complete |
| Lingering Venom | 87/93 · 40/49 | 0/0 · 0/0 | 87/127 | 30 | 2/1 · 6/7 · 5/6 | passed | complete |
| Gilded Banner | 93/93 · 32/44 | 0/0 · 0/0 | 93/125 | 30 | 1/3 · 6/5 · 7/7 | passed | complete |
| Apprentice | 122/143 · 6/23 | 26/32 · 2/7 | 148/156 | 30 | 2/2 · 7/9 · 4/6 | passed | complete |
| Master Smith | 126/145 · 2/19 | 41/51 · 4/11 | 167/173 | 30 | 6/2 · 13/2 · 4/2 | passed | complete |
| Executioner | 107/116 · 10/13 | 114/122 · 15/17 | 221/246 | 30 | 1/2 · 11/5 · 1/1 | passed | complete |
| Chain Reaction | 105/113 · 8/14 | 79/86 · 12/16 | 184/204 | 30 | 2/1 · 3/10 · 0/7 | passed | complete |
| Overtime | 101/106 · 15/19 | 109/120 · 10/11 | 210/235 | 30 | 1/1 · 11/4 · 3/1 | passed | complete |
| Second Wind | 104/116 · 12/17 | 85/89 · 10/13 | 189/211 | 30 | 0/1 · 8/9 · 3/5 | passed | complete |
| Cartographer | 108/118 · 12/16 | 136/152 · 8/14 | 244/264 | 30 | 4/1 · 5/4 · 4/6 | passed | complete |
| Glass Spire | 99/103 · 10/12 | 135/141 · 15/18 | 234/259 | 30 | 0/1 · 15/6 · 1/4 | passed | complete |
| Treant Heart | 128/141 · 1/4 | 1943/2211 · 6/26 | 2071/2078 | 30 | 1/2 · 15/11 · 0/1 | passed | complete |
| Giants Rime | 129/161 · 0/0 | 2775/3326 · 15/30 | 2904/2919 | 30 | 1/1 · 9/9 · 3/2 | passed | complete |

### Economic use

| Option | Take uses/opportunities | Hold uses/opportunities | Matched pairs | Verdict |
| --- | --- | --- | --- | --- |
| Tithe | 30/30 | 0/30 | 30 | passed |
| Quartermaster | 30/30 | 30/30 | 30 | passed |
| Scrap Dealer | 30/30 | 30/30 | 30 | passed |
| Early Bird | 30/30 | 30/30 | 30 | passed |
| Ember Purse | 28/28 | 28/28 | 28 | passed |
| Apprentice | 30/30 | 30/30 | 30 | passed |
| Master Smith | 30/30 | 30/30 | 30 | passed |

On seed 0 the same Ballista build at (12,6) cost 0/60 gold with Quartermaster. The Scrap Dealer branches sold at (16,4) for 60/42 and spent 60 each to rebuild at (4,3). Apprentice paid 22/45 for Siege Bolt at (16,4). Master Smith paid 0/60 to fuse Railgun at (16,4) using the adjacent Tesla at (15,4). Prices are take/hold.

## Combat and decision fixtures

| Map | Seed | Waves cleared | Wave 1 leaks | Wave 5 Shieldbearer kills | Final lives | Replay |
| --- | --- | --- | --- | --- | --- | --- |
| Mill Stream | 0 | 4 | 0 | 0 | 11 | IDENTICAL |
| Old Crossroads | 1 | 4 | 0 | 0 | 20 | IDENTICAL |
| Frozen Lake | 0 | 5 | 0 | 6 | 20 | IDENTICAL |
| Twin Passes | 1 | 5 | 0 | 6 | 20 | IDENTICAL |

The signed high-bit draw vectors are pinned to the original stat manifest. Seed 0 draws omens 5,0 and seed 2^56 draws 4,1 under the same floor-one door fields. [Ordered draw vectors](../balance/pack-d/draw-vectors.tsv)

Each fixed trace includes spawns, health and shield changes, targets, impacts, range changes, escapes, purchases and wallet balances. Four level-one Ballistas supply 94.55 raw DPS and 3.64 shots/s against 68.75 incoming Goblin HP/s and 3.75 hits/s required. On floor 5, 568 HP plus 262 shield requires eight 104-damage hits before refill. The Colossus and its descendants have 9,760 HP in total. The Giant froze only the Standard at distance 2.5 from tick 420 through 569. Its personal clock and aura resumed on 570. [Opening and shield arithmetic](../balance/pack-d3/fixtures/fixed-map-arithmetic.tsv) · [Boss events](../balance/pack-d3/fixtures/boss-fixtures.tsv)

On seed 0 the competent Knight cleared both Mill Stream branches. Champions paid 11 shards, including two for the omen and three for the kills. Calm paid six. The separate fourth kill left the kill award at three. The camp fork bought its 14-shard blueprint from 17, then rerolled for three. The purchased slot stayed sold. [Door settlements](../balance/pack-d3/fixtures/champions-summary.tsv) · [Per-wave Champions](../balance/pack-d3/fixtures/champions-waves.tsv) · [Camp cards and wallets](../balance/pack-d3/fixtures/camp.tsv)

The outgoing Lone Watch bolt dealt 31.2. The Napalm shell retained 108 damage and its patch retained 28.8 HP/s after the adjacent build and source sale. The phased Wraith first accepted the transferred dose at tick 192. [Firing and transfer events](../balance/pack-d3/fixtures/firing-plague.tsv) · [Warden score and summoned Wraith rewards](../balance/pack-d3/fixtures/summit-scoring.tsv)

The synchronized derived checks cover the two-site hold wallet, mastery fees and refund, the active pulse clock, rate-matched poison replacement, tick-59 HP and shield, two overlapping fire patches, door quote, and live-mastery ranking. On the candidate, 24 HP under 24 HP/s leaves 0.4 after 59 ticks and exactly zero after 60. Siege Bolt and Repeater use their current mastery prices in the fixed-input and frozen-column exercises. [Worked calculations](../balance/pack-d3/fixtures/tuned-arithmetic.tsv) · [Mastery rankings](../balance/pack-d3/fixtures/mastery-rankings.tsv) · [Fixture expectations](../balance/pack-d3/stat-manifests/fixture-expectations.tsv)

## Affordable standalone summit

Knight/Calm seed 0 began at 20 lives with three blueprints, zero relics and ordinary starting gold. 249 kills and 0 escapes produced one settlement. **990 starting gold + 105 early calls + 1085 bounties + 255 clears − 1900 purchases = 535**. Final lives 20, shards 23, score 15910. [Every purchase and wallet](../balance/pack-d3/fixtures/summit-summary.tsv) · [Full replayed summit](../balance/pack-d3/fixtures/summit-standalone.tsv.gz)

| Wave | Purchases in order (gold) | Wallet after clearance |
| --- | --- | --- |
| 1 | build BOMBARD 8 4 (110), upgrade 8 4 (40), upgrade 8 4 (40), master 8 4 CLUSTER (35), build TESLA_COIL 14 4 (80), upgrade 14 4 (60), upgrade 14 4 (90), master 14 4 OVERLOAD (110), build TESLA_COIL 12 7 (80), upgrade 12 7 (60), upgrade 12 7 (90), master 12 7 OVERLOAD (110), build BOMBARD 14 7 (110), upgrade 14 7 (40), upgrade 14 7 (40), master 14 7 CLUSTER (35) | 40 |
| 2 | build TESLA_COIL 10 4 (80), upgrade 10 4 (60) | 91 |
| 3 | upgrade 10 4 (90), master 10 4 OVERLOAD (110) | 126 |
| 4 | build TESLA_COIL 7 4 (80), upgrade 7 4 (60), upgrade 7 4 (90), build VENOM_SPIRE 7 3 (75), upgrade 7 3 (30) | 69 |
| 5 | upgrade 7 3 (35), fuse 7 4 7 3 (60) | 285 |
| 6 | Held | 535 |

| Tick | Warden event | Tower | Position | HP |
| --- | --- | --- | --- | --- |
| 7570 | spawn | — | (0.000, 1.000) | 2200.000 |
| 7943 | enter | 0:BOMBARD@8,4 | (2.805, 1.000) | 2155.078 |
| 8392 | enter | 7:ARC_BLIGHT@7,4 | (6.000, 1.173) | 2089.800 |
| 8495 | enter | 4:TESLA_COIL@10,4 | (6.000, 1.945) | 2065.767 |
| 8752 | warden-phase-two | — | (6.000, 3.415) | 1078.825 |
| 8971 | exit | 0:BOMBARD@8,4 | (6.890, 5.000) | 184.244 |
| 9067 | enter | 2:TESLA_COIL@12,7 | (7.970, 5.000) | 16.744 |
| 9093 | death | 7:ARC_BLIGHT@7,4 | (8.251, 5.000) | 0.000 |

The route checkpoints at six tiles are (6,1) and (6,10). Their distances from the first Railgun are √13 and √40. The 4.5-tile acquisition disk contains the route-0 checkpoint. [Source damage, shots and both placements](../balance/pack-d3/fixtures/warden-events.tsv)

| Isolated route | Death tick | Position | Killer |
| --- | --- | --- | --- |
| placement-0 | 1706 | (8.429, 5.000) | 2:RAILGUN@8,4 |
| placement-1 | 2097 | (10.975, 6.000) | 7:VENOM_SPIRE@11,4 |

The first victorious main competent Knight seed was 0. It entered Spire Gate through Horde door 2 with 38 lives, 5 shards and 990 gold. Summit spend was 2545 gold. The Warden died at (3.051, 1.000). Final score 91350, lives 41, shards 36. [Inventory](../balance/pack-d3/fixtures/winning-summit-summary.tsv) · [Purchases](../balance/pack-d3/fixtures/winning-summit-purchases.tsv) · [Warden range trace](../balance/pack-d3/fixtures/winning-warden.tsv) · [Full summit](../balance/pack-d3/fixtures/winning-summit.tsv.gz)

## Release gates and open work

All four assertion-enabled programs passed on the selected build. The headless interface journey reached floors 1–10 and restored its qualifying score after restart. Production-loop and headless inputs reproduced the same events. The Warden kill and living crossing each reached the specified terminal state, settlement posted once, and the affordable six-wave relic-free win replayed. [Verification](../balance/pack-d3/verification.tsv) · [Terminal outcomes](../balance/pack-d3/fixtures/terminal.tsv) · [Settlement](../balance/pack-d3/fixtures/settlement.tsv)

The eight measured failures are War Banner, Frostbite Spire, Siege Bolt, Repeater, Deep Freeze, Napalm, Cluster, War Drums. The ten rows with insufficient evidence are Railgun, Siege Engine, Arc Blight, Cryo Mortar, Standard Ballista, Standard Tesla Coil, Standard Chill Beacon, Standard Venom Spire, Storm Coil, Overload. Each short denominator appears beside its option. Human total and decision-screen timings remain open.

For a next pass, concentrate on the first affordable fork. Siege Bolt and Repeater repeatedly cleared the same waves with the same leaks. Measure damage at the first actual leak before adjusting their single-target and pierce damage. Trial 1 located a two-sided act-II mortar comparison. Its ordinary tower prices also reduced Knight wins from 129 to 69. A smaller Bombard-only purchase-price change would test whether that act-II opportunity can be kept inside the ladder. For Frostbite, compare the two legal parent positions and the time enemies spend inside the fusion disk on seeds with a gameplay difference. For unobserved fusions, count how often both level-three parents are adjacent and funded before extending the seed range again.

## Numbers changed since design v2.9

| Config value | v2.9 → selected | Unit |
| --- | --- | --- |
| Squire / Knight / Warlord enemy HP and shield multiplier | 0.85 / 1.00 / 1.20 → 0.88 / 1.00 / 1.25 | multiplier |
| Ballista L2 damage | 76 → 80 | HP |
| Tesla Coil cadence | 0.38 → 0.40 | seconds |
| Venom Spire L1 / L2 / L3 poison | 8 / 12 / 17 → 12 / 16 / 22 | HP/s |
| Siege Bolt cadence | 1.40 → 1.05 | seconds |
| Siege Bolt and Repeater mastery fee | 90 → 45 | gold each |
| Deep Freeze pulse interval | 6 → 3 | seconds |
| Bombard upgrades to L2 / L3 | 55 / 65 → 40 / 40 | gold |
| Napalm and Cluster mastery fee | 75 → 35 | gold each |
| Napalm patch damage | 12 → 24 | HP/s |
| Cluster shell fraction | 0.55 → 0.85 | fraction of mortar hit |

| Difficulty | Lives | Enemy HP and shield, v2.9 → candidate | Shard multiplier | Score multiplier |
| --- | --- | --- | --- | --- |
| Squire | 25 | 0.85 → 0.88 | 1.00 | 0.80 |
| Knight | 20 | 1.00 | 1.00 | 1.00 |
| Warlord | 15 | 1.20 → 1.25 | 1.25 | 1.30 |
