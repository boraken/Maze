package edu.maze.model;

/**
 * Лабиринт с «тонкими стенками».
 *
 * <p>Хранит две булевых матрицы: правые ({@code rightWalls}) и нижние
 * ({@code bottomWalls}) стены. Внешние границы — всегда стены.
 * Максимальный размер: 50×50.</p>
 *
 * @see edu.maze.generator.EllerMazeGenerator
 * @see edu.maze.solver.BfsSolver
 */
public class Maze {

  private final int rows;
  private final int cols;

  /** {@code rightWalls[i][j] == true} — стена справа от ячейки (i, j). */
  private final boolean[][] rightWalls;

  /** {@code bottomWalls[i][j] == true} — стена снизу от ячейки (i, j). */
  private final boolean[][] bottomWalls;

  /**
   * Создаёт пустой лабиринт (без стен).
   *
   * @param rows строки (1..50)
   * @param cols столбцы (1..50)
   * @throws IllegalArgumentException если размеры вне диапазона
   */
  public Maze(int rows, int cols) {
    if (rows < 1 || rows > 50 || cols < 1 || cols > 50) {
      throw new IllegalArgumentException(
          "Размеры лабиринта должны быть от 1 до 50. Получено: " + rows + "x" + cols);
    }
    this.rows = rows;
    this.cols = cols;
    this.rightWalls = new boolean[rows][cols];
    this.bottomWalls = new boolean[rows][cols];
  }

  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  public boolean hasRightWall(int row, int col) {
    return rightWalls[row][col];
  }

  public boolean hasBottomWall(int row, int col) {
    return bottomWalls[row][col];
  }

  public void setRightWall(int row, int col, boolean wall) {
    rightWalls[row][col] = wall;
  }

  public void setBottomWall(int row, int col, boolean wall) {
    bottomWalls[row][col] = wall;
  }

  /**
   * Проверяет возможность перехода между соседними ячейками.
   *
   * <p>Предполагает, что обе координаты внутри лабиринта.
   * Вызывающий код должен предварительно проверить {@link #isInBounds}.</p>
   *
   * @return {@code true}, если между ячейками нет стены
   */
  public boolean canMove(int r1, int c1, int r2, int c2) {
    int dr = r2 - r1;
    int dc = c2 - c1;

    if (dr == 0 && dc == 1) {
      return !rightWalls[r1][c1];
    }
    if (dr == 0 && dc == -1) {
      return !rightWalls[r1][c1 - 1];
    }
    if (dr == 1 && dc == 0) {
      return !bottomWalls[r1][c1];
    }
    if (dr == -1 && dc == 0) {
      return !bottomWalls[r1 - 1][c1];
    }
    return false;
  }

  /**
   * Проверяет, находится ли ячейка внутри лабиринта.
   *
   * @return {@code true}, если координаты валидны
   */
  public boolean isInBounds(int row, int col) {
    return row >= 0 && row < rows && col >= 0 && col < cols;
  }
}
