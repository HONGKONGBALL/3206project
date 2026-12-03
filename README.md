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
> Windows 用户请用下方 **Build and run** 中的 cmd 命令。标题画面点击 **Start Game** 或按 Enter 开始游戏。选择难度和门后，点击草地建塔，按空格开波。Esc 暂停，F 切换速度。

Defend the base across ten floors in Tower Climb. Choose doors, build towers, and spend shards at camp between floors.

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

Start the game from the project root each time. It reads `data/` and `assets/` relative to the current directory. The error dialog identifies a map or image that could not be loaded. If it reports a missing file, check the working directory and the file named in the message.

## Play in the browser (CheerpJ)

Run `sh build-web.sh` from the project root. It builds `web/game.jar` and copies the game data and assets alongside `web/index.html`.

Serve the `web/` folder over HTTP with a server that supports Range requests, then open the served page. Opening the HTML file directly from disk will not start the game. CheerpJ downloads the Java runtime on first launch. Climb scores are kept in the browser’s storage for the site.

The **Music** button below the game starts or pauses the browser’s audio loop. Music starts off.

## How to play

Click **Developers** on the title screen to see the team.

Click **Start Game** or press **Enter**. Choose a difficulty, then a door. To replay a seed, launch with `java -cp bin towerdefense.Main --climb-seed 37`.

Click grass and choose an unlocked blueprint to build. Select an existing tower to upgrade, change targeting, sell, or inspect a fusion recipe. Arrow keys move the cursor and **Enter** selects. **Space** calls the first wave and can call later waves early for bonus gold. **Esc** closes a map menu or pauses the battle. **F** changes speed, **I** opens the run inventory, and **B** toggles desktop music.

Between floors, collect spoils and spend shards at camp. At the result screen, enter a name for a qualifying score. Desktop rankings are stored in `data/climb-scores.txt`.

## Tests

After compiling, run the climb checks from the project root.

```sh
java -ea -cp bin towerdefense.test.ClimbSimulation
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbUiChecks
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney
```

## Project layout

Package names below are relative to `src/towerdefense/`.

| Location | Purpose |
| --- | --- |
| `towerdefense` (root package) | `Main` loads the sprites and opens the game window. |
| `audio` | Desktop music playback and mute state. |
| `core` | Rule modifiers, game settings, world, player, wave scheduling, game loop, and event listeners. |
| `effect` | Status effects that change enemy movement. |
| `entity` | Shared game objects, object managers, rendering interface, and sprites. |
| `entity.enemy` | Enemy types, movement, and construction. |
| `entity.fx` | Visual effects such as particles, damage numbers, and explosions. |
| `entity.projectile` | Projectile flight and impact. |
| `entity.tower` | Towers, attacks, levels, and targeting strategies. |
| `exception` | Configuration errors and rejected player actions. |
| `io` | Climb map loading and run rankings. |
| `map` | Terrain, map drawing, and route geometry. |
| `climb` | Tower Climb run state, doors, curses, relics and generated waves. |
| `test` | Climb simulations and regression checks. |
| `ui` | Swing window, map controls, menus, and side panel. |
| `data/` | Climb maps and local run rankings. |
| `assets/` | Sprites, level paintings, screen art, music and credits. |
| `docs/` | Design notes and balance reports. |

## Changing a map

Each map in `data/maps/climb/` contains a 12 × 20 grid followed by its `route:` declarations. Each lane starts at an `S` and ends at the base `B`. Its waypoints follow the road in horizontal or vertical segments. The matching painting lives in `assets/backgrounds/`.

## Art and credits

The pixel-art sprites and painted background were generated with an AI image model. The fallback terrain tiles come from Kenney’s CC0 *Tower Defense (top-down)* pack. [Art and music credits](assets/CREDITS.txt)
