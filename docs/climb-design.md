# Tower Climb — design specification (v2.14)

v2.14 clarifies tower-menu controls, run speed, same-tick combat order and the populations and credits used in the balance checks.

v2.13 restores the implemented Repeater interval, the six release checks and the original human timing test. It retains the door, reroll and lane corrections and records further balance and acceptance proposals in §12.

v2.12 clarified duplicate lanes, the Warden’s final kill, camp controls and manifest identification, and proposed balance and qualification changes.

v2.11 clarified combat order, build keys and reference-player decisions, revised Cartographer and camp rerolls, and proposed additional timing and readability gates.

Tower Climb is a second game mode with its own maps, enemies, towers, upgrade and fusion rules, economy, relics and music. It shares only the engine with the ten-wave campaign (grid, game loop, rendering, on-map menus). The campaign's rules, numbers and tests stay exactly as they are.

Sections 1–11 govern the 5 December release. The selected stat manifest fixes its balance values. Section 12 records proposals for post-release evaluation.

**Fixture labels.** Use **v2.8 baseline** for the archived original fixtures and the frozen reference players, calibration and draw vectors in §11.1. Pin the archived inputs to the original v2.8 stat manifest. In §11.1 the Cartographer, purchase-ranking and command fixtures use the release candidate with the frozen policy and tables. Use **release candidate** (§11.1, candidate manifest and digest) for the worked examples and fixtures in §§1–8, the gates in §9, every test in §11.2 and the arithmetic in §11.3. When a gate calls for a baseline fixture, run a separate candidate copy with the same rule, scenario and pass condition. Derive stat-dependent setup amounts and expected counts, prices, damage, timings and wallets from the candidate manifest before running it. For example, the §8 fusion fixture starts with the exact cost of both level-3 parents plus the fee. Record the fixture label and the stat manifest digest on every ledger. Keep the frozen reference policy and action-value table for candidate runs.

Conventions: coordinates are `(col,row)` from the top-left, 20 × 12 tiles. Distances are between tile centres, in tiles. "Level 3 or mastered" includes mastered towers. HP is kept as a fraction internally and shown rounded up. For nonnegative values, `round(x) = floor(x + 0.5)` (half-up). Wave numbers restart at 1 on each floor.

## 1. Run structure

| Floors | Act | Biome | Waves per floor | Boss |
|---|---|---|---|---|
| 1–3 | I Greenwood | forest, stream, mill | 4, 4, 4 | floor 3, last wave: Elder Treant |
| 4–6 | II Frostpass | snow, frozen lake, pines | 4, 5, 4 | floor 6, last wave: Frost Giant |
| 7–9 | III Cinderlands | basalt, lava, ash | 5, 5, 4 | floor 9, last wave: Magma Colossus |
| 10 | Summit: Spire Gate | dark stone causeway | 6 | last wave: Spire Warden |

A run has 45 waves. Loop: **Difficulty → Doors → Battle → Spoils → Camp → Doors → …** Floor 10 has no spoils or camp: victory or defeat goes straight to the result screen. The camp before floor 10 is the last chance to spend shards.

Target length: a median won Knight run takes 25–35 minutes of real time with the 2× speed key available, with a median of 8–12 minutes per won run spent on the choice screens. The balance report gives measured combat time per floor.

| Difficulty | Starting lives | Enemy HP and shields | Shard gain | Score multiplier |
|---|---|---|---|---|
| Squire | 25 | ×0.88 | ×1.0 | ×0.8 |
| Knight | 20 | ×1.0 | ×1.0 | ×1.0 |
| Warlord | 15 | ×1.25 | ×1.25 | ×1.3 |

Start a fresh run with the chosen difficulty’s starting lives, zero shards, an empty relic inventory, and only Ballista, Tesla Coil and Chill Beacon unlocked. Start at 1× speed with the score and Mend purchase count at zero. The selected speed carries across floors of that run (§8). Each floor opens with an empty board and its §5.1 gold after the chosen omen.

Lives carry over and are restored only by Mend and relics. Towers and gold do not carry over. Relics, blueprints and shards do.

**Winning and losing.** An ordinary wave clears when its scheduled spawn queue is exhausted, no enemy is alive and no birth (split or summon) is pending. Its clear bonus is awarded once. An ordinary floor clears when its last wave clears with at least one life. An earlier boss that escapes costs its listed lives. The floor may still clear, with the boss rewards reserved for a kill. Reaching zero lives ends the run after Second Wind, if available.

At wave clear, remove all in-flight projectiles and ground patches. Between waves on the same floor, keep the towers and their investments. Every surviving tower is ready when the next countdown starts. Deep Freeze keeps its separate pulse clock (§4.1). Boundary fixture: clear a nonfinal wave with a bolt in flight, an active Napalm patch and a Ballista on cooldown. Call the next wave immediately. Its first spawn takes damage only from new attacks and the Ballista can fire on the first combat tick if it has a target.

A living Warden reaching the gate ends the run in defeat, regardless of lives or Second Wind. Killing the Warden immediately wins, including on a tick when another enemy would take the last life. Discard that tick's pending escapes. Before clearing the board and queues, award the §5.6 kill-score credit once for each scheduled Imp still alive or queued. Mark the remaining enemies dead for removal and discard pending births. Keep deaths already queued ahead of the Warden. Settle them in order, paying their ordinary bounties, earned Tithe and kill scores once, then settle the Warden’s own kill. Its bounty and table kill score are zero. Apply any earned Tithe and boss-kill healing once and record the boss kill. Plague and Chain Reaction now have zero living recipients. Cancel the remaining scheduled spawns, snapshot the wallet before the final wave bonus, award the wave and floor once, settle shards (§5.2) and floor healing, then calculate the result. Section 4.3 orders damage before movement.

Queued-death fixture: on Knight/Calm summit wave 6, use Chain Reaction, 190 eligible gold and a ready Tithe-covered Tesla at (17,4) using First. Put three scheduled Imps followed in spawn-ID order by the Warden two tiles from the gate on the shared road, each with 1 HP remaining. The Tesla kills the first Imp. Its 7.5-damage explosion kills the other two before the Warden. Those two deaths are already queued when victory triggers. The three Imps pay 6 bounty gold and 60 kill points in total. All four kills pay 1 Tithe each, so the wallet snapshot is 200. With no further scheduled Imps, the score rises by 660 including the 600 wave-clear points.

## 2. Maps

### 2.1 File contract

A climb map file is a 12-line grid followed by at least one `route:` line, one per lane. Select the loader by game mode.

- Grid characters: `.` buildable, `X` blocked scenery, `#` road, `S` an entrance, `B` the base.
- Each climb map has one `S` per distinct entrance, exactly one `B`, and `#` on every other route tile. Every `S` must start at least one listed route.
- `route: (c,r) (c,r) …` lists corner waypoints from an `S` to the `B`. Every leg is horizontal or vertical. The loader expands each route to tiles and validates it on its own: it starts on an `S`, ends on the `B`, and every tile in between is `#`. Lanes may share tiles. Their complete ordered lists of expanded centres must be distinct. Report a duplicate lane on the later declaration’s file and line. Every `#` must belong to at least one route.
- The campaign loader traces `data/maps/level1.txt` from its grid. Loader fixtures: the campaign file loads as one lane. Give the climb loader Mill Stream with its sole `route:` line removed and require a missing-route error. Add an unused `S` on a free tile in a valid climb map and require an unused-entrance error. Mill Stream alone loads as one 57-step lane. Append its route verbatim on line 14 and require a duplicate-lane error there. Repeat with `(8,1)` inserted between `(0,1)` and `(17,1)` in the appended route. Both declarations still describe the same 58 centres.

Route lines have indices 0…n−1 in file order. Enemy `i` (from 0) of spawn group `g` (from 0) takes index `(i + g) mod n`. A boss takes index 0. A child or summon continues on its parent's lane at its parent's position. Arrows and wave previews label index 0 “Lane 1”, index 1 “Lane 2”, and so on. Loader fixtures: the Treant starts at (0,1) on Mill Stream and at (0,3) on Old Crossroads. Both previews say “Lane 1”.

### 2.2 The seven maps

The grids are in `data/maps/climb/`. The generator `docs/climb-maps-check.py` prints the figures below. *Near* counts buildable centres within 2.0 tiles of a road centre. For *Double*, list the indices of centres within 3.5 on each expanded lane, in travel order. Count a build tile once if two consecutive indices in any such list differ by at least 6 (at least five intervening centres are out of range), or if its range reaches an exclusive centre on each of at least two lanes. An exclusive centre belongs to only one lane. Road centres include entrances and the base. Every map has at least 45 near tiles and at least 10 double tiles.

| Map | Act | Shape | Lane lengths | Buildable | Near | Double | What it asks of the player |
|---|---|---|---|---|---|---|---|
| Mill Stream | I | three-pass snake | 57 | 132 | 131 | 72 | Forgiving. The strips between passes cover two passes at once. Teaches placement. |
| Old Crossroads | I | west and north entrances merge at (10,6) | 29 / 25 | 112 | 86 | 31 | Cover two approaches early; the shared 16 steps after the junction are the kill zone. Build at (11,6), one tile east of the junction. The 2 × 2 shrine occupies columns 11–12 and rows 4–5. Its nearest cell is (11,5). |
| Frozen Lake | II | inward spiral | 72 | 65 | 65 | 50 | The longest road and the fewest tiles. The lake limits building space, but 50 of the 65 sites cover separate passes. Choose which rings to cover. |
| Twin Passes | II | two approaches with a two-step shared finish at (17,5) | 26 / 27 | 89 | 89 | 16 | At range 3.5, 16 sites cover both exclusive approaches. Six are on the river islet (columns 8–10, rows 5–6). The other ten give alternatives along the banks and near the finish. |
| Lava Switchback | III | tight zigzag | 34 | 89 | 78 | 11 | Short. Lava leaves small islands inside the bends; long-range and area towers are worth more than numbers. |
| Caldera Fork | III | fork at (4,5), rejoin at (13,5) | 28 / 30 | 85 | 73 | 22 | On the twelve ridge sites (columns 6–11, rows 5–6), six cover both exclusive branches at 3.5. Sites (7,6) and (10,6) need √13. Only (8,5), (9,5), (8,6) and (9,6) need 4.0. |
| Spire Gate | Summit | two lanes into a double-wide causeway (rows 5–6) | 23 / 24 | 102 | 77 | 44 | The shortest road. Build tiles line both sides of the causeway; there is no time to recover from a leak. |

The ten Twin Passes bank and finish sites are (4,4), (5,4), (6,4), (12,7), (13,7), (14,7), (15,4), (16,3), (16,4) and (16,7). On Caldera Fork, (6,5) is √5 tiles from each exclusive branch.

Routes (waypoints):

- Mill Stream: (0,1) (17,1) (17,5) (2,5) (2,9) (19,9)
- Old Crossroads: A (0,3) (6,3) (6,6) (10,6) (10,9) (16,9) (16,5) (19,5); B (13,0) (13,3) (10,3) (10,6) (10,9) (16,9) (16,5) (19,5)
- Frozen Lake: (0,1) (18,1) (18,10) (2,10) (2,4) (14,4) (14,7) (6,7)
- Twin Passes: top (0,2) (7,2) (7,4) (13,4) (13,2) (17,2) (17,5) (19,5); bottom (0,9) (5,9) (5,7) (11,7) (11,9) (17,9) (17,5) (19,5)
- Lava Switchback: (0,6) (4,6) (4,3) (8,3) (8,8) (12,8) (12,4) (16,4) (16,7) (19,7)
- Caldera Fork: north (0,5) (4,5) (4,2) (13,2) (13,5) (16,5) (16,8) (19,8); south (0,5) (4,5) (4,9) (13,9) (13,5) (16,5) (16,8) (19,8)
- Spire Gate: A (0,1) (6,1) (6,5) (19,5); B (0,10) (6,10) (6,6) (16,6) (16,5) (19,5)

### 2.3 Art

Each map has a painted background (1600 × 960) in its biome's palette and an optional foreground layer. The painting is made from a guide image rendered from the map file, so scenery sits on the `X` tiles and open ground on the `.` tiles. The road is drawn by program from the routes and pasted over the painting. Export a tile mask with the painting, labelling each centre as buildable, scenery, road, entrance or base. The art checker must match all 240 cells to the map. At 800 × 480 the reviewer overlays the guide on the final composite, then hides it and checks that every entrance, road, base and build site can still be identified. Either failure sends the painting back. If a map's painting fails twice, that map uses the program-drawn biome tiles (ground texture, road, scenery sprites per blocked tile) that every map has by the end of 3 December.

At 40 px per tile, show a reviewer one combat frame per biome, including the summit. Across the frames show shields up and down, solid and phased Wraiths, a Champion and a frozen tower. Include an overlapping enemy pair. Without a guide, the reviewer must identify each marked actor and its state correctly, including both members of the pair.

## 3. Enemies

Thirteen roster entries and one spawned form (Blobling).

For each regular spawn, set `waveFactor = 1 + 0.10 × (wave − 1)` and `floorFactor = 1 + 0.14 × (floor − 1)`. Both factors are 1 for a boss. Let `scale = waveFactor × floorFactor × difficulty HP factor × Thick Hides factor × Giant’s Rime factor`. Thick Hides multiplies enemy HP and shields by 1.35 and Giant’s Rime multiplies enemy HP and shields by 1.10 while active. Each absent factor is 1. Use exact factors throughout the product.

Maximum HP is `round(base HP × scale × Champion factor)`, where the Champion factor is 4 for the designated regular and 1 otherwise. Maximum shield is `round(base shield × scale)`. Round each final product once. A Blobling gets exactly one third of its parent’s resulting max HP, kept as a fraction. For a Colossus, record the normal Magma Blob max HP for its wave at spawn. Each split Blob gets three times that recorded value, and each of its Bloblings gets one third of its own parent’s resulting max HP. Summoned Wraiths use the regular formula for the parent’s wave. Children receive their derived value once.

