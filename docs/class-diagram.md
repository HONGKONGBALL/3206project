# Class diagram

Read a solid triangle towards the superclass and a dashed triangle towards the interface. A filled diamond marks ownership, an open diamond marks a shared reference, and a dotted arrow marks use. The boxes show selected members; an asterisk marks an abstract method and an underlined member is static.

## Enemies and towers

```mermaid
classDiagram
    GameObject <|-- WalkingEnemy
    WalkingEnemy <|-- Enemy
    Enemy <|-- ClimbEnemy
    ClimbEnemy <|-- Goblin
    ClimbEnemy <|-- MagmaBlob
    ClimbEnemy <|-- Raider
    GameObject <|-- Tower
    Tower <|-- ClimbTower
    class GameObject {
        <<abstract>>
        -boolean alive
        +update(dt, world)*
        +markDead()
    }
    class Enemy {
        <<abstract>>
        +getReward() int
        +takeDamage(amount) int
        +knockBack(tiles)
    }
    class ClimbEnemy {
        <<abstract>>
        +getReward() int
        #armor() double
    }
    class MagmaBlob {
        +onDeath(world)
    }
    class Tower {
        <<abstract>>
        -int level
        #upgradeCostAt(level) int*
    }
    class ClimbTower {
        +update(dt, world)
        +selectMastery(choice)
    }
```

ClimbEnemy uses the form and wave statistics to set health, speed and bounty. MagmaBlob overrides the death hook to spawn two Bloblings. ClimbTower owns the firing clock and delegates weapon behavior to ClimbWeapons according to its tower type.

## Projectiles and visual effects

```mermaid
classDiagram
    GameObject <|-- Projectile
    Projectile <|-- Arrow
    Projectile <|-- Bolt
    Projectile <|-- MortarShell
    GameObject <|-- VisualEffect
    VisualEffect <|-- Burst
    VisualEffect <|-- FloatingText
    VisualEffect <|-- Particles
    VisualEffect <|-- SpriteEffect
    class GameObject {
        <<abstract>>
        +update(dt, world)*
        +isAlive() boolean
    }
    class Projectile {
        <<abstract>>
        -Enemy target
        +update(dt, world)
        #onImpact(world)*
    }
    class Arrow {
        -int damage
        #onImpact(world)
    }
    class MortarShell {
        -double radius
        +update(dt, world)
        #onImpact(world)
    }
    class VisualEffect {
        <<abstract>>
        -double duration
        +update(dt, world)
        #progress() double
    }
    class Burst {
        +blast(x, y, radius) Burst$
        +render(graphics)
    }
    class FloatingText {
        +damage(x, y, amount, variant) FloatingText$
        +render(graphics)
    }
    class Particles {
        +debris(x, y, variant) Particles$
        +render(graphics)
    }
    class SpriteEffect {
        +explosion(x, y) SpriteEffect$
        +render(graphics)
    }
```

Projectile provides homing flight for Arrow, which is used in combat fixtures. Bolt and MortarShell override the flight step. A mortar shell lands at the point predicted at launch and affects enemies inside its blast radius. VisualEffect tracks age for drawing effects such as rings, text and debris.

## Interfaces

```mermaid
classDiagram
    class Renderable {
        <<interface>>
        +render(g)*
    }
    class TargetingStrategy {
        <<interface>>
        +select(inRange, tower) Optional~Enemy~*
    }
    class GameListener {
        <<interface>>
        +onEnemyKilled(enemy)*
        +onEnemyEscaped(enemy)*
        +onWaveCleared(wave)*
        +onGameEnded(victory)*
        +onBlast(x, y)*
    }
    class Runnable {
        <<interface>>
        +run()*
    }
    Renderable <|.. GameObject
    Renderable <|.. GameMap
    TargetingStrategy <|.. Targeting
    GameListener <|.. GameStats
    GameListener <|.. SidePanel
    GameListener <|.. ScreenFeedback
    Runnable <|.. GameLoop
```

The map and game objects share a drawing contract. Targeting delegates each mode to a strategy lambda. Listeners use combat events to update statistics, HUD messages and screen feedback. Runnable supplies the game thread’s entry point.

## World ownership and access

```mermaid
classDiagram
    World o-- GameMap : supplied map
    World *-- Player
    World *-- WaveManager
    WaveManager *-- EnemyFactory
    World *-- WorldCombat
    World *-- GameObjectManager : towers
    WorldCombat *-- "3" GameObjectManager : enemies, projectiles, effects
    class GameObjectManager~T~ {
        +add(object)
        +updateAll(dt, world)
        +commit()
    }
    World *-- GameStats
    World o-- "1..*" GameListener : listeners
    GameLoop --> World : advances simulation
    GamePanel --> World : input and painting
    SidePanel --> World : reads HUD state
```

