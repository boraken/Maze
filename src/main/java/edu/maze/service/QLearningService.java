package edu.maze.service;

import edu.maze.model.Maze;
import edu.maze.solver.QLearningAgent;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Сервис кеширования Q-Learning агента (синглтон).
 *
 * <p>Кеш инвалидируется при смене лабиринта (по хешу стен), цели
 * или принудительном запросе ({@code force=true}). Потокобезопасный.</p>
 */
@Service
public class QLearningService {

  private QLearningAgent cachedAgent;
  private Maze cachedMaze;
  /** Хеш стен — для определения смены лабиринта (ссылка каждый раз новая из JSON). */
  private String cachedMazeHash;
  private int cachedGoalRow = -1;
  private int cachedGoalCol = -1;

  /**
   * Инициализирует агента с проверкой кеша и autoTune.
   *
   * @param maze          лабиринт
   * @param goalRow       строка цели (0-индексация)
   * @param goalCol       столбец цели
   * @param force         {@code true} — принудительное переобучение
   * @param totalEpisodes планируемое число эпизодов (для autoTune; 0 = дефолты)
   * @return {@code true}, если агент создан заново
   */
  public synchronized boolean initTraining(Maze maze, int goalRow, int goalCol,
                                            boolean force, int totalEpisodes) {
    if (!maze.isInBounds(goalRow, goalCol)) {
      throw new IllegalArgumentException(
          "Цель (" + goalRow + "," + goalCol + ") вне границ лабиринта "
              + maze.getRows() + "x" + maze.getCols());
    }

    String newHash = computeMazeHash(maze);

    if (!force
        && cachedAgent != null
        && newHash.equals(cachedMazeHash)
        && goalRow == cachedGoalRow
        && goalCol == cachedGoalCol) {
      return false;
    }

    cachedAgent = new QLearningAgent(maze, goalRow, goalCol);
    if (totalEpisodes > 0) {
      cachedAgent.autoTune(totalEpisodes);
    }

    cachedMaze = maze;
    cachedMazeHash = newHash;
    cachedGoalRow = goalRow;
    cachedGoalCol = goalCol;
    return true;
  }

  /**
   * Обучает порцией эпизодов.
   *
   * @return снимок Q-таблицы для визуализации
   * @throws IllegalStateException если агент не инициализирован
   */
  public synchronized TrainingSnapshot trainBatch(int batchSize) {
    if (cachedAgent == null) {
      throw new IllegalStateException("Агент не инициализирован. Вызовите initTraining().");
    }

    cachedAgent.trainBatch(batchSize);

    return new TrainingSnapshot(
        cachedAgent.getMaxQValues(),
        cachedAgent.getBestActions(),
        cachedAgent.getTotalEpisodesTrained(),
        cachedAgent.getEpsilon()
    );
  }

  public synchronized boolean isTrained() {
    return cachedAgent != null;
  }

  public synchronized int getCachedGoalRow() {
    return cachedGoalRow;
  }

  public synchronized int getCachedGoalCol() {
    return cachedGoalCol;
  }

  /**
   * Путь из кешированного агента (без переобучения).
   *
   * @throws IllegalStateException если агент не обучен
   * @throws IllegalArgumentException если старт вне лабиринта
   */
  public synchronized List<int[]> getPath(int startRow, int startCol) {
    if (cachedAgent == null || cachedMaze == null) {
      throw new IllegalStateException("Агент не обучен.");
    }
    if (!cachedMaze.isInBounds(startRow, startCol)) {
      throw new IllegalArgumentException(
          "Старт (" + startRow + "," + startCol + ") вне границ лабиринта "
              + cachedMaze.getRows() + "x" + cachedMaze.getCols());
    }
    return cachedAgent.getPath(startRow, startCol);
  }

  /** Строковый хеш стен для сравнения лабиринтов. */
  private String computeMazeHash(Maze maze) {
    int rows = maze.getRows();
    int cols = maze.getCols();
    StringBuilder sb = new StringBuilder(rows * cols * 2 + 10);
    sb.append(rows).append('x').append(cols).append(':');
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        sb.append(maze.hasRightWall(i, j) ? '1' : '0');
        sb.append(maze.hasBottomWall(i, j) ? '1' : '0');
      }
    }
    return sb.toString();
  }

  /** Снимок состояния обучения для передачи через REST API. */
  public record TrainingSnapshot(
      double[][] maxQValues,
      int[][] bestActions,
      int episodesTrained,
      double epsilon
  ) {}
}
