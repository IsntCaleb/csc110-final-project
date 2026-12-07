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
import javax.swing.JTextField;

// The main play screen. It shows the current room, its exits, items, and puzzle,
// your inventory, discovered clues, progress, and the last 5 messages. Every button just calls a Game method and then redraws the screen.
// BEYOND CSC110: "extends JFrame" means GameWindow IS a window and gets all of JFrame's abilities (inheritance).
public class GameWindow extends JFrame {
    private static final String START_MESSAGE = "You wake up on the cold floor of the storage room...";

    private Game game;

    private JLabel roomNameLabel;
    private JTextArea descriptionArea;
    private JPanel exitsPanel;
    private DefaultListModel<Item> itemsHereModel;
    private JList<Item> itemsHereList;
    private DefaultListModel<Item> inventoryModel;
    private JList<Item> inventoryList;
    private JTextArea itemDescriptionArea;
    private JTextArea puzzleQuestionArea;
    private JPanel puzzleControlsPanel;
    private JTextField answerField;
    private JTextField searchField;
    private DefaultListModel<String> cluesModel;
    private JTextArea progressArea;
    private JTextArea messageArea;
    private ActionLog actionLog;

    public GameWindow(Game game) {
        super("Abandoned Grounds");
        this.game = game;
        actionLog = new ActionLog();
        add(buildRoomArea(), BorderLayout.NORTH);
        add(buildMiddleArea(), BorderLayout.CENTER);
        add(buildSideArea(), BorderLayout.EAST);
        add(buildMessageArea(), BorderLayout.SOUTH);
        showMessage(START_MESSAGE);
        refresh();
        setSize(850, 720);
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

        panel.add(buildPuzzleArea());
        return panel;
    }

