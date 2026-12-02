# 塔防游戏 PRD（EE3206 Group Project）

版本 1.0 · 2026-12-02 · 配套文件：`HANDOFF.md`（给实现者）

## 1. 概述

用 Java + Swing 做一个单机 2D 塔防游戏。敌人沿固定路线从出生点走向基地，玩家花金币在路边建塔拦截。撑过 10 波获胜，生命值扣到 0 失败。

选这个题目是因为它有画面、能现场演示，而且课上讲的每个 OOP 知识点在里面都有自然的用处（见第 2 节对照表）。

**课程对 project 的要求**（来自 L1 课件 Assessment 页）

- Group Project，占总成绩 15%，3–5 人一组
- 评分依据：final report 和 source code 的质量，同时考虑每个组员的贡献
- 提交截止：Week 14 周六（确切日期见第 10 节）

**目标**

- G1：一局完整可玩，从第 1 波打到胜利或失败，不崩溃。
- G2：每个课程知识点在代码里都有一处真实用法，报告里能指到具体的类和方法。
- G3：组员能看懂并讲清楚每个类，所以只用课上教过的语言特性。
- G4：3 分钟内能演示完：建塔、三种塔的不同攻击方式、升级、一波 Boss、胜负结算。

**不做**

- 联网、多人、音效、图片素材（所有图形用 `Graphics2D` 画几何形状）
- 地图编辑器、选关界面（地图从文件读，换文件就是换关）
- 第三方库和构建工具（Maven、Gradle）

## 2. 课程知识点对照

| Lecture topic | Where the project uses it |
|---|---|
| Objects & Classes (encapsulation) | `Player`: `gold` and `lives` are private and change only through `earn()`, `spend()`, `loseLives()`, which validate their input |
| Inheritance | `GameObject` → `Enemy` → `Grunt` / `Runner` / `Tank` / `Boss`; `Tower` → 3 types; `Projectile` → 2 types |
| Polymorphism | One loop updates and draws every object. `Tank.takeDamage()` applies armor, `Boss.applyEffect()` ignores slow, each tower overrides `attack()` |
| Abstract classes | `GameObject`, `Enemy`, `Tower`, `Projectile`, `StatusEffect` |
| Interfaces | `Renderable` (implemented by `GameObject` and `GameMap`), `TargetingStrategy`, `GameListener`; the standard `Runnable` and `Serializable` |
| Generics | `GameObjectManager<T extends GameObject>` (bounded type), one generic method, one wildcard parameter `Collection<? extends Renderable>` |
| Exceptions | Custom checked hierarchy `GameException` → `ConfigFormatException`, `InvalidPlacementException`, `InsufficientGoldException`; `assert` in tests |
| I/O | Map and waves read from text files; high scores written to a text file; save game with `ObjectOutputStream` and `Serializable` |
| Multithreading | Game loop runs on its own thread: `Runnable`, `volatile`, `synchronized`, `join()` |
| Functional programming | Lambdas as event listeners; streams, `Comparator` and `Optional` in targeting strategies; constructor references in `TowerType` |
| GUI (Swing) | `JFrame`, custom `JPanel.paintComponent()`, `MouseAdapter`, `KeyListener`, `JButton` |

## 3. 游戏规则

### 3.1 一局的流程

```
BUILD --(Start Wave)--> WAVE --(wave cleared)--> BUILD ... --(wave 10 cleared)--> VICTORY
                          |
                          +--(lives reach 0)--> GAME_OVER
BUILD / WAVE <--(P)--> PAUSED
```

- 建塔、升级、出售在 BUILD 和 WAVE 两个状态下都可以做。
- 一波清完的条件：这一波的敌人已全部生成，并且场上没有存活的敌人。
- VICTORY 和 GAME_OVER 时显示结算（分数、清掉的波数、击杀数），按 R 重新开始。

### 3.2 地图

- 20 列 × 12 行，每格 40 px。地图区 800 × 480，右侧 200 px 侧栏，窗口内容区 1000 × 480。
- 格子坐标 (col, row)，左上角是 (0, 0)。模型里的位置、射程、速度都以"格"为单位（`double`），绘制时乘以 40。
- 地图文件 `data/maps/level1.txt`：12 行，每行 20 个字符，没有注释行。

