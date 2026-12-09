# Slides Content: Abandoned Grounds
Build the deck in Google Slides / PowerPoint / Canva and export it to `docs/slides.pdf` (also upload to Canvas).
Short bullets on the slide; say the rest out loud. Slides + demo ≈ 5 minutes.

---

## 1. The app and who it's for
- **Abandoned Grounds**: an escape-room game in Java Swing
- For anyone who likes puzzles
- The problem: you fell asleep in an abandoned coffee shop. Explore, collect items, and solve 3 puzzles to get out
- Caleb W. · CSC110 Final Project

**Image:** the title, plus a cropped piece of `docs/images/screenshot.png`.

---

## 2. Features
- 5 rooms in a line; the Manager's Office is locked until you find the Keycard
- Take and use items: beans → espresso machine → coffee → hidden code
- 3 puzzles: Cash Register, Safe, Color Panel. Each reward is given only once
- Clues list and a progress summary (rooms, items, clues, puzzles) based on what you actually found
- Inventory search, item descriptions, and a log of the last 5 messages
- Save, close, and Continue later; bad input is rejected with a clear message

**Image:** `docs/images/screenshot.png` (full window). **→ Switch to the live demo (≈3 min, see `docs/demo-script.md`).**

---

## 3. How I built it (1): my design, not Claude's
**My own map and puzzles**
- **Claude suggested:** its own map and puzzle chain
- **I changed:** I came in with my design already written: rooms in a line starting in Storage, and my own puzzles
- **So now:** a more straightforward layout, and the puzzles are ones I thought up before opening Claude:
  beans → coffee → **1928** → receipt "egg" → **577** (A=1) → "I hate RGB" → **Yellow**

**10 classes → 7**
- **Claude suggested:** a first class design with 10 classes, including an `Exit` class and separate start/end windows
- **I changed:** cut the redundant ones, like the windows. The `Exit` class had to go because it made the code more confusing than I could understand or explain
- **So now:** 7 classes (D12), and each `Room` just keeps a list of neighbor names plus one `officeUnlocked` boolean

**Image:** the map as a line: Café Floor ↔ Front Counter ↔ Kitchen ↔ Storage Room ↔ Manager's Office.

---

## 4. How I built it (2): testing the real app
**Missing descriptions → layout bug**
- **I noticed:** after changing the item descriptions, the app didn't show them anywhere, so I had Claude add a description box
- **Then I caught:** the inventory list got squashed. You couldn't select the coffee beans to use them, so the game was softlocked (stuck)
- **I chose:** a taller window so items show and can be used, and Clues moved into the Progress box, since found clues are part of the game's progression
- **Lesson:** I ran the app myself after every change, because Claude can't see the window

**Image:** the final window (`screenshot.png`) with the inventory description area and the Progress box circled.

---

## 5. Connecting it to class: the Game class as a game master
*(Your words, grammar fixed only.)*
- **What:** the `Game` class connects to classes and objects. It creates objects from all the other classes, stores them in `ArrayList`s, and calls their methods
- **How it works:** it sets the rules for each object and handles how the player's input interacts with them. For example, `Game` creates each puzzle with its answer when it sets up the world. Then in its own `answerPuzzle` method it checks the player's input against the answer saved in the `Puzzle` object with `puzzle.isCorrect`. It also checks whether a puzzle is already solved and marks it solved
- **Why it matters:** with one class controlling the others like a game master, the program is as simple as a file keeper sorting through and pulling out files, and everything works much more consistently than it would without it

**Snippet 1:** setup, `Game.java:280` ([link](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Game.java#L280)):
```java
        puzzles.add(new Puzzle(REGISTER, FRONT_COUNTER, "The register asks for a 4-digit code.", "1928"));
```
**Snippet 2:** checking an answer, `Game.java:125–132` ([link](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Game.java#L125-L132)). Highlight the `isCorrect` and `markSolved` lines:
```java
        if (!puzzle.isCorrect(answer)) {
            if (puzzle.getName().equals(COLOR_PANEL)) {
                return "Wrong. The panel buzzes.";
            }
            return "That's not right.";
        }
        puzzle.markSolved();
        return giveReward(puzzle);
```

---

## 6. What I learned
*(Your words.)*
- **Programming:** a game-master-style class can make programming a game much simpler, and it makes it much easier to know where to change individual things
- **Working with AI:** steering Claude isn't as quick as I thought it would be. I learned that on day one, when I worked for 5 hours

---

## 7. Questions?
- Big "Questions?" title, the app name, and the repo link: https://github.com/IsntCaleb/csc110-final-project

---

## Appendix A1: My classes
| Class | One line | File |
|---|---|---|
| `Main` | Entry point: asks New Game or Continue, then opens the play window | [Main.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Main.java) |
| `Game` | The manager ("game master"): owns all the lists, knows where the player is, enforces every rule, returns a message for each action | [Game.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Game.java) |
| `Room` | One place in the shop: name, description, neighbor room names, items on the floor | [Room.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Room.java) |
| `Item` | Something the player can carry (name + description); plain data | [Item.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Item.java) |
| `Puzzle` | One puzzle: question, answer, solved or not; checks a guess with `isCorrect` | [Puzzle.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/Puzzle.java) |
| `ActionLog` | Keeps the last 5 messages, newest first | [ActionLog.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/ActionLog.java) |
| `SaveFile` | Writes what changed to `data/save.txt` and builds a `Game` back from it | [SaveFile.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/SaveFile.java) |
| `GameWindow` | The Swing play screen: shows the game and passes clicks to `Game` methods | [GameWindow.java](https://github.com/IsntCaleb/csc110-final-project/blob/main/src/GameWindow.java) |

*(8 classes: the 7 from D12 plus `ActionLog`, added for F14.)*

---

## Appendix A2: My data
**Key fields (all `private`)**
| Class | Field | Type | Why this type |
|---|---|---|---|
| `Game` | `rooms`, `puzzles` | `ArrayList<Room>`, `ArrayList<Puzzle>` | Game owns every object |
| `Game` | `inventory` | `ArrayList<Item>` | Grows and shrinks as you take and use items |
| `Game` | `clues`, `visitedRoomNames`, `foundItemNames` | `ArrayList<String>` | Each name is added once and used for the progress counts |
| `Game` | `currentRoom` | `Room` | The actual object the player is in |
| `Game` | `officeUnlocked`, `escaped` | `boolean` | Only ever yes or no |
| `Room` | `exitNames` / `items` | `ArrayList<String>` / `ArrayList<Item>` | Neighbor names; items lying on the floor |
| `Puzzle` | `answer` / `solved` | `String` / `boolean` | Compared with `trim` + `equalsIgnoreCase`; starts `false` |

**Saved vs. calculated**
- **Saved** (only what changes, D9): current room, visited rooms, found items, inventory, clues, solved puzzles, office unlocked
- **Built from code every time:** rooms, exits, descriptions, puzzle questions and answers (`Game.setupWorld()`)
- **Calculated, never saved:** the progress summary (from list sizes) and which puzzle is visible here
- **Not saved:** the action log

**Real lines from `data/save.txt`** (one record per line, fields split by `|`):
```
ROOM|Café Floor
FOUND|Manager's Keycard
INV|Receipt
CLUE|1928
SOLVED|Cash Register
```
