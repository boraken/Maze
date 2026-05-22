package edu.maze.gui;

import edu.maze.generator.CaveGenerator;
import edu.maze.generator.EllerMazeGenerator;
import edu.maze.io.CaveFileHandler;
import edu.maze.io.MazeFileHandler;
import edu.maze.model.Cave;
import edu.maze.model.Maze;
import edu.maze.solver.BfsSolver;
import edu.maze.solver.QLearningAgent;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Главное окно приложения (Swing).
 *
 * <p>Две вкладки: «Лабиринт» и «Пещера». Q-Learning: обучение и решение
 * разделены на кнопки «Обучить» и «Решить». Агент кешируется;
 * кеш инвалидируется при смене лабиринта.</p>
 */
public class MainFrame extends JFrame {

  // --- Лабиринт ---
  private final MazePanel mazePanel;
  private Maze currentMaze;
  private final JSpinner mazeRowsSpinner;
  private final JSpinner mazeColsSpinner;
  private final JTextField startRowField;
  private final JTextField startColField;
  private final JTextField endRowField;
  private final JTextField endColField;
  private final JComboBox<String> solveModeCombo;
  private final JButton solveBtn;
  /** Кнопка «Обучить» — видна только в Q-Learning режиме. */
  private final JButton trainBtn;

  // --- Кеш Q-Learning ---
  private QLearningAgent cachedAgent;
  private Maze cachedAgentMaze;
  private int cachedGoalRow = -1;
  private int cachedGoalCol = -1;

  // --- Пещера ---
  private final CavePanel cavePanel;
  private Cave currentCave;
  private final JSpinner birthLimitSpinner;
  private final JSpinner deathLimitSpinner;
  private final JSpinner autoDelaySpinner;
  private final JSpinner caveRowsSpinner;
  private final JSpinner caveColsSpinner;
  private final JSpinner initChanceSpinner;
  private Timer autoTimer;

  /** Последняя директория файлового диалога. */
  private java.io.File lastDirectory = new java.io.File(System.getProperty("user.dir"));

