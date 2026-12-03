# Differences from PRD.md and HANDOFF.md

HANDOFF section 8 asks for a list of every place where the implementation differs from the two documents, with the reason. The tables below record those differences.

## Decided by the project owner after play-testing

| # | What differs | Documents affected | Why |
|---|---|---|---|
| 1 | The game draws sprites and a painted level background instead of shapes only. Sprites are AI-generated pixel art; Kenney's CC0 tiles remain as the fallback terrain for maps without a painting. Enemy looks no longer match the "Look" column. | PRD 1 ("no image assets"), PRD 3.3, HANDOFF R10 | The shapes-only map looked cheap. Sources are recorded in `assets/CREDITS.txt`. |
| 2 | Building starts by clicking a tile, then choosing the tower from a menu on the map. Number keys build on the menu's tile or on the tile under the pointer. | PRD 3.7 (choose a type, then place) | Asked for directly; the menu also shows each tower's range before buying. |
| 3 | Upgrade, targeting, sell and fuse are chosen from a menu on the selected tower. Options that cannot be used are shown locked with a reason. The side panel shows the selected tower's values but has no buttons for these actions. | PRD 3.7 | Asked for directly. |
| 4 | Esc pauses and resumes. P does nothing. Right-click, not Esc, closes a menu. | PRD 3.7 | Asked for directly. |
| 5 | The next wave starts by itself: 20 s after the game starts and 10 s after each cleared wave. Space starts it at once. The countdown is opt-in in `World` and enabled by `Main`, so the headless tests still start waves themselves. | PRD 3.1 | Asked for directly. |
| 6 | Feedback effects: screen shake, red flash, damage numbers, hit flash, slow tint, particles, explosion, muzzle flash, death pop, build pop, turret tracking and recoil, smooth enemy turning. They are visual only. | PRD 1 and FR-16 (which lists three effects for M5) | Hits did not feel like hits. An Arrow-only reference game gives the same gold, lives, score and kills with and without them. |
| 7 | New rule: a cannon shell pushes every enemy in its blast back along the path by 0.10 / 0.15 / 0.20 tiles (levels 1 to 3). A Tank takes half, a Boss none. | PRD 3.3, 3.4 | Asked for ("a shockwave that pushes enemies back"). The distances were chosen by measurement: the Appendix A build ends with 13 lives without knockback, 20 with 0.30 / 0.40 / 0.50, and 17 with the values used, close to the PRD's design target of 16. |
| 8 | New rule: fusion. Two orthogonally adjacent level-3 towers of the same type merge into one Elite tower (level 4, not reachable by upgrading): Arrow 45 damage / range 4.0, Cannon 170 damage / range 3.5 / knockback 0.30, Ice slow factor 0.35 / range 3.0. The partner's tile is freed and both investments count for the sell value. | PRD 3.4 (three levels) | Asked for directly. |
| 9 | NFR-5's "about 300 lines per class" is treated as a soft guideline. `World` (about 400 lines), `GamePanel` (about 340) and `HeadlessSimulation` (about 530) exceed it. Methods stay under about 40 lines. | PRD NFR-5 | The owner questioned the figure; classes are split when they hold unrelated jobs, not to meet a number. |
| 32 | On Old Crossroads, Spire Gate and Twin Passes, all n routes start at separate entrances. Ordinary enemies use lane index wave − 1 for the first n waves, then rotate by enemy and group index. Caldera Fork’s routes share one entrance and rotate in every wave. Bosses use lane 0. In campaign and on every climb floor, the first wave waits indefinitely for the player. The first climb call pays zero gold. Later waves retain their 10 s countdown. | PRD 3.1, item 5 above, Tower Climb §§2.1, 5 | After play-testing Twin Passes, the owner asked for one opening entrance at a time and time to prepare before calling. With unlimited preparation every first call would qualify for 30 gold. Removing that flat payment per floor preserves the balance bots’ opening economy because they previously waited for automatic start. Rerunning the §11 difficulty ladder on seeds 0–199 with no number changes kept every target: naive Knight 2/200 wins, median floor 4; competent Squire 155/200 (was 175), Knight 121/200 (was 128), Warlord 47/200 (was 59). Single-lane openings concentrate each early wave on one entrance, so competent runs got slightly harder; Squire is now 5 wins above its 75 % floor. |

