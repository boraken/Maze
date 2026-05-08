package edu.maze.io;

import edu.maze.model.Cave;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.StringReader;
import java.util.StringTokenizer;

/**
 * Чтение и запись пещер.
 *
 * <p>Формат: строки столбцы, затем матрица 0/1
 * (1 = живая/стена, 0 = мёртвая/проход).</p>
 */
public class CaveFileHandler {

  /** Загружает пещеру из файла. */
  public static Cave load(String filePath) throws IOException {
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      return readFromReader(reader);
    }
  }

  /** Парсит пещеру из строки (для REST API). */
  public static Cave fromString(String text) throws IOException {
    try (BufferedReader reader = new BufferedReader(new StringReader(text))) {
      return readFromReader(reader);
    }
  }

  private static Cave readFromReader(BufferedReader reader) throws IOException {
    String sizeLine = reader.readLine();
    if (sizeLine == null || sizeLine.trim().isEmpty()) {
      throw new IOException("Пустой ввод");
    }
    StringTokenizer st = new StringTokenizer(sizeLine.trim());
    int rows = Integer.parseInt(st.nextToken());
    int cols = Integer.parseInt(st.nextToken());

    Cave cave = new Cave(rows, cols);

    for (int i = 0; i < rows; i++) {
      String line = reader.readLine();
      if (line == null) {
        throw new IOException("Неожиданный конец файла на строке " + i);
      }
      st = new StringTokenizer(line.trim());
      for (int j = 0; j < cols; j++) {
        cave.setAlive(i, j, Integer.parseInt(st.nextToken()) == 1);
      }
    }

    return cave;
  }

  /** Сериализует пещеру в текстовый формат. */
  public static String toText(Cave cave) {
    int rows = cave.getRows();
    int cols = cave.getCols();
    StringBuilder sb = new StringBuilder();
    sb.append(rows).append(' ').append(cols).append('\n');
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        if (j > 0) sb.append(' ');
        sb.append(cave.isAlive(i, j) ? 1 : 0);
      }
      sb.append('\n');
    }
    return sb.toString();
  }

  /** Сохраняет пещеру в файл (делегирует в {@link #toText}). */
  public static void save(Cave cave, String filePath) throws IOException {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
      writer.write(toText(cave));
    }
  }
}
