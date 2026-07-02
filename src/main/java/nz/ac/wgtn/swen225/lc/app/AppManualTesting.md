# Functionality Tested - Menu bar buttons and accelerators
## Commit ID: 77c6ff842dbe94a401fc51a33ebf85643ff0e93c
## Date: 14/9/25

To test whether the menu buttons and accelerators worked correctly
I created a temporary method `printResult(String)` which would the action to the screem.

e.g. `load game`, `start level 1`

Initially I found the buttons worked however the accelerators did not,
this was because I didn't capitalise letters in the keyStroke string.

e.g. I used `ctrl x` instead of `ctrl X `

After fixing this issue it was found that all accelerators also worked.

### Testing Outcome
Menu bar works correctly without proper functionality.

### Issues Updated - 1 Set up base App package and main window

# Functionality Tested - Inventory display
## Commit ID: 6b042a649085c617023f559368967236b2dab813
## Date: 15/9/25

To test whether the inventory display worked correctly in `AppWindow`
I created a temporary method `updateInventoryDisplay(List<String>)`
which would update the inventory display with the contents of the list.

e.g. `["red", "blue", "green"]`

I then mapped one of the accelerators (`ctrl 1`) to call this method with a test list
and another (`ctrl 2`) to clear the inventory display with an empty list.

After testing it was found that the inventory display updated correctly.

### Testing Outcome
Inventory display works correctly.

### Issues Updated - 1 Set up base App package and main window

# Functionality Tested - Main menu display
## Commit ID: aea3745b3989895ea5bab79f28257ed1285098a0
## Date: 16/9/25

I implemented the base of the main menu display in `AppWindow`
which would display the main menu when the application starts. For now the user can only switch to the 
game by pressing `Play Game` or the rebind key menu by pressing `Rebind Keys`. There is also an `Exit` button to close the application.
I also implemented a `JComboBox` to select the level to play.

To test whether switching between the main menu and game worked correctly I pressed the buttons and checked if the
correct screen was displayed. I did the same for the rebind key menu and both buttons worked correctly. To further test
whether the screens switched correctly I mapped the `Ctrl+X` accelerator to switch to the main menu.
This also worked correctly.

To test whether the level selector worked correctly I added a temporary `ActionListener` to the `JComboBox`
which printed the selected level to the console. This also worked correctly.

### Testing Outcome
Main menu display works correctly and switches to game and rebind key menu correctly.

### Issues Updated -  3 Implement base main menu functionality

# Functionality Tested - Rebind key menu
## Commit ID: 7695267a3b8255dc0e8d53a69109ee7aef29f81b
## Date: 17/9/25 (Note testing happened on 17/9/25 but wasn't documented until 18/9/25)
I implemented the rebind key menu in `RebindPanel` which allows the user to rebind the movement keys for the game.
At first when I tested the menu I found that the buttons were failing to identify the key pressed. That is it was giving
an undefined key code. Through print statements and debugging I found that I was using
`KeyStroke.getKeyStroke(int keyCode, int modifiers)` and passing in the character code of the key instead of the key code.
I assumed there was a getKeyStroke method that took a character code and modifiers as there were no errors in the code.
After fixing this I found that the buttons worked correctly and the key pressed was displayed in the button text.

This is when I ran into another issue where you could click each button multiple times
and it would keep adding key listeners to the button. Also if you clicked one button and then clicked another and then inputted a key
it would add the key listener to the last button clicked, where the first button would still say `Press a key to bind`.
To fix this I removed all key listeners from the buttons before adding a new one.
Additionally, when a button is pressed it will disable all other buttons
so that the user can only rebind one key at a time.
After these changes I found that the rebind key menu worked correctly and the user could rebind the movement keys without issues.

### Testing Outcome
Rebind key menu works correctly and allows the user to rebind movement keys without issues.

### Issues Updated - 4 Implement remappable controls

# Functionality Tested - Movement Functionality in GamePanel

## Commit ID: 6cc9e4b58b0909d9f25f11230089b80b0d1d4dfc
## Date: 18/9/25

