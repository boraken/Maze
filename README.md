# Maze & Cave

Maze generation and solving, cave generation via cellular automaton, and a
reinforcement-learning agent trained with Q-Learning.

**Java 17 · Swing GUI · Spring Boot 3.3 · JUnit 5 · Gradle Kotlin DSL**

---

## Table of Contents

1. [Quick Start](#quick-start)
2. [Project Structure](#project-structure)
3. [Architecture](#architecture)
4. [Modules](#modules)
5. [REST API](#rest-api)
6. [File Format](#file-format)
7. [Testing](#testing)
8. [Building](#building)
9. [License](#license)

---

## Quick Start

### Requirements

- **Java 17+** — check with `java --version`
- **Gradle 9.6+**, or just use the bundled `./gradlew` wrapper
- **Make** (optional, only needed for the Swing desktop build)

### Spring Boot (web)

```bash
./gradlew bootRun
```

Then open **http://localhost:8080**.

### Swing (desktop)

```bash
make all
java -jar build/maze.jar
```

---

## Project Structure

```
Maze/
├── Makefile                        Swing build + Gradle web wrappers
├── build.gradle.kts                Gradle Kotlin DSL, Spring Boot 3.3
├── settings.gradle.kts             Project name
├── gradle/wrapper/                 Gradle Wrapper 9.6
│
└── src/
    ├── main/
    │   ├── java/edu/maze/
    │   │   ├── MazeApplication.java        Spring Boot entry point
    │   │   ├── model/                      Domain models (Maze, Cave)
    │   │   ├── generator/                  Generators (Eller, cellular automaton)
    │   │   ├── solver/                     Solvers (BFS, Q-Learning)
    │   │   ├── io/                         File input/output
    │   │   ├── controller/                 REST controllers
    │   │   ├── service/                    Services (Q-Learning cache)
    │   │   ├── dto/                         Data Transfer Objects
    │   │   └── gui/                         Swing GUI
    │   └── resources/
    │       ├── application.properties      Spring Boot configuration
    │       └── static/index.html           Single-page frontend
    │
    └── test/java/edu/maze/
        ├── generator/                      Generator tests
        └── solver/                         Solver tests
```

---

## Architecture

Two front ends (Swing, Spring Boot) share a common core:

```
                    ┌─ Swing GUI (MainFrame, MazePanel, CavePanel)
  model/            │   Direct Java calls.
  generator/   ◄────┤
  solver/           │
  io/               └─ Spring Boot (Controller → Service → model)
                        REST API ↔ JSON ↔ index.html (SPA)
```

- **DRY** — parsing and serialization live in `io/`; controllers are thin wrappers.
- **DTO layer** — `Maze (boolean[][])` ↔ `MazeDto (int[][])` ↔ JSON.
- **Q-Learning caching** — training is triggered explicitly. The cache is
  invalidated when the maze changes. Changing the start cell does not require
  retraining; changing the goal cell does.

---

## Modules

### Maze

- **Maze** — thin-wall model: `rightWalls[][]`, `bottomWalls[][]`, `canMove()`.
- **EllerMazeGenerator** — generates a perfect maze (connected, no loops).
  O(N·M) time, O(M) memory.
- **BfsSolver** — shortest path. O(N·M).
- **QLearningAgent** — reinforcement learning with adaptive hyperparameters
  via `autoTune()`.

### Cave

- **Cave** — cellular automaton with birth/death rules.
- **CaveGenerator** — random initialization with a configurable probability.

### Q-Learning: Adaptive Parameters

`autoTune(totalEpisodes)` derives γ, rewardGoal, and ε-decay from the
condition `Q(farthest) > 0`:

```
cells      = rows × cols
γ          = 1 − 1/cells
rewardGoal = e × cells
ε-decay    = εmin^(1 / (0.8 × totalEpisodes))
```

---

## REST API

| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/maze/generate` | Generate a maze (Eller) |
| POST | `/api/maze/solve/bfs` | Shortest path (BFS) |
| POST | `/api/maze/qlearning/init` | Initialize Q-Learning |
| GET  | `/api/maze/qlearning/status` | Training status |
| POST | `/api/maze/qlearning/batch` | Train one batch |
| POST | `/api/maze/qlearning/path` | Path from a trained agent |
| POST | `/api/maze/parse` | Parse from text |
| POST | `/api/maze/serialize` | Serialize to text |
| POST | `/api/cave/generate` | Generate a cave |
| POST | `/api/cave/step` | Advance the automaton one step |
| POST | `/api/cave/parse` | Parse a cave |
| POST | `/api/cave/serialize` | Serialize a cave |

---

## File Format

### Maze

```
4 4
0 0 0 1       right-wall matrix
1 0 1 1
0 1 0 1
0 0 0 1
              blank separator line
1 0 1 0       bottom-wall matrix
0 0 1 0
1 1 0 1
1 1 1 1
```

First line is `rows cols`. Values are `0`/`1` (1 = wall present).

### Cave

```
10 10
0 1 0 1 0 0 1 1 0 0
...           1 = wall (alive), 0 = passage (dead)
```

---

## Testing

```bash
./gradlew test       # Spring Boot / Gradle
make tests           # Swing (JUnit 5 standalone)
```

- **EllerMazeGeneratorTest** (7) — sizes, boundaries, connectivity, no loops,
  reproducibility, edge cases.
- **BfsSolverTest** (6) — correctness, validity, optimality, full connectivity.
- **CaveGeneratorTest** (11) — automaton rules, stabilization, boundary conditions.
- **QLearningAgentTest** (16) — reachability, validity, multiple starts, adaptation.

---

## Building

### Spring Boot

```bash
./gradlew bootRun        # run (localhost:8080)
./gradlew build          # compile + test + JAR
./gradlew build -x test  # skip tests
./gradlew test           # tests only
./gradlew javadoc        # documentation
```

Makefile shortcuts: `make web`, `make web-build`, `make web-run`, `make web-test`.

### Swing (Makefile)

```bash
make all         # javac + JAR
make run         # build + launch desktop app
make tests       # JUnit 5
make dvi         # Javadoc (via Gradle)
make clean       # clean build artifacts
```

---

## License

Educational project. See source headers for details.
