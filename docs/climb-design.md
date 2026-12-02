# Tower Climb — design specification (v2.4)

Tower Climb is a second game mode with its own maps, enemies, towers, upgrade and fusion rules, economy, relics and music. It shares only the engine with the ten-wave campaign (grid, game loop, rendering, on-map menus). The campaign's rules, numbers and tests stay exactly as they are.

Numbers are starting values. The balance pass (section 11) may tune them and lists every change. Rules are binding.

Conventions: coordinates are `(col,row)` from the top-left, 20 × 12 tiles. Distances are between tile centres, in tiles. "Level 3 or mastered" includes mastered towers. HP is kept as a fraction internally and shown rounded up. For nonnegative values, `round(x) = floor(x + 0.5)` (half-up). Wave numbers restart at 1 on each floor.

## 1. Run structure

| Floors | Act | Biome | Waves per floor | Boss |
|---|---|---|---|---|
| 1–3 | I Greenwood | forest, stream, mill | 4, 4, 4 | floor 3, last wave: Elder Treant |
| 4–6 | II Frostpass | snow, frozen lake, pines | 4, 5, 4 | floor 6, last wave: Frost Giant |
| 7–9 | III Cinderlands | basalt, lava, ash | 5, 5, 4 | floor 9, last wave: Magma Colossus |
| 10 | Summit: Spire Gate | dark stone causeway | 6 | last wave: Spire Warden |

A run has 45 waves. Loop: **Difficulty → Doors → Battle → Spoils → Camp → Doors → …** Floor 10 has no spoils or camp: victory or defeat goes straight to the result screen. The camp before floor 10 is the last chance to buy.

Target length: a median won Knight run takes 25–35 minutes of real time with the 2× speed key available, about one minute of which per floor is spent on the choice screens. The balance report gives measured combat time per floor.

| Difficulty | Starting lives | Enemy HP | Shard gain | Score multiplier |
|---|---|---|---|---|
| Squire | 25 | ×0.85 | ×1.0 | ×0.8 |
| Knight | 20 | ×1.0 | ×1.0 | ×1.0 |
| Warlord | 15 | ×1.2 | ×1.25 | ×1.3 |

Lives carry over and are restored only by Mend and relics. Towers and gold do not carry over. Relics, blueprints and shards do.

**Winning and losing.** An ordinary wave clears when its scheduled spawn queue is exhausted, no enemy is alive and no birth (split or summon) is pending. Its clear bonus is awarded once. An ordinary floor clears when its last wave clears with at least one life. An earlier boss that escapes costs its listed lives. The floor may still clear, with the boss rewards reserved for a kill. Reaching zero lives ends the run after Second Wind, if available.

At wave clear, remove all in-flight projectiles and ground patches. Between waves on the same floor, keep the towers and their investments. Every surviving tower is ready when the next countdown starts. Deep Freeze keeps its separate pulse clock (§4.1). Boundary fixture: clear a nonfinal wave with a bolt in flight, an active Napalm patch and a Ballista on cooldown. Call the next wave immediately. Its first spawn takes damage only from new attacks and the Ballista can fire on the first combat tick if it has a target.

A living Warden reaching the gate ends the run in defeat, regardless of lives or Second Wind. Killing the Warden immediately wins, including on a tick when another enemy would take the last life. Discard that tick's pending escapes, remove remaining enemies and queued spawns or births without bounties, award the final wave and floor exactly once, settle shards (§5.2), then calculate the result. Section 4.3 orders damage before movement.

## 2. Maps

### 2.1 File contract

A climb map file is a 12-line grid followed by at least one `route:` line, one per lane. Select the loader by game mode.

- Grid characters: `.` buildable, `X` blocked scenery, `#` road, `S` an entrance, `B` the base.
- Each climb map has one `S` per distinct entrance, exactly one `B`, and `#` on every other route tile. Every `S` must start at least one listed route.
- `route: (c,r) (c,r) …` lists corner waypoints from an `S` to the `B`. Every leg is horizontal or vertical. The loader expands each route to tiles and validates it on its own: it starts on an `S`, ends on the `B`, and every tile in between is `#`. Lanes may share tiles. Every `#` must belong to at least one route.
- The campaign loader traces `data/maps/level1.txt` from its grid. Loader fixtures: the campaign file loads as one lane. Give the climb loader Mill Stream with its sole `route:` line removed and require a missing-route error. Add an unused `S` on a free tile in a valid climb map and require an unused-entrance error.

Route lines have indices 0…n−1 in file order. Enemy `i` (from 0) of spawn group `g` (from 0) takes index `(i + g) mod n`. A boss takes index 0. A child or summon continues on its parent's lane at its parent's position. Arrows and wave previews label index 0 “Lane 1”, index 1 “Lane 2”, and so on. Loader fixtures: the Treant starts at (0,1) on Mill Stream and at (0,3) on Old Crossroads. Both previews say “Lane 1”.

### 2.2 The seven maps

The grids are in `data/maps/climb/`. The generator `docs/climb-maps-check.py` prints the figures below. *Near* counts buildable centres within 2.0 tiles of a road centre. For *Double*, list the indices of centres within 3.5 on each expanded lane, in travel order. Count a build tile once if two consecutive indices in any such list differ by at least 6 (at least five intervening centres are out of range), or if its range reaches an exclusive centre on each of at least two lanes. An exclusive centre belongs to only one lane. Road centres include entrances and the base. Every map has at least 45 near tiles and at least 10 double tiles.

| Map | Act | Shape | Lane lengths | Buildable | Near | Double | What it asks of the player |
|---|---|---|---|---|---|---|---|
| Mill Stream | I | three-pass snake | 57 | 132 | 131 | 72 | Forgiving. The strips between passes cover two passes at once. Teaches placement. |
| Old Crossroads | I | west and north entrances merge at (10,6) | 29 / 25 | 112 | 86 | 31 | Cover two approaches early; the shared 16 steps after the junction are the kill zone. A shrine blocks the tiles nearest the junction. |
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

HP fixture: a floor-7 wave-1 Warlord Champion Imp with Giant’s Rime starts with `round(22 × 1 × 1.84 × 1.2 × 1 × 1.10 × 4) = round(213.7344) = 214` HP.

