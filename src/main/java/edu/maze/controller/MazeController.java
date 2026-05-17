package edu.maze.controller;

import edu.maze.dto.ApiTypes;
import edu.maze.dto.MazeDto;
import edu.maze.generator.EllerMazeGenerator;
import edu.maze.io.MazeFileHandler;
import edu.maze.model.Maze;
import edu.maze.service.QLearningService;
import edu.maze.solver.BfsSolver;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер лабиринтов ({@code /api/maze/*}).
 *
 * <p>Q-Learning flow: init (force) → серия batch → path.
 * Обучение — только по кнопке «Обучить»; «Решить» запрашивает путь.</p>
 */
@RestController
@RequestMapping("/api/maze")
public class MazeController {

  private final QLearningService qlService;

  public MazeController(QLearningService qlService) {
    this.qlService = qlService;
  }

  @PostMapping("/generate")
  public MazeDto generate(@RequestBody ApiTypes.GenerateRequest req) {
    EllerMazeGenerator generator = new EllerMazeGenerator();
    Maze maze = generator.generate(req.getRows(), req.getCols());
    return MazeDto.fromModel(maze);
  }

  @PostMapping("/solve/bfs")
  public ResponseEntity<ApiTypes.PathResponse> solveBfs(
      @RequestBody ApiTypes.SolveRequest req) {
    try {
      Maze maze = req.getMaze().toModel();
      BfsSolver solver = new BfsSolver();
      List<int[]> path = solver.solve(maze,
          req.getStartRow(), req.getStartCol(),
          req.getEndRow(), req.getEndCol());
      return ResponseEntity.ok(new ApiTypes.PathResponse(path));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(new ApiTypes.PathResponse(List.of()));
    }
  }

  // === Q-Learning ===

  /**
   * Инициализация агента с проверкой кеша.
   *
   * @return {@code needsTraining: true} если агент создан заново
   */
  @PostMapping("/qlearning/init")
  public ResponseEntity<Map<String, Boolean>> initQLearning(
      @RequestBody ApiTypes.QlInitRequest req) {
    try {
      Maze maze = req.getMaze().toModel();
      boolean needsTraining = qlService.initTraining(
          maze, req.getGoalRow(), req.getGoalCol(), req.isForce(),
          req.getTotalEpisodes());
      return ResponseEntity.ok(Map.of("needsTraining", needsTraining));
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  /** Проверяет, обучен ли агент (GET — idempotent). */
  @org.springframework.web.bind.annotation.GetMapping("/qlearning/status")
  public Map<String, Boolean> getQLearningStatus() {
    return Map.of("trained", qlService.isTrained());
  }

  /** Порция обучения — возвращает снимок Q-таблицы для визуализации. */
  @PostMapping("/qlearning/batch")
  public ResponseEntity<ApiTypes.QlSnapshotResponse> trainBatch(
      @RequestBody ApiTypes.QlBatchRequest req) {
    try {
      QLearningService.TrainingSnapshot snap = qlService.trainBatch(req.getBatchSize());
      return ResponseEntity.ok(new ApiTypes.QlSnapshotResponse(
          snap.maxQValues(), snap.bestActions(),
          snap.episodesTrained(), snap.epsilon()
      ));
    } catch (Exception e) {
      return ResponseEntity.badRequest().build();
    }
  }

  /**
   * Путь из обученного агента.
   * Валидирует совпадение goalRow/goalCol с целью обучения (defense in depth).
   */
  @PostMapping("/qlearning/path")
  public ResponseEntity<ApiTypes.PathResponse> getQLearningPath(
      @RequestBody ApiTypes.QlPathRequest req) {
    try {
      if (req.getGoalRow() >= 0 && req.getGoalCol() >= 0) {
        if (req.getGoalRow() != qlService.getCachedGoalRow()
            || req.getGoalCol() != qlService.getCachedGoalCol()) {
          return ResponseEntity.badRequest()
              .body(new ApiTypes.PathResponse(List.of()));
        }
      }
      List<int[]> path = qlService.getPath(req.getStartRow(), req.getStartCol());
      return ResponseEntity.ok(new ApiTypes.PathResponse(path));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(new ApiTypes.PathResponse(List.of()));
    }
  }

  // === Парсинг/сериализация ===

  @PostMapping("/parse")
  public ResponseEntity<?> parse(@RequestBody ApiTypes.ParseRequest req) {
    try {
      Maze maze = MazeFileHandler.fromString(req.getText());
      return ResponseEntity.ok(MazeDto.fromModel(maze));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(new ApiTypes.ErrorResponse(e.getMessage()));
    }
  }

  @PostMapping("/serialize")
  public ApiTypes.SerializeResponse serialize(@RequestBody MazeDto mazeDto) {
    return new ApiTypes.SerializeResponse(MazeFileHandler.toText(mazeDto.toModel()));
  }
}
