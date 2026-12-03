# Tower Climb balance report

## Release decision · revision 7 · 3 December 2026

**Five of six mandatory checks passed. Shipment is blocked pending the real-browser progression check.** The tested game revision is `719ad271ff04b57295f4fe5cbda7cd3d563e03e3` on `climb-v2`. Its rebuilt bundle passes the four combat checks and the difficulty ladder. **Zero fallback hashes have six documented passes.** The tags `climb-fallback-1` through `climb-fallback-9`, including `climb-fallback-3`, identify candidates. Of the 52 individual options measured on the D2 trial-6 numbers in D4, 34 passed, 8 failed and 10 have insufficient evidence. The separate human Knight timing test has insufficient evidence, with zero attempts.

| §9 mandatory check | Status | Bundle SHA-256 prefix | Evidence on this bundle |
| --- | --- | --- | --- |
| Swing game loop and headless input replay | passed | `462bbe7fd3a6` | Seed 0, Mill Stream through spoils. Both clocks reproduced all 928 events and all 15 accepted inputs. The four 2× boundary comparisons also matched. [Full-floor record](../balance/pack-r6/mill-replay.tsv) · [Boundary ledger checksums](../balance/pack-r6/fixture-rerun.tsv) |
| Warden terminal outcomes | passed | `462bbe7fd3a6` | Same-tick kill and lethal crossing gave victory. A living Warden crossing gave defeat. [Terminal events](../balance/pack-d3/fixtures/terminal.tsv) |
| Exactly-once settlement | passed | `462bbe7fd3a6` | The Treant floor and Warlord summit retained their settled wallets and scores after 30 more seconds. [Settlement events](../balance/pack-d3/fixtures/settlement.tsv) |
| Affordable six-wave summit | passed | `462bbe7fd3a6` | Knight/Calm, no relics, legal purchases, route-0 Warden killed, 535 gold and one final settlement. The input replay matched. [Cash ledger](../balance/pack-d3/fixtures/summit-summary.tsv) |
| Shipping-interface progression | **insufficient evidence** | `462bbe7fd3a6` | **0 documented real-browser attempts.** The off-screen Swing journey reached all ten floors and restored the score on restart. [Attempt status](../balance/pack-r6/attempt-status.tsv) · [Supporting Swing output](../balance/pack-r6/assertions/ClimbJourney.log) |
| Difficulty ladder | passed | `462bbe7fd3a6` | All 1,200 rows reproduced. Naive Knight won 2/200 with median floor 4. Competent wins were 175/129/55. [Rerun output](../balance/pack-r6/main.log) · [Seed rows](../balance/pack-d3/main.tsv.gz) |

The full served-bundle SHA-256 is `462bbe7fd3a6316a6da3ffc4d88c275961ec3229ee8008f407bd0ffe8d558098`. It covers a retained ZIP containing every file under `web/`, including the entry page, JAR, maps and assets. Each gate record carries this hash beside candidate stat-manifest SHA-256 `94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123`. The JAR is `80e5d101531aa893a5c3ed4b04da53bf2ae48bf42547d4026d48359123a77ca2`. Its embedded Squire/Knight/Warlord HP factors are **0.88/1.00/1.25**. All 226 production classes matched the clean compilation byte for byte. Served data and assets matched the test inputs by path and content. The cohort and combat reruns loaded production classes from that JAR first. [Six gate records](../balance/pack-r6/gates.tsv) · [Retained bundle](../balance/pack-r6/served-bundle.zip) · [Per-file checksums](../balance/pack-r6/web-files.sha256) · [Difficulty bytecode](../balance/pack-d3/release/difficulty-bytecode.txt)

### Directory for browser qualification

The two R6 clean builds each ran `build-web.sh` in a separate export of the pinned game commit. Their canonical 127-file ZIPs matched each other and the retained ZIP above. The pre-existing workspace `web/` has the same 127 paths but hashes to `90f8651cafad3494d09904ce16977a341a9e4d2269f28bba008c2b19a76ce8e8` using the same ZIP format. All 47 differences are PNGs whose current source assets match the retained ZIP. Running `sh build-web.sh` on a scratch copy of the workspace produced a byte-identical copy of the retained ZIP. [Workspace comparison and rebuild](../balance/pack-r7/workspace-check.log)

From the repository root, run the following for each browser qualification session. Serve the extracted `$handoff/web` at the printed URL. Save `handoff.log` with the attempt, including failed journeys. It identifies the exact serving directory, bundle and manifest, and records the result for every file.

```sh
set -eu
evidence="$PWD/balance/pack-r6"
handoff=$(mktemp -d)
(
  cd "$evidence"
  shasum -a 256 -c bundle.sha256
  shasum -a 256 served-bundle.zip web-files.sha256
  cd "$handoff"
  unzip -q "$evidence/served-bundle.zip"
  test "$(find web -type f | wc -l | tr -d ' ')" = 127
  shasum -a 256 -c "$evidence/web-files.sha256"
  echo "Verified serving directory: $(pwd -P)/web"
) > "$handoff/handoff.log"
cat "$handoff/handoff.log"
echo "Open http://127.0.0.1:8000/ and retain $handoff/handoff.log"
python3 -m http.server 8000 --bind 127.0.0.1 --directory "$handoff/web"
```

The handoff rehearsal verified all 127 files. The first real-browser attempt is pending. Its record must link the log from its own serving session and identify the browser/version, origin and effective seed. [Rehearsal log](../balance/pack-r7/handoff-rehearsal.log) · [Attempt register](../balance/pack-r6/attempt-status.tsv)

### Score persistence and music checks

| Requirement | Verified off-screen | Human check |
| --- | --- | --- |
| Browser score survives restart | Served bytecode uses relative `data/climb-scores.txt`. In the child JVM the working directory was a fixture directory named `files`, separate from the packaged resources. The Squire seed-0 journey saved a named score and read it back after restarting the controller. [Bytecode](../balance/pack-r6/bundle-paths.log) · [Child JVM setup](../src/towerdefense/test/ClimbJourney.java) · [Transcript](../balance/pack-r6/assertions/ClimbJourney.log) | **Open.** The expected CheerpJ location is `/files/data/climb-scores.txt`. In the qualification attempt, record the observed virtual file path and named score after saving, restart the served game in the same browser profile at the same origin, and record the name and score read back. |
| Desktop audio (§7) | The rebuilt inventory contains Greenwood (`greenwood.wav`), Frostpass (`frostpass.wav`), Cinderlands (`cinder.wav`), Boss (`boss.wav`) and Camp (`camp.wav`), plus the campaign loop `battle.wav`. [WAV inventory](../balance/pack-r6/measurements.txt) | **Open.** On desktop listen to three consecutive loop joins per climb track (15 joins). Record clicks or gaps at each join. Require zero. Confirm Camp continues from its current position through spoils → camp → doors. From a summit battle, hear Boss switch to Camp on victory and again on defeat. |
| Browser fallback audio (§7) | Java publishes cue and mute state to relative `music-state.txt`. The page polls `/files/music-state.txt` every 500 ms. Swing exercised six cue IDs. With a mock file reader and recording audio element, the shipped page switched Boss to Camp, kept the source on a repeated Camp cue and selected the campaign loop on media error. [Page check](../balance/pack-r6/page-check.log) | **Open.** Enable the served page’s Music control. Listen to three consecutive joins on each of the same five climb tracks (15 joins) and record each result. Require zero audible clicks or gaps. Confirm uninterrupted Camp playback through spoils → camp → doors, then hear Boss switch to Camp on each summit outcome, victory and defeat. Link observations to the relevant attempts. |

## Evidence index

| Question | Retained evidence |
| --- | --- |
| Which build and simulator ran at this revision? | [Build and class comparison](../balance/pack-r6/build.log), [served files](../balance/pack-r6/web-files.sha256), [simulator sources](../balance/pack-r6/source-files.sha256) |
| What was fixed before the D4 forks ran? | [Plan](../balance/pack-d4/fork-plan.md), [42 options](../balance/pack-d4/suspects.txt), [registration hashes](../balance/pack-d4/registration.sha256) |
| Which decisions changed? | [Seed-level comparison](../balance/pack-d4/pair-changes.tsv), [all receipts](../balance/pack-d4/pairs.tsv.gz), [53-row summary](../balance/pack-d4/paired-summary.tsv) |
| Which screens referred each option? | [Acceptance](../balance/pack-d4/acceptance-screen.tsv), [extended screen](../balance/pack-d4/extended-screen.tsv) |
| What reproduced in the D4 clean clone? | [Execution log](../balance/pack-d4/clean-reproduction.log), [timed cohorts and forks](../balance/pack-d4/run-timings.tsv), [suite transcripts](../balance/pack-d4/assertions.tsv), [ledger hashes](../balance/pack-d4/fixture-rerun.tsv) |
| Which historical checkpoint was verified for the handoff? | [Working-tree copy and checksum check](../balance/pack-d4/checkpoint-copy.log), [v2.7 archive](../balance/pack-d-v2.7-checkpoint.zip) |
| What evidence supports browser qualification? | [Page module check](../balance/pack-r6/page-check.log), [six gate records](../balance/pack-r6/gates.tsv), [attempt register](../balance/pack-r6/attempt-status.tsv) |

