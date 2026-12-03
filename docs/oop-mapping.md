# OOP mapping

Each table points to the Java source. The excerpts below it come from the indicated rows.

## Objects and Classes (encapsulation)

| Where (file and method) | What it shows |
| --- | --- |
| [Player.java](../src/towerdefense/core/Player.java) · `spend` | Gold is private. A purchase checks the amount and balance before changing it. |
| [Player.java](../src/towerdefense/core/Player.java) · `loseLives` | The player owns the lower bound of zero lives; callers supply only the cost of the escape. |

From `Player.spend`:

```java
    public void spend(int amount) throws InsufficientGoldException {
        checkAmount(amount);
        if (amount > gold) {
            throw new InsufficientGoldException(amount, gold);
        }
        gold -= amount;
        saleProceeds = Math.max(0, saleProceeds - amount);
    }
```

## Inheritance

| Where (file and method) | What it shows |
| --- | --- |
| [Goblin.java](../src/towerdefense/climb/enemy/Goblin.java) · `Goblin` | Goblin inherits movement and combat behavior from ClimbEnemy and passes its roster form to the superclass constructor. |
| [ClimbTower.java](../src/towerdefense/climb/tower/ClimbTower.java) · `ClimbTower` | The constructor passes tile coordinates, tower type and modifier to Tower, which holds shared tower state. |

From `Goblin.Goblin`:

```java
    public Goblin(PathRoute route, WaveStats stats) {
        super(Form.GOBLIN, route, stats);
    }
```

## Polymorphism

| Where (file and method) | What it shows |
| --- | --- |
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `updateAll` | One call on a living object dispatches to the update implementation of its runtime class. |
| [Raider.java](../src/towerdefense/climb/enemy/Raider.java) · `armor` | The inherited damage calculation asks for armour through a virtual method. Raider supplies its own value. |
| [MagmaBlob.java](../src/towerdefense/climb/enemy/MagmaBlob.java) · `onDeath` | WorldCombat calls the death hook through Enemy. A MagmaBlob queues two Bloblings at its position. |

From `GameObjectManager.updateAll`:

```java
    public void updateAll(double dt, World world) {
        for (T object : live) {
            if (object.isAlive()) {
                object.update(dt, world);
            }
        }
    }
```

## Abstract classes

| Where (file and method) | What it shows |
| --- | --- |
| [Projectile.java](../src/towerdefense/entity/projectile/Projectile.java) · `onImpact` | The update method calls the abstract impact hook, Arrow implements for a single target. MortarShell overrides both flight and impact to deliver a blast at its landing point. |
| [GameObject.java](../src/towerdefense/entity/GameObject.java) · `update` | The abstract root declares the simulation step. ClimbTower implements it with target selection and a fixed-tick firing clock. |
| [StatusEffect.java](../src/towerdefense/effect/StatusEffect.java) · `getSpeedFactor` | The abstract effect handles duration; SlowEffect supplies its speed multiplier. |

From `Projectile.update`:

```java
        if (step >= distance) {
            setPosition(aimX, aimY);
            onImpact(world);
            markDead();
```

## Interfaces

| Where (file and method) | What it shows |
| --- | --- |
| [BattlePainter.java](../src/towerdefense/ui/BattlePainter.java) · `renderAll` | The painter calls the Renderable contract. GameMap implements it directly; all simulated objects inherit it through GameObject. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | The enum implements TargetingStrategy and delegates selection to its mode’s lambda. |
| [World.java](../src/towerdefense/core/World.java) · `addListener` | GameStats, SidePanel and ScreenFeedback subscribe through GameListener. |
| [GameLoop.java](../src/towerdefense/core/GameLoop.java) · `run` | Runnable provides the entry point passed to Thread. |
| [ClimbConfig.java](../src/towerdefense/climb/ClimbConfig.java) · `Form` | The form enum implements EnemyKind, so a spawn group can request an enemy through that interface. |

From `BattlePainter.renderAll`:

