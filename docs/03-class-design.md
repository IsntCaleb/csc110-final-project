# Class Design (Data Design)
<!-- Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`Game` is the one manager class. It owns every `ArrayList` (rooms, puzzles, inventory, clues, visited rooms,
found items), knows the current room, and enforces every rule. Each action method returns a `String` message
the window shows (D11). `Room`, `Item`, `Puzzle` are small model classes that hold data. `SaveFile` writes only
the things that change to `data/save.txt`; loading builds a fresh `Game` and applies them (D9). `Main` asks
New Game / Continue in a pop-up, then opens `GameWindow`, which only calls `Game` methods (D12).
Model classes never import Swing.

## Class diagram
```mermaid
classDiagram
    class Game {
        -ArrayList~Room~ rooms
        -ArrayList~Puzzle~ puzzles
        -ArrayList~Item~ inventory
        -ArrayList~String~ clues
        -ArrayList~String~ visitedRoomNames
        -ArrayList~String~ foundItemNames
        -Room currentRoom
        -boolean officeUnlocked
        -boolean escaped
        +move(String roomName) String
        +takeItem(String itemName) String
        +useItem(String itemName) String
        +answerPuzzle(String puzzleName, String answer) String
        +getVisiblePuzzleHere() Puzzle
        +searchInventory(String text) ArrayList~Item~
        +getPuzzles(String filter) ArrayList~Puzzle~
        +getProgressSummary() String
    }
    class Room {
        -String name
        -String description
        -ArrayList~String~ exitNames
        -ArrayList~Item~ items
        +hasExit(String roomName) boolean
        +removeItem(String itemName) Item
    }
    class Item {
        -String name
        -String description
    }
    class Puzzle {
        -String name
        -String roomName
        -String question
        -String answer
        -boolean solved
        +isCorrect(String guess) boolean
        +markSolved()
    }
    class SaveFile {
        +save(Game game, String path)$ boolean
        +load(String path)$ Game
    }
    class ActionLog {
        -ArrayList~String~ messages
        +addMessage(String message)
        +clear()
    }
    class GameWindow
    class Main

    Game "1" --> "5" Room : rooms
    Game "1" --> "3" Puzzle : puzzles
    Game "1" --> "*" Item : inventory
    Room "1" --> "*" Item : items on floor
    SaveFile ..> Game : reads / writes
    Main ..> GameWindow : opens
    GameWindow ..> Game : calls
    GameWindow --> ActionLog : shows
```

## Classes

### `Room` (model)
**Responsibility:** One place in the shop: its name, description, the names of neighboring rooms, and the items lying there.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Unique, used as its ID ("Storage Room") |
| `description` | `String` | Text shown when you're in the room |
| `exitNames` | `ArrayList<String>` | Names of the rooms you can walk to from here |
| `items` | `ArrayList<Item>` | Items lying here that can be taken (only Beans and Keycard at the start) |

| Method | Purpose |
|---|---|
| `Room(String name, String description)` constructor | Starts with empty lists |
| `getName()`, `getDescription()`, `getExitNames()`, `getItems()` | Getters |
| `addExit(String roomName)` | Add a neighbor (used during world setup) |
| `hasExit(String roomName)` → `boolean` | Is there a doorway to that room? |
| `addItem(Item item)` | Put an item here |
| `removeItem(String itemName)` → `Item` | Take it out of the room and return it, or `null` if it's not here (ignores case) |

**CSC110 concepts shown:** private fields, constructor, two `ArrayList`s, loop-and-compare search, returning `null` for "not found".

### `Item` (model)
**Responsibility:** Something the player can carry. Plain data; the rules for using it live in `Game.useItem`.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Unique, used as its ID ("Coffee Beans") |
| `description` | `String` | Shown when the item is selected |

| Method | Purpose |
|---|---|
| `Item(String name, String description)` constructor | |
| `getName()`, `getDescription()` | Getters |
| `toString()` | Returns the name (so Swing lists show it nicely) |

