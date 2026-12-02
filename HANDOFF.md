# HANDOFF：塔防游戏实现交接（EE3206 Group Project）

写给负责实现的人，可以是 coding agent，也可以是组员。动手前先完整读一遍同目录下的 `PRD.md`。

## 1. 任务

从零实现 `PRD.md` 描述的塔防游戏：Java + Swing，按 M1 到 M5 的顺序做，每个里程碑结束时都能编译、运行、通过测试。目前没有任何代码。

这是一门 OOP 课的小组作业。评分看源代码质量、报告和每个组员的贡献，组员要能当面讲清楚每个类。所以代码的首要标准是清楚、好讲，其次才是功能多。

**信息优先级**：`PRD.md` 里的规则和数值 > 本文件 > 你自己的判断。两份文档有冲突，或者 PRD 没写清楚，先停下来问，不要自己猜一个实现掉。

## 2. 环境

- JDK 21 或更高（课程机房是 JDK 25）。开工前跑 `java -version` 确认。
- 只用 JDK 标准库。不用 Maven、Gradle，不引入任何第三方 jar。
- 工程是最简单的 `src/` + `bin/` 结构，和课程 assignment 的结构一致。
- 所有命令都在工程根目录下执行，数据文件用相对路径 `data/...` 读取。

```
# compile (macOS / Linux)
javac -d bin $(find src -name "*.java")

# compile (Windows)
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt

# run the game
java -cp bin towerdefense.Main

# run the tests (assertions must be enabled)
java -ea -cp bin towerdefense.test.HeadlessSimulation
```

## 3. 工程结构

```
TowerDefense/
├─ PRD.md
├─ HANDOFF.md
├─ README.md
├─ data/
│  ├─ maps/level1.txt
│  └─ waves/level1.txt
├─ docs/
│  ├─ class-diagram.md
│  └─ oop-mapping.md
└─ src/towerdefense/
   ├─ Main.java
   ├─ core/         World, Player, GameConfig, GameState, GameLoop,
   │                WaveManager, SpawnGroup, GameListener, GameStats
   ├─ map/          GameMap, TileType, PathRoute
   ├─ entity/       GameObject, GameObjectManager, Renderable
   │  ├─ enemy/     Enemy, Grunt, Runner, Tank, Boss, EnemyType, EnemyFactory
   │  ├─ tower/     Tower, ArrowTower, CannonTower, IceTower, TowerType,
   │  │             TargetingStrategy, Targeting
   │  └─ projectile/  Projectile, Arrow, Shell
   ├─ effect/       StatusEffect, SlowEffect
   ├─ io/           MapLoader, WaveLoader, HighScoreStore, SaveGameStore, SaveData
   ├─ exception/    GameException, ConfigFormatException,
   │                InvalidPlacementException, InsufficientGoldException
   ├─ ui/           GameFrame, GamePanel, SidePanel
   └─ test/         HeadlessSimulation
```

类名和包可以按需要小幅调整，但 PRD 第 5.1 节的继承层次和三个接口必须保留。`bin/` 不提交。

## 4. 硬性规则

| # | Rule | Reason |
|---|---|---|
| R1 | Use only language features taught in the course: classes, inheritance, abstract classes, interfaces, generics, exceptions, `java.io`, threads with `synchronized`, lambdas, streams, `Optional`, Swing. Also allowed: enums, standard collections, `javax.swing.Timer`, `SwingUtilities.invokeLater`. Not allowed: records, sealed types, pattern matching, `var`, reflection, annotations other than `@Override` and `@FunctionalInterface`, `java.util.concurrent` collections | The group has to explain every line |
| R2 | Apart from `Main` and the `ui` package, no class may import `javax.swing.*`. They may use `java.awt.Graphics2D` and `java.awt.Color` to draw themselves | Game logic must run without a window |
| R3 | Every field is `private`. No public mutable fields. State changes go through methods that validate their arguments | Encapsulation is graded |
| R4 | Behaviour that differs by type is done by overriding methods. No `instanceof` chains, no `switch` on a type enum to decide behaviour | Polymorphism is the point of the project |
| R5 | One lock only: the `World` object. The game thread updates inside `synchronized (world)`; `paintComponent` and every input handler do the same | Simple to reason about, no deadlock |
| R6 | Every number from PRD §3 is a named constant in `GameConfig`. No magic numbers elsewhere | Tuning in one place |
| R7 | No randomness in game logic. The same inputs always give the same game | Tests must be repeatable |
| R8 | Code, comments, Javadoc and all on-screen text are in English | The report and the course are in English |
| R9 | Every source file starts with the header below. Every public class and public method has Javadoc | Course convention for coursework |
| R10 | No image or sound files. Draw everything with `Graphics2D` shapes | Nothing to license, nothing to lose |
| R11 | Do not change any number or rule from the PRD silently. If something has to change, make the change and list it in the report-back | The documents must stay true |