## Decided by the lead while implementing

| # | What differs | Documents affected | Why |
|---|---|---|---|
| 10 | A wave is not counted as cleared in the frame in which the last life is lost. | HANDOFF 6 (update order: clear check before game-over check) | Test T4 requires GAME_OVER in wave 2 with gold 175 and score 100. With the literal order, the last Grunt of wave 2 would both empty the field and take the last life, and the wave-2 bonus would be paid (gold 205, score 300). |
| 11 | The number of waves is read from the wave file (10 for level 1) instead of being a constant. | PRD 3.1, 3.5 | "Changing the file changes the level" (PRD 3.2) should also hold for waves. |
| 12 | A Grunt reaches the base after 22.017 s (1321 steps), not exactly 22.0 s. | HANDOFF test T3 | Floating-point accumulation of `speed * dt`; inside T3's tolerance of 0.1 s. |
| 13 | A fourth checked exception, `InvalidActionException`, for tower actions that are not available (max level, no fusion partner, wrong game state). | PRD 5.4 (three exceptions) | Upgrade and fusion refusals are not placement errors. |
| 14 | `GameListener` has a fifth method, `onBlast`. `Enemy.takeDamage` returns the HP actually removed. | PRD 5.1 | The screen shake on an explosion needs an event; damage numbers need the value after armour. |
| 15 | Classes that are not in HANDOFF section 3: `Sprite`, `EnemyType` holding constructor references, the `entity.fx` package (`VisualEffect`, `Burst`, `FloatingText`, `Particles`, `SpriteEffect`), and in the UI `MapMenu`, `BuildMenu`, `TowerMenu`, `ScreenFeedback`. | HANDOFF 3 and 9 | Needed by items 1 to 8. The hierarchy and the three interfaces of PRD 5.1 are kept. |
| 16 | Three tests beyond the HANDOFF list: T14 (automatic wave start), T15 (knockback), T16 (fusion). | HANDOFF 7 | They cover the rules added in items 5, 7 and 8. |
| 17 | `public static final` constants in `GameConfig` and enum constants are not private. | HANDOFF R3 ("every field is private") | R3's stated purpose is no public mutable state; R6 requires named constants in `GameConfig`. Per-level tables are private arrays behind accessor methods. |

## Added with M5 and the browser build

| # | What differs | Documents affected | Why |
|---|---|---|---|
| 18 | A saved game also stores each tower's remaining attack cooldown, its invested gold and the kill / escape counters. | HANDOFF 6 "Save" (lists wave, gold, lives, score and each tower's type, position, level, targeting) | "A saved game loads back exactly" (HANDOFF 5) needs them: without the cooldown the first shot after loading comes at a different time, and Elite towers need the invested gold for their sell value. |
| 19 | Projectiles still in flight are removed when a wave starts. | PRD 3.4 | Test T17 found a shell left over from the previous wave that hit the next wave in the uninterrupted game but not in the restored one. The Appendix A result is unchanged. |
| 20 | Save and Load have keys K and L and side-panel buttons; the end screen asks for a name with a dialog. | PRD 3.7 (lists no control for FR-14 / FR-15) | The PRD requires the features but names no control for them. |
| 21 | `Main` takes an optional folder argument, and the project has `build-web.sh` and `web/index.html`. `GameLoop` takes the world lock in a small method of its own. | HANDOFF 2 ("no build tools"), PRD 1 | The owner asked for a browser version. It runs the same JAR under CheerpJ; the script uses only `javac` and `jar`. CheerpJ raised a NullPointerException when the synchronized block sat inside the long-running loop, so the block moved into its own method. |
| 22 | Extra classes for M5: `ScoreEntry`, `SavedTower`, `ScoreBoard`. Extra tests T17 and T18. | HANDOFF 3, 7 | Small data holders for the two stores and the end-screen table. |

