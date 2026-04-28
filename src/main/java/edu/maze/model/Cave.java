package edu.maze.model;

/**
 * Пещера для клеточного автомата.
 *
 * <p>Двумерная сетка, где каждая клетка — «живая» (стена) или «мёртвая» (проход).
 * Эволюция по правилам рождения/смерти на основе количества живых соседей.
 * Клетки за границей считаются живыми. Максимальный размер: 50×50.</p>
 *
 * @see edu.maze.generator.CaveGenerator
 */
public class Cave {

  private final int rows;
  private final int cols;

  /** Сетка: {@code true} = живая (стена), {@code false} = мёртвая (проход). */
  private boolean[][] grid;

  /**
   * Создаёт пустую пещеру (все клетки мёртвые).
   *
   * @param rows строки (1..50)
   * @param cols столбцы (1..50)
   * @throws IllegalArgumentException если размеры вне диапазона
   */
  public Cave(int rows, int cols) {
    if (rows < 1 || rows > 50 || cols < 1 || cols > 50) {
      throw new IllegalArgumentException(
          "Размеры пещеры должны быть от 1 до 50. Получено: " + rows + "x" + cols);
    }
    this.rows = rows;
    this.cols = cols;
    this.grid = new boolean[rows][cols];
  }

  /**
   * Создаёт пещеру из готовой сетки (защитная копия).
   *
   * @param grid двумерный массив состояний
   * @throws IllegalArgumentException если размеры вне диапазона
   */
  public Cave(boolean[][] grid) {
    if (grid.length < 1 || grid.length > 50
        || grid[0].length < 1 || grid[0].length > 50) {
      throw new IllegalArgumentException(
          "Размеры пещеры должны быть от 1 до 50. Получено: "
              + grid.length + "x" + grid[0].length);
    }
    this.rows = grid.length;
    this.cols = grid[0].length;
    this.grid = deepCopy(grid);
  }

  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  public boolean isAlive(int row, int col) {
    return grid[row][col];
  }

  public void setAlive(int row, int col, boolean alive) {
    grid[row][col] = alive;
  }

  /**
   * Выполняет один шаг клеточного автомата.
   *
   * <p>Новое состояние вычисляется на основе снимка текущего,
   * чтобы обновлённые клетки не влияли на подсчёт соседей.</p>
   *
   * @param birthLimit предел рождения (0..7): мёртвая клетка оживает,
   *                   если живых соседей {@literal >} birthLimit
   * @param deathLimit предел смерти (0..7): живая клетка умирает,
   *                   если живых соседей {@literal <} deathLimit
   * @return {@code true}, если хотя бы одна клетка изменилась
   * @throws IllegalArgumentException если пределы вне диапазона 0..7
   */
  public boolean step(int birthLimit, int deathLimit) {
    if (birthLimit < 0 || birthLimit > 7 || deathLimit < 0 || deathLimit > 7) {
      throw new IllegalArgumentException(
          "Пределы рождения и смерти должны быть от 0 до 7. "
              + "Получено: birth=" + birthLimit + ", death=" + deathLimit);
    }

    boolean[][] newGrid = new boolean[rows][cols];
    boolean changed = false;

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        int aliveNeighbors = countAliveNeighbors(i, j);

        if (grid[i][j]) {
          newGrid[i][j] = aliveNeighbors >= deathLimit;
        } else {
          newGrid[i][j] = aliveNeighbors > birthLimit;
        }

        if (newGrid[i][j] != grid[i][j]) {
          changed = true;
        }
      }
    }

    this.grid = newGrid;
    return changed;
  }

  /**
   * Подсчёт живых соседей (8 направлений).
   * Клетки за границей считаются живыми.
   */
  private int countAliveNeighbors(int row, int col) {
    int count = 0;
    for (int dr = -1; dr <= 1; dr++) {
      for (int dc = -1; dc <= 1; dc++) {
        if (dr == 0 && dc == 0) {
          continue;
        }
        int nr = row + dr;
        int nc = col + dc;
        if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
          count++;
        } else if (grid[nr][nc]) {
          count++;
        }
      }
    }
    return count;
  }

  private boolean[][] deepCopy(boolean[][] source) {
    boolean[][] copy = new boolean[source.length][];
    for (int i = 0; i < source.length; i++) {
      copy[i] = source[i].clone();
    }
    return copy;
  }
}
