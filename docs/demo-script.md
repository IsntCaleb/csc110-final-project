# Demo Script: Abandoned Grounds
About 3 minutes. The story: **Sam fell asleep in an abandoned coffee shop and wants to get out before morning.**
It covers every major requirement, plus one error case, a progress count changing, and save → close → reopen.

**Reset before demo (same start every time):**
1. In the project folder: `git restore data/save.txt` (puts the shipped sample save back after practice runs).
2. `bash run.sh` (or double-click `run.bat`) → click **New Game**. Sam always starts in the Storage Room with nothing.
3. Keep the window big enough to see the Progress box and the message log.

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | New Game | "This is Sam. They woke up in the Storage Room of an abandoned coffee shop and need to escape." | Start / world setup (#1) |
| 2 | Click the **Manager's Office** exit | "The office is right here, but it's locked, so Sam has to find the keycard first." | Locked door (#2) |
| 3 | Take **Coffee Beans** → go to **Kitchen** → Use Beans | "Items only work in the right place: the beans turn into coffee at the espresso machine." | Take, use, world changes (#3) |
| 4 | Use **Cup of Coffee** | "Drinking it reveals 1928, and it shows up in the clues list. Watch the progress count go up." | Clue + progress changing (#5, #16) |
| 5 | Go to **Front Counter** → type `1111` → Submit | "If Sam guesses wrong, the game says so and nothing changes." | **Error case** (#6) |
| 6 | Submit with the box empty | "A blank answer is rejected too, before it's even checked." | **Bad input** (#7) |
| 7 | Type `1928` → Submit, then Submit again | "Right code gives a Receipt, and trying again says Already solved, so there's no second reward." | Puzzle + reward once (#8, #9) |
| 8 | Go to **Café Floor** → Take **Manager's Keycard** | "The keycard was at the far end of the shop, so Sam had to explore everything." | Take (#10) |
| 9 | Type `key` in the search box → Search | "Inventory search finds items by name, ignoring upper and lower case." | Inventory search (#14) |
| 10 | Walk back to **Storage Room** → Use Keycard → go into the **Office** | "The keycard unlocks the office for good, and walking in adds two more clues." | Unlock (#10) |
| 11 | Click **Save** → close the window → `bash run.sh` → **Continue** | "Sam can quit and come back later: same room, items, clues, and the office is still unlocked." | **Save / load** (#17) |
| 12 | Safe: type `577` → Submit | "The receipt said egg; with A=1 that's 5-7-7, and the safe opens to a color panel." | Puzzle 2 (#12) |
| 13 | Click **Red**, then **Yellow** | "Red buzzes, and Yellow is right because the whiteboard says I hate RGB." | Puzzle 3 + error (#13) |
| 14 | Use **Back Door Key** | "With all three puzzles solved, Sam escapes, and the end screen shows the full summary." | Ending + summary (#19) |

## Backup plan
- Put the README screenshot (`docs/images/screenshot.png`) in the slides so you can still show the app if it misbehaves.
- If the app won't start: show the screenshot and walk through the story from the table above.
- If you get stuck partway: close the app, run it again, and click **Continue**. Your save from step 11 picks up in the Office.
- After practicing, run `git restore data/save.txt` so the shipped sample save is the one on GitHub. **Don't commit a practice save.**
