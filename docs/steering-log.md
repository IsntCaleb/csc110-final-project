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

## 2026-11-30 — F1 World setup (+ move/locked rules)
- **Goal:** Build the model behind the world: 5 rooms, exits, starting items, 3 puzzles, and the move/locked-door rules, with tests.
- **What I asked for:** The next Must feature (F1) via /build-feature.
- **How I steered / corrected Claude:**
  - Before saying go, asked whether I could open and edit the files in VS Code myself. Claude put all the
    player-facing text in Game.setupWorld() and explained which text is safe to change (descriptions) and
    which needs care (names, answers).
  - Rewrote text myself in Game.java: the locked-door message ("…The keycard must be around here somewhere..."),
    the Café Floor and Front Counter descriptions, and a shorter Color Panel question.
  - My message change made a test fail. Asked Claude to update the test and plan to match my wording.
- **What I learned:** Tests check the exact text, so changing a message means changing its test too. A failing
  test after an edit isn't always a bug; it can mean the test needs updating. Compile with test.sh / run.sh
  (or the .bat files), not javac on one file.
- **Next:** F3–F6 model rules: take, use, answer puzzles, reward once (Tue Dec 1).

## 2026-12-01 — F3–F6 model rules (take, use, answer, reward once)
- **Goal:** Add take / use / puzzle-answer rules to Game with tests (Tue Dec 1 in the build order).
- **What I asked for:** The next build-order item via /build-feature.
- **How I steered / corrected Claude:**
  - Rejected Claude's "There's no Coffee Beans here." message: the UI only lists items that are in the
    room, so it can never happen. Replaced it with "Nothing to take here." for an empty room.
  - Added my own Use messages: "Please select an item." (nothing selected) and "Nothing to use."
    (empty inventory), and asked for "You drink the coffee. " before the 1928 clue.
  - Told Claude to check my changes for problems and wait for an explicit "go" before building.
    Claude kept the checks in Game (not just the window) so they can be tested, and reused
    "Please select an item." for Take with nothing selected.
- **What I learned:** The order of checks matters: "Already solved." has to come before the answer check
  or the reward would be given again. Ran `bash test.sh` myself with `!` in Claude Code (10 tests pass).
- **Next:** Swing GameWindow: room view, move buttons, messages (Wed Dec 2). App becomes playable.

## 2026-12-02 — Swing GameWindow (room view, move buttons, messages)
- **Goal:** Make the app playable: show the current room, move buttons, and a message area (F2, F3, F8).
- **What I asked for:** The Wed Dec 2 build-order item: the Swing window.
- **How I steered / corrected Claude:**
  - Ran the app myself and checked that the UI worked properly before marking it done.
- **What I learned:** Wait until the UI is complete before changing how it looks.
- **Next:** Wire take/use/puzzle answers, F7 clues, F11 escape ending (Thu Dec 3).

## 2026-12-03 — F4 Take + F5 Use in the window (+ escape pop-up)
- **Goal:** Wire Take and Use into GameWindow (first half of the Thu Dec 3 build-order item).
- **What I asked for:** The next feature via /build-feature. Claude proposed splitting Thursday into two
  chats (Take/Use now; puzzles, clues, and the end screen next).
- **How I steered / corrected Claude:**
  - Chose to add the simple "You escaped!" pop-up now instead of waiting for F11.
  - Ran the app myself and checked every Take/Use step before letting F4/F5 be ticked.
- **What I learned:** The window only calls Game methods and shows the message they return. "Nothing
  selected" is passed to Game as null, and Game decides the message.
- **Next:** F6 puzzle answer box + Color Panel buttons, F7 clues list, F11 escape end screen.

## 2026-12-03 — F6 Puzzles + F7 Clues in the window
- **Goal:** Wire puzzle answers and the clues list into GameWindow (second half of the Thu Dec 3 item).
- **What I asked for:** The next feature via /build-feature; said "go" to the mini-plan (GameWindow only,
  no new tests because the puzzle rules were already tested).
- **How I steered / corrected Claude:**
  - Ran the app myself and checked the puzzle steps before letting F6/F7 be ticked.
  - Noticed the escape didn't really end the game yet and asked when the end screen would be handled.
    Claude pointed out F11 was "a task for today," and suggested building F10 + F11 together next.
- **What I learned:** The Color Panel answer is checked in Game (answerPuzzle → isCorrect) with all the
  other rules, so it can be tested without the window. The window only shows the message that comes back.
- **Next:** F10 progress summary + F11 escape end screen, then F12 save/load (Fri Dec 4).

