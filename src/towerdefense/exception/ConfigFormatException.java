/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Identifies the file and line containing a configuration error.
 */
package towerdefense.exception;

/** A format error in a game data file. */
public class ConfigFormatException extends GameException {
    private static final long serialVersionUID = 1L;
    private final String fileName;
    private final int line;

    /** Records the file name, one-based line number and reason. */
    public ConfigFormatException(String fileName, int line, String reason) {
        super(fileName + ", line " + line + ": " + reason);
        this.fileName = fileName;
        this.line = line;
    }

    /** Returns the name of the input file. */
    public String getFileName() {
        return fileName;
    }

    /** Returns the one-based line number. */
    public int getLine() {
        return line;
    }
}