| Act | Enemy | Base HP | Speed | Gold | Lives | Price | Interval | Ability |
|---|---|---|---|---|---|---|---|---|
| I | Goblin | 55 | 1.6 | 4 | 1 | 4 | 0.8 s | none; the baseline |
| I | Dire Wolf | 30 | 3.2 | 3 | 1 | 3 | 0.25 s | tight packs |
| I | Shaman | 90 | 1.3 | 9 | 1 | 10 | 2.5 s | every 2 s heals other enemies within 1.5 by 8 % of their max HP |
| I boss | Elder Treant | 2400 | 0.6 | 80 | 5 | — | — | regenerates 0.2 HP per active tick (12 HP/s); cannot be knocked back or frozen (slows work) |
| II | Raider | 110 | 1.4 | 6 | 1 | 7 | 0.9 s | armor 3 |
| II | Snow Stalker | 70 | 2.6 | 6 | 1 | 6 | 0.6 s | immune to slow, freeze and stun |
| II | Shieldbearer | 260 | 1.0 | 14 | 2 | 16 | 2.5 s | ice shield 120 absorbs damage first; refills fully after 3 s without any non-poison hit on the enemy, even with the shield at 0 |
| II boss | Frost Giant | 3600 | 0.55 | 140 | 6 | — | — | every 7 s freezes towers within 2.5 for 2.5 s (a frozen tower neither attacks nor projects an aura); immune to slow, freeze and stun |
| III | Imp | 22 | 2.4 | 2 | 1 | 2 | 0.2 s | swarms |
| III | Magma Blob | 180 | 1.1 | 8 | 2 | 12 | 1.8 s | on death splits into 2 Bloblings (speed 1.8, gold 2, 1 life) at its position |
| III | Wraith | 140 | 1.7 | 10 | 1 | 10 | 1.5 s | cycles 2.0 s solid / 1.2 s phased |
| III boss | Magma Colossus | 4800 | 0.5 | 200 | 8 | — | — | armor 8; on death splits into 2 Magma Blobs with triple HP |
| Summit boss | Spire Warden | 4500 | 0.45 | 0 | run | — | — | armor 8; summons 2 Wraiths at its position every 8 s; at half HP it loses its armor, moves ×1.5 and becomes immune to slow, freeze and stun |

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
| Ballista | 60 | damage 26 / 38 / 52; range 3.5 / 3.75 / 4.0; every 1.1 s; pierces 2 / 2 / 3 | 45, 70 | A bolt flies in a straight line through its target to the end of the range and hits the first enemies within 0.35 of the line. |
| Tesla Coil | 80 | damage 14 / 20 / 28; range 2.5 / 2.75 / 3.0; every 0.8 s; 2 / 3 / 3 jumps | 60, 90 | Instant lightning. After the target it jumps to the nearest enemy not yet hit within 1.5; each jump deals 70 % of the previous. |
| Chill Beacon | 70 | slows to 75 / 68 / 60 %; enemies inside take +10 / 15 / 20 % damage; range 2.0 / 2.25 / 2.5 | 55, 85 | A constant aura, no shots. Slow-immune enemies still take the extra damage. |
| Bombard (blueprint) | 110 | damage 45 / 65 / 90; blast 1.1 / 1.2 / 1.3; range 1.5 to 5.0 / 5.5 / 6.0; every 2.4 s | 85, 130 | A shell lands 0.8 s later where the target is predicted to be. Nothing inside the minimum range can be targeted. No knockback. |
| Venom Spire (blueprint) | 75 | poison 8 / 12 / 17 per second for 4 s; range 3.0 / 3.25 / 3.5; every 0.6 s | 55, 85 | Poisons the nearest enemy in range that is not poisoned; if all are, it refreshes the one with the least time left. Poison does not stack. |
| War Banner (blueprint) | 90 | the 8 surrounding towers attack 15 / 22 / 30 % faster | 70, 100 | No attack. Banner bonuses do not stack; the strongest applies. |

Ballista, Tesla Coil and Bombard default to First and allow four modes. Among legal targets, First takes the least remaining distance to the base along the enemy's own lane, Last the greatest, Strongest the greatest current HP plus current shield, and Nearest the shortest centre distance to the tower. Every tie goes to the lower spawn ID. Venom uses its listed poison priorities, with the same ID tie-break. A ready tower with no legal target holds its shot. A tower built, upgraded, mastered or fused in a countdown is ready immediately. During a wave the changed tower starts a full attack interval, including after a sale and rebuild. Constant auras apply on the next aura evaluation. Timed mastery pulses use their own interval.

Ballista and Siege Engine bolts travel 10 tiles/s on their firing ray. A shell aims at the point the target would reach along its assigned lane in 0.8 s at its current movement speed. Clamp the prediction to the lane endpoints and fix it at firing time.

A Ballista’s pierce number is the total number of distinct victims per bolt, including the first. Each victim can be hit once. With three stationary solid enemies in a line inside range and no relics, a level-1 bolt hits the first two, a level-3 bolt hits all three and a Repeater bolt hits only the first.

### 4.1 Mastery (the climb's upgrade system)

A level-3 tower takes one of its two masteries. The choice is permanent for that tower.

| Tower | Mastery A | Mastery B | Cost |
|---|---|---|---|
| Ballista | Siege Bolt: pierces everything, damage ×1.5, every 1.4 s | Repeater: every 0.45 s, damage ×0.6, pierces 1 | 90 |
| Tesla Coil | Storm Coil: 6 jumps, each 85 % of the previous | Overload: no jumps, damage ×3.2, stuns 0.35 s (bosses 0.1 s) | 110 |
| Chill Beacon | Deep Freeze: every 360 active ticks (6 s) freezes all enemies in range for 1.2 s (bosses 0.4 s) | Brittle: extra damage taken becomes +40 % | 100 |
| Bombard | Napalm: the blast leaves fire (radius 1.1, 4 s, 12 damage per second) | Cluster: simultaneous impacts at the predicted point and 0.8 tiles before and after it along the same lane (clamp at the ends). All land 0.8 s after firing, each at 55 % damage with the normal blast radius. Overlapping blasts can hit the same enemy | 140 |
| Venom Spire | Plague: when a poisoned enemy dies, its poison passes to enemies within 1.2 with full duration | Corrosion: poisoned enemies have no armor, their shields cannot refill, poison +25 % | 100 |
| War Banner | War Drums: surrounding towers also gain +0.5 range | Tithe: each kill by a surrounding tower pays +1 gold | 120 for War Drums, 40 for Tithe |

Kills by poison, fire and blasts are credited to the tower that applied them. One kill pays Tithe at most once when the credited tower is on a tile covered by an active Tithe banner at death. Tithe repays its 40-gold mastery fee after 40 credited kills.

Deep Freeze activates when the mastery is acquired. Its first pulse is due after 360 active combat ticks, then every 360 active combat ticks. Count elapsed ticks while the tower is unfrozen, carrying progress across countdowns and into a Standard that retains Deep Freeze. Attack-speed bonuses leave this clock at 360 ticks.

### 4.2 Fusion (the climb's merge system)

Two orthogonally adjacent towers of different types, each level 3 or mastered, fuse by recipe for a 60-gold fee. The result stands on the selected tower's tile and the partner's tile is freed. Assign the result the next tower creation ID and the greater of its parents’ remaining freeze durations at fusion. Use the usual build cooldown: ready during a countdown, a full interval on purchase during combat, suspended while frozen. Every fusion result is terminal: it cannot be upgraded, mastered or fused again. A hybrid has fixed stats; the parents' levels and masteries are gone.