文件头模板（`TODO` 留给组员填，不要编造）：

```java
/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: One or two sentences on what this class is for.
 */
```

## 5. 实现顺序

每个里程碑的完成标准：编译没有 warning，对应的测试通过，游戏能启动并做到表里写的事。完成后做一次 git commit，提交信息以 `M1:`、`M2:` 这样开头。

| Milestone | Build | Done when |
|---|---|---|
| M1 | `GameConfig`, map loading and validation, `Player`, `GameObject`, `Enemy`, `Grunt`, `World`, `GameLoop`, `GameFrame`, `GamePanel` | The window shows the map; one Grunt walks from `S` to `B` in 22 s and lives drop to 19. T1–T3 pass |
| M2 | `Tower`, `ArrowTower`, `Projectile`, `Arrow`, placement with validation and hover preview, HP bars, gold | Arrow towers can be placed and kill Grunts; each kill pays 5 gold. T5–T6 pass |
| M3 | Wave loading, `WaveManager`, `EnemyFactory`, the other three enemies, game states, HUD in `SidePanel`, pause, restart | A full 10-wave game can be played with Arrow towers only. T4, T7, T10, T13 pass |
| M4 | `CannonTower`, `Shell`, `IceTower`, `SlowEffect`, upgrade, sell, targeting modes, 2× speed | T8, T9, T11, T12 pass |
| M5 | High scores, save / load, visual polish, `README.md`, `docs/` | Scores survive a restart; a saved game loads back exactly |

**做完 M3 先停下来汇报**，等人试玩确认手感和画面之后再做 M4。

## 6. 容易做错的细节

**固定步长。** 逻辑更新永远用固定的 `STEP = 1.0 / 60` 秒。游戏线程累计真实经过的时间（2× 速度时乘以 2），每攒够一个 `STEP` 就调一次 `world.update(STEP)`，一圈里最多补 5 步。这样 1× 和 2× 的结果完全一样，测试里直接循环调 `world.update(STEP)` 也和真实游戏一致。

**`World.update(dt)` 里的顺序。**

1. `WaveManager` 生成到时间的敌人
2. 更新敌人：状态效果计时，沿路径前进；走到基地的扣生命并移除
3. 更新塔：冷却计时，射程内有敌人就攻击（生成弹道，或者 Ice 的脉冲）
4. 更新弹道：移动，命中时结算伤害；HP 降到 0 的敌人发金币和分数
5. 移除死亡的敌人和失效的弹道
6. 判断这一波是否清完（发奖励，回到 BUILD，或者第 10 波后进入 VICTORY）
7. 生命值小于等于 0 则进入 GAME_OVER

**遍历时不要删元素。** 更新过程中只把对象标记为 dead，全部更新完再统一移除；新生成的弹道先放进待加入列表，这一帧结束再并入。否则会抛 `ConcurrentModificationException`。

**敌人移动。** 每个敌人记录"已走过的路径长度"，每帧加上 `speed × slowFactor × dt`，再由 `PathRoute` 换算成坐标。走过的长度大于等于路径总长（level1 是 33 格）就算到达基地。

**弹道。** 速度 10 格/秒，朝目标当前位置飞。这一帧能飞的距离大于等于剩余距离就算命中。Arrow 的目标在途中死亡则直接移除；Shell 的目标在途中死亡则飞到目标最后的位置爆炸。Shell 爆炸对落点 1.25 格内（按中心距离算）的所有敌人造成全额伤害。

**射程判定。** 一律用塔中心到敌人中心的距离，小于等于射程算在射程内。

**减速。** 敌人身上最多一个 `SlowEffect`。新的到来时：速度系数取新旧中较小的，持续时间重置为 1.5 秒。`Boss` 重写 `applyEffect()` 忽略减速。

**伤害和 HP。** HP 用 `int`。生成时 `maxHp = (int) Math.round(baseHp × (1 + 0.20 × (wave − 1)))`。`Tank.takeDamage(n)` 实际扣 `Math.max(1, n − 6)`。

**界面刷新。** `GamePanel.paintComponent` 在 `synchronized (world)` 里画地图、塔、敌人、弹道、选中塔的射程圈。`SidePanel` 的按钮和文字用一个 100 ms 的 `javax.swing.Timer` 刷新。失败操作抛出的 `GameException` 在点击处理函数里捕获，把 `getMessage()` 显示在消息行。

**泛型。** 三处，都要有实际用途：`GameObjectManager<T extends GameObject>` 管理一类对象（`World` 里敌人、塔、弹道各一个）；一个泛型方法，例如在一组对象里找离某点最近的那个；一个通配符参数，例如 `renderAll(Graphics2D g, Collection<? extends Renderable> items)`。

**存档。** 只在 BUILD 状态允许存和读。存的是一个小的 `SaveData implements Serializable`（波次、金币、生命、分数、每座塔的类型、位置、等级、索敌模式），不要序列化整个 `World`。

