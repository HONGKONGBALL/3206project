# Differences from PRD.md and HANDOFF.md

HANDOFF section 8 asks for differences from the original design and the reason for each decision. The final table follows the acceptance criteria in PRD §5.

## Decided by the project owner after play-testing

| Decision | Documents affected | Reason |
|---|---|---|
| The project owner removed the campaign mode, including the level1 map, its ten waves, Arrow/Cannon/Ice towers, save/load and the high scores in `data/scores.txt`. Tower Climb is the playable game. | PRD §§3–5, HANDOFF §§3, 6–7 | The campaign’s style clashed with Tower Climb. |
| The game draws painted maps, animated enemies and tower sprites. Kenney’s CC0 tiles supply fallback terrain. | PRD §§1, 3.3, HANDOFF R10 | The owner wanted readable scenery, movement and hit feedback. |
| Players click a tile to build or inspect a tower. The tile menu shows costs, range, upgrades, mastery, targeting, sale and eligible fusion partners. | PRD §§3.4, 3.7 | The owner wanted to compare ranges and act on the selected tile. |
| The first wave waits for a call. Later waves start after ten seconds or on request. On maps with distinct entrances, the early ordinary waves introduce one entrance at a time. | PRD §3.1 | Players wanted time to prepare and to learn which entrances they needed to cover. |
| The battle pause menu resumes the current floor. R rerolls offers at camp. | PRD §3.7, FR-07 | A floor retry would let players discard losses from a run with carried lives. |
| Desktop music follows the current screen or battle. B and the note button toggle mute. The browser has a Music button below the game. | PRD §§1, 3.7, HANDOFF R10 | The owner requested background music. The browser page supplies its own audio playback. |

## Decided while implementing Tower Climb

| Decision | Documents affected | Reason |
|---|---|---|
| The title opens difficulty selection. Each door leads to a floor with a map, an omen and generated waves. Floors 1–9 lead to spoils and camp. | PRD §§3.1, 3.5–3.6 | Door choices, relics and spending decisions link battles into a ten-floor run. |
| Different adjacent tower types can fuse under a recipe. Level-3 base towers can specialize through mastery. | PRD §3.4 | Recipes and masteries give the player additional choices for an established defense. |
| InvalidActionException reports unavailable tower actions. Combat listeners receive hit and blast events as well as kill, escape and wave events. | HANDOFF §§3, 6 | The menu can explain a refused action and the renderer can react to combat events. |
| GameLoop takes the world lock in a separate fixed-step method. Named constants remain accessible in GameConfig. | HANDOFF R3, R6, §6 | The short lock scope works under CheerpJ, and simulation and UI code share the same timing constants. |

## Functional requirements in PRD §5

| Requirement | Tower Climb coverage |
|---|---|
| FR-01 · Text map and drawing | Partial. MapLoader.loadClimb reads the grid and explicit lanes for the chosen door. GameMap draws the map. Malformed routes report the file and line in a map-loading dialog. The specified level1 fixture and exit behavior are no longer implemented. |
| FR-02 · Ten waves from a wave file | No longer met as specified. WaveGenerator generates each floor’s schedule from the floor, act, omen and seeded draws. There is no ten-wave input file to validate. |
| FR-03 · Four enemies, routing and leaks | Partial. WaveManager schedules climb forms on their assigned lanes. Ordinary escapes cost lives, and any boss reaching the gate ends the run. The four original enemies and the Grunt’s 22-second crossing are no longer implemented. |
| FR-04 · Arrow placement and preview | Partial. The tile menu previews Ballista range and price. Placement checks terrain, occupancy and funds. The specified Arrow tower is no longer available. |
| FR-05 · Automatic combat and kill gold | Covered with climb bounties. Towers fire automatically, projectiles and health bars show combat, and deaths pay the form’s reward. Summoned Wraiths have zero bounty. |
| FR-06 · Call, clear and pay a wave | Partial. Space calls a wave. WaveSession detects clearance and pays a base of 25 + 5 × wave before modifiers. The PRD specifies 20 + 5 × wave. |
| FR-07 · Win, lose and restart | Partial. Defeating the summit Warden wins. Losing all lives or letting any boss reach the gate ends the run. The result returns to title for a fresh run. Same-map restart and the wave-2 defeat fixture are no longer implemented. |
| FR-08 · Battle HUD | Partial. The 100 ms HUD timer refreshes gold, lives, shards, floor and wave progress. The panel shows phase and messages. Each floor has its own wave total. The run score appears on the result screen. |
| FR-09 · Pause and resume | Covered. With battle focus, Esc freezes simulation and Esc resumes it. With a tile menu open, the first Esc closes the menu. |
| FR-10 · Cannon, Ice, armour and boss immunity | Partial. Bombard deals area damage, Chill Beacon slows and Raider has armour. Boss control uses climb-specific durations and resistances. The PRD tower and enemy matchups are no longer implemented. |
| FR-11 · Select, upgrade to level 3 and sell | Partial. Select a placed tower to upgrade or sell. Climb prices and stats apply. Refunds depend on investment, purchase timing and relics. |
| FR-12 · Per-tower targeting | Covered for towers that select targets. T cycles First, Last, Strongest and Nearest. Area auras apply to enemies in range. |
| FR-13 · Double speed | Covered. F switches between 1× and 2×. GameLoop scales elapsed time and advances combat in the same fixed steps at either speed. |
| FR-14 · Persistent top ten | Partial. ClimbHighScoreStore writes qualifying results to `data/climb-scores.txt`. The result screen shows the top ten by score, then floors cleared, then entry order. The PRD specifies `data/scores.txt`. |
| FR-15 · Save/load in BUILD | No longer met. Tower Climb does not save or restore an in-progress battle. |
| FR-16 · Visible combat effects | Partial. Explosions flash and kills show floating gold. Chill Beacon slows enemies in its radius. The specified Ice pulse ring is no longer implemented. |

## 2026-12-04 · Boss at the gate and roads into the castle

- **Any boss reaching the gate now ends the run** (user request after play-testing: a boss walking into the castle while the game went on was not believable). Before, only the Spire Warden did; the Act bosses (Elder Treant, Frost Giant, Magma Colossus) cost 5/6/8 lives. Now every boss empties the lives and Second Wind cannot rescue the run. Code: `GateCrossings.endsRun`. Tests C63 and C65 now expect defeat with zero lives.
- **Roads end inside the castle gate** (user request with a sketch): on six maps the road ran past the castle gate to the map edge. The painted castles were moved so each gate sits on a cell centre, the road now turns into the gate, and the old continuation is closed off with scenery (rocks, trees, rubble). The base cell `B` moved into the castle: Mill Stream (18,8), Old Crossroads (18,4), Frozen Lake (5,6), Twin Passes (18,4), Lava Switchback (18,6), Caldera Fork (18,7). Route lengths are unchanged except Frozen Lake (72 → 74 steps). Spire Gate already ended in its gate. The entrance tiles of Caldera Fork, Lava Switchback and Twin Passes were also repainted so the road leaves the cave mouth instead of running past it.
