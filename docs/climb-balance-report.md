# Tower Climb balance report

> The evidence files this report links to (about 156 MB) are not part of the submitted tree. They are kept unchanged at commit [`235ae18`](https://github.com/HONGKONGBALL/3206project/tree/235ae18f96986ae4337bc554585e603198e6910c/balance), and the links below open them there. See [balance/README.md](../balance/README.md).

## Release decision · revision 9 · 3 December 2026

**Measured commit `d0e3b13` (pack I). Served tester commit `7bd73f3` (pack J, rendering only). Shipment remains blocked.** The five documented passes out of six apply to the measured pack I hash. H1–H6 use the pack J ZIP, SHA-256 `077e20c6b6802fd8db23888addecbb746fec7cdab2fe59bd1ba321aa8b387eb8`. Pack J requires its own §9 records before shipment. [Tester bundle and build](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/build.log) The tested game revision is `d0e3b135bf09a7c8ff89095206d9770f128d120c` on `climb-v2`. Its rebuilt bundle passes the four combat checks and the difficulty ladder. **Zero fallback hashes have six documented passes.** The tags `climb-fallback-1` through `climb-fallback-9`, including `climb-fallback-3`, identify candidates. Of 52 individual options on pack I, **30 passed, 11 failed and 11 have insufficient evidence**. The aggregate Standard row is reported separately. The separate human Knight timing test has insufficient evidence, with zero attempts.

| §9 mandatory check on measured pack I | Status | Measured ZIP SHA-256 prefix | Evidence on the measured hash |
| --- | --- | --- | --- |
| Swing game loop and headless input replay | passed | `5b08a56e946b` | Seed 0, Mill Stream through spoils. Both clocks reproduced all 928 events and all 15 accepted inputs. The four 2× boundary comparisons also matched. [Full-floor record](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/mill/mill-replay.tsv) · [Boundary ledger checksums](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/fixture-rerun.tsv) |
| Warden terminal outcomes | passed | `5b08a56e946b` | Same-tick kill and lethal crossing gave victory. A living Warden crossing gave defeat. [Terminal events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/terminal.tsv) |
| Exactly-once settlement | passed | `5b08a56e946b` | The Treant floor and Warlord summit retained their settled wallets and scores after 30 more seconds. [Settlement events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/settlement.tsv) |
| Affordable six-wave summit | passed | `5b08a56e946b` | Knight/Calm, no relics, legal purchases, route-0 Warden killed, 535 gold and one final settlement. The input replay matched. [Cash ledger](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/summit-summary.tsv) |
| Shipping-interface progression | **insufficient evidence** | `5b08a56e946b` | **0 documented real-browser attempts.** The off-screen Swing journey reached all ten floors and restored the score on restart. [Attempt status](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv) · [Supporting Swing output](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/assertions/ClimbJourney.log) |
| Difficulty ladder | passed | `5b08a56e946b` | All 1,200 rows reproduced. Naive Knight won 2/200 with median floor 4. Competent wins were 175/128/59. [Rerun output](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main.log) · [Seed rows](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main.tsv.gz) |

The measured pack I bundle SHA-256 is `5b08a56e946b0b99a0601eed6a8e8e25eadc79c4fe52926b31fea567cfe1b985`. It covers a retained ZIP containing every file under `web/`, including the entry page, JAR, maps and assets. Each gate record carries this hash beside candidate stat-manifest SHA-256 `94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123`. The JAR is `1e50a5cc842e0fbaeb9463797b39a831233fa64aa4ff9fb546bb8695ce969b97`. Its embedded Squire/Knight/Warlord HP factors are **0.88/1.00/1.25**. All 226 production classes matched the clean compilation byte for byte. Served data and assets matched the test inputs by path and content. The cohort and combat reruns loaded production classes from that JAR first. [Six gate records](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/gates.tsv) · [Measured bundle](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity/served-bundle.zip) · [Per-file checksums](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity/web-files.sha256) · [Difficulty bytecode](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/difficulty-bytecode.txt)

**All six human assessments below are OPEN (not performed).** The browser journey blocks shipment of the identified bundle. The timing and two listening checks leave their respective timing and audio assessments open. The two §2.3 checks leave map and combat-art approval open at selection. The human procedure and blank result sheet appear under “Open work before the 5 December delivery.”

The measurements use the v2.13 rules. The current workspace design document is v2.15. The committed design in the served game revision is v2.14 (`git show 7bd73f3:docs/climb-design.md`). Both documentation revisions clarify the rules used here.

Between the measured and served commits, four production files changed: `src/towerdefense/climb/enemy/Wraith.java` draws the optional full-opacity phase overlay; `src/towerdefense/entity/Sprite.java` loads that overlay and selects optional small icons when both dimensions are at most 32 px; `src/towerdefense/entity/enemy/Enemy.java` and `src/towerdefense/entity/enemy/EnemyAppearance.java` share the painted scale between the body and overlay. The fifth file, `src/towerdefense/test/ClimbUiChecks.java`, tests those rendering paths. Simulation logic, rules, numbers, `data/` and `assets/` are unchanged. All 31 files under `src/towerdefense/climb/sim/` matched their entries in the measured manifest. The manifest covers the entire source tree, so its overall digest changed with those five files. [Commit diff statistics](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/source-diff.log) · [Simulator checksum checks](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/simulator-check.log) · [Pack J UI check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/ui-check.log)

### Directory for browser qualification

The tester ZIP was rebuilt with `sh build-web.sh` in a scratch export of `7bd73f36753be7c883cde492453aca3279aaee83`. Its **128-file manifest** has SHA-256 `bc9aaa7f63e09cdb0848811cc3c8f81e08d5f8bf1b2c02dcbeac5cc1fc87e26c`. All 226 packaged classes matched an independent compilation. Relative to pack I, only `web/game.jar` changed. Its new SHA-256 is `034bf0bf2b1d640340516d6d7711dfed1e1061507cc870dcc261c881cf34a6f3`. The packaged assets include the climb plinth and use the existing artwork for the optional small-icon and phase-overlay paths. The R7 stale-workspace comparison concerned an earlier 127-file bundle. [Tester ZIP](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/served-bundle.zip) · [Tester manifest](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/web-files.sha256) · [Build record](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/build.log) · [Historical workspace comparison](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r7/workspace-check.log)

From the repository root, run the following for each browser qualification session. Serve the extracted `$handoff/web` at the printed URL. Save `handoff.log` with the attempt, including failed journeys. It identifies the exact serving directory, bundle and manifest, and records the result for every file.

```sh
set -eu
evidence="$PWD/balance/pack-r8/identity-7bd73f3"
handoff=$(mktemp -d)
(
  cd "$evidence"
  shasum -a 256 -c bundle.sha256
  echo "bc9aaa7f63e09cdb0848811cc3c8f81e08d5f8bf1b2c02dcbeac5cc1fc87e26c  web-files.sha256" | shasum -a 256 -c -
  shasum -a 256 served-bundle.zip web-files.sha256
  cd "$handoff"
  unzip -q "$evidence/served-bundle.zip"
  test "$(find web -type f | wc -l | tr -d ' ')" = 128
  shasum -a 256 -c "$evidence/web-files.sha256"
  echo "Verified serving directory: $(pwd -P)/web"
) > "$handoff/handoff.log"
cat "$handoff/handoff.log"
echo "Open http://127.0.0.1:8000/ and retain $handoff/handoff.log"
python3 -m http.server 8000 --bind 127.0.0.1 --directory "$handoff/web"
```

The pack J handoff rehearsal verified all 128 files. The first real-browser attempt is pending. Its record must link the log from its own serving session and identify the browser/version, origin and effective seed. [Rehearsal log](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/handoff-rehearsal.log) · [Attempt register](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv)

### Score persistence and music checks

| Requirement | Verified off-screen on measured pack I | Human check on served pack J |
| --- | --- | --- |
| Browser score survives restart | Served bytecode uses relative `data/climb-scores.txt`. In the child JVM the working directory was a fixture directory named `files`, separate from the packaged resources. The Squire seed-0 journey saved a named score and read it back after restarting the controller. [Bytecode](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/bundle-paths.log) · [Child JVM setup](../src/towerdefense/test/ClimbJourney.java) · [Transcript](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/assertions/ClimbJourney.log) | **Open.** The expected CheerpJ location is `/files/data/climb-scores.txt`. In the qualification attempt, record the observed virtual file path and named score after saving, restart the served game in the same browser profile at the same origin, and record the name and score read back. |
| Desktop audio (§7) | The rebuilt inventory contains Greenwood (`greenwood.wav`), Frostpass (`frostpass.wav`), Cinderlands (`cinder.wav`), Boss (`boss.wav`) and Camp (`camp.wav`), plus the title loop `battle.wav`. [WAV inventory](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/measurements.txt) | **Open.** On desktop listen to three consecutive loop joins per climb track (15 joins). Record clicks or gaps at each join. Require zero. Confirm Camp continues from its current position through spoils → camp → doors. From a summit battle, hear Boss switch to Camp on victory and again on defeat. |
| Browser fallback audio (§7) | Java publishes cue and mute state to relative `music-state.txt`. The page polls `/files/music-state.txt` every 500 ms. Swing exercised six cue IDs. With a mock file reader and recording audio element, the shipped page switched Boss to Camp, kept the source on a repeated Camp cue and selected the title loop on media error. [Page check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/page-check.log) | **Open.** Enable the served page’s Music control. Listen to three consecutive joins on each of the same five climb tracks (15 joins) and record each result. Require zero audible clicks or gaps. Confirm uninterrupted Camp playback through spoils → camp → doors, then hear Boss switch to Camp on each summit outcome, victory and defeat. Link observations to the relevant attempts. |

## Evidence index

| Question | Retained evidence |
| --- | --- |
| Which build produced the pack I balance measurements? | [Build and class comparison](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/build.log), [measured files](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity/web-files.sha256), [simulator sources](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity/source-files.sha256) |
| Which directory do H1–H6 use? | [Pack J ZIP](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/served-bundle.zip), [128 checksums](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/web-files.sha256), [verified extraction](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/handoff-rehearsal.log), [simulator comparison](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/identity-7bd73f3/simulator-check.log) |
| What was fixed before the D4 forks ran? | [Plan](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/fork-plan.md), [42 options](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/suspects.txt), [registration hashes](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/registration.sha256) |
| Which decisions changed? | [D4 to R8 seed-level changes](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/pair-changes.tsv), [all R8 receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz), [53-row summary](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/summary.tsv) |
| Which screens referred each option? | [Acceptance](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/acceptance-screen.tsv), [extended screen](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/extended-screen.tsv) |
| What reproduced in the D4 clean clone? | [Execution log](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/clean-reproduction.log), [timed cohorts and forks](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/run-timings.tsv), [suite transcripts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/assertions.tsv), [ledger hashes](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/fixture-rerun.tsv) |
| Which historical checkpoint was verified for the handoff? | [Working-tree copy and checksum check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/checkpoint-copy.log), [v2.7 archive](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d-v2.7-checkpoint.zip) |
| What supporting evidence was collected on measured pack I? | [Page module check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/page-check.log), [six gate records](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/gates.tsv), [attempt register](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv) |

## Method

**Acceptance uses §§1–11 of design v2.13**, SHA-256 `9dcd3b48eb31fdd600de74bd8ae2d81d7ff8a79bef2afd3587073559af236d42` at the tested commit. Section 12 defers the 0.40 s Repeater, Horde income pairs, discretionary openings, capped-life comparator, individual timing targets, extra shipping gates and additional scheduling benchmarks. The measured Repeater interval is 0.45 s, the comparator uses raw remaining lives, and §11.2 evaluates the medians across human wins. [Design checksum](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/design.sha256) · [Known limitations and post-release work](climb-design.md#12-known-limitations-and-post-release-work) The tuning input was v2.9 at `621fafb:docs/climb-design.md`, SHA-256 `1b56e5f29a645904901d46ef11d22bdb0645dcf0a8cb2dba55c84ae8a31e77c0`. The lead synchronized the design with the selected numbers after collection in commit `01df4ce`. The game source tree is identical in both commits. The historical and reproduced run rows retain the runner’s `v2.9` label. Both players use seeds 0–199 on each difficulty and advance at 60 ticks/s. The compiled numbers digest is `932dd235c46e404d05cda8ba3aa4f9c18201dae211612e06ad04980f9b4b3d0e`. [Acceptance specification](climb-design.md) · [Candidate manifest](../balance/pack-d3/stat-manifests/release-candidate.tsv)

**Historical D4 simulator identity.** SHA-256 `03af7421c1c8def6a6a9833d5e153a69ac08eb2d7a40fb0c468f8de4a7a1cff4` identifies the sorted checksum manifest for **every file under `src/`**, including the inner decision classes, `Trial`, the game engine and both scripted players. The reproducible source is review commit `d20acb67a74a46913911dae2270ecb1cb9efa5f6` plus the two-file [simulator patch](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/simulator.patch). The component policy digest in the rows is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. The frozen 650-cell action-value table is `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055`. [Complete simulator checksums](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/source-files.sha256) · [Action values](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/reference.tsv) · [Support calibration](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/support.tsv)

The naive player takes Calm, buys the cheapest affordable attacker, maximizes road coverage and lets countdowns expire. At the selected prices it builds Ballistas. The competent player queues a Ballista per lane, adds a Beacon per lane from floor 2, then compares legal actions by positive marginal gain per gold. It weights a boss at 50% on boss waves, credits support through the affected road centres and receivers, and calls immediately after a leak-free wave on the same floor. The main cohort uses the frozen door and reward choices in §11.1.

For each disputed option, use the first 30 distinct eligible seeds, in ascending order. Reach the first legal affordable opportunity by replaying the same policy, seed and choices in both branches. For a tower purchase, the take branch forces the highest-ranked legal instance of the tested option. If that purchase builds the affordable type at the head of the opening queue, it consumes one entry even when the ranking selects a different tile. Any other forced purchase leaves the entry pending. On competent Knight seed 0, the ordinary first Ballista at (13,8) covers 11 road centres on the first lane. The forced Ballista at (8,4) covers nine and consumes that same entry. [D4 fork plan](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/fork-plan.md) · [Ballista receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz)

The hold branch chooses the best legal alternative under the reference policy and holds the declined option at every equivalent site and parent order through the next wave, separately for each Standard carrier. During the opening, it buys the next legal queued type at its lane’s maximum-road-coverage tile, breaking ties by row then column. If the hold blocks that type, keep its entry pending and use the ranked alternative. For general purchases use positive marginal gain per gold and the frozen action, roster, row and column tie breaks. A reward fork takes the card or chooses the next card in normal priority order. With no alternative, skip a free pick or retain the shop funds. Resume the reference policy.

Compare win, floor, waves cleared, fewer leaks, then lives. Combat ties stay tied. For an economic tie use lower net shards, then lower net gold after the scripted refunds, income and settlement. Each branch needs three decisions in its favour in 30 distinct pairs. A difference of seven or more whole-run wins fails. Tithe compares the plain and mastered Banner on the original tile through the floor and credits the tested Banner’s fee and income once. Each Standard holds its carrier board-wide in either parent order.

The [reproduction sequence](#reproducing-the-evidence) builds the simulator and checks the published rows, fork decisions and combat ledgers.

## Paired-use registration

The fixed list of 42 suspects and the D4 fork procedures predate R8. R8 repeated those suspects and included any fresh screen referral. Its seed selection can be checked independently: for each exercised option, filter the R8 competent Knight rows to legal opportunities, sort by seed and compare the first 30 distinct seeds to its receipts. All 42 sets match; the latest seed was 1267. The R8 selection document first appears with the results in `f1b2135`. Separate advance registration of that document and of the R8 referral rule is unverified. [Seed check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/analyse.py) · [R8 selection rule](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/selection.md)

**Historical preregistration is unverified.** The retained D, D2 and D3 commits contain the plans alongside their results. They establish the methods and seed ceilings, but do not establish that the suspect lists, economic use actions or extensions were registered before their outcomes. D2 used seeds through 4199 and D3 through 6199. D2 selected Ballista, Tesla Coil, Venom Spire, Standard Bombard, Siege Bolt, Deep Freeze, Napalm and Cluster after the D option results, and refined Scrap Dealer after its pilot. D3 selected the four unresolved masteries and Frostbite Spire after the D2 results. D3 assembled its common comparison list after screening the ladder-qualified candidates. Repeater was the addition to the 41 exercised D2 rows. The historical D4 main or combined acceptance screen referred 39 options. War Drums, Tithe and Lingering Venom came from earlier comparisons. The archived D4 screen records those historical trial origins.

D4 fixed the published 42-option list, first eligible seeds, alternate actions and outcome order before executing the corrected comparator. The collection host recorded the plan and its checksums at 04:38:30 UTC+8, and opened the first result files at 04:38:52. That D4 run set covered every paired verdict on its selected numbers. This includes reward and economic controls, since the archived verdict alone cannot establish whether the fork had an outstanding queue entry. D and D2/D3 tuning tables describe the experiments as originally run with their respective simulators. [D4 plan](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/fork-plan.md) · [Plan and suspect-list hashes](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/registration.sha256) · [Local collection order](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/registration-order.tsv) · [Referral origins](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/acceptance-screen.tsv) The acceptance screen keeps the §11.2 ceiling of 2199. The later seeds measure additional coverage.

On the first floor after the economic fork, Quartermaster uses a Ballista on the first specified tile. Apprentice funds the same Ballista through level 3, then attempts Siege Bolt at its actual price. Master Smith prepares that Ballista and an adjacent level-3 Tesla Coil, then attempts Railgun with the Ballista as the destination. The pairs of sites (Ballista first) are Greenwood (12,6)/(13,6), Frostpass (16,4)/(15,4), Cinderlands (14,6)/(14,7), and Summit (7,4)/(8,4). These sites cover the two maps in each of Greenwood, Frostpass and Cinderlands, plus Spire Gate on the summit, for seven maps in total. Selection used level-one footprints of 3.5 tiles for Ballista and 4.0 for Tesla. For each ordered, orthogonally adjacent pair buildable on every map of the act, count unique road centres within each weapon’s radius on each map. Maximize the smallest of those counts, then their sum. Break ties by Ballista row and column, then Tesla row and column. [Recomputed site scores](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/measurements.txt) Funding uses the actual opening wallet. The purchase ledger distinguishes preparation, a funded use and a hold at the quoted fee. The ordinary recorded policy resumes after the intervention. Scrap Dealer keeps the original first eligible paid attacker, refund check, maximum footprint and row/column ties. Both branches retain their ordinary door choices.

For the Scrap Dealer matched-use run, reserve the first countdown to establish the sale inventory. Build a Chill Beacon on the second specified tile, a fully paid Ballista on the first and a Tesla Coil on the act’s reserve tile, then upgrade the Coil to level 2. The reserve tiles are (7,3), (15,7), (11,5) and (9,4), chosen for Tesla coverage across the act maps. Reserve the full Ballista replacement price. Spend surplus on the Coil’s last upgrade, then Beacon upgrades in level order, and bank the balance for the first later countdown. The Ballista is the only fully paid level-1 attacker. Use the normal footprint ranking for its replacement at the time of sale, then resume ordinary purchases. This measures one funded redeployment independently of the alternative relic’s effect on the opening shopping list.

Economic preparation purchases use normal prices and funds and consume **zero opening queue entries**. On competent Knight seed 0, floor 2 has one lane. Both Quartermaster branches first build the prescribed Ballista at (12,6), paying 0 gold in the take branch and 60 in the hold branch. Both then spend 60 gold on the queued Ballista at (14,3) before building the queued Chill Beacon. The main and supplemental players use the ordinary opening. [Seed-level purchase receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz)

The historical account of the D2 trial-3 Scrap Dealer pilot reports 28 matched uses and one mismatched pair when the policy banked all remaining gold. The seed-level pilot receipts were not retained. The final D2 fork used the reserve and defensive upgrades, and its receipts show 30 matched uses and zero mismatches. [Final D2 fork counts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/paired-summary.tsv)

For each option, stop at the first ascending prefix with 30 eligible wins, 30 takers and 30 decliners, or at the specified ceiling. Use 2199 for acceptance and 6199 for the extension. Either main or combined screen can refer an option to the paired test. The comparison also includes every option paired in D2 or referred on any ladder-qualified D3 configuration, using the same suspect list across these candidates. [Supplemental runs](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/supplemental.tsv.gz) · [Both branches and commands](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz)

## Main cohort

| Player | Difficulty | Wins | Median floor | Target | Verdict | Median combat minutes per win |
| --- | --- | --- | --- | --- | --- | --- |
| naive | Squire | 13/200 (6.5%) | 4.0 | descriptive | descriptive | 21.39 |
| naive | Knight | 2/200 (1%) | 4.0 | <5%, median 4–6 | passed | 19.79 |
| naive | Warlord | 0/200 (0%) | 2.0 | descriptive | descriptive | — |
| competent | Squire | 175/200 (87.5%) | 10.0 | 75–90% | passed | 18.42 |
| competent | Knight | 128/200 (64%) | 10.0 | 40–65% | passed | 19.19 |
| competent | Warlord | 59/200 (29.5%) | 5.0 | 10–30% | passed | 20.33 |

Pack I changed the ordinary door sequence for Cartographer owners. The two scripts never reroll, and every shipped map passed the loader. The historical competent ladder was 175/129/55. R8 measured 175/128/59, and naive Squire moved from 12 to 13 wins. Across the main cohort, 274 seed rows changed and 34 changed result. Two runs of all 1,200 rows matched byte for byte (SHA-256 `a147af2fc0eb63639c96d9b0d0b3a8a672fe83ba928953df856c9a51548b2303`). [Main rows](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main.tsv.gz) · [Repeat check](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main-repeat.sha256)

On the 6,000 supplemental competent Knight seeds, wins moved from 3,823 to 3,805. Of those runs, 2,555 changed, including 272 changed outcomes. Cartographer was owned in 361 current main runs and 3,423 supplemental runs. Every changed ordinary row had Cartographer in both versions and a different door history. The comparison lists every affected seed and changed field. [Supplemental rows](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/supplemental.tsv.gz) · [Cohort comparison](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/cohort-comparison.tsv) · [Seed-level changes](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/cohort-changes.tsv)

The main competent Knight median of 19.19 active minutes per win passes the 30-minute ceiling. The human wall-clock targets remain open. [Attempt status](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv)

### Median active combat seconds per entered floor

| Player | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| naive Squire | 63.37 | 62.45 | 73.92 | 132.69 | 209.09 | 132.29 | 115.85 | 127.00 | 123.61 | 89.63 |
| naive Knight | 64.48 | 64.12 | 72.68 | 130.35 | 227.48 | 84.52 | 123.87 | 133.49 | 130.65 | 39.24 |
| naive Warlord | 71.82 | 65.12 | 49.16 | 59.25 | 240.89 | 23.98 | — | — | — | — |
| competent Squire | 81.43 | 71.82 | 79.02 | 105.17 | 152.62 | 133.02 | 112.73 | 116.89 | 90.11 | 139.98 |
| competent Knight | 77.79 | 71.50 | 81.73 | 113.07 | 164.08 | 141.82 | 115.37 | 121.18 | 92.43 | 145.62 |
| competent Warlord | 70.87 | 76.25 | 82.53 | 119.08 | 184.92 | 137.35 | 116.81 | 127.28 | 93.56 | 143.96 |

Each cell uses elapsed combat ticks on runs that entered that floor, divided by 60 and rounded half up. Winning minutes use total combat ticks divided by 3,600. [Cohort and floor medians](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/cohort-summary.tsv) · [Every changed cohort or floor figure](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/cohort-summary-changes.tsv)

## Pack D tuning history

The design was v2.7 at the start of this handoff. The archived checkpoint contains its rules, executable, full report, 990 paired comparisons and a replay of every historical numeric candidate under the same v2.7 reference player. Its final competent Squire result was 149/200. The accepted v2.8 cohort supplied the control for D2. [Frozen v2.7 checkpoint](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d-v2.7-checkpoint.zip)

Wins are out of 200, in Squire / Knight / Warlord order. An earlier v2.5 pilot changed base gold 240 → 420, per-floor gold 30 → 115 and Warden HP 4,500 → 2,200. It produced naive 175/106/18 and competent 44/13/0. The v2.6 revision changed the reference policy. We restored baseline numbers, recalibrated, and treated that pilot as one of eight tuning iterations.

Batch wall times for rounds 0–7 are **historically reported** in the “Tuning log” of `docs/climb-balance-report.md` inside the [v2.7 checkpoint](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d-v2.7-checkpoint.zip).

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

A separate [untuned v2.7 control cohort](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/iterations/v27-baseline.tsv.gz) won zero of 1,200. Its naive medians were 2/2/1 and competent medians 1/1/1. [Historical iteration rows](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/iterations/) preserve the earlier rules and numeric digests.

The v2.8 revision landed after calibration and the v2.7 cohort. It restores the independent wave-call payment, changes the signed-seed mixer, adds Railgun ray credit and changes the Warden settlement score. The candidate game numbers stayed fixed. The measured 650 reference values, support calibrations and example rankings reproduced on the new baseline. The [untuned v2.8 control](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/iterations/v28-baseline.tsv.gz) won zero of 1,200. The [v2.7 candidate rows](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/iterations/v27-candidate.tsv.gz) provide a separate record of the intermediate version.

Round 7 raised uncommon and rare relic prices to reduce automatic purchases. The v2.7 revision landed after the eighth tuning pass and changed when a wave call earns gold. We regenerated the reference inputs on untuned numbers and remeasured the final numerical candidate on all cohorts. The only changed action-table cell was Siege Engine / Snow Stalker, from 22.628571428571426 to 40.628571428571426. The two published rankings and all support calibrations reproduced. Rounds 1–4 tested whether more starting capital and coverage could separate the two players while preserving the Knight median. Round 5 addressed the paired Tesla win-gap and sparse Beacon/Venom opportunities. Round 6 made Bombard masteries available earlier after candidate 4 produced thirty tied Napalm/Cluster comparisons.

The initial all-loss cohort motivated three different interventions in round 1: more cash for the opening and later floors, a lower summit HP requirement, and higher sustained damage for upgraded Ballistas and Tesla. Round 2 made the Raider tougher while extending Tesla and Beacon coverage and funding a larger opening. That package overshot every competent band. Rounds 3–4 bracketed the joint gold/range setting at 390 then 405 starting gold. Round 5 eased Raider pressure, slowed Tesla and brought the support and poison upgrade paths within reach earlier. The rows establish the effect of each package. Individual effects within a multi-change round remain hypotheses.

## Pack D2 tuning history

The v2.9 control already passed the difficulty ladder. Naive Knight won 2/200 with median floor 4. All eight choices targeted by D2 failed their paired test on the control, so D2 changed the numbers to improve option balance. [Control cohort](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/main.tsv.gz) · [Control option verdicts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/paired-summary.tsv)

Each of the six trials used a complete 1,200-run cohort and eight paired comparisons of 30 seeds each. The first four proposals are independent changes from v2.9. Trials 5 and 6 each start from trial 3. Figures are wins per 200, ordered Squire / Knight / Warlord. Each trial directory contains its full numerical manifest, cohort and both branches’ actions. Trial 1 used the inherited v2.8 runner label while testing the v2.9 source numbers. [Trial evidence](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/)

Batch wall times for trials 1–5 are **historically reported** in the D2 report at commit `8b39739`. The retained batch timing record also gives trial 6 as 145.926 seconds for 1,200 runs on eight workers. [D2 report, trial table](https://github.com/HONGKONGBALL/3206project/blob/8b39739cacb9001fc51329648b217a93b6417f79/docs/climb-balance-report.md#pack-d2-tuning-history) · [Trial 6 timing record](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/batch-timings.tsv)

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

The original Knight forks identify three directional problems in **exclusive whole-run wins**: Ballista 1 take / 9 hold, Tesla 11/1 and Venom 1/8. With the corrected hold, the selected candidate gives 2/5, 8/3 and 3/6, respectively. All three selected margins are inside the six-win cap. Each row below gives the reason for retaining a numerical change and the comparison that bears on it. Trial 3 bundled the tower changes. Trial 6 varied difficulty factors from that same parent. [v2.9 fork counts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/paired-summary.tsv) · [Trial 3](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/3/paired-summary.tsv) · [Selected numbers with the historical comparator](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/paired-summary.tsv) · [Selected numbers with the corrected comparator](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/paired-summary.tsv)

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

The candidate rankings and paired counts in this section are the historical D3 measurements. D4 is the historical comparator correction (34 passed, 8 failed, 10 insufficient). The current R8 runner verdicts are 30 passed, 11 failed and 11 insufficient. [Historical D4 comparator](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/paired-summary.tsv) · [Current R8 verdicts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/summary.tsv)

Batch wall times for D3 trials 1–4 are **historically reported** in the D3 report at commit `621fafb`. [D3 report, trial table](https://github.com/HONGKONGBALL/3206project/blob/621fafb565f19f88efdaafb5bebf6a58fd1b39e3/docs/climb-balance-report.md#pack-d3-tuning-history)

| Trial | Numerical change and parent | Naive S/K/W | Competent S/K/W | 30-pair passes in focused main screen | Batch seconds |
| --- | --- | --- | --- | --- | --- |
| 1 | From adopted D2 trial 6. Ballista upgrades 45/70 → 55/35 gold, Bombard build 110 → 90, ordinary pulse freeze 1.2 → .8 s, Frostbite reach 2.75 → 3.75 tiles and aura 12 → 30 HP/s, Cluster offset .8 → 1.25 tiles and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 124 / 69 / 24 | Cluster, Standard Bombard, Ballista, Tesla Coil, Venom Spire | 148.117 |
| 2 | From adopted D2 trial 6. Frostbite reach 2.75 → 4 tiles and aura 12 → 36 HP/s, ordinary pulse freeze 1.2 → .9 s, Cluster offset .8 → 1.25 and Napalm radius 1.1 → 1.5 tiles, Siege Bolt factor 1.5 → 2 and Banner build 90 → 75 gold. | 12 / 2 / 0 | 179 / 126 / 50 | Ballista, Tesla Coil, Venom Spire, War Banner | 506.068 |
| 3 | From D3 trial 1. Restore ordinary Ballista upgrades to 45/70 and Bombard build to 110. Raise Frostbite aura 30 → 64 HP/s, Ballista masteries 45 → 115 and Bombard masteries 35 → 85 gold to shift the first affordable mastery to a different wave. | 12 / 2 / 0 | 173 / 127 / 55 | Standard Bombard, Ballista, Tesla Coil, Venom Spire | 468.112 |
| 4 | From adopted D2 trial 6. Frostbite reach 2.75 → 4.25 tiles and aura 12 → 48 HP/s, Banner L1/L2 speed 15/22 → 21/25%, Deep Freeze boss freeze .4 → .2 s and Napalm radius 1.1 → 1.5 tiles. | 12 / 2 / 0 | 176 / 126 / 54 | Deep Freeze, Ballista, Tesla Coil, Venom Spire | 481.609 |

Focus columns use the first eligible main seeds with a maximum of 30 per option. The trial files give each fork count and its exclusive run, gameplay and spend decisions. The selected candidate’s acceptance and extended denominators appear separately below. [Four trial cohorts and forks](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/iterations/)

Trial 1 moved the costs of the ordinary purchases ahead of mastery and tested area coverage through a wider Cluster spread, larger Napalm patch and larger Frostbite disk. Cluster became decisive in both directions, while the package missed the Squire and Knight bands. Trial 2 kept ordinary Ballista and Bombard prices at control values, tested a larger individual Siege Bolt hit and made Banner cheaper to build. It closed Banner at a cost of four other passes. Trial 3 restored the ordinary prices from trial 1 and raised the mastery fees to move the first affordable decision later. It recovered the ladder while matching the control’s set of option passes. Trial 4 tested stronger low-level Banner speed, more Frostbite reach and damage, wider fire coverage and less boss freeze per pulse. Deep Freeze passed there, while three previously passing options failed.

Among the ladder-qualified candidates, compare complete individual-option passes, then the five targeted options on equal counts: Siege Bolt, Deep Freeze, Napalm, Cluster and Frostbite Spire. On a further tie prefer fewer measured failures, then fewer numerical changes. Count a short observational screen separately from an exercised 30-pair verdict.

Trial 1 shows how the Bombard fork can matter on act II. On seed 9, buying Cluster at (14,7) entering floor 4 cleared 15 waves over the run. Buying the alternative Ballista cleared 13. On seed 20, taking Napalm at the same site instead of Cluster reduced leaks from 27 to 26 and finished with one more life. On trial 4 seed 46, buying Deep Freeze at (16,3) on floor 3 reached floor 5 and cleared 19 waves. The alternative upgrade reached floor 3 and cleared 11. On seed 8, the 45-gold Ballista upgrade on floor 2 led to a summit win, while buying Deep Freeze for 100 gold led to defeat on floor 6. These are whole-run consequences of the first fork. The seed records preserve subsequent purchases on both sides.

On the adopted trial-6 control, Frostbite was occasionally the better purchase. The first 30 forks gave it one exclusive run win and one other gameplay decision. Holding likewise won one run and one other decision. Both branches therefore fell one seed short. This differs from the earlier v2.9 result, where taking never won a gameplay comparison.

**Selected D2 trial 6.** The historical D3 comparator tied the control and D3 trial 3 at 34 passes. D4 reran only the selected control under the corrected comparator, yielding 34 passes. The ranking of D3 trials 2, 3 and 4 relative to the control under that comparator remains unresolved.

In the historical comparison, trial 2 closed War Banner but reopened Bombard Standard, Plague, Corrosion and Glass Spire. Trial 4 closed Deep Freeze but reopened Bombard Standard, Brittle and Plague. Trial 3 reproduced the same set of 34 individual passes as the control with seven additional changes. The saved cohorts establish ladder passes for trials 2, 3 and 4. Their four-suite assertion status is **insufficient evidence** because their individual test outputs were not retained. The selected candidate’s four fresh assertion transcripts are available in the [suite index](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/assertions.tsv). The control keeps the Ballista, Tesla Coil, Venom Spire and Bombard Standard passes. The records identify each comparison by cohort hash and stat manifest. [Candidate-by-candidate evidence](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/candidate-comparison.tsv)

| Ladder-qualified candidate | Passed options | Failed options | Insufficient evidence | Named D3 debts passing | Paired seeds across rows |
| --- | --- | --- | --- | --- | --- |
| adopted trial 6 | 34 | 8 | 10 | 0 | 1260 |
| D3 2 | 31 | 11 | 10 | 0 | 1260 |
| D3 3 | 34 | 8 | 10 | 0 | 1260 |
| D3 4 | 32 | 10 | 10 | 1 | 1260 |

## Historical mastery encounters on the selected stat values

These comparisons replay the §11.1 straight lane using v2.9 game code at `8b39739` and selected code at `621fafb`. Each board has a default-targeting level-3 Ballista at (10,4) and the named mastery at (9,4). The ordinary train has ten identical enemies at the species’ spawn interval. The boss starts alone with its normal abilities. Times below are combat ticks from wave start to the last recorded kill or escape. Each source ledger records the enemy ID, starting pools, outcome, tick and remaining HP. These are encounter measurements separate from the frozen purchase table. [v2.9 encounter events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/v2.9/role-events.tsv) · [Selected encounter events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/selected/role-events.tsv) · [Fixture implementation](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/MasteryEncounters.java)

| Encounter | v2.9 | Selected | Role supported by the encounter |
| --- | --- | --- | --- |
| Siege Bolt / Repeater against the armored Warden | Both killed, ticks 1493 / 1533 | Both killed, ticks 1382 / 1533 | Faster Siege Bolt shortened the kill by 111 ticks. Repeater retained a rapid single-target advantage on the wolf train, killing 10/10 against Siege Bolt’s 8/10 in both builds. The fixed Knight forks still yielded 0–0 gameplay decisions for each mastery. |
| Napalm / Cluster against Snow Stalkers | Both killed 7/10 | 7/10 / 10/10 | Cluster’s three 76.5-damage shells cleared the train by tick 500. Faster wolves gave a different ordering: both killed 10/10, with the final selected kill at tick 338 for Napalm and 394 for Cluster. The fire patch gives Napalm a measurable advantage on that layout. |
| Napalm / Cluster against the Warden | Both escaped | Napalm let the Warden escape, Cluster killed at tick 1567 | Stronger overlapping shells also improved single-boss damage. Cluster’s advantage extends beyond packs on this lane. |
| Deep Freeze / Brittle against Shieldbearers | 8/10 / 9/10 kills | 10/10 / 9/10 kills | The shorter pulse interval improved this shielded train. Against slow-immune Stalkers both Beacon boards killed 4/10 in both builds. |
| Deep Freeze / Brittle against bosses | Warden escaped at ticks 2631 / 2522 | Warden escaped at ticks 2659 / 2522 | Deep Freeze bought more time on this lane. Against the Treant, Brittle still removed more HP: its gain over the companion was 50.28 percentage points against 36.41 for Deep Freeze in both builds. |

The prices determine when these roles can first appear in a run. The 30-pair Knight verdicts count wins, floors, waves, leaks and lives. That distinction explains how the lane can show a faster Warden kill while the Siege Bolt purchase still fails its run-level test. The separate boss fixtures exercise the Colossus family’s HP and split timing and the Giant’s distance-limited freeze and thaw. [Candidate scores](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/selected/role-scores.tsv) · [v2.9 scores](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/v2.9/role-scores.tsv) · [Boss events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/boss-fixtures.tsv)

The role comparisons cover six masteries across seven enemy columns from v2.9 to the selected build. From the original baseline to the selected build, three questions remain **open**. How much did Tesla’s shorter firing interval and longer range improve its performance against packs? Did higher Raider HP make armor counters more valuable? Did lower Warden HP reduce the need for sustained boss damage? The historical cohorts varied these numbers together with other adjustments. [Pack D tuning history](#pack-d-tuning-history) · [Encounter roster](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/release/MasteryEncounters.java)

## Option adoption and forks

### Acceptance screen through seed 2199

Each main or supplemental cell gives **wins/takers · wins/decliners** among distinct eligible competent Knight runs. Winning picks count takers among all eligible wins in that row’s prefix. Screen eligibility requires a legal, affordable opportunity. More builds or offers in the same run add no observations.

With at least 30 eligible wins, winning adoption **below 10% or above 80%** refers the option. Both endpoints are inside the band. Independently, with **at least 30 takers and 30 decliners**, an absolute group win-rate gap **≥20 percentage points** refers it. Apply both rules first to the main cohort and again to the combined prefix. [Counts, stopping seeds and triggers](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/acceptance-screen.tsv) · [Every changed acceptance figure](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/acceptance-screen-changes.tsv)

| Option | Main | Supplemental prefix | Winning picks | Adoption screen | Rate-gap screen |
| --- | --- | --- | --- | --- | --- |
| Ballista | 128/200 · 0/0 | 1275/2000 · 0/0 | 1403/1403 | refer | insufficient evidence (decliners 0/30) |
| Tesla Coil | 128/179 · 0/21 | 16/32 · 0/9 | 144/144 | refer | refer |
| Chill Beacon | 128/184 · 0/16 | 92/132 · 0/14 | 220/220 | refer | refer |
| Bombard | 128/143 · 0/18 | 51/59 · 0/12 | 179/179 | refer | refer |
| Venom Spire | 104/143 · 24/27 | 9/19 · 3/3 | 113/140 | refer | refer |
| War Banner | 128/160 · 0/7 | 793/992 · 0/23 | 921/921 | refer | refer |
| Railgun | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Siege Engine | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Arc Blight | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Cryo Mortar | 0/0 · 1/1 | 0/0 · 9/9 | 0/10 | insufficient evidence (wins 10/30) | insufficient evidence (takers 0/30, decliners 10/30) |
| Frostbite Spire | 0/0 · 5/5 | 0/0 · 45/48 | 0/50 | refer | insufficient evidence (takers 0/30) |
| Standard Ballista | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 0/0 | 0/0 | insufficient evidence (wins 0/30) | insufficient evidence (takers 0/30, decliners 0/30) |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 2/2 | 0/2 | insufficient evidence (wins 2/30) | insufficient evidence (takers 0/30, decliners 2/30) |
| Standard Bombard | 2/2 · 126/128 | 10/10 · 1265/1301 | 12/1403 | refer | insufficient evidence (takers 12/30) |
| Standard Venom Spire | 0/0 · 0/0 | 0/0 · 8/9 | 0/8 | insufficient evidence (wins 8/30) | insufficient evidence (takers 0/30, decliners 9/30) |
| Standard | 2/2 · 126/128 | 10/10 · 1265/1302 | 12/1403 | refer | insufficient evidence (takers 12/30) |
| Siege Bolt | 0/0 · 45/52 | 0/0 · 358/447 | 0/403 | refer | insufficient evidence (takers 0/30) |
| Repeater | 45/52 · 0/0 | 358/447 · 0/0 | 403/403 | refer | insufficient evidence (decliners 0/30) |
| Storm Coil | 0/0 · 0/0 | 0/0 · 4/4 | 0/4 | insufficient evidence (wins 4/30) | insufficient evidence (takers 0/30, decliners 4/30) |
| Overload | 0/0 · 0/0 | 4/4 · 0/0 | 4/4 | insufficient evidence (wins 4/30) | insufficient evidence (takers 4/30, decliners 0/30) |
| Deep Freeze | 2/3 · 79/105 | 13/13 · 739/937 | 15/833 | refer | insufficient evidence (takers 16/30) |
| Brittle | 1/1 · 80/107 | 15/15 · 737/935 | 16/833 | refer | insufficient evidence (takers 16/30) |
| Napalm | 128/131 · 0/8 | 382/401 · 0/22 | 510/510 | refer | refer |
| Cluster | 128/139 · 0/0 | 1275/1383 · 0/5 | 1403/1403 | refer | insufficient evidence (decliners 5/30) |
| Plague | 0/0 · 67/81 | 0/0 · 670/786 | 0/737 | refer | insufficient evidence (takers 0/30) |
| Corrosion | 4/4 · 63/77 | 13/17 · 657/769 | 17/737 | refer | insufficient evidence (takers 21/30) |
| War Drums | 60/60 · 66/67 | 0/0 · 0/0 | 60/126 | within band | below threshold |
| Tithe | 82/85 · 46/47 | 0/0 · 0/0 | 82/128 | within band | below threshold |
| Whetstone | 127/144 · 1/25 | 4/7 · 0/5 | 131/132 | refer | refer |
| Lone Watch | 127/146 · 1/28 | 3/8 · 0/2 | 130/131 | refer | refer |
| Tight Ranks | 126/143 · 2/26 | 5/9 · 0/4 | 131/133 | refer | refer |
| Quartermaster | 128/157 · 0/13 | 147/178 · 1/17 | 275/276 | refer | refer |
| Scrap Dealer | 128/156 · 0/13 | 194/233 · 0/17 | 322/322 | refer | refer |
| Early Bird | 127/154 · 1/15 | 206/254 · 0/15 | 333/334 | refer | refer |
| Field Rations | 124/145 · 4/24 | 45/59 · 1/6 | 169/174 | refer | refer |
| Ember Purse | 128/154 · 0/11 | 197/238 · 2/19 | 325/327 | refer | refer |
| Barbed Bolts | 125/154 · 1/5 | 1013/1242 · 4/25 | 1138/1143 | refer | refer |
| Conductor | 91/95 · 34/60 | 0/0 · 0/0 | 91/125 | within band | refer |
| Wide Beacon | 94/100 · 34/62 | 0/0 · 0/0 | 94/128 | within band | refer |
| Heavy Powder | 100/103 · 25/34 | 0/0 · 0/0 | 100/125 | within band | refer |
| Lingering Venom | 87/92 · 41/49 | 0/0 · 0/0 | 87/128 | within band | below threshold |
| Gilded Banner | 97/97 · 26/41 | 0/0 · 0/0 | 97/123 | within band | refer |
| Apprentice | 122/143 · 5/21 | 50/59 · 3/9 | 172/180 | refer | refer |
| Master Smith | 124/142 · 3/19 | 42/51 · 4/11 | 166/173 | refer | refer |
| Executioner | 105/113 · 7/12 | 118/129 · 17/18 | 223/247 | refer | below threshold |
| Chain Reaction | 103/110 · 9/14 | 82/89 · 12/16 | 185/206 | refer | refer |
| Overtime | 101/107 · 17/21 | 105/116 · 7/9 | 206/230 | refer | below threshold |
| Second Wind | 106/119 · 9/13 | 128/134 · 14/17 | 234/257 | refer | below threshold |
| Cartographer | 107/118 · 12/16 | 139/152 · 8/14 | 246/266 | refer | refer |
| Glass Spire | 96/102 · 12/14 | 137/143 · 14/16 | 233/259 | refer | below threshold |
| Treant Heart | 128/144 · 0/2 | 1268/1430 · 4/16 | 1396/1400 | refer | insufficient evidence (decliners 18/30) |
| Giant’s Rime | 127/156 · 0/0 | 1265/1531 · 7/13 | 1392/1399 | refer | insufficient evidence (decliners 13/30) |


### Extended screen through seed 6199

Including aggregate Standard, 10 adoption and 23 rate-gap screens have short acceptance denominators. Through seed 6199 the counts are 10 and 18. The table shows each option whose counts grew beyond seed 2199. The latest seed used in a fork was 1267, within the acceptance budget for every paired verdict. [Full diagnostic screen](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/extended-screen.tsv) · [Every changed extended figure](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/extended-screen-changes.tsv)

| Option | Main | Supplemental prefix | Winning picks | Adoption screen | Rate-gap screen |
| --- | --- | --- | --- | --- | --- |
| Ballista | 128/200 · 0/0 | 3805/6000 · 0/0 | 3933/3933 | refer | insufficient evidence (decliners 0/30) |
| Cryo Mortar | 0/0 · 1/1 | 0/0 · 22/22 | 0/23 | insufficient evidence (wins 23/30) | insufficient evidence (takers 0/30, decliners 23/30) |
| Frostbite Spire | 0/0 · 5/5 | 0/0 · 128/137 | 0/133 | refer | insufficient evidence (takers 0/30) |
| Standard Tesla Coil | 0/0 · 0/0 | 0/0 · 1/1 | 0/1 | insufficient evidence (wins 1/30) | insufficient evidence (takers 0/30, decliners 1/30) |
| Standard Chill Beacon | 0/0 · 0/0 | 0/0 · 5/5 | 0/5 | insufficient evidence (wins 5/30) | insufficient evidence (takers 0/30, decliners 5/30) |
| Standard Bombard | 2/2 · 126/128 | 27/27 · 3778/3882 | 29/3933 | refer | insufficient evidence (takers 29/30) |
| Standard Venom Spire | 0/0 · 0/0 | 0/0 · 14/17 | 0/14 | insufficient evidence (wins 14/30) | insufficient evidence (takers 0/30, decliners 17/30) |
| Standard | 2/2 · 126/128 | 27/27 · 3778/3885 | 29/3933 | refer | insufficient evidence (takers 29/30) |
| Siege Bolt | 0/0 · 45/52 | 0/0 · 1147/1462 | 0/1192 | refer | insufficient evidence (takers 0/30) |
| Repeater | 45/52 · 0/0 | 1147/1462 · 0/0 | 1192/1192 | refer | insufficient evidence (decliners 0/30) |
| Storm Coil | 0/0 · 0/0 | 0/0 · 5/5 | 0/5 | insufficient evidence (wins 5/30) | insufficient evidence (takers 0/30, decliners 5/30) |
| Overload | 0/0 · 0/0 | 5/5 · 0/0 | 5/5 | insufficient evidence (wins 5/30) | insufficient evidence (takers 5/30, decliners 0/30) |
| Deep Freeze | 2/3 · 79/105 | 25/27 · 1357/1732 | 27/1463 | refer | below threshold |
| Brittle | 1/1 · 80/107 | 28/29 · 1778/2269 | 29/1887 | refer | below threshold |
| Cluster | 128/139 · 0/0 | 3805/4120 · 0/24 | 3933/3933 | refer | insufficient evidence (decliners 24/30) |
| Plague | 0/0 · 67/81 | 0/0 · 2018/2364 | 0/2085 | refer | insufficient evidence (takers 0/30) |
| Corrosion | 4/4 · 63/77 | 22/26 · 888/1041 | 26/977 | refer | below threshold |
| Treant Heart | 128/144 · 0/2 | 2390/2721 · 7/28 | 2518/2525 | refer | refer |
| Giant’s Rime | 127/156 · 0/0 | 2868/3450 · 16/30 | 2995/3011 | refer | refer |


### Historical D3 to D4 opening comparison

On Knight seed 0, the ordinary first build is Ballista at (13,8). The D3 Chill Beacon hold bought Tesla at (13,6), and the Tesla hold bought Ballista at (8,4). Both corrected branches now match the ordinary opening. All 30 Chill Beacon holds open with Ballista, up from 20. Their final gameplay and spend decisions are identical to D3 despite the changed commands.

Of 1,260 pairs, 88 hold receipts changed, 27 had a different final gameplay tuple and 33 changed decision category. All take receipts reproduced. The remaining 37 paired options also reproduced on the hold side. All 52 individual verdicts held, including the eight failures. D4 kept the selected numbers. [Per-option changes and seed IDs](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/pair-changes.tsv) · [Full corrected receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/pairs.tsv.gz)

| Option | Changed holds / 30 | Changed final gameplay | Changed decision |
| --- | ---: | ---: | ---: |
| Tesla Coil | 10 | 6 | 2 |
| Chill Beacon | 10 | 0 | 0 |
| Bombard | 25 | 6 | 10 |
| Venom Spire | 19 | 5 | 9 |
| War Banner | 24 | 10 | 12 |

### Referral and paired decision by option

All 42 exercised options were forked again, using the current first eligible seeds and both branches for every option. Historical D4 suspects were carried forward. The union also includes any fresh referral in the main, acceptance or extended screen. 1,260 complete pairs were recorded. Of the seeds present in both versions for the same option, 647 receipts changed and 193 changed decision category. A further 54 option–seed pairs left the sample and 54 entered. [All receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz) · [Changed receipts and seed membership](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/pair-changes.tsv) · [All changed summary figures](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/option-changes.tsv)

**Cartographer passed under the appended-door rule.** It was taken in 246 of 266 eligible wins in the acceptance prefix. In 30 pairs, take/hold had 2/0 exclusive run wins and 5/3 other gameplay decisions. That gives 7/3 gameplay decisions against the three-per-side minimum and a net exclusive-win gap of 2 against the cap of six. [Current verdicts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/summary.tsv)

Standard Bombard, Brittle and Plague previously passed. Their R8 gameplay decisions split 3/1, 2/6 and 2/6 respectively, each short of three on one side. Ember Purse moved from passed to insufficient evidence because one settlement could only be observed in the hold branch.

| Option | Grounds for fork | Pairs | Exclusive run wins T/H | Other gameplay T/H | Spend only T/H | Verdict |
| --- | --- | --- | --- | --- | --- | --- |
| Ballista | main adoption, combined adoption | 30 | 1/5 | 7/12 | 4/1 | passed |
| Tesla Coil | main adoption, combined adoption, combined rate gap | 30 | 6/2 | 19/2 | 0/1 | passed |
| Chill Beacon | main adoption, combined adoption, combined rate gap | 30 | 4/1 | 9/4 | 7/5 | passed |
| Bombard | main adoption, combined adoption, combined rate gap | 30 | 2/0 | 4/4 | 12/4 | passed |
| Venom Spire | main adoption, combined adoption, combined rate gap | 30 | 2/4 | 3/5 | 6/6 | passed |
| War Banner | main adoption, combined adoption, combined rate gap | 30 | 0/4 | 0/8 | 7/7 | failed |
| Railgun | — | 0 | — | — | — | insufficient evidence |
| Siege Engine | — | 0 | — | — | — | insufficient evidence |
| Arc Blight | — | 0 | — | — | — | insufficient evidence |
| Cryo Mortar | — | 0 | — | — | — | insufficient evidence |
| Frostbite Spire | combined adoption | 30 | 0/0 | 1/3 | 6/6 | failed |
| Standard Ballista | — | 0 | — | — | — | insufficient evidence |
| Standard Tesla Coil | — | 0 | — | — | — | insufficient evidence |
| Standard Chill Beacon | — | 0 | — | — | — | insufficient evidence |
| Standard Bombard | main adoption, combined adoption | 30 | 0/0 | 3/1 | 19/5 | failed |
| Standard Venom Spire | — | 0 | — | — | — | insufficient evidence |
| Standard | main adoption, combined adoption | 0 | — | — | — | aggregate |
| Siege Bolt | main adoption, combined adoption | 30 | 0/0 | 0/0 | 0/0 | failed |
| Repeater | main adoption, combined adoption | 30 | 0/0 | 0/0 | 3/5 | failed |
| Storm Coil | — | 0 | — | — | — | insufficient evidence |
| Overload | — | 0 | — | — | — | insufficient evidence |
| Deep Freeze | main adoption, combined adoption | 30 | 0/1 | 5/1 | 11/11 | failed |
| Brittle | main adoption, combined adoption | 30 | 1/2 | 1/4 | 10/11 | failed |
| Napalm | main adoption, combined adoption, combined rate gap | 30 | 0/0 | 1/0 | 1/1 | failed |
| Cluster | main adoption, combined adoption | 30 | 0/0 | 1/0 | 2/1 | failed |
| Plague | main adoption, combined adoption | 30 | 0/1 | 2/5 | 10/10 | failed |
| Corrosion | main adoption, combined adoption | 30 | 1/1 | 2/4 | 11/10 | passed |
| War Drums | historical suspect | 30 | 0/0 | 0/5 | 21/3 | failed |
| Tithe | historical suspect | 30 | 0/0 | 1/2 | 25/2 | passed |
| Whetstone | main adoption, combined adoption, combined rate gap | 30 | 3/1 | 14/6 | 4/0 | passed |
| Lone Watch | main adoption, combined adoption, combined rate gap | 30 | 2/3 | 9/9 | 3/1 | passed |
| Tight Ranks | main adoption, combined adoption, combined rate gap | 30 | 1/2 | 11/7 | 2/1 | passed |
| Quartermaster | main adoption, combined adoption, combined rate gap | 30 | 5/3 | 11/4 | 2/3 | passed |
| Scrap Dealer | main adoption, combined adoption, combined rate gap | 30 | 4/1 | 9/8 | 6/2 | passed |
| Early Bird | main adoption, combined adoption, combined rate gap | 30 | 5/0 | 8/8 | 1/8 | passed |
| Field Rations | main adoption, combined adoption, combined rate gap | 30 | 2/3 | 13/11 | 0/0 | passed |
| Ember Purse | main adoption, combined adoption, combined rate gap | 30 | 3/2 | 12/7 | 4/2 | insufficient evidence |
| Barbed Bolts | main adoption, combined adoption, combined rate gap | 30 | 1/1 | 9/12 | 4/2 | passed |
| Conductor | main rate gap, combined rate gap | 30 | 2/2 | 8/12 | 2/0 | passed |
| Wide Beacon | main rate gap, combined rate gap | 30 | 3/4 | 6/9 | 3/5 | passed |
| Heavy Powder | main rate gap, combined rate gap | 30 | 2/2 | 3/8 | 6/7 | passed |
| Lingering Venom | historical suspect | 30 | 1/2 | 7/7 | 6/5 | passed |
| Gilded Banner | main rate gap, combined rate gap | 30 | 2/2 | 3/6 | 5/11 | passed |
| Apprentice | main adoption, combined adoption, combined rate gap | 30 | 2/3 | 8/8 | 2/7 | passed |
| Master Smith | main adoption, combined adoption, combined rate gap | 30 | 6/2 | 13/2 | 4/3 | passed |
| Executioner | main adoption, combined adoption | 30 | 0/1 | 8/7 | 3/1 | passed |
| Chain Reaction | main adoption, combined adoption, combined rate gap | 30 | 1/0 | 4/10 | 4/5 | passed |
| Overtime | main adoption, combined adoption | 30 | 1/1 | 11/2 | 3/2 | passed |
| Second Wind | main adoption, combined adoption | 30 | 1/0 | 4/11 | 3/6 | passed |
| Cartographer | main adoption, combined adoption, combined rate gap | 30 | 2/0 | 5/3 | 2/6 | passed |
| Glass Spire | main adoption, combined adoption | 30 | 0/2 | 15/6 | 1/3 | passed |
| Treant Heart | main adoption, combined adoption | 30 | 0/4 | 15/11 | 0/0 | passed |
| Giant’s Rime | main adoption, combined adoption | 30 | 0/2 | 6/11 | 5/3 | passed |

### Economic use

| Option | Take uses/opportunities | Hold uses/opportunities | Matched pairs | Verdict |
| --- | --- | --- | --- | --- |
| Tithe | 30/30 | 0/30 | 30 | passed |
| Quartermaster | 30/30 | 30/30 | 30 | passed |
| Scrap Dealer | 30/30 | 30/30 | 30 | passed |
| Early Bird | 30/30 | 30/30 | 30 | passed |
| Ember Purse | 27/27 | 28/28 | 27 | insufficient evidence |
| Apprentice | 30/30 | 30/30 | 30 | passed |
| Master Smith | 30/30 | 30/30 | 30 | passed |

**Ember Purse passes the numerical economic test.** Exclusive wins were 3/2, other gameplay decisions 12/7 and spend-only decisions 4/2, giving 19/11 decisions, an exclusive-win gap of one and 27 matched uses. Across 52 individual options the numerical criteria give 31 passed, 11 failed and 10 insufficient. The runner’s additional transaction-identity check moves Ember Purse to insufficient evidence, producing the reported **30/11/11**. [R8 totals by option](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/summary.tsv) · [Runner decision order](../src/towerdefense/climb/sim/PairVerdict.java)

Ember Purse has 30 completed forks and 27 matched uses. On seed 3 the take branch lost before settlement. The hold branch settled floor 3 wave 4 for 18 shards and eventually won. Two other pairs had no use on either side. The runner records one transaction mismatch and leaves the economic verdict open.

On seed 0 the Quartermaster Ballista at (12,6) cost 0/60 gold. Scrap Dealer sold at (16,4) for 60/42 and both branches spent 60 to rebuild at (4,3). Apprentice paid 22/45 for Siege Bolt at (16,4). Master Smith paid 0/60 to fuse Railgun there with Tesla at (15,4). Prices are take/hold. [Transaction receipts](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/forks/pairs.tsv.gz)

## Combat and decision fixtures

The assertion-enabled R8 climb suite prints one pass code per group. The source cited below identifies the assertions covered by that code. [Complete suite transcript](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/assertions/ClimbSimulation.log)

| v2.13 fixture | Status and retained observation |
| --- | --- |
| Cartographer, seed 0, floor 2 (§11.1) | **Passed, C76.** Both inventories dealt Old Crossroads/Calm, Mill Stream/Horde and Mill Stream/Champions in slots 1–3. Owning Cartographer added Mill Stream/Swift in slot 4. [Door assertions](../src/towerdefense/climb/run/OfferChecks.java) |
| Guaranteed-identical reroll (§5.4) | **Passed, C79.** With all blueprints and only Whetstone available, the same slot-1 offer and two empty slots remained. The control was disabled, the wallet stayed at 3, and the counters recorded zero random draws and zero accepted rerolls. [Camp assertions](../src/towerdefense/climb/run/OfferChecks.java) |
| Duplicate expanded lanes (§2.1) | **Passed, C1/C2.** Mill Stream loaded with one 57-step lane. Both a literal repeat and a repeat with a redundant (8,1) waypoint raised “Duplicate lane” on line 14 of the named file. [Loader assertions](../src/towerdefense/test/ClimbSimulation.java) |
| Railgun contacts and Warden settlement (§§1, 4.3, 5.6) | **Passed.** Imp first gave one 2-gold bounty, 20 kill points, 200 eligible gold and five savings shards. Warden first gave 20 Imp victory points, zero bounty, 198 gold and four savings shards. With Chain Reaction the full-health Imp retained 75 HP, and the boss was the only kill. Both equal-distance orders followed the lower spawn ID. Separate fixtures recorded queued Imp credits and the summoned-Wraith wallet. [Five shot records](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/ray-settlement.tsv) · [Victory accounting](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/summit-scoring.tsv) |
| Warden final-kill modifiers (§1) | The shot fixtures establish the boss kill, Imp credit and zero Chain Reaction victims. **Unverified here** are the individual Warden-kill Tithe payment, boss-kill healing and Plague transfer assertions. The summoned-Wraith ledger exercises Tithe on a different victim. |
| Command drains (§4.3) | **Passed** for the retained order and 2× boundary fixtures. Build then call fired at combat tick 0, call then build at tick 66, and both left 375 gold. C109 also tested 51 versus 66 first-interval ticks when Banner and Ballista purchase order was reversed. [Boundary comparisons](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/fixture-rerun.tsv) · [C109 assertions](../src/towerdefense/test/PurchaseOrderChecks.java) |
| Staged reference-player commands (§11.1) | **Passed.** On the staged leak-free pattern-3 countdown, the competent runner built Ballista (14,3) then called at run tick 434, sequences 0 and 1. Gold went 60 → 0 → 15 before the next step. From the fresh floor both Early Bird branches built at elapsed tick 0 and called at 600. Post-call wallets were 60 and 30. [Accepted commands and wallets](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/command-drains.tsv) |


| Map | Seed | Waves cleared | Wave 1 leaks | Wave 5 Shieldbearer kills | Final lives | Replay |
| --- | --- | --- | --- | --- | --- | --- |
| Mill Stream | 0 | 4 | 0 | 0 | 11 | IDENTICAL |
| Old Crossroads | 1 | 4 | 0 | 0 | 20 | IDENTICAL |
| Frozen Lake | 0 | 5 | 0 | 6 | 20 | IDENTICAL |
| Twin Passes | 1 | 5 | 0 | 6 | 20 | IDENTICAL |

The signed high-bit draw vectors are pinned to the original stat manifest. Seed 0 draws omens 5,0 and seed 2^56 draws 4,1 under the same floor-one door fields. [Ordered draw vectors](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d/draw-vectors.tsv)

Each fixed trace includes spawns, health and shield changes, targets, impacts, range changes, escapes, purchases and wallet balances. Four level-one Ballistas supply 94.55 raw DPS and 3.64 shots/s against 68.75 incoming Goblin HP/s and 3.75 hits/s required. On floor 5, 568 HP plus 262 shield requires eight 104-damage hits before refill. The Colossus and its descendants have 9,760 HP in total. The Giant froze only the Standard at distance 2.5 from tick 420 through 569. Its personal clock and aura resumed on 570. [Opening and shield arithmetic](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/fixed-map-arithmetic.tsv) · [Boss events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/boss-fixtures.tsv)

**Door wallets and Champion kill cap — passed.** On seed 0 the competent Knight cleared both Mill Stream branches. The Champions branch spawned four Champions, killed three and posted 11 shards. Calm posted 6. A separate fixture compared four Champion kills with zero under otherwise identical conditions. The award increased by three shards, as required by the cap. [Door settlements](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/champions-summary.tsv) · [Per-wave Champions](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/champions-waves.tsv)

**Separate production entries for the omen and kill awards (§11.1) — insufficient evidence.** The checker reconstructs +2 from the chosen omen and +3 from the recorded kills. The Champions wallet reconciles to 4 base + 2 savings + 2 omen + 3 kills = 11. The Calm wallet reconciles to 4 base + 2 savings = 6. Closing this item requires capturing both raw award entries at production settlement for each door. [Settlement checker](../src/towerdefense/climb/sim/ChampionDoorCheck.java) · [Production settlement](../src/towerdefense/climb/run/FloorReward.java)

The camp fork bought its 14-shard blueprint from 17, then rerolled for three. The purchased slot stayed sold. [Camp cards and wallets](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/camp.tsv)

The outgoing Lone Watch bolt dealt 31.2. The Napalm shell retained 108 damage and its patch retained 28.8 HP/s after the adjacent build and source sale. The phased Wraith first accepted the transferred dose at tick 192. [Firing and transfer events](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/firing-plague.tsv) · [Warden score and summoned Wraith rewards](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/summit-scoring.tsv)

The synchronized derived checks cover the two-site hold wallet, mastery fees and refund, the active pulse clock, rate-matched poison replacement, tick-59 HP and shield, two overlapping fire patches, door quote, and live-mastery ranking. On the candidate, 24 HP under 24 HP/s leaves 0.4 after 59 ticks and exactly zero after 60. Siege Bolt and Repeater use their current mastery prices in the fixed-input and frozen-column exercises. [Worked calculations](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/tuned-arithmetic.tsv) · [Mastery rankings](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/mastery-rankings.tsv) · [Fixture expectations](../balance/pack-d3/stat-manifests/fixture-expectations.tsv)

The off-screen UI suite also exercised keyboard fusion, card layout and camp controls. The exact §8 four-card Banner key sequence and the prescribed mouse-versus-keyboard Skip/Mend wallet comparison are unverified on this hash. [UI transcript](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/assertions/ClimbUiChecks.log)

## Affordable standalone summit

Both summit scenarios were rerun on pack I. The standalone cash ledger and wave-by-wave balances were unchanged. The standalone purchase and Warden tables below match all six waves of the R8 replay. Seed 0 is still the lowest winning main competent Knight seed. Its summit trace, build history and final board matched the archived payloads after attaching the same fixture and manifest labels. [29 ledger comparisons with the R8 bundle hash](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/fixture-rerun.tsv) · [Seed-0 cohort match](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/winner.log) · [R8 command history](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/winner/winning-run-commands.tsv)

Knight/Calm seed 0 began at 20 lives with three blueprints, zero relics and ordinary starting gold. 249 kills and 0 escapes produced one settlement. **990 starting gold + 105 early calls + 1085 bounties + 255 clears − 1900 purchases = 535**. Final lives 20, shards 23, score 15910. [Every purchase and wallet](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/summit-summary.tsv) · [Full replayed summit](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/summit-standalone.tsv.gz)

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

The route checkpoints at six tiles are (6,1) and (6,10). Their distances from the first Railgun are √13 and √40. The 4.5-tile acquisition disk contains the route-0 checkpoint. [Source damage, shots and both placements](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/combat/warden-events.tsv)

| Isolated route | Death tick | Position | Killer |
| --- | --- | --- | --- |
| placement-0 | 1706 | (8.429, 5.000) | 2:RAILGUN@8,4 |
| placement-1 | 2097 | (10.975, 6.000) | 7:VENOM_SPIRE@11,4 |

The first victorious main competent Knight seed was 0. It entered Spire Gate through Horde door 2 with 38 lives, 5 shards and 990 gold. Summit spend was 2545 gold. The Warden died at (3.051, 1.000). Final score 91350, lives 41, shards 36. [Inventory](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/winning-summit-summary.tsv) · [Purchases](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/winning-summit-purchases.tsv) · [Warden range trace](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/winning-warden.tsv) · [R8 full summit](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/winner/winning-summit.tsv)

## Open work before the 5 December delivery

### 1. Human-only gates: procedure and result sheet

**H1–H6 are OPEN.** The R8 attempt register records zero browser journeys, timed attempts and listening sessions. The two §2.3 visual assessments also await their first human observation. The project owner or a group member performs each check. For H6 a second person prepares and marks the frames, keeping the answer key private until the reviewer submits answers. Only human observations may populate the sheet. [Attempt register](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv) · [Art criteria](climb-design.md#23-art)

**Common setup for H1–H6.** Use the [directory extraction and checksum commands](#directory-for-browser-qualification) from the repository root. Use the 128-file pack J tester ZIP SHA-256 `077e20c6b6802fd8db23888addecbb746fec7cdab2fe59bd1ba321aa8b387eb8`, served-file manifest SHA-256 `bc9aaa7f63e09cdb0848811cc3c8f81e08d5f8bf1b2c02dcbeac5cc1fc87e26c` and candidate stat manifest SHA-256 `94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123`. Keep the server running. For the commands below, set `web` in a second terminal to the absolute “Verified serving directory” printed in `handoff.log`. Keep that log with the results. The planned configuration is macOS, Chrome at 100% zoom with a 1280 × 800 CSS-pixel viewport, and the game's native 1000 × 480 content area (800 × 480 map). For desktop use Temurin 21 and the same native game size. Record actual OS/browser or Java versions, viewport, zoom and audio output. Use a separate evidence directory per session and save its path in the sheet.

1. **H1 · Browser journey and score restart (§9, shipment).** Open `http://127.0.0.1:8000/` in a fresh persistent Chrome profile. Confirm a fresh score table. Use the title and difficulty controls, note the displayed seed, use both keyboard and mouse, enable the page Music control and confirm audible cue changes. Play the same run through doors, battles, spoils, camp, all three act transitions and summit victory. Enter a qualifying name, return to title, close and reopen the game at the same origin in the same profile, then read the score table. Record all attempts, checkpoint times, inputs, cues, seed, result, saved name/score, observed virtual file location (expected `/files/data/climb-scores.txt`) and the readback. Pass on one complete witnessed journey with correct controls, fallback playback and the same named score after restart. Record a reproducible malfunction as FAIL. A loss or interrupted run stays in the log and leaves qualification open until the journey is covered.
2. **H2 · Human Knight timing (§11.2 test 6).** The proposed owner/group-member booking is 4 December, 14:00–16:00 China Standard Time (UTC+8), subject to lead confirmation before content lock. Start at `http://127.0.0.1:8000/?seed=0`, then use `?seed=1`, `?seed=2` and successive integers across testers. Select Knight, confirm the displayed seed and allow 2× freely. Time every attempt from entry into difficulty selection to the result. Record per floor disjoint countdown/build, active combat, choice and pause times, each speed change, final floor and outcome. Assign transitions to the incoming screen. Keep losses separately. Stop at two distinct winning seeds or window close. Across **all wins**, compute median total time including pauses and median per-run sum on difficulty, doors, spoils, blueprints and camp. Average the middle two for an even count. Pass with two or more distinct winning seeds and both medians within 25–35 and 8–12 minutes respectively, inclusive. With enough wins an out-of-band median fails. Fewer winning seeds leaves timing open.
3. **H3 · Desktop listening (§7, desktop audio approval).** Run `(cd "$web" && java -jar game.jar)` on macOS with audio enabled. In play, hear Greenwood, Frostpass, Cinderlands, Boss and Camp through three consecutive loop joins **each**. Record each join, track, time and any click or gap. Confirm Camp continues from its current position through spoils → camp → doors. From summit battle hear Boss switch to Camp on victory and separately on defeat. Pass when all 15 joins are free of audible clicks and gaps, both Camp transitions continue uninterrupted and both result cues switch correctly. Any observed breach fails.
4. **H4 · Browser listening (§7, browser audio approval).** Open `http://127.0.0.1:8000/` and enable the page Music button. Repeat the entire H3 procedure through the browser fallback. Keep a separate 15-join log, both continuity checks and both summit outcomes, linked to the relevant browser attempts. Apply the same pass/fail criteria to this output. A missing track or outcome leaves coverage open. [Packaged track inventory](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/measurements.txt)
5. **H5 · Seven-map legibility (§2.3, painting approval).** Use the preparation commands below. For each map, view the 800 × 480 composite with its matching guide overlaid, then hide the guide. At native size identify every entrance, road, base and build site. Save the guide-on and guide-off images, map name, attempt number and coordinates of every error. Separately compare the painting’s exported five-class tile mask against all 240 cells of its source map. The map-derived guide supplies the reference for that comparison; the art owner must supply the independent painting mask. Pass a map only with 240 matching cells and complete unaided legibility. A mismatch or misidentification returns that painting for revision. After two failed painting reviews the map uses the program-drawn biome tiles. The assessment passes when all seven selected map treatments meet the criteria. Missing inputs leave the affected map open.
6. **H6 · Combat-state identification (§2.3, combat-art approval).** Use the four `readability-*.png` frames prepared below, one each from Greenwood, Frostpass, Cinderlands and the summit. Display at 1000 × 480, giving 40 px per tile. The preparer marks actors with neutral numbers and retains a separate key from the staged scene. The reviewer names each marked actor and its state unaided, including shield up/down, Wraith solid/phased, a Champion, a frozen tower and **both** members of the overlapping pair. Save the numbered frames, verbatim answers and subsequently revealed key. Pass only if every required actor and state is correctly identified. A wrong identification fails and returns combat readability to art review. Incomplete coverage stays open. [Staged actor key for the preparer](../src/towerdefense/test/ClimbShotReadability.java)

**Art inputs for H5 and H6.** From the repository root with `web` set as above, the preparer runs the following in scratch. It uses the served pack J source for the gallery driver and the verified JAR and assets for rendering.

```sh
set -eu
art=$(mktemp -d)
git archive 7bd73f36753be7c883cde492453aca3279aaee83 src | tar -x -C "$art"
mkdir "$art/classes" "$art/maps"
find "$art/src" -name '*.java' > "$art/sources"
javac --release 21 -d "$art/classes" @"$art/sources"
(cd "$web" && java -Djava.awt.headless=true -cp "game.jar:$art/classes"   towerdefense.test.ClimbShots "$art/frames")
cat > "$art/MapSheets.java" <<'GUIDES'
import java.nio.file.*;
import java.awt.*;
import java.awt.image.*;
import javax.imageio.ImageIO;
import towerdefense.io.MapLoader;
class MapSheets {
    public static void main(String[] args) throws Exception {
        for (var file : Files.newDirectoryStream(Path.of("data/maps/climb"), "*.txt")) {
            var id = file.getFileName().toString().replace(".txt", "");
            var map = MapLoader.loadClimb(file.toFile());
            MapLoader.loadPaintings(Path.of("assets/backgrounds").toFile(), file.toFile(), map);
            var image = new BufferedImage(800, 480, BufferedImage.TYPE_INT_RGB);
            var g = image.createGraphics();
            map.render(g); map.renderForeground(g);
            var dir = Path.of(args[0]);
            ImageIO.write(image, "png", dir.resolve(id + "-composite.png").toFile());
            var grid = Files.readAllLines(file);
            for (int y = 0; y < 12; y++) for (int x = 0; x < 20; x++) {
                g.setColor(Color.WHITE); g.fillRect(40*x+12,40*y+10,16,19);
                g.setColor(Color.BLACK); g.drawString(grid.get(y).substring(x,x+1),40*x+16,40*y+24);
            }
            g.dispose();
            ImageIO.write(image, "png", dir.resolve(id + "-guide-on.png").toFile());
        }
    }
}
GUIDES
(cd "$web" && java -Djava.awt.headless=true -cp game.jar "$art/MapSheets.java" "$art/maps")
echo "Review inputs: $art/maps and $art/frames"
```

Pair the composite and guide-on files for `mill_stream`, `old_crossroads`, `frozen_lake`, `twin_passes`, `lava_switchback`, `caldera_fork` and `spire_gate`. The five guide codes are `.` buildable, `X` scenery, `#` road, `S` entrance and `B` base. The gallery exports double-size frames. Display the full frames at half their exported dimensions for H6. Retain the prepared inputs with the human session.

**Result sheet.** Copy a row for each attempt or platform session. Leave the result empty while coverage is insufficient, and record the missing evidence in Notes. At M4 record the timing, audio and visual dispositions alongside the six §9 release checks. H1 is the required shipping-interface check. Keep the art dispositions with the M4 selection record, including any returned painting or fallback tile treatment.

| Gate ID | Tester | Date | Bundle SHA-256 | Result (PASS/FAIL) | Evidence path | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| H1 | | | | | | |
| H2 | | | | | | |
| H3 | | | | | | |
| H4 | | | | | | |
| H5 | | | | | | |
| H6 | | | | | | |

### 2. Release selection and rerun allowance

At M3 close, record the first fallback hash with six passes. If none qualifies, shipment remains blocked. For a different selected bundle, verify its four combat passes and ladder pass and rerun its shipping journey on that hash. [Measured pack I gate records](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/gates.tsv)

The measured sequential simulation subtotal on eight workers is **683.265 s (about 11 min 23 s)**: 42.939 s main + 333.987 s supplemental + 224.210 s paired + 82.129 s main repeat in `fixtures.sh`. Add build time, remaining fixtures, analysis and contingency for host contention before the lead fixes the cutoff. Use the earlier of M3 close (4 December midday) and M4 content lock minus that full allowance and the confirmed human window. [Main](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main.log) · [Supplemental](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/supplemental.log) · [Pairs](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/pairs.log) · [Main repeat](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/main-repeat.log) · [Fixture sequence](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/fixtures.sh)

Ember Purse remains open for the transaction mismatch despite meeting the economic numerical criteria. The ten short observational rows plus Ember Purse account for the eleven insufficient-evidence options in the runner totals. [Economic use](#economic-use)

Use the R8 option table to select failed forks for inspection while the rules window is open. For a one-sided result, inspect the first divergent wave, receiver coverage and affordable alternatives. For short rows, count legal opportunities by carrier or recipe. A numerical change needs a new candidate, new hashes, affected pairs, both screens, main cohorts and §9 checks before selection. At cutoff record each measured failure and short denominator on the selected hash. The proposed Ballista mastery retune and other §12 experiments belong to post-release work.

## Reproducing the evidence

From the repository root with Temurin 21.0.13.1, Git, Python 3 and Node.js, run:

```sh
sh balance/pack-r8/reproduce.sh "$(mktemp -d)"
```

The recipe exports the pinned commit into scratch space, builds its served bundle and compiles all sources independently. It runs both players on seeds 0–199 twice, the competent Knight on seeds 200–6199, and both branches for every retained suspect or fresh referral. It rebuilds the two screens, measures the verdicts, repeats the combat and settlement fixtures and checks the results against the retained digests. The packed JAR comes first on the runner classpath. The journey’s child JVM uses the full scratch compilation whose 226 production classes matched the JAR. The R6/R7 repeat runs belong to the preceding game commit. [R8 recipe](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/reproduce.sh) · [R8 result checksums](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/results.sha256) · [Historical R7 repeat](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r7/repeat-run.log)

### Historical D4 reproduction at climb-report-r5

To regenerate the historical selected D4 cohorts, forks and fixtures, use a local repository containing that tag and the simulator base commit `d20acb67a74a46913911dae2270ecb1cb9efa5f6`. Use Temurin 21.0.13.1, Python 3, Node.js and Git with `clone --revision`.

The first checkout supplies the tagged report, recipe, D4 evidence package and historical archive at `balance/pack-d-v2.7-checkpoint.zip`. The second checkout supplies the older simulator sources and D3 fixtures. The recipe copies the archive from the handoff into the simulator checkout at the same relative path and checks its SHA-256 before rebuilding. [Historical archive](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d-v2.7-checkpoint.zip) · [Reproduction recipe](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/reproduce.sh)

```sh
set -eu
repo=$PWD
scratch=$(mktemp -d)
git clone --quiet --branch climb-report-r5 "$repo" "$scratch/handoff"
package="$scratch/handoff/balance/pack-d4"
git clone --quiet --revision=d20acb67a74a46913911dae2270ecb1cb9efa5f6 "$repo" "$scratch/tree"
(cd "$scratch/tree" && sh "$package/reproduce.sh" "$package" "$scratch/results")
```

The script verifies the retained ZIP hash, restores its complete `web/` directory and checks the individual files. It then applies the comparator and regression patch, compiles every source, rebuilds the browser bundle and checks its bytes. For the current release, run `java -ea -cp bin towerdefense.test.ClimbSimulation`, `java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbUiChecks` and `java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney`. The historical script also runs the selected 1,200 main runs (both players, three difficulties, seeds 0–199), 6,000 supplemental competent Knight runs (seeds 200–6199), 1,260 paired forks (42 registered options × 30 seeds, both branches), both observation windows, the Mill replay and both versions of the mastery encounters (v2.9 and selected).

The six D2 and four D3 trial grids are retained measurements. To recompute the win columns in the tuning tables, decompress each trial’s `main.tsv.gz`, group by player and difficulty and count wins. All ten trial win counts match the published tables. The sibling paired summaries and focus ledgers supply the option columns. [Counts from the retained grids](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r7/trial-wins.tsv)

- D2 main rows: [trial 1](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/1/main.tsv.gz), [trial 2](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/2/main.tsv.gz), [trial 3](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/3/main.tsv.gz), [trial 4](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/4/main.tsv.gz), [trial 5](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/5/main.tsv.gz), [trial 6](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d2/iterations/6/main.tsv.gz).
- D3 main rows: [trial 1](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/iterations/1/main.tsv.gz), [trial 2](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/iterations/2/main.tsv.gz), [trial 3](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/iterations/3/main.tsv.gz), [trial 4](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/iterations/4/main.tsv.gz).

`FixedMapChecks` writes the four map ledgers and their independent replays. `WinnerSummit` selects the lowest winning competent Knight seed from the freshly generated main cohort and replays its summit. `ChampionDoorCheck` supplies both door traces. The verifier appends the published `fixtureLabel` and `statManifest` columns to the raw TSVs, preserving row order, tabs and LF endings. For each event stream it checks the original, the independent replay, the decompressed published archive and the two published SHA-256 values. It also checks the 18 existing fixtures and four supporting summaries or command lists. [Executable recipe](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/reproduce.sh) · [Archive conversion and checks](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/verify-ledgers.py) · [Published replay digests](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d3/fixtures/replay-digests.tsv)

The earlier D4 clean-clone run reproduced the release evidence. The 18 fixture payloads, four map ledgers, two door ledgers, winning summit and four supporting files all matched. The two versions of the mastery encounters, Mill command and loop traces, four suite transcripts, both cohort files, corrected receipts, option summary and screen audits also matched. [D4 clean execution record](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/clean-reproduction.log) · [29 payload comparisons](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/fixture-rerun.tsv)

The checkpoint-copy check **passed on the working tree prepared for the `climb-report-r5` tag** on 3 December. The amended recipe copied the historical ZIP into a fresh staging directory. The destination matched the source byte for byte and verified against the expected SHA-256, `40ca4e56d3dbf6f4fba74d3d7559803cfcd7b16cf23dd2a6bd2c47a134df5fdf`. [Working-tree check output](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-d4/checkpoint-copy.log)

## Selected numerical changes since design v2.9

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