**CSC110 concepts shown:** simple class, constructor, `toString`.

### `Puzzle` (model)
**Responsibility:** One puzzle (Cash Register, Safe, Color Panel). Knows its answer and whether it's solved.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | Unique, used as its ID |
| `roomName` | `String` | Which room it's in |
| `question` | `String` | Text shown to the player |
| `answer` | `String` | The correct answer |
| `solved` | `boolean` | Starts `false` |

| Method | Purpose |
|---|---|
| `Puzzle(String name, String roomName, String question, String answer)` constructor | |
| getters for every field, `isSolved()` | |
| `isCorrect(String guess)` → `boolean` | `true` if the trimmed guess equals the answer, ignoring case (D8) |
| `markSolved()` | Sets `solved` to `true` |

**CSC110 concepts shown:** `String` methods (`trim`, `equalsIgnoreCase`), `boolean` return, state change.

### `Game` (manager)
**Responsibility:** The whole game state and every rule. Builds the world, handles move/take/use/answer, gives each reward only once, tracks clues and progress, and decides when the player escapes.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `rooms` | `ArrayList<Room>` | All 5 rooms |
| `puzzles` | `ArrayList<Puzzle>` | All 3 puzzles |
| `inventory` | `ArrayList<Item>` | What the player carries |
| `clues` | `ArrayList<String>` | Discovered clues, each added once |
| `visitedRoomNames` | `ArrayList<String>` | Rooms entered at least once |
| `foundItemNames` | `ArrayList<String>` | Items ever obtained (stays even after Beans/Coffee are used up) (D10) |
| `currentRoom` | `Room` | Where the player is |
| `officeUnlocked` | `boolean` | Starts `false`; the Keycard sets it to `true` |
| `escaped` | `boolean` | `true` once the player wins |

Name constants (so spelling is in one place): rooms `CAFE_FLOOR`, `FRONT_COUNTER`, `KITCHEN`, `STORAGE`, `OFFICE`;
items `BEANS`, `COFFEE`, `KEYCARD`, `RECEIPT`, `BACK_DOOR_KEY`; puzzles `REGISTER`, `SAFE`, `COLOR_PANEL`;
filters `FILTER_ALL`, `FILTER_SOLVED`, `FILTER_UNSOLVED`.

