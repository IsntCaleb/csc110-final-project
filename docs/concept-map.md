# Concept Map
Each CSC110 concept, linked to the best example of it in my code. My top 3 are marked ⭐.

## CSC110 concepts in my code
| Concept | Where (File:line → method) | How it's used here |
|---|---|---|
| ⭐ Classes & objects | `Game.java:260` → `setupWorld()` | The game world is built from objects: 5 `new Room(...)`, 5 `Item`s and 3 `Puzzle`s, each holding its own data. |
| Constructors + `this` | `Puzzle.java:10` → `Puzzle(...)` | Sets the name, room, question and answer from parameters (`this.name = name`) and starts every puzzle as `solved = false`. |
| Encapsulation (`private` + getters/setters) | `Puzzle.java:8` (`private boolean solved`) → `isSolved()`, `markSolved()` | Nothing outside `Puzzle` can set `solved` directly. `Game` reads it with `isSolved()` and changes it only with `markSolved()`, so a puzzle can't be "unsolved" by mistake. |
| Objects holding other objects | `Room.java:9` → `private ArrayList<Item> items`; `Game.java:35` → `private Room currentRoom` | A `Room` holds its `Item` objects; `Game` holds all the rooms and puzzles plus the player's inventory, and remembers which `Room` the player is in. `GameWindow.java:25` holds the `Game`. |
| Methods with parameters & return values | `Game.java:114` → `answerPuzzle(String puzzleName, String answer)` | Takes the puzzle and the player's guess, and returns the message to show ("That's not right.", "Already solved.", …). |
| ⭐ `if / else` validation, boolean logic | `Game.java:114–132` → `answerPuzzle()` | Checks in order: is a puzzle here? already solved? blank answer (`answer == null \|\| answer.trim().isEmpty()`)? wrong? Only then gives the reward. |
| `if / else if / else` chain | `Game.java:97–110` → `useItem()` | Each item works only in its own room (`&&`); otherwise "Nothing happens." |
| for-each loop + counter | `Game.java:202` → `getProgressSummary()` | Loops over the puzzles and counts the solved ones with `solvedCount++`. |
| Indexed `for` loop | `Room.java:54` → `removeItem()` | Walks the room's items by index and removes the one whose name matches. |
| `while` loop | `SaveFile.java:38` → `load()` | Reads the save file one line at a time while there are lines left. |
| ⭐ `ArrayList` (`add`, `get`, `remove`, `size`, `contains`) | `Game.java:309` → `addToInventory()`; `ActionLog.java:15` → `addMessage()` | Inventory uses `add`; `contains` stops duplicates in found items; the action log uses `add(0, …)`, `size()` and `remove()` to keep only the newest 5 messages. |
| Searching / filtering into a new list | `Game.java:214` → `searchInventory()` | Builds a new `matches` list of items whose name contains the search text. |
| Arrays (1D) | `SaveFile.java:75` → `applyLine()` | `line.split("\\|")` turns one save-file line into a `String[]` of fields. |
| `String` methods | `Puzzle.java:40` → `isCorrect()`; `Game.java:215` | `trim()` + `equalsIgnoreCase()` so " yellow " counts as "Yellow"; `toLowerCase()` + `contains()` for search. |
| String concatenation / calculations | `Game.java:207` → `getProgressSummary()` | Builds "Rooms visited 3/5, Items found …" from list sizes and the solved counter. |
| Constants (`String` statuses) | `Game.java:7–27` | Room, item and puzzle names are constants (`OFFICE`, `BEANS`, …) so a typo can't break a rule. |
| Testing with JUnit | `test/GameTest.java` → `registerRejectsBlankAndWrongThenRewardsOnlyOnce()` | 18 tests check the model rules (locked door, reward once, search, save→load round trip). |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
**Swing GUI** (`GameWindow.java`, which `extends JFrame`) · **file saving/loading** with `PrintWriter` and a file `Scanner` (`SaveFile.java`) · **`try/catch`** so a missing save file doesn't crash (`SaveFile.java:12, 35`) · **lambdas** for button clicks (`GameWindow.java:243`) · `static` methods (`SaveFile.save/load`) · `SwingUtilities.invokeLater` (`Main.java`).

## My top 3 ⭐ and why they matter (in my words)
1. **Classes and objects** were very important for reasonable communication between objects, and for consistency in
   how objects work and interact.
2. **`if / else`** also mattered a lot, since the core of the app is puzzles: answers are checked with if/else, whether
   a puzzle is already solved is decided with if/else, and prizes are given out with if/else.
3. **`ArrayList`s** were one of the most important things in this project, since they hold all the puzzles, the rooms,
   what is in the player's inventory, and the player's progress.
