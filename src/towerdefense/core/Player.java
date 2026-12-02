/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Maintains the player's gold, lives and score.
 */
package towerdefense.core;

import towerdefense.exception.InsufficientGoldException;

/** Owns the player's resources for one game. */
public final class Player {
    private int gold = GameConfig.STARTING_GOLD;
    private int lives = GameConfig.STARTING_LIVES;
    private int score;
    private int saleProceeds;

    /** Creates a player with the starting resources and a score of zero. */
    public Player() {
    }

    Player(int gold, int lives, int score) {
        this.gold = gold;
        this.lives = lives;
        this.score = score;
    }

    /** Returns the current gold balance. */
    public int getGold() {
        return gold;
    }

    /** Returns the remaining lives. */
    public int getLives() {
        return lives;
    }

    /** Returns the accumulated score. */
    public int getScore() {
        return score;
    }

    /** Credits a nonnegative amount of gold. */
    public void earn(int amount) {
        checkAmount(amount);
        gold += amount;
    }

    /** Pays a nonnegative amount, throwing a checked exception if gold is insufficient. */
    public void spend(int amount) throws InsufficientGoldException {
        checkAmount(amount);
        if (amount > gold) {
            throw new InsufficientGoldException(amount, gold);
        }
        gold -= amount;
        saleProceeds = Math.max(0, saleProceeds - amount);
    }

    int payForTower(int price) throws InsufficientGoldException {
        int proceeds = Math.min(saleProceeds, price);
        spend(price);
        return proceeds;
    }

    /** Returns the sale income to its eligible and liquidation balances. */
    void refund(int amount, int proceeds) {
        earn(amount);
        saleProceeds += proceeds;
    }

    int eligibleGold() {
        return gold - saleProceeds;
    }

    /** Restores lives from a climb relic. */
    public void heal(int amount) {
        lives += amount;
    }

    /** Deducts a nonnegative number of lives, stopping at zero. */
    public void loseLives(int amount) {
        checkAmount(amount);
        lives = Math.max(0, lives - amount);
    }

    /** Awards a nonnegative number of points. */
    public void addScore(int amount) {
        checkAmount(amount);
        score += amount;
    }

    private void checkAmount(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be nonnegative.");
        }
    }
}