| Recipe | Hybrid | Behaviour |
|---|---|---|
| Ballista + Tesla Coil | Railgun | Every 2.2 s an instant forward ray from the tower's centre through the target's centre at firing time to the map edge. Deal 150 damage within 0.4 of that ray segment. Acquisition range 4.5. |
| Ballista + Bombard | Siege Engine | Every 1.8 s a bolt that explodes on contact with the first solid enemy whose centre is within 0.35 tile of the swept bolt segment: 110 damage in radius 1.4. Range 5.5, no minimum range. |
| Tesla Coil + Venom Spire | Arc Blight | Every 0.8 s lightning with 5 jumps (30 damage, 85 % per jump); every victim is poisoned for 14 per second, 4 s. Range 3.0. |
| Chill Beacon + Bombard | Cryo Mortar | Every 2.4 s a shell lands after 0.8 s at the predicted point, as for Bombard, for 80 damage in radius 1.4 that freezes its victims 1.0 s (bosses 0.3 s). Range 1.5 to 6.0. |
| Chill Beacon + Venom Spire | Frostbite Spire | Aura, range 2.75: slows to 55 %, +20 % damage taken, and 12 damage per second to everything inside, ignoring armor. |
| War Banner + any other tower | Standard | The one exception to "fixed stats": the other tower keeps its level, mastery and combat stats, attacks 30 % faster, and projects a level-3 banner aura (30 %). The banner and its mastery are consumed. The carrier's own 30 % does not stack with any banner aura on it. |

Every attacking hybrid offers the four modes in §4 and defaults to First. On a Venom Standard, the mode selects within the unpoisoned candidates first, then within the shortest-expiry ties. On a damaging aura the mode identifies its focus for the display, while damage still reaches every enemy inside. The confirmation displays the result's stats, fee, destination tile, both parent towers and which masteries are consumed or carried.

Frozen-parent fixture: during combat, fuse a level-3 Ballista with 90 frozen ticks remaining and an unfrozen level-3 Tesla. The Railgun receives a new creation ID, inherits 90 frozen ticks and starts with its full 132-tick interval. With a target continuously in range, the interval elapses only after thaw. Repeat with a Deep Freeze Beacon at 300 of 360 pulse ticks and a level-3 Banner with 90 frozen ticks remaining. The Standard holds its pulse clock at 300 throughout the freeze and pulses after 60 further unfrozen active ticks.

Trade-off, for scale: a Railgun deals 68 damage per second to one target against 82 for its two unmastered level-3 parents together, but it hits a whole line, ignores most of armor's effect through its hit size, and frees a tile.

Siege Engine fixture: place one stationary solid enemy short of maximum range, 0.34 tile to the side of a fixed firing ray. It triggers the blast. Repeat with that enemy 0.36 tile from the ray. Any bolt that reaches maximum range without a hit is removed without exploding.

### 4.3 Damage and effect resolution

The simulation advances in fixed steps of 1/60 game second. Speed 2× runs twice as many steps per real second. Schedule at the first tick at or after the exact due time (use exact decimal ratios for integral-tick durations). At firing, snapshot the effective interval in seconds and schedule the next shot after `ceil(60 × effective interval)` elapsed ticks. For an in-wave purchase, take the first snapshot at purchase. Suspend the remaining cooldown while the tower is frozen. Later speed changes apply when the next interval is scheduled. Enemy periods run from spawn. Active intervals include their start and exclude their expiry. Pause advances no ticks.

Record each accepted command with its action and arguments, floor, wave, phase, run tick and within-tick sequence. Use the current screen as the phase outside battle, and countdown or combat in battle. Use zero for a floor or wave still to be entered. Swing queues input in arrival order. Drain it before each simulation step, including between the two steps at 2×. An input arriving after the drain closes goes to the next drain. Stamp the state immediately before applying each command: a wave call changes the phase for the next command, even in the same drain. The run tick counts elapsed simulation steps. Choices and pause accept commands at the held tick, continuing its sequence. Both Swing and headless replay consume the same record in tick and sequence order and check floor, wave and phase on acceptance.

1. Apply accepted player commands in recorded order. Enqueue due scheduled spawns (boss first, then group and member order) and admit births queued on the previous tick in creation order. Assign increasing spawn IDs, starting at zero for the floor.
2. Expire timed effects, update phasing, and resolve due enemy abilities in spawn-ID order. Apply each due Treant regeneration here. The Giant freezes before tower clocks advance. Evaluate active tower auras at these positions, then advance unfrozen tower clocks. A frozen tower holds its cooldown and projects no aura.
3. Resolve due in-flight impacts in launch order, then tower attacks in tower creation order. Use current living, solid targets for each attack. Resolve instant hits immediately. For a bolt crossing several victims, use distance along the ray then spawn ID. For a blast, use spawn ID. Resolve Cluster at centre, before, then after. A sold tower's launched effects retain their source ID and firing stats. Keep the firing ray or landing point fixed. Check the impact shape and each victim’s phase on contact. A phased victim takes no hit and consumes no first-hit flag.
4. Apply poison, fire and damaging auras for this step, in that order, by victim spawn ID. For each victim, every covering active Frostbite Spire deals its own tick in tower-creation order. Apply the strongest vulnerability once to each hit. Resolve each hit and its resulting deaths before the next hit. The Warden changes phase immediately on reaching half HP and clears its movement impairments. Queue same-tick death effects in creation order and queue births for the next tick. Process the hit, its deaths and their full death-effect queue before continuing with another hit, including in step 3. A Warden death takes the victory exit in §1 immediately.
5. Refill an eligible shield after this tick's hits. Move survivors along their lanes by current speed × step and collect gate crossings. A Warden crossing takes the defeat exit first. Otherwise resolve escapes by spawn ID, Second Wind and defeat, then test wave and floor clearance (§1). An escape does not fire death effects.

Within one hit, apply:

1. **Outgoing damage**: the tower's damage with mastery, jump or cluster factors and relic multipliers (Lone Watch, Glass Spire, Whetstone).
2. **Armor**: subtract armor, minimum 1. Skipped by poison, fire, the Frostbite aura, Chain Reaction, and against targets under Corrosion.
3. **Vulnerability**: multiply by (1 + the strongest "extra damage taken" on the target). Applies to every kind of damage.
4. **Shield**: the shield absorbs first and the rest carries through to HP. Poison goes to HP directly. Every non-poison hit, including one on a depleted shield, restarts the 3 s refill delay. At zero the shield stays down until that delay expires. Corrosion prevents refill while active.
5. **HP** is reduced.
6. **Executioner** check, if owned.
7. **Death** fires exactly once per enemy: gold, Tithe, score, Plague, Chain Reaction, splitting. A Chain Reaction kill is credited to the tower credited with the death that triggered the explosion. Carry that credit through every subsequent explosion. Deaths caused by a death effect are resolved in the same tick, each once.

