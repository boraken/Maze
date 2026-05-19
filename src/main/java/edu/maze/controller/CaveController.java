package edu.maze.controller;

import edu.maze.dto.ApiTypes;
import edu.maze.dto.CaveDto;
import edu.maze.generator.CaveGenerator;
import edu.maze.io.CaveFileHandler;
import edu.maze.model.Cave;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST-контроллер пещер ({@code /api/cave/*}).
 *
 * <p>Stateless: клиент передаёт состояние пещеры в каждом запросе.</p>
 */
@RestController
@RequestMapping("/api/cave")
public class CaveController {

  @PostMapping("/generate")
  public CaveDto generate(@RequestBody ApiTypes.CaveGenerateRequest req) {
    CaveGenerator generator = new CaveGenerator();
    Cave cave = generator.initialize(req.getRows(), req.getCols(), req.getInitChance());
    return CaveDto.fromModel(cave);
  }

  /** Один шаг автомата. Возвращает новое состояние и флаг изменения. */
  @PostMapping("/step")
  public ApiTypes.CaveStepResponse step(@RequestBody ApiTypes.CaveStepRequest req) {
    Cave cave = req.getCave().toModel();
    boolean changed = cave.step(req.getBirthLimit(), req.getDeathLimit());
    return new ApiTypes.CaveStepResponse(CaveDto.fromModel(cave), changed);
  }

  @PostMapping("/parse")
  public ResponseEntity<?> parse(@RequestBody ApiTypes.ParseRequest req) {
    try {
      Cave cave = CaveFileHandler.fromString(req.getText());
      return ResponseEntity.ok(CaveDto.fromModel(cave));
    } catch (Exception e) {
      return ResponseEntity.badRequest()
          .body(new ApiTypes.ErrorResponse(e.getMessage()));
    }
  }

  @PostMapping("/serialize")
  public ApiTypes.SerializeResponse serialize(@RequestBody CaveDto caveDto) {
    return new ApiTypes.SerializeResponse(CaveFileHandler.toText(caveDto.toModel()));
  }
}
