/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Compares paired outcomes in the order defined by the balance acceptance test.
 */
package towerdefense.climb.sim;

final class PairVerdict {
    private final boolean economic;
    private int pairs;
    private int takeReversals, holdReversals;
    private int takeOther, holdOther;
    private int takeSpend, holdSpend;
    private int takeOpportunities, holdOpportunities;
    private int takeUses, holdUses;
    private int matchingUses, mismatches;

    PairVerdict(boolean economic) { this.economic = economic; }

    private static int number(String[] row, int index) { return Integer.parseInt(row[index]); }

    String compare(String[] take, String[] hold) {
        if (take.length != hold.length || take.length < 12) throw new IllegalArgumentException("Unexpected branch columns.");
        pairs++;
        takeOpportunities += number(take, 7);
        holdOpportunities += number(hold, 7);
        takeUses += number(take, 8);
        holdUses += number(hold, 8);
        if (!take[9].equals(hold[9])) mismatches++;
        else if (!take[9].isEmpty() && number(take, 8) > 0) matchingUses++;

        boolean takeWon = take[0].equals("WIN");
        boolean holdWon = hold[0].equals("WIN");
        if (takeWon != holdWon) {
            if (takeWon) takeReversals++;
            else holdReversals++;
            return takeWon ? "TAKE_RUN_WIN" : "HOLD_RUN_WIN";
        }
        int difference = Integer.compare(number(take, 1), number(hold, 1));
        if (difference == 0) difference = Integer.compare(number(take, 2), number(hold, 2));
        if (difference == 0) difference = Integer.compare(number(hold, 3), number(take, 3));
        if (difference == 0) difference = Integer.compare(number(take, 4), number(hold, 4));
        if (difference != 0) {
            if (difference > 0) takeOther++;
            else holdOther++;
            return difference > 0 ? "TAKE_GAMEPLAY" : "HOLD_GAMEPLAY";
        }
        difference = Integer.compare(number(hold, 5), number(take, 5));
        if (difference == 0) difference = Integer.compare(number(hold, 6), number(take, 6));
        if (difference == 0) return "TIE";
        if (difference > 0) takeSpend++;
        else holdSpend++;
        return difference > 0 ? "TAKE_SPEND_ONLY" : "HOLD_SPEND_ONLY";
    }

    String totals() {
        return pairs + "\t" + takeReversals + "\t" + holdReversals + "\t" + takeOther + "\t" + holdOther
                + "\t" + takeSpend + "\t" + holdSpend + "\t" + takeOpportunities + "\t" + holdOpportunities
                + "\t" + takeUses + "\t" + holdUses + "\t" + matchingUses + "\t" + mismatches;
    }

    String outcome() {
        if (pairs < OptionSample.TARGET) return "OPEN_FEWER_THAN_30_PAIRS";
        if (Math.abs(takeReversals - holdReversals) > 6) return "FAIL_WIN_GAP";
        if (economic && mismatches > 0) return "OPEN_TRANSACTION_MISMATCH";
        if (economic && matchingUses == 0) return "OPEN_USE";
        int take = takeReversals + takeOther + (economic ? takeSpend : 0);
        int hold = holdReversals + holdOther + (economic ? holdSpend : 0);
        return take >= 3 && hold >= 3 ? "PASS" : "FAIL_BRANCH_DECISIONS";
    }
}