I implemented the movement functionality in `GamePanel` which allows the user to move the player character using the movement keys.
To test whether the movement functionality worked correctly I printed out the movement direction to the console.

Initially I found that the movement keys were not working when rebound.
After debugging I found that the key codes were not being updated in the `GamePanel` due to the `CardLayout`
instantiating a new `GamePanel` only once when the `AppWindow` was created. This meant I couldn't just update
the key code in the `GamePanel` constructor. To fix this I had to refactor `Screen` to
implement an interface `BeforeShow` which has a method `setup()` that is called before the screen is shown.
This meant that I could update the key codes when the screen is shown.

I then found another issue where if you rebound a key and then switched to the game screen, pressing the
old key and the new key would both attempt to move the player. This was because I wasn't clearing the old key bindings
when updating the key codes. To fix this I had to clear the old key bindings before adding the new ones.

After these changes I found that the movement functionality worked correctly
and the user could attempt to move the player character using the movement keys.

### Testing Outcome
Pressing the corresponding movement key prints the correct movement direction to the console.
It is also set up to integrate with `Domain` to actually move the player character.
However, the `Maze` doesn't exist yet so an exception is thrown when trying to move the player character.

### Issues Updated - 5 implement movement functionality

# Functionality Tested - Selection menu UI
## Commit ID: 9a9480a0f69bb23d524ddc2473022fdda0b262e8
## Date: 19/9/25
I implemented `SlotSelectionMenu` which is a general selection menu that will later
be used to select recordings, load slots and levels. As of now there is no proper functionality to select a recording, load a slot or level.

I tested whether the UI displayed correctly by filling the selection menu with dummy data as seen in `LoadSelectionMenu.generateDummySlots()`.
After continuous testing and tweaking of the layout I found that the UI displayed correctly and looked up to standard.

To test whether the selection menu worked correctly I mapped the slot buttons to print the slot selected to the console as
well as the delete button to print the slot deleted to the console. Testing found that the buttons worked correctly and printed the correct slot selected or deleted.
Additionally, I mapped the `Back` button to switch to the main menu and this also worked correctly when pressed. I also
tested things like trying to click the delete button when no slot was selected by clicking where the delete button would be if a slot was selected
and found that nothing happened, which is the expected behaviour. Also, that a slot button only draws a border and highlights
when hovered over or when the delete panel is hovered over. I tested that empty slots wouldn't do anything when clicked or hovered over and this also worked correctly.

### Testing Outcome
Selection menu UI displays correctly and buttons and panels correctly print the correct slot selected or deleted to the console.
This was verified by passing dummy data to the selection menu.

### Issues Updated - 7 implement general selection menu

# Functionality Tested - Starting level 1 and correctly displaying side panel information
## Commit ID: 7680001392160d488c6497514b5ac0ed74e82aad
## Date: 20/9/25
I implemented the functionality to start level 1 in `AppWindow` and display the correct side panel information in `GamePanel`.
For now only level 1 can be started since level 2 hasn't fully been set up yet. The level is loaded by taking the value of the
level selector in the main menu and setting the level in `AppWindow`. So that when the user plays the game the correct level is loaded.
To test whether starting level 1 worked correctly I set the level selector to level 1 and pressed the `Play Game` button.
This successfully switched to the game screen and loaded level 1. I also tested that the side panel displayed the correct information
by checking that the inventory was initially empty and that it correctly displays the current inventory. I tested
the timer by setting up my own timer on my phone and checking that the timer in the side panel was accurate, which it was.
I also tested that the level label displayed the correct level by checking that it displayed `Level 1` when level 1 was loaded.

### Testing Outcome
Starting level 1 works correctly and the side panel displays the correct information.

### Issues Updated - 8 integrate renderer and persistency to start a level

# Functionality Tested - Page Switching with Load Menu
## Commit ID: c759fbc3b9b1f9d9b822fc121c3195fe31b48fa7
## Date: 22/9/25