HP fixture: a floor-7 wave-1 Warlord Champion Imp with Giant’s Rime starts with `round(22 × 1 × 1.84 × 1.25 × 1 × 1.10 × 4) = round(222.64) = 223` HP.

| Act | Enemy | Base HP | Speed | Gold | Lives | Price | Interval | Ability |
|---|---|---|---|---|---|---|---|---|
| I | Goblin | 55 | 1.6 | 4 | 1 | 4 | 0.8 s | none; the baseline |
| I | Dire Wolf | 30 | 3.2 | 3 | 1 | 3 | 0.25 s | tight packs |
| I | Shaman | 90 | 1.3 | 9 | 1 | 10 | 2.5 s | every 2 s heals other enemies within 1.5 by 8 % of their max HP |
| I boss | Elder Treant | 2400 | 0.6 | 80 | 5 | — | — | regenerates 0.2 HP per active tick (12 HP/s); cannot be knocked back or frozen (slows work) |
| II | Raider | 190 | 1.4 | 6 | 1 | 7 | 0.9 s | armor 3 |
| II | Snow Stalker | 70 | 2.6 | 6 | 1 | 6 | 0.6 s | immune to slow, freeze and stun |
| II | Shieldbearer | 260 | 1.0 | 14 | 2 | 16 | 2.5 s | ice shield 120 absorbs damage first; refills fully after 3 s without any non-poison hit on the enemy, even with the shield at 0 |
| II boss | Frost Giant | 3600 | 0.55 | 140 | 6 | — | — | every 7 s freezes towers within 2.5 for 2.5 s (a frozen tower neither attacks nor projects an aura); immune to slow, freeze and stun |
| III | Imp | 22 | 2.4 | 2 | 1 | 2 | 0.2 s | swarms |
| III | Magma Blob | 180 | 1.1 | 8 | 2 | 12 | 1.8 s | on death splits into 2 Bloblings (speed 1.8, gold 2, 1 life) at its position |
| III | Wraith | 140 | 1.7 | 10 | 1 | 10 | 1.5 s | cycles 2.0 s solid / 1.2 s phased |
| III boss | Magma Colossus | 4800 | 0.5 | 200 | 8 | — | — | armor 8; on death splits into 2 Magma Blobs with triple HP |
| Summit boss | Spire Warden | 2200 | 0.45 | 0 | run | — | — | armor 8; summons 2 Wraiths at its position every 8 s (summoned Wraiths pay zero gold and zero Tithe); at half HP (1,100 on Knight/Calm without relics) it loses its armor, moves ×1.5 and becomes immune to slow, freeze and stun |

Shaman healing and Treant regeneration restore HP only, using `HP = min(max HP, HP + heal)`. A Shaman pulse heals a 2,390/2,400 Treant for up to 192 HP and leaves it at 2,400. Starting one tick after the Treant spawns, apply regeneration each active tick in §4.3 step 2. At full HP it stays at 2,400. Low-HP fixture: on a tick after spawn, start at 25.9 HP with a level-1 Ballista bolt due to hit. Without modifiers, regeneration raises HP to 26.1 before the 26-damage impact, leaving the Treant alive at 0.1 HP. A healed Shieldbearer keeps its current shield.

**Phasing.** A phased Wraith is drawn at 35 % opacity, cannot be targeted and takes no damage from any source. Timers on it (poison, slow) keep running. It shimmers for the last 0.3 s before turning solid; auras and poison damage resume on the first solid tick.

**Counters.** Tesla jumps and Bombard blasts punish packs. Strongest selects a Shaman exactly when it wins the in-range comparison of current HP plus current shield, including the lower-spawn-ID tie-break. Burst it before its next heal. Use poison or large Railgun and Siege Bolt hits against armor, and raw damage against Stalkers. A Beacon still increases damage to a Stalker. Sustained hits suppress shield refill and poison reaches HP directly. Burst and poison help overcome regeneration. For the Giant, two tower centres **more than 5 tiles apart** cannot both be frozen by one pulse. A tower can also out-range it by firing from a site more than 2.5 tiles from the Giant throughout the encounter.

A ready weapon holds fire while every potential target is phased. A shot already in flight deals nothing to a Wraith phased at impact. For a Wraith solid from 0 to just before 2.0 s and phased until 3.2 s, a Bombard shell fired at 1.6 s lands at 2.4 s and misses that Wraith. An instant Railgun ready at 2.4 s with no other legal target fires at 3.2 s if the Wraith is still in range. Match impact time to the solid window.

### 3.1 Wave generation

The soft budget is `P = round(40 × (1 + 0.22 × (floor − 1)) × (1 + 0.30 × (wave − 1)))`. Round half-up at each stage: base budget first, then under Horde replace it with `round(P × 1.4)`, then on a boss wave allocate `round(P × 0.60)` to regulars. Otherwise regulars get the whole budget. The boss is free and spawns at 0 s on route index 0.

Each act has five patterns; a pattern is a list of (enemy, share of budget) in spawn order.

| # | Greenwood | Frostpass | Cinderlands |
|---|---|---|---|
| 1 | Goblin 100 | Raider 100 | Imp 100 |
| 2 | Goblin 60, Dire Wolf 40 | Raider 60, Snow Stalker 40 | Imp 50, Magma Blob 50 |
| 3 | Dire Wolf 100 | Snow Stalker 100 | Wraith 60, Imp 40 |
| 4 | Goblin 55, Shaman 45 | Shieldbearer 60, Raider 40 | Magma Blob 60, Wraith 40 |
| 5 | Dire Wolf 50, Goblin 30, Shaman 20 | Shieldbearer 40, Snow Stalker 60 | Imp 40, Magma Blob 30, Wraith 30 |

- In Acts I–III, wave 1 of a floor uses pattern 1. Other waves draw uniformly from the unlocked patterns, never the same pattern twice in a row. The act's first floor unlocks patterns 1–3, its second 1–4, its boss floor 1–5.
- The summit uses a fixed list: wave 1 Dire Wolf 50, Imp 50; wave 2 Raider 70, Shaman 30; wave 3 Shieldbearer 50, Snow Stalker 50; wave 4 Magma Blob 50, Wraith 50; wave 5 Shieldbearer 35, Wraith 35, Shaman 30; wave 6 the Warden with Imp 100.
- Group size = `max(1, round((share / 100) × regular budget ÷ price))` for the percentage in the table. Round each group half-up independently and keep its count even if the total cost exceeds the allocation. Discard any remainder. Group `k` (from 0) starts `4.0 × k` seconds into the wave and spawns at its enemy's interval.
- Under Champions the first enemy of the first group of each wave is the Champion.

Worked examples on Knight (Calm unless stated):

- Floor 1, wave 1: `P = 40`, pattern 1 → 10 Goblins, 55 HP each, one every 0.8 s from 0 s.
- Floor 3, wave 4 (boss): `P = round(40 × 1.44 × 1.9) = 109`, regular budget `round(109 × 0.6) = 65`. With pattern 4: `round(0.55 × 65 ÷ 4) = 9` Goblins from 0 s, `round(0.45 × 65 ÷ 10) = 3` Shamans from 4.0 s every 2.5 s, and the Elder Treant (2400 HP) at 0 s on index 0. The escort costs 66 points and pays 63 kill gold. Goblin HP `round(55 × 1.30 × 1.28) = 92`.
- The same floor 3 boss wave under Horde: base 109 → Horde 153 → regular allocation 92. Pattern 4 buys 13 Goblins and 4 Shamans for 92 points and 88 kill gold. The Treant still spawns free on index 0.

## 4. Towers

Six climb-only towers. A run starts with Ballista, Tesla Coil and Chill Beacon; Bombard, Venom Spire and War Banner are blueprints.

| Tower | Cost | Levels 1 / 2 / 3 | Upgrades | Behaviour |
|---|---|---|---|---|
| Ballista | 60 | damage 26 / 80 / 104; range 3.5 / 3.75 / 4.0; every 1.1 s; pierces 2 / 2 / 3 | 45, 70 | A bolt flies in a straight line through its target to the end of the range and hits the first enemies within 0.35 of the line. |
| Tesla Coil | 80 | damage 14 / 20 / 28; range 4.0 / 4.25 / 4.5; every 0.40 s (24 ticks before bonuses); 2 / 3 / 3 jumps | 60, 90 | Instant lightning. After the target it jumps to the nearest enemy not yet hit within 1.5; each jump deals 70 % of the previous. |
| Chill Beacon | 70 | slows to 75 / 68 / 60 %; enemies inside take +10 / 15 / 20 % damage; range 3.0 / 3.25 / 3.5 | 30, 35 | A constant aura, no shots. Slow-immune enemies still take the extra damage. |
| Bombard (blueprint) | 110 | damage 45 / 65 / 90; blast 1.1 / 1.2 / 1.3; range 1.5 to 5.0 / 5.5 / 6.0; every 2.4 s | 40, 40 | A shell lands 0.8 s later where the target is predicted to be. Nothing inside the minimum range can be targeted. No knockback. |
| Venom Spire (blueprint) | 75 | poison 12 / 16 / 22 per second for 4 s; range 3.0 / 3.25 / 3.5; every 0.6 s | 30, 35 | Poisons the nearest unpoisoned legal target first. Otherwise consider only stored doses at or below the outgoing strength this Spire would apply (§4.3). Refresh the one with the least time left, breaking ties by lower spawn ID. Hold fire if none qualifies. |
| War Banner (blueprint) | 90 | the 8 surrounding towers attack 15 / 22 / 30 % faster | 70, 100 | No attack. Banner bonuses do not stack; the strongest applies. |

Ballista, Tesla Coil and Bombard default to First and allow four modes. Among legal targets, First takes the least remaining distance to the base along the enemy's own lane, Last the greatest, Strongest the greatest current HP plus current shield, and Nearest the shortest centre distance to the tower. Every tie goes to the lower spawn ID. Venom uses its listed poison priorities, with the same ID tie-break. A ready tower with no legal target holds its shot. A tower built, upgraded, mastered or fused in a countdown is ready immediately. During a wave the changed tower starts a full attack interval, including after a sale and rebuild. Constant auras apply on the next aura evaluation. For a purchase’s first cooldown, use the board at purchase (§4.3). Timed mastery pulses use their own interval.

Ballista and Siege Engine bolts travel 10 tiles/s on their firing ray. A shell aims at the point the target would reach along its assigned lane in 0.8 s at its current movement speed. Clamp the prediction to the lane endpoints and fix it at firing time.

A Ballista’s pierce number is the total number of distinct victims per bolt, including the first. Each victim can be hit once. With three stationary solid enemies in a line inside range and no relics, a level-1 bolt hits the first two, a level-3 bolt hits all three and a Repeater bolt hits only the first.

### 4.1 Mastery (the climb's upgrade system)

A level-3 tower takes one of its two masteries. The choice is permanent for that tower.

| Tower | Mastery A | Mastery B | Cost |
|---|---|---|---|
| Ballista | Siege Bolt: pierces everything, damage ×1.5 (156), every 1.05 s | Repeater: every 0.45 s, damage ×0.6 (62.4), pierces 1 | 45 |
| Tesla Coil | Storm Coil: 6 jumps, each 85 % of the previous | Overload: no jumps, damage ×3.2, stuns 0.35 s (bosses 0.1 s) | 110 |
| Chill Beacon | Deep Freeze: every 180 active ticks (3 s) freezes all enemies in range for 1.2 s (bosses 0.4 s) | Brittle: extra damage taken becomes +40 % | 100 |
| Bombard | Napalm: the blast leaves fire (radius 1.1, 4 s, 24 damage per second) | Cluster: simultaneous impacts at the predicted point and 0.8 tiles before and after it along the same lane (clamp at the ends). All land 0.8 s after firing, each at 85 % damage (76.5 before modifiers) with the normal blast radius. Three overlapping blasts can deal 229.5 before modifiers to the same enemy | 35 |
| Venom Spire | Plague: when an enemy carrying its dose dies, the poison passes to living, solid enemies within 1.2 with full duration | Corrosion: poisoned enemies have no armor, their shields cannot refill, poison +25 % | 100 |
| War Banner | War Drums: add 0.5 tile once to a covered tower’s outer weapon range and non-Banner aura radii, including the Deep Freeze footprint | Tithe: each kill by a surrounding tower pays +1 gold | 120 for War Drums, 40 for Tithe |

With ordinary stats, mastering a Ballista as Repeater during combat starts a 27-tick cooldown. Each bolt hits its first victim for 62.4 before armor. Its unarmored single-target DPS is 62.4 / 0.45 = 138.67, or 120.89 against armor 8. Siege Bolt fires every 63 ticks for 156 per aligned victim, giving 148.57 and 140.95 single-target DPS respectively.

Use the same range bonus for a Standard’s carrier. Overlapping Drums give the bonus once. Every projected Banner aura, including a Standard’s, has a fixed base radius of √2. Under Fog its radius is `√2 × 0.85`, about 1.202 tiles. Place two War Drums diagonally adjacent under Fog. Each covers its orthogonal neighbours and gives the other zero coverage.

Kills by poison, fire and blasts are credited to the tower that applied them. A summoned Wraith pays zero Tithe. For any other kill, if the credited tower is alive and its tile is covered by active Tithe Banners at death, pay 1 gold total. Credit the covering Tithe Banner with the lowest tower creation ID, regardless of which Banner acquired mastery first or supplies the speed bonus. Tithe repays its 40-gold mastery fee after 40 credited kills. With Apprentice the fee is 20 gold and breaks even at 20 credited kills.

Deep Freeze activates when the mastery is acquired. Its first pulse is due after 180 active combat ticks, then every 180 active combat ticks. Count elapsed ticks while the tower is unfrozen, carrying progress across countdowns and into a Standard that retains Deep Freeze. Attack-speed bonuses leave this clock at 180 ticks.

### 4.2 Fusion (the climb's merge system)

Two orthogonally adjacent towers of different types, each level 3 or mastered, fuse by recipe for a 60-gold fee. The result stands on the selected tower's tile and the partner's tile is freed. Assign the result the next tower creation ID and the greater of its parents’ remaining freeze durations at fusion. Use the usual build cooldown: ready during a countdown, a full interval on purchase during combat, suspended while frozen. Every fusion result is terminal: it cannot be upgraded, mastered or fused again. A hybrid has fixed stats; the parents' levels and masteries are gone.

