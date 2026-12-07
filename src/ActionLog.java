// Remembers the last few messages the game showed, newest first, so the player can look back (F14).
// Plain model class: no Swing, so its rules can be tested.
import java.util.ArrayList;

public class ActionLog {
    public static final int MAX_MESSAGES = 5;

    private ArrayList<String> messages;

    public ActionLog() {
        messages = new ArrayList<String>();
    }

    // Puts the new message at the front. If that makes more than 5, the oldest (last) one is dropped.
    public void addMessage(String message) {
        messages.add(0, message);
        if (messages.size() > MAX_MESSAGES) {
            messages.remove(messages.size() - 1);
        }
    }

    // Empties the log (used when a new game starts).
    public void clear() {
        messages.clear();
    }

    public ArrayList<String> getMessages() {
        return messages;
    }
}