I implemented functionality in `SlotSelectionMenu` to allow the user to switch between pages of slots. This means that the user
can view more slots than just the ones that fit on the screen at once (4). To test whether the page switching worked correctly I created more dummy slots
(9) and tested the `Next` and `Previous` buttons. I initially found that the slot buttons were not being updated correctly when switching pages.
After debugging I found that I hadn't changed the initial `createSlotsPanel()` method to add to the field `slotsPanel` instead of creating a new local variable.
After fixing this I found that the slots were being updated correctly when switching pages. I also found another issue where the
slot numbers weren't incrementing across pages. This was because I was using the index of the loop to set the slot number instead of calculating the slot number based on the current page.

After fixing this I found that the slot numbers were correct when switching pages. I found that the `Next` button worked correctly and switched to the next page of slots.
Also, the `Previous` button worked correctly and switched to the previous page of slots.

### Testing Outcome
Page switching works correctly and the slot buttons are updated correctly when switching pages.

### Issues Updated - 59 Integrate Persistency save and load functionality

# Functionality Tested - Recording a game and being able to select it in a slot
## Commit ID: e39aa24f7af5e8d641cd602331f7e455587d3d1d
## Date: 23/9/25

Utilising the `Recorder` class in `Renderer` I implemented the functionality to record a game in. It auto records
when the user starts a level and stops recording when the level is ended, that could be via closing the window or clicking a menu button.
I haven't implemented a way to lose or complete a level yet so the only way to stop recording is to close the window or click a menu button.

To test whether recording a game worked correctly I started level 1 and moved the player around using the movement keys.
I then closed the window to stop recording. I then opened the replay menu and found that the recording was displayed in the slot.
I also consulted with the person in charge of `Renderer` to ensure that the recording was being saved correctly, which it was.
I also tested that the recording would save correctly when loading a save instead of starting a new level, this also worked correctly.

### Testing Outcome
Recording a game works correctly and the recording is displayed in the replay menu.

### Issues Updated - 66 integrate recordings into the game

# Functionality Tested - Pause Screen Overlay
## Commit ID: c01ba9c80fb46f14b56ec63df8687dd6398e303a
## Date: 3/10/25

I implemented the `PauseOverlay` class which displays a pause screen overlay when the game is paused.
The user can press `SPACE` to pasue the game and `ESC` to resume the game. There are also buttons on the overlay such
as `Resume Game`, `Save and Exit` and `Exit without Saving`.

To test whether the pause screen worked correctly I perfomed the following tests:
1. Displaying the pause screen
  - I started the game and triggered the pause action via both the menu button and the `SPACE` key.
  - I verified that the above only happened when a game is being played.
  - I checked that the overlay was displayed correctly and that the game was paused.
2. Resume game
  - I tested resuming the game via the menu button, the `ESC` key and the `Resume Game` button on the overlay.
  - I verified that the game was resumed correctly and that the overlay was hidden.
3. Save and Exit
  - I tested the `Save and Exit` button on the overlay.
  - I verified that the game was saved correctly and that the user was returned to the main menu.
4. Exit without Saving
  - I tested the `Exit without Saving` button on the overlay.
  - I verified that the user was returned to the main menu without saving the game.
5. Pause state
  - I tested that the game was paused correctly when the overlay was displayed and that the game was resumed correctly when the overlay was hidden.
  - The timer correctly paused and resumed.
  - The player could not move when the game was paused and could move again when the game was resumed.

### Testing Outcome
The pause overlay displays correctly, it blocks input to the underlying game, and the buttons and key bindings work correctly.
The game can be resumed via `ESC` or the resume button, and the game can be exited via the exit buttons.

### Issues Updated - 77 Add functionality to pause and resume the game

# Functionality Tested - Start Level Menu Functionality
## Commit ID: 4d5ac6c187d1ef0982190fa6a2e92d085345fc5d
## Date: 5/10/25

I implemented the `startLevelOne()` and `startLevelTwo()` methods in `AppWindow` along with corresponding menu items and key bindings (`Ctrl+1` for Level 1 and `Ctrl+2` for Level 2). These methods allow users to quickly start specific levels directly from the menu bar without having to go through the main menu level selector.

To test whether the start level functionality worked correctly I performed the following tests:

1. **Menu Item Testing**
   - I clicked on the "Level" menu in the menu bar and verified that "Start Level 1" and "Start Level 2" options were displayed.
   - I clicked on "Start Level 1" and verified that it correctly set the current level to 1, loaded "level1.json", and switched to the game screen.
   - I clicked on "Start Level 2" and verified that it correctly set the current level to 2, loaded "level2.json", and switched to the game screen.

2. **Keyboard Accelerator Testing**
   - I tested the `Ctrl+1` keyboard shortcut and verified that it correctly started Level 1.
   - I tested the `Ctrl+2` keyboard shortcut and verified that it correctly started Level 2.

3. **Level State Testing**
   - After starting Level 1, I verified that the side panel displayed "Level 1" and that the correct level file was loaded.
   - After starting Level 2, I verified that the side panel displayed "Level 2" and that the correct level file was loaded.
   - I confirmed that the level selector in the main menu was not affected by using the direct level start methods.

4. **Other Testing**
   - I tested switching between levels using the menu items and verified that the game state was properly reset for each level.
   - I verified that recordings started correctly when using the direct level start functionality.
   - I tested that when saving the game after starting a level via the menu, the correct level was saved.
   - I confirmed that the pause/resume functionality worked correctly with levels started via the menu.
   - **Bug** I found that if I launched the game and immediately used the `Ctrl+1` or `Ctrl+2` shortcut, the level wouldn't start. Instead, the level selector combo box would switch between `1` and `2` for each shortcut press. After a couple switches the level would start. 
     - **Fix** After a bit of research I found that the `JComboBox` was stealing focus and had its own key bindings for `Ctrl+1` and `Ctrl+2` since the options in the selector were `1` and `2`. To fix this, I changed the level selector options to `Level 1` and `Level 2` so that the `JComboBox` no longer had key bindings for `Ctrl+1` and `Ctrl+2`.

### Testing Outcome
The start level menu functionality works correctly. Both menu items and keyboard accelerators properly set the level, load the correct level file, and switch to the game screen.

### Issues Updated - 89 Complete the menu bar and small changes to other code

# Functionality Tested - Enemy Movement Timer
## Commit ID: e2c6b9c1d56eabf2a49d076ebba92e1e0cc69db9
## Date: 5/10/25

I implemented enemy movement functionality in `GamePanel` using a separate timer that moves enemies every 500ms (0.5 seconds). The enemy timer runs independently from the countdown timer and is managed alongside it during pause/resume operations.

To test whether the enemy movement functionality worked correctly I performed the following tests:

1. **Enemy Movement Timing**
   - I started a level and observed enemy movement patterns to verify they moved at regular intervals.

2. **Pause and Resume Integration**
   - I tested pausing the game using `SPACE` and verified that enemy movement stopped when the game was paused.
   - I tested resuming the game using `ESC` and verified that enemy movement resumed correctly.
   - I verified that the enemy timer pause duration was properly accounted for, similar to the countdown timer.
   - I tested multiple pause/resume cycles to ensure the enemy timer remained stable.

### Testing Outcome
The enemy movement timer works correctly and moves enemies every 0.5 seconds as intended. The timer integrates properly with the pause/resume functionality and doesn't suffer from timing reset issues.

### Issues Updated - 89 Complete the menu bar and small changes to other code

# Functionality Tested - Help Overlay
## Commit ID: a9fdad48b0366e2c79c904bc62fd295f360c5ef9
## Date: 5/10/25

I implemented the `HelpOverlay` class which extends `PauseOverlay` to display game rules and instructions when the help screen is activated.

To test whether the help overlay functionality worked correctly I performed the following tests:

1. **Help Overlay Display**
   - I triggered the help overlay via the menu button and verified that it displayed correctly over the game screen.

2. **Scrollable Content**
   - I tested the scroll functionality of the help text area to ensure all content was accessible.

3. **Pause Integration via PauseOverlay Parent**
   - I tested that the help overlay correctly inherits pause functionality from `PauseOverlay`.
   - I verified that when the help overlay is displayed during gameplay, the game is properly paused:
     - The countdown timer stops and resumes correctly
     - Player movement is blocked while the overlay is active
     - Enemy movement is paused when the overlay is shown
     - The recorder correctly handles the pause state when help is displayed
   - I tested that the game resumes properly when the help overlay is closed.

