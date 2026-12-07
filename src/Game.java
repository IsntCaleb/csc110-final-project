// The manager class: owns all the rooms, puzzles, and clues, knows where the player is,
// and enforces every rule. Each action returns a message for the window to show.
import java.util.ArrayList;

public class Game {
    // Room names (spelled in one place so typos can't sneak in)
    public static final String CAFE_FLOOR = "Café Floor";
    public static final String FRONT_COUNTER = "Front Counter";
    public static final String KITCHEN = "Kitchen";
    public static final String STORAGE = "Storage Room";
    public static final String OFFICE = "Manager's Office";

    // Item names
    public static final String BEANS = "Coffee Beans";
    public static final String COFFEE = "Cup of Coffee";
    public static final String KEYCARD = "Manager's Keycard";
    public static final String RECEIPT = "Receipt";
    public static final String BACK_DOOR_KEY = "Back Door Key";

    // Puzzle names
    public static final String REGISTER = "Cash Register";
    public static final String SAFE = "Safe";
    public static final String COLOR_PANEL = "Color Panel";

    // How many items and clues exist in the whole game (for the progress summary).
    public static final int TOTAL_ITEMS = 5;
    public static final int TOTAL_CLUES = 4;

    private ArrayList<Room> rooms;
    private ArrayList<Puzzle> puzzles;
    private ArrayList<Item> inventory;
    private ArrayList<String> clues;
    private ArrayList<String> visitedRoomNames;
    private ArrayList<String> foundItemNames;
    private Room currentRoom;
    private boolean officeUnlocked;
    private boolean escaped;

    // Starts a brand-new game in the Storage Room.
    public Game() {
        rooms = new ArrayList<Room>();
        puzzles = new ArrayList<Puzzle>();
        inventory = new ArrayList<Item>();
        clues = new ArrayList<String>();
        visitedRoomNames = new ArrayList<String>();
        foundItemNames = new ArrayList<String>();
        officeUnlocked = false;
        escaped = false;
        setupWorld();
        currentRoom = findRoom(STORAGE);
        visitedRoomNames.add(STORAGE);
    }

    // Walks to a neighboring room, unless there's no doorway or the Office is still locked.
    public String move(String roomName) {
        if (!currentRoom.hasExit(roomName)) {
            return "You can't go that way.";
        }
        if (roomName.equals(OFFICE) && !officeUnlocked) {
            return "The office door is locked. The keycard must be around here somewhere...";
        }
        currentRoom = findRoom(roomName);
        if (!visitedRoomNames.contains(roomName)) {
            visitedRoomNames.add(roomName);
        }
        if (roomName.equals(OFFICE)) {
            addClue("I hate RGB");
            addClue("A=1");
        }
        return "You walk into the " + roomName + ".";
    }

    // Picks up the selected item (null means nothing is selected) and moves it into the inventory.
    public String takeItem(String itemName) {
        if (currentRoom.getItems().isEmpty()) {
            return "Nothing to take here.";
        }
        Item item = currentRoom.removeItem(itemName);
        if (item == null) {
            return "Please select an item.";
        }
        addToInventory(item);
        return "You pick up the " + item.getName() + ".";
    }

    // Uses the selected item. Each item only works in its own place; anywhere else, nothing happens.
    public String useItem(String itemName) {
        if (inventory.isEmpty()) {
            return "Nothing to use.";
        }
        Item item = findInventoryItem(itemName);
        if (item == null) {
            return "Please select an item.";
        }
        String name = item.getName();
        String here = currentRoom.getName();
        if (name.equals(BEANS) && here.equals(KITCHEN)) {
            inventory.remove(item);
            addToInventory(createItem(COFFEE));
            return "The machine whirs. You get a Cup of Coffee.";
        } else if (name.equals(COFFEE)) {
            inventory.remove(item);
            addClue("1928");
            return "You drink the coffee. The number 1928 is written on the bottom of the cup.";
        } else if (name.equals(KEYCARD) && here.equals(STORAGE)) {
            return unlockOffice();
        } else if (name.equals(BACK_DOOR_KEY) && here.equals(OFFICE)) {
            return tryEscape();
        }
        return "Nothing happens.";
    }

