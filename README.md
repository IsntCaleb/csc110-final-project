# Abandoned Grounds

A point-and-click escape room in an abandoned café: explore 5 rooms, collect and use items, and solve 3 puzzles to unlock the Back Door.

![Screenshot](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`

## How to play
When the game opens, a pop-up asks **New Game** or **Continue**.
- **New Game** starts from the beginning, waking up in the Storage Room.
- **Continue** loads `data/save.txt`. The repo ships a **sample save from about halfway through**:
  you are on the Café Floor holding the Receipt and the Manager's Keycard, and the Cash Register is solved.
  From there, follow steps 5–8 of the walkthrough below to finish.

Click **Save** at any time to save your progress. There is one save slot, so saving replaces the sample.
To get the original sample back, run `git checkout data/save.txt`.

## Features
- 5 connected rooms, 5 items, and 3 puzzles that depend on earlier discoveries (the code on the coffee cup opens the register; the receipt's clue opens the safe)
- Take and use items: brew coffee, unlock the Manager's Office with the keycard, escape with the Back Door Key
- Clear messages for every rejected action (locked door, wrong or blank answer, nothing selected)
- Solved puzzles say "Already solved." and never give their reward twice
- Clues list, inventory search by name, and a progress summary (rooms, items, clues, puzzles)
- Action log showing the last 5 messages
- Save / Continue / New Game, plus a sample halfway save in `data/save.txt`

## Walkthrough (spoilers!)
1. **Storage Room:** take the **Coffee Beans**.
2. **Kitchen:** use the Beans on the espresso machine to get a **Cup of Coffee**. Drink it to get the clue *1928*.
3. **Front Counter:** solve the **Cash Register** puzzle with `1928`. You get the **Receipt** (clue: a heart signed "egg").
4. **Café Floor:** take the **Manager's Keycard**.
5. **Storage Room:** use the Keycard to unlock the Manager's Office.
6. **Manager's Office:** read the clues *I hate RGB* (whiteboard) and *A=1* (sticker on the safe).
   Solve the **Safe** with `577` (e=5, g=7, g=7). The Color Panel appears.
7. **Color Panel:** press **Yellow** (the only color that isn't Red, Green, or Blue). You get the **Back Door Key**.
8. Use the Back Door Key in the Office to **escape**. The end screen shows your progress summary.

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md)

Built for CSC110 with Claude Code as a pair programmer.
