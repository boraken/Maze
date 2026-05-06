package edu.maze.solver;

import edu.maze.model.Maze;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Решатель лабиринтов методом BFS (поиск в ширину).
 *
 * <p>Гарантирует кратчайший путь в невзвешенном графе.
 * Сложность: O(N×M) по времени и памяти.</p>
 */
public class BfsSolver {

  /** Направления: вверх, вниз, влево, вправо. */
  private static final int[][] DIRECTIONS = {
      {-1, 0}, {1, 0}, {0, -1}, {0, 1}
  };

  /**
   * Находит кратчайший путь между двумя ячейками.
   *
   * @param maze     лабиринт
   * @param startRow строка старта (0-индексация)
   * @param startCol столбец старта
   * @param endRow   строка финиша
   * @param endCol   столбец финиша
   * @return путь {@code int[]{row, col}} от старта к финишу; пустой список, если пути нет
   */
  public List<int[]> solve(Maze maze, int startRow, int startCol, int endRow, int endCol) {
    int rows = maze.getRows();
    int cols = maze.getCols();

    if (!maze.isInBounds(startRow, startCol) || !maze.isInBounds(endRow, endCol)) {
      return Collections.emptyList();
    }

    if (startRow == endRow && startCol == endCol) {
      List<int[]> path = new ArrayList<>();
      path.add(new int[]{startRow, startCol});
      return path;
    }

    boolean[][] visited = new boolean[rows][cols];
    int[][][] parent = new int[rows][cols][];
    Queue<int[]> queue = new LinkedList<>();

    visited[startRow][startCol] = true;
    queue.offer(new int[]{startRow, startCol});

    while (!queue.isEmpty()) {
      int[] current = queue.poll();
      int row = current[0];
      int col = current[1];

      for (int[] dir : DIRECTIONS) {
        int newRow = row + dir[0];
        int newCol = col + dir[1];

        if (maze.isInBounds(newRow, newCol)
            && !visited[newRow][newCol]
            && maze.canMove(row, col, newRow, newCol)) {

          visited[newRow][newCol] = true;
          parent[newRow][newCol] = new int[]{row, col};
          queue.offer(new int[]{newRow, newCol});

          if (newRow == endRow && newCol == endCol) {
            return reconstructPath(parent, startRow, startCol, endRow, endCol);
          }
        }
      }
    }

    return Collections.emptyList();
  }

  /** Восстанавливает путь от финиша к старту по цепочке parent. */
  private List<int[]> reconstructPath(
      int[][][] parent, int startRow, int startCol, int endRow, int endCol) {
    List<int[]> path = new ArrayList<>();
    int row = endRow;
    int col = endCol;

    while (row != startRow || col != startCol) {
      path.add(new int[]{row, col});
      int[] p = parent[row][col];
      row = p[0];
      col = p[1];
    }
    path.add(new int[]{startRow, startCol});

    Collections.reverse(path);
    return path;
  }
}
