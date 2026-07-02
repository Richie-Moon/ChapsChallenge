## Testing tile image displaying on a GUI
### Commit ID: 438d9eeca8e7c061e146e67d38a7570c7e62e8cb
### Date: 08/09/25

To test whether the tile images looked and displayed correctly on a GUI based on a 2D array of numbers.

By using a 2d array of numbers to act as a board layout, I could allocate a tile image to a number. I could loop through the arrays and display the corresponding image to the screen.
By overriding the `paintComponent()` method, I could position and display the images.

### Expected result: 
Each number in the 2D array should map to its corresponding tile image and display it on the screen.

### Outcome: 
The images loaded and displayed correctly on the screen. However, they were not scaled properly and appeared too small.

### Solution: 
The scale of the image was increased from 32x32 to 64x64 pixels.

### Issues updated: 15-create-gui-for-game

---

## Testing displaying tiles from a 2D array game board onto main GUI  
### Commit ID: 1997ef29f45c68af66550d9d0734d4b1baf08383
### Date: 16/09/25

To verify that tiles from a 2D array game board are correctly displayed on the main GUI using the `RenderGame` class.

Using `setupBoard()` to create my own 2d array of tiles to act as a game board. 
I added some walls, floors and interactable tiles to the array. 
This would allow me to test my `RenderGame` class and see if the logic of my `paintComponent()` method worked correctly.

### Expected result:
Each tile from the 2D array should map to a corresponding position on the GUI grid.

### Outcome: 
The outcome was that the tiles did not display as intended. A giant box with a single image in the bottom right corner was shown in the GUI. This was due to the logic of my code in `paintComponent()`. I was using pixel indices instead of array indices, meaning that the tiles pointed to the last tile in the array.

### Solution:
Fixed in commit ID`457471e91b223861a2a638d05764922c37043996`. Corrected the logic in `paintComponent` so that each array element maps to the correct tile on the GUI grid. After this fix, the grid was displayed correctly.

### Issues updated: 17-test-tile-images-being-displayed-on-gui

---

## Integrating the `RenderGame` class into the main GUI
### Commit ID: 55f2b7f95d083356014d310336b0bf418bef74e1
### Date: 22/09/25

This test focused on integrating the RenderGame class into the main GUI to verify that the game board displays properly and updates when the player moves.

The App module incorporates the Renderer module into the GUI to check whether level 1 is rendered correctly and whether the player’s movement triggers updates to the displayed board. The GamePanel class is responsible for creating a RenderGame object and attaching it to the panel to render the game board.

### Expected result:
Level 1 should render on the game panel. When the player moves, the board screen should update accordingly to the player's movement.

### Outcome:
The integration worked as intended. The game board was displayed correctly, and tile updates occurred when the player moved.
### Solution:
No solution is required.

### Issues updated: 8-integrate-renderer-and-persistency-to-start-a-level

---

## Displaying info text onto the screen
### Commit ID: ff66381026e8109f6d8f7a5a5a44b3fbcf6b6244
### Date: 22/09/25

This tests displays info text onto the screen when the player moves onto it.

### Expected result:
When the player moves onto an info tile, a message should be displayed on the screen.

### Outcome:
The info text was displayed, however, it was above the player since both the info text and the player were the center of the game board.

### Solution:
I decided to put the info text just under the player's feet, so it wouldn't cover the player. 

### Issues updated: 35-display-info-tile-text-on-screen

---

## Playing sound effects in-game.
### Commit ID: 0234dd3fff402db499e2cc7d250902d5052f51c7
### Date: 06/10/25

This tests to see if the sound effects worked and player correctly when implemented into the game.
The sound effects that were tested were the player moving and background music.

### Expected result:
When the player moves, a sound effect should play. Background music should also play.

### Outcome:
The player movement sound effect is played only every other step. This was due to the player moving faster than the sound ending. This meant that only when the sound ended, the next player movement sound effect would play. For the background music, the volume was a bit too loud.

### Solution:
The fix to the player movement sound effect was to change how `Sound` objects were created. Because the movement sounds shared the same `Sound` instance, a new sound couldn’t play until the previous one finished. Using `Supplier` ensured new, independent Sound instances were created each step, fixing the overlap problem.

For the background music, I lowered the volume of the music. After noticing this, I also adjusted the volume to other sound effects, making them quieter. 

### Issues updated: 95-fix-sound-effects-not-overlapping

---

## Sound effect volume levels
### Commit ID: d652ec8f611afaf5d4225dd97ad01817332d559d
### Date: 08/10/25

This tests to see if the sound effects were played at the correct volume levels in the game.

### Expected result:
All sounds are played at an acceptable volume level that is not too loud or too quiet.

### Outcome:
ranked from quitest to loudest (roughly):

- lobby and game background music (cant even hear)
- key pickup (quiet)
- freeze and cracking
- door unlock (needs to be a little louder)
- treasure pick up (its very slightly quieter than good noise)
- game over (slightly too loud)

good noise:
step, info, button, button2, level complete

### Solution:
The volume levels were adjusted to be more reasonable after continuously testing them in-game. 

### Issues updated: 111-change-volume-of-sound-effects

---

## Sound effects overlapping when multiple actions occur
### Commit ID: 8e4a0c717cdcf8a1f057a9d4d09c5149101bff35
### Date: 08/10/25

This test was conducted to verify whether the new sound priority system correctly prevents sound effects from overlapping during gameplay.

### Expected result:
When multiple sounds are triggered in quick succession, only the sound with the highest priority should play. Lower-priority sounds should be ignored if a higher-priority sound is queued. For example, a “player_step” (low priority) sound should not play if a “key_pickup” (medium priority) is triggered at the same time.

### Outcome:
After implementing the priority-based queuing system, sound effects no longer overlapped. After each action, only the highest-priority sound from the queue were played, and lower-priority sounds were successfully ignored. The background music continued playing as expected, unaffected by one-time sound effects. Testing confirmed that the system worked reliably across all scenarios, including rapid player movement and multiple simultaneous interactions.

### Solution:
The fix was implemented by introducing a queued sound mechanism that compares the priority of incoming sound requests. Only the sound with the highest priority is stored and played via the `playQueuedSound()` method. This ensured that high-importance sounds were not drowned out by lower-level effects.

### Issues updated: 101-implement-sounds-having-priority
