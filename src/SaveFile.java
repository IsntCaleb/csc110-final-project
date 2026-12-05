// Saves the parts of a Game that change to a text file (one record per line, fields split by |),
// and builds a Game back from that file. Rooms, exits, and answers always come from Game's setup.
import java.io.File;
import java.io.PrintWriter;
import java.util.Scanner;

public class SaveFile {
    public static final String DEFAULT_PATH = "data/save.txt";

    // Writes the game to the file. Returns false if the file couldn't be written.
    public static boolean save(Game game, String path) {
        // BEYOND CSC110: try/catch handles errors (like a missing folder or no permission) without crashing.
        try {
            File file = new File(path);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs(); // make the data/ folder if it doesn't exist yet
            }
            // BEYOND CSC110: PrintWriter writes text to a file, like System.out.println writes to the screen.
            PrintWriter out = new PrintWriter(file, "UTF-8");
            writeLines(game, out);
            out.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Reads the file and returns the saved game, or null if there is no save file.
    public static Game load(String path) {
        File file = new File(path);
        if (!file.exists()) {
            return null;
        }
        Game game = new Game();
        // BEYOND CSC110: try/catch, plus a Scanner that reads from a file instead of the keyboard.
        try {
            Scanner in = new Scanner(file, "UTF-8");
            while (in.hasNextLine()) {
                applyLine(game, in.nextLine());
            }
            in.close();
        } catch (Exception e) {
            return null;
        }
        return game;
    }

    // One println per saved fact, in the format from docs/03-class-design.md.
    private static void writeLines(Game game, PrintWriter out) {
        out.println("ROOM|" + game.getCurrentRoom().getName());
        for (String roomName : game.getVisitedRoomNames()) {
            out.println("VISITED|" + roomName);
        }
        for (String itemName : game.getFoundItemNames()) {
            out.println("FOUND|" + itemName);
        }
        for (Item item : game.getInventory()) {
            out.println("INV|" + item.getName());
        }
        for (String clue : game.getClues()) {
            out.println("CLUE|" + clue);
        }
        for (Puzzle puzzle : game.getAllPuzzles()) {
            if (puzzle.isSolved()) {
                out.println("SOLVED|" + puzzle.getName());
            }
        }
        if (game.isOfficeUnlocked()) {
            out.println("UNLOCKED|Office");
        }
    }

    // Splits one line on | and calls the matching Game load helper. Lines it doesn't recognize are skipped.
    private static void applyLine(Game game, String line) {
        String[] parts = line.split("\\|"); // "\\|" means a real | character (split treats a bare | specially)
        if (parts.length < 2) {
            return;
        }
        String type = parts[0];
        String value = parts[1];
        if (type.equals("ROOM")) {
            game.restoreCurrentRoom(value);
        } else if (type.equals("VISITED")) {
            game.restoreVisited(value);
        } else if (type.equals("FOUND")) {
            game.restoreFound(value);
        } else if (type.equals("INV")) {
            game.restoreInventoryItem(value);
        } else if (type.equals("CLUE")) {
            game.addClue(value);
        } else if (type.equals("SOLVED")) {
            game.restoreSolved(value);
        } else if (type.equals("UNLOCKED")) {
            game.restoreOfficeUnlocked();
        }
    }
}