4. **Close Button Functionality**
   - I tested the "Close" button and verified that it properly hides the help overlay and returns to the game.
   - I confirmed that clicking the close button resumes the game if it was paused by the help overlay.
   - I verified that the close button styling matches the game's button design.

### Testing Outcome
The help overlay displays correctly with game rules and instructions. It properly inherits pause functionality from `PauseOverlay`, ensuring the game pauses appropriately when help is accessed during gameplay. The scrollable content is accessible and the close button functions correctly to resume gameplay.

### Issues Updated - 89 Complete the menu bar and small changes to other code

# Functionality Tested - Game Win and Loss Screen Overlays
## Commit ID: 3d4f8aaa737263719845fb6aa4d3ebf4ded7553b
## Date: 7/10/25

I implemented the `LevelWonOverlay` and `LevelLostOverlay` classes which extend `GameOutcomeOverlay` to display appropriate screens when the player completes or fails a level. These overlays are managed by the `OverlayManager` and integrate with the games pause system.

To test whether the game win and loss screen functionality worked correctly I performed the following tests:

1. **Level Won Screen Display**
   - I completed a level by collecting all treasures and reaching the exit.
   - I verified that the "Level Won!" overlay displayed correctly with green text.
   - I tested the "Next Level" button to ensure it progressed to the next level correctly.
   - I tested the "Restart Level" button to ensure it restarted the current level.
   - I verified that when on the final level (Level 2), the `Next Level` button was disabled and showed `No More Levels`.

2. **Level Lost Screen Display**  
   - I lost the game by letting the timer run out.
   - I verified that the `Level Lost!` overlay displayed correctly with red text.
   - I tested the `Retry Level` button to ensure it restarted the current level correctly.
   - I also tested level failure by walking into they enemy and letting the enemy walk into me to ensure the overlay appeared.

3. **Domain Issues and Fixes**
   - **Bug**: Initially, if I lost a level and then started a new game, the loss screen would immediately pop up in the new game.
     - **Root Cause**: The domain wasn't resetting the player to alive state when starting a new level.
   - **Bug**: When an enemy moved onto the player's tile, the player wouldn't die, but if the player moved onto an enemy's tile, the player would die.
     - **Root Cause**: This was a domain-level issue with collision detection logic.

4. **Overlay Management and Pause Integration**
   - **Bug**: Initially, when a game outcome overlay was displayed, pressing the pause key would swap the outcome overlay for a pause overlay.
     - **Fix**: Added `isLevelEndOverlay()` check in `OverlayManager` and modified `pauseGame()` and `showHelpOverlay()` to prevent overlay switching when a level end overlay is active.
   - I verified that once a level end overlay is shown, the pause functionality is disabled until the overlay is gone.
   - I tested that pressing ESC or SPACE when a level end overlay is shown does nothing.

5. **Save Game Prevention During Game Over States**
   - **Bug**: Initially, players could save the game even when the level was complete or lost.
     - **Fix**: Modified `saveAndExit()` method to check `Maze.isGameOver()` and `Maze.isLevelComplete()` and prevent saving in these states.
   - I tested attempting to save via the menu when the game was won - verified the save action was ignored.
   - I tested attempting to save via the menu when the game was lost - verified the save action was ignored.
   - I tested attempting to save via Ctrl+S when overlays were shown - verified the save action was ignored.

### Testing Outcome
The game win and loss screen overlays display correctly and handle level completion and failure. The overlays properly integrate with the pause system and prevent switching overlays actions during game over states.

### Issues Updated - 78 Create a game completion/loss popup

# Functionality Tested - Game Win and Loss Screen Overlays
## Commit ID: cabf1dcc1b7686ae4b922b3928655bb9e218261f
## Date: 7/10/25

