/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Parses the shared signed seed override for game and simulation launches.
 */
package towerdefense.climb.run;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

/** Command-line options passed to the climb game and the balance runner. */
public final class ClimbLaunch {
    private final List<String> positional = new ArrayList<>();
    private OptionalLong seed = OptionalLong.empty();
    private static OptionalLong interactiveSeed = OptionalLong.empty();

    /** Parses the seed option and retains the other arguments in order. */
    public ClimbLaunch(String[] args) {
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--climb-seed")) {
                if (++i == args.length || seed.isPresent()) throw new IllegalArgumentException("Expected one signed climb seed.");
                seed = OptionalLong.of(Long.parseLong(args[i]));
            } else positional.add(args[i]);
        }
    }

    /** Returns arguments belonging to the caller. */
    public List<String> positional() { return List.copyOf(positional); }

    /** Returns the requested seed, if supplied. */
    public OptionalLong seed() { return seed; }

    /** Selects the override for runs launched by this interactive process. */
    public void configureInteractive() { interactiveSeed = seed; }

    static long interactiveSeed(long generated) { return interactiveSeed.orElse(generated); }
}