## Method

**Acceptance uses design v2.10**, SHA-256 `4bce7c024063dd05a60f1fa10ef4773699ad86585057866425fe184fec5c15de`. The tuning input was v2.9 at `621fafb:docs/climb-design.md`, SHA-256 `1b56e5f29a645904901d46ef11d22bdb0645dcf0a8cb2dba55c84ae8a31e77c0`. The lead synchronized the design with the selected numbers after collection in commit `01df4ce`. The game source tree is identical in both commits. The historical and reproduced run rows retain the runner’s `v2.9` label. Both players use seeds 0–199 on each difficulty and advance at 60 ticks/s. The compiled numbers digest is `932dd235c46e404d05cda8ba3aa4f9c18201dae211612e06ad04980f9b4b3d0e`. [Acceptance specification](climb-design.md) · [Candidate manifest](../balance/pack-d3/stat-manifests/release-candidate.tsv)

**D4 simulator identity.** SHA-256 `03af7421c1c8def6a6a9833d5e153a69ac08eb2d7a40fb0c468f8de4a7a1cff4` identifies the sorted checksum manifest for **every file under `src/`**, including the inner decision classes, `Trial`, the game engine and both scripted players. The reproducible source is review commit `d20acb67a74a46913911dae2270ecb1cb9efa5f6` plus the two-file [simulator patch](../balance/pack-d4/simulator.patch). The component policy digest in the rows is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. The frozen 650-cell action-value table is `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055`. [Complete simulator checksums](../balance/pack-d4/source-files.sha256) · [Action values](../balance/pack-d/reference.tsv) · [Support calibration](../balance/pack-d/support.tsv)

The naive player takes Calm, buys the cheapest affordable attacker, maximizes road coverage and lets countdowns expire. At the selected prices it builds Ballistas. The competent player queues a Ballista per lane, adds a Beacon per lane from floor 2, then compares legal actions by positive marginal gain per gold. It weights a boss at 50% on boss waves, credits support through the affected road centres and receivers, and calls immediately after a leak-free wave on the same floor. The main cohort uses the frozen door and reward choices in §11.1.

For each disputed option, use the first 30 distinct eligible seeds, in ascending order. Reach the first legal affordable opportunity by replaying the same policy, seed and choices in both branches. For a tower purchase, the take branch forces the highest-ranked legal instance of the tested option. If that purchase builds the affordable type at the head of the opening queue, it consumes one entry even when the ranking selects a different tile. Any other forced purchase leaves the entry pending. On competent Knight seed 0, the ordinary first Ballista at (13,8) covers 11 road centres on the first lane. The forced Ballista at (8,4) covers nine and consumes that same entry. [D4 fork plan](../balance/pack-d4/fork-plan.md) · [Ballista receipts](../balance/pack-d4/pairs.tsv.gz)

The hold branch chooses the best legal alternative under the reference policy and holds the declined option at every equivalent site and parent order through the next wave, separately for each Standard carrier. During the opening, it buys the next legal queued type at its lane’s maximum-road-coverage tile, breaking ties by row then column. If the hold blocks that type, keep its entry pending and use the ranked alternative. For general purchases use positive marginal gain per gold and the frozen action, roster, row and column tie breaks. A reward fork takes the card or chooses the next card in normal priority order. With no alternative, skip a free pick or retain the shop funds. Resume the reference policy.

Compare win, floor, waves cleared, fewer leaks, then lives. Combat ties stay tied. For an economic tie use lower net shards, then lower net gold after the scripted refunds, income and settlement. Each branch needs three decisions in its favour in 30 distinct pairs. A difference of seven or more whole-run wins fails. Tithe compares the plain and mastered Banner on the original tile through the floor and credits the tested Banner’s fee and income once. Each Standard holds its carrier board-wide in either parent order.