| Char | Meaning |
|---|---|
| `.` | buildable ground |
| `#` | path |
| `S` | spawn point (exactly one) |
| `B` | base (exactly one) |
| `X` | blocked: cannot build, cannot walk |

`level1.txt` 的内容：

```
..........XXXX......
S####.............XX
....#.............XX
....#....#######....
....#....#.....#....
....#....#.....#....
....######.....#....
...............#....
...............#....
...............####B
X...................
XX...XXXX...........
```

- 路径从 `S` 出发，沿上下左右相邻的 `#` 走到 `B`，必须唯一且不分叉。敌人沿格子中心的连线移动。
- 这张图的路径共 34 格（含 `S` 和 `B`），长度 33 格。
- 加载时要校验：尺寸、非法字符、`S` 和 `B` 各一个、路径连通且不分叉。不合法就抛 `ConfigFormatException`，带文件名和行号。

### 3.3 敌人

| Type | Base HP | Speed (tiles/s) | Reward (gold) | Lives lost | Special | Look |
|---|---|---|---|---|---|---|
| `GRUNT` | 60 | 1.5 | 5 | 1 | none | green circle |
| `RUNNER` | 35 | 3.0 | 6 | 1 | none | small yellow diamond |
| `TANK` | 300 | 0.9 | 15 | 2 | armor 6: every hit is reduced by 6, minimum 1 | large grey square |
| `BOSS` | 1500 | 0.7 | 100 | 5 | immune to slow | large dark-red circle |

- 实际 HP = round(Base HP × (1 + 0.20 × (wave − 1)))。第 10 波是 2.8 倍，Boss 的 HP 是 4200。
- 击杀金币不随波次变化。
- 每个敌人头顶有血条。

### 3.4 塔

| Type | Cost | Range (tiles) | Damage | Interval (s) | Behaviour |
|---|---|---|---|---|---|
| `ARROW` | 50 | 3.0 | 10 | 0.4 | Fires a homing arrow at one target |
| `CANNON` | 100 | 2.5 | 40 | 1.5 | Fires a shell; on impact every enemy within 1.25 tiles takes full damage |
| `ICE` | 75 | 2.0 | 0 | 1.5 | No projectile. Each pulse slows every enemy in range to 70% speed for 1.5 s |

升级（每座塔最高 3 级）：

| Type | L1 | L2 | L3 | Upgrade cost L1→L2 | L2→L3 |
|---|---|---|---|---|---|
| `ARROW` damage / range | 10 / 3.0 | 15 / 3.25 | 20 / 3.5 | 40 | 60 |
| `CANNON` damage / range | 40 / 2.5 | 60 / 2.75 | 80 / 3.0 | 80 | 120 |
| `ICE` speed factor / range | 0.7 / 2.0 | 0.6 / 2.25 | 0.5 / 2.5 | 60 | 90 |

规则：

- 只能建在 `.` 上，一格一座塔。
- 出售返还 floor(60% × 这座塔的累计投入)。例：L1 Arrow 返还 30，L3 Arrow（累计 150）返还 90。
- 塔只有在射程内有敌人时才开火或发出脉冲。
- 弹道速度 10 格/秒。Arrow 飞行途中目标死亡就消失。Shell 飞向目标，目标中途死亡就飞到它最后的位置爆炸。
- 减速不叠加。同一个敌人身上只有一个减速效果；新的减速到来时，速度系数取两者中较小的，持续时间重置为 1.5 秒。
- 索敌策略有三种：`FIRST`（离基地最近，默认）、`NEAREST`（离塔最近）、`STRONGEST`（当前 HP 最高）。Arrow 和 Cannon 可以逐塔切换，Ice 不需要。
- 塔的等级用 1–3 个小圆点显示在塔上。

三种塔对比：Arrow 的单体输出最高（25 DPS），但打 Tank 只剩 10 DPS；Cannon 打 Tank 仍有约 22.7 DPS，而且能打一片；Ice 不造成伤害，作用是让敌人在别的塔的射程里多待一会儿。

### 3.5 波次

