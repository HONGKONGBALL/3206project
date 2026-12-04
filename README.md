# EE3206 Tower Defense — Tower Climb

EE3206 (Object-Oriented Programming) group project. A single-player 2D tower-defense game written in Java with Swing, using only the JDK standard library (Java 21 or later).

The game is a ten-floor **Tower Climb**: 45 waves across three acts and a two-phase summit. Between floors the player chooses doors, collects spoils and spends shards at camp. On the summit the Spire Warden shatters the player's towers, cleaves the outer gate and is finally executed in the inner citadel.

- Play in the browser: <https://hongkongball.github.io/3206project/>
- Source: <https://github.com/HONGKONGBALL/3206project>
- Developers: Liu Zhenhua (leader), Xie Jiachen, Keung Chi Ho, Zhang Yau Hoi, Sze Chun Yik

This README follows the project's deliverables: [usage of the program](#1-usage-of-the-program), [OOD design (UML)](#2-ood-design-uml), [OO principles adopted](#3-oo-principles-adopted), [major functions and use-case workflows](#4-major-functions-and-use-case-workflows), [workload allocation](#5-workload-allocation), and [source code and runnable JAR](#6-source-code-and-runnable-jar).

## Contents

1. [Usage of the program](#1-usage-of-the-program)
2. [OOD design (UML)](#2-ood-design-uml)
3. [OO principles adopted](#3-oo-principles-adopted)
4. [Major functions and use-case workflows](#4-major-functions-and-use-case-workflows)
5. [Workload allocation](#5-workload-allocation)
6. [Source code and runnable JAR](#6-source-code-and-runnable-jar)
7. [Tests](#7-tests)
8. [Project layout](#8-project-layout)
9. [Further documents, art and credits](#9-further-documents-art-and-credits)

---

## 1. Usage of the program

### Quick start

A JDK 21 or later is the only requirement (`java -version` to check). From the project root — the folder that contains `src/`, `data/` and `assets/` — run:

```sh
javac -d bin $(find src -name "*.java")
java -cp bin towerdefense.Main
```

Or run the JAR (see [section 6](#6-source-code-and-runnable-jar)):

```sh
java -jar TowerDefense.jar
```

The game reads `data/` and `assets/` relative to the current directory, so start it from the project root, or pass that folder as the first argument: `java -cp bin towerdefense.Main <resource-folder>`. On the title screen click **Start Game** or press **Enter**.

### How a run works

The run loop is Difficulty → Doors → Battle → Spoils → Camp → Doors → … Floor 10 goes straight to the result screen.

| Floors | Act | Boss (last wave of the act) |
| --- | --- | --- |
| 1–3 | I Greenwood | Elder Treant |
| 4–6 | II Frostpass | Frost Giant |
| 7–9 | III Cinderlands | Magma Colossus |
| 10 | Summit: Spire Gate | Spire Warden |

| Difficulty | Starting lives | Modifiers |
| --- | --- | --- |
| Squire | 25 | Enemy HP and shields ×0.88, score ×0.8 |
| Knight | 20 | Enemy HP and shields ×1.0, score ×1.0 |
| Warlord | 15 | Enemy HP and shields ×1.25, shard gain ×1.25, score ×1.3 |

- **Winning and losing.** An enemy that reaches the castle gate costs lives; zero lives ends the run. Any boss that reaches the gate ends the run at once. Killing the Spire Warden wins.
- **What carries over.** Lives, relics, blueprints and shards carry over between floors; towers and gold do not.
- **Towers.** Six base towers (Ballista, Tesla Coil and Chill Beacon at the start; Bombard, Venom Spire and War Banner from blueprints). Towers level up, then master in one of two directions, and five pairs fuse into Railgun, Siege Engine, Arc Blight, Cryo Mortar and Frostbite Spire. Each tower's targeting mode (First, Last, Strongest, Nearest) can be changed.
- **Doors, spoils, camp, relics.** Each door is a map with an omen that changes its rules. Spoils reward a cleared floor; camp sells healing and other upgrades for shards. There are 24 relics; press **I** in battle to see them.
- **The summit (floor 10).** Waves 1–3 are fought on the outer siege field in front of a shut gate. In wave 3 the sealed Spire Warden walks to the gate; near it, it shatters every tower (refunded in full), then cleaves the gate in a short cut-in and the map changes to the inner citadel. Waves 4–6 add three player-fired traps (portcullis, rune, oil) and seven envoys who seal the Warden; the execution circle finishes it at 10 % HP.

### Controls

| Input | Action |
| --- | --- |
| Click on grass | Open the build menu (shows each tower's range) |
| Click on a tower | Open the tower menu |
| Arrow keys / Enter | Move the map cursor / select |
| 1–6 | Choose a tower in the build menu |
| U / T / S / M | Upgrade / change targeting / sell / fuse (tower menu) |
| Q / E | Pick the first / second mastery (tower menu) |
| Click a trap, or Enter on it | Fire a summit trap during combat |
| Space | Call the first wave; call later waves early for bonus gold |
| Esc | Close a map menu, or pause the battle |
| F | Change game speed (1× / 2×) |
| I | Run inventory |
| B | Toggle music (desktop only) |

A qualifying run can enter a name on the result screen. Desktop rankings are stored in `data/climb-scores.txt`. To replay a seeded run: `java -cp bin towerdefense.Main --climb-seed 37`.

### Browser version

`sh build-web.sh` builds `web/game.jar` for CheerpJ, packs the maps and art into `web/files.zip` and decodes the music to WAV next to `web/index.html`. Serve `web/` over HTTP with a server that supports Range requests (opening the file from disk does not work). The live copy is linked at the top of this file. In the browser, scores are kept in the site's storage and the **Music** button under the game replaces the **B** key.

---

## 2. OOD design (UML)

The game itself has about 160 classes in 17 packages, not counting tests, check programs and balance simulations. The full set of Mermaid class diagrams is in [docs/class-diagram.md](docs/class-diagram.md). The core of the design:

```mermaid
classDiagram
    direction LR
    class Renderable {
        <<interface>>
        +render(g)
    }
    class GameObject {
        <<abstract>>
        -boolean alive
        +update(dt, world)*
        +markDead()
    }
    Renderable <|.. GameObject
    Renderable <|.. GameMap
    GameObject <|-- WalkingEnemy
    WalkingEnemy <|-- Enemy
    Enemy <|-- ClimbEnemy
    ClimbEnemy <|-- Goblin
    ClimbEnemy <|-- MagmaBlob
    ClimbEnemy <|-- PeriodicEnemy
    PeriodicEnemy <|-- SpireWarden
    GameObject <|-- Tower
    Tower <|-- ClimbTower
    GameObject <|-- Projectile
    Projectile <|-- Arrow
    Projectile <|-- Bolt
    Projectile <|-- MortarShell
    GameObject <|-- VisualEffect
    VisualEffect <|-- Burst
    VisualEffect <|-- FloatingText

    class TargetingStrategy {
        <<interface>>
        +select(inRange, tower) Optional~Enemy~
    }
    TargetingStrategy <|.. Targeting
    Tower --> TargetingStrategy : aims with

    class GameListener {
        <<interface>>
        +onEnemyKilled(enemy)
        +onWaveCleared(wave)
        +onWallBroken(warden)
    }
    GameListener <|.. GameStats
    GameListener <|.. SidePanel
    GameListener <|.. WallBreach

    class Modifier {
        +sellPercent(rate) int
        +waveBonus(bonus, gold) int
    }
    Modifier <|-- ClimbModifierChain
    ClimbModifierChain <|-- ModifierSet
    ModifierSet o-- Modifier : relics

    class World {
        +placeTower(type, col, row) Tower
        +upgradeTower(tower)
        +update(dt)
    }
    World *-- Player
    World *-- GameMap
    World *-- WaveSession
    WaveSession --> WaveManager
    WaveSession --> WorldCombat
    WorldCombat --> GateCrossings
    World o-- "*" GameListener
    World --> Modifier
    GameLoop --> World : steps
    ClimbRun --> World : builds each floor
```

Reading the diagram:

- **One base for everything on the map.** `GameObject` is the abstract base of enemies, towers, projectiles and visual effects. `GameObjectManager<T extends GameObject>` updates and draws each group through the base type.
- **Enemy forms are subclasses.** `ClimbEnemy` has 15 concrete forms (Goblin, Raider, Wraith, Magma Blob, the four bosses and others) in `climb.enemy`; each overrides only what differs (armour, death action, periodic ability).
- **`World` is the facade.** The UI and the run call `World`; it delegates to `TowerActions` (shop), `WaveSession` (wave clock and transitions), `WorldCombat` (hits, deaths, births) and `GateCrossings` (escapes and the summit wall).
- **Rules are pluggable.** Relics, omens and difficulty are `Modifier` subclasses composed by `ModifierSet`; game code asks the modifier and never checks which relic is owned.
- **Events go out through `GameListener`.** Statistics, the side panel, screen shake and the wall-breach cut-in all listen to the same simulation events.

---

## 3. OO principles adopted

A table of every course concept with file and method links and code excerpts is in [docs/oop-mapping.md](docs/oop-mapping.md). In short:

| Principle | Where it is used |
| --- | --- |
| **Encapsulation** | `Player` keeps gold and lives private; `spend` checks the balance and throws `InsufficientGoldException`, `loseLives` keeps lives at or above zero. Towers change level only through `TowerActions`. |
| **Inheritance** | `GameObject → WalkingEnemy → Enemy → ClimbEnemy → Goblin…`; `Projectile → Arrow / Bolt / MortarShell`; `StatusEffect → SlowEffect`; `GameException → InvalidActionException…`. |
| **Abstract classes** | `GameObject.update`, `Projectile.onImpact`, `Tower.upgradeCostAt` and `StatusEffect` are abstract; subclasses supply the behaviour. |
| **Interfaces** | `Renderable` (everything drawn), `TargetingStrategy` (implemented by the `Targeting` enum), `GameListener` (observer of simulation events). |
| **Polymorphism** | `GameObjectManager.updateAll` calls `update` on each object's runtime class; `WorldCombat` calls `Enemy.onDeath`, so a Magma Blob splits into Bloblings; a tower calls `TargetingStrategy.select` without knowing the mode; each relic overrides a `Modifier` hook. |
| **Composition and delegation** | `World` owns `Player`, `GameMap`, `WaveSession`; `ClimbTower` delegates firing to `ClimbWeapons`; `ModifierSet` combines several modifiers into one. |
| **Generics** | `GameObjectManager<T extends GameObject>` keeps enemies, towers, projectiles and effects with one implementation. |
| **Exceptions** | `GameException` and its subclasses for rejected actions; `ConfigFormatException` names the file and line of a bad map. |
| **Multithreading** | `GameLoop` runs the fixed-step simulation on its own thread; the Swing thread paints. Both synchronise on the `World`. |
| **File I/O** | `MapLoader` reads the text maps in `data/maps/climb/`; `ClimbHighScoreStore` reads and writes the rankings. |
| **Swing GUI and events** | `GameFrame`, `GamePanel`, `SidePanel`, `TitlePanel`, menus, mouse and keyboard input. |

---

## 4. Major functions and use-case workflows

### Major functions

1. **Tower Climb run** — difficulty, door choices with omens, spoils, camp shop, relics and blueprints carried across ten floors (`climb.run`).
2. **Tower building and management** — place, upgrade, master, fuse, sell and retarget towers with range previews and price checks (`core.TowerActions`, `climb.tower`).
3. **Waves and enemies** — generated wave schedules, 15 enemy forms with armour, shields, splitting, phasing and summoning, and four bosses (`climb.WaveGenerator`, `climb.enemy`).
4. **Real-time combat** — projectiles, area blasts, slows, poison, fire, chain effects and knockback on a fixed 60 Hz step, pause and 2× speed (`core.WorldCombat`, `core.GameLoop`).
5. **Two-phase summit encounter** — tower shatter, the wall-breach cut-in, the map change to the inner citadel, player-fired traps, envoys and the execution circle (`core.WaveSession`, `core.GateCrossings`, `map.Trap`, `ui.WallBreach`).
6. **Scores and persistence** — run score, name entry and a top-ten ranking saved to a file (`io.ClimbHighScoreStore`).

### Use-case workflows

**1. Build a tower and kill an enemy.**
The player clicks a grass tile → `GamePanel` opens `BuildMenu` → choosing a tower calls `World.placeTower` → `TowerActions` checks the tile and calls `Player.spend` (which may throw `InsufficientGoldException`) and adds a `ClimbTower`. On each step `ClimbTower.update` asks its `TargetingStrategy` for an enemy and fires through `ClimbWeapons`, which launches a `Projectile`. On impact `Enemy.takeDamage` lowers HP; at zero `WorldCombat` pays the bounty to `Player` and notifies every `GameListener` (`GameStats` counts the kill, `ScreenFeedback` shakes the screen, `SidePanel` refreshes).

**2. Play a wave and finish a floor.**
**Space** calls `World.startNextWave` → `WaveSession` starts the clock and `WaveManager` admits enemies from the schedule. `GameLoop` advances the world in fixed steps; enemies move along their `PathRoute`, and `GateCrossings` charges lives for escapes. When the schedule is empty and the board is clear, `WaveSession.clearWave` pays the wave bonus and notifies listeners. After the last wave, `ClimbRun`'s listener settles shards and the run moves on to spoils, camp and the next set of doors, where `ClimbRun.enterDoor` loads the next map with `MapLoader`.

**3. The Warden breaks the outer wall (summit, wave 3).**
The sealed `SpireWarden` walks the outer route. When it comes within two tiles of the gate, `WaveSession.shatterTowers` refunds every tower through `TowerActions` and calls `GameListener.onTowersShattered`, and `WallBreach` draws bolts and wreckage. When it reaches the gate, `GateCrossings` reports `onWallBroken`: `WallBreach` captures the outer wall and asks `GameLoop.holdFor` to pause simulation steps while the cut-in plays. In the same step `WaveSession` buries the remaining enemies (`WorldCombat.collapseBoard`), clears the wave and calls `GameMap.switchPhase`, which brings in the inner citadel and its traps.

**4. Save a high score.**
After the Warden dies (or the run is lost) `ClimbRun` calculates the run score → `RunResultPanel` asks `ClimbHighScoreStore` whether it qualifies → the player types a name → the store inserts the `ClimbScore`, keeps the top ten and writes `data/climb-scores.txt`.

---

## 5. Workload allocation

Group of five. The leader designed the architecture and integrated the modules; each member owns the packages listed and can explain every class in them. Package names are relative to `src/towerdefense/`.

| Member | Student ID | Role | Module | Packages | Main classes | Share |
| --- | --- | --- | --- | --- | --- | --- |
| LIU ZHENHUA | 59304468 | Leader | Core architecture, simulation, threading, wave generation, balance, integration | (root), `core`, `entity`, `climb`, `climb.sim` | `Main`, `World`, `WorldCombat`, `WaveSession`, `GameLoop`, `GameListener`, `Player`, `Modifier`, `GameObject`, `GameObjectManager`, `WaveGenerator` | 30% |
| XIE JIACHEN | 59294342 | Member | Enemies, bosses and effects | `entity.enemy`, `climb.enemy`, `effect`, `entity.fx` | `Enemy`, `WalkingEnemy`, `ClimbEnemy`, `SpireWarden`, `StatusEffect`, `SlowEffect`, `VisualEffect` | 17.5% |
| KEUNG CHI HO | 59291561 | Member | Towers, targeting and projectiles | `entity.tower`, `climb.tower`, `entity.projectile` | `Tower`, `ClimbTower`, `ClimbWeapons`, `TargetingStrategy`, `Targeting`, `FusionRecipe`, `Projectile` | 17.5% |
| ZHANG YAU HOI | 59289866 | Member | User interface and audio | `ui`, `audio` | `GameFrame`, `GamePanel`, `BattlePainter`, `SidePanel`, `TitlePanel`, `WallBreach`, `MusicPlayer` | 17.5% |
| SZE CHUN YIK | 58612850 | Member | Run flow, relics, maps, file I/O, exceptions and testing | `climb.run`, `map`, `io`, `exception`, `test` | `ClimbRun`, `Relic`, `GameMap`, `Trap`, `MapLoader`, `ClimbHighScoreStore`, `GameException`, `ClimbSimulation` | 17.5% |

---

## 6. Source code and runnable JAR

### Compile and run from source

**macOS / Linux**

```sh
javac -d bin $(find src -name "*.java")
java -cp bin towerdefense.Main
```

**Windows Command Prompt** (use a project path without spaces)

```bat
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin towerdefense.Main
```

### Build the runnable JAR

After compiling, from the project root:

```sh
jar --create --file TowerDefense.jar --main-class towerdefense.Main -C bin towerdefense
java -jar TowerDefense.jar
```

The JAR holds the classes only. Keep it in the project root next to `data/` and `assets/`, or pass that folder as an argument: `java -jar TowerDefense.jar <resource-folder>`.

---

## 7. Tests

The tests are plain Java programs (no framework). After compiling, from the project root:

```sh
java -ea -cp bin towerdefense.test.ClimbSimulation
java -ea -Djava.awt.headless=true -cp bin towerdefense.ui.ClimbUiChecks
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney
```

`ClimbSimulation` runs the rule and balance checks (C1–C111, including the summit encounter), `ClimbUiChecks` drives the real panels off-screen, and `ClimbJourney` plays a whole run from floor 1 to 10. Report screenshots can be rendered off-screen with `java -Djava.awt.headless=true -cp bin towerdefense.test.ClimbShots <output-dir>`.

---

## 8. Project layout

Package names are relative to `src/towerdefense/`.

| Path | Contents |
| --- | --- |
| (root package) | `Main` loads the sprites and opens the game window |
| `audio` | Desktop music playback and the TDA music codec (`MusicEncoder` packs a WAV, `MusicDecoder` plays or exports it) |
| `climb` | Climb configuration and wave generation |
| `climb.enemy` | The 15 enemy forms and four bosses |
| `climb.run` | Run state, difficulty, doors, omens, spoils, camp, relics, launch options |
| `climb.tower` | Climb towers, weapons, masteries and fusion recipes |
| `climb.sim` | Balance simulations and reference players for the balance report |
| `core` | World, player, rule modifiers, wave session, combat, gate crossings, game loop, listeners |
| `effect` | Status effects that change enemy movement |
| `entity` | Game object base class, object manager, rendering interface, sprites |
| `entity.enemy`, `entity.tower`, `entity.projectile`, `entity.fx` | Shared enemy, tower, projectile and visual-effect behaviour |
| `exception` | Configuration errors and rejected player actions |
| `io` | Map loading and run rankings |
| `map` | Terrain, routes, traps and map drawing |
| `ui` | Swing window, screens, battle painter, menus, side panel, cut-ins |
| `test` | Simulations, regression checks and the screenshot tool |
| `data/maps/climb/` | Seven text maps: a character grid followed by `route:` lines (`size:`, `phase:` and `trap:` lines on the two-phase Spire Gate) |
| `assets/` | Sprites, map paintings, screen art, music and credits |
| `docs/` | Design and report material (see below) |
| `balance/` | The stat manifests the balance simulation reads; the full evidence is kept at commit `235ae18` ([balance/README.md](balance/README.md)) |
| `web/`, `build-web.sh` | Browser build |

---

## 9. Further documents, art and credits

| Document | Contents |
| --- | --- |
| [docs/class-diagram.md](docs/class-diagram.md) | Full UML class diagrams |
| [docs/oop-mapping.md](docs/oop-mapping.md) | Course concepts mapped to files and methods, with excerpts |
| [docs/climb-design.md](docs/climb-design.md) | Game design specification |
| [docs/climb-balance-report.md](docs/climb-balance-report.md) | Balance analysis |
| [docs/demo-script.md](docs/demo-script.md) | Three-minute demo script |
| [docs/deviations.md](docs/deviations.md) | Changes from the original PRD and why |
| [docs/screenshots/](docs/screenshots/) | Report screenshots |

The pixel-art sprites, map paintings and screen art were generated with AI image tools and edited by hand; cut-in effects are drawn in code. The fallback terrain tiles come from Kenney's CC0 *Tower Defense (top-down)* pack. Full sources for art and music: [assets/CREDITS.txt](assets/CREDITS.txt).