  public MainFrame() {
    super("Maze — Лабиринты и пещеры");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    // --- Вкладка лабиринта ---
    mazePanel = new MazePanel();
    mazeRowsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
    mazeColsSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 50, 1));
    startRowField = new JTextField("1", 3);
    startColField = new JTextField("1", 3);
    endRowField = new JTextField("10", 3);
    endColField = new JTextField("10", 3);

    solveModeCombo = new JComboBox<>(new String[]{"BFS (кратчайший)", "Q-Learning (RL)"});

    JButton loadMazeBtn = new JButton("Загрузить");
    JButton generateBtn = new JButton("Генерировать");
    solveBtn = new JButton("Решить");
    trainBtn = new JButton("Обучить");
    trainBtn.setVisible(false);
    JButton saveMazeBtn = new JButton("Сохранить");

    loadMazeBtn.addActionListener(e -> loadMaze());
    generateBtn.addActionListener(e -> generateMaze());
    solveBtn.addActionListener(e -> solveMaze());
    trainBtn.addActionListener(e -> trainAgent());
    saveMazeBtn.addActionListener(e -> saveMaze());

    // Переключение видимости кнопки «Обучить» по режиму
    solveModeCombo.addItemListener(e -> {
      boolean isQL = solveModeCombo.getSelectedIndex() == 1;
      trainBtn.setVisible(isQL);
      trainBtn.getParent().revalidate();
      trainBtn.getParent().repaint();
    });

    JPanel mazeControls = new JPanel();
    mazeControls.setLayout(new GridLayout(0, 1, 5, 5));

    JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    filePanel.setBorder(BorderFactory.createTitledBorder("Файл"));
    filePanel.add(loadMazeBtn);
    filePanel.add(saveMazeBtn);
    mazeControls.add(filePanel);

    JPanel genPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    genPanel.setBorder(BorderFactory.createTitledBorder("Генерация (Эллер)"));
    genPanel.add(new JLabel("Строки:"));
    genPanel.add(mazeRowsSpinner);
    genPanel.add(new JLabel("Столбцы:"));
    genPanel.add(mazeColsSpinner);
    genPanel.add(generateBtn);
    mazeControls.add(genPanel);

    JPanel solvePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    solvePanel.setBorder(BorderFactory.createTitledBorder("Решение"));
    solvePanel.add(new JLabel("Начало (строка, столбец):"));
    solvePanel.add(startRowField);
    solvePanel.add(startColField);
    solvePanel.add(new JLabel("Конец:"));
    solvePanel.add(endRowField);
    solvePanel.add(endColField);
    solvePanel.add(solveModeCombo);
    solvePanel.add(solveBtn);
    solvePanel.add(trainBtn);
    mazeControls.add(solvePanel);

    JPanel mazeTab = new JPanel(new BorderLayout(10, 10));
    mazeTab.add(mazePanel, BorderLayout.CENTER);
    mazeTab.add(mazeControls, BorderLayout.SOUTH);

    // --- Вкладка пещеры ---
    cavePanel = new CavePanel();
    birthLimitSpinner = new JSpinner(new SpinnerNumberModel(4, 0, 7, 1));
    deathLimitSpinner = new JSpinner(new SpinnerNumberModel(3, 0, 7, 1));
    autoDelaySpinner = new JSpinner(new SpinnerNumberModel(300, 50, 5000, 50));
    caveRowsSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 50, 1));
    caveColsSpinner = new JSpinner(new SpinnerNumberModel(20, 1, 50, 1));
    initChanceSpinner = new JSpinner(new SpinnerNumberModel(0.45, 0.0, 1.0, 0.05));
    initChanceSpinner.setPreferredSize(new java.awt.Dimension(70, 26));

    JButton loadCaveBtn = new JButton("Загрузить");
    JButton saveCaveBtn = new JButton("Сохранить");
    JButton genCaveBtn = new JButton("Генерировать");
    JButton stepBtn = new JButton("Шаг");
    JButton autoBtn = new JButton("Авто");
    JButton stopBtn = new JButton("Стоп");

    loadCaveBtn.addActionListener(e -> loadCave());
    saveCaveBtn.addActionListener(e -> saveCave());
    genCaveBtn.addActionListener(e -> generateCave());
    stepBtn.addActionListener(e -> stepCave());
    autoBtn.addActionListener(e -> startAutoCave());
    stopBtn.addActionListener(e -> stopAutoCave());

    JPanel caveControls = new JPanel();
    caveControls.setLayout(new GridLayout(0, 1, 5, 5));

    JPanel caveFilePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    caveFilePanel.setBorder(BorderFactory.createTitledBorder("Файл"));
    caveFilePanel.add(loadCaveBtn);
    caveFilePanel.add(saveCaveBtn);
    caveControls.add(caveFilePanel);

    JPanel caveGenPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    caveGenPanel.setBorder(BorderFactory.createTitledBorder("Генерация"));
    caveGenPanel.add(new JLabel("Строки:"));
    caveGenPanel.add(caveRowsSpinner);
    caveGenPanel.add(new JLabel("Столбцы:"));
    caveGenPanel.add(caveColsSpinner);
    caveGenPanel.add(new JLabel("Шанс:"));
    caveGenPanel.add(initChanceSpinner);
    caveGenPanel.add(genCaveBtn);
    caveControls.add(caveGenPanel);

    JPanel caveParamsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    caveParamsPanel.setBorder(BorderFactory.createTitledBorder("Параметры автомата"));
    caveParamsPanel.add(new JLabel("Рождение:"));
    caveParamsPanel.add(birthLimitSpinner);
    caveParamsPanel.add(new JLabel("Смерть:"));
    caveParamsPanel.add(deathLimitSpinner);
    caveControls.add(caveParamsPanel);

    JPanel caveSimPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    caveSimPanel.setBorder(BorderFactory.createTitledBorder("Симуляция"));
    caveSimPanel.add(stepBtn);
    caveSimPanel.add(autoBtn);
    caveSimPanel.add(stopBtn);
    caveSimPanel.add(new JLabel("Задержка (мс):"));
    caveSimPanel.add(autoDelaySpinner);
    caveControls.add(caveSimPanel);

    JPanel caveTab = new JPanel(new BorderLayout(10, 10));
    caveTab.add(cavePanel, BorderLayout.CENTER);
    caveTab.add(caveControls, BorderLayout.SOUTH);

    JTabbedPane tabbedPane = new JTabbedPane();
    tabbedPane.addTab("Лабиринт", mazeTab);
    tabbedPane.addTab("Пещера", caveTab);
    add(tabbedPane);

    // pack() с trainBtn видимым, чтобы зарезервировать место
    trainBtn.setVisible(true);
    pack();
    trainBtn.setVisible(false);
    setMinimumSize(getSize());
    setLocationRelativeTo(null);
  }

  // === Файловый диалог ===

  private JFileChooser createFileChooser(String title) {
    JFileChooser chooser = new JFileChooser(lastDirectory);
    chooser.setDialogTitle(title);
    return chooser;
  }

  private void rememberDirectory(JFileChooser chooser) {
    java.io.File selected = chooser.getSelectedFile();
    if (selected != null) {
      lastDirectory = selected.getParentFile();
    }
  }

  // === Лабиринт: загрузка/генерация ===

  private void loadMaze() {
    JFileChooser chooser = createFileChooser("Выберите файл лабиринта");
    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      rememberDirectory(chooser);
      try {
        currentMaze = MazeFileHandler.load(chooser.getSelectedFile().getAbsolutePath());
        invalidateQCache();
        mazePanel.setMaze(currentMaze);
        endRowField.setText(String.valueOf(currentMaze.getRows()));
        endColField.setText(String.valueOf(currentMaze.getCols()));
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Ошибка загрузки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void generateMaze() {
    int rows = (Integer) mazeRowsSpinner.getValue();
    int cols = (Integer) mazeColsSpinner.getValue();
    EllerMazeGenerator generator = new EllerMazeGenerator();
    currentMaze = generator.generate(rows, cols);
    invalidateQCache();
    mazePanel.setMaze(currentMaze);
    endRowField.setText(String.valueOf(rows));
    endColField.setText(String.valueOf(cols));
  }

  private void invalidateQCache() {
    cachedAgent = null;
    cachedAgentMaze = null;
    cachedGoalRow = -1;
    cachedGoalCol = -1;
  }

  // === Решение ===

  private void solveMaze() {
    if (currentMaze == null) {
      JOptionPane.showMessageDialog(this, "Сначала загрузите или сгенерируйте лабиринт.");
      return;
    }
    try {
      int sr = Integer.parseInt(startRowField.getText().trim()) - 1;
      int sc = Integer.parseInt(startColField.getText().trim()) - 1;
      int er = Integer.parseInt(endRowField.getText().trim()) - 1;
      int ec = Integer.parseInt(endColField.getText().trim()) - 1;

      if (!currentMaze.isInBounds(sr, sc) || !currentMaze.isInBounds(er, ec)) {
        JOptionPane.showMessageDialog(this,
            "Координаты вне лабиринта. Допустимый диапазон: 1.."
                + currentMaze.getRows() + " (строки), 1.." + currentMaze.getCols() + " (столбцы).");
        return;
      }

      if (solveModeCombo.getSelectedIndex() == 0) {
        solveBfs(sr, sc, er, ec);
      } else {
        solveQLearning(sr, sc, er, ec);
      }
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this, "Введите корректные числовые координаты.");
    }
  }

  private void solveBfs(int sr, int sc, int er, int ec) {
    mazePanel.clearQVisualization();
    BfsSolver solver = new BfsSolver();
    List<int[]> path = solver.solve(currentMaze, sr, sc, er, ec);
    if (path.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Путь не найден!");
    } else {
      mazePanel.setSolution(path);
    }
  }

  /** Путь из кешированного агента. Требует предварительного обучения. */
  private void solveQLearning(int sr, int sc, int er, int ec) {
    boolean cacheValid =
        cachedAgent != null
            && cachedAgentMaze == currentMaze
            && cachedGoalRow == er
            && cachedGoalCol == ec;

    if (!cacheValid) {
      JOptionPane.showMessageDialog(this,
          "Агент не обучен для текущего лабиринта и цели.\n"
              + "Нажмите «Обучить» для запуска Q-Learning обучения.");
      return;
    }

    List<int[]> path = cachedAgent.getPath(sr, sc);
    mazePanel.setQVisualization(
        cachedAgent.getMaxQValues(), cachedAgent.getBestActions(), null);

    if (path.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Q-Learning не нашёл путь.");
    } else {
      mazePanel.setSolution(path);
    }
  }

  // === Q-Learning: обучение ===

  private void trainAgent() {
    if (currentMaze == null) {
      JOptionPane.showMessageDialog(this, "Сначала загрузите или сгенерируйте лабиринт.");
      return;
    }
    try {
      int er = Integer.parseInt(endRowField.getText().trim()) - 1;
      int ec = Integer.parseInt(endColField.getText().trim()) - 1;

      if (!currentMaze.isInBounds(er, ec)) {
        JOptionPane.showMessageDialog(this,
            "Конечная точка вне лабиринта. Допустимый диапазон: 1.."
                + currentMaze.getRows() + " (строки), 1.."
                + currentMaze.getCols() + " (столбцы).");
        return;
      }
      runTraining(er, ec);
    } catch (NumberFormatException ex) {
      JOptionPane.showMessageDialog(this, "Введите корректные числовые координаты конечной точки.");
    }
  }

  /** Обучение в фоновом потоке (SwingWorker) с визуализацией на каждом batch. */
  private void runTraining(int er, int ec) {
    solveBtn.setEnabled(false);
    trainBtn.setEnabled(false);
    mazePanel.setSolution(null);

    // Адаптивное количество эпизодов: cells × ln(cells) × 5
    final int cells = currentMaze.getRows() * currentMaze.getCols();
    final int safetyFactor = 5;
    final int totalEpisodes =
        (int) Math.round(cells * Math.log(cells) * safetyFactor);
    final int batchSize = Math.max(100, totalEpisodes / 50);
    final int numBatches = (int) Math.ceil((double) totalEpisodes / batchSize);

    QLearningAgent agent = new QLearningAgent(currentMaze, er, ec);
    agent.autoTune(totalEpisodes);

    SwingWorker<Void, double[][]> worker = new SwingWorker<>() {

      @Override
      protected Void doInBackground() {
        for (int batch = 0; batch < numBatches; batch++) {
          agent.trainBatch(batchSize);
          publish(agent.getMaxQValues());
        }
        return null;
      }

      @Override
      protected void process(List<double[][]> chunks) {
        double[][] latestMaxQ = chunks.get(chunks.size() - 1);
        int[][] latestActions = agent.getBestActions();
        int trained = agent.getTotalEpisodesTrained();
        String info = String.format("Эпизод: %d/%d  epsilon: %.3f",
            trained, totalEpisodes, agent.getEpsilon());
        mazePanel.setQVisualization(latestMaxQ, latestActions, info);
      }

      @Override
      protected void done() {
        cachedAgent = agent;
        cachedAgentMaze = currentMaze;
        cachedGoalRow = er;
        cachedGoalCol = ec;

        String info = String.format("Обучение завершено: %d эпизодов", totalEpisodes);
        mazePanel.setQVisualization(
            agent.getMaxQValues(), agent.getBestActions(), info);

        solveBtn.setEnabled(true);
        trainBtn.setEnabled(true);

        JOptionPane.showMessageDialog(MainFrame.this,
            "Обучение завершено.\nНажмите «Решить» для построения маршрута.");
      }
    };

    worker.execute();
  }

  // === Сохранение ===

  private void saveMaze() {
    if (currentMaze == null) {
      JOptionPane.showMessageDialog(this, "Нет лабиринта для сохранения.");
      return;
    }
    JFileChooser chooser = createFileChooser("Сохранить лабиринт");
    chooser.setSelectedFile(new java.io.File(
        "maze_" + currentMaze.getRows() + "x" + currentMaze.getCols() + ".txt"));
    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
      rememberDirectory(chooser);
      try {
        MazeFileHandler.save(currentMaze, chooser.getSelectedFile().getAbsolutePath());
        JOptionPane.showMessageDialog(this, "Лабиринт сохранён!");
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Ошибка сохранения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  // === Пещера ===

  private void loadCave() {
    JFileChooser chooser = createFileChooser("Выберите файл пещеры");
    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      rememberDirectory(chooser);
      try {
        currentCave = CaveFileHandler.load(chooser.getSelectedFile().getAbsolutePath());
        cavePanel.setCave(currentCave);
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Ошибка загрузки: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void generateCave() {
    int rows = (Integer) caveRowsSpinner.getValue();
    int cols = (Integer) caveColsSpinner.getValue();
    double initChance = (Double) initChanceSpinner.getValue();
    CaveGenerator generator = new CaveGenerator();
    currentCave = generator.initialize(rows, cols, initChance);
    cavePanel.setCave(currentCave);
  }

  private void saveCave() {
    if (currentCave == null) {
      JOptionPane.showMessageDialog(this, "Нечего сохранять.");
      return;
    }
    JFileChooser chooser = createFileChooser("Сохранить пещеру");
    chooser.setSelectedFile(new java.io.File(
        "cave_" + currentCave.getRows() + "x" + currentCave.getCols() + ".txt"));
    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
      rememberDirectory(chooser);
      try {
        CaveFileHandler.save(currentCave, chooser.getSelectedFile().getAbsolutePath());
        JOptionPane.showMessageDialog(this, "Пещера сохранена!");
      } catch (Exception ex) {
        JOptionPane.showMessageDialog(this,
            "Ошибка сохранения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void stepCave() {
    if (currentCave == null) {
      JOptionPane.showMessageDialog(this, "Сначала загрузите пещеру.");
      return;
    }
    int birth = (Integer) birthLimitSpinner.getValue();
    int death = (Integer) deathLimitSpinner.getValue();
    boolean changed = currentCave.step(birth, death);
    cavePanel.setCave(currentCave);
    if (!changed) {
      JOptionPane.showMessageDialog(this, "Пещера стабилизировалась.");
    }
  }

  private void startAutoCave() {
    if (currentCave == null) {
      JOptionPane.showMessageDialog(this, "Сначала загрузите пещеру.");
      return;
    }
    stopAutoCave();
    int delay = (Integer) autoDelaySpinner.getValue();
    autoTimer = new Timer(delay, e -> {
      int birth = (Integer) birthLimitSpinner.getValue();
      int death = (Integer) deathLimitSpinner.getValue();
      boolean changed = currentCave.step(birth, death);
      cavePanel.setCave(currentCave);
      if (!changed) {
        stopAutoCave();
        JOptionPane.showMessageDialog(this, "Пещера стабилизировалась.");
      }
    });
    autoTimer.start();
  }

  private void stopAutoCave() {
    if (autoTimer != null) {
      autoTimer.stop();
      autoTimer = null;
    }
  }

  // === Точка входа ===

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      MainFrame frame = new MainFrame();
      frame.setVisible(true);
    });
  }
}
