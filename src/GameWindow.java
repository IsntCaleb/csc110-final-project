import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

// The main play screen. It shows the current room, its exits, items, and puzzle,
// and a message line. Every button just calls a Game method and then redraws the screen.
// BEYOND CSC110: "extends JFrame" means GameWindow IS a window and gets all of JFrame's abilities (inheritance).
public class GameWindow extends JFrame {
    private Game game;

    private JLabel roomNameLabel;
    private JTextArea descriptionArea;
    private JPanel exitsPanel;
    private DefaultListModel<Item> itemsHereModel;
    private JLabel puzzleLabel;
    private JLabel messageLabel;

    public GameWindow(Game game) {
        super("Abandoned Grounds");
        this.game = game;
        add(buildRoomArea(), BorderLayout.NORTH);
        add(buildMiddleArea(), BorderLayout.CENTER);
        add(buildMessageArea(), BorderLayout.SOUTH);
        showMessage("You wake up on the cold floor of the storage room...");
        refresh();
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    // Top of the window: room name in big letters, description underneath.
    private JPanel buildRoomArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        roomNameLabel = new JLabel();
        roomNameLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        descriptionArea = new JTextArea(3, 40);
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        panel.add(roomNameLabel, BorderLayout.NORTH);
        panel.add(descriptionArea, BorderLayout.CENTER);
        return panel;
    }

    // Middle of the window: exits, items lying here, and the puzzle here.
    private JPanel buildMiddleArea() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        exitsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        exitsPanel.setBorder(BorderFactory.createTitledBorder("Exits"));
        panel.add(exitsPanel);

        itemsHereModel = new DefaultListModel<Item>();
        JList<Item> itemsHereList = new JList<Item>(itemsHereModel);
        JScrollPane itemsScroll = new JScrollPane(itemsHereList);
        itemsScroll.setBorder(BorderFactory.createTitledBorder("Items here"));
        panel.add(itemsScroll);

        puzzleLabel = new JLabel();
        puzzleLabel.setBorder(BorderFactory.createTitledBorder("Puzzle here"));
        panel.add(puzzleLabel);
        return panel;
    }

    // Bottom of the window: one line that shows the result of the last action.
    private JPanel buildMessageArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messageLabel = new JLabel();
        messageLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
        panel.add(messageLabel, BorderLayout.CENTER);
        return panel;
    }

    // Redraws everything from the Game's current state.
    private void refresh() {
        Room room = game.getCurrentRoom();
        roomNameLabel.setText(room.getName());
        descriptionArea.setText(room.getDescription());
        refreshExits(room);
        refreshItemsHere(room);
        refreshPuzzle();
    }

    // One button per exit. Clicking it asks the Game to move there.
    private void refreshExits(Room room) {
        exitsPanel.removeAll();
        for (String exitName : room.getExitNames()) {
            JButton button = new JButton("Go to " + exitName);
            // BEYOND CSC110: this "lambda" (->) is the code that runs when the button is clicked.
            button.addActionListener(event -> moveTo(exitName));
            exitsPanel.add(button);
        }
        // BEYOND CSC110: Swing must be told to re-layout and repaint after buttons are swapped.
        exitsPanel.revalidate();
        exitsPanel.repaint();
    }

    private void refreshItemsHere(Room room) {
        itemsHereModel.clear();
        ArrayList<Item> items = room.getItems();
        for (Item item : items) {
            itemsHereModel.addElement(item);
        }
    }

    private void refreshPuzzle() {
        Puzzle puzzle = game.getVisiblePuzzleHere();
        if (puzzle == null) {
            puzzleLabel.setText("Nothing to solve here.");
        } else if (puzzle.isSolved()) {
            puzzleLabel.setText(puzzle.getName() + " (solved)");
        } else {
            puzzleLabel.setText(puzzle.getName() + ": " + puzzle.getQuestion());
        }
    }

    private void moveTo(String roomName) {
        String message = game.move(roomName);
        showMessage(message);
        refresh();
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
    }
}