| Wave | Composition | Enemies | HP multiplier |
|---|---|---|---|
| 1 | 8 Grunt | 8 | 1.0 |
| 2 | 12 Grunt | 12 | 1.2 |
| 3 | 8 Grunt, 6 Runner | 14 | 1.4 |
| 4 | 14 Grunt, 8 Runner | 22 | 1.6 |
| 5 | 10 Grunt, 3 Tank | 13 | 1.8 |
| 6 | 16 Runner, 10 Grunt | 26 | 2.0 |
| 7 | 6 Tank, 12 Grunt | 18 | 2.2 |
| 8 | 20 Grunt, 12 Runner, 4 Tank | 36 | 2.4 |
| 9 | 8 Tank, 16 Runner | 24 | 2.6 |
| 10 | 1 Boss, 20 Grunt, 6 Tank | 27 | 2.8 |

波次文件 `data/waves/level1.txt`。`#` 开头的是注释行，其余每行是一组敌人。同一波里的各组并行生成，各自从 `startDelay` 秒开始，每隔 `interval` 秒出一个。

```
# wave, enemyType, count, intervalSeconds, startDelaySeconds
1, GRUNT, 8, 1.0, 0
2, GRUNT, 12, 0.8, 0
3, GRUNT, 8, 0.8, 0
3, RUNNER, 6, 0.5, 7
4, GRUNT, 14, 0.6, 0
4, RUNNER, 8, 0.5, 9
5, GRUNT, 10, 0.6, 0
5, TANK, 3, 2.5, 4
6, RUNNER, 16, 0.4, 0
6, GRUNT, 10, 0.5, 3
7, TANK, 6, 2.0, 0
7, GRUNT, 12, 0.5, 2
8, GRUNT, 20, 0.4, 0
8, RUNNER, 12, 0.4, 5
8, TANK, 4, 2.0, 8
9, TANK, 8, 1.5, 0
9, RUNNER, 16, 0.35, 4
10, BOSS, 1, 0, 0
10, GRUNT, 20, 0.5, 2
10, TANK, 6, 2.0, 6
```

### 3.6 经济与计分

- 初始金币 150，初始生命 20。
- 清完第 n 波奖励 20 + 5n 金币。
- 分数：每次击杀 = 该敌人的金币奖励 × 10；清完第 n 波 = 100 × n；胜利时额外加 剩余生命 × 50。

### 3.7 操作

| Action | Mouse | Key |
|---|---|---|
| Choose a tower type to build | click its button in the side panel | `1` / `2` / `3` |
| Place the tower | click a tile (hover shows a range circle: green = valid, red = invalid) | |
| Cancel build / deselect | right-click | `Esc` |
| Select an existing tower | click it (shows range and stats) | |
| Upgrade / sell selected tower | side-panel buttons | `U` / `S` |
| Cycle targeting mode of selected tower | side-panel button | `T` |
| Start next wave | side-panel button | `Space` |
| Pause / resume | side-panel button | `P` |
| Toggle 1× / 2× speed | side-panel button | `F` |
| Restart after the game ends | | `R` |

所有操作失败的情况（金币不够、位置不能建）都在侧栏的消息行里显示原因，不弹窗。

### 3.8 平衡性

上面的数值用一个简化模型模拟过（命中没有飞行时间，建塔位置按覆盖路径最多来选）：

| Build strategy | Result |
|---|---|
| No towers | Loses in wave 2 |
| Arrow towers only | Loses in wave 9 |
| Arrow + Cannon, no Ice | Loses in wave 10 |
| At most 5 towers, all upgraded | Loses in wave 10 |
| Mixed build of all three types with upgrades | Wins with 16 of 20 lives |

真实游戏里弹道有飞行时间，会比模拟略难。实现后如果手感不对，允许在 ±20% 内调整数值，改动要记录下来。

## 4. 功能需求

优先级：P0 是必须有的最小可玩版本，P1 是完整版，P2 是加分项。

