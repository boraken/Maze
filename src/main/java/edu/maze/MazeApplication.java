package edu.maze;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа Spring Boot.
 *
 * <p>Автоконфигурация: Tomcat (порт 8080), Jackson (JSON),
 * компонент-сканирование текущего пакета и подпакетов.
 * Статика из {@code resources/static/} отдаётся автоматически.</p>
 */
@SpringBootApplication
public class MazeApplication {

  public static void main(String[] args) {
    SpringApplication.run(MazeApplication.class, args);
  }
}
