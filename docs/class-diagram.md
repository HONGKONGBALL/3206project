# Class diagram

Read a solid triangle towards the superclass and a dashed triangle towards the interface. A filled diamond marks ownership, an open diamond marks a shared reference, and a dotted arrow marks use. The boxes show selected members; an asterisk marks an abstract method and an underlined member is static.

## Enemies and towers

```mermaid
classDiagram
    GameObject <|-- Enemy
    Enemy <|-- Grunt
    Enemy <|-- Runner
    Enemy <|-- Tank
    Enemy <|-- Boss
    GameObject <|-- Tower
    Tower <|-- ArrowTower
    Tower <|-- CannonTower
    Tower <|-- IceTower
    class GameObject {
        <<abstract>>
        -boolean alive
        +update(dt, world)*
        +markDead()
    }
    class Enemy {
        <<abstract>>
        -double distanceTravelled
        +takeDamage(amount) int
        +knockBack(tiles)
    }
    class Grunt {
        +Grunt(route, wave)
        #turnsWithPath() boolean
    }
    class Runner {
        +Runner(route, wave)
        #turnsWithPath() boolean
    }
    class Tank {
        +takeDamage(amount) int
        +knockBack(tiles)
    }
    class Boss {
        +applyEffect(incoming)
        +knockBack(tiles)
    }
    class Tower {
        <<abstract>>
        -int level
        +update(dt, world)
        #attack(inRange, world)*
    }
    class ArrowTower {
        #attack(inRange, world)
        +getDamage() int
    }
    class CannonTower {
        #attack(inRange, world)
        +getDamage() int
    }
    class IceTower {
        #attack(inRange, world)
        +aimsAtTargets() boolean
    }
```

Grunt and Runner share route movement and keep their side-view sprites upright. Tank reduces damage and knockback, while Boss is immune to slow and knockback. Tower owns attack timing and range checks; each concrete tower supplies the attack.

## Projectiles and visual effects

```mermaid
classDiagram
    GameObject <|-- Projectile
    Projectile <|-- Arrow
    Projectile <|-- Shell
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
    class Shell {
        -double knockback
        #fliesOnWithoutTarget() boolean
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
        +frost(x, y, range) SpriteEffect$
        +render(graphics)
    }
```

Projectile moves towards the aim point and dispatches impact to the subclass. An arrow damages its target; a shell can finish its flight after the target dies and affect enemies around the impact. VisualEffect advances an age in simulation time, which its four subclasses use to draw rings, text, particles, or sprites.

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
    class Serializable {
        <<interface>>
    }
    Renderable <|.. GameObject
    Renderable <|.. GameMap
    TargetingStrategy <|.. Targeting
    GameListener <|.. GameStats
    GameListener <|.. SidePanel
    GameListener <|.. ScreenFeedback
    Runnable <|.. GameLoop
    Serializable <|.. SaveData
    Serializable <|.. SavedTower
```

The map and game objects share a drawing contract, while the Targeting enum delegates each mode to a strategy lambda. The three game listeners receive the same event callbacks and use them for statistics, HUD messages, and screen feedback. Runnable supplies the game thread’s entry point, and Serializable marks the two snapshot classes for object streams.

## World ownership and access

```mermaid
classDiagram
    World o-- GameMap : supplied map
    World *-- Player
    World *-- WaveManager
    WaveManager *-- EnemyFactory
    World *-- "4" GameObjectManager : enemies, towers, projectiles, effects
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

World keeps the supplied map and creates the player, wave manager, statistics, and four typed managers, one each for Enemy, Tower, Projectile, and VisualEffect. Its statistics object is also the first registered listener. Each simulation step updates the managers in that order, then commits their queued additions and removals.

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
    MapLoader ..> GameMap : load
    GameMap --> PathRoute
    WaveLoader ..> SpawnGroup : load returns a list
    HighScoreStore ..> ScoreEntry : load and add return ranked lists
    SaveGameStore ..> SaveData : save and load
    SaveData o-- "0..*" SavedTower : towers in placement order
    World ..> SaveData : createSaveData and restore