| ID | Pri | Requirement | Acceptance |
|---|---|---|---|
| FR-01 | P0 | Load the map from a text file and draw it | `level1.txt` displays correctly; a malformed file shows an error dialog naming the file and line, then exits cleanly |
| FR-02 | P0 | Load waves from a text file | The 10 waves match §3.5; a malformed line reports file and line |
| FR-03 | P0 | Enemies (all 4 types) spawn on schedule, follow the path, and cost lives at the base | A Grunt takes 22 s from `S` to `B`; lives drop by the table value |
| FR-04 | P0 | Place an Arrow tower with validation and hover preview | Cannot build on path, blocked or occupied tiles, or without enough gold; each case shows its own message |
| FR-05 | P0 | Towers attack automatically; projectiles, HP bars and deaths are visible; kills pay gold | Gold rises by exactly the reward on each kill |
| FR-06 | P0 | Wave control: start wave, detect wave cleared, pay the bonus | Bonus after wave n is 20 + 5n |
| FR-07 | P0 | Win / lose detection, end screen, restart | With no towers the game is lost in wave 2 |
| FR-08 | P0 | HUD: gold, lives, wave n/10, score, state, message line | Values update within 0.1 s |
| FR-09 | P0 | Pause and resume | Nothing moves while paused |
| FR-10 | P1 | Cannon and Ice towers, slow effect, Tank armor, Boss slow immunity | Behaviours match §3.3 and §3.4 |
| FR-11 | P1 | Select a tower; upgrade to L3; sell | Costs, stats and refund match §3.4 |
| FR-12 | P1 | Per-tower targeting mode | Switching mode visibly changes which enemy is shot |
| FR-13 | P1 | 2× speed | Game outcome is the same as at 1× |
| FR-14 | P1 | High scores: top 10 kept in `data/scores.txt`, shown on the end screen | Scores survive restarting the program |
| FR-15 | P2 | Save and load in the BUILD state (`data/savegame.dat`) | After loading, wave, gold, lives, score and all towers are restored |
| FR-16 | P2 | Visual polish: ice pulse ring, explosion flash, floating "+gold" text | |

## 5. 设计

### 5.1 类层次

```
GameObject (abstract)        position, alive flag; update(), render()
├─ Enemy (abstract)          hp, speed, reward, progress along the path, status effect
│  ├─ Grunt
│  ├─ Runner
│  ├─ Tank                   overrides takeDamage(): armor
│  └─ Boss                   overrides applyEffect(): ignores slow
├─ Tower (abstract)          level, cooldown, targeting strategy; abstract attack()
│  ├─ ArrowTower
│  ├─ CannonTower
│  └─ IceTower
└─ Projectile (abstract)     homing movement; abstract onImpact()
   ├─ Arrow
   └─ Shell

StatusEffect (abstract)      duration, tick(), isExpired()
└─ SlowEffect
```

接口：

| Interface | Methods | Implemented by |
|---|---|---|
| `Renderable` | `render(Graphics2D g)` | `GameObject`, `GameMap` |
| `TargetingStrategy` | `Optional<Enemy> select(List<Enemy> inRange, Tower tower)` | three lambdas: `FIRST`, `NEAREST`, `STRONGEST` |
| `GameListener` | `onEnemyKilled`, `onEnemyEscaped`, `onWaveCleared`, `onGameEnded` | `SidePanel`, `GameStats` |

其余主要的类：`World`（持有所有对象，负责每一帧的更新）、`Player`、`GameMap`、`PathRoute`、`WaveManager`、`EnemyFactory`、`GameObjectManager<T>`、`GameConfig`（所有数值常量）、`GameLoop`，以及枚举 `GameState`、`TileType`、`EnemyType`、`TowerType`。

### 5.2 设计模式

| Pattern | Where | Why |
|---|---|---|
| Template Method | `Tower.update()` handles cooldown and the range query, then calls the abstract `attack()` | The shared logic is written once; subclasses only say how they attack |
| Strategy | `TargetingStrategy` | Target choice changes at runtime without subclassing towers |
| Factory | `EnemyFactory.create(type, wave)`, `TowerType.create(col, row)` | The wave loader builds enemies from names in a text file |
| Observer | `GameListener` | UI and statistics react to game events; the model never refers to Swing |

### 5.3 线程模型

- 游戏循环在单独的线程上跑（`GameLoop implements Runnable`）。逻辑用固定步长 1/60 秒更新，每圈更新世界、请求重绘，然后 `sleep` 一小段时间。2× 速度就是同样的时间里多更新一倍的步数，所以结果和 1× 完全一样。
- 只有一把锁：`World` 对象。游戏线程更新、Swing 线程绘制、Swing 线程处理点击，三处都在 `synchronized (world)` 里进行。
- 关窗口时把 `volatile boolean running` 置为 false，再 `join()` 等游戏线程结束。

### 5.4 异常

```
GameException (checked)
├─ ConfigFormatException       bad map or wave file; carries file name and line number
├─ InvalidPlacementException   tile is not buildable or is occupied
└─ InsufficientGoldException   carries the required and the available amount
```