Slows do not multiply: the strongest applies. Freeze and stun set speed to 0; the longest remaining one applies. Speed bonuses on a tower take the strongest banner bonus plus relic bonuses, added together, then the interval is divided by (1 + total).

Each victim has one poison record: strength per second, expiry and owner (including its mastery). A dose at least as strong as the current dose replaces the record and restarts its full duration. Ignore a weaker dose completely. On expiry clear the record and any Corrosion it supplied. Plague passes its owner's dose with full duration using this same comparison. Among overlapping fire patches, apply the greatest damage rate once and credit its owner. Equal rates use the oldest active patch. Continuous damage is rate × step. A direct poison application carries a dose and zero direct damage. Apply minimum-one armor only to positive direct damage subject to armor.

Resolver fixtures:

- At 2× on Knight/Calm Mill Stream, start the first countdown with ordinary gold and call immediately. In one replay, build a Ballista at (0,2) immediately before the call in the same drain. Its countdown purchase is ready and fires on combat tick 0. In the other, call first and buy at (0,2) immediately afterward. Its combat purchase starts a full interval and first fires on combat tick 66. Both wallets are 210 gold after the two commands. Replay each record in both loops and require identical tick-stamped purchases, call bonus, cooldown and shots.

- An 8/s dose at 0 s followed by 12/s at 1 s leaves the second owner dealing 12/s until 5 s. An 8/s dose at 2 s changes nothing. An equal 12/s dose at 3 s transfers ownership and expires at 7 s (four-second doses).
- Two ordinary 12/s Napalm patches overlapping for one second deal 12 fire damage before modifiers. Use the patch with the highest modified outgoing rate; apply the victim’s vulnerability once to that rate.
- A shield depleted at 0 s and hit again at 2 s while down refills at 5 s if only ordinary poison follows. A non-poison hit at 5 s instead postpones refill to 8 s.
- With Whetstone, a first level-3 Ballista hit on a fresh 120 shield deals 104, leaving 16 shield. A second hit deals 52, takes that 16 and carries 36 to HP (no Beacon).
- Two-lane targeting fixture on Spire Gate: place an actor at (9,4), a solid Wraith with ID 0 and 100 HP at (9,6) on index 1, and a Shieldbearer with ID 1, 70 HP and 30 shield at (9,5) on index 0. With both in range, First and Nearest choose ID 1, Last and Strongest choose ID 0. When the Wraith phases, all four select ID 1. With only the phased Wraith in range the ready weapon waits.
- Two ordinary Frostbite Spires covering one solid, unshielded target for one second deal `2 × 12 × 1.20 = 28.8` damage in total. If the first Spire’s tick kills the target, that Spire owns the kill and any kills from the resulting Chain Reaction.
- Banner-sale fixture: a level-1 Ballista fires at tick 0 under a level-3 Banner. Its next interval is `ceil(60 × 1.1 / 1.30) = 51` ticks. Sell the Banner at tick 20. With a legal target throughout and the Ballista unfrozen, it fires at tick 51, then at tick 117 after the ordinary 66-tick interval.

Examples. Ballista level 3 (52) hitting a Shieldbearer with shield 120 inside a level-1 Beacon: 52 → no armor → ×1.10 = 57.2 → shield 62.8 left, HP untouched. The same bolt on a Raider (armor 3): (52 − 3) × 1.10 = 53.9. With Chain Reaction, a Goblin of max HP 92 dying deals 9.2 to each enemy within 1 tile; an unshielded neighbour starting on 5 HP dies and explodes once in the same tick.

## 5. Economy

### 5.1 Gold (inside one battle)

- Start: `240 + 30 × (floor − 1)`, ×0.7 under Lean Coffers.
- Kills pay the table value. Clearing a wave pays `25 + 5 × wave`.
- **Early call.** The countdown is 20 s before wave 1 of a floor and 10 s thereafter. Calling with at least half remaining (10 s or 5 s respectively, inclusive) gives 30 gold before wave 1 or 15 otherwise, once per wave. Early Bird doubles this to 60 or 30. A later call starts the wave immediately for zero bonus. Calling gives up the remaining build time and switches purchases to the in-wave cooldown rule.
- **Refunds.** Every tower records the gold actually paid for it: build, upgrades, mastery and fusion fee, after discounts; something received free adds 0; a fused tower sums both parents. Selling pays `floor(rate × paid)`. During a countdown the rate is 100 % for a tower whose entire investment was bought in that countdown (an undo), or 100 % with Scrap Dealer. Other countdown sales and every combat sale pay 70 %. The tower menu always shows the current refund. With Scrap Dealer, selling a fully paid Brittle Beacon during combat returns 217 of its 310 gold. Rebuilding and mastering it elsewhere for 310 costs 93 gold net.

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

There are three numbered offer slots plus Mend. On the initial draw, if a blueprint is missing, slot 1 has a one-half chance to offer a uniformly chosen missing blueprint. Otherwise it draws a relic. Other slots use the ordinary spoils rarity weights and eligibility, without replacement among visible offers. Mark each purchased slot sold for this visit. A reroll costs 3 shards and redraws only unbought slots, applying the same blueprint coin only if slot 1 is among them and a blueprint is still missing. Leave a slot empty if its draw pool is exhausted. Enable reroll only when at least one unbought slot can receive a legal offer under its draw rules and the player can pay the price. Mend can be bought repeatedly during one visit at its rising run-wide price.

| Offer | Price in shards |
|---|---|
| Common / uncommon / rare relic | 8 / 12 / 18 |
| Blueprint | 14 |
| Mend: +4 lives | 6, +3 for each Mend already bought this run |
| Reroll the unbought offers | 3 |

Camp fixture: own all ordinary relics and all blueprints. With three empty offer slots and enough shards to reroll, the reroll control is disabled and pressing R leaves the wallet unchanged.

### 5.5 Doors

Three doors (four with Cartographer), each a distinct (map, omen) pair. Door 1 is always Calm. The other omens are drawn without replacement. Whenever the act has two maps, both appear among the doors. On the summit all doors lead to Spire Gate with distinct omens. Each door shows the map's name and thumbnail, the omen, its shard bonus, and the resulting starting gold, enemy HP %, shield % and speed %. Show both the HP and shield multipliers for the selected difficulty, omen and owned Giant’s Rime. The Champion’s HP multiplier applies only to its designated regular. Also print the affected quantity from the table, with the Champion's capped kill bounty shown separately from the door bonus.

| Omen | Effect on the floor | Bonus |
|---|---|---|
| Calm | none | 0 |
| Swift | enemies move 25 % faster | +3 |
| Thick Hides | enemy HP and shields ×1.35 | +3 |
| Horde | wave budgets ×1.4 | +4 |
| Lean Coffers | 30 % less starting gold | +3 |
| Fog | outer targeting ranges and tower aura radii ×0.85 after range bonuses. Bombard and Cryo Mortar keep their 1.5 inner ring. For an eight-neighbour banner, scale its centre radius of √2 and test neighbour centres against it | +4 |
| Champions | one enemy per wave is a Champion: ×4 HP, drawn 1.3× larger | +2, and +1 per Champion killed (at most +3) |

