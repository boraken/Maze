package edu.maze.generator;

import edu.maze.model.Maze;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

/** Тесты генератора лабиринтов по алгоритму Эллера. */
class EllerMazeGeneratorTest {

  @ParameterizedTest
  @CsvSource({"1,1", "5,5", "10,10", "20,20", "50,50", "3,7", "7,3"})
  void testGeneratedMazeHasCorrectSize(int rows, int cols) {
    Maze maze = new EllerMazeGenerator().generate(rows, cols);
    assertEquals(rows, maze.getRows());
    assertEquals(cols, maze.getCols());
  }

  @Test
  void testRightBorderWalls() {
    Maze maze = new EllerMazeGenerator().generate(10, 10);
    for (int i = 0; i < maze.getRows(); i++) {
      assertTrue(maze.hasRightWall(i, maze.getCols() - 1),
          "Правая граница должна быть стеной, строка " + i);
    }
  }

  @Test
  void testBottomBorderWalls() {
    Maze maze = new EllerMazeGenerator().generate(10, 10);
    for (int j = 0; j < maze.getCols(); j++) {
      assertTrue(maze.hasBottomWall(maze.getRows() - 1, j),
          "Нижняя граница должна быть стеной, столбец " + j);
    }
  }

  /** Связность: BFS из (0,0) достигает все N×M ячеек. */
  @ParameterizedTest
  @CsvSource({"5,5", "10,10", "15,15", "20,20", "3,7"})
  void testMazeIsConnected(int rows, int cols) {
    Maze maze = new EllerMazeGenerator().generate(rows, cols);

    boolean[][] visited = new boolean[rows][cols];
    Queue<int[]> queue = new LinkedList<>();
    queue.offer(new int[]{0, 0});
    visited[0][0] = true;
    int visitedCount = 1;

    int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    while (!queue.isEmpty()) {
      int[] cell = queue.poll();
      for (int[] d : dirs) {
        int nr = cell[0] + d[0];
        int nc = cell[1] + d[1];
        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols
            && !visited[nr][nc]
            && maze.canMove(cell[0], cell[1], nr, nc)) {
          visited[nr][nc] = true;
          visitedCount++;
          queue.offer(new int[]{nr, nc});
        }
      }
    }

    assertEquals(rows * cols, visitedCount, "Все ячейки должны быть достижимы");
  }

  /** Отсутствие петель: рёбер = вершин − 1 (свойство дерева). */
  @ParameterizedTest
  @CsvSource({"5,5", "10,10", "15,15", "3,7"})
  void testMazeHasNoLoops(int rows, int cols) {
    Maze maze = new EllerMazeGenerator().generate(rows, cols);

    int edgeCount = 0;
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols - 1; j++) {
        if (!maze.hasRightWall(i, j)) edgeCount++;
      }
    }
    for (int i = 0; i < rows - 1; i++) {
      for (int j = 0; j < cols; j++) {
        if (!maze.hasBottomWall(i, j)) edgeCount++;
      }
    }

    assertEquals(rows * cols - 1, edgeCount,
        "Количество проходов = rows*cols − 1 для дерева");
  }

  @Test
  void testReproducibilityWithSameSeed() {
    long seed = 42;
    Maze maze1 = new EllerMazeGenerator(new Random(seed)).generate(10, 10);
    Maze maze2 = new EllerMazeGenerator(new Random(seed)).generate(10, 10);

    for (int i = 0; i < 10; i++) {
      for (int j = 0; j < 10; j++) {
        assertEquals(maze1.hasRightWall(i, j), maze2.hasRightWall(i, j));
        assertEquals(maze1.hasBottomWall(i, j), maze2.hasBottomWall(i, j));
      }
    }
  }

  @Test
  void testSingleCellMaze() {
    Maze maze = new EllerMazeGenerator().generate(1, 1);
    assertTrue(maze.hasRightWall(0, 0));
    assertTrue(maze.hasBottomWall(0, 0));
  }

  @Test
  void testSingleRowMaze() {
    Maze maze = new EllerMazeGenerator().generate(1, 10);
    for (int j = 0; j < 9; j++) {
      assertFalse(maze.hasRightWall(0, j),
          "Однострочный лабиринт: нет внутренних правых стен");
    }
  }

  @Test
  void testSingleColumnMaze() {
    Maze maze = new EllerMazeGenerator().generate(10, 1);
    for (int i = 0; i < 9; i++) {
      assertFalse(maze.hasBottomWall(i, 0),
          "Одностолбцовый лабиринт: нет внутренних нижних стен");
    }
  }

  @Test
  void testMazeInvalidSize() {
    assertThrows(IllegalArgumentException.class, () -> new Maze(0, 5));
    assertThrows(IllegalArgumentException.class, () -> new Maze(5, 0));
    assertThrows(IllegalArgumentException.class, () -> new Maze(51, 10));
    assertThrows(IllegalArgumentException.class, () -> new Maze(10, 51));
    assertThrows(IllegalArgumentException.class, () -> new Maze(-1, 10));
  }
}
