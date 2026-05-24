package edu.maze.solver;

import edu.maze.generator.EllerMazeGenerator;
import edu.maze.model.Maze;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/** Тесты BFS-решателя: корректность, валидность, оптимальность. */
class BfsSolverTest {

  /** Лабиринт 4×4 из спецификации. */
  private Maze createTestMaze() {
    Maze maze = new Maze(4, 4);
    int[][] right = {{0,0,0,1},{1,0,1,1},{0,1,0,1},{0,0,0,1}};
    int[][] bottom = {{1,0,1,0},{0,0,1,0},{1,1,0,1},{1,1,1,1}};
    for (int i = 0; i < 4; i++) {
      for (int j = 0; j < 4; j++) {
        maze.setRightWall(i, j, right[i][j] == 1);
        maze.setBottomWall(i, j, bottom[i][j] == 1);
      }
    }
    return maze;
  }

  @Test
  void testPathEndpoints() {
    List<int[]> path = new BfsSolver().solve(createTestMaze(), 0, 0, 3, 3);
    assertFalse(path.isEmpty());
    assertArrayEquals(new int[]{0, 0}, path.get(0));
    assertArrayEquals(new int[]{3, 3}, path.get(path.size() - 1));
  }

  @Test
  void testPathIsValid() {
    Maze maze = createTestMaze();
    List<int[]> path = new BfsSolver().solve(maze, 0, 0, 3, 3);
    for (int i = 0; i < path.size() - 1; i++) {
      int[] from = path.get(i);
      int[] to = path.get(i + 1);
      assertTrue(maze.canMove(from[0], from[1], to[0], to[1]),
          "Переход (" + from[0] + "," + from[1] + ")→(" + to[0] + "," + to[1] + ") невозможен");
      assertEquals(1, Math.abs(from[0] - to[0]) + Math.abs(from[1] - to[1]),
          "Ячейки должны быть соседними");
    }
  }

  @Test
  void testSameStartAndEnd() {
    List<int[]> path = new BfsSolver().solve(createTestMaze(), 2, 2, 2, 2);
    assertEquals(1, path.size());
    assertArrayEquals(new int[]{2, 2}, path.get(0));
  }

  @Test
  void testInvalidCoordinates() {
    BfsSolver solver = new BfsSolver();
    Maze maze = createTestMaze();
    assertTrue(solver.solve(maze, -1, 0, 3, 3).isEmpty());
    assertTrue(solver.solve(maze, 0, 0, 100, 100).isEmpty());
  }

  @ParameterizedTest
  @CsvSource({"5,5", "10,10", "20,20"})
  void testSolveRandomMaze(int rows, int cols) {
    Maze maze = new EllerMazeGenerator().generate(rows, cols);
    List<int[]> path = new BfsSolver().solve(maze, 0, 0, rows - 1, cols - 1);
    assertFalse(path.isEmpty(), "Идеальный лабиринт: путь существует");
    for (int i = 0; i < path.size() - 1; i++) {
      int[] from = path.get(i);
      int[] to = path.get(i + 1);
      assertTrue(maze.canMove(from[0], from[1], to[0], to[1]));
    }
  }

  /** Открытая сетка 3×3: кратчайший путь (0,0)→(2,2) = 5 ячеек. */
  @Test
  void testShortestPath() {
    Maze maze = new Maze(3, 3);
    for (int i = 0; i < 3; i++) {
      maze.setRightWall(i, 2, true);
      maze.setBottomWall(2, i, true);
    }
    List<int[]> path = new BfsSolver().solve(maze, 0, 0, 2, 2);
    assertEquals(5, path.size(), "Манхэттенское расстояние + 1");
  }

  /** Все пары связаны в идеальном лабиринте 5×5. */
  @Test
  void testAllPairsConnected() {
    Maze maze = new EllerMazeGenerator().generate(5, 5);
    BfsSolver solver = new BfsSolver();
    for (int sr = 0; sr < 5; sr++) {
      for (int sc = 0; sc < 5; sc++) {
        for (int er = 0; er < 5; er++) {
          for (int ec = 0; ec < 5; ec++) {
            assertFalse(solver.solve(maze, sr, sc, er, ec).isEmpty(),
                "Путь (" + sr + "," + sc + ")→(" + er + "," + ec + ") должен существовать");
          }
        }
      }
    }
  }
}