```java
    private void renderAll(Graphics2D g, Collection<? extends Renderable> items) {
        for (Renderable item : items) {
            item.render(g);
        }
    }
```

## Generics

| Where (file and method) | What it shows |
| --- | --- |
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `updateAll` | The bounded class `GameObjectManager<T extends GameObject>` keeps one object family in each manager and can call the shared update method. |
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `commit` | Two typed lists hold live and pending objects. At the tick boundary, the manager appends pending objects in order and removes dead objects. |
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `nearest` | The generic method declares its own T. Given enemies it returns an Optional of Enemy, preserving the input element type. |
| [BattlePainter.java](../src/towerdefense/ui/BattlePainter.java) · `renderAll` | The wildcard `Collection<? extends Renderable>` lets the same drawing loop read tower, projectile and effect collections. |
| [MapMenu.java](../src/towerdefense/ui/MapMenu.java) · `optionAt` | In `MapMenu<E extends Enum<E>>`, hit-testing returns the subclass’s own option type: TowerType for BuildMenu or ClimbTowerMenu.Action for ClimbTowerMenu. |

From `GameObjectManager.nearest`:

```java
    public static <T extends GameObject> Optional<T> nearest(Collection<T> items, double x, double y) {
        return items.stream().min(Comparator.comparingDouble(item -> Math.hypot(item.getX() - x, item.getY() - y)));
    }
```

## Exceptions

| Where (file and method) | What it shows |
| --- | --- |
| [ClimbHighScoreStore.java](../src/towerdefense/io/ClimbHighScoreStore.java) · `parse` | An invalid score, floor count or difficulty raises a checked ConfigFormatException with the file name and line. |
| [World.java](../src/towerdefense/core/World.java) · `placeTower` | InvalidPlacementException and InsufficientGoldException distinguish a bad tile from insufficient funds. |
| [World.java](../src/towerdefense/core/World.java) · `fuseTowers` | InvalidActionException explains an ineligible fusion. All four game exceptions extend GameException. |
| [Player.java](../src/towerdefense/core/Player.java) · `checkAmount` | A negative amount raises the unchecked IllegalArgumentException. |
| [ClimbScoreChecks.java](../src/towerdefense/test/ClimbScoreChecks.java) · `run` | Assertions check the top-ten cutoff, floor tie-break and entry order after reopening the file. |

From `ClimbHighScoreStore.parse`:

```java
        } catch (IllegalArgumentException e) {
            throw new ConfigFormatException(file.getName(), line, "Invalid score, floor count or difficulty.");
```

## I/O

| Where (file and method) | What it shows |
| --- | --- |
| [MapLoader.java](../src/towerdefense/io/MapLoader.java) · `loadClimb` | Reads a text grid and its explicit lanes, validates their coverage and constructs a GameMap. |
| [ClimbHighScoreStore.java](../src/towerdefense/io/ClimbHighScoreStore.java) · `add` | Ranks climb results, writes a temporary text file and replaces the ranking file with it. |

From `MapLoader.loadClimb`:

```java
        MapLoader loader = new MapLoader(file);
        loader.readTerrain();
        if (loader.routes.isEmpty()) throw loader.error(GameConfig.MAP_ROWS, "Missing route: declaration.");
        return new GameMap(loader.tiles, loader.routes);
```

## Multithreading

| Where (file and method) | What it shows |
| --- | --- |
| [GameLoop.java](../src/towerdefense/core/GameLoop.java) · `stepWorld` | Game thread: one lock around each fixed simulation step. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `handlePress` | The event dispatch thread checks the tile and acts on the open menu under the world lock. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `handleKey` | Keyboard commands inspect the current battle state under the same lock. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `startWave` | The wave button queues a call while holding the lock. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `paintComponent` | Paints the map, live objects, menus and overlays from one consistent world state. |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `refresh` | The Swing timer reads resources, wave, state and selection while refreshing the HUD. |