    // Checks an answer to a puzzle in this room. A solved puzzle never gives its reward again.
    public String answerPuzzle(String puzzleName, String answer) {
        Puzzle puzzle = findPuzzle(puzzleName);
        if (puzzle == null || !isPuzzleHere(puzzle)) {
            return "Nothing to solve here.";
        }
        if (puzzle.isSolved()) {
            return "Already solved.";
        }
        if (answer == null || answer.trim().isEmpty()) {
            return "Type an answer first.";
        }
        if (!puzzle.isCorrect(answer)) {
            if (puzzle.getName().equals(COLOR_PANEL)) {
                return "Wrong. The panel buzzes.";
            }
            return "That's not right.";
        }
        puzzle.markSolved();
        return giveReward(puzzle);
    }

    // The puzzle the player can see in this room, or null if there isn't one.
    // In the Office, the Color Panel takes the Safe's place once the Safe is solved.
    public Puzzle getVisiblePuzzleHere() {
        if (currentRoom.getName().equals(OFFICE) && findPuzzle(SAFE).isSolved()) {
            return findPuzzle(COLOR_PANEL);
        }
        for (Puzzle puzzle : puzzles) {
            if (puzzle.getRoomName().equals(currentRoom.getName())) {
                return puzzle;
            }
        }
        return null;
    }

    // Adds a clue to the list, but only the first time it's discovered.
    public void addClue(String clue) {
        if (!clues.contains(clue)) {
            clues.add(clue);
        }
    }

    // Load helper: SaveFile calls this when the save file says the Office was unlocked.
    public void restoreOfficeUnlocked() {
        officeUnlocked = true;
    }

    // Load helper: puts the player in the saved room (ignored if the name is unknown).
    public void restoreCurrentRoom(String roomName) {
        Room room = findRoom(roomName);
        if (room != null) {
            currentRoom = room;
        }
    }

    // Load helper: remembers a room was visited (each name only once).
    public void restoreVisited(String roomName) {
        if (findRoom(roomName) != null && !visitedRoomNames.contains(roomName)) {
            visitedRoomNames.add(roomName);
        }
    }

    // Load helper: remembers an item was found, and takes it off the floor of whatever room it started in.
    public void restoreFound(String itemName) {
        if (!foundItemNames.contains(itemName)) {
            foundItemNames.add(itemName);
        }
        for (Room room : rooms) {
            room.removeItem(itemName);
        }
    }

    // Load helper: puts an item back in the inventory.
    public void restoreInventoryItem(String itemName) {
        inventory.add(createItem(itemName));
    }

    // Load helper: marks a puzzle as solved, without giving its reward again (the reward is in the save already).
    public void restoreSolved(String puzzleName) {
        Puzzle puzzle = findPuzzle(puzzleName);
        if (puzzle != null) {
            puzzle.markSolved();
        }
    }

    // Counts what the player has actually discovered so far, e.g. for the Progress box and the end screen.
    public String getProgressSummary() {
        int solvedCount = 0;
        for (Puzzle puzzle : puzzles) {
            if (puzzle.isSolved()) {
                solvedCount++;
            }
        }
        return "Rooms visited " + visitedRoomNames.size() + "/" + rooms.size()
                + ", Items found " + foundItemNames.size() + "/" + TOTAL_ITEMS
                + ", Clues " + clues.size() + "/" + TOTAL_CLUES
                + ", Puzzles solved " + solvedCount + "/" + puzzles.size();
    }