**启动失败。** `Main` 里加载地图和波次文件；遇到 `ConfigFormatException` 或 `IOException` 时用 `JOptionPane` 显示原因后退出，不要打印堆栈就结束。

## 7. 测试

`HeadlessSimulation` 是一个带 `main` 的普通类，用 `assert` 检查，不依赖 JUnit，不创建任何窗口。全部通过时打印 `ALL TESTS PASSED`，有失败就让断言错误直接抛出。

| # | Test | Expected |
|---|---|---|
| T1 | Load `level1.txt` | Path has 34 tiles, first (0,1), last (19,9); 191 buildable tiles; 15 blocked tiles |
| T2 | Bad map files: two `S`; a branching path; a row with 19 characters | Each throws `ConfigFormatException` naming the right line |
| T3 | One Grunt, no towers | Reaches the base after 22.0 s ± 0.1 s of simulated time; lives drop from 20 to 19 |
| T4 | Full game, no towers | `GAME_OVER` during wave 2 with lives 0, gold 175 and score 100 |
| T5 | Build on a path tile, on an `X` tile, on an occupied tile; build with too little gold | The first three throw `InvalidPlacementException`, the last `InsufficientGoldException`; gold is unchanged each time |
| T6 | One Arrow tower kills one Grunt | +5 gold, +50 score |
| T7 | Hit a Tank for 10, then for 3 | Loses 4 HP, then 1 HP |
| T8 | Slow a Grunt at factor 0.7; apply 0.5 then 0.7; slow a Boss | Grunt moves at 1.05 tiles/s; the factor stays 0.5 and the duration resets; Boss speed is unchanged |
| T9 | Upgrade an Arrow tower twice, try a third time, then sell | Costs 40 then 60; damage 20, range 3.5; third upgrade refused; sale pays 90 |
| T10 | HP scaling | Wave 10 Boss has 4200 HP; wave 9 Tank has 780 HP |
| T11 | Play the reference build in Appendix A | `VICTORY` with at least 1 life left |
| T12 | Run T11 twice | Identical final gold, lives and score |
| T13 | Bad wave files: an unknown enemy type; a count that is not a number | Each throws `ConfigFormatException` naming the right line |

关于 T11：附录 A 的建造顺序在一个简化模型里（命中没有飞行时间）以 16 条命获胜。真实实现会略难。如果 T11 失败，不要自己调数值让它通过，把结果（输在第几波、每波结束时的生命值）报回来。

## 8. 完成后交回的内容

1. 怎么编译、运行、跑测试，以及测试的实际输出
2. `README.md`：运行方法和操作说明
3. `docs/class-diagram.md`：用 Mermaid 画的类图，包含继承、接口实现和主要的关联
4. `docs/oop-mapping.md`：一张表，每个课程知识点对应到具体的文件和方法（PRD 第 2 节的表，填上真实位置）
5. 和 PRD 不一致的地方：改了什么，为什么
6. 已知问题和没做完的部分
7. 一份 3 分钟演示脚本：按什么顺序操作能把所有功能展示一遍

## 9. 不要做

- 不要加 PRD 以外的功能（新的塔、新的敌人、音效、动画素材、菜单系统）。
- 不要引入构建工具、依赖或测试框架。
- 不要在 PRD 第 5.1、5.2 节列出的之外再加抽象层（新的接口、工厂、管理器）。
- 不要在文件头里填写姓名和学号。
- 不要删除或改写 `PRD.md` 和本文件；需要修订时在交回内容里说明。

## Appendix A：T11 的参考建造顺序

每一行在对应那一波开始之前按顺序执行。坐标是 (col, row)。

```
# beforeWave, action, type, col, row
1, BUILD, ARROW, 6, 4
1, BUILD, ARROW, 2, 3
2, BUILD, CANNON, 3, 3
3, BUILD, ICE, 3, 2
4, UPGRADE, ARROW, 6, 4
4, UPGRADE, ARROW, 6, 4
5, BUILD, ARROW, 7, 4
5, BUILD, CANNON, 5, 4
5, UPGRADE, ARROW, 2, 3
6, UPGRADE, ARROW, 2, 3
6, BUILD, ARROW, 6, 5
7, BUILD, ARROW, 7, 5
7, BUILD, CANNON, 8, 4
7, BUILD, ICE, 10, 4
8, UPGRADE, ARROW, 7, 4
8, UPGRADE, ARROW, 7, 4
8, BUILD, ARROW, 13, 5
9, BUILD, CANNON, 11, 4
9, UPGRADE, ARROW, 6, 5
9, UPGRADE, ARROW, 6, 5
9, BUILD, ARROW, 17, 7
9, BUILD, ARROW, 13, 4
10, BUILD, CANNON, 8, 5
10, BUILD, ICE, 14, 4
10, UPGRADE, ARROW, 7, 5
10, UPGRADE, ARROW, 7, 5
```

所有塔都用默认的 `FIRST` 索敌。