| Method | Purpose |
|---|---|
| `Game()` constructor | New game: calls `setupWorld()`, starts in the Storage Room, marks it visited |
| `move(String roomName)` → `String` | Rejects it if the current room has no exit there, or if it's the Office and `officeUnlocked` is `false`. Otherwise moves, marks visited; entering the Office adds its 2 clues |
| `takeItem(String itemName)` → `String` | Room empty → "Nothing to take here." · nothing selected (`null`) → "Please select an item." · otherwise moves the item from the room to the inventory and records it as found |
| `useItem(String itemName)` → `String` | Inventory empty → "Nothing to use." · nothing selected (`null`) → "Please select an item." · then `if/else` on item + room: brew (Beans in Kitchen), drink (Coffee anywhere: "You drink the coffee. Written on the bottom of the cup: 1928"), unlock (Keycard in Storage; if already unlocked: "The office door is already unlocked."), escape (Back Door Key in Office). Otherwise "Nothing happens." |
| `answerPuzzle(String puzzleName, String answer)` → `String` | Puzzle not here (or Color Panel before the Safe) → "Nothing to solve here." · already solved → "Already solved." · blank → "Type an answer first." · wrong → "That's not right." (Color Panel: "Wrong. The panel buzzes.") · right → `markSolved()` + `giveReward` |
| `getVisiblePuzzleHere()` → `Puzzle` | The puzzle in the current room, or `null`. The Color Panel only counts once the Safe is solved |
| `searchInventory(String text)` → `ArrayList<Item>` | Items whose name contains the text, ignoring case |
| `getPuzzles(String filter)` → `ArrayList<Puzzle>` | All, solved, or unsolved puzzles (F13), counting only discovered ones: Register once the Front Counter is visited, Safe once the Office is visited, Color Panel once the Safe is solved (D13) |
| `getProgressSummary()` → `String` | "Rooms visited 3/5, Items found 2/5, Clues 1/4, Puzzles solved 1/3" |
| `addClue(String clue)` | Adds a clue only if it isn't already in the list |
| Getters: `getCurrentRoom()`, `getInventory()`, `getClues()`, `getVisitedRoomNames()`, `getFoundItemNames()`, `getAllPuzzles()`, `isOfficeUnlocked()`, `hasEscaped()` | Used by the UI and `SaveFile` |
| private `setupWorld()` | Creates the 5 rooms and their exits, puts the Beans in Storage and the Keycard in the Café Floor, creates the 3 puzzles |
| private `connect(Room first, Room second)` | Adds an exit both ways between two rooms (used by `setupWorld`) |
| private `createItem(String name)` → `Item` | Makes an item with its description from its name (used for rewards, brewing, and loading) |
| private `giveReward(Puzzle puzzle)` | Register → Receipt + "heart by egg" clue; Safe → nothing extra (Color Panel becomes visible); Color Panel → Back Door Key |
| private `tryEscape()` → `String` | Wins only if all 3 puzzles are solved, otherwise "The door won't budge yet." |
| private `addToInventory(Item item)` | Adds to the inventory and to `foundItemNames` (once) |
| private `unlockOffice()` → `String` | Sets `officeUnlocked`, or says it is already unlocked |
| private `isPuzzleHere(Puzzle puzzle)` → `boolean` | Puzzle is in this room; the Color Panel also needs the Safe solved |
| private `findRoom(String name)`, `findPuzzle(String name)`, `findInventoryItem(String name)` | Loop-and-compare lookups, or `null` |
| Load helpers: `restoreCurrentRoom(name)`, `restoreVisited(name)`, `restoreFound(name)` (also removes it from whatever room it was lying in), `restoreInventoryItem(name)`, `restoreSolved(puzzleName)`, `restoreOfficeUnlocked()` | One small method per save-file line type; `SaveFile` calls them (`CLUE` lines just use `addClue`) |

**CSC110 concepts shown:** the manager that owns several `ArrayList`s, for-each loops for search and counting, `String` constants, private helper methods, methods returning `String` / objects / lists, `if/else` rule logic.

### `SaveFile` (file store)
**Responsibility:** Writes the parts of a `Game` that change to a text file, and builds a `Game` back from that file.

| Fields | Type | Meaning |
|---|---|---|
| `DEFAULT_PATH` (constant) | `String` | `"data/save.txt"` (tests use their own path) |

| Method | Purpose |
|---|---|
| `static save(Game game, String path)` → `boolean` | Writes one line per saved fact (format below). `false` if writing failed |
| `static load(String path)` → `Game` | `new Game()`, then applies each line. Returns `null` if the file is missing, so the UI can show "No saved game found. Started a new game." Unknown lines are skipped |
| private `applyLine(Game game, String line)` | Splits on `\|` and calls the matching `Game` load helper based on the first field |

**CSC110 concepts shown:** `static` methods, loops over lines, `String.split`, `if/else` on a record type. Beyond CSC110 (marked in code): file reading/writing, `try/catch`.

### `ActionLog` (model)
**Responsibility:** Remembers the last 5 messages the game showed, newest first (F14, D14). Not saved.

| Fields | Type | Meaning |
|---|---|---|
| `MAX_MESSAGES` (constant) | `int` | 5 |
| `messages` | `ArrayList<String>` | Newest at index 0 |

| Method | Purpose |
|---|---|
| `ActionLog()` constructor | Starts empty |
| `addMessage(String message)` | Adds at the front; if there are now more than 5, removes the last (oldest) one |
| `clear()` | Empties the log (Play again) |
| `getMessages()` → `ArrayList<String>` | Getter |

