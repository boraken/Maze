package edu.maze.gui;

import edu.maze.model.Cave;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/**
 * Панель отрисовки пещеры (Swing).
 * Поле 500×500 пикселей. Живые клетки — чёрные, мёртвые — белые.
 */
public class CavePanel extends JPanel {

  private static final int FIELD_SIZE = 500;
  private Cave cave;

  public CavePanel() {
    setPreferredSize(new Dimension(FIELD_SIZE, FIELD_SIZE));
    setBackground(Color.WHITE);
  }

  /** Устанавливает пещеру и перерисовывает. */
  public void setCave(Cave cave) {
    this.cave = cave;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (cave == null) {
      return;
    }

    Graphics2D g2 = (Graphics2D) g;
    int rows = cave.getRows();
    int cols = cave.getCols();
    double cellW = (double) FIELD_SIZE / cols;
    double cellH = (double) FIELD_SIZE / rows;

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        int x = (int) Math.round(j * cellW);
        int y = (int) Math.round(i * cellH);
        int x2 = (int) Math.round((j + 1) * cellW);
        int y2 = (int) Math.round((i + 1) * cellH);

        g2.setColor(cave.isAlive(i, j) ? Color.BLACK : Color.WHITE);
        g2.fillRect(x, y, x2 - x, y2 - y);
      }
    }
  }
}
