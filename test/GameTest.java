import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

// Checks the Game rules: where you start and where you're allowed to walk.
public class GameTest {

    @Test
    void newGameStartsInStorageRoomWithBeans() {
        Game game = new Game();
        Room start = game.getCurrentRoom();
        assertEquals(Game.STORAGE, start.getName());
        assertTrue(start.hasExit(Game.KITCHEN));
        assertTrue(start.hasExit(Game.OFFICE));
        assertEquals(Game.BEANS, start.getItems().get(0).getName());
    }

    @Test
    void cannotMoveToRoomWithNoExit() {
        Game game = new Game();
        String message = game.move(Game.CAFE_FLOOR);
        assertEquals("You can't go that way.", message);
        assertEquals(Game.STORAGE, game.getCurrentRoom().getName());
    }

    @Test
    void officeIsLockedUntilUnlocked() {
        Game game = new Game();
        String message = game.move(Game.OFFICE);
        assertEquals("The office door is locked. The keycard must be around here somewhere...", message);
        assertEquals(Game.STORAGE, game.getCurrentRoom().getName());

        game.restoreOfficeUnlocked();
        game.move(Game.OFFICE);
        assertEquals(Game.OFFICE, game.getCurrentRoom().getName());
        assertTrue(game.getClues().contains("I hate RGB"));
    }

    @Test
    void takeMovesItemToInventoryOnlyOnce() {
        Game game = new Game();
        assertEquals("Please select an item.", game.takeItem(null));
        assertEquals("You pick up the Coffee Beans.", game.takeItem(Game.BEANS));
        assertEquals(Game.BEANS, game.getInventory().get(0).getName());
        assertTrue(game.getFoundItemNames().contains(Game.BEANS));
        assertEquals("Nothing to take here.", game.takeItem(Game.BEANS));
        assertEquals(1, game.getInventory().size());
    }

    @Test
    void useNeedsAnItemAndTheRightPlace() {
        Game game = new Game();
        assertEquals("Nothing to use.", game.useItem(null));
        game.takeItem(Game.BEANS);
        assertEquals("Please select an item.", game.useItem(null));
        assertEquals("Nothing happens.", game.useItem(Game.BEANS));
        assertEquals(Game.BEANS, game.getInventory().get(0).getName());
    }

    @Test
    void beansBrewInKitchenAndDrinkingGivesClue() {
        Game game = new Game();
        game.takeItem(Game.BEANS);
        game.move(Game.KITCHEN);
        game.useItem(Game.BEANS);
        assertEquals(Game.COFFEE, game.getInventory().get(0).getName());
        assertEquals(1, game.getInventory().size());

        assertEquals("You drink the coffee. The number 1928 is written on the bottom of the cup.", game.useItem(Game.COFFEE));
        assertTrue(game.getInventory().isEmpty());
        assertTrue(game.getClues().contains("1928"));
    }

    @Test
    void keycardUnlocksOfficeOnlyInStorageRoom() {
        Game game = new Game();
        game.move(Game.KITCHEN);
        game.move(Game.FRONT_COUNTER);
        game.move(Game.CAFE_FLOOR);
        game.takeItem(Game.KEYCARD);
        assertEquals("Nothing happens.", game.useItem(Game.KEYCARD));
        assertFalse(game.isOfficeUnlocked());

        game.move(Game.FRONT_COUNTER);
        game.move(Game.KITCHEN);
        game.move(Game.STORAGE);
        game.useItem(Game.KEYCARD);
        assertTrue(game.isOfficeUnlocked());
        assertEquals("The office door is already unlocked.", game.useItem(Game.KEYCARD));
    }

    @Test
    void registerRejectsBlankAndWrongThenRewardsOnlyOnce() {
        Game game = new Game();
        game.move(Game.KITCHEN);
        game.move(Game.FRONT_COUNTER);
        assertEquals("Type an answer first.", game.answerPuzzle(Game.REGISTER, "   "));
        assertEquals("That's not right.", game.answerPuzzle(Game.REGISTER, "1111"));
        game.answerPuzzle(Game.REGISTER, " 1928 ");
        assertEquals(Game.RECEIPT, game.getInventory().get(0).getName());
        assertTrue(game.getClues().contains("heart by egg"));

        assertEquals("Already solved.", game.answerPuzzle(Game.REGISTER, "1928"));
        assertEquals(1, game.getInventory().size());
    }

    @Test
    void colorPanelWaitsForSafeAndEscapeNeedsAllThreePuzzles() {
        Game game = new Game();
        game.restoreOfficeUnlocked();
        game.move(Game.OFFICE);
        assertEquals(Game.SAFE, game.getVisiblePuzzleHere().getName());
        assertEquals("Nothing to solve here.", game.answerPuzzle(Game.COLOR_PANEL, "Yellow"));

        game.answerPuzzle(Game.SAFE, "577");
        assertEquals(Game.COLOR_PANEL, game.getVisiblePuzzleHere().getName());
        assertEquals("Wrong. The panel buzzes.", game.answerPuzzle(Game.COLOR_PANEL, "Red"));
        game.answerPuzzle(Game.COLOR_PANEL, "Yellow");
        assertEquals("The door won't budge yet.", game.useItem(Game.BACK_DOOR_KEY));
        assertFalse(game.hasEscaped());

        game.move(Game.STORAGE);
        game.move(Game.KITCHEN);
        game.move(Game.FRONT_COUNTER);
        game.answerPuzzle(Game.REGISTER, "1928");
        game.move(Game.KITCHEN);
        game.move(Game.STORAGE);
        game.move(Game.OFFICE);
        game.useItem(Game.BACK_DOOR_KEY);
        assertTrue(game.hasEscaped());
    }

    @Test
    void progressSummaryCountsOnlyWhatWasDiscovered() {
        Game game = new Game();
        assertEquals("Rooms visited 1/5, Items found 0/5, Clues 0/4, Puzzles solved 0/3",
                game.getProgressSummary());

        game.takeItem(Game.BEANS);
        game.move(Game.KITCHEN);
        game.useItem(Game.BEANS);
        game.useItem(Game.COFFEE);
        game.move(Game.FRONT_COUNTER);
        assertEquals("Rooms visited 3/5, Items found 2/5, Clues 1/4, Puzzles solved 0/3",
                game.getProgressSummary());
    }

    @Test
    void searchFindsItemsContainingTextIgnoringCase() {
        Game game = new Game();
        game.restoreInventoryItem(Game.KEYCARD);
        game.restoreInventoryItem(Game.RECEIPT);
        game.restoreInventoryItem(Game.BACK_DOOR_KEY);
        ArrayList<Item> results = game.searchInventory("KEY");
        assertEquals(2, results.size());
        assertEquals(Game.KEYCARD, results.get(0).getName());
        assertEquals(Game.BACK_DOOR_KEY, results.get(1).getName());
    }

    @Test
    void searchWithNoMatchReturnsEmptyList() {
        Game game = new Game();
        game.restoreInventoryItem(Game.RECEIPT);
        assertTrue(game.searchInventory("pizza").isEmpty());
    }
}
