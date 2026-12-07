# Project Plan: Abandoned Grounds

Escape-room game (Project Idea #2). The player wakes up in the Storage Room of an abandoned coffee shop and
has to solve 3 puzzles to escape through the Back Door. Decisions are explained in `docs/decisions.md` (D1–D8).

## The world at a glance
```
[Café Floor] ─── [Front Counter] ─── [Kitchen] ─── [Storage Room] ──🔒── [Manager's Office] ── Back Door (exit)
 Keycard          Cash Register       Espresso      START, Beans          RGB board, Safe, Color Panel
```
🔒 = locked until the Manager's Keycard is used. All exits work both ways.

**Walkthrough (the chain):**
1. Storage Room: take **Coffee Beans**.
2. Kitchen: use the Beans on the Espresso Machine to get a **Cup of Coffee**. Drink it to get the clue *"1928"*.
3. Front Counter: **Cash Register** puzzle, answer `1928`. Reward: **Receipt** (clue: a heart drawn by "egg").
4. Café Floor: take the **Manager's Keycard**.
5. Storage Room: use the Keycard to unlock the Office.
6. Manager's Office: read the clues *"I hate RGB"* (board) and *"A=1"* (sticker on the safe).
   **Safe** puzzle, answer `577`. Reward: the Color Panel appears.
7. **Color Panel** puzzle (Red / Green / Blue / Yellow), answer `Yellow`. Reward: **Back Door Key**.
8. Use the Back Door Key in the Office to **escape**. The end screen shows the progress summary.

## Requirements → features
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| 5+ connected rooms, 3+ usable items, 3 puzzles | F1 World setup (5 rooms, 5 items, 3 puzzles) | Must |
| Show room description, available exits, discovered clues | F2 Room view, F7 Clues list | Must |
| Collect items, use items, move, enter puzzle answers | F3 Move, F4 Take item, F5 Use item, F6 Puzzles | Must |
| An item unlocks access | F5: Keycard unlocks the Office exit | Must |
| A puzzle depends on an earlier discovery | F6: Register needs the coffee code; Safe needs the receipt | Must |
| Clear feedback for invalid moves, unavailable items, incorrect actions | F8 Feedback messages (built into F3–F6) | Must |
| Solved puzzles can't give their reward again | F6: solved puzzle says "already solved", no reward | Must |
| Inventory search by name **or** puzzle filter by solved status | F9 Inventory search (Must); F13 Puzzle filter dropped (D15) | Must |
| Progress summary based on actual discoveries | F10 Progress summary | Must |
| Reachable escape ending that requires all 3 puzzles | F11 Escape + end screen | Must |
| Save and reopen room, inventory, puzzle states, world changes | F12 Save / Continue / New Game | Must |
| Data in classes/objects + `ArrayList`s, kept consistent | All model classes; one manager class owns the lists | Must |
| Sample data so the instructor can test | F12: repo ships `data/save.txt` saved mid-game + README walkthrough | Must |

## Rules I decided
- **Map:** line-shaped, start in Storage Room, only the Office is locked (D3).
- **Move:** you can only move through an exit of the current room. A locked exit gives "The office door is locked. The keycard must be around here somewhere..." and you don't move.
- **Unlock:** using the Manager's Keycard **in the Storage Room** unlocks the Office exit for good. Using it anywhere else does nothing.
- **Take:** taking an item moves it from the room to the inventory. It can't be taken twice.
- **Use:** an item only works in the right place: Beans at the Espresso Machine (Kitchen), Keycard in the Storage Room, Back Door Key in the Office. The Coffee can be drunk anywhere.
  Anything else: "Nothing happens."
- **Used-up items:** the Beans and Coffee disappear when used. The Keycard, Receipt, and Back Door Key stay (D5).
- **Puzzle answers:** trimmed and compared ignoring case. Blank answers are rejected (D8). Answers: Register `1928`, Safe `577`, Color Panel `Yellow`.
- **Puzzle order:** the Color Panel only shows up after the Safe is solved.
- **One reward only:** a solved puzzle can't be answered again ("Already solved."), and its reward is never given twice.
- **Wrong answers:** "That's not right." No penalty and no limit on tries (D7).
- **Clues:** "1928" (drink Coffee), "heart by egg" (get Receipt), "I hate RGB" and "A=1" (enter the Office). Each clue is added only once.
- **Escape:** using the Back Door Key in the Office wins **only if all 3 puzzles are solved**. Otherwise: "The door won't budge yet."
- **Progress summary:** rooms visited (x/5), items found (x/5), clues discovered (x/4), puzzles solved (x/3).
- **Save:** one slot, `data/save.txt`, Save button in game, New Game / Continue on start (D1). Continue with no save file shows "No saved game found. Started a new game."

## Features by priority
### Must (needed for requirements)
- [x] F1 World setup: 5 rooms, exits, 5 items, 3 puzzles, start in Storage Room
- [x] F2 Room view: name, description, exits, items here, puzzle here
- [x] F3 Move between rooms (locked exit blocks you)
- [x] F4 Take item into inventory
- [x] F5 Use item: brew, drink, unlock Office, escape
- [x] F6 Puzzles: enter answer, check it, give the reward once
- [x] F7 Discovered clues list
- [x] F8 Clear feedback message for every rejected action
- [x] F9 Inventory search by name
- [x] F10 Progress summary
- [x] F11 Escape ending + end screen with summary
- [x] F12a Save / Continue / New Game (SaveFile + Save button + start pop-up + round-trip tests)
- [x] F12b Shipped mid-game `data/save.txt` + README walkthrough
### Should (makes it good)
- ~~F13 Puzzle filter: show all / solved / unsolved~~ Dropped (D15): would clutter the UI; the puzzle in each room is already shown
- [x] F14 Action log: the last few messages stay visible, not just the newest
### Could (stretch)
- [ ] F15 Countdown timer: escape before time runs out (time left is saved too)
- [ ] F16 Small text map showing visited rooms

## Build order
| When | Build | Done? |
|---|---|---|
| by Mon Nov 30 | Plan, class design, clickable HTML prototype | ☑ |
| Mon Nov 30 | F1 model: rooms, exits, items, puzzles + tests for move/locked rules | ☑ |
| Tue Dec 1 | F3–F6 model rules (take, use, answer, reward once) + tests | ☑ |
| Wed Dec 2 | Swing window: F2 room view, move buttons, messages (F8). **App is playable** | ☑ |
| Thu Dec 3 | Wire take/use/puzzle answer, F7 clues, F11 escape ending | ☑ |
| Fri Dec 4 | F12 save/load + round-trip test (my biggest worry, so it gets a full day) | ☑ |
| Sat Dec 5 | F9 search, F10 summary, start screen, sample save file | ☑ |
| Sun Dec 6 | Should feature F14 (F13 dropped, D15), play through the full checklist | ☐ |
| **Mon Dec 7** | **Feature freeze**: all Musts working. Fresh-download test of `run.sh` | ☐ |
| Dec 7 – Dec 9 | Bug fixes, concept map, write-up, slides, demo practice | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Save/load is confusing (my biggest worry) | Build it on its own day (Dec 4). Write a save→load round-trip test first. Keep it to one slot, one record per line. |
| Swing is new to me | Keep the UI to one main window with buttons and lists. Ask Claude to `/explain-it` each UI class. |
| Running out of Claude usage | One feature per chat, `/checkpoint` + `/clear` after each. Read only the files needed. |
| Instructor gets stuck on a puzzle | "A=1" hint in the game + walkthrough in the README + sample save near the end. |
| Doesn't compile from a fresh download | Test `bash run.sh` in a new folder on Dec 7. |
| Stretch goals eat time | No Could features until every Must passes the checklist. |

## Manual test checklist
| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | Click New Game | In Storage Room: description, exits Kitchen + Office, Coffee Beans listed | ☑ |
| 2 | Go to the Office without the Keycard | "The office door is locked…", still in Storage Room | ☑ |
| 3 | Take Coffee Beans, go to Kitchen, use Beans | Beans gone, Cup of Coffee in inventory | ☑ |
| 4 | Use Beans in the Café Floor (start a new game to try) | "Nothing happens.", Beans still in inventory | ☑ |
| 5 | Drink the Coffee | Coffee gone, clue "1928" appears in the clues list | ☑ |
| 6 | At the Register, type `1111` | "That's not right.", puzzle stays unsolved | ☑ |
| 7 | At the Register, submit a blank answer | "Type an answer first." | ☑ |
| 8 | At the Register, type `1928` | Solved; Receipt in inventory; "heart by egg" clue added | ☑ |
| 9 | Try the Register again | "Already solved.", no second Receipt | ☑ |
| 10 | Take Keycard, use it in Storage Room, go to the Office | Office unlocked; "I hate RGB" and "A=1" clues added | ☑ |
| 11 | Use the Back Door Key before solving all puzzles (via test/sample save) | "The door won't budge yet." | ☑ |
| 12 | Safe: `577` | Solved; Color Panel appears | ☑ |
| 13 | Color Panel: click Red, then Yellow | Red → "Wrong. The panel buzzes."; Yellow → Back Door Key | ☑ |
| 14 | Search the inventory for "key" | Shows Manager's Keycard + Back Door Key only | ☑ |
| 15 | Search for "pizza" | "No items match." | ☑ |
| 16 | Check the progress summary mid-game | Counts match what I actually found (e.g. 3/5 rooms, 2/3 puzzles) | ☑ |
| 17 | Save, close the app, reopen, Continue | Same room, inventory, clues, solved puzzles, Office still unlocked, Beans not back in the Storage Room | ☑ |
| 18 | Continue with no save file | "No saved game found. Started a new game." | ☑ |
| 19 | Use the Back Door Key with all 3 solved | End screen: "You escaped!" + full summary (5/5, 3/3…) | ☑ |
| 20 | Fresh download → Continue (instructor) | Starts mid-game from the shipped `data/save.txt`; can finish using the README walkthrough | ☑ |

**Demo story (3–5 min):** New Game → locked Office (#2) → beans → coffee → clue (#3, #5) → wrong then right
Register code (#6, #8, #9) → Keycard opens Office (#10) → Save, close, reopen (#17) → Safe + Color Panel (#12, #13)
→ escape with summary (#19).
