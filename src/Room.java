// One place in the coffee shop: its name, description, the names of the rooms
// next to it, and the items lying on the floor.
import java.util.ArrayList;

public class Room {
    private String name;
    private String description;
    private ArrayList<String> exitNames;
    private ArrayList<Item> items;

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
        this.exitNames = new ArrayList<String>();
        this.items = new ArrayList<Item>();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ArrayList<String> getExitNames() {
        return exitNames;
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    public void addExit(String roomName) {
        exitNames.add(roomName);
    }

    // True if a doorway leads from this room to the named room.
    public boolean hasExit(String roomName) {
        for (String exitName : exitNames) {
            if (exitName.equalsIgnoreCase(roomName)) {
                return true;
            }
        }
        return false;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    // Takes the item out of this room and returns it, or returns null if it isn't here.
    public Item removeItem(String itemName) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getName().equalsIgnoreCase(itemName)) {
                return items.remove(i);
            }
        }
        return null;
    }
}
