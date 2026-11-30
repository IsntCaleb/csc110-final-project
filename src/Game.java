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

    private ArrayList<Room> rooms;
    private ArrayList<Puzzle> puzzles;
    private ArrayList<String> clues;
    private ArrayList<String> visitedRoomNames;
    private Room currentRoom;
    private boolean officeUnlocked;

    // Starts a brand-new game in the Storage Room.
    public Game() {
        rooms = new ArrayList<Room>();
        puzzles = new ArrayList<Puzzle>();
        clues = new ArrayList<String>();
        visitedRoomNames = new ArrayList<String>();
        officeUnlocked = false;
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

    public Room getCurrentRoom() {
        return currentRoom;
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
        Room office = new Room(OFFICE, "A cramped office. A whiteboard reads \"I hate RGB\". A safe under the desk has a sticker: \"A=1\". The Back Door is here.");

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
            description = "A hot cup of espresso. Something is written on the bottom of the cup.";
        } else if (name.equals(KEYCARD)) {
            description = "A plastic card labeled MANAGER.";
        } else if (name.equals(RECEIPT)) {
            description = "An old receipt. Someone drew a heart, signed \"egg\".";
        } else if (name.equals(BACK_DOOR_KEY)) {
            description = "A heavy brass key marked BACK DOOR.";
        }
        return new Item(name, description);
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
