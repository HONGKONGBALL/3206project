# Hand-back summary

This summary answers section 8 of [HANDOFF.md](../HANDOFF.md).

| Item | Deliverable | File |
| --- | --- | --- |
| 1 | Build, launch and test results | [handback.md](handback.md#build-and-test) |
| 2 | Run instructions and controls | [README.md](../README.md) |
| 3 | Class diagram | [class-diagram.md](class-diagram.md) |
| 4 | Course OOP concepts mapped to code | [oop-mapping.md](oop-mapping.md) |
| 5 | Design changes and reasons | [deviations.md](deviations.md) |
| 6 | Known issues and unfinished work | [handback.md](handback.md#known-issues-and-unfinished-work) |
| 7 | Three-minute demo script | [demo-script.md](demo-script.md) |

Report screenshots of the final build are in [screenshots/](screenshots/): title, door choice, battle, tower menu with fusion partners, camp and the win screen. `java -Djava.awt.headless=true -cp bin towerdefense.test.ClimbShots <dir>` renders the full set of 32, including the open Developers card.

## Build and test

From the project root, compile and run the three suites with assertions enabled.

```sh
javac -d bin $(find src -name "*.java")
java -ea -cp bin towerdefense.test.ClimbSimulation
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbUiChecks
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney
```

To play on the desktop after compiling, run `java -cp bin towerdefense.Main`.

Verification on 2026-12-04 used Temurin 21.0.13.1 and a temporary class directory in place of `bin`. The default compile produced no output. With `-Xlint:all`, javac reported 29 `[serial]` warnings and one `[this-escape]` warning at [Enemy.java, line 23](../src/towerdefense/entity/enemy/Enemy.java#L23).

All three suites exited successfully. Counts below use the whole word `PASS`.

ClimbSimulation printed 111 PASS lines. Its last seven lines were

```text
C106 PASS
C107 PASS
C108 PASS
C109 PASS
C110 PASS
C111 PASS
ALL CLIMB TESTS PASSED
```

ClimbUiChecks printed one PASS line. Its complete output was

```text
C91 PASS
```

ClimbJourney printed zero standalone PASS lines and ended with a success message. Its complete output was

```text
Competent SQUIRE seed 0
Floors reached: [1, 2, 3, 4, 5, 6, 7, 8, 9, 10]
CLIMB JOURNEY PASSED
```

## Known issues and unfinished work

- Revision 9 of the [balance report](climb-balance-report.md) records 52 individual options on measured pack I. Of those, 30 passed, 11 failed their paired tests and 11 had insufficient evidence. The report counts the aggregate Standard row separately.
- Commit `2f751fb` records that design v2.16 and balance report revision 9 were awaiting independent review. The [current design](climb-design.md) is v2.17.
- The game uses painted maps, sprites and synthesised music. Review panels selected the art across several rounds (`cae3c5e`). Human checks of map legibility, combat-state recognition and music playback on desktop and in the browser remain open in the [assessment register](https://github.com/HONGKONGBALL/3206project/blob/235ae18f96986ae4337bc554585e603198e6910c/balance/pack-r8/attempt-status.tsv).
- The [human test procedure](climb-balance-report.md#open-work-before-the-5-december-delivery) still calls for a full win in a real browser and timed human wins on two distinct Knight seeds.
- The repository’s `origin/gh-pages` reference records a browser build from the older main revision `cecbfd9`. Publishing this branch requires running `sh build-web.sh` and deploying the resulting `web/` directory.
- Group members fill in the `Name`, `Student ID` and `Section` fields marked `TODO` in the source headers. [HANDOFF section 9](../HANDOFF.md) reserves the name and student ID for them.
- Group members write the final report using the materials in [docs/](./), as assigned in [PRD section 8](../PRD.md).
- Rankings are local to each installation or browser. Desktop scores use `data/climb-scores.txt`, and browser scores use site storage. [README](../README.md)

## Deviations

[deviations.md](deviations.md) lists the changes from the original design and the reason for each.