Door fixture: on Knight floor 5 wave 5 with Thick Hides and ordinary relic-free stats, show HP ×1.35 and shields ×1.35. The Shieldbearer has `round(260 × 1.56 × 1.4 × 1.35) = 767` HP and `round(120 × 1.56 × 1.4 × 1.35) = 354` shield.

### 5.6 Score

Battle score = 10 × the table gold of every enemy killed (Bloblings and split Blobs count; summoned Wraiths count 0; relic bonuses are ignored) + 100 × the wave number for each wave cleared.

Run score = `round((sum of battle scores + 500 × floors cleared + 20 × shards held + (100 × min(lives, difficulty starting lives) on a win, otherwise 0)) × difficulty multiplier)`.

Surplus lives still absorb escapes throughout the run. On Knight, victories with 20 and 40 lives both receive 2,000 life points before the difficulty multiplier.

Score fixture: on Knight/Calm use patterns 1, 3, 1, 2 on each of floors 1–3, kill every enemy including the Treant, then on floor 4 clear wave 1 by leaks and lose in wave 2 (pattern 3) with zero kills. Kill gold for the first three floors is 229, 283 and 374. The battle scores are 3,290, 3,830, 4,740 and 100. Given seven shards held, `(11,960 + 1,500 + 140) × 1.0 = 13,600`. Climb results go to their own high-score table (score, floors, difficulty, name).

## 6. Relics

Twenty-four relics. Each rewards a way of building or changes a rule.

Common (8)

1. Whetstone — each enemy starts with one first-hit flag. The first tower hit of any kind consumes it and doubles step 1 of that hit, even against a shield. Poison and fire ticks leave the flag alone. A direct zero-damage dose consumes it with zero direct damage. Chain Reaction is a death effect.
2. Lone Watch — a tower with no adjacent tower (8 neighbours) deals 20 % more damage.
3. Tight Ranks — a tower with two or more adjacent towers attacks 15 % faster.
4. Quartermaster — the first tower built on each floor is free.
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
15. Apprentice — masteries cost half, rounded down.
16. Master Smith — the fusion fee is 0 and hybrids attack 15 % faster.

Rare (6)

17. Executioner — an enemy under 15 % of its max HP dies at once (bosses 5 %).
18. Chain Reaction — a dying enemy deals 10 % of its max HP to enemies within 1 tile.
19. Overtime — towers attack 25 % faster from the tick the last scheduled group member is admitted in §4.3 step 1 through wave end. Splits and summons leave the bonus active. On Knight/Calm summit wave 6, the 90th Imp arrives at 17.8 s, combat tick 1068. Intervals scheduled that tick use Overtime, including while the Warden lives and summons.
20. Second Wind — once per run, lives that would reach 0 become 5. It does not stop the Warden.
21. Cartographer — four doors instead of three.
22. Glass Spire — towers deal 40 % more damage; every escaping enemy costs 1 extra life.

Boss relics (2, only from a killed boss)

23. Treant Heart — +8 lives now and +2 after every later boss kill.
24. Giant's Rime — a tower-applied aura slow lingers at its applied strength for 0.5 s after the enemy leaves that aura. Use the strongest active or lingering slow. Timed freezes and stuns from the player’s towers last 30 % longer. The Frost Giant’s tower freeze lasts its ordinary 2.5 s. Enemy HP and shields ×1.10 (§3).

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

Playback test: enter spoils, continue to camp, then open doors. Camp keeps playing from its current position through both transitions. Enter either result from a summit battle and verify that Boss switches to Camp.

## 8. Screens and controls

The window is 1000 × 480: map 800 × 480, side panel 200 × 480.

- **Side panel, top to bottom**: gold, lives, shards; "Act · Floor n/10 · Wave w/W"; wave preview (each group's icon, count and lane marks; hover or Tab shows the enemy's one-line ability); Start / Pause / Speed / Music; then a context box that is either **Selected tower** (name, level or mastery, stats, sell value) or **Run inventory** (difficulty, blueprints, relic icons six per row). `I` opens the inventory and gives its relic grid focus, or closes it and returns focus to the map cursor. With inventory focus, arrow keys move the highlight and the message box shows that relic's text.
- **Battle keys**: Space starts or calls the wave during a countdown, Esc pauses or resumes, F toggles 1×/2× speed and B toggles music. With a menu open, Esc first closes the top menu and returns focus. A later Esc at battle focus pauses or resumes. Space, F and B retain their battle actions with a map menu open. Starting the wave closes the menu. While the name field has focus, route all four keys to text entry. Verify that they leave the wave, pause, speed and music states unchanged.
- **Preview focus**: from battle focus, Tab enters the first group and Shift-Tab enters the last. Tab advances in spawn-group order and Shift-Tab reverses. Moving past either end, pressing Esc or starting the wave restores the previous battle control (the map if that control is gone). With no preview groups, focus stays there.
- **Map focus**: show a tile cursor, initially at the first entrance in file order. Each arrow moves one tile and stops at the map edge. Enter on a free tile opens its build menu; Enter on a tower opens its tower menu. Clicking a tile also positions the cursor. Closing the tile menu restores map focus to that tile. After fusion return to the surviving tile.
- **Build menu** (free tile): the unlocked towers in up to two rows of three, keys 1–6, each with cost and a range preview (the Bombard shows its inner ring). Clamp the whole menu inside the 800 × 480 map, shifting it left or up at an edge. Locked blueprints are not listed.
- **Tower menu** (occupied tile): Upgrade `U`; at level 3, Mastery A `Q` and Mastery B `E` with name and cost; Fuse `M`; Targeting `T`; Sell `S` with the current refund from §5.1. Options that cannot be used are shown locked with the reason.
- **Fusion**: `M` highlights every eligible partner on the grid with the result's name above it. Click a partner, or cycle with the arrow keys and select with Enter; Esc or right-click cancels. Selecting a partner opens a confirmation showing the hybrid stats, fee, surviving tile and both parents' levels and masteries, marking what is kept or consumed. Confirm by click or Enter, including for a single partner. Keyboard-only fixture at 1000 × 480: start a Mill Stream countdown with 465 gold. Use arrows, Enter and the menu keys to build a Ballista at (0,2) and a Tesla at (1,2), then select and upgrade each to level 3. Reopen the Ballista’s menu, press M, select the Tesla and confirm. Check for a Railgun and map cursor at (0,2), a free (1,2) and zero gold.
- **Choice screens** (difficulty, doors, spoils, blueprints, camp): cards with icon, title and text; keys 1–4 choose, `S` skips where allowed, `R` rerolls at camp, Enter continues. Doors show the map thumbnail. Camp shows shards and prices; offers that cannot be afforded are dimmed.
- **Result**: outcome, floors, difficulty, score breakdown, relics, the climb high-score table, Back to title. If the score qualifies, ask for the player’s name here as in the campaign and record the entry once. At 1000 × 480 verify the prompt, forward/backward traversal of a three-group preview, a full relic inventory and all six build choices on the nearest buildable tile to each map corner. Check clamping separately with menu anchors at all four extreme map pixels.

