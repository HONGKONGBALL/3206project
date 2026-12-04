/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Packages the replayed summit and route traces with their cash and Warden records.
 */
package towerdefense.test;

import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import towerdefense.climb.sim.BuildIdentity;
import java.util.zip.GZIPOutputStream;

/** Exports the complete verified transcripts and small projections for the balance report. */
final class SummitEvidence implements Closeable {
    static final String ID_HEADER = "\tfixtureLabel\tstatManifest";
    static final String ID = "\t" + BuildIdentity.LABEL + "\t" + BuildIdentity.MANIFEST;
    private final Path directory;
    private final BufferedWriter cash;
    private final BufferedWriter warden;

    SummitEvidence(Path directory) throws IOException {
        this.directory = directory;
        cash = Files.newBufferedWriter(directory.resolve("summit-summary.tsv"));
        warden = Files.newBufferedWriter(directory.resolve("warden-events.tsv"));
        String header = "fixture\ttick\twave\tevent\tdetail\tgold\tlives" + ID_HEADER + "\n";
        cash.write(header);
        warden.write(header);
    }

    void save(String fixture, String log) throws IOException {
        try (GZIPOutputStream out = new GZIPOutputStream(Files.newOutputStream(directory.resolve(fixture + ".tsv.gz")))) {
            boolean header = true;
            for (String line : log.split("\\R")) {
                out.write((line + (header ? ID_HEADER : ID) + "\n").getBytes(StandardCharsets.UTF_8));
                header = false;
            }
        }
        String boss = "";
        List<String> events = List.of("spawn","enter","exit","death","escape","warden-phase-two");
        for (String line : log.split("\\R")) {
            String[] cells = line.split("\t");
            String kind = cells[2], detail = cells[3];
            String row = fixture + "\t" + line + ID + "\n";
            if (kind.equals("spawn") && detail.contains(" type=SpireWarden "))
                boss = detail.substring(0, detail.indexOf(' ') + 1);
            boolean checkpoint = detail.startsWith("checkpoint ") || detail.contains(" damageToWarden=");
            if (checkpoint || !boss.isEmpty() && detail.startsWith(boss) && events.contains(kind)) warden.write(row);
            if (fixture.equals("summit-standalone") && (kind.equals("clear") || kind.equals("sale") || kind.equals("input")
                    || kind.equals("result"))) cash.write(row);
        }
    }

    /** Finishes writing the report tables. */
    @Override public void close() throws IOException {
        try { cash.close(); } finally { warden.close(); }
    }
}
