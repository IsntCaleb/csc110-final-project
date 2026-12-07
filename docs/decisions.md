# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: One save slot
**Decided:** A single save file, `data/save.txt`. The game window has a Save button, and the start screen has New Game and Continue.
**Why:** Save/load is my biggest worry, and one slot is the smallest version that still meets the requirement. The sample file for the instructor is just a save made partway through the game.
**Other options:** Several named save slots (more UI and file handling), autosave after every action (harder to test and explain).

## D2: Inventory search is a Must, puzzle filter is a Should
**Decided:** Searching the inventory by name is required. Filtering puzzles by solved/unsolved is added only if there's time.
**Why:** The requirement only asks for one of the two. Search is a simple loop over an `ArrayList`.
**Other options:** Only the filter, or both as Musts.

## D3: The map is a line, starting in the Storage Room
**Decided:** Café Floor ↔ Front Counter ↔ Kitchen ↔ Storage Room ↔ Manager's Office. All doors work both ways. The player starts in the Storage Room. Only the Office is locked (needs the Manager's Keycard). The Back Door is an exit inside the Office, not a sixth room.
**Why:** You start right next to the locked Office, but the Keycard is at the far end (Café Floor), so you have to explore the whole shop. Making the exit not a room keeps the code simpler.
**Other options:** A branching map, or the Back Door as its own room.

## D4: The puzzle chain
**Decided:** Beans (Storage) → use on Espresso Machine (Kitchen) → Cup of Coffee → drink it → clue "1928" → Cash Register puzzle (Front Counter, answer 1928) → Receipt with a heart by "egg" → Keycard (Café Floor) opens Office → Safe puzzle (answer 577: E=5, G=7, G=7) → Color Panel puzzle (Red/Green/Blue/Yellow, answer Yellow, because the board says "I hate RGB") → Back Door Key → use it in the Office to escape.
**Why:** Each requirement maps to one clear moment: the Keycard unlocks access, the Register depends on the coffee code, and the ending needs all 3 puzzles. The espresso machine is an item use, not a puzzle, so there are exactly 3 puzzles.

## D5: Some items get used up
**Decided:** The Beans disappear when brewed and the Coffee disappears when drunk. The Keycard, Receipt, and Back Door Key stay in the inventory.
**Why:** This is realistic, and it's a clear "change to the world" that save/load has to remember.

## D6: Hint for the safe, plus a README walkthrough
**Decided:** The safe has a worn "A=1" sticker, and the README has a full walkthrough.
**Why:** "egg" → 577 is a big leap. The hint keeps it fair, and the walkthrough guarantees the instructor can reach the ending while grading.

## D7: No penalty for a wrong color
**Decided:** A wrong color shows "Wrong. The panel buzzes." and nothing else changes.
**Why:** Re-locking the safe would add another state to code, save, and test, for little extra fun.

## D8: How puzzle answers are checked
**Decided:** Answers are trimmed and compared ignoring upper/lower case. A blank answer is rejected with "Type an answer first."
**Why:** "yellow", " Yellow " and "YELLOW" should all count. Being picky about typing isn't part of the puzzle.

## D9: The save file stores only what changes
**Decided:** New Game builds the world (rooms, exits, descriptions, puzzles) from code. The save file stores only what changes: current room, visited rooms, found items, inventory, clues, solved puzzles, and whether the Office is unlocked. Loading builds a fresh world and applies those lines. Room contents aren't saved: an item that was found is no longer lying in its room.
**Why:** It's a much smaller file and less can go wrong, and save/load is my biggest worry. Room descriptions can't get out of sync with the code.
**Other options:** Writing out every room, exit, and description in full.

## D10: No Player class; Game holds the player's state
**Decided:** The current room, inventory, clues, visited rooms, and found items are fields of `Game`. `Game` also keeps a `foundItemNames` list so "items found x/5" stays correct after the Beans and Coffee are used up.
**Why:** One manager class owns all the `ArrayList`s, which keeps the rules in one place and means one fewer class to explain.
**Other options:** A separate `Player` class, or working out found items from what's missing in the rooms.

## D11: Game methods return the feedback message
**Decided:** Every action method in `Game` (`move`, `takeItem`, `useItem`, `answerPuzzle`) returns a `String` message, and the window just shows it.
**Why:** The feedback wording is part of the rules, so it belongs in the model where tests can check it. The window stays simple.
**Other options:** Returning `true`/`false` and having the window write the messages.

## D12: Simplified design (fewer classes)
**Decided:** No `Exit` class: each `Room` keeps a list of neighboring room names, and `Game` has one `officeUnlocked` boolean. `Puzzle` only checks if a guess is correct; `Game.answerPuzzle` handles blank and already-solved answers. No separate start or end windows: New Game / Continue and "You escaped!" are pop-up dialogs.
**Why:** The first draft had 10 classes and felt like too much to explain. Only one door ever locks, so a class for doors was overkill. Now it's 7 classes: `Room`, `Item`, `Puzzle`, `Game`, `SaveFile`, `Main`, `GameWindow`.
**Other options:** The first draft (`Exit` objects pointing to rooms, puzzle result codes, `StartWindow` and `EndWindow`).

## D13: No spoilers in the puzzle list; clearer "no save" message
**Decided:** The puzzle list only shows puzzles the player has discovered: the Cash Register after visiting the Front Counter, the Safe after entering the Office, the Color Panel after solving the Safe. `Game.getPuzzles` works this out from visited rooms and solved puzzles, so nothing new is saved. Continue with no save file now says "No saved game found. Started a new game."
**Why:** Found while clicking through the prototype: the list showed the Color Panel from the start, which spoils the puzzle chain. "No saved game found." alone didn't tell the player what happened next.
**Other options:** Hide only the Color Panel; show undiscovered puzzles as "???".

## D14: Action log is its own small class, not saved, no red
**Decided:** A new model class `ActionLog` keeps the last 5 messages, newest first (F14). `GameWindow.showMessage` adds each message to it and shows them in a 5-line box, with the newest marked `>`. The log is not saved; Play again clears it. Error messages are not colored red.
**Why:** "Keep only the last 5" is a rule, so it goes in a class without Swing where tests can check it. It isn't part of `Game` because some messages ("Game saved.", search results) come from the window, not the game. Saving the log and red errors add extra beyond-CSC110 code for little benefit.
**Other options:** Keep the list inside `GameWindow` (untestable); store it in `Game` and save it; color errors red as in the prototype.

## D15: Drop F13 Puzzle filter
**Decided:** F13 (puzzle list with All / Solved / Unsolved filter) will not be built. `Game.getPuzzles` was never written and is removed from the class design. D13's no-spoiler rule for the puzzle list no longer applies, since there is no list.
**Why:** I don't want to clutter the UI, and the puzzle in the current room is already shown in the "Puzzle here" box. The requirement is "inventory search **or** puzzle filter", and F9 Inventory search already covers it.
**Other options:** Build the filter as planned; show a puzzle list without a filter.
