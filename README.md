# EE3206 Tower Defense

> **快速开始**
>
> 只需 JDK 21 或更高版本。打开终端，进入含有 `src`、`data` 和 `assets` 的项目根目录。macOS / Linux 用户依次运行：
>
> ```sh
> javac -d bin $(find src -name "*.java")
> java -cp bin towerdefense.Main
> ```
>
> Windows 用户请用下方 **Build and run** 中的 cmd 命令。左键点草地再选塔；也可把鼠标移到草地上按 1、2、3 建箭塔、炮塔、冰塔。左键点已有的塔可升级或出售。空格立即开波，Esc 暂停或继续，F 切换一倍和两倍速度。

Defend the base against ten waves of enemies in this Java Swing game. Place towers beside the road, spend gold on upgrades, and fuse matching towers to increase their reach and power.

![Towers defending the road during a wave](docs/screenshots/gameplay.png)

![Tower action menu on the map](docs/screenshots/tower-menu.png)

## Requirements

A JDK, version 21 or later, is the only requirement. Check your installed version with:

```sh
java -version
```

## Build and run

Open a terminal in the project root, the folder containing `src/`, `data/`, and `assets/`.

**macOS / Linux**

```sh
javac -d bin $(find src -name "*.java")
java -cp bin towerdefense.Main
```

**Windows Command Prompt (cmd)**

Use a project path without spaces for this command block because `dir` writes unquoted full paths to the source list.

```bat
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin towerdefense.Main
```

Start the game from the project root each time. It reads `data/` and `assets/` relative to the current directory. A **Level loading error** dialog gives the reason a level or image could not be loaded. If it reports a missing file, check the working directory and the file named in the message.

## Play in the browser (CheerpJ)

Run `sh build-web.sh` from the project root. It builds `web/game.jar` and copies the game data and assets alongside `web/index.html`.

Serve the `web/` folder over HTTP with a server that supports Range requests, then open the served page. Opening the HTML file directly from disk will not start the game. CheerpJ downloads the Java runtime on first launch. Scores and saved games are kept in the browser’s storage for the site.

## How to play

You start with 20 lives and 150 gold. Click empty grass near the road, then click a tower option to build it. Towers attack automatically. Enemies follow the road from spawn to base. Each escape costs lives according to the enemy type. Clear the last wave with at least one life to win. Losing the last life ends the game.

You have 20 seconds of game time before the first wave and 10 seconds after each cleared wave to prepare for the next. **Space** starts the next wave immediately during a build countdown. You can also build, upgrade, sell, and fuse during a wave.

## Controls

**Mouse**

| Action | Result |
| --- | --- |
| Hover over empty grass | Highlights a buildable tile when both menus are closed. |
| Left-click grass, then hover over a build option | Opens the build menu for that tile and previews the hovered tower’s range. Click the option to buy. |
| Left-click a tower | Selects it, shows its current range and stats, and opens its Upgrade, Targeting, Sell, and Fuse options. Click an option to use it. |
| Hover over an available upgrade or fusion | Shows the next range as a lighter circle. Fusion also outlines the partner’s tile. |
| Left-click a road or blocked tile | Closes the menu, flashes the tile red, and explains the placement problem in the side panel. |
| Right-click the map | Closes either menu and clears the selection. |
| Click Start now, Pause / Resume, or Speed in the side panel | Starts the next wave during the countdown, toggles pause, or switches game speed. |
| Click Save or Load in the side panel | Save the current build phase or restore the saved game. |
| At the end of a game | Enter a name in the score prompt, or choose Cancel to use Player. |

**Keyboard**

| Key | Action |
| --- | --- |
| **1 / 2 / 3** | Build Arrow / Cannon / Ice. With the build menu open, the key uses its selected tile even if the pointer has moved. Otherwise it uses the tile under the pointer. |
| **U** | Upgrade the selected tower. |
| **T** | Cycle the selected Arrow or Cannon tower’s targeting mode. |
| **S** | Sell the selected tower immediately for the displayed refund. |
| **M** | Fuse the selected tower with its eligible neighbour. |
| **Space** | Start the next wave during the build phase. |
| **Esc** | Pause or resume. Pausing closes the map menus. |
| **F** | Toggle between 1× and 2× game speed. |
| **K** | Save during the build phase. |
| **L** | Load during the build phase. |
| **R** | Restart on the victory or game-over screen. |

## Towers