| Recipe | Hybrid | Behaviour |
|---|---|---|
| Ballista + Tesla Coil | Railgun | Every 2.2 s an instant forward ray from the tower's centre through the target's centre at firing time to the map edge. Deal 150 damage within 0.4 of that ray segment. Acquisition range 4.5. |
| Ballista + Bombard | Siege Engine | Every 1.8 s fire a bolt. Its blast is centred at the first point on the swept bolt segment that touches or lies inside a solid enemy’s radius-0.35 disk. Deal 110 damage in radius 1.4 around that point. Range 5.5, no minimum range. |
| Tesla Coil + Venom Spire | Arc Blight | Every 0.8 s lightning with 5 jumps (30 damage, 85 % per jump); on the initial strike and each jump, resolve the lightning hit and its full death-effect queue, then dose the victim for 14 per second for 4 s if it is still alive. Finish with that victim before choosing the next jump. Range 3.0. |
| Chill Beacon + Bombard | Cryo Mortar | Every 2.4 s a shell lands after 0.8 s at the predicted point, as for Bombard, for 80 damage in radius 1.4 that freezes its victims 1.0 s (bosses 0.3 s). Range 1.5 to 6.0. |
| Chill Beacon + Venom Spire | Frostbite Spire | Aura, range 2.75: slows to 55 %, +20 % damage taken, and 12 damage per second to everything inside, ignoring armor. |
| War Banner + any other tower | Standard | The one exception to "fixed stats": the other tower keeps its level, mastery and combat stats, attacks 30 % faster, and projects a level-3 banner aura (30 %). The banner and its mastery are consumed. The carrier's own 30 % does not stack with any banner aura on it. |

Every attacking hybrid offers the four modes in §4 and defaults to First. A Venom Standard uses the §4 Venom eligibility and hold-fire rules. Apply its mode among unpoisoned candidates first, or among replaceable doses tied for shortest remaining time. Break any further tie by lower spawn ID. On a damaging aura the mode identifies its focus for the display, while damage still reaches every enemy inside. The confirmation displays the result's stats, fee, destination tile, both parent towers and which masteries are consumed or carried.

Frozen-parent fixture: during combat, fuse a level-3 Ballista with 90 frozen ticks remaining and an unfrozen level-3 Tesla. The Railgun receives a new creation ID, inherits 90 frozen ticks and starts with its full 132-tick interval. With a target continuously in range, the interval elapses only after thaw. Repeat with a Deep Freeze Beacon at 120 of 180 pulse ticks and a level-3 Banner with 90 frozen ticks remaining. The Standard holds its pulse clock at 120 throughout the freeze and pulses after 60 further unfrozen active ticks.

Trade-off, for scale: a Railgun deals 68.18 damage per second to one unarmored target against 164.55 at the game tick rate for its two unmastered level-3 parents together, but it hits a whole line, ignores most of armor's effect through its hit size, and frees a tile.

Siege Engine fixture: place one stationary solid enemy short of maximum range, 0.34 tile to the side of a fixed firing ray. Place a stationary bystander 1.2 tiles farther out on the same perpendicular. The first enemy triggers the blast and takes damage. The bystander is 1.2 tiles from that enemy but 1.54 tiles from the ray, so it survives with full HP. Repeat with the first enemy 0.36 tile from the ray and require the bolt to pass it. Any bolt that reaches maximum range without a hit is removed without exploding.

### 4.3 Damage and effect resolution

The simulation advances in fixed steps of 1/60 game second. Speed 2× runs twice as many steps per real second. Schedule at the first tick at or after the exact due time (use exact decimal ratios for integral-tick durations). At firing, snapshot the effective interval in seconds and schedule the next shot after `ceil(60 × effective interval)` elapsed ticks. For an in-wave build, upgrade, mastery or fusion, compute the first interval when applying that command. Use the resulting board, including all earlier accepted commands in the same drain. Determine coverage from current positions, ranges and freeze states. Later commands in that drain leave the scheduled interval in place. Suspend the remaining cooldown while the tower is frozen. Later speed changes apply when the next interval is scheduled. Enemy periods run from spawn. Active intervals include their start and exclude their expiry. Pause advances no ticks.

Record each accepted gameplay command with its action and arguments, floor, wave, phase, run tick and within-tick sequence. Use the current screen as the phase outside battle, and countdown or combat in battle. Use zero for a floor or wave still to be entered. Swing queues input in arrival order. Drain it before each simulation step, including between the two steps at 2×. An input arriving after the drain closes goes to the next drain. Stamp the state immediately before applying each command: a wave call changes the phase for the next command, even in the same drain. The run tick counts elapsed simulation steps. Choice screens and the pause controls in §8 accept commands at the held tick, continuing its sequence. Gameplay recording and replay both end when victory or defeat is settled and its score breakdown is calculated. Leaderboard qualification, name entry and persistence belong to the live result screen (§5.6). Both Swing and headless replay consume the same record in tick and sequence order and check floor, wave and phase on acceptance.

1. Apply accepted player commands in recorded order. Enqueue due scheduled spawns (boss first, then group and member order) and admit births queued on the previous tick in creation order. Assign increasing spawn IDs, starting at zero for the floor.
2. Expire timed effects, update phasing, and resolve due enemy abilities in spawn-ID order. Apply each due Treant regeneration here. The Giant freezes before tower clocks advance. Evaluate active tower auras at these positions. A frozen tower holds its cooldown and projects no aura.
3. Resolve due in-flight impacts in launch order, then visit towers in creation order. Process each unfrozen tower’s clock on its own turn. A due attack or Deep Freeze pulse resolves there. A Bombard firing after the pulse uses the frozen target’s zero speed for its prediction. A shell fired before the pulse keeps its landing point. Use current living, solid targets for each attack. Resolve instant hits immediately. For a Ballista bolt or an instant Railgun ray, visit contacts in increasing order of their centres’ projected distance along the firing ray from the tower, then lower spawn ID. Recheck that each victim is alive and solid before striking it. For the Siege Engine measure that distance to each disk’s first contact point. For a blast, use spawn ID. Resolve Cluster at centre, before, then after. At firing, store the source ID and outgoing damage of every bolt and shell, including each Cluster blast, and the outgoing damage rate of any patch the shell will create. Use the mastery and source-side damage modifiers active at firing. These values persist through impact and the patch's lifetime, including after a neighbour changes or the source is sold. Keep the firing ray or landing point fixed. Check the impact shape and each victim’s phase on contact. A phased victim takes no hit and consumes no first-hit flag.
4. Apply poison, fire and damaging auras for this step, in that order, by victim spawn ID. For each victim, every covering active Frostbite Spire deals its own tick in tower-creation order. Apply the strongest vulnerability once to each hit. Resolve each hit and its resulting deaths before the next hit. The Warden changes phase immediately on reaching half HP and clears its movement impairments, including active and lingering aura slows. Queue same-tick death effects in creation order and queue births for the next tick. Finish each primary hit and drain its death queue before the next primary hit, including the next contact of a Railgun ray in step 3. Within one Chain Reaction explosion, visit living solid victims in increasing spawn-ID order. A victim killed during the explosion dies immediately. Append its death effects to the tail of the queue and finish the current explosion before settling queued deaths in order. A Warden death triggers the terminal sequence in §1 immediately, including settlement of earlier queued deaths.
5. Refill an eligible shield after this tick's hits. Move survivors along their lanes by current speed × step and collect gate crossings. A Warden crossing takes the defeat exit first. Otherwise resolve escapes by spawn ID, Second Wind and defeat, then test wave and floor clearance (§1). An escape does not fire death effects.

Within one hit, apply:

1. **Outgoing damage**: the tower's damage with mastery, jump or cluster factors and relic multipliers (Lone Watch, Glass Spire, Whetstone). For bolts, shells and patches start with the stored firing value. Apply Whetstone according to each victim’s first-hit flag at contact (§6). Fire ticks use the stored patch rate × step. For a poison tick use the stored outgoing DPS × step here. A Chain Reaction explosion starts at 0.10 × the dead enemy’s max HP, bypasses all tower outgoing multipliers and armor, and preserves each victim’s first-hit flag. Apply the victim’s strongest vulnerability once in step 3, then resolve shield, HP and death normally.
2. **Armor**: subtract armor, minimum 1. Skipped by poison, fire, the Frostbite aura, Chain Reaction, and against targets under Corrosion.
3. **Vulnerability**: multiply by (1 + the strongest "extra damage taken" on the target). Applies to every kind of damage.
4. **Shield**: the shield absorbs first and the rest carries through to HP. Poison goes to HP directly. Every non-poison hit, including one on a depleted shield, restarts the 3 s refill delay. At zero the shield stays down until that delay expires. Corrosion prevents refill while active.
5. **HP** is reduced. After each hit, snap HP and shield residues with absolute value at most `1e-9` to exactly zero before checking Executioner or death. Use the snapped values through movement.
6. **Executioner** check, if owned.
7. **Death** fires exactly once per enemy: gold, Tithe, score, Plague, Chain Reaction, splitting. A Chain Reaction kill is credited to the tower credited with the death that triggered the explosion. Carry that credit through every subsequent explosion. Deaths caused by a death effect are resolved in the same tick, each once.

Slows do not multiply: the strongest applies. Freeze and stun set speed to 0; the longest remaining one applies. Speed bonuses on a tower take the strongest banner bonus plus relic bonuses, added together, then the interval is divided by (1 + total).

Each victim has one poison record: outgoing damage per second, expiry and owner (including its mastery). At application, snapshot the listed rate with Corrosion, Lone Watch and Glass Spire as applicable. For targeting, compare the rate the tower would apply now with the victim’s stored rate. An equal or stronger dose replaces the record and restarts its full duration. A weaker dose leaves the record intact. Each tick uses the stored rate and the victim’s current vulnerability once. The rate and owner stay fixed until replacement or expiry. On expiry clear the record and any Corrosion it supplied. At death, Plague passes the stored rate and owner with full duration to living, solid recipients within 1.2 using the same dose comparison. Check phase at transfer after step 2; a recipient that phases back later needs a new transfer. Among overlapping fire patches, apply the greatest damage rate once and credit its owner. Equal rates use the oldest active patch. Continuous damage is rate × step. A direct poison application carries a dose and zero direct damage. Apply minimum-one armor only to positive direct damage subject to armor.

Resolver fixtures (release candidate):

- On Knight/Calm Spire Gate, put a ready Railgun at (5,5), the Warden at (8,5) and a scheduled Imp at (7,5). Both enemies are solid and die in one hit. Use 198 eligible gold, zero sale proceeds and no relics. Aim east at the Warden. The nearer Imp dies first and pays 2 gold and 20 kill points. The Warden then dies. Require one Imp bounty, zero victory credit for that Imp, a pre-clear-bonus snapshot of 200 gold and 5 savings shards. Swap the enemy positions while keeping the ray pointed east. The Warden now dies first. The same Imp gives 20 points in victory credit, zero bounty, a snapshot of 198 gold and 4 savings shards. Repeat the Warden-first shot with Chain Reaction as the only relic. Use a registered final-wave spawn group with one full-health 75-HP scheduled Imp alive one tile from the Warden, and none queued. The Warden has 2,200 max HP and dies to this shot. Its nominal 220-damage explosion reaches zero victims. Require one boss kill, 20 Imp points entirely in victory credit, zero Imp kills or bounties, and the same 198 gold and four savings shards.

- At 2× on Knight/Calm Mill Stream, start the first countdown with ordinary gold and call immediately. In one replay, build a Ballista at (0,2) immediately before the call in the same drain. Its countdown purchase is ready and fires on combat tick 0. In the other, call first and buy at (0,2) immediately afterward. Its combat purchase starts a full interval and first fires on combat tick 66. Each order pays 30 and leaves `405 + 30 − 60 = 375` gold after both commands. Replay each record in both loops and require identical tick-stamped purchases, call bonus, cooldown and shots.
- Repeat both purchase orders at (8,2). The first Goblin on the straight entrance road enters range after `(8 − √(3.5² − 1)) / 1.6 ≈ 2.904` seconds. Both towers are ready by then. Require the same first shot tick and 375 gold before any bounty in both runs.
- On Mill Stream, put a Knight/Calm Goblin at lane distance 4, a level-3 Deep Freeze Beacon at (4,2) and a Bombard at (6,2), both due this tick. Create the Beacon first: the pulse freezes the Goblin before launch, so the shell lands at lane distance 4. Reverse creation order: the shell aims at distance `4 + (1.6 × 0.60) × 0.8 = 4.768` under the Beacon’s ordinary slow. In both orders the Goblin is frozen when movement begins.
- Fire an isolated level-1 Ballista with Lone Watch at a solid, unarmored, unshielded target. Build an adjacent tower before impact. The bolt deals the stored `26 × 1.20 = 31.2` damage. Repeat with Napalm: fire in isolation, then add the neighbour before landing. The shell retains its 108 outgoing damage and its patch retains 28.8 damage per second before victim modifiers.
- Kill a Plague carrier with a fresh Wraith as the only nearby recipient, within 1.2 tiles. Count from the Wraith's spawn and use an ordinary 22/s Plague dose. In separate runs resolve the death on tick 120 (first phased tick), 191 (last phased tick) and 192 (first solid tick of the next cycle). The first two give zero transfers, including after the Wraith turns solid. The last transfers one full four-second dose with the original owner.

