package edu.maze.gui;

import edu.maze.model.Maze;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Arrays;
import java.util.List;
import javax.swing.JPanel;

/**
 * Панель отрисовки лабиринта с визуализацией Q-Learning.
 *
 * <p>Слои (снизу вверх): фон → heatmap Q-значений → стрелки политики →
 * стены → путь-решение → бейдж прогресса.</p>
 *
 * <p>Heatmap использует гистограммную эквализацию (ранговую нормализацию)
 * для равномерного использования цветовой шкалы при любом распределении
 * Q-значений.</p>
 */
public class MazePanel extends JPanel {

  private static final int FIELD_SIZE = 500;
  private static final int WALL_THICKNESS = 2;

  private Maze maze;
  private List<int[]> solution;

  // Данные визуализации Q-Learning
  private double[][] maxQValues;
  private int[][] bestActions;
  private String trainingInfo;

  public MazePanel() {
    setPreferredSize(new Dimension(FIELD_SIZE + 1, FIELD_SIZE + 1));
    setBackground(Color.WHITE);
  }

  /** Устанавливает лабиринт, сбрасывая решение и визуализацию. */
  public void setMaze(Maze maze) {
    this.maze = maze;
    this.solution = null;
    this.maxQValues = null;
    this.bestActions = null;
    this.trainingInfo = null;
    repaint();
  }

  public void setSolution(List<int[]> solution) {
    this.solution = solution;
    repaint();
  }

  /** Обновляет визуализацию Q-Learning (вызывается из SwingWorker). */
  public void setQVisualization(double[][] maxQ, int[][] actions, String info) {
    this.maxQValues = maxQ;
    this.bestActions = actions;
    this.trainingInfo = info;
    repaint();
  }

  /** Очищает визуализацию Q-Learning (при переключении на BFS). */
  public void clearQVisualization() {
    this.maxQValues = null;
    this.bestActions = null;
    this.trainingInfo = null;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (maze == null) {
      return;
    }

    Graphics2D g2 = (Graphics2D) g;
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    int rows = maze.getRows();
    int cols = maze.getCols();
    double cw = (double) FIELD_SIZE / cols;
    double ch = (double) FIELD_SIZE / rows;

    if (maxQValues != null) {
      drawHeatmap(g2, rows, cols, cw, ch);
    }
    if (bestActions != null) {
      drawPolicyArrows(g2, rows, cols, cw, ch);
    }
    drawWalls(g2, rows, cols, cw, ch);
    if (solution != null && solution.size() > 1) {
      drawSolution(g2, cw, ch);
    }
    if (trainingInfo != null) {
      drawTrainingInfo(g2);
    }
  }