Values separated by slashes are for levels 1 / 2 / 3, in order. Ranges are measured in tiles from the tower centre to the enemy centre.

| Tower | Build cost | Attack at levels 1 / 2 / 3 | Range | Interval | Upgrade gold, 1→2 / 2→3 |
| --- | ---: | --- | --- | ---: | --- |
| Arrow | 50 | Homing arrow deals 10 / 15 / 20 damage to one enemy. | 3.0 / 3.25 / 3.5 | 0.4 s | 40 / 60 |
| Cannon | 100 | Shell deals 40 / 60 / 80 damage within 1.25 tiles of impact and pushes enemies back 0.10 / 0.15 / 0.20 tiles. | 2.5 / 2.75 / 3.0 | 1.5 s | 80 / 120 |
| Ice | 75 | Pulse slows every susceptible enemy in range to 70% / 60% / 50% of walking speed for 1.5 s. | 2.0 / 2.25 / 2.5 | 1.5 s | 60 / 90 |

**Targeting.** Arrow and Cannon start on **First**, the enemy farthest along the road. Press **T** to cycle to **Nearest** (closest to the tower), then **Strongest** (highest current HP), then back to First. Ice affects all susceptible enemies in range. Overlapping slows keep the stronger effect and refresh its duration.

**Selling.** The refund is 60% of the total gold invested in the tower, rounded down. A level-3 Arrow tower costs 50 + 40 + 60 gold and sells for 90.

**Menu locks.** Click a padlock for an explanation in the side panel. On Upgrade, `MAX` means level 3 and `ELITE` means the tower is already fused. On Targeting, `ALL` means Ice affects the whole area. On Fuse, `LV 3` means the selected tower needs upgrades, `PAIR` means it needs a matching neighbour, and `DONE` means it is already Elite. A red price means you need more gold.

## Fusion

Select a level-3 tower with a level-3 neighbour of the same type sharing an edge and press **M**. If several neighbours qualify, the game chooses the first in north, east, south, west order. Fusion costs no gold: the selected tower becomes Elite, the partner’s tile becomes free, and both investments count toward the survivor’s sell value. A gold star marks the Elite tower.

| Elite tower | Attack | Range (tiles) |
| --- | --- | ---: |
| Arrow | 45 damage per arrow | 4.0 |
| Cannon | 170 blast damage and 0.30 tiles of knockback | 3.5 |
| Ice | Slows enemies to 35% of walking speed | 3.0 |

## Enemies

| Enemy | Wave-1 HP | Speed (tiles/s) | Gold per kill | Lives per escape | Special rules |
| --- | ---: | ---: | ---: | ---: | --- |
| Grunt | 60 | 1.5 | 5 | 1 | Full slow and knockback effects. |
| Runner | 35 | 3.0 | 6 | 1 | Full slow and knockback effects. |
| Tank | 300 | 0.9 | 15 | 2 | Armour subtracts 6 from each hit, with a minimum of 1 damage. Knockback distance is halved. |
| Boss | 1500 | 0.7 | 100 | 5 | Immune to slow and knockback. |

In wave `n`, starting HP is `round(base HP × (1 + 0.20 × (n − 1)))`. Each wave adds 20% of the original base HP. The wave-10 Boss starts with 4,200 HP.

## Waves and scoring

The ten waves come from [data/waves/level1.txt](data/waves/level1.txt). The first wave sends eight Grunts one second apart. A wave clears when all its groups have finished spawning, every enemy has been killed or escaped, and the base still has lives.

| Event | Gold earned | Score earned |
| --- | ---: | ---: |
| Kill an enemy | Its listed reward | 10 × its gold reward |
| Clear wave `n` | 20 + 5 × n | 100 × n |
| Win the game | — | 50 × remaining lives, in addition to the final wave bonus |

## High scores and saving

After victory or defeat, enter your name for the leaderboard. A blank name or Cancel uses Player. The end screen shows the ten highest scores from `data/scores.txt`, with earlier entries first on ties. Your new entry is highlighted if it ranks in the top ten.

During the build phase, **K** writes the current game to `data/savegame.dat`, replacing the previous save. **L** restores the wave, resources, score, statistics, and towers, then restarts the build countdown. The side panel reports success or a file error.

## Tests

After compiling, run the simulation from the project root with assertions enabled:

```sh
java -ea -cp bin towerdefense.test.HeadlessSimulation
```

It runs without a window. A successful run ends with `ALL TESTS PASSED`.