- With Whetstone as the only modifier, make a fresh 45-HP, unarmored, unshielded enemy Arc Blight’s initial target. The lightning consumes its first-hit flag and deals `30 × 2 = 60`. Resolve the death once. The poison application count for that victim is zero.
- Give an unshielded enemy 24 HP and place it under 24/s Napalm for 60 consecutive combat ticks, with no modifiers. Set its approach so it would cross the gate on the last tick. Counting the first fire tick as tick 1, its HP rounds to 0.4 at one decimal place after tick 59 and snaps to exactly zero on tick 60. Its death pays once and the gate records zero escapes. Repeat with 24 shield over full HP: the same fire leaves 0.4 shield after tick 59 and exactly zero shield and full HP before movement on tick 60.
- A 12/s dose at 0 s followed by 16/s at 1 s leaves the second owner dealing 16/s until 5 s. A 12/s dose at 2 s changes nothing. An equal 16/s dose at 3 s transfers ownership and expires at 7 s (four-second doses).
- Give a ready 12/s Venom Spire two solid targets already poisoned. The 18/s dose has 0.2 s left and the 12/s dose has 0.4 s left. Require the latter to refresh to 4 s. Repeat with only the stronger dose in range and require the tower to stay ready. Repeat both checks with an ordinary level-3 Venom Standard using its 22/s dose against a 27.5/s level-3 Corrosion dose and an equal 22/s dose at those same expiries, in every targeting mode.
- With Lone Watch, give an isolated level-2 Venom Spire one solid target carrying an ordinary Arc Blight’s 14/s dose. The ordinary level-2 rate of 16/s already exceeds the Arc Blight dose. The isolated Spire selects it and replaces the dose at `16 × 1.20 = 19.2` per second. Build an adjacent tower before the next tick of damage. The stored rate stays 19.2/s and the Venom Spire keeps ownership. Move the victim into and out of a level-1 Chill Beacon during that dose. Its poison damage per second rises to 21.12 inside and returns to 19.2 outside.
- Two ordinary 24/s Napalm patches overlapping for one second deal 24 fire damage before modifiers. Use the patch with the highest modified outgoing rate; apply the victim’s vulnerability once to that rate.
- A shield depleted at 0 s and hit again at 2 s while down refills at 5 s if only ordinary poison follows. A non-poison hit at 5 s instead postpones refill to 8 s.
- With Whetstone, a first level-3 Ballista hit on a fresh 120 shield deals 208, depletes the shield and carries 88 to HP. A second hit deals 104 directly to HP (no Beacon).
- Two-lane targeting fixture on Spire Gate: place an actor at (9,4), a solid Wraith with ID 0 and 100 HP at (9,6) on index 1, and a Shieldbearer with ID 1, 70 HP and 30 shield at (9,5) on index 0. With both in range, First and Nearest choose ID 1, Last and Strongest choose ID 0. When the Wraith phases, all four select ID 1. With only the phased Wraith in range the ready weapon waits.
- Two ordinary Frostbite Spires covering one solid, unshielded target for one second deal `2 × 12 × 1.20 = 28.8` damage in total. If the first Spire’s tick kills the target, that Spire owns the kill and any kills from the resulting Chain Reaction.
- Purchase-order fixture: during combat, buy a Banner and upgrade it to level 3, then buy an adjacent level-1 Ballista, all in one drain. The Banner is active and the Ballista’s first interval is 51 ticks. Repeat with the Ballista bought before the Banner and its upgrades. The Ballista keeps its 66-tick first interval. Use ordinary stats, enough gold and a target continuously in range in both runs.
- Banner-sale fixture: a level-1 Ballista fires at tick 0 under a level-3 Banner. Its next interval is `ceil(60 × 1.1 / 1.30) = 51` ticks. Sell the Banner at tick 20. With a legal target throughout and the Ballista unfrozen, it fires at tick 51, then at tick 117 after the ordinary 66-tick interval.

Examples. Ballista level 3 (104) hitting a Shieldbearer with shield 120 inside a level-1 Beacon: 104 → no armor → ×1.10 = 114.4 → shield 5.6 left, HP untouched. The same bolt on a Raider (armor 3): (104 − 3) × 1.10 = 111.1. With Chain Reaction, a dying Goblin of max HP 92 deals 9.2 to an unmodified solid neighbour within 1 tile. An unshielded neighbour starting on 5 HP dies and explodes once in the same tick, with the original tower’s kill credit. In a separate fixture give the player Glass Spire and Whetstone. Use an armored, unshielded neighbour with enough HP to survive and a fresh first-hit flag. Require 9.2 damage, or 12.88 with Brittle covering the neighbour. Its first-hit flag stays fresh in both cases.

## 5. Economy

### 5.1 Gold (inside one battle)

- Start: `405 + 65 × (floor − 1)`, ×0.7 under Lean Coffers, rounded down to whole gold.
- Kills pay the table value, except summoned Wraiths, whose bounty is zero. Clearing a wave pays `25 + 5 × wave`.
- **Early call.** The countdown lasts 20 s before wave 1 of each floor and 10 s thereafter. A call starts combat immediately and pays once if at least half the countdown remains: 30 gold with at least 10 s left before wave 1, or 15 with at least 5 s left before a later wave. Remaining time alone sets the payment, in either purchase order. Calling below the threshold or letting the clock expire pays zero. Early Bird doubles the qualifying amounts to 60 and 30. Across all 45 waves, qualifying on every call pays at most `10 × 30 + 35 × 15 = 825` ordinary gold. The first floor contributes `30 + 3 × 15 = 75`. Acquiring Early Bird immediately afterward gives a fresh-run ceiling of `75 + 9 × 60 + 32 × 30 = 1,575`, including when every countdown starts with a purchase.
- **Threshold fixture.** Call at exactly half time and again from a fresh copy one tick later. Require 30 then 0 before wave 1, and 15 then 0 before a later wave. Repeat with Early Bird for 60 then 0 and 30 then 0. Exercise each boundary with a purchase before the call and with the purchase immediately afterward.
- **Refunds.** Every tower records the gold actually paid for it: build, upgrades, mastery and fusion fee, after discounts; something received free adds 0; a fused tower sums both parents. Selling pays `floor(rate × paid)`. During a countdown the rate is 100 % for a tower whose entire investment was bought in that countdown (an undo), or 100 % with Scrap Dealer. Other countdown sales and every combat sale pay 70 %. The tower menu always shows the current refund. With Scrap Dealer, selling a fully paid Brittle Beacon during combat returns 164 of its 235 gold. Rebuilding and mastering it elsewhere for 235 costs 71 gold net. A fully paid Ballista with either mastery costs `60 + 45 + 70 + 45 = 220` gold and refunds 154 in combat.

### 5.2 Shards (the whole run)

| Source | Shards |
|---|---|
| Floor cleared | 4 + floor ÷ 2, rounded down |
| No life lost on the floor | +3 |
| Boss killed | +6 |
| Door omen | 0, +2, +3 or +4, shown on the door |
| Champions omen | +1 per Champion killed, at most +3 per floor |
| Unspent gold | 1 per complete 40 eligible gold at floor clearance, capped at 5 |
| Skipping the spoils pick | +5 |
| Blueprint award when all are owned | +5 on a blueprint-award floor |

Floor clearance (§1) is the single settlement instant, including when the last enemy escapes. Snapshot the wallet after kill payouts and before the last wave's clear bonus. Start an unspent sale-proceeds balance at zero on floor entry. Pay for builds, upgrades, masteries and fusion from sale proceeds first, then from eligible gold. Record both amounts for each payment and carry both parents’ records into a fusion. A full same-countdown undo returns those exact amounts to their original balances, preserving intervening transactions. Every other sale is liquidation: add its entire refund to sale proceeds, including a full Scrap Dealer refund on an older tower. Eligible gold is the snapshot wallet minus the remaining sale proceeds. Unspent starting gold, bounties, earlier wave rewards and qualifying early calls count. Record life losses as events even if healed later.

At clearance snapshot difficulty, previously owned Ember Purse, boss/Champion kills, omen and blueprint ownership. For each legal spoils outcome, sum the integer sources in the table, multiply by Purse (1.3 if owned, otherwise 1), then by the difficulty shard factor, and floor **once**. Record the ordinary total and the skip total at clearance. Credit the ordinary total immediately. A skip credits just the recorded difference before camp, including when every card slot is empty. For example, 8 raw shards on Warlord with Purse give 13 for taking a card or 21 for skipping: post 13 now, then 8 more only on a skip. A Purse picked at spoils applies from the next floor. Floor 10 posts its sole total before the score is calculated.

- Undo fixture: enter the final countdown with 200 eligible gold and zero sale proceeds. Buy a 60-gold Ballista and undo it. With no further wallet changes before settlement, eligible gold is 200, proceeds are zero and savings pay 5 shards. Repeat with 40 of the initial 200 in sale proceeds: the purchase uses 40 proceeds and 20 eligible, and the undo restores 40 proceeds and 160 eligible, worth 4 savings shards.
- Final-leak fixture: Knight/Calm floor 3, Treant escapes last, lives remain, a blueprint is missing. With Scrap Dealer, 120 eligible gold and zero sale proceeds, sell a fully paid 90-gold Banner during the final wave for 63 gold and buy a 60-gold Ballista. At clearance the wallet holds 123 before the wave reward, including 3 unspent sale proceeds. Eligible gold is 120, worth 3 shards. Base 5 plus 3 gives 8 for a relic pick, or 13 for a skip. The final clear bonus is awarded separately.
- Floor-10 fixture: Warlord/Calm, Purse already owned, Warden killed, no life lost, 200 eligible gold. The floor-clear award of 9, clean 3, boss 6 and savings 5 give 23 raw. Credit `floor(23 × 1.3 × 1.25) = 37` immediately.
- Sale-timing fixture: start the final countdown with Scrap Dealer, zero wallet gold and a 60-gold Ballista and a level-2 Tesla bought for 140, both fully paid in an earlier countdown. Sell both just before a late, zero-bonus wave call. Repeat from the same state with both sales just after the call. Clear with lives remaining after the leaks with no further income or purchases. Before the call the sales pay 60 + 140 = 200. After the call they pay 42 + 98 = 140. In each snapshot the whole wallet is unspent sale proceeds, giving 0 eligible gold and 0 savings shards.

### 5.3 Spoils (after floors 1–9)

Choose one offered relic or skip for shards.

- Filter to distinct, unowned relics, with tower relics eligible only for unlocked towers. Draw without replacement, uniformly within each eligible rarity.
- Each slot draws a rarity with weights common 60, uncommon 30, rare 10; an empty rarity is left out and the weights are renormalised.
- After a killed boss reserve the first slot for a uniformly chosen unowned boss relic. If both are owned, use an eligible rare. If that pool is empty, draw an ordinary eligible relic by the usual weights. Fill remaining slots up to three or until the pool is exhausted. Keep the five-shard skip available even with zero cards.
- After floors 3 and 6 a second pick offers `min(2, missing)` blueprints; after floor 9 one missing blueprint is granted. When no blueprint is missing the player gets 5 shards instead.

### 5.4 Camp (after spoils)

There are three numbered offer slots plus Mend. On the initial draw, if a blueprint is missing, slot 1 has a one-half chance to offer a uniformly chosen missing blueprint. Otherwise it draws a relic. Other slots use the ordinary spoils rarity weights and eligibility, without replacement among visible offers. Mark each purchased slot sold for this visit. A reroll costs 3 shards and redraws only unbought slots, applying the same blueprint coin only if slot 1 is among them and a blueprint is still missing. Leave a slot empty if its draw pool is exhausted. Enable reroll when the wallet covers the price and the draw rules can produce a different ordered set of unbought slot contents, counting empty as a possible content. Test this possibility without advancing the stream. An enabled reroll pays once and uses the ordinary draw, which may repeat the current offers by chance. Mend can be bought repeatedly during one visit at its rising run-wide price.

| Offer | Price in shards |
|---|---|
| Common / uncommon / rare relic | 8 / 15 / 24 |
| Blueprint | 14 |
| Mend: +4 lives | 6, +3 for each Mend already bought this run |
| Reroll the unbought offers | 3 |

Camp fixture: own all ordinary relics and all blueprints. With three empty offer slots and enough shards to reroll, the reroll control is disabled and pressing R leaves the wallet unchanged. Repeat with all blueprints owned, Whetstone the only unowned ordinary relic, Whetstone in slot 1, the other two slots empty, all three slots unbought and 3 shards. Press R. Whetstone stays in slot 1, slots 2 and 3 stay empty, and the wallet still reads 3. Require zero charge, zero random draws and zero accepted reroll commands.

### 5.5 Doors

Three doors (four with Cartographer), each a distinct (map, omen) pair. Door 1 is always Calm. The other omens are drawn without replacement. Whenever the act has two maps, both appear among the first three doors. Cartographer keeps those three offers in their original slots and appends a fourth (§11.1). On the summit all doors lead to Spire Gate with distinct omens. Each door shows the map's name and thumbnail, the omen, its shard bonus, and the resulting starting gold, enemy HP %, shield % and speed %. Show both the HP and shield multipliers for the selected difficulty, omen and owned Giant’s Rime. The Champion’s HP multiplier applies only to its designated regular. Also print the affected quantity from the table, with the Champion's capped kill bounty shown separately from the door bonus.

| Omen | Effect on the floor | Bonus |
|---|---|---|
| Calm | none | 0 |
| Swift | enemies move 25 % faster | +3 |
| Thick Hides | enemy HP and shields ×1.35 | +3 |
| Horde | wave budgets ×1.4 | +4 |
| Lean Coffers | 30 % less starting gold | +3 |
| Fog | outer targeting ranges and tower aura radii ×0.85 after range bonuses. Bombard and Cryo Mortar keep their 1.5 inner ring. For projected Banner auras, scale the fixed √2 base radius from §4.1 and test neighbour centres against it | +4 |
| Champions | one enemy per wave is a Champion: ×4 HP, drawn 1.3× larger | +2, and +1 per Champion killed (at most +3) |

Door fixture: on Knight floor 5 wave 5 with Thick Hides and ordinary relic-free stats, show HP ×1.35 and shields ×1.35. The Shieldbearer has `round(260 × 1.56 × 1.4 × 1.35) = 767` HP and `round(120 × 1.56 × 1.4 × 1.35) = 354` shield. On Warlord with Giant’s Rime and Thick Hides, the same door quotes 665 gold and `1.25 × 1.10 × 1.35 = 1.85625` (185.625%) for both HP and shields. The wave-5 Shieldbearer has 1,054 HP and 486 shield.

### 5.6 Score