## 2026-12-03 — F10 Progress summary + F11 escape end screen
- **Goal:** Show progress counts during play and a real end screen when you escape.
- **What I asked for:** F10 + F11 together via /build-feature; said "go" to the mini-plan.
- **How I steered / corrected Claude:**
  - Decided that Quit on the end screen closes the app (Claude had asked whether to close it or
    leave the finished game on screen).
  - Ran the app myself; when I realised I hadn't tested Play again, I asked Claude to relaunch
    so I could check it before calling the feature done.
- **What I learned:** The item total is a constant (TOTAL_ITEMS) because used items (Beans, Coffee)
  disappear and the 5 items are never all in one list. foundItemNames remembers them, so the count
  never goes down.
- **Next:** F12 save/load + round-trip test (Fri Dec 4), then F9 search and F8 feedback check.

## 2026-12-04 — F12a Save / Continue / New Game
- **Goal:** Save the game to data/save.txt and reopen it with Continue (Fri Dec 4 item, my biggest worry).
- **What I asked for:** /build-feature; said "go" to F12 and decided to leave F8 (feedback messages)
  for later refinement since it's mostly built into the existing messages.
- **How I steered / corrected Claude:**
  - Simplified Claude's test steps: instead of deleting data/save.txt to test "No saved game found",
    I clicked Continue on the very first run, before any save existed.
  - Ran the app myself and checked Continue, Save, and reopen before letting #17/#18 be ticked.
- **What I learned:** Loading uses restoreSolved instead of answerPuzzle, because answerPuzzle would
  call giveReward and hand out a second Receipt (it also only works in the puzzle's own room).
- **Next:** F9 inventory search, F12b sample data/save.txt + README walkthrough, F8 message check (Sat Dec 5).

## 2026-12-05 — F9 Inventory search
- **Goal:** Search the inventory by name (a Must requirement).
- **What I asked for:** /build-feature; said "go" to Claude's F9 mini-plan (search box + Search button,
  inventory list shows everything again after any action).
- **How I steered / corrected Claude:**
  - Ran the app myself and checked the search (match, no match, blank search) before calling it done.
  - Decided to leave my personal test save out of the commit; the shipped sample save comes in F12b.
- **What I learned:** Search lowercases BOTH the search text and the item name, because `contains`
  treats K and k as different letters, so "KEY" or "key" both match "Manager's Keycard".
- **Next:** F12b shipped mid-game data/save.txt + README walkthrough, then F8 message check.

## 2026-12-05 — F12b Shipped sample save + README walkthrough
- **Goal:** Ship a halfway data/save.txt so the instructor can Continue and finish, plus a README walkthrough.
- **What I asked for:** /build-feature F12b; named the game "Abandoned Grounds" for the README.
- **How I steered / corrected Claude:**
  - Asked whether the shipped save would break with future code changes, before saying go.
  - Turned down Claude's extra test (shippedSaveUsesRealNames): I only plan to change descriptions and
    puzzle messages, which aren't saved, so a guard test for names wasn't worth it.
  - Ran the app myself: Continue loaded the Café Floor state, and walkthrough steps 5–8 reached the escape.
- **What I learned:** The save only stores names. Loading always builds a fresh world with new Game()
  first, then applies each line; a name that no longer matches (e.g. a renamed room) is skipped, so
  you'd start in the Storage Room.
- **Next:** F8 message check, then /final-writeup.

## 2026-12-06 — F8 check + F14 Action log
- **Goal:** Finish the last Must (F8 feedback messages) and add the F14 action log (Should).
- **What I asked for:** /build-feature; confirmed F8 was only the one Must left; picked F14 next
  (the plan listed F13 first); said "go" to the ActionLog mini-plan.
- **How I steered / corrected Claude:**
  - Played the full manual checklist and reported all rows working, so F8 and the checklist got ticked
    with no code changes.
  - Chose no red error text and no saving the log (both kept the code simpler).
  - After testing, asked for Continue to start with only the load message (it also showed the
    "You wake up…" line), which led to the new startLog method.
  - Ran the app myself to check the 5-message limit, the Continue message, and the ">" marker.
  - Put off changing room/item descriptions until later.
- **What I learned:** showMessage can be private because only GameWindow calls it; startLog must be
  public because Main (another class) calls it (encapsulation).
- **Next:** F13 puzzle filter, then feature freeze Mon Dec 7 (fresh-download test of run.sh).

