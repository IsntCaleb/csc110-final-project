# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-25 — Proposal
- **Goal:** Choose a project and write `docs/01-proposal.md` (due today).
- **What I asked for:** Help choosing between the project ideas and writing up the proposal.
- **How I steered / corrected Claude:**
  - Chose Escape Room Adventure with the coffee shop theme, but changed Claude's suggested setting ("locked in after closing time") to an *abandoned* coffee shop the player fell asleep in.
  - Picked the move counter from Claude's stretch-goal options at first, then changed it to a countdown timer.
  - Reviewed Claude's draft of the proposal and changed some minor wording.
- **What I learned:** Escape Room means tracking a lot of "state" (which room I'm in, what I'm holding, which puzzles are solved), and all of it has to be saved and reloaded. A countdown timer also has to save the time left.
- **Next:** `/project-plan`

## 2026-11-29 — Project plan
- **Goal:** Write `docs/02-project-plan.md` (due Mon Nov 30) covering every official requirement.
- **What I asked for:** A plan built from my proposal, with Claude grilling me on the open rules.
- **How I steered / corrected Claude:**
  - Rejected Claude's suggested map and designed my own: start in the Storage Room, rooms in a line,
    only the Manager's Office locked, opened by a Keycard found on the Café Floor.
  - Rejected Claude's puzzle chain and wrote my own: beans → espresso → drink coffee to reveal code 1928
    → register gives a receipt with a heart by "egg" → safe code 577 (alphabet positions) → "I hate RGB"
    board → pick the one non-RGB color (Yellow) → Back Door Key.
  - Asked Claude to check that the map made logical sense and that my design didn't miss any requirements.
  - Accepted Claude's recommendations: Back Door inside the Office, an "A=1" hint plus a README walkthrough,
    no penalty for a wrong color, one save slot, inventory search as a Must and the puzzle filter as a Should.
  - Asked Claude to explain what the puzzle filter does before saving.
- **What I learned:** The espresso machine counts as an item use, not a puzzle, because nothing is typed in.
  Every requirement needs a feature and a test I can point to. A puzzle filter is just a loop that keeps matching items.
- **Next:** `/class-design`, then `/ui-prototype` (both due Mon Nov 30).

## 2026-11-29 — Class design
- **Goal:** Write `docs/03-class-design.md` (due Mon Nov 30): classes, fields, methods, where each rule lives, save format.
- **What I asked for:** A class design from my plan, with Claude grilling me on the hard parts.
- **How I steered / corrected Claude:**
  - Accepted Claude's first-round recommendations: no Player class, save only what changes, a found-items
    list for the progress count, Game methods return the feedback message.
  - Told Claude the first draft (10 classes) needed simplifying. Chose all four cuts: no Exit class (rooms
    keep neighbor names + one officeUnlocked boolean), no FLOOR lines in the save file, a simpler Puzzle,
    and pop-ups instead of separate start/end windows. Down to 7 classes.
  - Pointed out that only the coffee beans are meant to lie on the floor and the coffee only ever goes
    straight to the inventory, so room contents don't need saving. Clarified the Keycard stays in the Café Floor.
  - Asked Claude to explain exactly what Game does before finishing.
  - Explained the Keycard rule myself (in inventory + in Storage + still locked → unlock), which surfaced
    a missing case: "The office door is already unlocked."
- **What I learned:** Game is like a game master: it holds all the state, checks every rule, and returns
  a message. Room/Item/Puzzle are just data. The window only displays and forwards clicks. Rules that
  involve several objects belong in the class that can see all of them.
- **Next:** `/ui-prototype` (due Mon Nov 30).

## 2026-11-29 — UI prototype
- **Goal:** Build and click through `docs/prototype/index.html`, fill in `docs/04-ui-prototype.md` (due Mon Nov 30).
- **What I asked for:** A clickable HTML draft of the game window from my plan and class design.
- **How I steered / corrected Claude:**
  - Agreed to Claude's screen list (start pop-up, one game window, escape pop-up) and chose the message
    area for all errors and successes, not pop-ups.
  - Caught that Continue with no save said "Saved game loaded"; asked for "no save found, new game created".
    The message is now "No saved game found. Started a new game." (D13)
  - Asked for spoilers to be hidden, like the Color Panel in the puzzle list. The list now shows only
    discovered puzzles (D13).
  - Caught a bug: messages only appeared when changing rooms. Take/Use didn't refresh the screen, so items
    could be taken more than once and I couldn't tell what was happening.
  - Noticed Claude read the "heart by egg" clue differently than I meant, and kept it because it was funny.
  - Wrote my own "What I found clicking through" and took the screenshots.
- **What I learned:** Every button has to refresh the whole screen after its action, or the player sees old
  data. My Swing `GameWindow` needs the same refresh. Hidden puzzles can be worked out from visited rooms and
  solved puzzles, so the save file doesn't change.
- **Next:** `/build-feature`: F1 model (rooms, exits, items, puzzles) + move/locked tests (Mon Nov 30).
