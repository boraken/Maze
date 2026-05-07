package edu.maze.solver;

import edu.maze.model.Maze;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Агент Q-обучения для прохождения лабиринтов.
 *
 * <p>Обучается на фиксированном лабиринте с фиксированной целью.
 * После обучения способен строить путь из любой начальной точки.
 * Поддерживает пошаговое обучение ({@link #trainBatch}) с визуализацией.</p>
 *
 * <p>Формула обновления (уравнение Беллмана):
 * {@code Q(s,a) ← Q(s,a) + α·[reward + γ·max Q(s',a') − Q(s,a)]}</p>
 *
 * <p>Стратегия выбора действий: ε-greedy с затуханием ε.</p>
 *
 * @see #autoTune(int)
 */
public class QLearningAgent {

  public static final int ACTION_UP = 0;
  public static final int ACTION_DOWN = 1;
  public static final int ACTION_LEFT = 2;
  public static final int ACTION_RIGHT = 3;
  public static final int NUM_ACTIONS = 4;

  /** Смещения по строке для каждого действия. */
  private static final int[] DR = new int[NUM_ACTIONS];
  /** Смещения по столбцу для каждого действия. */
  private static final int[] DC = new int[NUM_ACTIONS];

  static {
    DR[ACTION_UP] = -1;  DC[ACTION_UP] = 0;
    DR[ACTION_DOWN] = 1; DC[ACTION_DOWN] = 0;
    DR[ACTION_LEFT] = 0; DC[ACTION_LEFT] = -1;
    DR[ACTION_RIGHT] = 0; DC[ACTION_RIGHT] = 1;
  }

  // Гиперпараметры (дефолты для малых лабиринтов; autoTune() переопределяет)
  private double alpha = 0.1;
  private double gamma = 0.9;
  private double epsilon = 1.0;
  private double epsilonMin = 0.01;
  private double epsilonDecay = 0.995;

  private double[][][] qTable;
  private final Maze maze;
  private final int goalRow;
  private final int goalCol;
  private final Random random;

  private double rewardGoal = 100.0;
  private double rewardStep = -1.0;
  private static final double REWARD_WALL = -5.0;

  private int totalEpisodesTrained = 0;

  /**
   * @param maze    лабиринт (неизменяемый в процессе обучения)
   * @param goalRow строка цели (0-индексация)
   * @param goalCol столбец цели (0-индексация)
   * @throws IllegalArgumentException если цель вне лабиринта
   */
  public QLearningAgent(Maze maze, int goalRow, int goalCol) {
    validateGoal(maze, goalRow, goalCol);
    this.maze = maze;
    this.goalRow = goalRow;
    this.goalCol = goalCol;
    this.random = new Random();
    this.qTable = new double[maze.getRows()][maze.getCols()][NUM_ACTIONS];
  }

  /** Конструктор с заданным Random (для воспроизводимости в тестах). */
  public QLearningAgent(Maze maze, int goalRow, int goalCol, Random random) {
    validateGoal(maze, goalRow, goalCol);
    this.maze = maze;
    this.goalRow = goalRow;
    this.goalCol = goalCol;
    this.random = random;
    this.qTable = new double[maze.getRows()][maze.getCols()][NUM_ACTIONS];
  }

  private static void validateGoal(Maze maze, int goalRow, int goalCol) {
    if (!maze.isInBounds(goalRow, goalCol)) {
      throw new IllegalArgumentException(
          "Цель (" + goalRow + "," + goalCol + ") вне границ лабиринта "
              + maze.getRows() + "x" + maze.getCols());
    }
  }

  // ============================================================
  // Обучение
  // ============================================================

  /** Обучает агента заданным числом эпизодов. */
  public void train(int episodes) {
    trainBatch(episodes);
  }

  /**
   * Обучает агента порцией эпизодов.
   *
   * <p>Между вызовами состояние Q-таблицы и ε сохраняется,
   * что позволяет визуализировать прогресс обучения.</p>
   *
   * @param batchSize количество эпизодов в порции
   */
  public void trainBatch(int batchSize) {
    // Лимит шагов: диаметр дерева ≤ cells, × 10 — запас на случайные блуждания
    int maxSteps = maze.getRows() * maze.getCols() * 10;

    for (int ep = 0; ep < batchSize; ep++) {
      int row = random.nextInt(maze.getRows());
      int col = random.nextInt(maze.getCols());

      for (int step = 0; step < maxSteps; step++) {
        if (row == goalRow && col == goalCol) {
          break;
        }

        int action = chooseAction(row, col);
        int newRow = row + DR[action];
        int newCol = col + DC[action];

        double reward;
        int actualNewRow = row;
        int actualNewCol = col;

        if (maze.isInBounds(newRow, newCol) && maze.canMove(row, col, newRow, newCol)) {
          actualNewRow = newRow;
          actualNewCol = newCol;
          reward = (newRow == goalRow && newCol == goalCol) ? rewardGoal : rewardStep;
        } else {
          reward = REWARD_WALL;
        }

        // Уравнение Беллмана
        double maxQNext = maxQValue(actualNewRow, actualNewCol);
        double oldQ = qTable[row][col][action];
        qTable[row][col][action] = oldQ + alpha * (reward + gamma * maxQNext - oldQ);

        row = actualNewRow;
        col = actualNewCol;
      }

      epsilon = Math.max(epsilonMin, epsilon * epsilonDecay);
      totalEpisodesTrained++;
    }
  }

  /** ε-greedy: с вероятностью ε — случайное действие, иначе лучшее по Q. */
  private int chooseAction(int row, int col) {
    if (random.nextDouble() < epsilon) {
      return random.nextInt(NUM_ACTIONS);
    }
    return bestAction(row, col);
  }

  private int bestAction(int row, int col) {
    int best = 0;
    double bestQ = qTable[row][col][0];
    for (int a = 1; a < NUM_ACTIONS; a++) {
      if (qTable[row][col][a] > bestQ) {
        bestQ = qTable[row][col][a];
        best = a;
      }
    }
    return best;
  }

  private double maxQValue(int row, int col) {
    double maxQ = qTable[row][col][0];
    for (int a = 1; a < NUM_ACTIONS; a++) {
      if (qTable[row][col][a] > maxQ) {
        maxQ = qTable[row][col][a];
      }
    }
    return maxQ;
  }

  // ============================================================
  // Построение пути
  // ============================================================

  /**
   * Строит путь от старта до цели по обученной Q-таблице (жадная стратегия).
   *
   * <p>При блокировке лучшего действия пробует альтернативы
   * по убыванию Q-значений.</p>
   *
   * @param startRow строка старта
   * @param startCol столбец старта
   * @return путь или пустой список при неудаче
   */
  public List<int[]> getPath(int startRow, int startCol) {
    if (!maze.isInBounds(startRow, startCol)) {
      return Collections.emptyList();
    }

    List<int[]> path = new ArrayList<>();
    int row = startRow;
    int col = startCol;
    int maxSteps = maze.getRows() * maze.getCols();
    boolean[][] visited = new boolean[maze.getRows()][maze.getCols()];

    for (int step = 0; step < maxSteps; step++) {
      path.add(new int[]{row, col});

      if (row == goalRow && col == goalCol) {
        return path;
      }

      visited[row][col] = true;

      int action = bestAction(row, col);
      int newRow = row + DR[action];
      int newCol = col + DC[action];

      if (maze.isInBounds(newRow, newCol)
          && maze.canMove(row, col, newRow, newCol)
          && !visited[newRow][newCol]) {
        row = newRow;
        col = newCol;
      } else {
        // Альтернативные действия по убыванию Q-значений
        int[] alternatives = new int[NUM_ACTIONS - 1];
        double[] altQ = new double[NUM_ACTIONS - 1];
        int idx = 0;
        for (int a = 0; a < NUM_ACTIONS; a++) {
          if (a != action) {
            alternatives[idx] = a;
            altQ[idx] = qTable[row][col][a];
            idx++;
          }
        }
        // Сортировка по Q (3 элемента — O(1))
        for (int i = 0; i < idx - 1; i++) {
          for (int j = i + 1; j < idx; j++) {
            if (altQ[j] > altQ[i]) {
              double tmpQ = altQ[i]; altQ[i] = altQ[j]; altQ[j] = tmpQ;
              int tmpA = alternatives[i];
              alternatives[i] = alternatives[j];
              alternatives[j] = tmpA;
            }
          }
        }
        boolean moved = false;
        for (int i = 0; i < idx; i++) {
          int a = alternatives[i];
          int nr = row + DR[a];
          int nc = col + DC[a];
          if (maze.isInBounds(nr, nc) && maze.canMove(row, col, nr, nc) && !visited[nr][nc]) {
            row = nr;
            col = nc;
            moved = true;
            break;
          }
        }
        if (!moved) {
          break;
        }
      }
    }

    return Collections.emptyList();
  }

  // ============================================================
  // Визуализация Q-таблицы
  // ============================================================

  /** Матрица max Q-значений для heatmap. */
  public double[][] getMaxQValues() {
    int rows = maze.getRows();
    int cols = maze.getCols();
    double[][] maxQ = new double[rows][cols];
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        maxQ[i][j] = maxQValue(i, j);
      }
    }
    return maxQ;
  }

  /** Матрица лучших действий для стрелок политики (0–3). */
  public int[][] getBestActions() {
    int rows = maze.getRows();
    int cols = maze.getCols();
    int[][] actions = new int[rows][cols];
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        actions[i][j] = bestAction(i, j);
      }
    }
    return actions;
  }

  public int getTotalEpisodesTrained() {
    return totalEpisodesTrained;
  }

  public double getEpsilon() {
    return epsilon;
  }

  // ============================================================
  // Сеттеры гиперпараметров
  // ============================================================

  public void setAlpha(double alpha) { this.alpha = alpha; }
  public void setGamma(double gamma) { this.gamma = gamma; }
  public void setEpsilon(double epsilon) { this.epsilon = epsilon; }
  public void setEpsilonDecay(double epsilonDecay) { this.epsilonDecay = epsilonDecay; }

  // ============================================================
  // Автонастройка гиперпараметров
  // ============================================================

  /**
   * Подбирает гиперпараметры под размер лабиринта.
   *
   * <p>Все формулы (кроме ε-decay) выведены из условия {@code Q(farthest) > 0}:
   * <pre>
   *   cells = rows × cols
   *   γ = 1 − 1/cells              (горизонт = cells шагов)
   *   rewardGoal = e × cells        (из Q(farthest) > 0)
   *   rewardStep = −1               (константа)
   *   α = 0.1                       (стандарт)
   *   ε-decay = εmin^(1/(0.8×total)) (ε → εmin к 80% эпизодов)
   * </pre></p>
   *
   * @param totalEpisodes планируемое количество эпизодов
   */
  public void autoTune(int totalEpisodes) {
    int cells = maze.getRows() * maze.getCols();

    // ε-decay: точная алгебра decay^(0.8·total) = εmin
    double effectiveEpisodes = totalEpisodes * 0.8;
    if (effectiveEpisodes > 0) {
      this.epsilonDecay = Math.pow(epsilonMin, 1.0 / effectiveEpisodes);
    }

    // γ: горизонт = 1/(1−γ) = cells
    this.gamma = 1.0 - 1.0 / cells;

    // rewardGoal: из условия Q(cells) ≈ γ^cells·R_goal + R_step·cells·(1−γ^cells) > 0
    // при γ^cells ≈ 1/e → R_goal > cells·1.718 → берём e·cells (запас ~1.58×)
    this.rewardGoal = Math.E * cells;

    this.rewardStep = -1.0;
    this.alpha = 0.1;
  }
}