## 9. Delivery plan

Builders: coding agents write and test the code in packs of 10–40 minutes each; an image model paints maps and sprite sheets (about 15 minutes per map including the tile check); the five music tracks are already generated and need trimming into loops. Each deliverable gets at most three independent scoring rounds. It passes when all dimensions reach 8. At M2 the lead sets the last permissible rules cut. Subtract the measured time for one full headless rerun and the reserved human-test window from the M4 content-lock time. Include time for required supplemental seeds and paired forks in the rerun allowance. Use the earlier of that deadline and M3 close. At the rules cutoff freeze the candidate. The lead records any open acceptance gates, evidence and remaining checks in the balance report at M4 and ships the frozen candidate at M5.

| Milestone | When | Content |
|---|---|---|
| M1 | 3 Dec, first gate | One deterministic playable floor on Mill Stream from countdown to spoils. Replay the same §4.3 command record through the headless and Swing loops and match the event ledger, including both 2× call-boundary fixtures. |
| M2 | 3 Dec, second gate | Play all six fixed summit waves headlessly. Exercise route index 0, the Warden transition, both terminal outcomes and exactly-once rewards. Bring the ten-floor headless loop to this gate. Freeze the §11 baseline and time one full main-cohort batch on the release machine: both players, all three difficulties and seeds 0–199 (1,200 runs). Record elapsed time, the reserved human-test window and the resulting rules cutoff. |
| M3 | 3 Dec evening to 4 Dec midday | Integrate the full ten-floor loop, seven biome tile maps, inventories, art, screens and looped audio. Run the full seed suite on the integrated candidate. Book the project owner and one group member as the two human testers for the reserved window. Record content cuts by the cutoff set at M2. |
| M4 | 4 Dec before evening content lock | The lead builds with the existing `build-web.sh`, serves its output and smoke-tests browser title → climb → battle, input, music fallback and the result screen. Close the human timing window and record each §11 gate as passed or open. If any gate is open at cutoff, the lead approves the frozen candidate for shipment and publishes those gates in the report. |
| M5 | 5 Dec | Apply release fixes, repeat the affected acceptance checks and publish the documentation and verified build. |

If the schedule slips, first cut the Champions and Fog omens, then the Siege Engine and Cryo Mortar recipes, then the painted backgrounds for Old Crossroads, Twin Passes and Caldera Fork. Those three maps ship on program-drawn biome tiles. All seven map files ship. Record cuts in the rules, offer pools, previews and balance-report manifest for that build. Removing an omen or recipe versions the candidate manifest. Regenerate the affected draw vectors, rerun the full main cohort and affected paired forks, and re-time the release candidate to §11.2 test 6 within the reserved rerun and human-test windows. Keep the frozen reference values for retained actions. At cutoff record unfinished reruns or timing trials as open gates.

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

The balance report is a release deliverable. The calculations below are reference inputs. A pass needs recorded runs from the candidate build.

### 11.1 Repeatable players and seeds

Before tuning any game value, publish and freeze the v2.4 baseline rules, the scripts, their numeric action-value table, the ordered random-draw inputs and the seed list. Record their versions or digests with each run. The main cohort is the integers 0 through 199 inclusive, reused for each difficulty and player. Give each screen visit or wave its own `java.util.Random`. Pack its inputs as `p = (((runSeed × 11 + floor) × 8 + stream) × 32 + drawSet)` using Java `long` arithmetic. Apply the SplitMix64 finalizer directly to `p` to seed `Random`.

```java
long z = (p ^ (p >>> 30)) * 0xBF58476D1CE4E5B9L;
z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
Random rng = new Random(z ^ (z >>> 31));
```

Both multiplies wrap modulo 2^64 and each shift is unsigned. Stream IDs in order are doors 0, patterns 1, spoils 2, blueprint pick 3 and camp 4. Here drawSet is the wave number for patterns, zero otherwise; camp rerolls continue the visit’s stream. Draw by slot from candidates in document order using `nextInt(sum of integer weights)` and cumulative half-open bands. Equal weights are 1. For each door set first draw the distinct non-Calm omens, then assign each map uniformly, redrawing just the map assignment until both maps appear where required. For a pattern draw, remove the preceding pattern before indexing the remaining unlocked patterns in document order. Freeze the v2.4 draw vectors for every stream with the scripts. For run seed 0, floor 1, pattern stream 1, the regression vectors are:

| Wave | Packed input | Mixed seed (hex) | First `nextInt(2)` | Pattern |
|---|---:|---|---:|---:|
| 2 | 290 | `44D2C0FDE808A02D` | 0 | 2 |
| 3 | 291 | `160C503823F39CE0` | 1 | 3 |
| 4 | 292 | `94358CDB8B1213EB` | 1 | 2 |

Freeze these first-draw vectors for run seed 0 with ordinary eligible pools and all six non-Calm omens. For the camp blueprint coin, draw 0 offers a blueprint and draw 1 offers a relic.

| Screen | Floor | Packed input | Mixed seed (hex) | Bound | Draw | First choice |
|---|---:|---:|---|---:|---:|---|
| Doors | 1 | 256 | `F82A6F1D1144170D` | 6 | 5 | Champions |
| Spoils | 1 | 320 | `12CD58060F6FAF0D` | 100 | 53 | Common rarity |
| Blueprint pick, all three missing | 3 | 864 | `972C377D09AD0F88` | 3 | 2 | War Banner |
| Camp, a blueprint missing | 1 | 384 | `8D8A7784D088EFC5` | 2 | 0 | Blueprint offer in slot 1 |

Run the floor-1 generator on seeds 0–199. Require all eight legal four-wave sequences: wave 1 is fixed, and each of the next three draws has two eligible patterns. A repeated seed and action list must reproduce every spawn, purchase, damage event, escape and award at the same tick. Keep the reference policy and its values fixed while tuning the game.

**Action-value table.** Generate the numeric table once using the following headless reference fixture and the untuned stats. This fixture is a straight test lane from (0,5) to (19,5), with a level-3 Ballista at (10,4). For each candidate state, place it already built at (9,4), ready at tick zero. Include all three levels, both masteries, all hybrids and each legal Standard carrier/mastery. Use First, Knight/Calm, base HP, ordinary starting shields, no relics and the §4.3 tick order. For each of the nine regular columns in §3 roster order, spawn ten of that type at its listed interval, starting at 0 s. Give this test lane unlimited lives and run to clearance, allowing all escapes. Score each enemy or child by the fraction of its initial HP plus shield removed at death or escape, clamped to [0,1], times its table gold. Add any Tithe earned. A kill contributes its full table gold. The cell value is that total less the total for the companion Ballista alone. Record the table at full precision. Children enter through their parent. For a standalone support with no attack use its listed aura footprint. In all fixtures the baseline companion uses default First.

