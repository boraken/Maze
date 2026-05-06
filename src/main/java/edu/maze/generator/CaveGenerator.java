package edu.maze.generator;

import edu.maze.model.Cave;
import java.util.Random;

/**
 * Генератор пещер — случайная инициализация сетки.
 *
 * <p>Каждая клетка становится живой (стеной) с вероятностью {@code initChance}.
 * Дальнейшая эволюция — через {@link Cave#step}.</p>
 */
public class CaveGenerator {

  private final Random random;

  public CaveGenerator() {
    this.random = new Random();
  }

  /** @param random генератор для воспроизводимости (тесты) */
  public CaveGenerator(Random random) {
    this.random = random;
  }

  /**
   * Инициализирует пещеру случайным образом.
   *
   * @param rows       строки (1..50)
   * @param cols       столбцы (1..50)
   * @param initChance вероятность живой клетки (0.0..1.0)
   * @return инициализированная пещера
   * @throws IllegalArgumentException если initChance вне [0.0, 1.0]
   */
  public Cave initialize(int rows, int cols, double initChance) {
    if (initChance < 0.0 || initChance > 1.0) {
      throw new IllegalArgumentException(
          "Шанс инициализации должен быть от 0.0 до 1.0. Получено: " + initChance);
    }

    Cave cave = new Cave(rows, cols);
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        cave.setAlive(i, j, random.nextDouble() < initChance);
      }
    }
    return cave;
  }
}
