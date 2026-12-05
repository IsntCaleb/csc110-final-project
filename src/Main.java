import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Entry point for the app. Asks New Game or Continue, then opens the play window.
public class Main {
    public static void main(String[] args) {
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> start());
    }

    // Shows the start pop-up and opens the game window with a new or loaded game.
    private static void start() {
        String[] choices = {"New Game", "Continue"};
        // BEYOND CSC110: showOptionDialog shows a pop-up with our own buttons and returns the index of the one clicked.
        int choice = JOptionPane.showOptionDialog(null, "Welcome to Abandoned Grounds.", "Abandoned Grounds",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        if (choice == JOptionPane.CLOSED_OPTION) {
            return; // closed the pop-up: don't start the game
        }

        Game game = null;
        String message = null;
        if (choice == 1) {
            game = SaveFile.load(SaveFile.DEFAULT_PATH);
            if (game == null) {
                message = "No saved game found. Started a new game.";
            } else {
                message = "Welcome back. Your saved game is loaded.";
            }
        }
        if (game == null) {
            game = new Game();
        }

        GameWindow window = new GameWindow(game);
        if (message != null) {
            window.showMessage(message);
        }
        window.setVisible(true);
    }
}