Add a boss column for each of the four bosses, using the same lane, companion, tower states and subtraction. Spawn the named boss alone at tick 0 with its listed Knight/Calm base HP and abilities. Run until the boss dies or escapes. Its summons use its listed floor and final wave and participate normally. Score the boss in HP percentage points: 100 on death, otherwise `100 × (max HP − HP at escape) / max HP`. Score the named boss only. This gives the Warden a purchase value even with its zero gold bounty. Publish the regular and boss columns, ledgers for one regular and one boss column, and the ranking fixture below with the frozen policy before tuning.

On an ordinary wave, weight the regular columns by their shares of scheduled regular enemies by **count**. On every boss wave, give the named boss column 50 % of the weight and divide the remaining 50 % among the scheduled regulars in those same count shares. On summit wave 6 this gives 50 % Warden and 50 % Imp. The 90 scheduled Imps have 75 HP each on Knight/Calm. Summoned Wraiths have 475 HP each and enter through the Warden’s ability. For a tower at a given tile, multiply the weighted value by the number of unique road centres in its current footprint, including range bonuses and a minimum ring. For a Standard’s carrier, subtract the plain level-3 Banner column value from the Standard column value before multiplying by its footprint. This leaves the carrier’s own speed bonus in its value.

Credit Banner speed once per receiving tower with a timed attack. Among the active auras covering it, use the strongest effective speed percentage and the plain Banner column for that source’s level, weighted as above. Multiply by the receiver’s road count. For Gilded Banner scale the plain value by the effective percentage divided by the listed percentage. For a Standard receiver, credit only the share of the winning speed percentage above its built-in 30 %: multiply that aura value by the positive excess divided by the winning percentage, or zero when the built-in bonus is at least as strong. A tie between sources goes to the older creation ID.

Value War Drums through the receiver’s actual extended footprint, applying the +0.5 range once. Value Tithe separately for each eligible covered attacker: add its road count times the difference between the Tithe and plain level-3 Banner columns, once per receiver, even when another Banner supplies the speed. These two mastery effects remain available when their speed aura ties a neighbour’s.

Recompute the sum over the board before and after each candidate action, including both consumed parents and the chosen fusion site. The difference is the estimated gain. This table ranks actions for the bot; actual damage and rewards always come from the combat rules.

Two-Banner fixture: one ordinary Ballista in range of two ordinary level-3 Banners, with no other attackers or relics. Compare the board before and after placing the second Banner. The receiver stays at +30 % speed, its interval stays at 51 ticks, and the second Banner adds zero speed value.

Purchase-ranking fixture: use Knight/Calm Spire Gate, 90 gold, one level-3 Ballista at (8,4) and no relics. Compare its two 90-gold masteries. Exercise the ranking calculation with fixed test inputs for board-value gains after the footprint calculation. For Siege Bolt use 8 against Imp and 2 against Warden. For Repeater use 4 and 10 respectively. Using only the Imp column ranks Siege Bolt first (8/90 versus 4/90). Wave 6 must rank Repeater first: Siege Bolt averages 5 and Repeater 7, so 7/90 exceeds 5/90. Publish both expected orders with the fixture. Separately publish the two rankings for this position using the generated table, with each column contribution and its weight, before tuning.

- **Naive player.** Every countdown, repeatedly build the cheapest affordable unlocked attacking tower. Place it on the free tile with the highest unique-road count in its firing footprint. Use tower roster order, then lower row, then lower column for ties. End building if there is no legal purchase. Take door 1 and the first card of each free pick (skip an empty spoils offer). Buy nothing at camp, let each countdown expire and keep default targeting.
- **Competent opening.** At the start of each floor queue one Ballista per lane in file order, then from floor 2 one Chill Beacon per lane in the same order. Each placement maximises the count of that lane's distinct road centres inside its range. Ties take lower row, then column. Use a separate free tile for each entry. If short of gold, resume the queue next countdown. Skip an entry only when there is no legal site.
- **Competent spending.** After the opening, each countdown enumerate every legal affordable build, upgrade, mastery and ordered fusion on every eligible tile. Take the greatest positive estimated gain per gold. A positive zero-cost action precedes paid actions, highest gain first. Break ties by build, upgrade, mastery, fusion, then §4 roster/recipe order, mastery A before B, destination row/column, partner row/column. Repeat until no positive legal action remains. Keep default targeting. Both players change their tower builds only during countdowns. The competent player calls immediately after buying when the preceding wave on that floor had no leak. On the first wave and after a leak it waits for automatic start.
- **Competent choices.** At 12 or more lives choose the highest printed guaranteed door bonus, breaking ties by slot. Otherwise take Calm. Track tower builds by type over the run. For spoils prefer a relic for the most-built type (roster order on a type tie), then a boss relic, a rare, an economy relic (Quartermaster, Scrap Dealer, Early Bird, Ember Purse, Apprentice, Master Smith), then the first eligible card. Use slot order within a priority. Take the first missing blueprint offered. At camp buy the affordable blueprint first, then Mend while lives are at most 10 and Mend is affordable, then affordable relics in spoils priority order. Leave when no such purchase remains. Neither script rerolls. Both scripts accept the fixed blueprint compensation.

### 11.2 Balance report acceptance

