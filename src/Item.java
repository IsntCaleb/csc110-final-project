// Something the player can carry, like the Coffee Beans or the Keycard.
// Plain data only: the rules for using an item live in Game.
public class Item {
    private String name;
    private String description;

    public Item(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    // Lists in the window show this text, so we return just the name.
    public String toString() {
        return name;
    }
}
