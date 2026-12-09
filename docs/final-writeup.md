# Final Write-up: Abandoned Grounds
**Caleb W.** · Escape Room Adventure · CSC110 Final Project

## 1. My app
You wake up in the storage room of an abandoned coffee shop and need to figure out how to escape out the back door.
The game is for anyone who enjoys simple puzzles and coffee.

## 2. How I built it
**Simplifying the classes.** Claude suggested 10 different classes, including separate classes for exits, the end
screen, the start screen, and the main screen. I cut all of those, choosing to tie exits to the existing Room class
and to have one GameWindow class instead of the three screen classes, to simplify the code. This made little
difference in the app; the only change was that the start and end screens became pop-ups.

**Rejecting an impossible message.** Claude wrote a message for trying to pick up an item that wasn't in the room. I
rejected it and used "Nothing to take here." instead, since you can only select an item if it is in that room. In
the app, if you click Take in a room with no items, it shows that line, and if you click Take in a room with an item,
you must select it first or the game says "Please select an item."

## 3. Connecting it to class
**Classes and objects.** Organizing the code into classes instead of one makes it more consistent and less
cluttered. All puzzles fundamentally act the same, and so do rooms and items, so each type gets one class as a
blueprint. Game contains all of these objects and tells GameWindow what to display.

**Private fields.** Whether a puzzle is solved belongs to each Puzzle object and only changes through a method Game
calls. If the window could set `solved = true` directly, it would skip Game's rules, so a puzzle could be solved
twice and give its reward twice.

**My data.** The save file stores only what changes, so there is less to store. Room descriptions never change, so
they stay in the Room objects: a new game and a loaded game use the same setup, and loading just applies the changes.

## 4. What I learned
I was surprised during the prototype stage to find out that buttons did not carry out their actions immediately, and
I learned that each button needs to refresh the entire screen.

## 5. What's next
With one more week, I'd refine the UI, polish the wording further, make the last puzzle punish you for brute-forcing
your way through it, add a backstory, and add a countdown timer.