```

MapLoader traces the road into a route; WaveLoader reads each group’s type, count, and timing. HighScoreStore reads and writes text entries, while SaveGameStore writes a serializable build-phase snapshot that includes each tower’s investment and cooldown.

## Swing UI

```mermaid
classDiagram
    GameFrame *-- GamePanel
    GameFrame *-- SidePanel
    GameFrame *-- GameLoop
    GamePanel --> SidePanel : messages
    SidePanel --> GamePanel : button actions
    GamePanel *-- BuildMenu
    GamePanel *-- TowerMenu
    GamePanel *-- ScoreBoard
    GamePanel *-- BattlePainter
    BattlePainter *-- ScreenFeedback
    BattlePainter *-- Ambience
    BattlePainter *-- RouteHint
    BattlePainter o-- ScoreBoard
    MapMenu <|-- BuildMenu
    MapMenu <|-- TowerMenu
    class MapMenu~E~ {
        <<abstract>>
        optionAt(pixel) E
        draw(g, gold, pointer)
        drawIcon(g, option)*
    }
```

GameFrame connects the two panels and supplies the repaint callback to GameLoop. The menus share hit-testing and disc layout, while their subclasses supply tower choices or actions on a selected tower. GamePanel delegates drawing to BattlePainter. The painter draws the route hint, units, foreground and effects in order. ScoreBoard collects the campaign player’s name and draws the final rankings.

## Screens, side panel and audio

```mermaid
classDiagram
    GameFrame *-- TitlePanel
    GameFrame ..> ClimbController : starts run
    ClimbController *-- RunState
    ClimbController --> GameFrame : requests screens
    GameFrame *-- ChoicePanel
    GameFrame *-- RunResultPanel
    ChoicePanel ..> Choice : displays cards
    RunResultPanel o-- RunState
    GameFrame o-- MusicPlayer
    SidePanel o-- MusicPlayer
    SidePanel *-- StatChip
    SidePanel *-- StateBlock
    SidePanel *-- WavePreview
    SidePanel *-- TowerCard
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

GameFrame starts on TitlePanel. ClimbController switches between door choices, battles, relic choices and the run result. In the side panel, StatChip shows a resource or counter, StateBlock shows the phase and countdown, WavePreview draws the scheduled groups, and TowerCard shows the selected tower. The frame and side panel share the MusicPlayer from the audio package.

## Rule modifiers and Tower Climb

```mermaid
classDiagram
    Modifier <|-- ModifierSet
    ModifierSet o-- "0..*" Modifier : applies in order
    World o-- Modifier
    Tower o-- Modifier
    EnemyFactory o-- Modifier
    TowerType o-- TowerFactory
    class TowerFactory {
        <<interface>>
        +create(col, row, modifier) Tower*
    }
    Modifier <|-- Curse
    Modifier <|-- Relic
    Choice <|.. Relic
    Choice <|.. FloorOption
    FloorOption o-- Curse
    class Choice {
        <<interface>>
        +getTitle() String*
        +getDescription() String*
        +getIcon() Sprite*
    }
    class Relic {
        <<abstract>>
        +startingGold(gold) int
        +onAcquire(run)
    }
    RunState ..> RelicCatalog : builds pool
    RunState o-- "0..*" Relic : acquired relics
    RunState ..> FloorOption : offers doors
    RunState ..> WaveGenerator : generates floor waves
    RunState ..> ModifierSet : combines relics and curse
    RunState ..> World : creates floor battle
```

Modifier and ModifierSet belong to core. The campaign uses Modifier.NONE. For a climb floor, RunState combines the acquired relics in pick order and applies the door curse last. The rogue package supplies the cards, run state, catalogue and wave generator.

```mermaid
classDiagram
    Relic <|-- DamageRelic
    Relic <|-- RangeRelic
    Relic <|-- HasteRelic
    Relic <|-- FrostRelic
    Relic <|-- BlastRelic
    Relic <|-- PriceRelic
    Relic <|-- BountyRelic
    Relic <|-- InterestRelic
    Relic <|-- SupplyRelic
    Relic <|-- HeartRelic
```

RelicCatalog creates the named relics from these classes. For example, Rapid Fire and Quick Fuse both use HasteRelic, with a different tower type for each.
