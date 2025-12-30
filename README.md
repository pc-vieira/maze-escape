## LDTS_T12G07 — Maze Escape

Maze Escape is a text-based maze puzzle game where the player must navigate through labyrinths, **collect all coins**, avoid hazards (**bombs** and **moving monsters**), and reach the **exit** before the **time limit** runs out. The game challenges the player’s spatial reasoning, planning, and risk management under time pressure.

The project includes a **main menu** and a **level selection menu**, allowing the player to choose between **four predefined maps** with different layouts and challenge. During gameplay, the player may **pause** and, upon winning or losing, an **end-game menu** displays the result and game statistics (time and coins).

This project was developed by Diogo Caleiro (up202407548@edu.fe.up.pt), Gonçalo Queirós (up202407377@edu.fe.up.pt) and Pedro Vieira (up202407613@edu.fe.up.pt) for LDTS 2025-26.


---

### IMPLEMENTED FEATURES

- **Connected Menus** — Main menu and level selection menu implemented using menu states.
- **Level Selection** — The player can choose between **four** different maze levels.
- **Player Movement** — The player moves with **WASD** or **arrow keys**, respecting walls and map boundaries.
- **Coin Collection** — Coins are collected by stepping on them; the **exit is only valid after collecting all coins**.
- **Bombs** — Stepping on a bomb tile causes immediate defeat.
- **Moving Monsters** — Monsters move through the maze; colliding with a monster results in defeat.
- **Timer / Time Limit** — Each level has a time limit; if time expires the player loses.
- **Informative UI**: Real-time display of remaining time, coins collected, and contextual game status messages.
- **Pause Menu** — The player can pause and resume the game, with time correctly paused/resumed.
- **End-Game Menu** — Victory/defeat screen with statistics (coins collected and elapsed time).

**Screenshots / GIFs (placeholders):**
### Main Menu
![Main Menu](docs/videos/main_menu.gif)

### Level Selection
![Level Selection](docs/videos/level_selector.gif)

### Gameplay
![Gameplay](docs/videos/gameplay.gif)

### Pause Menu
![Pause Menu](docs/images/pause_menu.png)

### Bomb Defeat
![Bomb Defeat](docs/videos/bomb_death.gif)

### Victory
![Victory](docs/videos/victory.gif)

---

### DESIGN

#### CLEAR SEPARATION OF GAME LOGIC, RENDERING AND INPUT

**Problem in Context.**  
As the project evolved (menus, monsters, timer, pause, end-game screens), mixing rendering code (Lanterna), input reading, and game rules would quickly lead to tightly coupled code that is difficult to maintain and especially hard to unit-test. We needed a structure that allowed new features to be added without constantly changing unrelated parts of the code.

**The Pattern.**  
We adopted the **Model–View–Controller (MVC)** architectural pattern to separate responsibilities:
- **Model** holds game state and rules, independent from Lanterna.
- **View** draws the current state and UI elements.
- **Controller** interprets input and coordinates updates.

This approach fits well because it isolates the Lanterna-specific code in the View and keeps the game rules testable.

**Implementation.**  
The separation is reflected in the package structure and class responsibilities:
- **Model:** `GameMap`, `GameState`, `Player`, `Monster`, `Position`
- **View:** `GameView`, `MenuView` (Lanterna rendering only)
- **Controller:** `GameController`, `MenuController`
- **Managers (logic helpers):** `PlayerManager`, `MonsterManager`, `TimeManager`

The Controller updates the Model (often delegating to a Manager) and then asks the View to render the updated state. The Model does not depend on Lanterna, enabling unit tests without a GUI.

![UML Diagram](docs/images/uml_final.png)

**Consequences.**
- **High testability**: most game logic is independent from Lanterna, allowing Mockito-based tests.
- **Lower coupling** between GUI code and rules, making refactors safer.
- **Easier evolution**: features like pause, timer, and monster movement were added with limited impact on unrelated modules.
- **Trade-off**: more classes and packages to manage, but clearer responsibilities.

---