文件不存在走标准的 `IOException`。参数非法这类编程错误用 unchecked 的 `IllegalArgumentException`，报告里正好对比 checked 和 unchecked。

### 5.5 数据文件

| File | Format | Used by |
|---|---|---|
| `data/maps/level1.txt` | text grid, §3.2 | `MapLoader` |
| `data/waves/level1.txt` | CSV, §3.5 | `WaveLoader` |
| `data/scores.txt` | CSV: name, score, wavesCleared, date | `HighScoreStore` |
| `data/savegame.dat` | Java serialization of a small `SaveData` object | `SaveGameStore` |

## 6. 非功能需求

| ID | Requirement |
|---|---|
| NFR-1 | JDK standard library only. Compiles with plain `javac` without warnings on JDK 21 or later (the lab machines in the course notes run JDK 25) |
| NFR-2 | Smooth at about 60 FPS with 40 enemies on screen (wave 8 has 36) |
| NFR-3 | Game logic runs without a window, so tests need no GUI |
| NFR-4 | No user action can crash the game; every error is caught and shown as a message |
| NFR-5 | Readable code: header comment on every file, Javadoc on public methods, no method over about 40 lines, no class over about 300 lines |
| NFR-6 | Every tuning number lives in `GameConfig` |

## 7. 里程碑

每个里程碑结束时游戏都能运行，时间不够就停在那一步交。

| Milestone | Content | Covers |
|---|---|---|
| M1 Skeleton | Map loads and draws; one Grunt walks from `S` to `B`; lives drop | FR-01, part of FR-03 |
| M2 Combat | Place Arrow towers; projectiles, HP bars, kills pay gold | FR-04, FR-05 |
| M3 Full loop | Waves from file, all 4 enemies, wave control, win / lose, HUD, pause | FR-02, 03, 06–09 (P0 complete) |
| M4 Depth | Cannon, Ice, slow, upgrade, sell, targeting modes, 2× speed | FR-10–13 |
| M5 Persistence | High scores, save / load, visual polish, README, report material | FR-14–16 |

如果截止日期是 2026-12-05（周六），建议的节奏：

| Day | Work |
|---|---|
| Wed 12/2 | M1–M3 |
| Thu 12/3 | M4 |
| Fri 12/4 | M5, code freeze, report draft |
| Sat 12/5 | buffer, final check, submit |

## 8. 交付物

- 源代码：`src/`、`data/`、`README.md`（怎么编译、运行、操作）
- 报告素材：类图、"OOP 概念 → 代码位置"对照表、运行截图
- Final report：由组员撰写，格式以 project 说明为准

## 9. 分工建议

评分会看每个组员的贡献，所以按模块分，每人对自己的模块负责，并且要能讲清楚里面的类。

| Member | Module | Main classes |
|---|---|---|
| A | Core and threading | `World`, `GameLoop`, `Player`, `WaveManager`, `GameConfig` |
| B | Enemies and effects | `Enemy` and its 4 subclasses, `EnemyFactory`, `StatusEffect`, `SlowEffect` |
| C | Towers and projectiles | `Tower` and its 3 subclasses, `Projectile`, `Arrow`, `Shell`, `TargetingStrategy` |
| D | UI | `GameFrame`, `GamePanel`, `SidePanel`, input handling |
| E | I/O, exceptions, tests, report | loaders and stores, exception classes, `HeadlessSimulation`, report editing |

3 人时合并为 A+E、B+C、D；4 人时合并为 A、B+C、D、E。

## 10. 待确认

1. **Project 详细说明。** 课件说会另外发布，课程文件夹里没有。需要确认有没有题目范围限制、报告格式、是否要现场演示。
2. **截止日期。** 课件写的是 Week 14 周六。如果 11 月 28 日那次 Quiz 2 是 Week 13，截止就是 2026-12-05。
3. **组员人数和分工。**
4. **AI 工具的使用规定。** L1 课件对这门课用 ChatGPT / Codex 的态度是 "Not recommended"。Project 说明里如果有更明确的规定，以它为准。
5. **源文件头注释的内容。** 课件要求 coursework 的每个程序开头写姓名、学号、班别、日期和简介。
6. **包名。** 本文档默认用 `towerdefense`。如果 project 说明要求和课件示例一样的包名前缀，只需改这一处。
