# Three-minute live demo

## Prepare before the audience arrives

Use three desktop copies of the project in separate working folders. Each game reads its own `data/savegame.dat` when you press **L**, and **K** replaces that slot. Reaching the first Tank wave, paying for a fusion pair, and waiting through the first undefended wave belong in rehearsal. Prepare these three saves through normal play:

| Working folder | State to save with K during BUILD |
| --- | --- |
| Combat | Clear wave 4. For a rehearsal build, follow the opening of `HeadlessSimulation.prepareReferenceWave`: start with Arrow at (6,4) and (2,3), then add Cannon at (3,3) and Ice at (3,2) before waves 2 and 3. Sell the rehearsal towers and save with at least 225 gold and clear grass at (2,2), (3,2), and (3,3). Coordinates count columns and rows from zero at the top left. |
| Fusion | In a later build phase, prepare two Arrow towers sharing an edge, one level 2 and one level 3. Keep at least 60 gold for the last upgrade. Save, note the two tiles, and rehearse selecting the level-2 tower. |
| Defeat | Start wave 1 with an empty map. After eight Grunts escape, save in BUILD with 12 lives and wave 1 cleared. Wave 2 sends twelve more Grunts. |

Compile each copy beforehand using the desktop instructions in [README.md](../README.md). In the fusion and defeat folders, launch fresh games and press **Esc** during the initial countdown. Leave those windows paused at 1× with their saves on disk. At the start of the demo, launch the combat copy from its project root. The budgets below total **180 seconds**.

## Live sequence

1. **0:00–0:12 · 12 s · Start and load.** Run `java -cp bin towerdefense.Main` in the combat folder. Point to 20 lives, 150 gold, and the countdown from 20 seconds. Press **L** before it expires: the HUD changes to wave 4 cleared with a fresh 10-second countdown. **Say:** “World restores player and tower values from a SaveData object.”

2. **0:12–0:34 · 22 s · Build all three.** Left-click grass at (2,2), hover over Arrow to show its green range circle, then click the option. Repeat with Cannon at (3,2) and Ice at (3,3), showing each preview before buying; the costs are 50, 100, and 75 gold. Finish placing them as wave 5 starts automatically. **Say:** “BuildMenu gets the choices from TowerType, and each type creates its own tower subclass.”

3. **0:34–0:55 · 21 s · Watch combat and pause.** Watch near the first bend as the Tanks pass: an arrow follows one enemy, a cannon shell bursts and pushes nearby enemies back, and the blue Ice pulse slows enemies in range. Point to the damage numbers and HP bars. Press **Esc** to show the campaign’s Resume and Restart buttons. Point out that one click on Restart or one press of R immediately returns the campaign to preparation for wave 1. Press Esc again to resume, then **F** to show 2× speed. **Say:** “Tower.update handles timing and range for every tower, then each subclass supplies its own attack.”

4. **0:55–1:11 · 16 s · Inspect the tower menu.** Click the Arrow tower and press **T**; the HUD changes from First to Nearest. Click Ice and press its locked targeting option marked **ALL**; the side panel explains that Ice affects every enemy in range. Right-click to close the menu. **Say:** “Changing the Arrow’s targeting strategy changes which enemy the same tower chooses.”

5. **1:11–1:33 · 22 s · Upgrade and fuse.** Switch to the paused fusion window, press **Esc**, then **L**. Click the level-2 Arrow and press **U** promptly to spend 60 gold and gain its third dot. Hover over Fuse to outline the neighbouring partner and preview Elite range; press **M**. The partner’s tile is freed and the selected tower gains a gold star, 45 damage and range 4.0. Fusion also works if the countdown expires during the explanation. **Say:** “World checks the pair, and the surviving Tower takes over both investments.”

6. **1:33–1:56 · 23 s · Save, sell and restore.** Switch to the paused defeat window. Press **Esc**, then **L** to load the undefended checkpoint. Click empty grass and choose Arrow, then press **K** immediately. Click that tower, press **S** to sell it, and press **L** again before the countdown expires. The tower reappears and the gold balance returns to its saved value. Press **Esc** immediately to hold the restarted countdown while you explain. **Say:** “SaveGameStore writes plain tower values, and World rebuilds a tower with the saved position and investment.”

7. **1:56–2:29 · 33 s · Lose the base.** Press **Esc** to resume, select the restored Arrow and press **S** again so the map is empty. Press **F** for 2× and **Space** during BUILD to start wave 2. Watch the Grunts walk the road; each escape removes one life, flashes red and shakes the map. The twelfth escape takes the last life and triggers the defeat shake and name prompt. **Say:** “World announces escapes through GameListener, so GameStats can count them while ScreenFeedback shakes the map.”

8. **2:29–2:49 · 20 s · Record the score.** Enter a name in the prompt and confirm. Show the GAME OVER title, one cleared wave, zero kills, and the ranked high-score table; on a fresh score file the new row is highlighted. **Say:** “HighScoreStore sorts the entries by score and keeps the best ten.”

9. **2:49–3:00 · 11 s · Restart.** After recording the result, press **R** once and point to the empty map, 20 lives, 150 gold and wave 0. **Say:** “World.restart resets the player, counters and object managers for a fresh game on the same map.”
