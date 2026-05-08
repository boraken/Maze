package edu.maze.dto;

import java.util.List;

/**
 * DTO для REST API — запросы и ответы.
 *
 * <p>Вложенные статические классы. Все содержат пустой конструктор
 * и геттеры/сеттеры для Jackson-сериализации.</p>
 */
public class ApiTypes {

  // === Запросы: лабиринт ===

  /** Генерация: {@code { rows, cols }}. */
  public static class GenerateRequest {
    private int rows;
    private int cols;
    public GenerateRequest() {}
    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }
    public int getCols() { return cols; }
    public void setCols(int cols) { this.cols = cols; }
  }

  /** Решение BFS: {@code { maze, startRow, startCol, endRow, endCol }}. Координаты 0-индексация. */
  public static class SolveRequest {
    private MazeDto maze;
    private int startRow;
    private int startCol;
    private int endRow;
    private int endCol;
    public SolveRequest() {}
    public MazeDto getMaze() { return maze; }
    public void setMaze(MazeDto maze) { this.maze = maze; }
    public int getStartRow() { return startRow; }
    public void setStartRow(int startRow) { this.startRow = startRow; }
    public int getStartCol() { return startCol; }
    public void setStartCol(int startCol) { this.startCol = startCol; }
    public int getEndRow() { return endRow; }
    public void setEndRow(int endRow) { this.endRow = endRow; }
    public int getEndCol() { return endCol; }
    public void setEndCol(int endCol) { this.endCol = endCol; }
  }

  /** Парсинг из текста: {@code { text }}. */
  public static class ParseRequest {
    private String text;
    public ParseRequest() {}
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
  }

  // === Запросы: пещера ===

  /** Генерация пещеры: {@code { rows, cols, initChance }}. */
  public static class CaveGenerateRequest {
    private int rows;
    private int cols;
    private double initChance = 0.45;
    public CaveGenerateRequest() {}
    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }
    public int getCols() { return cols; }
    public void setCols(int cols) { this.cols = cols; }
    public double getInitChance() { return initChance; }
    public void setInitChance(double initChance) { this.initChance = initChance; }
  }

  /** Шаг автомата: {@code { cave, birthLimit, deathLimit }}. */
  public static class CaveStepRequest {
    private CaveDto cave;
    private int birthLimit;
    private int deathLimit;
    public CaveStepRequest() {}
    public CaveDto getCave() { return cave; }
    public void setCave(CaveDto cave) { this.cave = cave; }
    public int getBirthLimit() { return birthLimit; }
    public void setBirthLimit(int birthLimit) { this.birthLimit = birthLimit; }
    public int getDeathLimit() { return deathLimit; }
    public void setDeathLimit(int deathLimit) { this.deathLimit = deathLimit; }
  }

  // === Ответы ===

  /** Путь: {@code { path, found, length }}. */
  public static class PathResponse {
    private List<int[]> path;
    private boolean found;
    private int length;
    public PathResponse() {}
    public PathResponse(List<int[]> path) {
      this.path = path;
      this.found = path != null && !path.isEmpty();
      this.length = this.found ? path.size() : 0;
    }
    public List<int[]> getPath() { return path; }
    public void setPath(List<int[]> path) { this.path = path; }
    public boolean isFound() { return found; }
    public void setFound(boolean found) { this.found = found; }
    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }
  }

  /** Результат шага пещеры: {@code { cave, changed }}. */
  public static class CaveStepResponse {
    private CaveDto cave;
    private boolean changed;
    public CaveStepResponse() {}
    public CaveStepResponse(CaveDto cave, boolean changed) {
      this.cave = cave;
      this.changed = changed;
    }
    public CaveDto getCave() { return cave; }
    public void setCave(CaveDto cave) { this.cave = cave; }
    public boolean isChanged() { return changed; }
    public void setChanged(boolean changed) { this.changed = changed; }
  }

  /** Сериализованный текст: {@code { text }}. */
  public static class SerializeResponse {
    private String text;
    public SerializeResponse() {}
    public SerializeResponse(String text) { this.text = text; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
  }

  /** Ошибка: {@code { error }}. */
  public static class ErrorResponse {
    private String error;
    public ErrorResponse() {}
    public ErrorResponse(String error) { this.error = error; }
    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
  }

  // === Q-Learning ===

  /**
   * Инициализация Q-Learning: {@code { maze, goalRow, goalCol, force, totalEpisodes }}.
   *
   * <p>{@code force=true} — принудительное переобучение (кнопка «Обучить»).
   * {@code totalEpisodes} — для {@code autoTune()} гиперпараметров.</p>
   */
  public static class QlInitRequest {
    private MazeDto maze;
    private int goalRow;
    private int goalCol;
    private boolean force;
    private int totalEpisodes;
    public QlInitRequest() {}
    public MazeDto getMaze() { return maze; }
    public void setMaze(MazeDto maze) { this.maze = maze; }
    public int getGoalRow() { return goalRow; }
    public void setGoalRow(int goalRow) { this.goalRow = goalRow; }
    public int getGoalCol() { return goalCol; }
    public void setGoalCol(int goalCol) { this.goalCol = goalCol; }
    public boolean isForce() { return force; }
    public void setForce(boolean force) { this.force = force; }
    public int getTotalEpisodes() { return totalEpisodes; }
    public void setTotalEpisodes(int totalEpisodes) { this.totalEpisodes = totalEpisodes; }
  }

  /** Порция обучения: {@code { batchSize }}. */
  public static class QlBatchRequest {
    private int batchSize = 100;
    public QlBatchRequest() {}
    public int getBatchSize() { return batchSize; }
    public void setBatchSize(int batchSize) { this.batchSize = batchSize; }
  }

  /** Снимок Q-таблицы: {@code { maxQValues, bestActions, episodesTrained, epsilon }}. */
  public static class QlSnapshotResponse {
    private double[][] maxQValues;
    private int[][] bestActions;
    private int episodesTrained;
    private double epsilon;
    public QlSnapshotResponse() {}
    public QlSnapshotResponse(double[][] maxQValues, int[][] bestActions,
                              int episodesTrained, double epsilon) {
      this.maxQValues = maxQValues;
      this.bestActions = bestActions;
      this.episodesTrained = episodesTrained;
      this.epsilon = epsilon;
    }
    public double[][] getMaxQValues() { return maxQValues; }
    public void setMaxQValues(double[][] maxQValues) { this.maxQValues = maxQValues; }
    public int[][] getBestActions() { return bestActions; }
    public void setBestActions(int[][] bestActions) { this.bestActions = bestActions; }
    public int getEpisodesTrained() { return episodesTrained; }
    public void setEpisodesTrained(int episodesTrained) { this.episodesTrained = episodesTrained; }
    public double getEpsilon() { return epsilon; }
    public void setEpsilon(double epsilon) { this.epsilon = epsilon; }
  }

  /**
   * Запрос пути: {@code { startRow, startCol, goalRow, goalCol }}.
   *
   * <p>{@code goalRow/goalCol} — серверная валидация совпадения с целью обучения.</p>
   */
  public static class QlPathRequest {
    private int startRow;
    private int startCol;
    private int goalRow = -1;
    private int goalCol = -1;
    public QlPathRequest() {}
    public int getStartRow() { return startRow; }
    public void setStartRow(int startRow) { this.startRow = startRow; }
    public int getStartCol() { return startCol; }
    public void setStartCol(int startCol) { this.startCol = startCol; }
    public int getGoalRow() { return goalRow; }
    public void setGoalRow(int goalRow) { this.goalRow = goalRow; }
    public int getGoalCol() { return goalCol; }
    public void setGoalCol(int goalCol) { this.goalCol = goalCol; }
  }
}
