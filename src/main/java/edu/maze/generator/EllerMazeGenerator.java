package edu.maze.generator;

import edu.maze.model.Maze;
import java.util.Random;

/**
 * Генератор идеальных лабиринтов по алгоритму Эллера.
 *
 * <p>Идеальный лабиринт — остовное дерево графа-сетки: связный граф
 * без циклов, где между любыми двумя ячейками ровно один путь.</p>
 *
 * <p>Алгоритм работает построчно с O(M) памяти. Каждая ячейка текущей строки
 * принадлежит множеству (группе уже связанных ячеек). Инварианты:
 * <ul>
 *   <li>Стена между ячейками одного множества — обязательна (иначе петля)</li>
 *   <li>В каждом множестве ≥1 ячейки без нижней стены (иначе изоляция)</li>
 *   <li>На последней строке все множества объединяются (полная связность)</li>
 * </ul></p>
 */
public class EllerMazeGenerator {

  private final Random random;

  public EllerMazeGenerator() {
    this.random = new Random();
  }

  /**
   * @param random генератор для воспроизводимости (тесты)
   */
  public EllerMazeGenerator(Random random) {
    this.random = random;
  }

  /**
   * Генерирует идеальный лабиринт.
   *
   * @param rows строки (1..50)
   * @param cols столбцы (1..50)
   * @return идеальный лабиринт (связный, без циклов)
   */
  public Maze generate(int rows, int cols) {
    Maze maze = new Maze(rows, cols);
    int[] rowSets = new int[cols];
    int nextSetId = 1;

    for (int row = 0; row < rows; row++) {

      // Шаг 1: назначаем множества ячейкам без множества
      for (int col = 0; col < cols; col++) {
        if (rowSets[col] == 0) {
          rowSets[col] = nextSetId++;
        }
      }

      // Шаг 2: правые стены
      for (int col = 0; col < cols - 1; col++) {
        if (rowSets[col] == rowSets[col + 1]) {
          // Одно множество — стена обязательна (иначе петля)
          maze.setRightWall(row, col, true);
        } else if (random.nextBoolean()) {
          maze.setRightWall(row, col, true);
        } else {
          // Убираем стену — объединяем множества
          int oldSet = rowSets[col + 1];
          int newSet = rowSets[col];
          for (int k = 0; k < cols; k++) {
            if (rowSets[k] == oldSet) {
              rowSets[k] = newSet;
            }
          }
          maze.setRightWall(row, col, false);
        }
      }
      maze.setRightWall(row, cols - 1, true);

      // Шаг 3: нижние стены
      if (row < rows - 1) {
        boolean[] hasBottom = new boolean[cols];
        for (int col = 0; col < cols; col++) {
          hasBottom[col] = random.nextBoolean();
        }

        // Гарантируем ≥1 проход вниз в каждом множестве
        for (int col = 0; col < cols; col++) {
          int currentSet = rowSets[col];
          boolean setHasOpening = false;
          for (int k = 0; k < cols; k++) {
            if (rowSets[k] == currentSet && !hasBottom[k]) {
              setHasOpening = true;
              break;
            }
          }
          if (!setHasOpening) {
            hasBottom[col] = false;
          }
        }

        for (int col = 0; col < cols; col++) {
          maze.setBottomWall(row, col, hasBottom[col]);
        }

        // Ячейки с нижней стеной теряют множество
        for (int col = 0; col < cols; col++) {
          if (hasBottom[col]) {
            rowSets[col] = 0;
          }
        }

      } else {
        // Последняя строка: все нижние стены + объединение всех множеств
        for (int col = 0; col < cols; col++) {
          maze.setBottomWall(row, col, true);
        }
        for (int col = 0; col < cols - 1; col++) {
          if (rowSets[col] != rowSets[col + 1]) {
            maze.setRightWall(row, col, false);
            int oldSet = rowSets[col + 1];
            int newSet = rowSets[col];
            for (int k = 0; k < cols; k++) {
              if (rowSets[k] == oldSet) {
                rowSets[k] = newSet;
              }
            }
          }
        }
      }
    }

    return maze;
  }
}
