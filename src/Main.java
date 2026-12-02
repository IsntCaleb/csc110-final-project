import javax.swing.SwingUtilities;

// Entry point for the app. Starts a new game and opens the play window.
// (The New Game / Continue pop-up comes later, with save/load in F12.)
public class Main {
    public static void main(String[] args) {
        // BEYOND CSC110: Swing windows must be created on the "event thread"; invokeLater does that.
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow(new Game());
            window.setVisible(true);
        });
    }
}
