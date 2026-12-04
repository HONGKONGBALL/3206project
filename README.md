# EE3206 Tower Defense

EE3206 Tower Defense is a university course project. It is a tower-defense game written in Java with Swing. It uses only the JDK standard library and needs Java 21 or later.

The only game mode is Tower Climb. It is a ten-floor run of 45 waves across three acts and a summit. Between floors the player picks doors, collects spoils, and spends shards at camp.

## Quick start

On macOS or Linux, run these commands from the project root. The project root is the folder that contains `src/`, `data/` and `assets/`.

```sh
javac -d bin $(find src -name "*.java")
java -cp bin towerdefense.Main
```

Windows users: see [Build and run](#build-and-run).

On the title screen, click **Start Game** or press **Enter**.

## Requirements

A JDK, version 21 or later, is the only requirement. Check your version with `java -version`.

## Build and run

**macOS / Linux**

```sh
javac -d bin $(find src -name "*.java")
java -cp bin towerdefense.Main
```

**Windows Command Prompt (cmd)**

Use a project path without spaces for this block. The `dir` command writes unquoted full paths to the source list.

```bat
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin towerdefense.Main
```

Notes:

- Start the game from the project root. It reads `data/` and `assets/` relative to the current directory.
- Alternatively, pass the folder that holds `data/` and `assets/` as the first argument: `java -cp bin towerdefense.Main <resource-folder>`.
- If a map or image cannot be loaded, an error dialog names the file. Check the working directory and that file.
- To replay a seed: `java -cp bin towerdefense.Main --climb-seed 37`.

## Play in the browser

The browser build uses CheerpJ.

1. Run `sh build-web.sh` from the project root. It builds `web/game.jar` and copies the game data and assets next to `web/index.html`.
2. Serve the `web/` folder over HTTP with a server that supports Range requests.
3. Open the page.

Opening the HTML file from disk does not start the game. CheerpJ downloads the Java runtime on first launch.

In the browser, scores are kept in the browser's storage for the site. Music is switched with the **Music** button below the game. Music starts off. The in-game **B** key and note button have no effect there.

## How to play

### Run structure

| Floors | Act | Boss |
| --- | --- | --- |
| 1–3 | I Greenwood | Elder Treant, last wave of floor 3 |
| 4–6 | II Frostpass | Frost Giant, last wave of floor 6 |
| 7–9 | III Cinderlands | Magma Colossus, last wave of floor 9 |
| 10 | Summit: Spire Gate | Spire Warden, last wave of floor 10 |

The run follows this loop: Difficulty → Doors → Battle → Spoils → Camp → Doors → …

Floor 10 has no spoils or camp. The run then goes straight to the result screen.

### Difficulty

| Difficulty | Starting lives | Modifiers |
| --- | --- | --- |
| Squire | 25 | Enemy HP and shields ×0.88, score ×0.8 |
| Knight | 20 | Enemy HP and shields ×1.0, score ×1.0 |
| Warlord | 15 | Enemy HP and shields ×1.25, shard gain ×1.25, score ×1.3 |

### Winning and losing

- Enemies that reach the gate cost lives. Reaching zero lives ends the run.
- Any boss that reaches the gate ends the run at once. All remaining lives are lost, and the Second Wind relic cannot save it.
- Killing the Spire Warden on floor 10 wins the run.
- Lives carry over between floors. They are restored only by Mend (bought at camp, +4 lives) and by relics.
- Towers and gold do not carry over. Relics, blueprints and shards do.
- Before wave 1 of a floor there is unlimited preparation time. Calling a later wave early earns bonus gold.

### Towers

- There are six base towers. A run starts with Ballista, Tesla Coil and Chill Beacon.
- Bombard, Venom Spire and War Banner are unlocked by blueprints.
- Towers level up. Each base tower can then be mastered in one of two directions. For example, Ballista masters to Siege Bolt or Repeater. Chill Beacon masters to Deep Freeze or Brittle.
- Each tower has a targeting mode that can be changed.
- Five pairs of base towers can be fused into a fusion tower. The tower menu shows a tower's fusion partners.

| Fusion tower | Made from |
| --- | --- |
| Railgun | Ballista + Tesla Coil |
| Siege Engine | Ballista + Bombard |
| Arc Blight | Tesla Coil + Venom Spire |
| Cryo Mortar | Chill Beacon + Bombard |
| Frostbite Spire | Chill Beacon + Venom Spire |

### Between floors

- Each door leads to a different destination with its own battle rules.
- Spoils give rewards after each cleared floor.
- At camp, shards buy things such as Mend.
- There are 24 relics. Press **I** in battle to see the run inventory.

## Controls

| Input | Action |
| --- | --- |
| Click on grass | Open the build menu. It shows each tower's range. |
| Click on a tower | Open the tower menu |
| Arrow keys | Move the map cursor |
| Enter | Select |
| 1–6 | Choose a blueprint in the build menu |
| U | Upgrade (tower menu) |
| T | Change targeting (tower menu) |
| S | Sell (tower menu) |
| M | Fuse (tower menu) |
| Q / E | Pick the first / second mastery (tower menu) |
| Space | Call the first wave. Call later waves early for bonus gold. |
| Esc | Close a map menu, or pause the battle |
| F | Change game speed |
| I | Run inventory |
| B | Toggle music (desktop only) |

On the title screen, the **Start Game** button or **Enter** starts the game. The **Developers** button shows the team.

## Scores

On the result screen, a qualifying run can enter a name. Desktop rankings are stored in `data/climb-scores.txt`.

## Tests

After compiling, run these commands from the project root:

```sh
java -ea -cp bin towerdefense.test.ClimbSimulation
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbUiChecks
java -ea -Djava.awt.headless=true -cp bin towerdefense.test.ClimbJourney
```

Report screenshots (32 images) can be rendered off-screen with:

```sh
java -Djava.awt.headless=true -cp bin towerdefense.test.ClimbShots <output-dir>
```

## Project layout

Package names are relative to `src/towerdefense/`.

| Path | Contents |
| --- | --- |
| (root package) | `Main` loads the sprites and opens the game window. |
| `audio` | Desktop music playback and mute state. |
| `climb` | Climb configuration and wave generation. |
| `climb.enemy` | The climb's enemy forms and bosses. |
| `climb.run` | Run state, difficulty, doors, omens, spoils, camp, relics and launch options. |
| `climb.tower` | Climb towers, weapons, masteries and fusion recipes. |
| `climb.sim` | Balance simulations and reference players used by the balance report. |
| `core` | Rule modifiers, game settings, world, player, wave scheduling, game loop and event listeners. |
| `effect` | Status effects that change enemy movement. |
| `entity` | Shared game objects, object managers, rendering interface and sprites. |
| `entity.enemy` | Enemy movement and construction. |
| `entity.fx` | Visual effects: particles, damage numbers and explosions. |
| `entity.projectile` | Projectile flight and impact. |
| `entity.tower` | Tower types, levels and targeting strategies. |
| `exception` | Configuration errors and rejected player actions. |
| `io` | Climb map loading and run rankings. |
| `map` | Terrain, map drawing and route geometry. |
| `test` | Climb simulations, regression checks and the screenshot tool. |
| `ui` | Swing window, title screen, choice screens, map controls, menus and side panel. |
| `data/` | Climb maps (`data/maps/climb/`) and local run rankings. |
| `assets/` | Sprites, map paintings, screen art, music and credits. |
| `docs/` | `climb-design.md` (design specification), `climb-balance-report.md`, `class-diagram.md`, `oop-mapping.md`, `deviations.md`, `demo-script.md`, `handback.md`, `screenshots/`. |
| `web/` and `build-web.sh` | The browser build. |

## Changing a map

Each file in `data/maps/climb/` holds a character grid followed by its `route:` declarations.

- Every map uses 20 columns × 12 rows.
- Each lane starts at an `S` and ends at the base `B` inside the castle gate.
- Waypoints follow the road in horizontal or vertical segments.
- The map's painting is `assets/backgrounds/<map name>.png`. For example, `mill_stream.txt` uses `backgrounds/mill_stream.png`.

The seven maps are `caldera_fork`, `frozen_lake`, `lava_switchback`, `mill_stream`, `old_crossroads`, `spire_gate` and `twin_passes`.

## Art, music and credits

The pixel-art sprites, map paintings and screen art were generated with AI image tools. The fallback terrain tiles come from Kenney's CC0 *Tower Defense (top-down)* pack.

Full sources for art and music: [assets/CREDITS.txt](assets/CREDITS.txt).