## 2026-12-07 — Description edits, item descriptions in inventory, drop F13
- **Goal:** Reword room/item/puzzle text, then fix whatever that uncovered.
- **What I asked for:** Compile and test after my own text edits in Game; fix the typo, add the period,
  and update the failing test; show item descriptions; drop F13.
- **How I steered / corrected Claude:**
  - Wrote the new descriptions myself, then asked Claude to check nothing broke (one test failed on
    the new coffee message).
  - Kept the coffee hint removed on purpose: nobody could read a number on the bottom of a full cup.
  - Ran the app and noticed item descriptions never appeared anywhere, which led to the new
    description area in the inventory.
  - Turned down showing descriptions for items in the room (inventory only).
  - Caught a layout bug: after the change I couldn't select inventory items (the list got squashed).
  - Chose the fix: a taller window, and moving Clues into the Progress box to save space.
  - Dropped F13 Puzzle filter: I don't want to clutter the UI, and the puzzle in each room is
    already shown (D15).
- **What I learned:** Tests that compare exact strings break on any rewording. Item descriptions
  existed in the model but were never shown, because no UI code called getDescription(). In Swing,
  new parts squeeze old ones unless the window gets more room.
- **Next:** Feature freeze Mon Dec 7: fresh-download test of run.sh, then /final-writeup.

## 2026-12-07 — Fresh-download test (feature freeze)
- **Goal:** Pick the next feature, or confirm the project works from a fresh GitHub download.
- **What I asked for:** No stretch features yet; do the fresh-download test of run.sh instead.
- **How I steered / corrected Claude:**
  - Turned down Claude's suggestion to build F16 (text map) on feature-freeze day and chose
    the fresh-download test instead.
  - Launched the app myself from the fresh clone, clicked Continue on the shipped save, and played
    to "You escaped!" (Claude can't see the GUI).
- **What I learned:** A fresh clone only has what's actually on GitHub, so it catches files that
  were never pushed. A missing class means a compile error. A missing data/save.txt means Continue
  starts a new game. A missing JUnit jar means the tests can't run.
- **Next:** /final-writeup (concept map first), then slides and demo practice.

## 2026-12-08 — Concept map + final write-up
- **Goal:** Check for remaining features/tasks, fill in docs/concept-map.md, write the one-page docs/final-writeup.md, polish README.md.
- **What I asked for:** Whether any features or tests were left before demo prep, then /final-writeup.
- **How I steered / corrected Claude:**
  - Agreed to skip the stretch features (F15 timer, F16 map) since all Musts and the test checklist pass.
  - Wrote all five write-up sections myself, picking my own two steering moments (cutting 10 classes to 7,
    and rejecting the impossible "no item here" message).
  - Asked Claude to check section 3 for spelling and correctness; accepted changing "base class" to
    "blueprint" because base class means inheritance, which my app doesn't use.
  - Corrected a misunderstanding: clarified that "don't include this" meant only my spelling-check request,
    and asked where my top 3 belonged (concept map, for the slides).
  - Approved a trimmed section 3 so the write-up fits on one page.
  - Ran the app and saved the README screenshot myself.
- **What I learned:** In Java, "base class" means a parent class in inheritance. The `final` tag should
  wait until the slides PDF is in docs/.
- **Next:** /demo-prep, then export the slides PDF and /checkpoint with tag `final`.

## 2026-12-08 — Demo prep (demo script, slides, practice Q&A)
- **Goal:** Get ready for the Dec 9 demo: demo script, slide content, slides PDF, practice Q&A.
- **What I asked for:** /demo-prep, then a starter .pptx to build the deck from, then a check of my exported slides.
- **How I steered / corrected Claude:**
  - Picked my own three steering moments for the slides (my own map + puzzles, 10 classes → 7, the
    layout bug) and explained each in my own words.
  - Wrote the "Connecting it to class" slide myself (Game as a game master), and gave the real
    answerPuzzle / puzzle.isCorrect example when Claude asked for one. Wrote "What I learned" myself.
  - Asked for a starter .pptx, built the deck in Google Slides, and reworded the slide 1 tagline.
  - Kept the wrapped code lines on slide 5 instead of shrinking the font: it's readable on a
    screen and still valid Java.
  - Chose to checkpoint tonight and do the Canvas upload and practice afterward.
- **What I learned:** In practice Q&A (scores 4, 4, 5, 5, 3, 5), my weak spot was saying how I
  checked a change worked. markSolved() only goes one way, so a puzzle can't be "unsolved" and give
  its reward twice.
- **Next:** Upload slides.pdf to Canvas, practice out loud with a timer, /explain-it Game.move, demo Wed Dec 9.
