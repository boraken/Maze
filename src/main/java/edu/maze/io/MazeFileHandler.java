package edu.maze.io;

import edu.maze.model.Maze;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.StringTokenizer;

/**
 * Чтение и запись лабиринтов.
 *
 * <p>Формат: строки столбцы, матрица правых стен, пустая строка,
 * матрица нижних стен. Значения 0/1.</p>
 *
 * <p>Парсинг — в единственном месте ({@code readFromReader}).
 * {@code load} и {@code fromString} делегируют туда.</p>
 */
public class MazeFileHandler {

  /** Загружает лабиринт из файла. */
  public static Maze load(String filePath) throws IOException {
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      return readFromReader(reader);
    }
  }

  /** Парсит лабиринт из строки (для REST API). */
  public static Maze fromString(String text) throws IOException {
    try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
      return readFromReader(reader);
    }
  }

  private static Maze readFromReader(BufferedReader reader) throws IOException {
    String sizeLine = reader.readLine();
    if (sizeLine == null || sizeLine.trim().isEmpty()) {
      throw new IOException("Пустой ввод или первая строка отсутствует");
    }

    StringTokenizer st = new StringTokenizer(sizeLine.trim());
    int rows = Integer.parseInt(st.nextToken());
    int cols = Integer.parseInt(st.nextToken());

    Maze maze = new Maze(rows, cols);
    readWallMatrix(reader, maze, rows, cols, true);
    readWallMatrix(reader, maze, rows, cols, false);
    return maze;
  }

  /** Читает матрицу стен, пропуская пустые строки-разделители перед первой строкой. */
  private static void readWallMatrix(
      BufferedReader reader, Maze maze, int rows, int cols, boolean isRight) throws IOException {
    for (int i = 0; i < rows; i++) {
      String line = reader.readLine();
      if (i == 0) {
        while (line != null && line.trim().isEmpty()) {
          line = reader.readLine();
        }
      }
      parseWallLine(line, maze, i, cols, isRight);
    }
  }

  private static void parseWallLine(
      String line, Maze maze, int row, int cols, boolean isRight) throws IOException {
    if (line == null) {
      throw new IOException("Неожиданный конец файла на строке " + row);
    }
    StringTokenizer st = new StringTokenizer(line.trim());
    for (int j = 0; j < cols; j++) {
      if (!st.hasMoreTokens()) {
        throw new IOException(
            "Недостаточно значений в строке " + row + ". Ожидалось " + cols);
      }
      int value = Integer.parseInt(st.nextToken());
      if (isRight) {
        maze.setRightWall(row, j, value == 1);
      } else {
        maze.setBottomWall(row, j, value == 1);
      }
    }
  }

  /** Сериализует лабиринт в текстовый формат. */
  public static String toText(Maze maze) {
    int rows = maze.getRows();
    int cols = maze.getCols();
    StringBuilder sb = new StringBuilder();

    sb.append(rows).append(' ').append(cols).append('\n');

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        if (j > 0) sb.append(' ');
        sb.append(maze.hasRightWall(i, j) ? 1 : 0);
      }
      sb.append('\n');
    }

    sb.append('\n');

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        if (j > 0) sb.append(' ');
        sb.append(maze.hasBottomWall(i, j) ? 1 : 0);
      }
      sb.append('\n');
    }

    return sb.toString();
  }

  /** Сохраняет лабиринт в файл (делегирует в {@link #toText}). */
  public static void save(Maze maze, String filePath) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
      writer.write(toText(maze));
    }
  }
}
