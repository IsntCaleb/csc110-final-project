import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
