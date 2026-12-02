/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Serializes and reads a build-phase save file.
 */
package towerdefense.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Reads and writes a plain-data game snapshot. */
public final class SaveGameStore {
    private SaveGameStore() {
    }

    /** Writes a complete snapshot to the given file. */
    public static void save(File file, SaveData data) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(file))) {
            output.writeObject(data);
        }
    }

    /** Reads a snapshot or reports the file that could not be loaded. */
    public static SaveData load(File file) throws IOException {
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            return (SaveData) input.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException(file + " is not a saved game of this version.", e);
        }
    }
}