  /**
   * Heatmap с гистограммной эквализацией (ранговая нормализация).
   * Гарантирует равномерное использование цветовой шкалы при любом
   * распределении Q-значений (в т.ч. при γ ≈ 1 на больших лабиринтах).
   */
  private void drawHeatmap(Graphics2D g2, int rows, int cols, double cw, double ch) {
    int total = rows * cols;
    double[] sorted = new double[total];
    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        sorted[i * cols + j] = maxQValues[i][j];
      }
    }
    Arrays.sort(sorted);

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        int rank = Arrays.binarySearch(sorted, maxQValues[i][j]);
        if (rank < 0) {
          rank = -rank - 1;
        }

        double norm = (total > 1) ? (double) rank / (total - 1) : 0.5;

        // HSB: синий → бирюзовый → зелёный → жёлтый
        float hue = (float) (0.6 - norm * 0.45);
        float sat = 0.4f + (float) norm * 0.3f;
        float bri = 0.3f + (float) norm * 0.5f;

        Color c = Color.getHSBColor(hue, sat, bri);
        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 120));

        int x = (int) Math.round(j * cw);
        int y = (int) Math.round(i * ch);
        int w = (int) Math.round((j + 1) * cw) - x;
        int h = (int) Math.round((i + 1) * ch) - y;
        g2.fillRect(x, y, w, h);
      }
    }
  }

  /** Стрелки лучших действий (π(s) = argmax Q(s,a)). */
  private void drawPolicyArrows(Graphics2D g2, int rows, int cols, double cw, double ch) {
    g2.setColor(new Color(50, 50, 50, 180));
    g2.setStroke(new BasicStroke(1.2f));

    double arrowLen = Math.min(cw, ch) * 0.3;
    double headLen = arrowLen * 0.4;
    int[] dr = {-1, 1, 0, 0};
    int[] dc = {0, 0, -1, 1};

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        int action = bestActions[i][j];
        double cx = (j + 0.5) * cw;
        double cy = (i + 0.5) * ch;
        double dirX = dc[action];
        double dirY = dr[action];

        double sx = cx - dirX * arrowLen * 0.5;
        double sy = cy - dirY * arrowLen * 0.5;
        double ex = cx + dirX * arrowLen * 0.5;
        double ey = cy + dirY * arrowLen * 0.5;
        g2.drawLine((int) sx, (int) sy, (int) ex, (int) ey);

        // Наконечник (треугольник)
        double perpX = -dirY;
        double perpY = dirX;
        Path2D.Double head = new Path2D.Double();
        head.moveTo(ex, ey);
        head.lineTo(ex - dirX * headLen + perpX * headLen * 0.5,
            ey - dirY * headLen + perpY * headLen * 0.5);
        head.lineTo(ex - dirX * headLen - perpX * headLen * 0.5,
            ey - dirY * headLen - perpY * headLen * 0.5);
        head.closePath();
        g2.fill(head);
      }
    }
  }

  private void drawWalls(Graphics2D g2, int rows, int cols, double cw, double ch) {
    g2.setColor(Color.BLACK);
    g2.setStroke(new BasicStroke(WALL_THICKNESS));
    g2.fillRect(0, 0, FIELD_SIZE, WALL_THICKNESS);
    g2.fillRect(0, 0, WALL_THICKNESS, FIELD_SIZE);

    for (int i = 0; i < rows; i++) {
      for (int j = 0; j < cols; j++) {
        int x2 = (int) Math.round((j + 1) * cw);
        int y2 = (int) Math.round((i + 1) * ch);

        if (maze.hasRightWall(i, j)) {
          int y1 = (int) Math.round(i * ch);
          g2.fillRect(x2 - WALL_THICKNESS / 2, y1, WALL_THICKNESS, y2 - y1 + WALL_THICKNESS);
        }
        if (maze.hasBottomWall(i, j)) {
          int x1 = (int) Math.round(j * cw);
          g2.fillRect(x1, y2 - WALL_THICKNESS / 2, x2 - x1 + WALL_THICKNESS, WALL_THICKNESS);
        }
      }
    }
  }

  private void drawSolution(Graphics2D g2, double cw, double ch) {
    g2.setColor(Color.RED);
    g2.setStroke(new BasicStroke(WALL_THICKNESS));

    for (int k = 0; k < solution.size() - 1; k++) {
      int[] from = solution.get(k);
      int[] to = solution.get(k + 1);
      int x1 = (int) Math.round((from[1] + 0.5) * cw);
      int y1 = (int) Math.round((from[0] + 0.5) * ch);
      int x2 = (int) Math.round((to[1] + 0.5) * cw);
      int y2 = (int) Math.round((to[0] + 0.5) * ch);
      g2.drawLine(x1, y1, x2, y2);
    }
  }

  /** Полупрозрачный бейдж с прогрессом обучения. */
  private void drawTrainingInfo(Graphics2D g2) {
    g2.setFont(g2.getFont().deriveFont(11f));
    java.awt.FontMetrics fm = g2.getFontMetrics();
    int tw = fm.stringWidth(trainingInfo);
    int th = fm.getHeight();
    int pad = 6;

    g2.setColor(new Color(0, 0, 0, 160));
    g2.fillRoundRect(FIELD_SIZE - tw - pad * 3, 2, tw + pad * 2, th + pad, 6, 6);
    g2.setColor(Color.WHITE);
    g2.drawString(trainingInfo, FIELD_SIZE - tw - pad * 2, th + 2);
  }
}