Battle score = 10 × the table gold of every enemy killed (Bloblings and split Blobs count; summoned Wraiths count 0; relic bonuses are ignored) + 100 × the wave number for each wave cleared. On Warden victory add the same kill score for each scheduled summit Imp still alive or queued at the victory instant. Imps already killed score through ordinary death settlement (§1), and escaped Imps score zero. Record this victory credit as score only. It creates no kill, bounty, Tithe or death effect.

Run score = `round((sum of battle scores + 500 × floors cleared + 20 × shards held + (100 × min(lives, difficulty starting lives) on a win, otherwise 0)) × difficulty multiplier)`.

Summit scoring fixture: set up a terminal state with 90 scheduled Knight/Calm Imps. Let 40 have died and 2 have escaped. Kill the Warden with 8 Imps alive and 40 queued. Require 800 raw Imp points from kills and 960 from victory credit, for 1,760 in total. In a separate Knight fixture with 190 eligible gold and no sale proceeds, kill a summoned Wraith with a Tithe-covered tower, then settle a Warden win with no other wallet changes before the snapshot. The summon gives 0 bounty, 0 Tithe and 0 kill score. The snapshot holds 190 and pays 4 savings shards.

Surplus lives still absorb escapes throughout the run. On Knight, victories with 20 and 40 lives both receive 2,000 life points before the difficulty multiplier.

Score fixture: on Knight/Calm use patterns 1, 3, 1, 2 on each of floors 1–3, kill every enemy including the Treant, then on floor 4 clear wave 1 by leaks and lose in wave 2 (pattern 3) with zero kills. Kill gold for the first three floors is 229, 283 and 374. The battle scores are 3,290, 3,830, 4,740 and 100. Given seven shards held, `(11,960 + 1,500 + 140) × 1.0 = 13,600`. Climb results go to their own high-score table (score, floors cleared, difficulty, name). Keep the top ten, ordered by descending score, then descending floors cleared, then earlier entry. In a live session, give a new result the next entry order and rank it before prompting for a name. Prompt and persist the entry once only if it ranks in the top ten. Store the entry order so ties keep their order after restart.

Cutoff fixture: fill the table with nine entries above tenth place and one tenth-place entry. Include a pair tied on score and floors among the higher entries. A new result with the tenth entry’s score and floors leaves the earlier entry in place without a name prompt. Repeat with the same score and one more cleared floor. Require one prompt and the new result in tenth place. Restart and check the same ten names, scores, floors, difficulties and ordering.

Replay fixture: replay the same recorded win against an empty score table and against a table with ten higher scores. Both replays end at the same settled result with identical gameplay ledgers and score breakdowns. Require zero leaderboard prompts and zero leaderboard writes across the two replays.

## 6. Relics

Twenty-four relics. Each rewards a way of building or changes a rule.

Common (8)

1. Whetstone — each enemy starts with one first-hit flag. The first tower hit of any kind consumes it and doubles step 1 of that hit, even against a shield. Poison and fire ticks leave the flag alone. A direct zero-damage dose consumes it with zero direct damage. Chain Reaction is a death effect.
2. Lone Watch — a tower with no adjacent tower (8 neighbours) deals 20 % more damage.
3. Tight Ranks — a tower with two or more adjacent towers attacks 15 % faster.
4. Quartermaster — the first accepted build of each floor is free and consumes the benefit for that floor. Show it as spent in the inventory immediately. It stays spent through every sale, including a full countdown undo. In one countdown build a free Ballista, sell it for 0, then build a second Ballista. It costs 60 gold.
5. Scrap Dealer — countdown sales refund 100 % of the gold paid. Combat sales refund 70 %.
6. Early Bird — the early-call bonus is doubled.
7. Field Rations — +1 life after each cleared floor.
8. Ember Purse — +30 % shards.

Uncommon (8: six tower relics, two craft relics)

9. Barbed Bolts — Ballista bolts pierce one more enemy.
10. Conductor — an attack with Tesla chain lightning makes one extra jump. Overload has a single strike.
11. Wide Beacon — Chill Beacon range +0.75.
12. Heavy Powder — Bombard blast radius +0.4.
13. Lingering Venom — poison lasts 50 % longer.
14. Gilded Banner — a projected banner attack-speed aura gains 10 percentage points.
15. Apprentice — masteries cost half, rounded down. Either Ballista mastery costs 22 gold with Apprentice.
16. Master Smith — the fusion fee is 0 and hybrids attack 15 % faster.

Rare (6)

17. Executioner — an enemy under 15 % of its max HP dies at once (bosses 5 %).
18. Chain Reaction — a dying enemy hits each living solid enemy within 1 tile for `0.10 × dead enemy max HP × victim vulnerability multiplier`. Resolve the explosion and carry its kill credit as in §4.3. On the Warden’s death, §1 removes the other enemies from combat before this effect checks for victims.
19. Overtime — towers attack 25 % faster from the tick the last scheduled group member is admitted in §4.3 step 1 through wave end. Splits and summons leave the bonus active. On Knight/Calm summit wave 6, the 90th Imp arrives at 17.8 s, combat tick 1068. Intervals scheduled after that admission use Overtime, including while the Warden lives and summons. A purchase in that tick’s command drain schedules its first interval before admission. Fixture: on Mill Stream with Overtime as the only speed bonus, schedule a single Goblin at combat tick 60. A level-1 Ballista bought at (1,2) in that drain starts a 66-tick interval. A ready level-1 Ballista at (0,2) firing after admission on tick 60 starts a 53-tick interval (`ceil(66 / 1.25)`). Buying another at (2,2) in the tick-61 drain also gives it a 53-tick first interval.
20. Second Wind — once per run, lives that would reach 0 become 5. It does not stop the Warden.
21. Cartographer — four doors instead of three.
22. Glass Spire — towers deal 40 % more damage; every escaping enemy costs 1 extra life.

Boss relics (2, only from a killed boss)

23. Treant Heart — +8 lives now and +2 after every later boss kill.
24. Giant's Rime — when an enemy loses coverage from a slowing tower aura, keep that source’s last applied slow for 30 active ticks (0.5 s). Start the timer at the first aura evaluation outside coverage, whether the enemy moved out or the source was sold or frozen. Use the strongest active or lingering slow. The Warden clears both immediately on entering its second phase and stays immune. Timed freezes and stuns from the player’s towers last 30 % longer. The Frost Giant’s tower freeze lasts its ordinary 2.5 s. Enemy HP and shields ×1.10 (§3).

Rime fixture: hold a slow-susceptible enemy at a fixed position inside a level-1 Chill Beacon with Rime. Sell the Beacon, then repeat from the same state with the Giant freezing it. In each case, call the first aura evaluation without coverage tick 0. The speed factor is 0.75 on ticks 0–29 and 1.0 on tick 30. For a Warden with one active and one lingering slow, cross half HP with a hit. Its next movement that tick uses its full second-phase speed.

Tower relics modify the listed capability. A dash means the hybrid has no matching capability. For a Standard, read the last column using its carrier and retained mastery.

| Relic and capability | Railgun | Siege Engine | Arc Blight | Cryo Mortar | Frostbite Spire | Standard |
|---|---|---|---|---|---|---|
| Barbed Bolts, limited bolt pierce | — | — | — | — | — | Ballista carrier gains 1 pierce, including Repeater. Siege Bolt already pierces everything. |
| Conductor, lightning jumps | — | — | +1 jump | — | — | Tesla carrier gains 1 jump, including Storm Coil. Overload stays single-target. |
| Wide Beacon, Chill aura radius | — | — | — | — | +0.75 | Chill carrier gains 0.75 tile on its Chill aura and Deep Freeze footprint. |
| Heavy Powder, shell or bolt blast radius | — | +0.4 | — | +0.4 | — | Bombard carrier gains 0.4 on each shell blast, including Cluster. Napalm's ground patch keeps its listed radius. |
| Lingering Venom, poison dose duration | — | — | ×1.5 | — | — | Venom carrier's doses last ×1.5, including Plague and Corrosion. |
| Gilded Banner, projected speed aura | — | — | — | — | — | Projected aura rises from 30% to 40%. The carrier's own bonus stays 30%. |

## 7. Music

Five looping tracks: Greenwood (light, hopeful), Frostpass (sparse, cold), Cinderlands (driving, tense), Boss (fast, urgent; boss waves and the whole summit), Camp (calm; difficulty, spoils, blueprints, camp, doors and both result screens). The campaign and title keep their own track. All tracks are 8-bit style, 45–75 s seamless loops, stored as 22.05 kHz mono 16-bit WAV. At each screen or wave transition, select the track for the destination. Switch playback only when the wanted track ID changes. Victory and defeat both select Camp. The browser page gets a matching audio fallback.

Playback tests: on desktop and in the served browser fallback, play each of the five tracks across three consecutive loop boundaries. Require zero audible clicks or gaps at the joins. On each output enter spoils, continue to camp, then open doors. Camp keeps playing from its current position across both transitions. Enter each result from a summit battle and verify that Boss switches to Camp.

## 8. Screens and controls

The window is 1000 × 480: map 800 × 480, side panel 200 × 480.

- **Side panel, top to bottom**: gold, lives, shards; "Act · Floor n/10 · Wave w/W"; wave preview (each group's icon, count and lane marks; hover or Tab shows the enemy's one-line ability); Start / Pause / Speed / Music / Inventory; then a context box that is either **Selected tower** (name, level or mastery, stats, sell value) or **Run inventory** (difficulty, blueprints, relic icons six per row). Click Inventory or press `I` to open the relic grid. Click or hover over a relic, or move the highlight with the arrow keys, to read its text in the message box. Click Inventory again or press `I` to close it, restore the previous tower card if still present and return focus to the map cursor.
- **Mouse-only inventory fixture**: select a tower, click Inventory, point to the last relic in a full grid and check its description. Click Inventory again and require the same tower card and map cursor tile.
- **Battle keys**: Space starts or calls the wave during a countdown, Esc pauses or resumes, F toggles 1×/2× speed and B toggles music. With a menu open, Esc first closes the top menu and returns focus. A later Esc at battle focus pauses or resumes. While battle is running, Space, F and B retain their battle actions with a map menu open. Starting the wave closes the menu. While the name field has focus, route all four keys to text entry. Verify that they leave the wave, pause, speed and music states unchanged.
- **Speed fixture.** Start floor 1 at 1× and press F once. Enter floor 2 at 2×. Press F twice on floor 2, observing 1× then 2× at the respective command drains. Finish the run at 2×. Enter the first battle of a fresh run and require 1×.
- **Pause**. While paused, accept only Resume, Music and inspection: select a tile or tower to read its card, browse inventory or read the wave preview. Build, upgrade, mastery, fusion, sale, retargeting, wave calls and speed changes become available again on resume. Apply the same rules to keys and clicks. Fixture: with battle focus in a countdown and enough gold to buy a Ballista, enter `Esc → purchase Ballista on a free tile → Space → Esc` before the next simulation step. The first Esc pauses and the last resumes. The purchase and call are refused. Check the same wallet, empty tile, wave, countdown time and run tick after resume, and only the pause and resume commands in the replay.
- **Preview focus**: from battle focus, Tab enters the first group and Shift-Tab enters the last. Tab advances in spawn-group order and Shift-Tab reverses. Moving past either end, pressing Esc or starting the wave restores the previous battle control (the map if that control is gone). With no preview groups, focus stays there.
- **Map focus**: show a tile cursor, initially at the first waypoint of route index 0. On entering Old Crossroads require the cursor at (0,3), the Lane 1 entrance. Each arrow moves one tile and stops at the map edge. Enter on a free tile opens its build menu; Enter on a tower opens its tower menu. Clicking a tile also positions the cursor. Closing the tile menu restores map focus to that tile. After fusion return to the surviving tile.
- **Build menu** (free tile): the unlocked towers in up to two rows of three, keys 1–6, each with cost and a range preview (the Bombard shows its inner ring). Clamp the whole menu inside the 800 × 480 map, shifting it left or up at an edge. Number the visible cards consecutively in §4 roster order, left to right across each row. Print that number on the card. Its key builds the displayed tower on the selected tile at the quoted price. With just the starting trio and War Banner unlocked, open the menu on a free tile with 90 gold. Keys 5 and 6 leave the menu, tile and wallet unchanged. Key 4 builds War Banner and leaves 0 gold.
- **Tower menu** (occupied tile): Upgrade `U`; at level 3, Mastery A `Q` and Mastery B `E` with name and cost; Fuse `M`; Targeting `T`; Sell `S` with the current refund from §5.1. For a tower with adjustable targeting, each press of T or click on the Targeting row advances one mode and leaves the menu open. A fresh Ballista starts on First. Four presses or four clicks show Last, Strongest, Nearest, then First. Options that cannot be used are shown locked with the reason.
- **Fusion**: `M` highlights every eligible partner on the grid with the result's name above it. Scan north, east, south, west from the selected tower, skipping ineligible tiles. The first eligible partner is selected in yellow. Right or Down advances one eligible partner, Left or Up goes back one, and both directions wrap. Click a partner, or select the current one with Enter; Esc or right-click cancels. Selecting a partner opens a confirmation showing the hybrid stats, fee, surviving tile and both parents' levels and masteries, marking what is kept or consumed. Confirm by click or Enter, including for a single partner. Keyboard-only fixture (release candidate) at 1000 × 480: start a Mill Stream countdown with 465 gold. Use arrows, Enter and the menu keys to build a Ballista at (0,2) and a Tesla at (1,2), then select and upgrade each to level 3. Reopen the Ballista’s menu, press M, select the Tesla and confirm. Check for a Railgun and map cursor at (0,2), a free (1,2) and zero gold.
- **Partner selection fixture.** On Mill Stream, select a level-3 Ballista at (7,4) between a level-3 Tesla Coil to the east at (8,4) and a level-3 Bombard to the west at (6,4). Press M: Tesla Coil (Railgun). Press Right: Bombard (Siege Engine). Press Down: Tesla Coil. Press Left: Bombard. Press Up: Tesla Coil. Enter opens the Railgun confirmation.
- **Choice screens** (difficulty, doors, spoils, blueprints, camp): cards with icon, title and text; keys 1–4 choose, `S` skips where allowed, `R` rerolls at camp, Enter continues. Doors show the map thumbnail. Camp shows shards and prices. Keys 1–3 always select the corresponding offer slot. Sold and Empty cards keep their numbers and are disabled. Key 4 selects Mend, R selects Reroll, and Enter activates the visible Continue button to leave camp. On spoils the visible Skip button shows its shard gain and responds to S. Each enabled card or button accepts a click.
- **Choice controls fixture.** Start two copies at Knight/Calm floor-1 spoils on seed 0, with the starting trio, all blueprints missing, a clean clear, 200 eligible gold and zero shards carried into settlement. Use only clicks in one copy and only keys in the other. Choose Skip (S), buy camp slot 1 (1), try its Sold card again, then choose Continue (Enter). Require the same doors for floor 2, the same accepted choice records and shard balances of 12 at spoils, 17 after Skip and 3 after either attempt on slot 1. From a fresh copy of that 17-shard camp, click Mend or press 4. Require 11 shards, 24 lives from 20, and the next Mend price of 9.
- **Result**: outcome, floors, difficulty, effective seed, score breakdown, relics, the climb high-score table, Back to title. In a live session use the §5.6 top-ten qualification and name prompt. For a qualifying result, Enter submits the name once and places focus on Back to title. For a nonqualifying result, Back to title has initial focus. Press Enter on that button in a separate keypress to return to title. Run both paths using only the keyboard. At 1000 × 480 verify the prompt, forward/backward traversal of a three-group preview, a full relic inventory and all six build choices on the nearest buildable tile to each map corner. Check clamping separately with menu anchors at all four extreme map pixels.

