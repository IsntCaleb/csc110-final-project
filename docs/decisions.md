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