| Test | What it checks |
| --- | --- |
| T1 | Level geometry, route endpoints and length, and buildable and blocked tile counts. |
| T2 | A duplicate spawn, a fork, and a short map row each report the correct file and line. |
| T3 | A Grunt follows the route in about 22 s, costs one life on escape, and leaves gold unchanged. |
| T4 | An undefended base falls in wave 2 with 175 gold and 100 score. |
| T5 | Invalid placement and insufficient gold preserve the tower count and gold balance. |
| T6 | An Arrow tower kills a Grunt, earns its reward once, and leaves no enemies or projectiles. |
| T7 | Tank armour reduces a 10-damage hit to 4 and a 3-damage hit to 1. |
| T8 | Slow changes movement, a weaker pulse refreshes a stronger slow, and the Boss stays at full speed. |
| T9 | Arrow upgrade prices and stats, the level limit, the 90-gold refund, and the freed tile. |
| T10 | The enemy factory produces a wave-10 Boss with 4,200 HP and a wave-9 Tank with 780 HP. |
| T11 | The reference build wins. The test prints lives after each cleared wave and the final totals. |
| T12 | Repeating the reference build gives the same outcome, gold, lives, and score. |
| T13 | An unknown enemy type and a nonnumeric count report the correct wave-file line. |
| T14 | The first automatic wave starts at the end of its build countdown. |
| T15 | Knockback distance, a weaker repeat push, Tank resistance, Boss immunity, and the spawn boundary. |
| T16 | Matching towers fuse, free a tile, and sell for their combined refund. Ineligible fusions and an Elite upgrade are refused. |
| T17 | Saves and restores a build phase with an Elite tower, compares the following wave, and checks that saving during a wave is refused. |
| T18 | Keeps the best ten of twelve scores in stable order, reloads them, and reports the line of a malformed entry. |

## Project layout

Package names below are relative to `src/towerdefense/`.

| Location | Purpose |
| --- | --- |
| `towerdefense` (root package) | `Main` loads the level and art and opens the game window. |
| `core` | Game settings, world, player, wave scheduling, game loop, and event listeners. |
| `effect` | Status effects that change enemy movement. |
| `entity` | Shared game objects, object managers, rendering interface, and sprites. |
| `entity.enemy` | Enemy types, movement, and construction. |
| `entity.fx` | Visual effects such as particles, damage numbers, and explosions. |
| `entity.projectile` | Arrow and shell flight and impact. |
| `entity.tower` | Towers, attacks, levels, and targeting strategies. |
| `exception` | Configuration errors and rejected player actions. |
| `io` | Map and wave file loaders. |
| `map` | Terrain, map drawing, and route geometry. |
| `test` | Headless simulation and reference build. |
| `ui` | Swing window, map controls, menus, and side panel. |
| `data/` | Map and wave definitions. |
| `assets/` | Sprites, painted backgrounds, fallback terrain, and art credits. |
| `docs/` | Gameplay and tower-menu screenshots. |

## Changing the level

**Map.** Edit [data/maps/level1.txt](data/maps/level1.txt). Use 12 rows of exactly 20 characters. Use one spawn and one base. The path must connect them through shared tile edges in a single unbranched route that includes every road tile.

| Character | Tile |
| --- | --- |
| `.` | Buildable grass |
| `X` | Blocked ground |
| `#` | Road |
| `S` | Spawn |
| `B` | Base |

**Waves.** Each group in the wave file uses five comma-separated fields: `wave, enemyType, count, intervalSeconds, startDelaySeconds`. For example, `3, RUNNER, 6, 0.5, 7` starts six Runners seven seconds into wave 3, spaced half a second apart. Several groups may share a wave. Use consecutive wave numbers starting at 1, positive integer counts, and finite, nonnegative times. A zero interval releases the whole group together. Valid types are `GRUNT`, `RUNNER`, `TANK`, and `BOSS`. Blank lines and lines starting with `#` are skipped.

**Background.** The optional painting at `assets/backgrounds/<map name>.png` covers the whole map. For `level1.txt` the game looks for `assets/backgrounds/level1.png`. When the painting is absent, the game draws terrain tiles from the map file. The text map defines the route and buildable spaces in either case.

## Art and credits

The pixel-art sprites and painted background were generated with an AI image model. The fallback terrain tiles come from Kenney’s CC0 *Tower Defense (top-down)* pack. [Full art credits](assets/CREDITS.txt)
