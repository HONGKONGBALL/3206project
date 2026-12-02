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
    }
```

## Inheritance

| Where (file and method) | What it shows |
| --- | --- |
| [Grunt.java](../src/towerdefense/entity/enemy/Grunt.java) · `Grunt` | The constructor passes its stats and sprite to Enemy, which in turn inherits position and life state from GameObject. |
| [Shell.java](../src/towerdefense/entity/projectile/Shell.java) · `fliesOnWithoutTarget` | Shell inherits flight from Projectile and overrides one decision so it can reach the last aim point. |

From `Grunt.Grunt`:

```java
    public Grunt(PathRoute route, int wave) {
        super(route, wave, GameConfig.GRUNT_BASE_HP, GameConfig.GRUNT_SPEED,
                GameConfig.GRUNT_REWARD, GameConfig.GRUNT_LIVES_COST, Sprite.ENEMY_GRUNT);
    }
```

## Polymorphism

| Where (file and method) | What it shows |
| --- | --- |
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `updateAll` | One call on a living object dispatches to the update implementation of its runtime class. |
| [Tank.java](../src/towerdefense/entity/enemy/Tank.java) · `takeDamage` | World calls the enemy through its base type; a Tank subtracts armour before delegating the remaining damage. |
| [Boss.java](../src/towerdefense/entity/enemy/Boss.java) · `applyEffect` | An Ice pulse calls the same enemy method for every target; the Boss override leaves its speed unchanged. |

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
| [Projectile.java](../src/towerdefense/entity/projectile/Projectile.java) · `update` / `onImpact` | The common flight algorithm calls an abstract impact hook at the aim point. Arrow damages one enemy and Shell applies area damage. |
| [GameObject.java](../src/towerdefense/entity/GameObject.java) · `update` | The abstract root declares the simulation step; Enemy supplies shared movement and Tower supplies a final attack sequence. |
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
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `renderAll` | The loop calls the Renderable contract. GameMap implements it directly; all simulated objects inherit it through GameObject. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | The enum implements TargetingStrategy and delegates selection to its mode’s lambda. |
| [World.java](../src/towerdefense/core/World.java) · `addListener` | GameStats, SidePanel and ScreenFeedback subscribe through GameListener. |
| [GameLoop.java](../src/towerdefense/core/GameLoop.java) · `run` | Runnable provides the entry point passed to Thread. |
| [SaveGameStore.java](../src/towerdefense/io/SaveGameStore.java) · `save` | SaveData and SavedTower implement the Serializable marker interface used by object streams. |

From `GamePanel.renderAll`:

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
| [GameObjectManager.java](../src/towerdefense/entity/GameObjectManager.java) · `nearest` | The generic method declares its own T. Given enemies it returns an Optional of Enemy, preserving the input element type. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `renderAll` | The wildcard `Collection<? extends Renderable>` lets the same drawing loop read tower, enemy, projectile, and effect collections. |
| [MapMenu.java](../src/towerdefense/ui/MapMenu.java) · `optionAt` | In `MapMenu<E extends Enum<E>>`, hit-testing returns the subclass’s own option type: TowerType for BuildMenu or TowerMenu.Action for TowerMenu. |

From `GameObjectManager.nearest`:

```java
    public static <T extends GameObject> Optional<T> nearest(Collection<T> items, double x, double y) {
        return items.stream().min(Comparator.comparingDouble(item -> Math.hypot(item.getX() - x, item.getY() - y)));
    }
```

## Exceptions

| Where (file and method) | What it shows |
| --- | --- |
| [HighScoreStore.java](../src/towerdefense/io/HighScoreStore.java) · `parse` | A malformed numeric field becomes a checked ConfigFormatException carrying the file name and line number. |
| [World.java](../src/towerdefense/core/World.java) · `placeTower` | InvalidPlacementException and InsufficientGoldException distinguish a bad tile from insufficient funds. |
| [World.java](../src/towerdefense/core/World.java) · `fuseTower` | InvalidActionException explains an ineligible fusion. All four game exceptions extend GameException. |
| [Player.java](../src/towerdefense/core/Player.java) · `checkAmount` | A negative amount raises the unchecked IllegalArgumentException. |
| [HeadlessSimulation.java](../src/towerdefense/test/HeadlessSimulation.java) · `testTankArmor` | Assertions check expected HP after each hit when the suite runs with -ea. |

From `HighScoreStore.parse`:

```java
        } catch (NumberFormatException e) {
            throw new ConfigFormatException(file.getName(), line, "Invalid score or wave count.");
        }
```

## I/O

| Where (file and method) | What it shows |
| --- | --- |
| [SaveGameStore.java](../src/towerdefense/io/SaveGameStore.java) · `save` | A try-with-resources object stream writes the build-phase snapshot. The matching load method reads it back. |
| [MapLoader.java](../src/towerdefense/io/MapLoader.java) · `load` | Reads the map text and produces a validated GameMap. |
| [WaveLoader.java](../src/towerdefense/io/WaveLoader.java) · `load` | Reads comma-separated groups and produces a list of SpawnGroup objects. |
| [HighScoreStore.java](../src/towerdefense/io/HighScoreStore.java) · `add` | Loads ranked text entries, adds a result, and writes the best ten back to disk. |

From `SaveGameStore.save`:

```java
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(file))) {
            output.writeObject(data);
        }
