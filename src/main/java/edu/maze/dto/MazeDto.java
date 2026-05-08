package edu.maze.dto;

import edu.maze.model.Maze;

/**
 * DTO лабиринта для JSON-обмена.
 *
 * <p>Хранит стены как {@code int[][]} (0/1) вместо {@code boolean[][]}.
 * Методы {@code fromModel()} / {@code toModel()} — конвертация
 * между DTO и доменной моделью.</p>
 */
public class MazeDto {

  private int rows;
  private int cols;
  private int[][] rightWalls;
  private int[][] bottomWalls;

  /** Конструктор без аргументов для Jackson. */
  public MazeDto() {
  }

  /** Создаёт DTO из доменной модели. */
  public static MazeDto fromModel(Maze maze) {
    MazeDto dto = new MazeDto();
    dto.rows = maze.getRows();
    dto.cols = maze.getCols();
    dto.rightWalls = new int[dto.rows][dto.cols];
    dto.bottomWalls = new int[dto.rows][dto.cols];

    for (int i = 0; i < dto.rows; i++) {
      for (int j = 0; j < dto.cols; j++) {
        dto.rightWalls[i][j] = maze.hasRightWall(i, j) ? 1 : 0;
        dto.bottomWalls[i][j] = maze.hasBottomWall(i, j) ? 1 : 0;
      }
    }
    return dto;
  }

  /** Конвертирует DTO в доменную модель. */
  public Maze toModel() {
    Maze maze = new Maze(rows, cols);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        maze.setRightWall(i, j, rightWalls[i][j] == 1);
        maze.setBottomWall(i, j, bottomWalls[i][j] == 1);
      }
    }
    return maze;
  }

  public int getRows() { return rows; }
  public void setRows(int rows) { this.rows = rows; }
  public int getCols() { return cols; }
  public void setCols(int cols) { this.cols = cols; }
  public int[][] getRightWalls() { return rightWalls; }
  public void setRightWalls(int[][] rightWalls) { this.rightWalls = rightWalls; }
  public int[][] getBottomWalls() { return bottomWalls; }
  public void setBottomWalls(int[][] bottomWalls) { this.bottomWalls = bottomWalls; }
}
