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
> Windows 用户请用下方 **Build and run** 中的 cmd 命令。标题画面按 Enter 或空格进入战役，按 C 进入 Tower Climb。左键点草地再选塔；也可把鼠标移到草地上按 1、2、3 建箭塔、炮塔、冰塔。左键点已有的塔可升级或出售。空格立即开波，Esc 打开暂停菜单，再按一次继续。战役中按一次 R，或在暂停菜单点 Restart，即可回到第一波前的准备阶段。爬塔暂停菜单只显示 Resume，点击后继续当前战斗；R 仅在营地用于刷新商品。F 切换一倍和两倍速度。

Play the ten-wave campaign or defend the base across ten floors in Tower Climb. Place towers beside the road, spend gold on upgrades, and fuse matching towers to increase their reach and power.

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

The **Music** button below the game starts or pauses the browser’s audio loop. Music starts off.

## How to play

On the title screen, choose **Play** (Enter or Space) for the campaign or **Tower Climb** (C) for a run. The campaign starts with 20 lives and 150 gold. Click empty grass near the road, then click a tower option to build it. Towers attack automatically. Enemies follow the road from spawn to base. Each escape costs lives according to the enemy type. Clear the last wave with at least one life to win. Losing the last life ends the game.

When a battle opens, you have 20 seconds of game time before the first wave and 10 seconds after each cleared wave to prepare for the next. **Space** starts the next wave immediately during a build countdown. You can also build, upgrade, sell, and fuse during a wave.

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
| Click the note button in the desktop side panel | Mute or unmute the music. |
| Click Save or Load in the side panel | Save or restore a campaign during the build phase. |
| At the end of the campaign | Enter a name in the score prompt, or choose Cancel to use Player. |

**Keyboard**

| Key | Action |
| --- | --- |
| **1 / 2 / 3** | Build Arrow / Cannon / Ice. With the build menu open, the key uses its selected tile even if the pointer has moved. Otherwise it uses the tile under the pointer. |
| **U** | Upgrade the selected tower. |
| **T** | Cycle the selected Arrow or Cannon tower’s targeting mode. |
| **S** | Sell the selected tower immediately for the displayed refund. |
| **M** | Fuse the selected tower with its eligible neighbour. |
| **Space** | Start the next wave during the build phase. |
| **Esc** | Open the pause menu or resume. In campaign, click Restart to return to preparation for wave 1. The climb pause menu offers Resume only. Esc first closes an open climb map menu. |
| **F** | Toggle between 1× and 2× game speed. |
| **B** | Mute or unmute desktop music. |
| **K** | Save during the campaign build phase. |
| **L** | Load during the campaign build phase. |
| **R** | Press once at any time during a campaign battle to restart from wave 1, or after recording the campaign result to play again. Tower Climb uses R only at camp to reroll the offers. |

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

The ten campaign waves come from [data/waves/level1.txt](data/waves/level1.txt). The first wave sends eight Grunts one second apart. A wave clears when all its groups have finished spawning, every enemy has been killed or escaped, and the base still has lives.

| Event | Gold earned | Score earned |
| --- | ---: | ---: |
| Kill an enemy | Its listed reward | 10 × its gold reward |
| Clear wave `n` | 20 + 5 × n | 100 × n |
| Win the game | — | 50 × remaining lives, in addition to the final wave bonus |

## Tower Climb

Start with 20 lives and choose a door before each floor. All ten floors use the level 1 map. Towers and gold start fresh on each floor. The base allowance is 200 gold on floor 1 and rises by 60 per floor. Starting-gold relics apply before the door curse.

Each floor offers Quiet road and two different cursed doors. Click a card or press its number (1–3). A curse lasts for that floor. Clearing a cursed floor adds two lives to the lives you carry forward.

| Door | Effect on this floor |
| --- | --- |
| Quiet road | Standard floor rules and rewards. |
| Swift foes | Enemies move 25% faster. |
| Thick hides | Enemies have 35% more starting HP. |
| Horde | The generator increases the budget for regular enemies by 40% and rounds each group's count. Boss counts stay fixed. |
| Empty coffers | Start with 30% less gold. |

Waves are generated for each floor. Floors 1–3 have three waves each, floors 4–7 have four, and floors 8–10 have five. The final wave on floor 5 starts with one Boss. The final wave on floor 10 sends two Bosses six seconds apart.

After clearing each of floors 1–9, choose one of three relics with the mouse or number keys. Each chosen relic leaves the pool for the rest of the run.