    // Returns the inventory items whose name contains the search text, ignoring upper/lower case.
    public ArrayList<Item> searchInventory(String text) {
        String lowerText = text.trim().toLowerCase();
        ArrayList<Item> matches = new ArrayList<Item>();
        for (Item item : inventory) {
            if (item.getName().toLowerCase().contains(lowerText)) {
                matches.add(item);
            }
        }
        return matches;
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public ArrayList<Item> getInventory() {
        return inventory;
    }

    public ArrayList<String> getFoundItemNames() {
        return foundItemNames;
    }

    public boolean hasEscaped() {
        return escaped;
    }

    public ArrayList<String> getClues() {
        return clues;
    }

    public ArrayList<String> getVisitedRoomNames() {
        return visitedRoomNames;
    }

    public ArrayList<Puzzle> getAllPuzzles() {
        return puzzles;
    }

    public boolean isOfficeUnlocked() {
        return officeUnlocked;
    }

    // Builds the 5 rooms in a line, places the starting items, and creates the 3 puzzles.
    // Edit the text in quotes to change what the player reads.
    private void setupWorld() {
        Room cafe = new Room(CAFE_FLOOR, "Overturned chairs and faded menus. There's a card on one of the tables.");
        Room counter = new Room(FRONT_COUNTER, "The ordering counter. The cash register still opens, but you need the CODE.");
        Room kitchen = new Room(KITCHEN, "A greasy kitchen. An old espresso machine still hums on the counter.");
        Room storage = new Room(STORAGE, "You wake up on cold concrete between shelves of dusty boxes. The office door has a card reader.");
        Room office = new Room(OFFICE, "A cramped office. A whiteboard reads \"I hate RGB\". A safe under the desk has a sticker that says \"A=1\". The Back Door is here.");

        connect(cafe, counter);
        connect(counter, kitchen);
        connect(kitchen, storage);
        connect(storage, office);

        storage.addItem(createItem(BEANS));
        cafe.addItem(createItem(KEYCARD));

        rooms.add(cafe);
        rooms.add(counter);
        rooms.add(kitchen);
        rooms.add(storage);
        rooms.add(office);

        puzzles.add(new Puzzle(REGISTER, FRONT_COUNTER, "The register asks for a 4-digit code.", "1928"));
        puzzles.add(new Puzzle(SAFE, OFFICE, "The safe has a 3-digit dial.", "577"));
        puzzles.add(new Puzzle(COLOR_PANEL, OFFICE, "Four buttons light up.", "Yellow"));
    }

    // Adds a doorway both ways, so every exit can be walked back through.
    private void connect(Room first, Room second) {
        first.addExit(second.getName());
        second.addExit(first.getName());
    }

    // Makes an item with its description, based on its name.
    private Item createItem(String name) {
        String description = "";
        if (name.equals(BEANS)) {
            description = "A sack of dark roast beans. Smells like they'd still brew.";
        } else if (name.equals(COFFEE)) {
            description = "A hot cup of espresso. It smells delicious.";
        } else if (name.equals(KEYCARD)) {
            description = "A plastic card labeled MANAGER.";
        } else if (name.equals(RECEIPT)) {
            description = "An old receipt. Someone drew a heart, signed \"egg\".";
        } else if (name.equals(BACK_DOOR_KEY)) {
            description = "A heavy brass key marked BACK DOOR.";
        }
        return new Item(name, description);
    }

    // Puts an item in the inventory and remembers it was found (for the progress summary).
    private void addToInventory(Item item) {
        inventory.add(item);
        if (!foundItemNames.contains(item.getName())) {
            foundItemNames.add(item.getName());
        }
    }

    // The Keycard opens the Office for good.
    private String unlockOffice() {
        if (officeUnlocked) {
            return "The office door is already unlocked.";
        }
        officeUnlocked = true;
        return "The card reader beeps. The office door unlocks.";
    }

    // The Back Door only opens once all 3 puzzles are solved.
    private String tryEscape() {
        for (Puzzle puzzle : puzzles) {
            if (!puzzle.isSolved()) {
                return "The door won't budge yet.";
            }
        }
        escaped = true;
        return "The Back Door swings open. You escaped!";
    }

    // Gives a just-solved puzzle's reward. Only called once per puzzle, right after it's solved.
    private String giveReward(Puzzle puzzle) {
        String name = puzzle.getName();
        if (name.equals(REGISTER)) {
            addToInventory(createItem(RECEIPT));
            addClue("heart by egg");
            return "Correct! The register opens. You find a Receipt with a heart drawn on it signed \"egg\".";
        } else if (name.equals(SAFE)) {
            return "Correct! The safe clicks open. Inside is a panel with four colored buttons.";
        }
        addToInventory(createItem(BACK_DOOR_KEY));
        return "Correct! The panel turns green and drops a Back Door Key.";
    }

    // True if the puzzle is in this room (the Color Panel also needs the Safe solved first).
    private boolean isPuzzleHere(Puzzle puzzle) {
        if (!puzzle.getRoomName().equals(currentRoom.getName())) {
            return false;
        }
        if (puzzle.getName().equals(COLOR_PANEL)) {
            return findPuzzle(SAFE).isSolved();
        }
        return true;
    }

    // Finds a puzzle by name, or returns null if there isn't one.
    private Puzzle findPuzzle(String name) {
        for (Puzzle puzzle : puzzles) {
            if (puzzle.getName().equalsIgnoreCase(name)) {
                return puzzle;
            }
        }
        return null;
    }

    // Finds an item the player is carrying, or returns null (also when nothing is selected).
    private Item findInventoryItem(String name) {
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(name)) {
                return item;
            }
        }
        return null;
    }

    // Finds a room by name, or returns null if there isn't one.
    private Room findRoom(String name) {
        for (Room room : rooms) {
            if (room.getName().equalsIgnoreCase(name)) {
                return room;
            }
        }
        return null;
    }
}