World owns the tower manager and passes it to WorldCombat, which owns the enemy, projectile and effect managers. A combat step resolves enemy abilities and auras, advances projectiles, fires towers, applies damage over time, then moves enemies and settles gate crossings. Effects advance before the four managers commit their changes.

## Exceptions

```mermaid
classDiagram
    Exception <|-- GameException
    GameException <|-- ConfigFormatException
    GameException <|-- InvalidPlacementException
    GameException <|-- InsufficientGoldException
    GameException <|-- InvalidActionException
    class ConfigFormatException {
        +getFileName() String
        +getLine() int
    }
    class InsufficientGoldException {
        +getRequired() int
        +getAvailable() int
    }
```

The checked game exceptions carry information the caller can show the player, such as a bad file line or the two amounts in a failed purchase. InvalidPlacementException explains a rejected tile; InvalidActionException covers actions such as attempting fusion without an eligible partner.

## File input and output

```mermaid
classDiagram
    MapLoader ..> GameMap : loadClimb
    GameMap --> PathRoute
    ClimbHighScoreStore ..> ClimbScore : reads and ranks entries
    RunResultPanel --> ClimbHighScoreStore
```

MapLoader expands each declared lane into a PathRoute and checks the lanes against the grid. The result panel checks whether a run qualifies before requesting a name. ClimbHighScoreStore writes the top ten in score, floor and entry order.

## Swing UI

```mermaid
classDiagram
    GameFrame *-- GameContent
    GameContent *-- GamePanel
    GameContent *-- SidePanel
    GameContent *-- GameLoop
    GamePanel --> SidePanel : messages
    SidePanel --> GamePanel : button actions
    GamePanel *-- BuildMenu
    GamePanel *-- ClimbTowerMenu
    GamePanel *-- BattlePainter
    BattlePainter *-- ScreenFeedback
    BattlePainter *-- Ambience
    BattlePainter *-- RouteHint
    MapMenu <|-- BuildMenu
    MapMenu <|-- ClimbTowerMenu
    class MapMenu~E~ {
        <<abstract>>
        optionAt(pixel) E*
        focus(option)
        drawRange(g, range, preview)
    }
```

GameContent connects the battle panels and supplies the repaint callback to GameLoop. Both menus inherit tile selection, keyboard focus and range drawing. Each implements hit-testing for its own options. BattlePainter draws towers and enemies before the foreground, then draws projectiles and effects.

## Screens, side panel and audio

```mermaid
classDiagram
    GameFrame *-- GameContent
    GameContent *-- TitlePanel
    GameContent *-- ClimbController
    ClimbController --> ClimbScreens : requests screens
    ClimbScreens <|.. GameContent
    ClimbController o-- ClimbRun
    ClimbController ..> ChoicePanel
    ChoicePanel ..> RunCard
    GameContent ..> RunResultPanel
    RunResultPanel o-- ClimbRun
    GameContent o-- MusicPlayer
    SidePanel o-- MusicPlayer
    SidePanel *-- StatChip
    SidePanel *-- StateBlock
    SidePanel *-- WavePreview
    SidePanel *-- ClimbTowerCard
    SidePanel *-- PixelButton
    TitlePanel *-- PixelButton
    RunResultPanel *-- PixelButton
    PixelButton ..> HudStyle
    ChoicePanel ..> HudStyle
    class MusicPlayer {
        +play(track)
        +setMuted(muted)
        +close()
    }
```

GameContent opens the title and hosts the screens requested by ClimbController. StatChip shows resources, StateBlock shows battle progress, WavePreview draws scheduled groups, and ClimbTowerCard shows the selected tower. The side panel shares the music player with GameContent.

## Rule modifiers and Tower Climb

```mermaid
classDiagram
    Tower o-- Modifier
    EnemyFactory o-- Modifier
    Modifier <|-- ClimbModifierChain
    ClimbModifierChain <|-- ModifierSet
    ClimbModifierChain o-- "0..*" Modifier : applies in order
    Door o-- Omen
    Door o-- Modifier : floor rules
    World o-- Modifier
    ClimbRun *-- RunInventory
    RunInventory o-- Relic
    Relic ..> Modifier : newModifier
    ClimbRun ..> WaveGenerator : schedules waves
    ClimbRun ..> World : creates floor battle
```

The inventory supplies the run rules. Each door combines those rules with its omen in a ModifierSet. The selected door supplies the modifier for the floor.

```mermaid
classDiagram
    Modifier <|-- EarlyBird
    Modifier <|-- ScrapDealer
    Modifier <|-- BarbedBolts
```

Relic is an enum. Its factory creates a modifier for each acquired relic. EarlyBird changes the reward for an early wave call, ScrapDealer changes refunds during countdowns, and BarbedBolts lets limited Ballista bolts pierce one more enemy.
