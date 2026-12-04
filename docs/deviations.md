# Differences from PRD.md and HANDOFF.md

HANDOFF section 8 asks for differences from the original design and the reason for each decision. The final table follows the acceptance criteria in PRD §5.

## Decided by the project owner after play-testing

| Decision | Documents affected | Reason |
|---|---|---|
| The project owner removed the campaign mode, including the level1 map, its ten waves, Arrow/Cannon/Ice towers, save/load and the high scores in `data/scores.txt`. Tower Climb is the playable game. | PRD §§3–5, HANDOFF §§3, 6–7 | The campaign’s style clashed with Tower Climb. |
| The game draws painted maps, animated enemies and tower sprites. Kenney’s CC0 tiles supply fallback terrain. | PRD §§1, 3.3, HANDOFF R10 | The owner wanted readable scenery, movement and hit feedback. |
| Players click a tile to build or inspect a tower. The tile menu shows costs, range, upgrades, mastery, targeting, sale and eligible fusion partners. | PRD §§3.4, 3.7 | The owner wanted to compare ranges and act on the selected tile. |
| The first wave waits for a call, and so does the summit's wave 4 after the wall falls. Later waves start after ten seconds or on request. On maps with distinct entrances, the early ordinary waves introduce one entrance at a time. | PRD §3.1 | Players wanted time to prepare and to learn which entrances they needed to cover. The citadel starts with an empty, refunded board, so it needs the same untimed build window as a floor opening. |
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

## 2026-12-04 · Summit redesign: outer city, breached wall, inner citadel

- The user requested “castle on top so the whole citadel can be drawn, enemies from left, right and bottom (surrounded)”. The user then asked for a bigger map with more scenery. At 30 × 18 and ⅔ scale (0.667), the west, east and south approaches surround an outer siege field and an inner courtyard centred on the execution-circle dais.
- **Bigger, two-phase summit** (user request: the old summit was "monotonous" with a "weird" castle ending; the user chose a 25 × 15 grid and a mid-level map change, then the breach/trap/envoy encounter). Both summit phases occupy the same 800 × 480 battlefield; all other maps stay 20 × 12. Map files accept `size:`, `phase:` and `trap:` lines (§2.1, §2.4).
- **Encounter** (§2.4): the Warden is sealed and breaks the outer wall in wave 3; towers are refunded in full at the switch; the inner citadel has three player-triggered traps; in wave 6 seven envoys seal the Warden and the execution circle kills it at 10 % HP. This replaces the summit description in PRD §3 and the old double-causeway Spire Gate.
- **Fixtures moved**: summit checks that named cells of the old map (Tesla (17,4), Railguns (8,4)/(10,4), Warden checkpoints (6,1)/(6,10), the (8,4) mastery ranking, the two-lane targeting actors and others) now use equivalent cells on the new map; each move is listed in the check that owns it. The standalone Knight/Calm summit replay wins with 20 lives using four trap triggers.
- **Art**: both summit paintings are new (Gemini from a colour-block layout, then hand repairs); cells covered by painted scenery are marked `X`.
- **Envoy sprites**: the escort first reused the Raider sprite with an orange tint. Each of the seven envoys now has its own look in the Warden's gold-and-navy livery, each carrying a violet seal crystal: Herald (crystal staff), Standard-Bearer, Lantern Monk, Bulwark (tower shield), Bell Priestess, Gaoler (giant key), Winged Halberdier (OpenAI image generation with the Warden as style reference; 8-frame PixelLab walk loops). They spawn 1.6 s apart instead of 1 s so they no longer stack into one blob; the full summit check still wins at this spacing.


## 2026-12-04 · Wall-breach sequence on the summit

- **The outer gate starts shut** (user request: a half-open gate gave the Warden nothing to cleave). The gate in `assets/backgrounds/spire_gate.png` now shows a fully lowered portcullis over closed doors, painted by program (`close_gate.py` in the tools folder, the earlier painting is kept there).
- **The Warden shatters every tower near the gate** (user request). On the first step that ends with the sealed Warden within 2 route tiles of the gate (`SpireWarden.SHATTER_TILES`), every tower is refunded in full through the ordinary sale path and removed, with a burst at each tower; the UI adds bolts from the Warden, flying wreckage, a shock ring and a shake. The refund the spec placed at the wall fall therefore happens earlier; building is still allowed and is refunded again when the wall falls. Code: `WaveSession.shatterTowers`.
- **The wall fall ends wave 3 at once** (user request: “随着城墙被劈开，场景切换到内城”). When the Warden reaches the gate (`GateCrossings` reports `onWallBroken`), the remaining spawns are cancelled and enemies still on the board are buried with no bounty, kill score, Tithe or lost lives (`WorldCombat.collapseBoard`); the wave clears and the map switches on the same step. Before, wave 3 waited for its regulars.
- **Cut-in** (user request, in-game animation chosen over a generated video): `ui.WallBreach` captures the outer painting at the wall fall and plays 4.7 s while `GameLoop.holdFor` holds simulation steps (wall-clock time not caught up, so no tick, score or replay changes): the Warden raises its axe before the gate, the screen cuts to black with its glowing silhouette, a close-up shows the axe cleaving the shut gate (flash, shake, cracks, rubble), and a white flash clears over the inner citadel. The Warden sprite is split into body and axe in code so the axe turns about the gripping hand.