## Added after M5

| # | What differs | Documents affected | Why |
|---|---|---|---|
| 23 | Level 1 has a new painted background and a foreground drawn over towers and enemies. Scenery covers 51 formerly buildable tiles. The map now has 66 `X` tiles. The Appendix A build was run again and won with 17 lives, 402 gold and 20,370 points. | PRD 1, 3.2, HANDOFF R10 and Appendix A | The owner asked for the map repaint. |
| 24 | The side panel has a wood texture and pixel icons for gold, lives, wave and score. During building, it shows the next wave's enemy groups and counts. During a wave, it shows the current groups. | PRD 3.7 and FR-08, HANDOFF R10 | The preview shows what to build for before the wave starts. |
| 25 | Desktop music loops a WAV track through `javax.sound.sampled`. B and the side-panel note button toggle mute. The track's origin is in `assets/CREDITS.txt`. | PRD 1, 3.7, HANDOFF R10 | The owner asked for background music. |
| 26 | The game opens on a title screen with Play and Tower Climb. The first countdown starts when a battle opens. | PRD 3.1, 3.7, HANDOFF 9 | The lead decided to put mode selection before the first battle. |
| 27 | `Modifier` supplies hooks for towers, enemies, prices and rewards. `ModifierSet` applies them in order. The campaign uses the neutral modifier and keeps its original numbers. | PRD 3.3–3.6, HANDOFF 3 | The lead decided to share the battle rules between modes. |
| 28 | Tower Climb adds a second mode with 10 floors and generated waves. Each floor offers a quiet door and two different curses. Lives carry over. Clearing a cursed floor earns two extra lives. After floors 1–9 the player chooses a relic for the run. | PRD 3.1, 3.5, 3.6, HANDOFF 9 | The project owner asked for Tower Climb. |
| 29 | The audio and rogue packages, `TowerFactory`, and separate UI classes handle music, floor rules, screens and battle drawing. T19 and T20 cover music and modifiers. A second test program, `RogueSimulation`, checks climb rules in R1–R6. | HANDOFF 3, 7 | The lead split these jobs into classes and gave the climb its own tests. |
| 30 | A Music button below the browser game plays the WAV through the page's audio element. | PRD 1, 3.7, HANDOFF R10 | The lead added the button because the browser build has no Java sound output. |
| 31 | One press of R or one click on Esc → Restart immediately returns the campaign to preparation for wave 1 on the same map, keeping speed and mute. After the result is recorded, R starts another game. The Tower Climb pause menu offers Resume only, and R is reserved for camp rerolls. Restarting a run or retrying a floor would let players reroll losses and break carried lives and command-log replay. | PRD 3.7 and FR-07 | The owner asked for it after play-testing. |
| 32 | The 13 Tower Climb enemy forms play an 8-frame walk (or flap, ooze, hover) cycle from `assets/enemies/<name>_walk.png`, and the wraith's phase outline follows each frame (`wraith_phase_overlay_walk.png`). The cycle speed follows the enemy's current speed and holds while it is frozen, stunned or knocked back. Health bars stay fixed to the still pose. The frames were generated with PixelLab from the existing sprites; frame 0 is the original sprite. Drawing only: the campaign simulation result is unchanged. Without a strip the still image is used. | PRD 1, HANDOFF R10 | The owner asked for continuous walking animation. |

## Not done yet

- The final report itself, which the group writes (PRD section 8). Its material is in `docs/`: `class-diagram.md`, `oop-mapping.md`, `demo-script.md`, this file and the screenshots.
- The name, student ID and section in every file header are still `TODO`, as HANDOFF requires.
- Every Tower Climb floor uses the level 1 map.
- Tower Climb shows the run score on its result screen. The high-score file stores campaign results only.