#### THE MENU SHOULD CHANGE BEHAVIOR WITHOUT LARGE CONDITIONAL BLOCKS

**Problem in Context.**  
The game has multiple menu screens (start menu, level selection). Implementing these screens with a single controller using `if/switch` conditions would lead to long conditional chains and would make it harder to add new menus later.

**The Pattern.**  
We applied the **State** pattern. Each menu screen is represented by a different state object that encapsulates its own input handling and transitions.

**Implementation.**
- `MenuState` defines the common operation for menu behavior.
- `StartMenuState` implements the start menu (start/quit).
- `LevelSelectState` implements level selection and cancellation.
- `MenuController` holds the current `MenuState` and delegates updates to it, switching states when needed.

**Consequences.**
- Menu behavior becomes **explicit** (each screen is a class).
- Removes complex conditionals from the controller.
- Adding new menus becomes straightforward (create a new state).
- Introduces additional classes, but keeps the design clean and extensible.

---

#### COMPLEX GAME RULES SHOULD NOT BLOAT THE CONTROLLERS

**Problem in Context.**  
Player interactions (walls, coins, bombs, exit rules, monster collisions) and game timing (pause/resume, time limits) add significant complexity. If all this logic stayed inside the controllers, controllers would become long, hard to read, and hard to test.

**The Pattern / Approach.**  
We introduced a **Manager layer** (SRP-driven decomposition) to encapsulate specific pieces of game logic:
- **PlayerManager** — movement rules and tile interactions (coins, bombs, exit conditions).
- **MonsterManager** — monster spawning, movement scheduling, and collision checks.
- **TimeManager** — time tracking and pause/resume support.

**Implementation.**  
Controllers orchestrate the game loop, while Managers implement the detailed rules. This allows managers to be unit-tested in isolation using Mockito.

**Consequences.**
- Controllers remain focused on orchestration and state transitions.
- Game rules are centralized in dedicated classes and easier to maintain.
- Tests become more direct and less dependent on Lanterna.

---

#### KNOWN CODE SMELLS

- **Exceptions used for control flow**  
  Some gameplay outcomes (e.g., bomb trigger, victory conditions) are propagated using exceptions, which can reduce clarity.

- **Hard-coded maps**  
  The four levels are embedded in code, which makes content creation less flexible.

- **Time-based logic and tests**  
  Timing uses real time and `Thread.sleep()`. This can reduce determinism and make some tests sensitive to execution environment.

- **“Manager” naming/generalization**  
  While the manager layer improves separation, some managers still bundle multiple responsibilities and could be further decomposed (e.g., movement vs. interactions).

---

### TESTING

Unit tests were implemented for the main components of the project:

- **Model:** `Position`, `Player`, `GameMap`, `GameState`
- **Managers:** `PlayerManager`, `MonsterManager`, `TimeManager`
- **Menus / Flow:** `StartMenuState`, `LevelSelectState`, `MenuController` flow tests

Mockito was used to mock dependencies (e.g., maps, players, view ports) in order to isolate logic and ensure deterministic tests.

#### Screenshot of coverage report
![Coverage](docs/images/test_coverage.png)

#### Mutation testing (PIT)

Mutation testing was performed using **PIT** to evaluate the robustness of the test suite beyond traditional line coverage.

In the final execution, the following results were obtained:

- **352** mutations generated
- **95** mutations killed
- **71%** test strength on covered code

Although the global mutation coverage is relatively low, this is expected since the **Lanterna-based UI layer** is intentionally excluded from unit testing.  
The **model** and **manager** packages present significantly higher mutation coverage and test strength, validating the effectiveness of the tests for the core game logic.

![PIT Mutation Report](docs/images/pit_test_coverage_report.png)

**Full mutation testing report:**  
`build/reports/pitest/index.html`

---

## SELF-EVALUATION

The group worked collaboratively, contributing equally.
This project strengthened our Java skills, understanding of design principles, and teamwork.

- **Diogo Caleiro:** 33.3%
- **Gonçalo Queirós:** 33.3%
- **Pedro Vieira:** 33.3%

---