## LDTS_T12G07 - Maze Escape

*Maze Escape* is a maze-based puzzle game where the player must navigate through complex labyrinths, collect all the coins, avoid traps, and reach the exit.  
Each playthrough randomly selects one of several predefined maps, creating variety while maintaining a consistent challenge.

This project was developed by Diogo Caleiro (up202407548@edu.fe.up.pt), Gonçalo Queirós (up202407377@edu.fe.up.pt) and Pedro Vieira (up202407613@edu.fe.up.pt) for LDTS 2025-26.

### Implemented Features

- **Player movement** - The player can move using WASD or the arrow keys.
- **Random map selection** - At the start of each game, one of our 4 predefined maps is randomly chosen.
- **Bombs** - Stepping on a bomb immediately ends the game in defeat.
- **Game over / Victory messages** - Clear messages displayed for winning or losing.

  ![Bomb Animation](docs/videos/Bomb.gif)

- **Coin collection** - The player collects coins when stepping onto coin tiles, decreasing the remaining coin count.
- **Exit detection** - The player wins upon reaching the exit tile *after collecting all coins*.

  ![Victory Animation](docs/videos/victory.gif)

### Planned Features

- **New maps with difficulty variations** - Additional maps will be created, each designed with different layouts and difficulty levels to provide more variety and challenge.
- **Multiple levels with varying difficulties** -  The game will feature several levels, each with increasing difficulty.  
- **Moving enemies** -  Enemies will be added that move around the map, creating additional challenges for the player.  
- **Timer / Level time limit** -  Each level will have a maximum time to complete the map, adding a challenge and urgency to the gameplay.
- **Coin counter** - The UI will display the number of coins collected and the number remaining.  
- **Main menu with difficulty selection** - Players will be able to choose the game difficulty from the main menu.  
- **Pause menu** - The game will include a pause menu allowing players to pause and resume gameplay.  
- **End-of-Game Menu** - Shows total level time and allows the player to return to the main menu or exit the game.
- **Enhanced User Interface** - A more intuitive and visually appealing interface

---

## DESIGN

## UML Diagram

![UML_Diagram](docs/images/UML_Intermediate.png)

### MVC - Model, View, Controller

#### Problem in Context
As the game evolved, the project required a clear structure to avoid code becoming tangled and increasingly difficult to maintain. Without a well-defined architecture, issues such as duplicated logic, tightly coupled classes, and difficulty in testing quickly arise.
A structured separation was necessary to ensure readability, modularity, and future expansion.

#### The Pattern
The Model-View-Controller (MVC) architectural pattern was adopted to clearly separate data, rendering, and logic.
This pattern cleanly separates data (Model), rendering (View), and game logic (Controller), improving modularity and testability.

#### Implementation
The MVC structure is reflected in the project's package organization:
- **Model**: Contains `GameMap`, `Player` and `Position`, responsible for storing game state.
- **View**: Contains `GameView`, responsible for drawing the map, player, and messages using Lanterna.  
- **Controller**: Contains `GameController`, responsible for interpreting input and updating the model.

#### Consequences
- The codebase becomes cleaner and easier to maintain.
- Tests can mock the View and Map independently  
- It improves code reuse, allowing different views or new input systems without changing the Model.
- New planned features (menus, multiple levels, enemies) can be inserted more easily thanks to the clear separation of responsibilities.


### Input Handling Decoupled From Game Logic

#### Problem in Context
User input needed to be handled in a way that separates reading keystrokes from game logic.
Without this separation, the code would be harder to test and extend with new features like menus or timers.

#### The Pattern
We follow a **Controller-based** input handling approach.
The Controller interprets user input and decides how to update the Model and View.

#### Implementation
- `GameController.start()` polls for input using `screen.pollInput()`.
- `GameController.handleInput()` interprets keystrokes (WASD, arrow keys, Escape, EOF) and calls `movePlayer()` accordingly.
- `movePlayer()` updates the player position, handles collisions, coin collection, bombs, and exit detection.
- Only the Controller modifies the Model (`Player`) or triggers View updates (`GameView`).

#### Consequences
- Input handling is fully separated from game logic
- Easier to test Controller independently
- Supports multiple input methods (WASD, arrows) and game exit commands
- Simplifies addition of future features like pause menus or timers


### Game Loop Structure

#### Problem in Context
Mixing rendering, input, and logic in a single loop can make the code tangled and hard to maintain.

#### The Pattern
We implemented a **game loop inside the Controller** that orchestrates input handling, model updates, and view rendering in a structured way.

#### Implementation
- `GameController.start()` runs the main loop
- Calls `view.render()` after each input handling step
- Includes a small delay (`Thread.sleep(50)`) to control loop speed

#### Consequences
- Game logic is centralized in the Controller
- Rendering is separated and can be changed independently
- Easier to integrate timers, multiple levels, or pause functionality

---

## KNOWN CODE SMELLS

- **Long methods in GameController**  
  Some methods, especially `movePlayer()`, handle multiple responsibilities like movement, collision detection, coin collection, bomb handling, and win/loss logic.
  These should ideally be split into smaller helper methods to improve readability and maintainability.

- **Game loop inside GameView**  
  Mixing rendering with loop control makes the View less reusable.  
  Ideally, the Controller should run the main loop.

- **Sleep-based timing**
  Using `Thread.sleep()` in the game loop and end-game messages can make timing less precise and harder to test.
  A proper timing mechanism would improve control over game speed and level timers.

---

## TESTING

- **Unit tests implemented for:**
    - `Player`
    - `Position`
    - `GameMap`
    - `GameController` using Mockito to isolate the `GameView`

- **Test Coverage**

![Test Coverage](docs/images/testCoverage.png)

---

## SELF-EVALUATION

The group worked collaboratively, contributing equally.
This project strengthened our Java skills, understanding of design principles, and teamwork.

- **Diogo Caleiro:** 33.3%
- **Gonçalo Queirós:** 33.3%
- **Pedro Vieira:** 33.3%

---