**CSC110 concepts shown:** `ArrayList` `add(index, value)` and `remove(index)`, `int` constant, `if` to cap the size.

### UI classes (Swing: `// BEYOND CSC110`)
| Class | Responsibility |
|---|---|
| `Main` | Entry point. Pop-up asks New Game or Continue. Continue calls `SaveFile.load`; on `null` shows "No saved game found. Started a new game." and starts a new game. Then opens `GameWindow` and, after Continue, calls `GameWindow.startLog` so the log shows only the load result. |
| `GameWindow` | Main play screen: room name and description, one button per exit, items-here list + Take, inventory list + Use + search box, puzzle area (text box + Submit, or 4 color buttons for the Color Panel), clues list, progress summary, message area showing the last 5 messages from `ActionLog` (newest on top, marked `>`), Save button. After each action it shows the returned message and refreshes everything. When `hasEscaped()` turns true, it shows a "You escaped!" end screen with `getProgressSummary()` and Play again (fresh `Game` in the same window) / Quit (closes the app) buttons. |

## Where the rules live
| Rule | Class.method |
|---|---|
| You can only move to a room the current room has an exit to | `Game.move` (uses `Room.hasExit`) |
| The Office blocks you until it's unlocked | `Game.move` (checks `officeUnlocked`) |
| The Keycard unlocks the Office only in the Storage Room, for good | `Game.useItem` |
| Taking moves an item from the room to the inventory, only once | `Game.takeItem` (uses `Room.removeItem`) |
| Items only work in the right place, otherwise "Nothing happens." | `Game.useItem` |
| Beans and Coffee are used up; Keycard, Receipt, Back Door Key stay | `Game.useItem` |
| Answers are trimmed and ignore case | `Puzzle.isCorrect` |
| Blank answers are rejected; a solved puzzle says "Already solved." and gives no second reward | `Game.answerPuzzle` |
| Each puzzle's reward | `Game.giveReward` |
| The Color Panel only appears after the Safe is solved | `Game.getVisiblePuzzleHere` |
| Each clue is added only once | `Game.addClue` |
| Escape needs the Back Door Key, in the Office, with all 3 puzzles solved | `Game.useItem` → `Game.tryEscape` |
| Inventory search by name (contains, ignore case) | `Game.searchInventory` |
| Puzzle filter: all / solved / unsolved, only discovered puzzles (no spoilers) | `Game.getPuzzles` |
| Progress counts come from what was actually discovered | `Game.getProgressSummary` |
| A missing save file means "No saved game found. Started a new game." | `SaveFile.load` returns `null` → `Main` |

## Save file format
File: `data/save.txt`. One record per line, fields separated by `|`. The first field says what kind of record
it is. Only things that change are saved (D9); rooms, exits, descriptions, and puzzle answers come from
`Game.setupWorld()`. An item that was **found** is no longer lying in its room, so room contents don't need
saving. Names must never contain `|`.

| Record | Field | Meaning |
|---|---|---|
| `ROOM` | room name | Current room (exactly one line) |
| `VISITED` | room name | A room entered at least once |
| `FOUND` | item name | An item ever obtained |
| `INV` | item name | An item in the inventory now |
| `CLUE` | clue text | A discovered clue |
| `SOLVED` | puzzle name | A solved puzzle |
| `UNLOCKED` | `Office` | Present only if the Office has been unlocked |

Example (Register solved, Keycard taken but not used yet):
```
ROOM|Café Floor
VISITED|Storage Room
VISITED|Kitchen
VISITED|Front Counter
VISITED|Café Floor
FOUND|Coffee Beans
FOUND|Cup of Coffee
FOUND|Receipt
FOUND|Manager's Keycard
INV|Receipt
INV|Manager's Keycard
CLUE|1928
CLUE|heart by egg
SOLVED|Cash Register
```