## 9. Delivery plan

Builders: coding agents write and test the code in packs of 10–40 minutes each; an image model paints maps and sprite sheets (about 15 minutes per map including the tile check); the five music tracks are already generated and need trimming into loops. Each deliverable gets at most three independent scoring rounds. It passes when all dimensions reach 8. At M2 the lead sets the last permissible rules cut. Subtract the measured time for one full headless rerun and the reserved human-test window from the M4 content-lock time. Include time for required supplemental seeds and paired forks in the rerun allowance. Use the earlier of that deadline and M3 close. At the rules cutoff freeze the candidate.

**Release checks (release candidate).** Four combat checks are mandatory on the release build: matching Swing and headless input replays (§4.3), both Warden terminal outcomes (§1), exactly-once settlement (§5.2), and a legal, affordable win through all six summit waves (§11.2 test 5). At M2 tag the build passing all four as the combat checkpoint and retain its four ledgers.

Run the smoke and progression gate on the selected build, including when selecting the fallback. Hash the release bundle containing the tested game and served browser output. From a fresh score table, use the shipping interface to go from title through climb difficulty, doors, battle, spoils and camp. Continue the same run across every act transition, win the summit, enter a qualifying name, return to title, and restart to verify the saved score. Check mouse and keyboard input and the browser music fallback during this run. The sixth mandatory check is the §11.2 test 1 difficulty ladder. Record the tested bundle hash and candidate manifest digest on all six records: the four combat ledgers, the smoke and progression record and the ladder result. Tag the first bundle that passes all six as the release fallback. Retain that bundle, its served output and all six records. Ship only a hash with six passes.

Record each gate as **passed**, **failed** or **insufficient evidence**. A measured breach of a pass condition is failed. Use insufficient evidence for incomplete coverage, samples or runs. List sparse option rows individually by option or Standard carrier, with their denominators and any completed forks.

| Milestone | When | Content |
|---|---|---|
| M1 | 3 Dec, first gate | One deterministic playable floor on Mill Stream from countdown to spoils. Replay the same §4.3 command record through the headless and Swing loops and match the event ledger, including both 2× call-boundary fixtures. |
| M2 | 3 Dec, second gate | Play all six fixed summit waves headlessly. Exercise route index 0, the Warden transition, both terminal outcomes and exactly-once rewards. Bring the ten-floor headless loop to this gate. Exercise the affordable summit win and tag the combat checkpoint when its four combat ledgers pass. Freeze the §11 baseline and time one full main-cohort batch on the release machine: both players, all three difficulties and seeds 0–199 (1,200 runs). Record elapsed time, the reserved human-test window and the resulting rules cutoff. |
| M3 | 3 Dec evening to 4 Dec midday | Integrate the full ten-floor loop, seven biome tile maps, inventories, art, screens and looped audio. Run the full seed suite on the integrated candidate. Book the project owner and one group member as the two human testers for the reserved window. Record content cuts by the cutoff set at M2. Run the shipping-interface gate as soon as a bundle passes all four combat checks. At M3 close record the release fallback hash or record that no fallback has qualified. |
| M4 | 4 Dec before evening content lock | Close the human timing window and record each §11 gate and sparse option row with its §9 status. The lead builds with the existing `build-web.sh` and serves the output. Select the integrated build when all six mandatory checks pass on its hash. Use the qualified fallback if the difficulty ladder fails or any of the six checks lacks a pass. When selecting the fallback, serve its retained output, verify the four combat passes and ladder pass for its hash, and rerun the shipping-interface gate on that hash. If neither build qualifies, record the release as blocked. Record the selected hash, its evidence and any remaining balance or art gates. |
| M5 | 5 Dec | Ship the qualified build selected at M4 and its documentation. For a release fix, rerun the four combat checks, the smoke and progression gate, the difficulty ladder and any other affected acceptance checks on the fixed hash. If selecting the qualified release fallback instead, run the smoke and progression gate on that selection and verify its four matching combat ledgers and ladder pass. Ship the selected hash only after all six mandatory checks pass. |

If the schedule slips, first cut the Champions and Fog omens, then the Siege Engine and Cryo Mortar recipes, then the painted backgrounds for Old Crossroads, Twin Passes and Caldera Fork. Those three maps ship on program-drawn biome tiles. All seven map files ship. Record cuts in the rules, offer pools, previews and balance-report manifest for that build. Removing an omen or recipe versions the candidate manifest. Regenerate the affected draw vectors, rerun the full main cohort and affected paired forks, and re-time the release candidate to §11.2 test 6 within the reserved rerun and human-test windows. Keep the frozen reference values for retained actions. At cutoff record unfinished reruns or timing trials as insufficient evidence and retain any measured failures.

## 10. What is new compared with the campaign

| Area | Campaign | Tower Climb |
|---|---|---|
| Maps | one map, one lane | seven maps in three biomes and a summit; merging, forking, parallel and spiral lanes |
| Enemies | Grunt, Runner, Tank, Boss | thirteen types with healing, shields, phasing, splitting, summoning and tower freezing |
| Towers | Arrow, Cannon, Ice | Ballista, Tesla Coil, Chill Beacon and three blueprints |
| Upgrades | three levels | three levels, then one of two masteries |
| Fusion | two equal level-3 towers make an Elite | six recipes between different towers |
| Economy | gold | gold per floor, shards per run, early-call bonus, spoils, camp, doors with omens |
| Difficulty | fixed | three difficulties and optional omens |
| Music | one track | five tracks by place |

## 11. Balance targets

The [balance report](climb-balance-report.md) records measured win rates and timings, option verdicts, observed ledgers and release-gate status for each tested build.

### 11.1 Repeatable players and seeds

**Candidate manifest.** The runner hashes [balance/pack-d3/stat-manifests/release-candidate.tsv](../balance/pack-d3/stat-manifests/release-candidate.tsv). Its SHA-256 is `94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123`. The candidate ledger uses the fixture label `release candidate` and rules identifier `v2.9`. These identify the simulation inputs independently of this document’s revision. From the repository root, verify the file with:

```sh
printf '%s  %s\n' 94baf19972675a98221d6588b98610635563b165df10d874643db1823ba6a123 balance/pack-d3/stat-manifests/release-candidate.tsv | shasum -a 256 -c -
```

Before tuning any game value, publish and freeze the v2.8 baseline rules and original stat manifest, the scripts, their numeric action-value table, the ordered random-draw inputs and the seed list. Record their versions or digests with each run. Use these archived v2.8 inputs:

| Input | Artifact | SHA-256 of the file |
|---|---|---|
| Original stat manifest | [v2.8-baseline.tsv](../balance/pack-d/stat-manifests/v2.8-baseline.tsv) | `f35f2ead8b3979b8596e73114f07715091802734777aa44099a8028a3dfa8f43` |
| Action-value table | [reference.tsv](../balance/pack-d/reference.tsv) | `6bf17baa9abb7dd8aa4db94e3f65ccc22669adb1897cf42617bc0c7863bd8055` |
| Support-value table | [support.tsv](../balance/pack-d/support.tsv) | `8bb76b8a2736d808ae05267cdd5be4fe318a1bb617ca7e6d0d70c67dc12278cd` |
| Archive containing the reference-player classes | [combat-checkpoint.jar](../balance/pack-d/combat-checkpoint.jar) | `05d56a4002947ae4f827f861bbff16cc7c3eacc0e5fc3badf99ca154025e785a` |

The archived policy digest is `37cb756b00ce09264a70c399eaef81af28d99b2222e297d28395aafa0ada09ca`. To reproduce it, hash the concatenated class-file bytes from `towerdefense/climb/sim/` in this order: FrozenTable, FrozenSupport, ShopPolicy, BoardValue, WaveValues, ShopMove, RoadFootprints, ScreenPolicy. Record the running build’s policy digest on its own ledger.

The main cohort is the integers 0 through 199 inclusive, reused for each difficulty and player. Swing and headless runs accept the same `--climb-seed <signed-long>` argument, parsed as a signed decimal Java `long`. Without the override, generate one seed when creating the run. Store the effective seed in the replay header and the result, including on defeat. Replay uses its recorded seed. For a launch check, start each interface with `--climb-seed -1`, replay the same commands and require matching ledgers and the seed −1 in both records. Use the override for the human timing seeds in §11.2.

Give each screen visit or wave its own `java.util.Random`. Pack floor, stream and draw set into `fields`. Mix all 64 bits of the signed run seed first, combine that result with the fields by XOR, then mix again to seed `Random`.

```java
static long mix64(long z) {
    z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
    z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
    return z ^ (z >>> 31);
}

static Random climbRandom(long runSeed, int floor, int stream, int drawSet) {
    long fields = ((long) floor * 8 + stream) * 32 + drawSet;
    return new Random(mix64(mix64(runSeed) ^ fields));
}
```

Both multiplies wrap modulo 2^64 and each shift is unsigned. Stream IDs in order are doors 0, patterns 1, spoils 2, blueprint pick 3 and camp 4. Here drawSet is the wave number for patterns, zero otherwise; camp rerolls continue the visit’s stream. Draw by slot from candidates in document order using `nextInt(sum of integer weights)` and cumulative half-open bands. Equal weights are 1. For the ordinary three doors, draw the two non-Calm omens, then assign maps uniformly in slot order. Redraw the complete three-map assignment until both maps appear where required. With Cartographer, continue the same stream after accepting those three doors. Draw one omen from the remaining pool, then one map uniformly for slot 4. Keep the ordinary map draw even on the one-map summit. Candidate fixture: on seed 0, floor 2, the first three doors in both runs are Old Crossroads/Calm, Mill Stream/Horde and Mill Stream/Champions. The fourth is Mill Stream/Swift. For a pattern draw, remove the preceding pattern before indexing the remaining unlocked patterns in document order. Freeze the v2.8 draw vectors for every stream with the scripts. For run seed 0, floor 1, pattern stream 1, the regression vectors are:

| Wave | Packed fields | Mixed seed (hex) | First `nextInt(2)` | Pattern |
|---|---:|---|---:|---:|
| 2 | 290 | `44D2C0FDE808A02D` | 0 | 2 |
| 3 | 291 | `160C503823F39CE0` | 1 | 3 |
| 4 | 292 | `94358CDB8B1213EB` | 1 | 2 |

Freeze these first-draw vectors for run seed 0 with ordinary eligible pools and all six non-Calm omens. For the camp blueprint coin, draw 0 offers a blueprint and draw 1 offers a relic.

| Screen | Floor | Packed fields | Mixed seed (hex) | Bound | Draw | First choice |
|---|---:|---:|---|---:|---:|---|
| Doors | 1 | 256 | `F82A6F1D1144170D` | 6 | 5 | Champions |
| Spoils | 1 | 320 | `12CD58060F6FAF0D` | 100 | 53 | Common rarity |
| Blueprint pick, all three missing | 3 | 864 | `972C377D09AD0F88` | 3 | 2 | War Banner |
| Camp, a blueprint missing | 1 | 384 | `8D8A7784D088EFC5` | 2 | 0 | Blueprint offer in slot 1 |

High-bit seed fixture: use the same floor-1 door fields (256) for both seeds below. Require the listed seed passed to `Random` and the first two omen draws, in order, with bounds 6 and 5. The sequences must differ.

| Run seed (decimal) | Mixed run seed (hex) | Seed passed to Random (hex) | Omen draws |
|---:|---|---|---|
| 0 | `0000000000000000` | `F82A6F1D1144170D` | 5, 0 |
| 72057594037927936 (2^56) | `744030A1A84C6AB6` | `1F0AB903BADE96C0` | 4, 1 |

Run the floor-1 generator on seeds 0–199. Require all eight legal four-wave sequences: wave 1 is fixed, and each of the next three draws has two eligible patterns. A repeated seed and action list must reproduce every spawn, purchase, damage event, escape and award at the same tick. Keep the reference policy and its values fixed while tuning the game.

**Action-value table.** Generate the numeric table once using the following headless reference fixture (v2.8 baseline) and the untuned stats. This fixture is a straight test lane from (0,5) to (19,5), with a level-3 Ballista at (10,4). For each candidate state, place it already built at (9,4), ready at tick zero. Include all three levels, both masteries, all hybrids and each legal Standard carrier/mastery. Use each state’s legal default targeting from §§4–4.2, Knight/Calm, base HP, ordinary starting shields, no relics and the §4.3 tick order. For each of the nine regular columns in §3 roster order, spawn ten of that type at its listed interval, starting at 0 s. Give this test lane unlimited lives and run to clearance, allowing all escapes. Score each enemy or child by the fraction of its initial HP plus shield removed at death or escape, clamped to [0,1], times its table gold. Add any Tithe earned. A kill contributes its full table gold. The cell value is that total less the total for the companion Ballista alone. Record the table at full precision. Children enter through their parent. For a standalone support with no attack use its listed aura footprint. In all fixtures the baseline companion uses default First.