| Relic | Effect |
| --- | --- |
| Sharpened Arrows | Arrow towers deal 30% more damage, rounded to the nearest integer. |
| Heavy Shells | Cannon towers deal 30% more damage, rounded to the nearest integer. |
| Eagle Eye | All towers gain 0.5 tiles of range. |
| Rapid Fire | Arrow towers take 20% less time between shots. |
| Quick Fuse | Cannon towers take 20% less time between shots. |
| Cold Snap | Ice towers take 30% less time between pulses. |
| Deep Frost | Multiply an affected enemy's slowed speed by 0.8. |
| Big Bang | Add 0.5 tiles to the blast radius of each shell. |
| Bargain | Build costs are 85% of the usual price, rounded down. |
| Engineer | Upgrade costs are 75% of the usual price, rounded down. |
| Salvage | Selling returns 100% of the gold invested in the tower. |
| Bounty | Kills pay 30% extra gold, rounded down, with at least 1 extra gold. |
| Interest | Each wave clear pays an extra 10% of the gold held before the bonus, rounded down and capped at 40 extra gold. |
| War Chest | Add 80 gold to each following floor's starting allowance. |
| Fortify | Gain 6 lives immediately. |

Each battle adds its score to the run total. Clearing a floor also earns 500 points times the floor number. Clearing floor 10 wins the run. Losing the last life ends it. The result screen shows floors cleared, score and relics. Click **Back to title** or press **Enter** to return.

## High scores and saving

After campaign victory or defeat, enter your name for the leaderboard. A blank name or Cancel uses Player. The end screen shows the ten highest scores from `data/scores.txt`, with earlier entries first on ties. Your new entry is highlighted if it ranks in the top ten.

During the campaign build phase, **K** writes the current game to `data/savegame.dat`, replacing the previous save. **L** restores the wave, resources, score, statistics, and towers, then restarts the build countdown. The side panel reports success or a file error.

## Tests

After compiling, run both simulations from the project root with assertions enabled.

```sh
java -ea -cp bin towerdefense.test.HeadlessSimulation
java -ea -cp bin towerdefense.test.RogueSimulation
```

Both run without a window. The campaign suite ends with `ALL TESTS PASSED` and the climb suite ends with `ALL ROGUE TESTS PASSED`.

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
| T19 | A missing music track reports a playback problem and the mute state can still be changed. |
| T20 | Tower, enemy and reward modifiers work individually and in sequence. |
| R1 | Seeded waves repeat. Boss floors and Horde group sizes match the expected counts. |
| R2 | Relics modify combat, prices, income, starting gold and lives. |
| R3 | A seed reproduces door and relic choices. Picking a relic removes it from later draws. |
| R4 | Clearing the first floor carries lives forward and adds the floor bonus to the score. |
| R5 | Losing the first floor ends the run and records the battle score. |
| R6 | Recording ten floor clears marks the run as won. |

## Project layout

Package names below are relative to `src/towerdefense/`.

| Location | Purpose |
| --- | --- |
| `towerdefense` (root package) | `Main` loads the level and art and opens the game window. |
| `audio` | Desktop music playback and mute state. |
| `core` | Rule modifiers, game settings, world, player, wave scheduling, game loop, and event listeners. |
| `effect` | Status effects that change enemy movement. |
| `entity` | Shared game objects, object managers, rendering interface, and sprites. |
| `entity.enemy` | Enemy types, movement, and construction. |
| `entity.fx` | Visual effects such as particles, damage numbers, and explosions. |
| `entity.projectile` | Arrow and shell flight and impact. |
| `entity.tower` | Towers, attacks, levels, and targeting strategies. |
| `exception` | Configuration errors and rejected player actions. |
| `io` | Map and wave file loaders. |
| `map` | Terrain, map drawing, and route geometry. |
| `rogue` | Tower Climb run state, doors, curses, relics and generated waves. |
| `test` | Campaign and Tower Climb simulations. |
| `ui` | Swing window, map controls, menus, and side panel. |
| `data/` | Map and wave definitions. |
| `assets/` | Sprites, level paintings, screen art, music and credits. |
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

**Background.** The optional painting at `assets/backgrounds/<map name>.png` covers the whole map. For `level1.txt` the game looks for `assets/backgrounds/level1.png`. When the painting is absent, the game draws terrain tiles from the map file. The optional foreground at `assets/backgrounds/level1_front.png` is drawn over towers and enemies. The text map defines the route and buildable spaces in either case.

## Art and credits

The pixel-art sprites and painted background were generated with an AI image model. The fallback terrain tiles come from Kenney’s CC0 *Tower Defense (top-down)* pack. [Art and music credits](assets/CREDITS.txt)