The game loop and Swing’s event dispatch thread share the World lock. When GameContent clears a battle, it stops the loop and joins the game thread. GameLoop reads a volatile running flag.

From `GameLoop.stepWorld`:

```java
    public void stepWorld() {
        synchronized (world) {
            world.update(GameConfig.STEP);
        }
    }
```

## Functional programming

| Where (file and method) | What it shows |
| --- | --- |
| [ClimbHighScoreStore.java](../src/towerdefense/io/ClimbHighScoreStore.java) · `ranked` | A stream sorts by descending score, descending floors and then entry order. It limits the ranking to ten. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | Each enum constant supplies a lambda. First minimizes remaining path length. Strongest maximizes current health plus shield. Both return an Optional. |
| [ClimbConfig.java](../src/towerdefense/climb/ClimbConfig.java) · `Form` | The enemy roster stores constructor references such as Goblin::new. Each form calls its factory with a route and wave statistics. |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `connectControls` | Button-listener lambdas forward actions to the map panel or change the loop speed. |

From `ClimbHighScoreStore.ranked`:

```java
    private List<ClimbScore> ranked(List<ClimbScore> entries) {
        return entries.stream().sorted(Comparator.comparingInt(ClimbScore::getScore).reversed()
                .thenComparing(Comparator.comparingInt(ClimbScore::getFloors).reversed())
                .thenComparingLong(ClimbScore::order))
                .limit(GameConfig.HIGH_SCORE_LIMIT).toList();
    }
```

## GUI (Swing)

| Where (file and method) | What it shows |
| --- | --- |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `connectControls` | Swing buttons call battle controls for wave start, pause, speed and music. |
| [MapInput.java](../src/towerdefense/ui/MapInput.java) · `mousePressed` | A MouseAdapter sends pointer events to GamePanel. A KeyAdapter installed on the same panel forwards key presses. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `paintComponent` | Custom JPanel painting draws terrain, objects and overlays. |
| [GameFrame.java](../src/towerdefense/ui/GameFrame.java) · `start` | Opens the title screen and makes the frame visible. |

From `SidePanel.connectControls`:

```java
        pause.addActionListener(event -> panel.togglePause());
        musicButton.addActionListener(event -> toggleMusic());
        speed.addActionListener(event -> toggleSpeed());
```

## Design patterns

| Where (file and method) | What it shows |
| --- | --- |
| [ClimbEnemy.java](../src/towerdefense/climb/enemy/ClimbEnemy.java) · `afterArmor` | **Template Method.** The shared damage calculation calls the overridable armor method. Raider supplies its armour value and inherits the calculation. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | **Strategy.** ClimbTower cycles its current targeting enum value. Each value delegates to a different TargetingStrategy with the same selection contract. |
| [EnemyFactory.java](../src/towerdefense/entity/enemy/EnemyFactory.java) · `create` | **Factory.** WaveManager requests a scheduled spawn. The factory selects its lane and asks the group’s enemy type to construct it with floor, wave and modifier values. |
| [GateCrossings.java](../src/towerdefense/core/GateCrossings.java) · `settle` | **Observer.** After settling an escape, the gate notifies registered listeners. GameStats counts escapes and ScreenFeedback schedules the base-hit feedback. |

From `ClimbEnemy.afterArmor`:

```java
    protected double afterArmor(double amount) {
        return Math.max(GameConfig.MIN_ARMORED_DAMAGE, amount - armor());
    }
```

From `Targeting.select`:

```java
    public Optional<Enemy> select(List<Enemy> inRange, Tower tower) {
        return strategy.select(inRange, tower);
    }
```

From `EnemyFactory.create`:

```java
        PathRoute lane = lanes.get(group.lane(index, groupIndex, lanes));
        Enemy enemy = group.getType().spawn(lane, group.getFloor(), group.getWave() + levelOffset,
                modifier.enemyHp(1), modifier.enemySpeed(1));
```

From `GateCrossings.settle`:

```java
        for (GameListener listener : listeners) listener.onEnemyEscaped(enemy);
```
