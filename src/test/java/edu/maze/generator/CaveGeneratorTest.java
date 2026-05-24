package edu.maze.generator;

import edu.maze.model.Cave;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Тесты генератора пещер и клеточного автомата. */
class CaveGeneratorTest {

  @Test
  void testInitializeSize() {
    Cave cave = new CaveGenerator().initialize(10, 15, 0.5);
    assertEquals(10, cave.getRows());
    assertEquals(15, cave.getCols());
  }

  @Test
  void testInitializeAllDead() {
    Cave cave = new CaveGenerator().initialize(5, 5, 0.0);
    for (int i = 0; i < 5; i++) {
      for (int j = 0; j < 5; j++) {
        assertFalse(cave.isAlive(i, j), "initChance=0: все клетки мёртвые");
      }
    }
  }

  @Test
  void testInitializeAllAlive() {
    Cave cave = new CaveGenerator().initialize(5, 5, 1.0);
    for (int i = 0; i < 5; i++) {
      for (int j = 0; j < 5; j++) {
        assertTrue(cave.isAlive(i, j), "initChance=1: все клетки живые");
      }
    }
  }

  /** Центральная клетка (8 живых соседей) оживает при birthLimit=4. */
  @Test
  void testStepBirthRule() {
    boolean[][] grid = {
        {true, true, true},
        {true, false, true},
        {true, true, true}
    };
    Cave cave = new Cave(grid);
    cave.step(4, 3);
    assertTrue(cave.isAlive(1, 1), "8 живых соседей > birthLimit=4 → оживает");
  }

  /** Угловая клетка (5 живых соседей за границей) умирает при deathLimit=6. */
  @Test
  void testStepDeathRule() {
    boolean[][] grid = new boolean[3][3];
    grid[0][0] = true;
    Cave cave = new Cave(grid);
    cave.step(7, 6);
    assertFalse(cave.isAlive(0, 0), "5 соседей < deathLimit=6 → умирает");
  }

  /** Полностью живая пещера с deathLimit=0 не изменяется. */
  @Test
  void testStabilization() {
    boolean[][] grid = new boolean[3][3];
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        grid[i][j] = true;
      }
    }
    Cave cave = new Cave(grid);
    boolean changed = cave.step(7, 0);
    assertFalse(changed, "Стабильная конфигурация не должна меняться");
  }

  /** Клетки за границей считаются живыми: 1×1 пещера получает 8 живых соседей. */
  @Test
  void testBorderCellsAlive() {
    Cave cave = new Cave(1, 1);
    cave.setAlive(0, 0, false);
    cave.step(4, 3);
    assertTrue(cave.isAlive(0, 0), "8 живых соседей за границей → оживает");
  }

  @Test
  void testEventualStabilization() {
    Cave cave = new CaveGenerator(new Random(42)).initialize(10, 10, 0.5);
    boolean changed = true;
    int steps = 0;
    while (changed && steps < 100) {
      changed = cave.step(4, 3);
      steps++;
    }
    assertFalse(changed, "Пещера должна стабилизироваться");
    assertTrue(steps <= 100);
  }

  @Test
  void testInvalidSize() {
    assertThrows(IllegalArgumentException.class, () -> new Cave(0, 5));
    assertThrows(IllegalArgumentException.class, () -> new Cave(5, 51));
  }

  @Test
  void testInvalidInitChance() {
    CaveGenerator gen = new CaveGenerator();
    assertThrows(IllegalArgumentException.class, () -> gen.initialize(5, 5, -0.1));
    assertThrows(IllegalArgumentException.class, () -> gen.initialize(5, 5, 1.1));
  }

  @Test
  void testStepInvalidLimits() {
    Cave cave = new Cave(3, 3);
    assertThrows(IllegalArgumentException.class, () -> cave.step(-1, 3));
    assertThrows(IllegalArgumentException.class, () -> cave.step(4, 8));
    assertThrows(IllegalArgumentException.class, () -> cave.step(-1, -1));
  }
}