Venom targeting fixture: on the same straight test lane, put two solid, unpoisoned enemies at (9,5) and (11,5). Before either is hit, check the candidate’s first target from (9,4). An ordinary level-3 Venom Spire doses the nearer enemy at (9,5). Repeat with a level-3 Venom Standard. Its default First doses (11,5), which has less distance left to the base.

Add a boss column for each of the four bosses, using the same lane, companion, tower states and subtraction. Spawn the named boss alone at tick 0 with its listed Knight/Calm base HP and abilities. Run until the boss dies or escapes. Its summons use its listed floor and final wave and participate normally. Score the boss in HP percentage points: 100 on death, otherwise `100 × (max HP − HP at escape) / max HP`. Score the named boss only. This gives the Warden a purchase value even with its zero gold bounty. Publish the regular and boss columns, ledgers for one regular and one boss column, and the ranking fixture below with the frozen policy before tuning.

On an ordinary wave, weight the regular columns by their shares of scheduled regular enemies by **count**. On every boss wave, give the named boss column 50 % of the weight and divide the remaining 50 % among the scheduled regulars in those same count shares. On summit wave 6 this gives 50 % Warden and 50 % Imp. The 90 scheduled Imps have 75 HP each on Knight/Calm. Summoned Wraiths have 475 HP each and enter through the Warden’s ability. Value continuous slow and vulnerability together by road centre as described below. For a tower’s other effects at a given tile, multiply its weighted value by the number of unique road centres in its footprint. For aimed weapons count centres in the acquisition disk, or the acquisition annulus for Bombard and Cryo Mortar, including both range boundaries. For Railgun placement, add the forward-ray credit below to this count. Use the damage disk for Frostbite Spire and the slow aura disk for Chill Beacon. Apply range bonuses and Fog as in battle. A Banner has zero direct road value. Credit its effects through its receivers. A Standard uses its carrier’s footprint and earns its projected Banner credit through receivers. For a Standard’s carrier, subtract the plain level-3 Banner column value from the Standard column value before multiplying by its footprint. This leaves the carrier’s own speed bonus in its value.

For the reference table, use the same straight lane, companion, enemy columns and scoring to price each attainable pair of continuous slow and vulnerability strengths. Put a support-only aura at the candidate site with the level-1 Beacon’s fixed calibration radius of 2 tiles. Record its gain over the companion alone for each pair, including ordinary speed and zero vulnerability as the zero-value pair. Apply the fixture enemy’s usual immunities. For each state that supplies these effects (Chill Beacon, its Standard, or Frostbite Spire), also score the state with just its continuous slow and vulnerability disabled. Use this latter column for its other effects, including pulses, aura damage and the usual Standard adjustment. Freeze both sets of columns with the action table.

At each unique road centre, find the lowest speed factor and the highest extra damage taken among covering sources, using their actual board radii. For an uncovered centre use ordinary speed and zero vulnerability. Credit the weighted support column for that pair once at that centre. An action gains the sum of the after-minus-before values over affected centres. This also handles partial overlap, upgrades, and different towers supplying the strongest slow and vulnerability.

Credit Banner speed once per receiving tower with a timed attack. Among the active auras covering it, use the strongest effective speed percentage and the plain Banner column for that source’s level, weighted as above. Multiply by the receiver’s road count. For Gilded Banner scale the plain value by the effective percentage divided by the listed percentage. For a Standard receiver, credit only the share of the winning speed percentage above its built-in 30 %: multiply that aura value by the positive excess divided by the winning percentage, or zero when the built-in bonus is at least as strong. A tie between sources goes to the older creation ID.

Value War Drums through the receiver’s actual extended footprint, applying the §4.1 bonus once to eligible footprints. Value Tithe separately for each eligible covered attacker: add its road count times the difference between the Tithe and plain level-3 Banner columns, once per receiver, even when another Banner supplies the speed. These two mastery effects remain available when their speed aura ties a neighbour’s.

Recompute the sum over the board before and after each candidate action, including both consumed parents and the chosen fusion site. The difference is the estimated gain. This table ranks actions for the bot; actual damage and rewards always come from the combat rules.

For a Railgun, cast a forward ray from the site through each unique road centre in its effective acquisition disk, ending at the map edge as in combat. For each ray count the unique road centres outside that disk within 0.4 tile of the ray segment. Add the arithmetic mean of those counts to the in-disk count. With an empty disk the credit is zero. Use this adjusted road count wherever the policy values that Railgun. In combat only targets in the disk can initiate a shot.

Railgun two-site fixture: compare unmodified Railguns on Old Crossroads at (7,11) and (0,7). Each 4.5-tile disk contains three road centres. The first site has two additional centre hits summed across its three rays, the second has zero. Require placement counts of `3 + 2/3` and `3`. With the same positive column value, fee and other board effects, the competent player ranks (7,11) first. An aligned target outside acquisition can still be hit by an actual shot aimed inside the disk.

Two-Beacon fixture: on the straight lane at `y=5`, compare an ordinary level-1 Chill Beacon at `(9,4)` with the same board after adding another at `(9,6)`. On every covered centre the speed factor stays 0.75 and extra damage taken stays +10 %. Require zero marginal support value for the second Beacon.

Two-Banner fixture: one ordinary Ballista in range of two ordinary level-3 Banners, with no other attackers or relics. Compare the board before and after placing the second Banner. The receiver stays at +30 % speed, its interval stays at 51 ticks, and the second Banner adds zero speed value.

Purchase-ranking fixture (release candidate, frozen column values): use Knight/Calm Spire Gate, 45 gold, one level-3 Ballista at (8,4) and no relics. Compare its two 45-gold masteries. Exercise the ranking calculation with fixed test inputs for board-value gains after the footprint calculation. For Siege Bolt use 8 against Imp and 2 against Warden. For Repeater use 4 and 10 respectively. Using only the Imp column ranks Siege Bolt first (8/45 versus 4/45). Wave 6 must rank Repeater first: Siege Bolt averages 5 and Repeater 7, so 7/45 exceeds 5/45. Publish both expected orders with the fixture. Separately publish the two rankings for this position using the frozen table and current mastery fees, with each column contribution and its weight. At (8,4) the footprint contains 17 road centres. Subtract the ordinary level-3 Ballista row from each mastery row in the frozen table. The Imp deltas are both zero. The Warden deltas per centre are 3.8222222222222193 for Siege Bolt and 2.1866666666665537 for Repeater. Imp alone gives a tie, won by Siege Bolt. For wave 6 multiply each Warden delta by 17 and by its 0.5 weight, then divide by 45 gold. The expected gains per gold are 0.7220 and 0.4130 respectively.

- **Naive player.** Every countdown, repeatedly build the cheapest affordable unlocked attacking tower. Place it on the free tile with the highest unique-road count in its firing footprint. Use tower roster order, then lower row, then lower column for ties. End building if there is no legal purchase. Take door 1 and the first card of each free pick (skip an empty spoils offer). Buy nothing at camp, let each countdown expire and keep default targeting.
- **Competent opening.** At the start of each floor queue one Ballista per lane in file order, then from floor 2 one Chill Beacon per lane in the same order. Each placement maximises the count of that lane's distinct road centres inside its range. Ties take lower row, then column. Use a separate free tile for each entry. If short of gold, resume the queue next countdown. Skip an entry only when there is no legal site.
- **Competent spending.** After the opening, each countdown enumerate every legal affordable build, upgrade, mastery and ordered fusion on every eligible tile. Take the greatest positive estimated gain per gold. A positive zero-cost action precedes paid actions, highest gain first. Break ties by build, upgrade, mastery, fusion, then §4 roster/recipe order, mastery A before B, destination row/column, partner row/column. Repeat until no positive legal action remains. Keep default targeting. Both players shop at the opening of each countdown, before its first simulation step (countdown tick 0). Drain each accepted purchase separately in order, then choose again at the same run tick. When the preceding wave on that floor had no leak, the competent player drains CALL after its last purchase decision at that same tick. On the first wave and after a leak it waits for automatic start.
- **Command fixture (release candidate).** On Knight/Calm Mill Stream, stage a competent player before wave 2 with a leak-free preceding wave, pattern 3, an empty board, its opening queue complete, the starter roster, 60 gold and no relics. At countdown tick 0 require BUILD Ballista at (14,3), then CALL at the same run tick. The wallet reads 60, 0, 15 before any combat step. For the reserved Early Bird comparison in §11.2 test 3, stage the first countdown of the next floor on Mill Stream with the same 60-gold setup and the fresh opening queue. Both branches buy the Ballista at tick 0. Both call at elapsed tick 600, with 10 seconds remaining. The post-call wallets are 60 with Early Bird and 30 without it.
- **Competent choices.** At 12 or more lives choose the highest printed guaranteed door bonus, breaking ties by slot. Otherwise take Calm. Track tower builds by type over the run. For spoils prefer a relic for the most-built type (roster order on a type tie), then a boss relic, a rare, an economy relic (Quartermaster, Scrap Dealer, Early Bird, Ember Purse, Apprentice, Master Smith), then the first eligible card. Use slot order within a priority. Take the first missing blueprint offered. At camp buy the affordable blueprint first, then Mend while lives are at most 10 and Mend is affordable, then affordable relics in spoils priority order. Leave when no such purchase remains. Neither script rerolls. Both scripts accept the fixed blueprint compensation.

**Supplemental decision coverage.** The naive player takes Calm, and Champions’ guaranteed +2 ranks below the other non-Calm offers for the competent player. Run these checks separately from both main players’ win rates and option adoption counts.

- Follow the competent Knight policy up to its first Champions offer. Copy the pre-choice state and random streams. Take Champions in one branch and the offered Calm door in the other, then use the competent policy in both. Use seed 0 for the same-map comparison: both doors on floor 1 lead to Mill Stream. Record each door and map, waves, Champion spawns and kills, floor outcome and shard ledger. At clearance require the Champions door’s +2 and its kill award of `min(Champion kills, 3)` as separate raw entries. Calm gives zero for both. Also exercise settlement with four Champion kills: the kill award is +3.
- At camp use the floor-1 seed-0 stream, all blueprints missing, the starting trio unlocked, no relics and 17 shards. Buy the blueprint in slot 1 for 14, then reroll once for 3. The wallet reads 17, 3, then 0. Slot 1 stays sold with its original purchase. Slots 2 and 3 are redrawn from their legal pools. Record each slot’s item and status before purchase, after purchase and after reroll, both charges and the wallet at each step. Replay from the same state and match the offers and transactions.

### 11.2 Balance report acceptance

**Fixture label: release candidate.** Generate expected values from the candidate manifest before collecting the ledgers. The worked arithmetic here uses the release-candidate stat manifest identified in the fixture labels above. Keep the published win-rate, sample-size and timing requirements fixed.

