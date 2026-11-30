# UI Prototype

**Open the prototype:** `docs/prototype/index.html` (double-click it, or `start docs\prototype\index.html` on Windows).
It is a throwaway HTML draft for finding problems before writing Swing. The real UI is `Main` + `GameWindow`.

## Screens
| Screen | What's on it | Requirements |
|---|---|---|
| Start pop-up (`Main`) | New Game / Continue. Continue loads `data/save.txt`; if it's missing: "No saved game found. Started a new game." | F12 Save / Continue / New Game |
| Game window: room area (top) | Room name, description, one button per exit (Office shows 🔒 while locked) | F2 Room view, F3 Move |
| Game window: items (left) | Items here + Take; inventory + Use + search box ("No items match.") + selected item's description | F4 Take, F5 Use, F9 Inventory search |
| Game window: puzzles (middle) | The puzzle in this room (text box + Submit, or 4 color buttons for the Color Panel); puzzle list with All / Solved / Unsolved filter, discovered puzzles only | F6 Puzzles, F13 Puzzle filter |
| Game window: clues and progress (right) | Discovered clues; "Rooms visited x/5, Items found x/5, Clues x/4, Puzzles solved x/3" | F7 Clues, F10 Progress summary |
| Game window: bottom | Last 5 messages, newest first, errors in red; Save button | F8 Feedback, F14 Action log, F12 Save |
| "You escaped!" pop-up | Escape text, final progress summary, Play again | F11 Escape ending |

## Navigation flow
- Start pop-up → [New Game] → Game window (Storage Room)
- Start pop-up → [Continue] → Game window (saved room), or a new game with "No saved game found. Started a new game."
- Game window → [Go to …] → same window, new room · [Take] / [Use] / [Submit] / color button / [Save] → same window, message added, **everything refreshes**
- Game window → [Use Back Door Key in the Office, all 3 puzzles solved] → "You escaped!" pop-up → [Play again] → Start pop-up

## Errors and messages
Everything (errors and successes) goes in the **message area at the bottom**. Errors are red. No error pop-ups.

| When | Message |
|---|---|
| Office exit while locked | The office door is locked. It needs a keycard. |
| Item used in the wrong place | Nothing happens. |
| Keycard used again in the Storage Room | The office door is already unlocked. |
| Take/Use with nothing selected | Select an item to take first. / Select an item to use first. |
| Blank puzzle answer | Type an answer first. |
| Wrong Register or Safe answer | That's not right. |
| Wrong Color Panel button | Wrong. The panel buzzes. |
| Puzzle already solved | Already solved. |
| Back Door Key before all 3 puzzles are solved | The door won't budge yet. |
| Inventory search finds nothing | No items match. (shown in the inventory list) |
| Continue with no save file | No saved game found. Started a new game. |

## Screenshots
![Main window](images/prototype-main.png)

![Escape screen](images/prototype-escape.png)

## What I found clicking through
- Initially I had found a bug where the items would not update as they were used or taken. This led to an issue where multiple of an item could be taken when only one existed and you never knew what was going on at a moment. Once this was fixed, all puzzles and rooms worked exactly how I expected with descriptions for each room.
- I noticed that "heart by egg" was interpreted differently by Claude than how I intended, but I decided that it was really funny misinterpreted, so I never corrected it.
- Continue with no save file said "Saved game loaded" (the prototype pretended a save existed). I wanted it to say a new game was created, so the message is now "No saved game found. Started a new game." (D13)
- The puzzle list showed the Color Panel from the start, which is a spoiler. Now the list only shows puzzles I've discovered (D13).

**What changed in the plan/design:** new "no save" message (plan rule + checklist #18, `SaveFile`/`Main` in the class design);
`Game.getPuzzles` only returns discovered puzzles (F13). Lesson for the Swing version: every button must call `refresh()` after the action, or the screen shows old data.