The [reproduction sequence](#reproducing-the-evidence) builds the simulator and checks the published rows, fork decisions and combat ledgers.

## Paired-use registration

**Historical preregistration is unverified.** The retained D, D2 and D3 commits contain the plans alongside their results. They establish the methods and seed ceilings, but do not establish that the suspect lists, economic use actions or extensions were registered before their outcomes. D2 used seeds through 4199 and D3 through 6199. D2 selected Ballista, Tesla Coil, Venom Spire, Standard Bombard, Siege Bolt, Deep Freeze, Napalm and Cluster after the D option results, and refined Scrap Dealer after its pilot. D3 selected the four unresolved masteries and Frostbite Spire after the D2 results. D3 assembled its common comparison list after screening the ladder-qualified candidates. Repeater was the addition to the 41 exercised D2 rows. The selected build’s main or combined acceptance screen referred 39 options. War Drums, Tithe and Lingering Venom came from earlier comparisons. The grounds column below identifies each selection and the machine-readable screen lists its trial origins.

D4 fixed the published 42-option list, first eligible seeds, alternate actions and outcome order before executing the corrected comparator. The collection host recorded the plan and its checksums at 04:38:30 UTC+8, and opened the first result files at 04:38:52. The run set is every paired verdict on the shipping numbers. This includes reward and economic controls, since the archived verdict alone cannot establish whether the fork had an outstanding queue entry. D and D2/D3 tuning tables describe the experiments as originally run with their respective simulators. [D4 plan](../balance/pack-d4/fork-plan.md) · [Plan and suspect-list hashes](../balance/pack-d4/registration.sha256) · [Local collection order](../balance/pack-d4/registration-order.tsv) · [Referral origins](../balance/pack-d4/acceptance-screen.tsv) The acceptance screen keeps the §11.2 ceiling of 2199. The later seeds measure additional coverage.

On the first floor after the economic fork, Quartermaster uses a Ballista on the first specified tile. Apprentice funds the same Ballista through level 3, then attempts Siege Bolt at its actual price. Master Smith prepares that Ballista and an adjacent level-3 Tesla Coil, then attempts Railgun with the Ballista as the destination. The pairs of sites (Ballista first) are Greenwood (12,6)/(13,6), Frostpass (16,4)/(15,4), Cinderlands (14,6)/(14,7), and Summit (7,4)/(8,4). These sites cover the two maps in each of Greenwood, Frostpass and Cinderlands, plus Spire Gate on the summit, for seven maps in total. Selection used level-one footprints of 3.5 tiles for Ballista and 4.0 for Tesla. For each ordered, orthogonally adjacent pair buildable on every map of the act, count unique road centres within each weapon’s radius on each map. Maximize the smallest of those counts, then their sum. Break ties by Ballista row and column, then Tesla row and column. [Recomputed site scores](../balance/pack-r6/measurements.txt) Funding uses the actual opening wallet. The purchase ledger distinguishes preparation, a funded use and a hold at the quoted fee. The ordinary recorded policy resumes after the intervention. Scrap Dealer keeps the original first eligible paid attacker, refund check, maximum footprint and row/column ties. Both branches retain their ordinary door choices.

For the Scrap Dealer matched-use run, reserve the first countdown to establish the sale inventory. Build a Chill Beacon on the second specified tile, a fully paid Ballista on the first and a Tesla Coil on the act’s reserve tile, then upgrade the Coil to level 2. The reserve tiles are (7,3), (15,7), (11,5) and (9,4), chosen for Tesla coverage across the act maps. Reserve the full Ballista replacement price. Spend surplus on the Coil’s last upgrade, then Beacon upgrades in level order, and bank the balance for the first later countdown. The Ballista is the only fully paid level-1 attacker. Use the normal footprint ranking for its replacement at the time of sale, then resume ordinary purchases. This measures one funded redeployment independently of the alternative relic’s effect on the opening shopping list.

Economic preparation purchases use normal prices and funds and consume **zero opening queue entries**. On competent Knight seed 0, floor 2 has one lane. Both Quartermaster branches first build the prescribed Ballista at (12,6), paying 0 gold in the take branch and 60 in the hold branch. Both then spend 60 gold on the queued Ballista at (14,3) before building the queued Chill Beacon. The main and supplemental players use the ordinary opening. [Seed-level purchase receipts](../balance/pack-d4/pairs.tsv.gz)

The historical account of the D2 trial-3 Scrap Dealer pilot reports 28 matched uses and one mismatched pair when the policy banked all remaining gold. The seed-level pilot receipts were not retained. The final D2 fork used the reserve and defensive upgrades, and its receipts show 30 matched uses and zero mismatches. [Final D2 fork counts](../balance/pack-d2/paired-summary.tsv)

For each option, stop at the first ascending prefix with 30 eligible wins, 30 takers and 30 decliners, or at the specified ceiling. Use 2199 for acceptance and 6199 for the extension. Either main or combined screen can refer an option to the paired test. The comparison also includes every option paired in D2 or referred on any ladder-qualified D3 configuration, using the same suspect list across these candidates. [Supplemental runs](../balance/pack-d3/supplemental.tsv.gz) · [Both branches and commands](../balance/pack-d4/pairs.tsv.gz)

## Main cohort

| Player | Difficulty | Wins | Median floor | Target | Verdict | Median combat minutes per win |
| --- | --- | --- | --- | --- | --- | --- |
| naive | Squire | 12/200 (6%) | 4.0 | descriptive | descriptive | 21.38 |
| naive | Knight | 2/200 (1%) | 4.0 | <5%, median 4–6 | passed | 19.79 |
| naive | Warlord | 0/200 (0%) | 2.0 | descriptive | descriptive | — |
| competent | Squire | 175/200 (87.5%) | 10.0 | 75–90% | passed | 18.33 |
| competent | Knight | 129/200 (64.5%) | 10.0 | 40–65% | passed | 19.12 |
| competent | Warlord | 55/200 (27.5%) | 5.0 | 10–30% | passed | 20.33 |

Since R5, the game changed browser score storage, music and Swing input and repainting. Pack H changed how climb enemies face along the path, and the bundle includes revised sprites, icons and map paintings. The balance rules and scripted players use the same numbers and choices. The rebuilt game reproduced all 1,200 main rows byte for byte in **36.231 seconds** on eight workers, including per-floor ticks, choices and both player digests. The supplemental and paired results below are the retained D4 measurements. [Current cohort comparison](../balance/pack-r6/cohort.tsv) · [Floor-time calculations](../balance/pack-r6/measurements.txt)

The D4 clean clone reproduced all 1,200 main rows byte for byte in **58.490 seconds** with eight workers. The ordered file’s SHA-256 is `3f49490136232b6578d840c37679c2f7e583c8e702b653fe676a47f5218631c6`. The seed-200–6199 supplemental cohort reproduced all 6,000 rows in **397.192 seconds**, with 3,823 competent Knight wins. The independent clean run matched all 1,260 corrected pairs in **256.09 seconds**. [D4 batch timings](../balance/pack-d4/run-timings.tsv) · [Historical timings](../balance/pack-d3/release/run-timings.tsv)

The competent Knight median of 19.12 active minutes per win passes the 30-minute ceiling. Human Knight timings have insufficient evidence for the 25–35 minute total and 8–12 minute choice targets. [Attempt status](../balance/pack-r6/attempt-status.tsv)

### Median active combat seconds per entered floor

| Player | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| naive Squire | 63.37 | 62.71 | 73.77 | 137.02 | 215.20 | 130.26 | 116.28 | 127.00 | 123.61 | 71.00 |
| naive Knight | 64.48 | 64.37 | 72.16 | 130.35 | 240.00 | 73.23 | 123.87 | 133.49 | 131.50 | 39.03 |
| naive Warlord | 71.82 | 65.12 | 48.53 | 69.58 | 238.30 | 23.98 | — | — | — | — |
| competent Squire | 81.43 | 71.13 | 79.02 | 104.93 | 151.91 | 136.03 | 112.68 | 115.73 | 89.78 | 137.63 |
| competent Knight | 77.79 | 71.42 | 82.55 | 113.07 | 159.88 | 143.55 | 115.38 | 121.58 | 91.84 | 143.82 |
| competent Warlord | 70.87 | 75.37 | 82.82 | 119.57 | 181.62 | 135.92 | 118.82 | 124.13 | 94.10 | 140.87 |

## Pack D tuning history

The design was v2.7 at the start of this handoff. The archived checkpoint contains its rules, executable, full report, 990 paired comparisons and a replay of every historical numeric candidate under the same v2.7 reference player. Its final competent Squire result was 149/200. The accepted v2.8 cohort supplied the control for D2. [Frozen v2.7 checkpoint](../balance/pack-d-v2.7-checkpoint.zip)

Wins are out of 200, in Squire / Knight / Warlord order. An earlier v2.5 pilot changed base gold 240 → 420, per-floor gold 30 → 115 and Warden HP 4,500 → 2,200. It produced naive 175/106/18 and competent 44/13/0. The v2.6 revision changed the reference policy. We restored baseline numbers, recalibrated, and treated that pilot as one of eight tuning iterations.

Batch wall times for rounds 0–7 are **historically reported** in the “Tuning log” of `docs/climb-balance-report.md` inside the [v2.7 checkpoint](../balance/pack-d-v2.7-checkpoint.zip).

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

The initial all-loss cohort motivated three different interventions in round 1: more cash for the opening and later floors, a lower summit HP requirement, and higher sustained damage for upgraded Ballistas and Tesla. Round 2 made the Raider tougher while extending Tesla and Beacon coverage and funding a larger opening. That package overshot every competent band. Rounds 3–4 bracketed the joint gold/range setting at 390 then 405 starting gold. Round 5 eased Raider pressure, slowed Tesla and brought the support and poison upgrade paths within reach earlier. The rows establish the effect of each package. Individual effects within a multi-change round remain hypotheses.

## Pack D2 tuning history

The v2.9 control already passed the difficulty ladder. Naive Knight won 2/200 with median floor 4. All eight choices targeted by D2 failed their paired test on the control, so D2 changed the numbers to improve option balance. [Control cohort](../balance/pack-d2/main.tsv.gz) · [Control option verdicts](../balance/pack-d2/paired-summary.tsv)

Each of the six trials used a complete 1,200-run cohort and eight paired comparisons of 30 seeds each. The first four proposals are independent changes from v2.9. Trials 5 and 6 each start from trial 3. Figures are wins per 200, ordered Squire / Knight / Warlord. Each trial directory contains its full numerical manifest, cohort and both branches’ actions. Trial 1 used the inherited v2.8 runner label while testing the v2.9 source numbers. [Trial evidence](../balance/pack-d2/iterations/)

Batch wall times for trials 1–5 are **historically reported** in the D2 report at commit `8b39739`. The retained batch timing record also gives trial 6 as 145.926 seconds for 1,200 runs on eight workers. [D2 report, trial table](https://github.com/HONGKONGBALL/3206project/blob/8b39739cacb9001fc51329648b217a93b6417f79/docs/climb-balance-report.md#pack-d2-tuning-history) · [Trial 6 timing record](../balance/pack-d3/batch-timings.tsv)

| Trial | Numbers changed | Naive | Competent | Disputed options passing | Seconds |
| --- | --- | --- | --- | --- | --- |
| Control | v2.9 baseline | 28 / 2 / 0 | 156 / 92 / 43 | 0 of 8 | — |
| 1 | Ballista upgrades 45/70 → 35/55 gold, Tesla interval .38 → .40 s, Venom build 75 → 70 gold, Deep Freeze interval 6 → 4 s, Siege Bolt interval 1.4 → 1.15 s, Bombard masteries 75 → 50 gold. | 28 / 2 / 0 | 115 / 61 / 40 | Ballista, Tesla Coil | 37.457 |
| 2 | Ballista L2/L3 damage 76/104 → 80/112, Tesla L1 damage 14 → 13, Venom dose 8/12/17 → 12/16/22 per second, Siege Bolt interval 1.4 → 1.1 s, Deep Freeze 6 → 3 s, Cluster factor .55 → .85, Napalm 12 → 24/s, Bombard masteries 75 → 45 gold. | 28 / 2 / 0 | 177 / 116 / 62 | Ballista, Venom Spire, Deep Freeze | 40.498 |
| 3 | Ballista L2 damage 76 → 80, Tesla interval .38 → .40 s, Venom dose 8/12/17 → 12/16/22 per second, Siege Bolt interval 1.4 → 1.05 s, Ballista masteries 90 → 45 gold, Deep Freeze interval 6 → 3 s, Cluster factor .55 → .85, Napalm 12 → 24/s, Bombard masteries 75 → 35 gold and Bombard upgrades 55/65 → 40/40 gold. | 28 / 2 / 0 | 181 / 129 / 63 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 85.136 |
| 4 | Ballista L2 damage 76 → 80, Tesla interval .38 → .40 s, Venom dose 8/12/17 → 10/14/19 per second, Siege Bolt factor 1.5 → 2.25, Ballista masteries 90 → 60 gold, boss pulse freeze .4 → .8 s, Bombard build 110 → 95 gold, Cluster factor .55 → .70, Napalm 12 → 20/s, Bombard masteries 75 → 50 gold. | 28 / 2 / 0 | 150 / 70 / 28 | Ballista, Tesla Coil, Venom Spire | 79.529 |
| 5 | From trial 3, Treant HP 2,400 → 3,400, Ballista masteries 45 → 80 gold, Deep Freeze interval 3 → 4 s. | 28 / 2 / 0 | 181 / 129 / 63 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 100.427 |
| 6 | From trial 3, enemy HP multiplier .85 → .88 on Squire and 1.20 → 1.25 on Warlord. | 12 / 2 / 0 | 175 / 129 / 55 | Ballista, Tesla Coil, Venom Spire, Standard Bombard | 145.926 |

The Ballista and Venom take branches originally lost too often. Trials raised their damage or reduced their costs. Tesla’s take branch won too often, so the trials reduced its first hit or slowed its cadence. The Bombard Standard fork reached three distinct gameplay decisions on each side in trials 3, 5 and 6. The late masteries often cleared the same wave with the same leaks and lives. Different spending or clear times do not decide a combat fork.

D2 trials 1 and 2 tested affordability and damage at different levels. Trial 4 tested larger individual Siege Bolt hits and longer boss freeze alongside cheaper Bombard access. Trial 5 raised Treant HP and Ballista mastery prices and lengthened the pulse interval to test a harder boss and later or weaker mastery interventions. Its six win counts and four focused option passes matched trial 3. Trial 6 instead targeted the two difficulty bands that trial 3 missed.

Trial 1 missed both competent Squire (115/200, 57.5%, below 75%) and Knight (61/200, 30.5%, below 40%). Trial 4 missed Knight (70/200, 35%). Trial 2 exceeded the Warlord ceiling by two wins. Trials 3 and 5 exceeded the Squire and Warlord ceilings by one and three wins respectively. Trial 6 won 175/129/55, but its 1.25 Warlord multiplier gives 185.625% HP and shield with Giant’s Rime and Thick Hides. D2 retained v2.9 after its hard-coded quote check failed. The production door already used the live modifiers. D3 corrected the test expectation, which had fixed the Warlord/Rime value at 178.2%, to derive the expected quote from the difficulty multiplier. The product is 1.25 × 1.10 × 135% = 185.625%.

The original Knight forks identify three directional problems in **exclusive whole-run wins**: Ballista 1 take / 9 hold, Tesla 11/1 and Venom 1/8. With the corrected hold, the selected candidate gives 2/5, 8/3 and 3/6, respectively. All three selected margins are inside the six-win cap. Each row below gives the reason for retaining a numerical change and the comparison that bears on it. Trial 3 bundled the tower changes. Trial 6 varied difficulty factors from that same parent. [v2.9 fork counts](../balance/pack-d2/paired-summary.tsv) · [Trial 3](../balance/pack-d2/iterations/3/paired-summary.tsv) · [Selected numbers with the historical comparator](../balance/pack-d3/paired-summary.tsv) · [Selected numbers with the corrected comparator](../balance/pack-d4/paired-summary.tsv)

| Retained change from v2.9 | Problem and intended mechanism | Measured comparison |
| --- | --- | --- |
| Squire HP/shield .85→.88 | Trial 3 exceeded the Squire ceiling by one win. Increase durability only on this difficulty. | Competent Squire 181→175/200. |
| Warlord HP/shield 1.20→1.25 | Trial 3 exceeded the Warlord ceiling by three wins. Increase the HP/shield load per wave. | Warlord 63→55/200. Knight stayed at 129. |
| Ballista L2 damage 76→80 | The build fork favored holding. Raise the value of the first upgrade while preserving the L1 price, footprint and pierce count. | Ballista passed in trial 3 and the selected candidate. |
| Tesla interval .38→.40 s | Its take branch exceeded the win-gap cap. Reduce shot and chain frequency while keeping its jump rules. | Exclusive take/hold wins on v2.9 were 11/1 (margin +10). With the historical comparator, the selected numerical package gave 7/3 (+4). Correcting the hold on those same numbers gave 8/3 (+5). The first change measures the whole tuning package. The second measures the comparator correction. |
| Venom dose 8/12/17→12/16/22 HP/s | Its take branch lost too often. Increase HP pressure against armor and shields while keeping poison duration and targeting. | The seven-win hold advantage became three. The selected L3 dose inside Brittle is 30.8 HP/s. |
| Siege Bolt interval 1.40→1.05 s | Late Ballista masteries produced little gameplay separation. More high-damage piercing shots should shorten armored engagements. | Warden kill 111 ticks earlier in the lane comparison below. Siege Bolt’s selected run fork still has 0/30 gameplay decisions either way. |
| Ballista mastery fees 90→45 | Let either mastery compete against ordinary purchases at an earlier countdown. | The selected forks still yield 0–0 gameplay for both Siege Bolt and Repeater. Price accessibility alone establishes no run-level advantage. |
| Deep Freeze interval 6→3 s | The hold branch had only two gameplay decisions in v2.9. More frequent area control could change the next leak. | The selected take/hold gameplay split is 6/1. The shield-train fixture improved by two kills. |
| Bombard upgrades 55/65→40/40 | Earlier L3 eligibility creates more funded opportunities for a Bombard mastery or Standard. | Standard Bombard moved from 0/2 gameplay decisions to 3/3. The full package also changed the mastery fee. |
| Bombard mastery fees 75→35 | At v2.9 prices both Napalm and Cluster produced 0–0 gameplay forks. Lower the cash needed to choose either. | Both remain failed at 1/0 gameplay decisions. |
| Napalm patch 12→24 HP/s | Increase damage while enemies spend time in the patch, retaining the four-second duration. | The last wolf died at tick 338 versus 394 on the v2.9 Napalm board. |
| Cluster shell factor .55→.85 | More damage per shell should reward overlap on packed paths. | On the Stalker train, selected Cluster killed 10/10 against 7/10 previously. The Warden fixture also shows a stronger single-target result. |

The act-II price hypothesis remains open. D3 trial 1 as a whole changed Ballista prices, Bombard price, pulse duration, Frostbite, Cluster and Napalm. Its Knight result fell from 129 to 69 wins. A trial changing only Bombard’s build price would isolate that contribution.

## Pack D3 tuning history

The candidate rankings and paired counts in this section are the historical D3 measurements. The D4 rerun below supplies the release verdicts.

Batch wall times for D3 trials 1–4 are **historically reported** in the D3 report at commit `621fafb`. [D3 report, trial table](https://github.com/HONGKONGBALL/3206project/blob/621fafb565f19f88efdaafb5bebf6a58fd1b39e3/docs/climb-balance-report.md#pack-d3-tuning-history)

| Trial | Numerical change and parent | Naive S/K/W | Competent S/K/W | 30-pair passes in focused main screen | Batch seconds |
| --- | --- | --- | --- | --- | --- |
| 1 | From adopted D2 trial 6. Ballista upgrades 45/70 → 55/35 gold, Bombard build 110 → 90, ordinary pulse freeze 1.2 → .8 s, Frostbite reach 2.75 → 3.75 tiles and aura 12 → 30 HP/s, Cluster offset .8 → 1.25 tiles and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 124 / 69 / 24 | Cluster, Standard Bombard, Ballista, Tesla Coil, Venom Spire | 148.117 |
| 2 | From adopted D2 trial 6. Frostbite reach 2.75 → 4 tiles and aura 12 → 36 HP/s, ordinary pulse freeze 1.2 → .9 s, Cluster offset .8 → 1.25 and Napalm radius 1.1 → 1.5 tiles, Siege Bolt factor 1.5 → 2 and Banner build 90 → 75 gold. | 12 / 2 / 0 | 179 / 126 / 50 | Ballista, Tesla Coil, Venom Spire, War Banner | 506.068 |
| 3 | From D3 trial 1. Restore ordinary Ballista upgrades to 45/70 and Bombard build to 110. Raise Frostbite aura 30 → 64 HP/s, Ballista masteries 45 → 115 and Bombard masteries 35 → 85 gold to shift the first affordable mastery to a different wave. | 12 / 2 / 0 | 173 / 127 / 55 | Standard Bombard, Ballista, Tesla Coil, Venom Spire | 468.112 |
| 4 | From adopted D2 trial 6. Frostbite reach 2.75 → 4.25 tiles and aura 12 → 48 HP/s, Banner L1/L2 speed 15/22 → 21/25%, Deep Freeze boss freeze .4 → .2 s and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 176 / 126 / 54 | Deep Freeze, Ballista, Tesla Coil, Venom Spire | 481.609 |

Focus columns use the first eligible main seeds with a maximum of 30 per option. The trial files give each fork count and its exclusive run, gameplay and spend decisions. The selected candidate’s acceptance and extended denominators appear separately below. [Four trial cohorts and forks](../balance/pack-d3/iterations/)

Trial 1 moved the costs of the ordinary purchases ahead of mastery and tested area coverage through a wider Cluster spread, larger Napalm patch and larger Frostbite disk. Cluster became decisive in both directions, while the package missed the Squire and Knight bands. Trial 2 kept ordinary Ballista and Bombard prices at control values, tested a larger individual Siege Bolt hit and made Banner cheaper to build. It closed Banner at a cost of four other passes. Trial 3 restored the ordinary prices from trial 1 and raised the mastery fees to move the first affordable decision later. It recovered the ladder while matching the control’s set of option passes. Trial 4 tested stronger low-level Banner speed, more Frostbite reach and damage, wider fire coverage and less boss freeze per pulse. Deep Freeze passed there, while three previously passing options failed.

Among the ladder-qualified candidates, compare complete individual-option passes, then the five targeted options on equal counts: Siege Bolt, Deep Freeze, Napalm, Cluster and Frostbite Spire. On a further tie prefer fewer measured failures, then fewer numerical changes. Count a short observational screen separately from an exercised 30-pair verdict.

Trial 1 shows how the Bombard fork can matter on act II. On seed 9, buying Cluster at (14,7) entering floor 4 cleared 15 waves over the run. Buying the alternative Ballista cleared 13. On seed 20, taking Napalm at the same site instead of Cluster reduced leaks from 27 to 26 and finished with one more life. On trial 4 seed 46, buying Deep Freeze at (16,3) on floor 3 reached floor 5 and cleared 19 waves. The alternative upgrade reached floor 3 and cleared 11. On seed 8, the 45-gold Ballista upgrade on floor 2 led to a summit win, while buying Deep Freeze for 100 gold led to defeat on floor 6. These are whole-run consequences of the first fork. The seed records preserve subsequent purchases on both sides.

On the adopted trial-6 control, Frostbite was occasionally the better purchase. The first 30 forks gave it one exclusive run win and one other gameplay decision. Holding likewise won one run and one other decision. Both branches therefore fell one seed short. This differs from the earlier v2.9 result, where taking never won a gameplay comparison.

**Selected D2 trial 6.** The historical D3 comparator tied the control and D3 trial 3 at 34 passes. D4 reran only the selected control under the corrected comparator, yielding 34 passes. The ranking of D3 trials 2, 3 and 4 relative to the control under that comparator remains unresolved.

In the historical comparison, trial 2 closed War Banner but reopened Bombard Standard, Plague, Corrosion and Glass Spire. Trial 4 closed Deep Freeze but reopened Bombard Standard, Brittle and Plague. Trial 3 reproduced the same set of 34 individual passes as the control with seven additional changes. The saved cohorts establish ladder passes for trials 2, 3 and 4. Their four-suite assertion status is **insufficient evidence** because their individual test outputs were not retained. The selected candidate’s four fresh assertion transcripts are available in the [suite index](../balance/pack-d4/assertions.tsv). The control keeps the Ballista, Tesla Coil, Venom Spire and Bombard Standard passes. The records identify each comparison by cohort hash and stat manifest. [Candidate-by-candidate evidence](../balance/pack-d3/release/candidate-comparison.tsv)

| Ladder-qualified candidate | Passed options | Failed options | Insufficient evidence | Named D3 debts passing | Paired seeds across rows |
| --- | --- | --- | --- | --- | --- |
| adopted trial 6 | 34 | 8 | 10 | 0 | 1260 |
| D3 2 | 31 | 11 | 10 | 0 | 1260 |
| D3 3 | 34 | 8 | 10 | 0 | 1260 |
| D3 4 | 32 | 10 | 10 | 1 | 1260 |

## How the selected masteries play

These comparisons replay the §11.1 straight lane using v2.9 game code at `8b39739` and selected code at `621fafb`. Each board has a default-targeting level-3 Ballista at (10,4) and the named mastery at (9,4). The ordinary train has ten identical enemies at the species’ spawn interval. The boss starts alone with its normal abilities. Times below are combat ticks from wave start to the last recorded kill or escape. Each source ledger records the enemy ID, starting pools, outcome, tick and remaining HP. These are encounter measurements separate from the frozen purchase table. [v2.9 encounter events](../balance/pack-d3/release/v2.9/role-events.tsv) · [Selected encounter events](../balance/pack-d3/release/selected/role-events.tsv) · [Fixture implementation](../balance/pack-d3/release/MasteryEncounters.java)

| Encounter | v2.9 | Selected | Role supported by the encounter |
| --- | --- | --- | --- |
| Siege Bolt / Repeater against the armored Warden | Both killed, ticks 1493 / 1533 | Both killed, ticks 1382 / 1533 | Faster Siege Bolt shortened the kill by 111 ticks. Repeater retained a rapid single-target advantage on the wolf train, killing 10/10 against Siege Bolt’s 8/10 in both builds. The fixed Knight forks still yielded 0–0 gameplay decisions for each mastery. |
| Napalm / Cluster against Snow Stalkers | Both killed 7/10 | 7/10 / 10/10 | Cluster’s three 76.5-damage shells cleared the train by tick 500. Faster wolves gave a different ordering: both killed 10/10, with the final selected kill at tick 338 for Napalm and 394 for Cluster. The fire patch gives Napalm a measurable advantage on that layout. |
| Napalm / Cluster against the Warden | Both escaped | Napalm let the Warden escape, Cluster killed at tick 1567 | Stronger overlapping shells also improved single-boss damage. Cluster’s advantage extends beyond packs on this lane. |
| Deep Freeze / Brittle against Shieldbearers | 8/10 / 9/10 kills | 10/10 / 9/10 kills | The shorter pulse interval improved this shielded train. Against slow-immune Stalkers both Beacon boards killed 4/10 in both builds. |
| Deep Freeze / Brittle against bosses | Warden escaped at ticks 2631 / 2522 | Warden escaped at ticks 2659 / 2522 | Deep Freeze bought more time on this lane. Against the Treant, Brittle still removed more HP: its gain over the companion was 50.28 percentage points against 36.41 for Deep Freeze in both builds. |

The prices determine when these roles can first appear in a run. The 30-pair Knight verdicts count wins, floors, waves, leaks and lives. That distinction explains how the lane can show a faster Warden kill while the Siege Bolt purchase still fails its run-level test. The separate boss fixtures exercise the Colossus family’s HP and split timing and the Giant’s distance-limited freeze and thaw. [Candidate scores](../balance/pack-d3/release/selected/role-scores.tsv) · [v2.9 scores](../balance/pack-d3/release/v2.9/role-scores.tsv) · [Boss events](../balance/pack-d3/fixtures/boss-fixtures.tsv)

The role comparisons cover six masteries across seven enemy columns from v2.9 to the selected build. From the original baseline to the selected build, three questions remain **open**. How much did Tesla’s shorter firing interval and longer range improve its performance against packs? Did higher Raider HP make armor counters more valuable? Did lower Warden HP reduce the need for sustained boss damage? The historical cohorts varied these numbers together with other adjustments. [Pack D tuning history](#pack-d-tuning-history) · [Encounter roster](../balance/pack-d3/release/MasteryEncounters.java)

## Option adoption and forks

### Acceptance screen through seed 2199

Each main or supplemental cell gives **wins/takers · wins/decliners** among distinct eligible competent Knight runs. Winning picks count takers among all eligible wins in that row’s prefix. Screen eligibility requires a legal, affordable opportunity. More builds or offers in the same run add no observations.

With at least 30 eligible wins, winning adoption **below 10% or above 80%** refers the option. Both endpoints are inside the band. Independently, with **at least 30 takers and 30 decliners**, an absolute group win-rate gap **≥20 percentage points** refers it. Apply both rules first to the main cohort and again to the combined prefix. For Tesla Coil, all 144 eligible winners took it and none of the 30 decliners won. Either combined screen triggers a fork. [All counts, stopping seeds and triggers](../balance/pack-d4/acceptance-screen.tsv)

| Option | Main | Supplemental prefix | Winning picks | Adoption screen | Rate-gap screen |
| --- | --- | --- | --- | --- | --- |
| Ballista | 129/200 · 0/0 | 1268/2000 · 0/0 | 1397/1397 | refer | insufficient evidence (decliners 0/30) |
| Tesla Coil | 129/179 · 0/21 | 15/32 · 0/9 | 144/144 | refer | refer |
| Chill Beacon | 129/184 · 0/16 | 90/132 · 0/14 | 219/219 | refer | refer |
| Bombard | 129/145 · 0/17 | 49/58 · 0/13 | 178/178 | refer | refer |
| Venom Spire | 105/146 · 24/27 | 7/17 · 2/3 | 112/138 | refer | below threshold |
| War Banner | 129/159 · 0/7 | 737/920 · 0/23 | 866/866 | refer | refer |
| Railgun | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Siege Engine | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Arc Blight | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Cryo Mortar | 0/0 · 2/2 | 0/0 · 11/11 | 0/13 | insufficient evidence (wins 13/30) | insufficient evidence (takers 0/30, decliners 13/30) |
| Frostbite Spire | 0/0 · 2/2 | 0/0 · 47/50 | 0/49 | refer | insufficient evidence (takers 0/30) |
| Standard Ballista | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 2/2 | 0/2 | insufficient evidence (wins 2/30) | insufficient evidence (takers 0/30, decliners 2/30) |
| Standard Bombard | 2/2 · 127/129 | 13/13 · 1255/1296 | 15/1397 | refer | insufficient evidence (takers 15/30) |
| Standard Venom Spire | 0/0 · 1/1 | 0/0 · 9/10 | 0/10 | insufficient evidence (wins 10/30) | insufficient evidence (takers 0/30, decliners 11/30) |
| Standard | 2/2 · 127/129 | 13/13 · 1255/1297 | 15/1397 | refer | insufficient evidence (takers 15/30) |
| Siege Bolt | 0/0 · 43/52 | 0/0 · 356/449 | 0/399 | refer | insufficient evidence (takers 0/30) |
| Repeater | 43/52 · 0/0 | 356/449 · 0/0 | 399/399 | refer | insufficient evidence (decliners 0/30) |
| Storm Coil | 0/0 · 0/0 | 0/0 · 5/5 | 0/5 | insufficient evidence (wins 5/30) | insufficient evidence (takers 0/30, decliners 5/30) |
| Overload | 0/0 · 0/0 | 5/5 · 0/0 | 5/5 | insufficient evidence (wins 5/30) | insufficient evidence (takers 5/30, decliners 0/30) |
| Deep Freeze | 2/3 · 81/104 | 12/12 · 743/940 | 14/838 | refer | insufficient evidence (takers 15/30) |
| Brittle | 1/1 · 82/106 | 14/14 · 741/938 | 15/838 | refer | insufficient evidence (takers 15/30) |
| Napalm | 129/132 · 0/10 | 392/411 · 0/20 | 521/521 | refer | refer |
| Cluster | 129/142 · 0/0 | 1268/1385 · 0/6 | 1397/1397 | refer | insufficient evidence (decliners 6/30) |
| Plague | 0/0 · 67/83 | 0/0 · 674/800 | 0/741 | refer | insufficient evidence (takers 0/30) |
| Corrosion | 3/3 · 64/80 | 13/16 · 661/784 | 16/741 | refer | insufficient evidence (takers 19/30) |
| War Drums | 66/66 · 62/64 | 0/0 · 0/0 | 66/128 | within band | below threshold |
| Tithe | 79/82 · 50/52 | 0/0 · 0/0 | 79/129 | within band | below threshold |
| Whetstone | 128/145 · 1/27 | 2/3 · 0/3 | 130/131 | refer | refer |
| Lone Watch | 128/150 · 1/26 | 5/11 · 0/4 | 133/134 | refer | refer |
| Tight Ranks | 125/141 · 4/29 | 2/4 · 0/1 | 127/131 | refer | refer |
| Quartermaster | 129/160 · 0/13 | 144/176 · 1/17 | 273/274 | refer | refer |
| Scrap Dealer | 129/158 · 0/14 | 184/222 · 0/16 | 313/313 | refer | refer |
| Early Bird | 129/158 · 0/12 | 224/279 · 0/18 | 353/353 | refer | refer |
| Field Rations | 125/147 · 4/25 | 14/23 · 1/5 | 139/144 | refer | refer |
| Ember Purse | 129/153 · 0/11 | 230/286 · 2/19 | 359/361 | refer | refer |
| Barbed Bolts | 127/155 · 1/5 | 1016/1254 · 3/25 | 1143/1147 | refer | refer |
| Conductor | 90/93 · 36/62 | 0/0 · 0/0 | 90/126 | within band | refer |
| Wide Beacon | 98/104 · 31/58 | 0/0 · 0/0 | 98/129 | within band | refer |
| Heavy Powder | 100/102 · 28/39 | 0/0 · 0/0 | 100/128 | within band | refer |
| Lingering Venom | 87/93 · 40/49 | 0/0 · 0/0 | 87/127 | within band | below threshold |
| Gilded Banner | 93/93 · 32/44 | 0/0 · 0/0 | 93/125 | within band | refer |
| Apprentice | 122/143 · 6/23 | 26/32 · 2/7 | 148/156 | refer | refer |
| Master Smith | 126/145 · 2/19 | 41/51 · 4/11 | 167/173 | refer | refer |
| Executioner | 107/116 · 10/13 | 114/122 · 15/17 | 221/246 | refer | below threshold |
| Chain Reaction | 105/113 · 8/14 | 79/86 · 12/16 | 184/204 | refer | refer |
| Overtime | 101/106 · 15/19 | 109/120 · 10/11 | 210/235 | refer | below threshold |
| Second Wind | 104/116 · 12/17 | 85/89 · 10/13 | 189/211 | refer | below threshold |
| Cartographer | 108/118 · 12/16 | 136/152 · 8/14 | 244/264 | refer | refer |
| Glass Spire | 99/103 · 10/12 | 135/141 · 15/18 | 234/259 | refer | below threshold |
| Treant Heart | 128/141 · 1/4 | 1262/1435 · 5/19 | 1390/1396 | refer | insufficient evidence (decliners 23/30) |
| Giant’s Rime | 129/161 · 0/0 | 1260/1527 · 6/12 | 1389/1395 | refer | insufficient evidence (decliners 12/30) |

### Extended screen through seed 6199

Including the aggregate, the acceptance table has 10 short winning-adoption screens and 23 short rate-gap screens. In the extension those counts are 10 and 16. The same stopping rule and fixed player give the following rows additional observations after seed 2199. For every other row the acceptance counts also give the extended result. Six individual rate-gap screens reach their minimum only in this extension: Standard Bombard, Deep Freeze, Brittle, Corrosion, Treant Heart and Giant’s Rime. Aggregate Standard reaches it here as well. The last seed used in any selected paired verdict was **1361**. All 42 exercised options therefore have their 30 distinct pairs within the acceptance budget. [Complete extended screen](../balance/pack-d4/extended-screen.tsv) · [Supplemental seed rows](../balance/pack-d3/supplemental.tsv.gz)

| Option | Main | Supplemental prefix | Winning picks | Adoption screen | Rate-gap screen |
| --- | --- | --- | --- | --- | --- |
| Ballista | 129/200 · 0/0 | 3823/6000 · 0/0 | 3952/3952 | refer | insufficient evidence (decliners 0/30) |
| Cryo Mortar | 0/0 · 2/2 | 0/0 · 25/25 | 0/27 | insufficient evidence (wins 27/30) | insufficient evidence (takers 0/30, decliners 27/30) |
| Frostbite Spire | 0/0 · 2/2 | 0/0 · 127/136 | 0/129 | refer | insufficient evidence (takers 0/30) |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 1/1 | 0/1 | insufficient evidence (wins 1/30) | insufficient evidence (takers 0/30, decliners 1/30) |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 6/6 | 0/6 | insufficient evidence (wins 6/30) | insufficient evidence (takers 0/30, decliners 6/30) |
| Standard Bombard | 2/2 · 127/129 | 28/28 · 2811/2896 | 30/2968 | refer | below threshold |
| Standard Venom Spire | 0/0 · 1/1 | 0/0 · 16/19 | 0/17 | insufficient evidence (wins 17/30) | insufficient evidence (takers 0/30, decliners 20/30) |
| Standard | 2/2 · 127/129 | 28/28 · 2811/2898 | 30/2968 | refer | below threshold |
| Siege Bolt | 0/0 · 43/52 | 0/0 · 1149/1463 | 0/1192 | refer | insufficient evidence (takers 0/30) |
| Repeater | 43/52 · 0/0 | 1149/1463 · 0/0 | 1192/1192 | refer | insufficient evidence (decliners 0/30) |
| Storm Coil | 0/0 · 0/0 | 0/0 · 6/6 | 0/6 | insufficient evidence (wins 6/30) | insufficient evidence (takers 0/30, decliners 6/30) |
| Overload | 0/0 · 0/0 | 6/6 · 0/0 | 6/6 | insufficient evidence (wins 6/30) | insufficient evidence (takers 6/30, decliners 0/30) |
| Deep Freeze | 2/3 · 81/104 | 25/27 · 1539/1949 | 27/1647 | refer | below threshold |
| Brittle | 1/1 · 82/106 | 27/29 · 2124/2683 | 28/2234 | refer | below threshold |
| Cluster | 129/142 · 0/0 | 3823/4135 · 0/23 | 3952/3952 | refer | insufficient evidence (decliners 23/30) |
| Plague | 0/0 · 67/83 | 0/0 · 2042/2379 | 0/2109 | refer | insufficient evidence (takers 0/30) |
| Corrosion | 3/3 · 64/80 | 23/27 · 1051/1239 | 26/1141 | refer | below threshold |
| Treant Heart | 128/141 · 1/4 | 1943/2211 · 6/26 | 2071/2078 | refer | refer |
| Giant’s Rime | 129/161 · 0/0 | 2775/3326 · 15/30 | 2904/2919 | refer | refer |

### Corrected opening comparison

On Knight seed 0, the ordinary first build is Ballista at (13,8). The D3 Chill Beacon hold bought Tesla at (13,6), and the Tesla hold bought Ballista at (8,4). Both corrected branches now match the ordinary opening. All 30 Chill Beacon holds open with Ballista, up from 20. Their final gameplay and spend decisions are identical to D3 despite the changed commands.

Of 1,260 pairs, 88 hold receipts changed, 27 had a different final gameplay tuple and 33 changed decision category. All take receipts reproduced. The remaining 37 paired options also reproduced on the hold side. All 52 individual verdicts held, including the eight failures. D4 kept the selected numbers. [Per-option changes and seed IDs](../balance/pack-d4/pair-changes.tsv) · [Full corrected receipts](../balance/pack-d4/pairs.tsv.gz)

| Option | Changed holds / 30 | Changed final gameplay | Changed decision |
| --- | ---: | ---: | ---: |
| Tesla Coil | 10 | 6 | 2 |
| Chill Beacon | 10 | 0 | 0 |
| Bombard | 25 | 6 | 10 |
| Venom Spire | 19 | 5 | 9 |
| War Banner | 24 | 10 | 12 |

### Referral and paired decision by option

The grounds column names the triggers in the acceptance data. “Both” means the main and combined screens triggered the same rule. All 42 exercised rows are in the D4 plan. Where neither acceptance statistic triggered a fork, the specific prior comparison is shown. Aggregate Standard summarizes its five carriers. The TSVs above give main, combined and extended grounds independently. [D4 suspect list](../balance/pack-d4/suspects.txt) · [Per-pair commands and outcomes](../balance/pack-d4/pairs.tsv.gz)

| Option | Grounds for fork | Pairs | Exclusive run wins T/H | Other gameplay T/H | Spend only T/H | Verdict |
| --- | --- | ---: | --- | --- | --- | --- |
| Ballista | both adoption | 30 | 2/5 | 5/13 | 4/1 | passed |
| Tesla Coil | both adoption, combined rate gap | 30 | 8/3 | 16/2 | 0/1 | passed |
| Chill Beacon | both adoption, combined rate gap | 30 | 4/3 | 8/3 | 7/5 | passed |
| Bombard | both adoption, combined rate gap | 30 | 2/1 | 2/4 | 14/4 | passed |
| Venom Spire | both adoption | 30 | 3/6 | 3/4 | 6/6 | passed |
| War Banner | both adoption, combined rate gap | 30 | 0/5 | 0/7 | 7/7 | failed · branch decisions |
| Railgun | — | 0 | — | — | — | insufficient evidence |
| Siege Engine | — | 0 | — | — | — | insufficient evidence |
| Arc Blight | — | 0 | — | — | — | insufficient evidence |
| Cryo Mortar | — | 0 | — | — | — | insufficient evidence |
| Frostbite Spire | combined adoption | 30 | 1/1 | 1/1 | 5/7 | failed · branch decisions |
| Standard Ballista | — | 0 | — | — | — | insufficient evidence |
| Standard Tesla Coil | — | 0 | — | — | — | insufficient evidence |
| Standard Chill Beacon | — | 0 | — | — | — | insufficient evidence |
| Standard Bombard | both adoption | 30 | 0/0 | 3/3 | 17/5 | passed |
| Standard Venom Spire | — | 0 | — | — | — | insufficient evidence |
| Standard | carrier summary | 0 | — | — | — | aggregate |
| Siege Bolt | both adoption | 30 | 0/0 | 0/0 | 0/0 | failed · branch decisions |
| Repeater | both adoption | 30 | 0/0 | 0/0 | 3/5 | failed · branch decisions |
| Storm Coil | — | 0 | — | — | — | insufficient evidence |
| Overload | — | 0 | — | — | — | insufficient evidence |
| Deep Freeze | both adoption | 30 | 0/1 | 6/0 | 11/11 | failed · branch decisions |
| Brittle | both adoption | 30 | 1/3 | 2/2 | 11/10 | passed |
| Napalm | both adoption, combined rate gap | 30 | 0/0 | 1/0 | 3/2 | failed · branch decisions |
| Cluster | both adoption | 30 | 0/0 | 1/0 | 4/1 | failed · branch decisions |
| Plague | both adoption | 30 | 0/1 | 3/4 | 9/11 | passed |
| Corrosion | both adoption | 30 | 1/1 | 3/3 | 10/11 | passed |
| War Drums | historical D2 pair | 30 | 0/0 | 2/5 | 19/3 | failed · branch decisions |
| Tithe | historical D2 pair, D3 trial 2 | 30 | 0/0 | 0/4 | 24/2 | passed |
| Whetstone | both adoption, combined rate gap | 30 | 3/2 | 14/5 | 4/0 | passed |
| Lone Watch | both adoption, combined rate gap | 30 | 1/2 | 11/8 | 3/2 | passed |
| Tight Ranks | both adoption, combined rate gap | 30 | 3/4 | 10/5 | 2/1 | passed |
| Quartermaster | both adoption, combined rate gap | 30 | 6/2 | 10/5 | 2/3 | passed |
| Scrap Dealer | both adoption, combined rate gap | 30 | 4/1 | 12/6 | 5/2 | passed |
| Early Bird | both adoption, combined rate gap | 30 | 5/1 | 6/10 | 0/8 | passed |
| Field Rations | both adoption, combined rate gap | 30 | 0/5 | 15/9 | 0/0 | passed |
| Ember Purse | both adoption, combined rate gap | 30 | 3/1 | 11/10 | 4/1 | passed |
| Barbed Bolts | both adoption, combined rate gap | 30 | 1/2 | 11/11 | 3/0 | passed |
| Conductor | both rate gap | 30 | 2/5 | 7/13 | 0/0 | passed |
| Wide Beacon | both rate gap | 30 | 3/5 | 7/9 | 2/4 | passed |
| Heavy Powder | both rate gap | 30 | 2/2 | 5/7 | 7/5 | passed |
| Lingering Venom | historical D2 pair | 30 | 2/1 | 6/7 | 5/6 | passed |
| Gilded Banner | both rate gap | 30 | 1/3 | 6/5 | 7/7 | passed |
| Apprentice | both adoption, combined rate gap | 30 | 2/2 | 7/9 | 4/6 | passed |
| Master Smith | both adoption, combined rate gap | 30 | 6/2 | 13/2 | 4/2 | passed |
| Executioner | both adoption | 30 | 1/2 | 11/5 | 1/1 | passed |
| Chain Reaction | both adoption, combined rate gap | 30 | 2/1 | 3/10 | 0/7 | passed |
| Overtime | both adoption | 30 | 1/1 | 11/4 | 3/1 | passed |
| Second Wind | both adoption | 30 | 0/1 | 8/9 | 3/5 | passed |
| Cartographer | both adoption, combined rate gap | 30 | 4/1 | 5/4 | 4/6 | passed |
| Glass Spire | both adoption | 30 | 0/1 | 15/6 | 1/4 | passed |
| Treant Heart | both adoption | 30 | 1/2 | 15/11 | 0/1 | passed |
| Giant’s Rime | both adoption | 30 | 1/1 | 9/9 | 3/2 | passed |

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

**Door wallets and Champion kill cap — passed.** On seed 0 the competent Knight cleared both Mill Stream branches. The Champions branch spawned four Champions, killed three and posted 11 shards. Calm posted 6. A separate fixture compared four Champion kills with zero under otherwise identical conditions. The award increased by three shards, as required by the cap. [Door settlements](../balance/pack-d3/fixtures/champions-summary.tsv) · [Per-wave Champions](../balance/pack-d3/fixtures/champions-waves.tsv)

**Separate production entries for the omen and kill awards (§11.1) — insufficient evidence.** The checker reconstructs +2 from the chosen omen and +3 from the recorded kills. The Champions wallet reconciles to 4 base + 2 savings + 2 omen + 3 kills = 11. The Calm wallet reconciles to 4 base + 2 savings = 6. Closing this item requires capturing both raw award entries at production settlement for each door. [Settlement checker](../src/towerdefense/climb/sim/ChampionDoorCheck.java) · [Production settlement](../src/towerdefense/climb/run/FloorReward.java)

The camp fork bought its 14-shard blueprint from 17, then rerolled for three. The purchased slot stayed sold. [Camp cards and wallets](../balance/pack-d3/fixtures/camp.tsv)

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

## Open work before the 5 December delivery

**1. Qualify the served build first.** All four assertion-enabled suites passed on this revision. At M3 the lead should follow [the extraction and manifest check](#directory-for-browser-qualification), serve that verified directory, begin with a fresh score table and record one real-browser journey from title and difficulty selection through doors, battle, spoils, camp, every act transition and summit victory. Start a normal browser session and record the effective seed displayed by the game for each attempt. The owner or group member should record the tester, browser/version, seed, date, bundle and candidate hashes, checkpoints reached, input and music observations, final result, entered name and the score seen after restart. Exercise mouse and keyboard, record the score-path and playback observations specified above, enter a qualifying name, return to title, restart and verify the saved score. Retain every attempt and link the completed journey to the shipping-interface gate. If a different bundle is selected, apply §9 to that hash and rerun its shipping journey. At M3 close, record the first fallback hash with six passes. If none qualifies, record zero qualified fallbacks and keep shipment blocked. [Current gate records](../balance/pack-r6/gates.tsv) · [Four suite transcripts](../balance/pack-r6/assertions.tsv)

**2. Time human Knight attempts before M4 content lock.** Status **insufficient evidence**, with **0 documented attempts and 0 documented winning seeds**. The testers are the project owner and one group member. A proposed booking is **4 December, 14:00–16:00 China Standard Time (UTC+8)**. The lead must confirm the booking and content-lock time. Open the retained launcher with **`?seed=0`, `?seed=1`, then `?seed=2`, `?seed=3`, …** in order across testers. Record the effective seed alongside the URL. Keep every attempt until there are wins on at least two distinct seeds or the reserved window closes. Let the testers use 2× freely. [Attempt register status](../balance/pack-r6/attempt-status.tsv)

For each attempt record the tester, seed, bundle hash, result, floor reached and wall-clock entry into difficulty selection and the result screen. Per floor record disjoint countdown/build, active combat, choice and pause durations, timestamp each speed change and assign each transition to its incoming screen. Sum difficulty, door, spoils, blueprint and camp time per run. Report losses separately. Across **all wins** take the median total including pauses (target **25–35 min**) and the median of the per-run choice sums (**8–12 min**). For an even count use the mean of the middle two. At window close, fewer than two winning seeds leaves the human test at insufficient evidence. [Timing protocol](climb-design.md#112-balance-report-acceptance)

**3. Bound retuning by the rules cutoff.** Use the earlier of M3 close (4 December midday) and M4 content lock minus the confirmed human window and the measured main, supplemental and paired rerun allowance. Use the linked D4 batch times when scheduling the three jobs in sequence. Allow time for build, fixture verification and host contention. The precise cutoff depends on the lead’s confirmed clock times. Keep the selected candidate available for the two outstanding play sessions. [Rerun timings](../balance/pack-d4/run-timings.tsv)

| Priority for a numerical pass within that window | First measurement | Change and retest decision |
| --- | --- | --- |
| War Banner and War Drums | Replay the first affordable fork. Count adjacent eligible receivers, overlapping speed auras, extra road centres reached by Drums and shots landing before the first leak. Banner currently has 0/12 take/hold gameplay decisions and Drums 2/5. | If the Banner is affordable before it has receivers, test a build-price change alone. If receivers exist but Drums gains no usable centres, test its range increment alone. |
| Siege Bolt and Repeater | Inspect first leaks, armor, targets per bolt and shots before exit on the 30 ties. | Test one cadence or pierce value with the original alternative and sites. |
| Napalm and Cluster | In trial 1, act-II forks found two-sided mortar decisions. The whole trial took Knight from 129 to 69 wins. | Try a Bombard-only build-price change against the selected control. Check entry wave and funded mastery opportunities. |
| Deep Freeze and Frostbite Spire | Count enemies in the pulse at the first leak. For Frostbite compare both parent positions and enemy time inside each fusion disk. | Change one pulse or range value only if the first divergent wave supports the hypothesis. |
| Sparse options | Count funded adjacent level-3 parent pairs by carrier and recipe. For Storm Coil and Overload count funded L3 Tesla opportunities. | Use the specified acceptance seed budget. Publish additional scenarios separately as diagnostic evidence. |

Repeat the affected 30 distinct pairs and apply the three-decisions-per-side and six-win cap, then rerun the six main cohorts, both acceptance referrals and any resulting forks. Any change to the shipping build needs new bundle identity and the six §9 gate records. At cutoff retain the eight measured failures (War Banner, Frostbite Spire, Siege Bolt, Repeater, Deep Freeze, Napalm, Cluster and War Drums) and the ten insufficient-evidence rows (Railgun, Siege Engine, Arc Blight, Cryo Mortar, Standard Ballista, Standard Tesla Coil, Standard Chill Beacon, Standard Venom Spire, Storm Coil and Overload) unless new evidence changes their status. The lead’s 5 December shipment decision follows the six mandatory gates.

## Reproducing the evidence

From the repository root, run the current recipe with Temurin 21.0.13.1, Python 3, Node.js and Git.

```sh
sh balance/pack-r6/reproduce.sh "$(mktemp -d)"
```

The recipe exports game revision `719ad271ff04b57295f4fe5cbda7cd3d563e03e3` into scratch space, runs `build-web.sh`, compiles the complete source separately and compares every served class and asset. It compares the full main cohort, Mill replay, 29 fixture payloads, four suite transcripts, placement and timing calculations, WAV inventory and page-module checks. The R6 second-run log records matching hashes for the bundle, cohort and fixture comparison table. A fresh R7 run completed the entire recipe and records the SHA-256 of each of the four matching suite transcripts. [R7 repeat-run record](../balance/pack-r7/repeat-run.log) The journey’s child JVM uses the clean full compilation whose production classes matched the JAR. [Second run](../balance/pack-r6/second-run.log) · [Current recipe](../balance/pack-r6/reproduce.sh)

### Historical D4 reproduction at climb-report-r5

To regenerate the selected D4 cohorts, forks and fixtures, use a local repository containing that tag and the simulator base commit `d20acb67a74a46913911dae2270ecb1cb9efa5f6`. Use Temurin 21.0.13.1, Python 3, Node.js and Git with `clone --revision`.

The first checkout supplies the tagged report, recipe, D4 evidence package and historical archive at `balance/pack-d-v2.7-checkpoint.zip`. The second checkout supplies the older simulator sources and D3 fixtures. The recipe copies the archive from the handoff into the simulator checkout at the same relative path and checks its SHA-256 before rebuilding. [Historical archive](../balance/pack-d-v2.7-checkpoint.zip) · [Reproduction recipe](../balance/pack-d4/reproduce.sh)

```sh
set -eu
repo=$PWD
scratch=$(mktemp -d)
git clone --quiet --branch climb-report-r5 "$repo" "$scratch/handoff"
package="$scratch/handoff/balance/pack-d4"
git clone --quiet --revision=d20acb67a74a46913911dae2270ecb1cb9efa5f6 "$repo" "$scratch/tree"
(cd "$scratch/tree" && sh "$package/reproduce.sh" "$package" "$scratch/results")
```

The script verifies the retained ZIP hash, restores its complete `web/` directory and checks the individual files. It then applies the comparator and regression patch, compiles every source, rebuilds the browser bundle and checks its bytes. It runs all four assertion suites, the selected 1,200 main runs (both players, three difficulties, seeds 0–199), 6,000 supplemental competent Knight runs (seeds 200–6199), 1,260 paired forks (42 registered options × 30 seeds, both branches), both observation windows, the Mill replay and both versions of the mastery encounters (v2.9 and selected).

The six D2 and four D3 trial grids are retained measurements. To recompute the win columns in the tuning tables, decompress each trial’s `main.tsv.gz`, group by player and difficulty and count wins. All ten trial win counts match the published tables. The sibling paired summaries and focus ledgers supply the option columns. [Counts from the retained grids](../balance/pack-r7/trial-wins.tsv)

- D2 main rows: [trial 1](../balance/pack-d2/iterations/1/main.tsv.gz), [trial 2](../balance/pack-d2/iterations/2/main.tsv.gz), [trial 3](../balance/pack-d2/iterations/3/main.tsv.gz), [trial 4](../balance/pack-d2/iterations/4/main.tsv.gz), [trial 5](../balance/pack-d2/iterations/5/main.tsv.gz), [trial 6](../balance/pack-d2/iterations/6/main.tsv.gz).
- D3 main rows: [trial 1](../balance/pack-d3/iterations/1/main.tsv.gz), [trial 2](../balance/pack-d3/iterations/2/main.tsv.gz), [trial 3](../balance/pack-d3/iterations/3/main.tsv.gz), [trial 4](../balance/pack-d3/iterations/4/main.tsv.gz).

`FixedMapChecks` writes the four map ledgers and their independent replays. `WinnerSummit` selects the lowest winning competent Knight seed from the freshly generated main cohort and replays its summit. `ChampionDoorCheck` supplies both door traces. The verifier appends the published `fixtureLabel` and `statManifest` columns to the raw TSVs, preserving row order, tabs and LF endings. For each event stream it checks the original, the independent replay, the decompressed published archive and the two published SHA-256 values. It also checks the 18 existing fixtures and four supporting summaries or command lists. [Executable recipe](../balance/pack-d4/reproduce.sh) · [Archive conversion and checks](../balance/pack-d4/verify-ledgers.py) · [Published replay digests](../balance/pack-d3/fixtures/replay-digests.tsv)

The earlier D4 clean-clone run reproduced the release evidence. The 18 fixture payloads, four map ledgers, two door ledgers, winning summit and four supporting files all matched. The two versions of the mastery encounters, Mill command and loop traces, four suite transcripts, both cohort files, corrected receipts, option summary and screen audits also matched. [D4 clean execution record](../balance/pack-d4/clean-reproduction.log) · [29 payload comparisons](../balance/pack-d4/fixture-rerun.tsv)

The checkpoint-copy check **passed on the working tree prepared for the `climb-report-r5` tag** on 3 December. The amended recipe copied the historical ZIP into a fresh staging directory. The destination matched the source byte for byte and verified against the expected SHA-256, `40ca4e56d3dbf6f4fba74d3d7559803cfcd7b16cf23dd2a6bd2c47a134df5fdf`. [Working-tree check output](../balance/pack-d4/checkpoint-copy.log)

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
