import java.awt.BorderLayout;
import java.awt.Dimension;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

// The main play screen. It shows the current room, its exits, items, and puzzle,
// your inventory, and a message line. Every button just calls a Game method and then redraws the screen.
// BEYOND CSC110: "extends JFrame" means GameWindow IS a window and gets all of JFrame's abilities (inheritance).
public class GameWindow extends JFrame {
    private Game game;

    private JLabel roomNameLabel;
    private JTextArea descriptionArea;
    private JPanel exitsPanel;
    private DefaultListModel<Item> itemsHereModel;
    private JList<Item> itemsHereList;
    private DefaultListModel<Item> inventoryModel;
    private JList<Item> inventoryList;
    private JLabel puzzleLabel;
    private JLabel messageLabel;

    public GameWindow(Game game) {
        super("Abandoned Grounds");
        this.game = game;
        add(buildRoomArea(), BorderLayout.NORTH);
        add(buildMiddleArea(), BorderLayout.CENTER);
        add(buildInventoryArea(), BorderLayout.EAST);
        add(buildMessageArea(), BorderLayout.SOUTH);
        showMessage("You wake up on the cold floor of the storage room...");
        refresh();
        setSize(850, 550);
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
        itemsHereList = new JList<Item>(itemsHereModel);
        JButton takeButton = new JButton("Take");
        takeButton.addActionListener(event -> takeSelectedItem());
        panel.add(listWithButton("Items here", itemsHereList, takeButton));

        puzzleLabel = new JLabel();
        puzzleLabel.setBorder(BorderFactory.createTitledBorder("Puzzle here"));
        panel.add(puzzleLabel);
        return panel;
    }

    // Right side of the window: the inventory list with a Use button under it.
    private JPanel buildInventoryArea() {
        inventoryModel = new DefaultListModel<Item>();
        inventoryList = new JList<Item>(inventoryModel);
        JButton useButton = new JButton("Use");
        useButton.addActionListener(event -> useSelectedItem());
        JPanel panel = listWithButton("Inventory", inventoryList, useButton);
        panel.setPreferredSize(new Dimension(220, 0));
        return panel;
    }

    // A titled box with a list on top and one button under it (used for "Items here" and "Inventory").
    private JPanel listWithButton(String title, JList<Item> list, JButton button) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(button, BorderLayout.SOUTH);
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
        refreshInventory();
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

    private void refreshInventory() {
        inventoryModel.clear();
        for (Item item : game.getInventory()) {
            inventoryModel.addElement(item);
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

    // Asks the Game to take whatever is selected in "Items here" (null if nothing is selected).
    private void takeSelectedItem() {
        String message = game.takeItem(selectedName(itemsHereList));
        showMessage(message);
        refresh();
    }

    // Asks the Game to use whatever is selected in the inventory, then checks for a win.
    private void useSelectedItem() {
        String message = game.useItem(selectedName(inventoryList));
        showMessage(message);
        refresh();
        if (game.hasEscaped()) {
            // BEYOND CSC110: JOptionPane shows a small pop-up box with an OK button.
            JOptionPane.showMessageDialog(this, message, "You escaped!", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // The name of the item selected in a list, or null if nothing is selected.
    private String selectedName(JList<Item> list) {
        Item item = list.getSelectedValue();
        if (item == null) {
            return null;
        }
        return item.getName();
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
    }
}