## 2026-12-04 · Untimed citadel opening and centred pause controls

- **The summit's second phase opens untimed** (user request after play-testing: “你最后一关的二阶段要给我留时间建造防御塔啊，开头也应该是无限时间啊” — the final floor's second phase must leave time to build towers, and its opening should be unlimited like any floor's). When the wall falls, every tower is refunded and the board switches to the inner citadel; before, wave 4 then started automatically after the usual 10 s countdown, which was not enough to rebuild a whole defence on a new map. Now wave 4 waits for the player's call exactly like wave 1 of a floor: the HUD shows “Press Space to start” and nothing moves until Space or the Call button. As at a floor opening there is no countdown to beat, so this call pays no early-call gold (the ordinary-payout ceiling drops from 525 to 510 gold, 975 with Early Bird). Code: `WaveSession.awaitingCall`. The simulated players call wave 4 at once (`climb.sim.Trial`); fixtures C64 (`FloorBoundaryChecks`) and the payout arithmetic in `PurchaseOrderChecks` expect the missing wave-4 bonus.
- **Pause overlay** (user request with a screenshot: “这resume 这里也应该放中间，ui 做好点”). The Resume button sat left of centre because it kept the left half of a two-button row from when the overlay also had Restart. The overlay now shows a gold pixel-font PAUSED title and one Resume (Esc) plaque in the title screen's style, both on the board's vertical centre line at every map scale (including the ⅔-scale summit). The plaque lights up under the mouse with a hand cursor, and its click area is the drawn plaque. The plaque painting moved from `TitlePanel` to the shared `PixelPlaque`; the pixel font gained `(` and `)`.

## 2026-12-05 · Submission ten times smaller

- **Size** (user request: “最终提交的 zip 里面的文件要压缩十倍占用存储”). The tracked tree shrank from 193.3 MB to 18.7 MB, and its zip (`git archive -9`) from 180.5 MB to 17.5 MB, about 10.3 times smaller.
- **Music in the game's own codec.** The six loops are stored as `assets/music/*.tda`: 3.9 MB instead of 19.1 MB of 16-bit WAV. Java's sound API only reads PCM formats, so the game decodes them itself (`audio.MusicDecoder`, JDK only, about 35–100 ms per track) and `audio.MusicEncoder` packs a WAV. Each frame uses an orthonormal MDCT with a 128-sample hop and a sine window. Step sizes per band target about 18 dB signal-to-noise, with simple masking from neighbouring bands, and an adaptive binary range coder codes the values. The loop seam is coded as an ordinary frame boundary, so loops stay seamless. **The codec is lossy.** Measured against the WAVs: overall SNR 17.5–18.0 dB, level −0.25 dB, and 96–98 % of the energy above 6 kHz kept. Noise before sharp note attacks is a median 29–30 dB below the attack, and 9.5 dB below at worst, within about 12 ms. The three-model listening panel could not run because the Gemini quota is exhausted until about 9 December. The original WAVs remain in the repository history (commit `235ae18`). The browser build decodes the tracks back to WAV for the page.
- **PNG files recompressed losslessly.** 141 images in `assets/` and `docs/` were re-filtered and re-deflated with zopfli, with the colour type, bit depth and interlacing unchanged. They went from 15.4 MB to 13.1 MB, and every decoded pixel is identical.
- **Balance evidence moved out of the tree.** The 156 MB of run ledgers, served bundles, logs and reproduction scripts under `balance/` stay unchanged at commit `235ae18`. The links in `docs/climb-balance-report.md`, `docs/climb-design.md` and `docs/handback.md` open them there. The two stat-manifest folders that `climb.sim.BuildIdentity` reads stay in the tree.
- **The browser build** no longer keeps loose copies of the art and maps next to the page as a fallback. The game reads them from `files.zip` only.