```

## Multithreading

| Where (file and method) | What it shows |
| --- | --- |
| [GameLoop.java](../src/towerdefense/core/GameLoop.java) · `stepWorld` | Game thread: one lock around each fixed simulation step. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `handlePress` | EDT: one lock for a left press that reads the world or acts on a menu. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `handleKey` | EDT: two separate blocks, one for number-key builds and one for selected-tower action keys. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `restartGame` | Checks the end state and restarts the world. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `recordScore` | Copies score and cleared waves, then releases the lock before the name dialog. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `saveGame` | Captures the snapshot under the lock and writes the file afterwards. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `loadGame` | Two blocks: check BUILD, read the file outside the lock, then acquire it again to restore. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `startWave` | Checks BUILD and starts the next wave. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `togglePause` | Changes the pause state and closes the menus. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `paintComponent` | Paints the map, live objects, menus and overlays from one consistent world state. |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `refresh` | The Swing timer reads resources, wave, state and selection while refreshing the HUD. |

R5 uses the World instance as the single shared lock. The table lists every explicit acquisition, including both blocks in each of the two methods that acquire it twice. GameLoop runs on its own thread; the other sites run on Swing’s event dispatch thread (EDT). GameFrame.closeGame calls stop and then join; the loop reads a volatile running flag.

From `GameLoop.stepWorld`:

```java
    private void stepWorld() {
        synchronized (world) {
            world.update(GameConfig.STEP);
        }
    }
```

## Functional programming

| Where (file and method) | What it shows |
| --- | --- |
| [HighScoreStore.java](../src/towerdefense/io/HighScoreStore.java) · `ranked` | A stream sorts by descending score with a Comparator and limits the result to the leaderboard size. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | Each enum constant supplies a lambda. First and Strongest use stream maxima; an Optional represents the target selection. |
| [TowerType.java](../src/towerdefense/entity/tower/TowerType.java) · `create` | Constructor references such as ArrowTower::new supply the creation function for each tower type. |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `connectControls` | Button-listener lambdas forward actions to the map panel or change the loop speed. |

From `HighScoreStore.ranked`:

```java
    private List<ScoreEntry> ranked(List<ScoreEntry> entries) {
        return entries.stream().sorted(Comparator.comparingInt(ScoreEntry::getScore).reversed())
                .limit(GameConfig.HIGH_SCORE_LIMIT).toList();
    }
```

## GUI (Swing)

| Where (file and method) | What it shows |
| --- | --- |
| [SidePanel.java](../src/towerdefense/ui/SidePanel.java) · `connectControls` | The save, load, wave and pause buttons call the same methods used by the map keys. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `installMouseControls` | A MouseAdapter receives presses and pointer movement; the panel also installs a KeyAdapter in its constructor. |
| [GamePanel.java](../src/towerdefense/ui/GamePanel.java) · `paintComponent` | Custom JPanel painting draws terrain, objects and overlays. |
| [GameFrame.java](../src/towerdefense/ui/GameFrame.java) · `start` | The JFrame becomes visible and starts the game thread. |

From `SidePanel.connectControls`:

```java
        save.addActionListener(event -> panel.saveGame());
        load.addActionListener(event -> panel.loadGame());
        start.addActionListener(event -> panel.startWave());
        pause.addActionListener(event -> panel.togglePause());
```

## Design patterns

| Where (file and method) | What it shows |
| --- | --- |
| [Tower.java](../src/towerdefense/entity/tower/Tower.java) · `update` | **Template Method.** The final update finds living enemies in range and manages cooldown. ArrowTower, CannonTower and IceTower implement the attack hook. |
| [Targeting.java](../src/towerdefense/entity/tower/Targeting.java) · `select` | **Strategy.** Tower cycles its current targeting enum value. Each value delegates to a different TargetingStrategy with the same selection contract. |
| [EnemyFactory.java](../src/towerdefense/entity/enemy/EnemyFactory.java) · `create` | **Factory.** WaveManager asks for an enemy by type and wave; EnemyFactory supplies the route and EnemyType invokes its constructor reference. TowerType.create applies the same idea to tower placement. |
| [World.java](../src/towerdefense/core/World.java) · `enemyEscaped` | **Observer.** World charges lives and calls registered listeners. GameStats counts the escape, SidePanel posts a message, and ScreenFeedback schedules the base-hit flash and shake on the EDT. |

From `Tower.update`:

```java
        if (cooldown <= GameConfig.TIME_EPSILON) {
            attack(inRange, world);
            cooldown = interval;
```

From `Targeting.select`:

```java
    public Optional<Enemy> select(List<Enemy> inRange, Tower tower) {
        return strategy.select(inRange, tower);
    }
```

From `EnemyFactory.create`:

```java
    public Enemy create(EnemyType type, int wave) {
        return type.create(route, wave);
    }
```

From `World.enemyEscaped`:

```java
        for (GameListener listener : listeners) {
            listener.onEnemyEscaped(enemy);
        }
```
