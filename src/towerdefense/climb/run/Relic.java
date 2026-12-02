/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Lists all collectible relics in draw order.
 */
package towerdefense.climb.run;

import java.util.function.Supplier;
import towerdefense.core.Modifier;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Relic cards and their run-local rule factories. */
public enum Relic {
    WHETSTONE("Whetstone", "Double the first tower hit on each enemy.",
            Rarity.COMMON, null, Sprite.RELIC_WHETSTONE, CommonRelics.Whetstone::new),
    LONE_WATCH("Lone Watch", "Isolated towers deal 20% more damage.",
            Rarity.COMMON, null, Sprite.RELIC_EYE, CommonRelics.LoneWatch::new),
    TIGHT_RANKS("Tight Ranks", "Two neighbouring towers grant +15% attack speed.",
            Rarity.COMMON, null, Sprite.RELIC_TIGHT_RANKS, CommonRelics.TightRanks::new),
    QUARTERMASTER("Quartermaster", "The first build on each floor is free.",
            Rarity.COMMON, null, Sprite.RELIC_CHEST, CommonRelics.Quartermaster::new),
    SCRAP_DEALER("Scrap Dealer", "Countdown sales refund 100%. Combat sales refund 70%.",
            Rarity.COMMON, null, Sprite.RELIC_SALVAGE, CommonRelics.ScrapDealer::new),
    EARLY_BIRD("Early Bird", "Qualifying early calls pay double.",
            Rarity.COMMON, null, Sprite.RELIC_RAPID, CommonRelics.EarlyBird::new),
    FIELD_RATIONS("Field Rations", "Gain one life after each cleared floor.",
            Rarity.COMMON, null, Sprite.RELIC_FIELD_RATIONS, CommonRelics.FieldRations::new),
    EMBER_PURSE("Ember Purse", "Gain 30% more shards.",
            Rarity.COMMON, null, Sprite.RELIC_INTEREST, CommonRelics.EmberPurse::new),
    BARBED_BOLTS("Barbed Bolts", "Limited Ballista bolts pierce one more enemy.",
            Rarity.UNCOMMON, TowerType.BALLISTA, Sprite.RELIC_ARROWS, CraftRelics.BarbedBolts::new),
    CONDUCTOR("Conductor", "Chain lightning gains one additional jump.",
            Rarity.UNCOMMON, TowerType.TESLA_COIL, Sprite.RELIC_CONDUCTOR, CraftRelics.Conductor::new),
    WIDE_BEACON("Wide Beacon", "Chill aura radius increases by 0.75 tile.",
            Rarity.UNCOMMON, TowerType.CHILL_BEACON, Sprite.RELIC_COLD, CraftRelics.WideBeacon::new),
    HEAVY_POWDER("Heavy Powder", "Blast radius increases by 0.4 tile.",
            Rarity.UNCOMMON, TowerType.BOMBARD, Sprite.RELIC_SHELLS, CraftRelics.HeavyPowder::new),
    LINGERING_VENOM("Lingering Venom", "Poison doses last 50% longer.",
            Rarity.UNCOMMON, TowerType.VENOM_SPIRE, Sprite.RELIC_LINGERING_VENOM, CraftRelics.LingeringVenom::new),
    GILDED_BANNER("Gilded Banner", "Projected banners give 10 extra percentage points of speed.",
            Rarity.UNCOMMON, TowerType.WAR_BANNER, Sprite.RELIC_GILDED_BANNER, CraftRelics.GildedBanner::new),
    APPRENTICE("Apprentice", "Pay half the mastery fee, rounded down.",
            Rarity.UNCOMMON, null, Sprite.RELIC_BARGAIN, CraftRelics.Apprentice::new),
    MASTER_SMITH("Master Smith", "Fusion is free. Hybrids attack 15% faster.",
            Rarity.UNCOMMON, null, Sprite.RELIC_ENGINEER, CraftRelics.MasterSmith::new),
    EXECUTIONER("Executioner", "Execute regulars below 15% HP and bosses below 5%.",
            Rarity.RARE, null, Sprite.RELIC_EXECUTIONER, RareRelics.Executioner::new),
    CHAIN_REACTION("Chain Reaction", "Kills deal 10% of the victim’s max HP within one tile.",
            Rarity.RARE, null, Sprite.RELIC_BLAST, RareRelics.ChainReaction::new),
    OVERTIME("Overtime", "Gain 25% attack speed once the wave finishes spawning.",
            Rarity.RARE, null, Sprite.RELIC_RAPID, RareRelics.Overtime::new),
    SECOND_WIND("Second Wind", "Once per run, recover to five lives on an ordinary fatal leak.",
            Rarity.RARE, null, Sprite.RELIC_HEART, RareRelics.SecondWind::new),
    CARTOGRAPHER("Cartographer", "Choose among four doors.",
            Rarity.RARE, null, Sprite.RELIC_CARTOGRAPHER, RareRelics.Cartographer::new),
    GLASS_SPIRE("Glass Spire", "Tower damage +40%. Each escape costs one extra life.",
            Rarity.RARE, null, Sprite.RELIC_GLASS_SPIRE, RareRelics.GlassSpire::new),
    TREANT_HEART("Treant Heart", "Gain eight lives now and two after each later boss kill.",
            Rarity.BOSS, null, Sprite.RELIC_HEART, RareRelics.TreantHeart::new),
    GIANTS_RIME("Giant’s Rime", "Aura slows linger 0.5 s. Freezes and stuns last 30% longer. Enemy HP and shields ×1.10.",
            Rarity.BOSS, null, Sprite.RELIC_FROST, RareRelics.GiantsRime::new);

    private final String title;
    private final String description;
    private final Rarity rarity;
    private final TowerType requiredTower;
    private final Sprite icon;
    private final Supplier<Modifier> factory;

    Relic(String title, String description, Rarity rarity, TowerType requiredTower, Sprite icon,
            Supplier<Modifier> factory) {
        this.title = title;
        this.description = description;
        this.rarity = rarity;
        this.requiredTower = requiredTower;
        this.icon = icon;
        this.factory = factory;
    }

    /** Returns the card's title. */
    public String getTitle() { return title; }

    /** Returns the card's effect. */
    public String getDescription() { return description; }

    /** Returns the rarity used for offer draws and pricing. */
    public Rarity getRarity() { return rarity; }

    /** Returns the required blueprint, or null for a general relic. */
    public TowerType getRequiredTower() { return requiredTower; }

    /** Returns the card's icon. */
    public Sprite getIcon() { return icon; }

    /** Creates an effect owned by a single run. */
    public Modifier newModifier() { return factory.get(); }
}