    // The "Puzzle here" box: the question on top, answer controls underneath (filled in by refreshPuzzle).
    private JPanel buildPuzzleArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Puzzle here"));
        puzzleQuestionArea = new JTextArea(2, 40);
        puzzleQuestionArea.setEditable(false);
        puzzleQuestionArea.setLineWrap(true);
        puzzleQuestionArea.setWrapStyleWord(true);
        puzzleQuestionArea.setOpaque(false);
        puzzleControlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(puzzleQuestionArea, BorderLayout.CENTER);
        panel.add(puzzleControlsPanel, BorderLayout.SOUTH);
        return panel;
    }

    // Right side of the window: the inventory fills the top, the progress and clues box sits at the bottom.
    private JPanel buildSideArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.add(buildInventoryArea(), BorderLayout.CENTER);
        panel.add(buildProgressArea(), BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(220, 0));
        return panel;
    }

    // The "Inventory" box: search row on top, the list in the middle,
    // and the selected item's description above the Use button at the bottom.
    private JPanel buildInventoryArea() {
        inventoryModel = new DefaultListModel<Item>();
        inventoryList = new JList<Item>(inventoryModel);
        // BEYOND CSC110: this lambda runs every time the selected inventory item changes.
        inventoryList.addListSelectionListener(event -> showSelectedDescription());
        JButton useButton = new JButton("Use");
        useButton.addActionListener(event -> useSelectedItem());

        itemDescriptionArea = new JTextArea(2, 15);
        itemDescriptionArea.setEditable(false);
        itemDescriptionArea.setLineWrap(true);
        itemDescriptionArea.setWrapStyleWord(true);
        itemDescriptionArea.setOpaque(false);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(itemDescriptionArea, BorderLayout.CENTER);
        bottom.add(useButton, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Inventory"));
        panel.add(buildSearchRow(), BorderLayout.NORTH);
        panel.add(new JScrollPane(inventoryList), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    // Shows the description of the selected inventory item, or nothing if no item is selected.
    private void showSelectedDescription() {
        Item item = inventoryList.getSelectedValue();
        if (item == null) {
            itemDescriptionArea.setText("");
        } else {
            itemDescriptionArea.setText(item.getDescription());
        }
    }

    // A text box and Search button that sit above the inventory list.
    private JPanel buildSearchRow() {
        searchField = new JTextField(8);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(event -> searchInventory());
        JPanel row = new JPanel(new BorderLayout(4, 0));
        row.add(searchField, BorderLayout.CENTER);
        row.add(searchButton, BorderLayout.EAST);
        return row;
    }

    // The "Progress" box: one line per count (rooms, items, clues, puzzles) on top,
    // then the list of clues found so far. Both are filled in by refresh.
    private JPanel buildProgressArea() {
        progressArea = new JTextArea(4, 15);
        progressArea.setEditable(false);
        progressArea.setOpaque(false);

        cluesModel = new DefaultListModel<String>();
        JList<String> cluesList = new JList<String>(cluesModel);
        cluesList.setVisibleRowCount(4);
        JPanel cluesPanel = new JPanel(new BorderLayout());
        cluesPanel.add(new JLabel("Clues found:"), BorderLayout.NORTH);
        cluesPanel.add(new JScrollPane(cluesList), BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Progress"));
        panel.add(progressArea, BorderLayout.NORTH);
        panel.add(cluesPanel, BorderLayout.CENTER);
        return panel;
    }

    // A titled box with a list on top and one button under it (used for "Items here").
    private JPanel listWithButton(String title, JList<Item> list, JButton button) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        panel.add(button, BorderLayout.SOUTH);
        return panel;
    }

    // Bottom of the window: the last 5 messages, newest on top, and the Save button.
    private JPanel buildMessageArea() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messageArea = new JTextArea(ActionLog.MAX_MESSAGES, 40);
        messageArea.setEditable(false);
        messageArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        panel.add(messageArea, BorderLayout.CENTER);
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(event -> saveGame());
        panel.add(saveButton, BorderLayout.EAST);
        return panel;
    }

    // Writes the game to data/save.txt and says whether it worked.
    private void saveGame() {
        if (SaveFile.save(game, SaveFile.DEFAULT_PATH)) {
            showMessage("Game saved.");
        } else {
            showMessage("Could not save the game.");
        }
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
        refreshClues();
        progressArea.setText(onePerLine(game.getProgressSummary()));
    }

    // The summary puts ", " between counts; this swaps each one for a new line so it fits a narrow box.
    private String onePerLine(String summary) {
        return summary.replace(", ", "\n");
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

    // Shows the whole inventory and empties the search box (called after every action).
    private void refreshInventory() {
        searchField.setText("");
        showInventoryItems(game.getInventory());
    }

    private void showInventoryItems(ArrayList<Item> items) {
        inventoryModel.clear();
        for (Item item : items) {
            inventoryModel.addElement(item);
        }
    }

    // Shows only the inventory items matching the search box. A blank search shows everything.
    private void searchInventory() {
        ArrayList<Item> matches = game.searchInventory(searchField.getText());
        showInventoryItems(matches);
        if (matches.isEmpty()) {
            showMessage("No items match.");
        } else {
            showMessage("Found " + matches.size() + " matching item(s).");
        }
    }

    // Shows the puzzle here (if any) and the right controls: 4 color buttons for the
    // Color Panel, or a text box + Submit for the others.
    private void refreshPuzzle() {
        puzzleControlsPanel.removeAll();
        Puzzle puzzle = game.getVisiblePuzzleHere();
        if (puzzle == null) {
            puzzleQuestionArea.setText("Nothing to solve here.");
        } else {
            String text = puzzle.getName() + ": " + puzzle.getQuestion();
            if (puzzle.isSolved()) {
                text = puzzle.getName() + " (solved)";
            }
            puzzleQuestionArea.setText(text);
            if (puzzle.getName().equals(Game.COLOR_PANEL)) {
                addColorButtons(puzzle.getName());
            } else {
                addAnswerBox(puzzle.getName());
            }
        }
        // BEYOND CSC110: Swing must be told to re-layout and repaint after controls are swapped.
        puzzleControlsPanel.revalidate();
        puzzleControlsPanel.repaint();
    }

    // A text box and a Submit button that sends what was typed to the Game.
    private void addAnswerBox(String puzzleName) {
        answerField = new JTextField(12);
        JButton submitButton = new JButton("Submit");
        submitButton.addActionListener(event -> submitAnswer(puzzleName, answerField.getText()));
        puzzleControlsPanel.add(answerField);
        puzzleControlsPanel.add(submitButton);
    }

    // One button per color. Clicking a color sends that color's name as the answer.
    private void addColorButtons(String puzzleName) {
        String[] colors = {"Red", "Green", "Blue", "Yellow"};
        for (String color : colors) {
            JButton button = new JButton(color);
            button.addActionListener(event -> submitAnswer(puzzleName, color));
            puzzleControlsPanel.add(button);
        }
    }

    private void refreshClues() {
        cluesModel.clear();
        for (String clue : game.getClues()) {
            cluesModel.addElement(clue);
        }
    }

    private void moveTo(String roomName) {
        String message = game.move(roomName);
        showMessage(message);
        refresh();
    }

    // Sends an answer to the Game and shows what it says (wrong, solved, already solved...).
    private void submitAnswer(String puzzleName, String answer) {
        String message = game.answerPuzzle(puzzleName, answer);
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
            showEndScreen();
        }
    }

    // The end screen: a pop-up with the final progress summary and two buttons.
    // "Play again" starts a fresh Game in this same window; "Quit" (or closing the pop-up) closes the app.
    private void showEndScreen() {
        String text = "The back door creaks open and you step into the sunlight.\n\n"
                + onePerLine(game.getProgressSummary());
        String[] choices = {"Play again", "Quit"};
        // BEYOND CSC110: showOptionDialog shows a pop-up with our own buttons and returns the index of the one clicked.
        int choice = JOptionPane.showOptionDialog(this, text, "You escaped!", JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, choices, choices[0]);
        if (choice == 0) {
            game = new Game();
            startLog(START_MESSAGE);
            refresh();
        } else {
            // BEYOND CSC110: dispose() closes this window; it's the only window, so the app ends.
            dispose();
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

    // Empties the log and shows just this one message (a new game, Play again, or after Continue).
    // Public so Main can replace the start message with the result of Continue.
    public void startLog(String message) {
        actionLog.clear();
        showMessage(message);
    }

    // Adds a message to the log and redraws the message area: newest on top, marked with ">".
    private void showMessage(String message) {
        actionLog.addMessage(message);
        String text = "";
        for (String line : actionLog.getMessages()) {
            if (text.isEmpty()) {
                text = "> " + line;
            } else {
                text = text + "\n   " + line;
            }
        }
        messageArea.setText(text);
    }
}
