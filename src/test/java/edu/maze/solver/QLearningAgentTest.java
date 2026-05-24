package edu.maze.solver;

import edu.maze.generator.EllerMazeGenerator;
import edu.maze.model.Maze;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Тесты Q-Learning агента: достижимость, валидность, адаптация. */
class QLearningAgentTest {

  @Test
  void testFindsPathInSimpleMaze() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2, new Random(42));
    agent.train(2000);

    List<int[]> path = agent.getPath(0, 0);
    assertFalse(path.isEmpty(), "Агент должен найти путь после обучения");
    int[] last = path.get(path.size() - 1);
    assertEquals(2, last[0]);
    assertEquals(2, last[1]);
  }

  @Test
  void testPathIsValid() {
    Maze maze = new EllerMazeGenerator(new Random(123)).generate(5, 5);
    QLearningAgent agent = new QLearningAgent(maze, 4, 4, new Random(42));
    agent.train(5000);

    List<int[]> path = agent.getPath(0, 0);
    if (!path.isEmpty()) {
      for (int i = 0; i < path.size() - 1; i++) {
        int[] from = path.get(i);
        int[] to = path.get(i + 1);
        assertTrue(maze.canMove(from[0], from[1], to[0], to[1]),
            "Каждый шаг должен быть допустимым");
      }
    }
  }

  /** Одно обучение → путь из ≥80% начальных точек. */
  @Test
  void testMultipleStartPoints() {
    Maze maze = new EllerMazeGenerator(new Random(42)).generate(5, 5);
    QLearningAgent agent = new QLearningAgent(maze, 4, 4, new Random(42));
    agent.train(10000);

    int successCount = 0;
    int totalTests = 25;

    for (int r = 0; r < 5; r++) {
      for (int c = 0; c < 5; c++) {
        List<int[]> path = agent.getPath(r, c);
        if (!path.isEmpty()) {
          int[] last = path.get(path.size() - 1);
          if (last[0] == 4 && last[1] == 4) {
            successCount++;
          }
        }
      }
    }

    double successRate = (double) successCount / totalTests;
    assertTrue(successRate >= 0.8,
        "Успешность ≥80%. Реально: " + (successRate * 100) + "%");
  }

  @Test
  void testStartEqualsGoal() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 1, 1, new Random(42));
    agent.train(1000);

    List<int[]> path = agent.getPath(1, 1);
    assertFalse(path.isEmpty());
    assertEquals(1, path.size());
  }

  @Test
  void testHyperparameterSetters() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2);
    assertDoesNotThrow(() -> {
      agent.setAlpha(0.5);
      agent.setGamma(0.95);
      agent.setEpsilon(0.5);
      agent.setEpsilonDecay(0.99);
      agent.train(100);
    });
  }

  /** Больше обучения → не хуже результат. */
  @Test
  void testMoreTrainingImproves() {
    Maze maze = new EllerMazeGenerator(new Random(42)).generate(5, 5);

    QLearningAgent agentFew = new QLearningAgent(maze, 4, 4, new Random(42));
    agentFew.setEpsilonDecay(0.9);
    agentFew.train(50);
    int successFew = countSuccesses(agentFew, maze, 4, 4);

    QLearningAgent agentMany = new QLearningAgent(maze, 4, 4, new Random(42));
    agentMany.train(10000);
    int successMany = countSuccesses(agentMany, maze, 4, 4);

    assertTrue(successMany >= successFew);
  }

  private int countSuccesses(QLearningAgent agent, Maze maze, int goalR, int goalC) {
    int success = 0;
    for (int r = 0; r < maze.getRows(); r++) {
      for (int c = 0; c < maze.getCols(); c++) {
        List<int[]> path = agent.getPath(r, c);
        if (!path.isEmpty()) {
          int[] last = path.get(path.size() - 1);
          if (last[0] == goalR && last[1] == goalC) {
            success++;
          }
        }
      }
    }
    return success;
  }

  // === Валидация ===

  @Test
  void testInvalidGoalThrows() {
    Maze maze = new Maze(3, 3);
    assertThrows(IllegalArgumentException.class, () -> new QLearningAgent(maze, 0, 3));
    assertThrows(IllegalArgumentException.class, () -> new QLearningAgent(maze, 3, 0));
    assertThrows(IllegalArgumentException.class, () -> new QLearningAgent(maze, -1, 0));
    assertThrows(IllegalArgumentException.class, () -> new QLearningAgent(maze, 0, -1));
  }

  @Test
  void testInvalidStartReturnsEmpty() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2, new Random(42));
    agent.train(1000);

    assertTrue(agent.getPath(-1, 0).isEmpty());
    assertTrue(agent.getPath(0, -1).isEmpty());
    assertTrue(agent.getPath(3, 0).isEmpty());
    assertTrue(agent.getPath(0, 3).isEmpty());
  }

  // === Корректность Q-обучения ===

  /** Q-значения убывают с расстоянием от цели. */
  @Test
  void testQValuesHigherNearGoal() {
    Maze maze = createOpenMaze(5, 5);
    QLearningAgent agent = new QLearningAgent(maze, 4, 4, new Random(42));
    agent.train(5000);

    double[][] maxQ = agent.getMaxQValues();
    assertTrue(maxQ[4][3] > maxQ[0][0],
        "Q(4,3)=" + maxQ[4][3] + " должно быть > Q(0,0)=" + maxQ[0][0]);
  }

  @Test
  void testEpsilonDecays() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2, new Random(42));
    assertEquals(1.0, agent.getEpsilon());

    agent.train(100);
    assertTrue(agent.getEpsilon() < 1.0);
    assertTrue(agent.getEpsilon() > 0);
  }

  @Test
  void testTrainBatchAccumulatesEpisodes() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2, new Random(42));
    assertEquals(0, agent.getTotalEpisodesTrained());

    agent.trainBatch(100);
    assertEquals(100, agent.getTotalEpisodesTrained());
    agent.trainBatch(200);
    assertEquals(300, agent.getTotalEpisodesTrained());
    agent.trainBatch(50);
    assertEquals(350, agent.getTotalEpisodesTrained());
  }

  /** Стрелки в открытом лабиринте указывают к цели. */
  @Test
  void testBestActionsPointTowardGoal() {
    Maze maze = createOpenMaze(3, 3);
    QLearningAgent agent = new QLearningAgent(maze, 2, 2, new Random(42));
    agent.train(5000);

    int[][] actions = agent.getBestActions();
    assertEquals(QLearningAgent.ACTION_RIGHT, actions[2][0], "(2,0) → вправо");
    assertEquals(QLearningAgent.ACTION_DOWN, actions[0][2], "(0,2) → вниз");
  }

  @Test
  void testSingleCellMaze() {
    Maze maze = new Maze(1, 1);
    maze.setRightWall(0, 0, true);
    maze.setBottomWall(0, 0, true);

    QLearningAgent agent = new QLearningAgent(maze, 0, 0, new Random(42));
    agent.train(100);

    List<int[]> path = agent.getPath(0, 0);
    assertEquals(1, path.size());
  }

  @Test
  void testRectangularMaze() {
    Maze maze = new Maze(2, 5);
    for (int i = 0; i < 2; i++) maze.setRightWall(i, 4, true);
    for (int j = 0; j < 5; j++) maze.setBottomWall(1, j, true);

    QLearningAgent agent = new QLearningAgent(maze, 1, 4, new Random(42));
    agent.train(5000);

    List<int[]> path = agent.getPath(0, 0);
    assertFalse(path.isEmpty());
    int[] last = path.get(path.size() - 1);
    assertEquals(1, last[0]);
    assertEquals(4, last[1]);
  }

  @Test
  void testGetMaxQValuesSize() {
    Maze maze = new Maze(4, 6);
    for (int i = 0; i < 4; i++) maze.setRightWall(i, 5, true);
    for (int j = 0; j < 6; j++) maze.setBottomWall(3, j, true);

    double[][] maxQ = new QLearningAgent(maze, 0, 0, new Random(42)).getMaxQValues();
    assertEquals(4, maxQ.length);
    assertEquals(6, maxQ[0].length);
  }

  @Test
  void testGetBestActionsValid() {
    Maze maze = new Maze(3, 4);
    for (int i = 0; i < 3; i++) maze.setRightWall(i, 3, true);
    for (int j = 0; j < 4; j++) maze.setBottomWall(2, j, true);

    QLearningAgent agent = new QLearningAgent(maze, 0, 0, new Random(42));
    agent.train(1000);

    int[][] actions = agent.getBestActions();
    assertEquals(3, actions.length);
    assertEquals(4, actions[0].length);

    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 4; j++) {
        assertTrue(actions[i][j] >= 0 && actions[i][j] < QLearningAgent.NUM_ACTIONS,
            "Действие (" + i + "," + j + ")=" + actions[i][j] + " вне [0,3]");
      }
    }
  }

  // === Утилиты ===

  /** Открытый лабиринт (только внешние стены). */
  private Maze createOpenMaze(int rows, int cols) {
    Maze maze = new Maze(rows, cols);
    for (int i = 0; i < rows; i++) maze.setRightWall(i, cols - 1, true);
    for (int j = 0; j < cols; j++) maze.setBottomWall(rows - 1, j, true);
    return maze;
  }
}
