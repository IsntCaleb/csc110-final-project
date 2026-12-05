import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Checks that saving and loading gives back the same game (F12).
public class SaveFileTest {
    // Tests write to out/ (rebuilt on every test run) so they never touch the real data/save.txt.
    private static final String TEST_PATH = "out/test-save.txt";

    // Plays partway: brews and drinks the coffee, solves the Register, gets the Keycard, unlocks the Office.
    private Game playToUnlockedOffice() {
        Game game = new Game();
        game.takeItem(Game.BEANS);
        game.move(Game.KITCHEN);
        game.useItem(Game.BEANS);
        game.useItem(Game.COFFEE);
        game.move(Game.FRONT_COUNTER);
        game.answerPuzzle(Game.REGISTER, "1928");
        game.move(Game.CAFE_FLOOR);
        game.takeItem(Game.KEYCARD);
        game.move(Game.FRONT_COUNTER);
        game.move(Game.KITCHEN);
        game.move(Game.STORAGE);
        game.useItem(Game.KEYCARD);
        return game;
    }

    @Test
    void saveThenLoadGivesBackTheSameGame() {
        Game original = playToUnlockedOffice();
        assertTrue(SaveFile.save(original, TEST_PATH));

        Game loaded = SaveFile.load(TEST_PATH);
        assertEquals(Game.STORAGE, loaded.getCurrentRoom().getName());
        assertEquals(original.getInventory().toString(), loaded.getInventory().toString());
        assertEquals(original.getClues(), loaded.getClues());
        assertEquals(original.getVisitedRoomNames(), loaded.getVisitedRoomNames());
        assertEquals(original.getFoundItemNames(), loaded.getFoundItemNames());
        assertTrue(loaded.isOfficeUnlocked());
        assertEquals(original.getProgressSummary(), loaded.getProgressSummary());
    }

    @Test
    void foundItemsDoNotReappearInTheirRoom() {
        Game original = playToUnlockedOffice();
        SaveFile.save(original, TEST_PATH);

        Game loaded = SaveFile.load(TEST_PATH);
        // We're in the Storage Room, where the Beans started. They were used up, so the room is empty.
        assertEquals(0, loaded.getCurrentRoom().getItems().size());
    }

    @Test
    void loadingAMissingFileReturnsNull() {
        assertNull(SaveFile.load("out/no-such-file.txt"));
    }
}