Continuing from the previous testing, I thought of another edge case and tested it.
6. **Overlay Button State Caching Bug**
   - **Bug**: I discovered that if I started Level 1 from the main menu, then started Level 2 through the menu (or via Ctrl+2) and beat Level 2, the "Next Level" button would still be clickable even though it's the last level.
      - **Root Cause**: The overlay panels are cached in the `OverlayManager` and not recreated when switching levels. This means the button state from the previous level (Level 1, which has a next level) was preserved when displaying the overlay for Level 2 (which shouldn't have a next level).
      - **Fix**: Modified the `OverlayManager.Overlay.get()` method to call `setUp()` on `GameOutcomeOverlay` instances each time they are displayed, ensuring the button states are refreshed based on the current level.
   - I verified that after the fix, completing Level 2 shows "No More Levels" and the button is properly disabled.
   - I tested the reverse scenario (Level 2 to Level 1) to ensure the "Next Level" button becomes enabled again when appropriate.

### Testing Outcome
The game win and loss screen overlays display correctly and handle level completion and loss

### Issues Updated - 78 Create a game completion/loss popup

# Functionality Tested - Resume Game Button
## Commit ID: a90f435e7c435786548788bc5342f2c0fd02823b
## Date: 8/10/25

I implemented a "Resume Game" button in the main menu that allows players to continue their most recent saved game. The button is dynamically enabled/disabled based on whether a saved games exists, and it automatically loads the most recent save when clicked.

To test whether the resume game button functionality worked correctly I performed the following tests:

1. **Button Enabled/Disabled State**
   - I started the application with no saved games and verified that the "Resume Game" button was disabled.
   - I played a game, saved it, and returned to the main menu to verify that the "Resume Game" button became enabled.
   - I deleted all saved games from the load menu and returned to the main menu to verify that the button became disabled again.

2. **Most Recent Save Selection**
   - I created multiple saved games.
   - I verified that the "Resume Game" button always loaded the most recent save (the one that appears first in the load menu after sorting).

### Testing Outcome
The resume game button works correctly and provides a way for players to easily continue their most recent saved game.
This better conforms to the CTRL+S requirement.

### Issues Updated - 105 Adjust Ctrl+X and Ctrl+S to better adhere to requirements

# Functionality Tested - Game and Lobby Music
## Commit ID: 660ceccc71cb2ad40618c3e97428bc0505c6b43e
## Undocumented testing on 7/10/25, testing again on 11/10/25

I added the background music and lobby music to the game using the `SoundManager` class.

To test whether the music functionality worked correctly I performed the following tests:

1. **Lobby Music**
   - I started the application and verified that the lobby music played automatically.
   - I navigated through the main menu and verified that the lobby music continued to play without when switching screens and performing various actions.

2. **Game Music**
   - I started a level and verified that the lobby music stopped and the game music started playing.
   - I paused the game and verified that the game music continued to play while the game was paused.
   - I resumed the game and verified that the game music continued to play without interruption.
   - I ended the level (by winning or losing) and went back to the main menu, verifying that the game music stopped and the lobby music resumed playing.
   - I tested switching between levels and verified that the game music continued to play without interruption.

### Testing Outcome
The game and lobby music functionality works correctly.

# Functionality Tested - Sound Effects
## Commit ID: e652ea51d0463d78b8531950a1e0ad05caf1e9c3
## Date: Undocumented testing on 9/10/25, testing again on 11/10/25

I implemented the sound effects functionality in `SoundManager` to play sound effects for various game events such as player movement, collecting treasures, and game outcomes.

To test whether the sound effects functionality worked correctly I performed the following tests:

1. **Player Movement Sound**
   - I moved the player character using the movement keys and verified that a footstep sound effect played with each movement.
   - I tested moving the player rapidly and verified that the footstep sound effect played consistently without overlapping or cutting off.
   - I tested trying to move the player into a wall and verified that no footstep sound effect played.
   - I tested trying to move the player while the game was paused and verified that no footstep sound effect played.

2. **Other game Action Sounds**
   - I collected treasures in the game and verified that a treasure collection sound effect played each time a treasure was collected.
   - I picked up a key and verified that a key pickup sound effect played.
   - I unlocked a door and verified that a door unlock sound effect played.
   - I moved onto the info tile and verified that an info sound effect played.
   - I collected the last remaining treasure and verified that the key unlock sound effect played instead of the treasure collection sound effect.
   - I tested the ice tile by moving onto it and verified that the freezing sound effect played, also that the ice cracking sound effect played when the player unfroze.

3. **Game Outcome Sounds**
   - I won a level and verified that a victory sound effect played.
   - I lost a level and verified that a defeat sound effect played (either by timer running, enemy collision, or moving into a hole).

### Testing Outcome
The sound effects functionality works correctly.

# Functionality Tested - Enemy Sound Effects
## Commit ID: 82270201289ac7506423dead8cd74d04577f58e4
## Date: Undocumented testing on 9/10/25, testing again on 11/10/25

I implemented the enemy sound effect functionality in `SoundManager` to play sound effects for enemy movements and interactions. Domain was responsible for providing methods telling me whether the player was near the enemy or not.

To test whether the enemy sound effects functionality worked correctly I performed the following tests:

1. **Enemy Movement Sound**
   - I tested moving towards an enemy and verified that the enemy movement sound effect played when the player was within a certain distance of the enemy.
   - I tested moving away from an enemy and verified that the enemy movement sound effect stopped playing when the player moved out of range.
   - **Bug found in undocumented testing**: I found that the enemy movement sound effect would continue to play even when the game was paused.
      - **Fix**: I ensured to stop the enemy sound effect when the game is paused.
   - *Bug found in undocumented testing**: I found that in recordings, if the player moved near an enemy and then exited the recording, the enemy sound effect would continue to play.
      - **Fix**: I removed the enemy sound from recordings altogether as it was difficult to manage correctly.

### Testing Outcome
The enemy sound effects functionality works correctly.

# Functionality Tested - Save and Load Directories
## Commit ID: 26926df57cafbfd363a2ac7fca60551d1bca8c3f
## Date: Undocumented testing on 10/10/25, testing again on 11/10/25

Initially there was a temporary recording in the `resoruces/recordings` directory which was used for testing. When this was removed and pushed, the `saves/recordings` directory was also removed. This meant that when the user tried to save a recording or load a recording, an exception was thrown as the directory didn't exist.
To fix this, in the constructor of `AppWindow` I added code to check if the `resources/levels/saves` and `resources/recordings` directories exist, and if not, create them.

To test whether the save and load directories functionality worked correctly I performed the following tests:

1. **Directory Creation**
   - I deleted the `resources/levels/saves` and `resources/recordings` directories if they existed.
   - I started the application and verified that the directories were created automatically.

### Testing Outcome
The save and load directories functionality works correctly and ensures the necessary directories exist for saving and loading games and recordings.

# Functionality Tested - Full Game Playthrough
## Commit ID: N/A
## Date: 11/10/25

To test the overall functionality of the game, I performed a full play through of both levels, testing all implemented features and ensuring everything worked together.

To test whether the full game play through worked correctly I performed the following tests:

1. **Level 1 Play through**
   - I started Level 1 from the main menu.
   - I moved the player using the movement keys, verifying that movement worked correctly and the footstep sound effect played.
   - I collected all treasures, verifying that the treasure collection sound effect played and the inventory updated correctly.
   - I picked up the key, verifying that the key pickup sound effect played and the inventory updated correctly.
   - I unlocked the door, verifying that the door unlock sound effect played and the door opened correctly.
   - I reached the exit, verifying that the level completion overlay displayed correctly and the victory sound effect played.
   - I progressed to Level 2 using the "Next Level" button.

2. **Level 2 Play through**
   - I moved onto an ice tile, verifying that the freezing sound effect played and the player was frozen.
   - I unfroze the player, verifying that the ice cracking sound effect played and the player could move again.
   - I moved onto an info tile, verifying that the info sound effect played and the information displayed correctly.
   - I died by letting the timer run out, verifying that the level lost overlay displayed correctly and the defeat sound effect played.
   - I restarted Level 2 using the "Retry Level" button.
   - I died by moving into an enemy, verifying that the level lost overlay displayed correctly and the defeat sound effect played.
   - I restarted Level 2 using the "Retry Level" button.
   - I died by letting an enemy move onto my tile, verifying that the level lost overlay displayed correctly and the defeat sound effect played.
   - I restarted Level 2 using the "Retry Level" button.
   - I died by moving into a hole, verifying that the level lost overlay displayed correctly and the defeat sound effect played.
   - I restarted Level 2 using the "Retry Level" button.
   - I completed Level 2, verifying that the level completion overlay displayed correctly and the victory sound effect played, also that the "Next Level" button was disabled and showed "No More Levels".

3. **Menu Bar Functionality**
   - I tested the "Start Level 1" and "Start Level 2" menu items and keyboard shortcuts, verifying that they worked correctly.
   - I tested the "Save and Exit" functionality, verifying that the game saved correctly and returned to the main menu only when the game was not over.
   - I tested the "Resume Game" button, verifying that it loaded the most recent save correctly.
   - I tested the "Help" menu item, verifying that the help overlay displayed correctly and paused the game when accessed during gameplay.
   - I tested the "Exit" menu item, verifying that it sent the user back to the main menu.
   - I tested the "Pause" functionality, verifying that it worked correctly and paused/resumed the game as expected.
   - I tested that the "Load Game" button correctly send the user to the load menu.

4. **Overlay Functionality**
   - I tested the pause overlay, verifying that it displayed correctly and blocked input to the underlying game.
   - I tested the help overlay, verifying that it displayed correctly and paused the game when accessed during gameplay.
   - I tested the level won and lost overlays, verifying that they displayed correctly and handled level completion and failure as expected.
   - I checked that on a level end overlay, the user couldn't switch to the pause or help overlay.
   - I verified that saving was prevented when a level end overlay was shown.
   - I verified that the game state properly paused and resumed with the overlays.

5. **Sound Functionality**
   - I verified that the lobby music played correctly in the main menu and continued playing during menu navigation.
   - I verified that the game music played correctly during gameplay and switched back to lobby music when returning to the main menu.
   - I verified that the sound effects played correctly for player movement, collecting treasures, picking up keys, unlocking doors, moving onto info tiles, freezing/unfreezing on ice tiles, winning levels, and losing levels worked.
   - I verified that the enemy movement sound effect played correctly when the player was near an enemy and stopped when the player moved out of range.
   - I verified that no sound effects played when the game was paused.
   - I verified that no enemy sound effects played during recordings.
   - I verified that the enemy sound effect stopped when exiting the game.

6. **Load and Save Functionality**
   - I tested saving the game at various points and verified that the game state saved correctly.
   - I tested loading saved games from the load menu and verified that the game state loaded correctly.
   - I tested the "Resume Game" button to verify it loaded the most recent save correctly.
   - I verified that the save directory was created automatically if it didn't exist.
   - I tested saving a game on an ice and info tile to ensure the game state saved correctly in these scenarios.
   - I tested that you could delete saves from the load menu and that the "Resume Game" button updated correctly.
   - I tested that the "Resume Game" button was disabled when no saves existed and updated when saves were created or deleted.
   - I verified that the titles of saves in the load menu displayed correctly based on the level and timestamp.
   - I checked that the saves were sorted correctly in the load menu with the most recent save first.
   - I checked that paging worked correctly in the load menu when there were more than 4 saves and that if you deleted all the saves on one page it would go back a page if possible.

7. **Recording Functionality**
   - I verified that recordings started automatically when starting a level and stopped when the level ended.
   - I verified that recordings saved correctly and appeared in the replay menu.
   - I verified that the recording directory was created automatically if it didn't exist.
   - I checked that the recordings were sorted correctly in the replay menu with the most recent recording first.
   - I checked that paging worked correctly in the replay menu when there were more than 4 recordings and that if you deleted all the recordings on one page it would go back a page if possible.

8. **Key Rebindings**
   - I verified that you could only rebind movement keys to valid keys (letters, numbers, arrow keys).
   - I verified that you couldn't rebind movement keys to keys already used for other movement directions.
   - I made sure that if the user cancelled the rebind process (i.e. through exiting the menu) the key bindings remained unchanged.
   - I verified that the new key bindings worked correctly for player movement.
   - I verified that the old key bindings no longer worked for player movement.