1. **Difficulty.** Run the frozen players on the main cohort. Naive Knight must win fewer than 5% with median floor reached 4–6. Competent win rates must be 75–90% on Squire, 40–65% on Knight and 10–30% on Warlord. Publish seed, outcome, floor reached and tick totals, plus the tuning change list. Rerunning the candidate must reproduce the same rows.
2. **Options.** For every blueprint tower, mastery, hybrid and relic, count distinct competent Knight runs with a legal, affordable opportunity, runs taking it, and wins in each group. A free offered pick is affordable. Count a tower when built, a mastery when bought, a hybrid when fused and a relic when acquired. Also tabulate the three starting towers separately. Measure adoption among at least 30 eligible **winning** runs. Adoption outside the inclusive 10–80% band triggers test 3. Its verdict comes from the paired outcomes. For example, 25 takes in 30 eligible wins (83⅓%) send the option to paired testing. For sparse options use the preregistered supplemental seeds 200–2199 in ascending order until the denominator reaches 30 or the list ends. Keep these separate from the main win-rate cohort. Below 30, report insufficient evidence and leave that option open.
3. **Disputed choices.** For every out-of-band option or suspected dominant or useless choice, preregister the alternate action, placements, tie-breaks and use actions for both branches before running any fork. Use the best legal alternative under the frozen policy (the other mastery, the unfused parents, another card, or saving the gold if needed). Take the first 30 distinct eligible seeds in ascending order from the main cohort, then the supplemental list as needed. Fork at the first affordable opportunity from identical state and random inputs. Force one choice in each branch.

   For transaction relics preregister the first legal opportunity, the transaction, its funding and its fallback if unaffordable. Exercise the same transaction in both branches at their actual prices. For Scrap Dealer, in the first later countdown with an ordinary fully paid level-1 attacker from a previous wave and a free replacement site, sell it and redeploy the same type. Choose the lowest row then column for the sale and the best other free site by that type’s footprint, then row and column. Check each branch’s ability to fund the replacement before selling. Record an unaffordable action as a hold. For Quartermaster use the first build of a floor. For Early Bird call at the qualifying deadline. For Ember Purse compare the next floor settlement. For Apprentice and Master Smith preregister the first legal mastery or fusion, including the site, parents where applicable, and the purchase or hold at each branch’s price. Resume the frozen policy around these scripted actions. Report use opportunities and actual uses; a relic with no exercised use in the forks remains open.

   Include losses. Publish actions, spend and terminal outcomes for both branches per seed. Compare in this order and stop at the first difference: win over loss, higher floor reached, fewer leak events, then more remaining lives. Only when all four match, prefer lower net spend since the fork (shards first, then gold after refunds). A complete tie counts for neither branch. Pass when each branch wins this comparison on at least three distinct seeds among the 30 forks. If one branch wins the run on all 30 and the other loses all 30, the comparison is 30–0 regardless of spend and the option fails. Apply this verdict independently of adoption. With fewer than 30 eligible forks, report insufficient evidence and keep the option open. With 30 forks and a failed test, revise and retest while the rules-cut window is open. Apply the §9 release decision at cutoff.

4. **HP and kill traces.** Run Knight/Calm fixture seed 0 on Mill Stream and 1 on Old Crossroads from a fresh floor 1, patterns 1, 3, 1, 2. Run seed 0 on Frozen Lake and 1 on Twin Passes from floor 5, patterns 1, 2, 1, 2, 4. For the standalone floor-5 fixtures start with Knight's 20 lives, ordinary floor gold, the starting trio, no relics and zero shards. Use the competent policy. These fixed map/pattern inputs are separate from the random cohort. Log by tick or event: spawn ID and lane, purchases and running wallet, tower coordinates, target IDs, range entry/exit, attacks and impacts, HP/shield changes and refills, leak HP and lives. Pass if both opening maps clear with wave 1 leak-free, both middle floors clear with at least one shielded enemy killed on wave 5, purchases are legal, and a replay reproduces the ledger. Arithmetic checks: four opening Ballistas give 94.55 raw single-target DPS against 68.75 incoming Goblin HP/s; one 55-HP Goblin takes three separate 26-damage hits. The floor-5 wave-5 Shieldbearer has 568 HP and 262 shield: 16 unmodified 52-damage hits with no refill.
5. **Summit.** Reproduce the arithmetic in §11.3, then run the complete six-wave Spire Gate on Knight/Calm fixture seed 0 with 20 lives, all three blueprints, no relics, ordinary starting gold and the two actual routes. Record and replay one legal winning purchase and input sequence, which may be hand-authored. Keep every escort, split, summon, shield, phase, projectile and gate event active. Include all fields from test 4, plus Warden HP at every tower range entry/exit, phase change and death position. Pass only on a kill on route index 0 with affordable purchases, balanced cash ledger, a single final award and an identical replay. Also publish the full summit from the lowest-numbered **main-cohort** competent Knight win with its actual door, relics, lives and spending. Include terminal fixtures for an ordinary spawn gap, a pending birth, Warden kill plus lethal ordinary escape on the same tick, and a living Warden crossing the gate. For the placement check, use seed 0 in an isolated Warden fixture with Railguns at (8,4) and (10,4), Brittle at (7,4), level-3 Venom at (11,4) and level-1 Ballista at (12,3). Replay on index 0 and again with only the test route overridden to index 1. Report shots, damage by source, death position or HP at escape on each route. The two ledgers must reproduce at the game tick rate. Only the full-wave run with the normal route counts toward the summit win.
6. **Time.** The median simulated active combat time of main-cohort Knight wins must be at most 30 minutes at 1×. Report combat per floor. Before content lock time human Knight attempts starting with seeds 0 and 1, then use successive seeds until at least two distinct seeds have completed winning timings or the reserved window closes. Keep every attempt in the report. Let players use 2× freely. Record non-overlapping wall-clock countdown/build, active combat, choice-screen and pause time by floor and log speed changes. Time from entering difficulty selection through the result, assigning transitions to the incoming screen. Pass with at least two completed wins on distinct seeds and a median total of **all won** runs, including pauses, of 25–35 minutes. With fewer than two winning seeds the timing target remains unverified. Use the mean of the middle two observations for an even sample. Report losses separately.

### 11.3 Summit arithmetic

For a clean Knight/Calm floor 10, these are the scheduled counts and full kill gold under §§3 and 5. The cash check assumes every enemy dies and uses ordinary bounties. It excludes optional early calls and relic income.

| Wave | Counts in spawn-group order | Kill gold | Clear gold |
|---|---|---:|---:|
| 1 | 20 Dire Wolves, 30 Imps | 120 | 30 |
| 2 | 16 Raiders, 5 Shamans | 141 | 35 |
| 3 | 6 Shieldbearers, 16 Snow Stalkers | 180 | 40 |
| 4 | 9 Magma Blobs, their 18 Bloblings, 11 Wraiths | 218 | 45 |
| 5 | 6 Shieldbearers, 9 Wraiths, 8 Shamans | 246 | 50 |

Through wave 5, total purchasing power is **510 + 905 + 200 = 1,615 gold**. Two Railguns at 465 each, a Brittle Beacon at 310, a level-3 Venom Spire at 215 and a level-1 Ballista at 60 cost **1,515**, leaving 100. Wave 6 allocates 179 points to 90 Imps and spawns the free Warden on index 0. Its summons follow that lane.

Against the 4,500-HP Warden, one Railgun averages **64.55 / 90.36 DPS** outside/inside Brittle before half HP, and **68.18 / 95.45 DPS** afterward. The armored hit is 150 − 8, the unarmored hit is 150, the interval is 2.2 s and Brittle multiplies damage by 1.4. Level-3 poison gives 17.0 / 23.8 per second while applied. The Warden needs **2.22 s per tile** at 0.45 outside the Beacon, **3.70 s** at 0.45 × 0.60 inside it during phase one, and **1.48 s** at 0.45 × 1.5 throughout phase two. Actual damage depends on placement, discrete shots, target selection and time on the assigned route. Test 5 establishes the kill with the full wave in play.