1. **Difficulty.** Run the frozen players on the main cohort. Naive Knight must win fewer than 5% with median floor reached 4–6. Competent win rates must be 75–90% on Squire, 40–65% on Knight and 10–30% on Warlord. Publish seed, outcome, floor reached and tick totals, plus the tuning change list. Rerunning the candidate must reproduce the same rows.
2. **Options.** For every blueprint tower, mastery, hybrid and relic, partition distinct competent Knight runs with a legal, affordable opportunity into takers (take it at least once) and decliners (never take it). Count runs and wins in each group. For tower actions, enumerate all legal affordable choices on countdown entry and again after each purchase, including the final decision to stop. Count an enumerated option before filtering on gain or choosing the opening move. For relics, count the free spoils cards at the pick and the affordable unsold camp relics at the shop decision. Camp purchases only spend shards, so later choices at the same visit cannot add an eligible relic to that initial set. Use these same decision points and affordability checks to locate the first fork in test 3. Fixture: two eligible adjacent level-3 parents first have the 60-gold fusion fee when a final-wave bounty raises 58 gold to 60. For that board the fusion adds zero eligible runs and creates no fork. If the same balance is available at a countdown decision, count the opportunity once for the run, even if the policy buys something else. Count a tower when built, a mastery when bought, a hybrid when fused and a relic when acquired. Give each of the five Standard carriers its own row: Ballista, Tesla Coil, Chill Beacon, Bombard and Venom Spire. For each, count distinct eligible runs, runs fusing that carrier, and wins in each group. Apply both referral rules below separately to each carrier. Keep an aggregate Standard row for summary, counting each run once per group. Also tabulate the three starting towers separately. Measure adoption among at least 30 eligible **winning** runs. Adoption outside the inclusive 10–80% band triggers test 3. Its verdict comes from the paired outcomes. For example, 25 takes in 30 eligible wins (83⅓%) send the option to paired testing. Independently, refer the option to test 3 whenever each group has at least 30 eligible runs (wins and losses) and the absolute gap between their win rates is at least 20 percentage points. For example, 10 wins among 100 takers and 80 among 100 decliners give 10/90 ≈ 11.1% adoption among winners, but a 70-point win-rate gap triggers the paired test. For sparse options extend the option counts with preregistered seeds 200–2199 in ascending order until there are 30 eligible wins and both groups have 30 eligible runs, or the list ends. Report main and supplemental counts separately and check both referral rules on the main cohort and again on the expanded counts. Keep the main difficulty rates separate. Report insufficient evidence for each screen whose denominator is still short, naming the option and group. A referral from either screen still goes to test 3.
3. **Disputed choices.** For every option referred by either screen or suspected dominant or useless choice, preregister the alternate action, placements, tie-breaks and use actions for both branches before running any fork. Use the best legal alternative under the frozen policy (the other mastery, the unfused parents, another card, or saving the gold if needed). Take the first 30 distinct eligible seeds in ascending order from the main cohort, then the supplemental list as needed. Fork at the first affordable opportunity from identical state and random inputs. Force one choice in each branch. A branch that declines a purchase holds that action across the board through the end of the next wave it plays. Identify a build by tower type, an upgrade by type and destination level, a mastery by tower type and named mastery, a fusion by recipe (and carrier for a Standard), and a shop purchase by item. The hold covers all sites, either parent order and all offer slots for that action. Lift it when that wave clears. Declining a free spoils relic also holds that relic’s item ID in every slot of the immediately following camp. The hold branch enters and plays the next wave without that relic.

   Spoils fixture: at Knight floor-1 spoils on seed 17, give the competent branch all blueprints, an empty relic inventory and 40 shards. Decline Whetstone and take Quartermaster. Camp slot 3 offers Whetstone for 8. The branch leaves it unsold with 17 shards after its other purchases and still lacks Whetstone when floor 2 wave 1 clears.

   Two-site fixture: in a nonfinal countdown give the branch two unmastered level-3 Ballistas and 45 gold for Siege Bolt. Decline Siege Bolt at one site and attempt it at the other. The hold blocks it there during the countdown and the ensuing wave. At the next countdown it is legal again. Repeat with two legal Ballista–Banner pairs and the 60-gold fusion fee: declining a Ballista Standard blocks the other pair in either parent order for the same interval.

   For transaction relics preregister the first legal opportunity, the transaction, its funding and its fallback if unaffordable. Exercise the same transaction in both branches at their actual prices. For Scrap Dealer, in the first later countdown with an ordinary fully paid level-1 attacker from a previous wave and a free replacement site, sell it and redeploy the same type. Choose the lowest row then column for the sale and the best other free site by that type’s footprint, then row and column. Check each branch’s ability to fund the replacement before selling. Record an unaffordable action as a hold. For Quartermaster use the first build of a floor. For Early Bird reserve the countdown in both branches: finish the policy’s countdown purchases, then call at exactly half time and record each branch’s payment. For Ember Purse compare the next floor settlement. For Apprentice and Master Smith preregister the first legal mastery or fusion, including the site, parents where applicable, and the purchase or hold at each branch’s price. Resume the frozen policy around these scripted actions. Report use opportunities and actual uses; a relic with no exercised use in the forks has insufficient evidence.

   For Tithe, fork at the first affordable mastery opportunity on a plain level-3 Banner. Buy Tithe in one branch and retain the plain Banner in the other. Keep both tested Banners on their original tiles in those states through the floor. Apply the usual board-wide purchase hold to the declined action and record the actual fee and credited kills from the tested mastery. In the economic comparison count its fee as spend and deduct 1 gold per kill credited to that specific Banner under §4.1. For example, let two active Tithe Banners cover a Ballista that kills one ordinary Knight/Calm Goblin. The wallet gains 5 gold (4 bounty and 1 Tithe). The older Banner records one credited kill and the newer records zero. Against the ordinary 40-gold mastery fee, the tested Banner’s net spend for that transaction is 39 if it is the older one and 40 if it is the newer one. For the break-even fixtures, keep all other transactions equal. Require a net gold gain of zero after 40 credited kills at the ordinary 40-gold fee and after 20 at the 20-gold Apprentice fee. At 50 credited kills require gains of 10 and 30 gold respectively.

   Include losses. For each pair compare, in order, win over loss, higher floor reached, more waves cleared over the run, fewer leak events, then more remaining lives. The first difference decides the gameplay outcome. If all five match, record a gameplay tie. Publish each branch’s actions, spend and terminal outcomes, and give separate counts for run-win reversals, other gameplay decisions and spend-only decisions.

   For combat options, each branch must win the gameplay comparison on at least three distinct seeds among the 30 pairs. Spending can explain a gameplay tie but supplies zero gameplay wins. For example, if one branch alone wins six runs and the other spends less on the remaining 24 gameplay ties, gameplay wins are 6–0 and spend-only decisions are 0–24. The combat option fails.

   Give the six transaction relics above and the Tithe mastery an economic verdict. Count gameplay wins first. On a gameplay tie prefer lower net spend since the fork, comparing shards first, then gold. Deduct refunds and proceeds of the scripted transaction, including an early-call payment or shard settlement, once in the currency received. A complete tie counts for neither branch. Require an exercised use and at least three distinct seed decisions for each branch among the 30 pairs, including economic tie-breaks. In both verdicts the branches’ total run wins may differ by at most six. A larger gap fails regardless of spend. For example, 27–0 run-win reversals and 0–3 spend-only decisions fail the cap, as do 30–0 run-win reversals. Apply the verdict independently of adoption. With fewer than 30 eligible forks, report insufficient evidence for that option and give its fork count. With 30 forks and a failed test, revise and retest while the rules-cut window is open. Apply the §9 release decision at cutoff.

4. **HP and kill traces.** Run Knight/Calm fixture seed 0 on Mill Stream and 1 on Old Crossroads from a fresh floor 1, patterns 1, 3, 1, 2. Run seed 0 on Frozen Lake and 1 on Twin Passes from floor 5, patterns 1, 2, 1, 2, 4. For the standalone floor-5 fixtures start with Knight's 20 lives, ordinary floor gold (665), the starting trio, no relics and zero shards. Use the competent policy. These fixed map/pattern inputs are separate from the random cohort. Log by tick or event: spawn ID and lane, purchases and running wallet, tower coordinates, target IDs, range entry/exit, attacks and impacts, HP/shield changes and refills, leak HP and lives. Pass if both opening maps clear with wave 1 leak-free, each middle floor clears with at least one wave-5 Shieldbearer killed, purchases are legal, and a replay reproduces the ledger. Arithmetic checks: four opening Ballistas give 94.55 raw single-target DPS against 68.75 incoming Goblin HP/s; one 55-HP Goblin takes three separate 26-damage hits. At one victim per bolt the towers supply `4 / 1.1 = 3.64` bolts/s to two decimals, while the spawn train needs `3 / 0.8 = 3.75` hits/s. The leak-free check therefore uses actual pierce, time in range and the finite train. Match a killed wave-5 Shieldbearer’s spawn ID to its death in each floor-5 ledger. Its max HP is 568 and its initial shield is 262. With the starting trio, the death row shows 0 HP and 0 shield. Eight unmodified 104-damage level-3 Ballista hits suffice with no refill.

   Require two additional Knight/Calm boss fixtures with ordinary stats. On floor 9 wave 4, kill the Colossus. The normal Blob has `round(180 × 2.12 × 1.30) = 496` HP. On the next tick require two Blobs at 1,488 HP each at their parent’s death position on its lane. Kill each Blob and check its two 496-HP Bloblings on the following tick. The family’s combined max HP is `4,800 + 2 × 1,488 + 4 × 496 = 9,760`. In a separate floor-6 Giant fixture, count spawn as tick 0. Set up the state immediately before the first pulse on tick 420 on Frozen Lake, with the Giant at `(12.5,1)` and Ballista Standards at `(11,3)` and `(10,2)`. Their centre distances are 2.5 and √7.25 tiles. Only the first freezes. Its clock and projected aura are suspended for 150 ticks, from 420 through 569 inclusive, and resume on tick 570. Record both towers’ states at the pulse and thaw.

5. **Summit.** Recalculate §11.3 from the candidate manifest, then run the complete six-wave Spire Gate on Knight/Calm fixture seed 0 with 20 lives, all three blueprints, no relics, ordinary starting gold and the two actual routes. Record and replay one legal winning purchase and input sequence, which may be hand-authored. Keep every escort, split, summon, shield, phase, projectile and gate event active. Include all fields from test 4, plus Warden HP at every tower range entry/exit, phase change and death position. Pass only on a kill on route index 0 with affordable purchases, balanced cash ledger, a single final award and an identical replay. Also publish the full summit from the lowest-numbered **main-cohort** competent Knight win with its actual door, relics, lives and spending. Include terminal fixtures for an ordinary spawn gap, a pending birth, Warden kill plus lethal ordinary escape on the same tick, and a living Warden crossing the gate. Check the §4.3 Warden-first Chain Reaction fixture and the §5.6 Imp victory credit and summoned-Wraith wallet fixtures before scoring the win. For the placement check, use seed 0 in an isolated Warden fixture with Railguns at (8,4) and (10,4), Brittle at (7,4), level-3 Venom at (11,4) and level-1 Ballista at (12,3). Replay on index 0 and again with only the test route overridden to index 1. At exactly six tiles travelled, read the Warden’s position from the recorded movement, splitting a step at the corner if necessary. Require (6,1) on index 0 and (6,10) on index 1. From the Railgun at (8,4) the distances are √13 and √40 tiles respectively. Only the index-0 position is inside its 4.5-tile acquisition disk. Report shots, damage by source, death position or HP at escape on each route. The two ledgers must reproduce at the game tick rate. Only the full-wave run with the normal route counts toward the summit win.
6. **Time.** Compute the simulated active combat median separately for each policy’s main-cohort Knight wins. Apply the 30-minute ceiling at 1× to the competent policy. Use each winning run’s total combat ticks divided by 3,600 for minutes. For example, competent wins of 72,000 and 108,000 ticks give a gate median of 25 minutes. A naive win of 36,000 ticks gives 10 minutes in the naive row. Report combat per floor. Before content lock time human Knight attempts starting with seeds 0 and 1, then use successive seeds until at least two distinct seeds have completed winning timings or the reserved window closes. Keep every attempt in the report. Let players use 2× freely. Record non-overlapping wall-clock countdown/build, active combat, choice-screen and pause time by floor and log speed changes. Time from entering difficulty selection through the result, assigning transitions to the incoming screen. Pass with at least two completed wins on distinct seeds and a median total of **all won** runs, including pauses, of 25–35 minutes. For each of the same won runs, sum wall-clock time on difficulty, doors, spoils, blueprints and camp across all floors. Require the median of those per-run sums to be **8–12 minutes**, inclusive, as well as the 25–35 minute total. With fewer than two winning seeds, record insufficient evidence for the human timing test. Use the mean of the middle two observations for an even sample. Report losses separately.

### 11.3 Summit arithmetic

**Release candidate.** For a clean Knight/Calm floor 10, these are the scheduled counts and full kill gold under §§3 and 5. The cash check assumes every enemy dies and uses ordinary bounties. It excludes optional early calls and relic income.

| Wave | Counts in spawn-group order | Kill gold | Clear gold |
|---|---|---:|---:|
| 1 | 20 Dire Wolves, 30 Imps | 120 | 30 |
| 2 | 16 Raiders, 5 Shamans | 141 | 35 |
| 3 | 6 Shieldbearers, 16 Snow Stalkers | 180 | 40 |
| 4 | 9 Magma Blobs, their 18 Bloblings, 11 Wraiths | 218 | 45 |
| 5 | 6 Shieldbearers, 9 Wraiths, 8 Shamans | 246 | 50 |

Through wave 5, total purchasing power is **990 + 905 + 200 = 2,095 gold**. Two Railguns at 465 each, a Brittle Beacon at 235, a level-3 Venom Spire at 140 and a level-1 Ballista at 60 cost **1,365**, leaving 730. The isolated route test in §11.2 funds the same board with a fixed 1,615 gold, leaving 250 after purchases. Wave 6 allocates 179 points to 90 Imps and spawns the free Warden on index 0. Its summons follow that lane.

Against the 2,200-HP Warden, one Railgun averages **64.55 / 90.36 DPS** outside/inside Brittle before half HP, and **68.18 / 95.45 DPS** afterward. The armored hit is 150 − 8, the unarmored hit is 150, the interval is 2.2 s and Brittle multiplies damage by 1.4. Level-3 poison gives 22.0 / 30.8 per second while applied. The Warden needs **2.22 s per tile** at 0.45 outside the Beacon, **3.70 s** at 0.45 × 0.60 inside it during phase one, and **1.48 s** at 0.45 × 1.5 throughout phase two. Actual damage depends on placement, discrete shots, target selection and time on the assigned route. Publish the candidate’s six-wave purchase and settlement ledger in the [balance report](climb-balance-report.md#affordable-standalone-summit).

## 12. Known limitations and post-release work

- **Ballista masteries.** Siege Bolt has higher sustained single-target damage than Repeater and also pierces a line. Test a 0.40 s Repeater at 62.4 damage and one victim against Siege Bolt on a single target, an aligned pack and in the 30-pair mastery comparison. The retune needs a new balance pass.
- **Horde income.** In the §3.1 boss-wave example, the Horde escort pays 25 more gold than Calm, in addition to the four raw shards for clearing the floor. Compare 30 same-map Knight seed pairs from identical incoming states, retaining pattern draws and logging bounties, purchases, leaks, shards and outcomes. Apply the §11.2 combat bounds. This needs a new door-fork runner and new measurements.
- **Forced openings.** The competent player opens every run with a Ballista, so its run-level adoption row has zero natural decliners. Separate queued and discretionary decisions, then compare Ballista and Chill Beacon openings separately with a Tesla substitution on the same lane over 30 eligible Knight pairs each. This needs decision tagging and an alternative queue in the runner.
- **Paired lives.** The comparator can prefer a Knight victory with 40 lives to one with 20, although both earn 2,000 life points. Try capping lives at the difficulty’s starting value when comparing two wins, keeping raw lives in the ledger. Changing the comparator requires the paired verdicts to be recalculated.
- **Individual human timings.** The §11.2 medians can pass even when individual wins fall outside the target bands. Test whether two different players can each win on a different seed within both 25–35 minutes total and 8–12 minutes of choices. This needs additional tester coverage beyond the booked release test.
- **Release qualification.** The six release checks can pass while timing, readability or a retained option still has an open or failed assessment. Evaluate making timing and combat-state identification shipping gates and requiring zero measured paired failures for retained options. The expanded decision needs human sign-off and time to retest affected options and fallback builds.
- **Rerun scheduling.** The §9 cutoff reserves time for the main cohort, supplemental seeds, forks and human play. For a future release, benchmark a supplemental batch and a 30-pair fork separately on the release machine and use those timings to book the cutoff and testers at M2. This adds profiling runs to the existing release schedule.
