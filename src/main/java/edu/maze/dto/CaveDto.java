package edu.maze.dto;

import edu.maze.model.Cave;

/**
 * DTO пещеры для JSON-обмена.
 *
 * <p>Сетка: {@code int[][]} (1 = стена, 0 = проход).</p>
 */
public class CaveDto {

  private int rows;
  private int cols;
  private int[][] grid;

  public CaveDto() {
  }

  /** Создаёт DTO из доменной модели. */
  public static CaveDto fromModel(Cave cave) {
    CaveDto dto = new CaveDto();
    dto.rows = cave.getRows();
    dto.cols = cave.getCols();
    dto.grid = new int[dto.rows][dto.cols];
    for (int i = 0; i < dto.rows; i++) {
      for (int j = 0; j < dto.cols; j++) {
        dto.grid[i][j] = cave.isAlive(i, j) ? 1 : 0;
      }
    }
    return dto;
  }

  /** Конвертирует DTO в доменную модель. */
  public Cave toModel() {
    boolean[][] boolGrid = new boolean[rows][cols];
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        boolGrid[i][j] = (grid[i][j] == 1);
      }
    }
    return new Cave(boolGrid);
  }

  public int getRows() { return rows; }
  public void setRows(int rows) { this.rows = rows; }
  public int getCols() { return cols; }
  public void setCols(int cols) { this.cols = cols; }
  public int[][] getGrid() { return grid; }
  public void setGrid(int[][] grid) { this.grid = grid; }
}
