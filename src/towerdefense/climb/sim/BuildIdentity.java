/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Identifies the compiled rules, numeric tables and policy used for a cohort.
 */
package towerdefense.climb.sim;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunConfig;
import towerdefense.climb.tower.ClimbTowerConfig;

/** Digests computed from the classes actually loaded by this runner. */
public final class BuildIdentity {
    static final String RULES = Boolean.getBoolean("climb.baseline") ? "v2.8" : "v2.9";
    static final String POLICY = digest(FrozenTable.class, FrozenSupport.class, ShopPolicy.class,
            BoardValue.class, WaveValues.class, ShopMove.class, RoadFootprints.class, ScreenPolicy.class);
    static final String NUMBERS = digest(ClimbConfig.class, ClimbConfig.Form.class,
            ClimbConfig.Act.class, ClimbTowerConfig.class, RunConfig.class, Difficulty.class);

    /** Identifies the fixture population selected for this build. */
    public static final String LABEL = Boolean.getBoolean("climb.baseline") ? "v2.8 baseline" : "release candidate";
    /** SHA-256 of the selected numeric manifest. */
    public static final String MANIFEST = manifestDigest();

    private BuildIdentity() { }

    private static String manifestDigest() {
        String name = LABEL.equals("release candidate") ? "release-candidate.tsv" : "v2.8-baseline.tsv";
        String pack = LABEL.equals("release candidate") ? "pack-d3" : "pack-d";
        Path manifest = Path.of("balance", pack, "stat-manifests", name);
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(manifest)));
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Could not read the simulation stat manifest.", e);
        }
    }

    private static String digest(Class<?>... sources) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (Class<?> source : sources) bytes(digest, source);
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            throw new IllegalStateException("Could not identify the simulation build.", e);
        }
    }

    private static void bytes(MessageDigest digest, Class<?> source) throws IOException {
        String name = "/" + source.getName().replace('.', '/') + ".class";
        try (InputStream in = source.getResourceAsStream(name)) {
            digest.update(in.readAllBytes());
        }
    }
}
