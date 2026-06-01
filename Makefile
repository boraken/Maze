# ============================================================
# Makefile — Maze project
# ============================================================
# Desktop (Swing): all, install, uninstall, clean, dvi, dist, tests
# Web (Spring Boot): web, web-build, web-run, web-test
# ============================================================

INSTALL_DIR ?= $(HOME)/maze-app
SRC_DIR = src/main/java
TEST_DIR = src/test/java
BUILD_DIR = build
DIST_DIR = dist
DOC_DIR = build/docs/javadoc

JAR_NAME = maze.jar

JUNIT_JAR = lib/junit-platform-console-standalone-1.10.0.jar
JUNIT_URL = https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.0/junit-platform-console-standalone-1.10.0.jar

# Исключаем Spring Boot-классы (собираются только через Gradle)
SPRING_EXCLUDES = MazeApplication.java MazeController.java CaveController.java QLearningService.java MazeDto.java CaveDto.java ApiTypes.java
SOURCES = $(shell find $(SRC_DIR) -name "*.java" $(patsubst %,! -name "%",$(SPRING_EXCLUDES)))
TEST_SOURCES = $(shell find $(TEST_DIR) -name "*.java")

.PHONY: all run install uninstall clean dvi dist tests check-gradle web web-build web-run web-test

all: $(BUILD_DIR)/$(JAR_NAME)

$(BUILD_DIR)/$(JAR_NAME): $(SOURCES)
	@echo "=== Compiling sources ==="
	@mkdir -p $(BUILD_DIR)/classes
	javac -d $(BUILD_DIR)/classes -sourcepath $(SRC_DIR) $(SOURCES)
	@echo "=== Creating JAR ==="
	cd $(BUILD_DIR)/classes && jar cfe ../$(JAR_NAME) edu.maze.gui.MainFrame .

run: all
	java -jar $(BUILD_DIR)/$(JAR_NAME)

install: all
	@echo "=== Installing to $(INSTALL_DIR) ==="
	@mkdir -p $(INSTALL_DIR)
	cp $(BUILD_DIR)/$(JAR_NAME) $(INSTALL_DIR)/
	cp -r examples $(INSTALL_DIR)/
	@echo "Done. Run: java -jar $(INSTALL_DIR)/$(JAR_NAME)"

uninstall:
	@echo "=== Removing $(INSTALL_DIR) ==="
	rm -rf $(INSTALL_DIR)

clean:
	@echo "=== Cleaning ==="
	rm -rf $(BUILD_DIR) $(DIST_DIR) .gradle

dvi: check-gradle
	@echo "=== Generating javadoc (via Gradle) ==="
	$(GRADLEW) javadoc
	@echo "Docs created in $(DOC_DIR)/"

dist: all
	@echo "=== Creating distribution ==="
	@rm -rf $(DIST_DIR)/maze-1.0
	@mkdir -p $(DIST_DIR)/maze-1.0
	cp -r src Makefile README.md examples \
		build.gradle.kts settings.gradle.kts gradle .gitignore \
		$(DIST_DIR)/maze-1.0/
	@if [ -f gradlew ]; then cp gradlew $(DIST_DIR)/maze-1.0/; fi
	@if [ -f gradlew.bat ]; then cp gradlew.bat $(DIST_DIR)/maze-1.0/; fi
	cd $(DIST_DIR) && tar czf maze-1.0.tar.gz maze-1.0
	@rm -rf $(DIST_DIR)/maze-1.0
	@echo "Archive: $(DIST_DIR)/maze-1.0.tar.gz"

$(JUNIT_JAR):
	@echo "=== Downloading JUnit Platform ==="
	@mkdir -p lib
	curl -fSL -o $(JUNIT_JAR) $(JUNIT_URL)

tests: all $(JUNIT_JAR)
	@echo "=== Compiling tests ==="
	@mkdir -p $(BUILD_DIR)/test-classes
	javac -d $(BUILD_DIR)/test-classes \
		-cp $(BUILD_DIR)/classes:$(JUNIT_JAR) \
		-sourcepath $(TEST_DIR) $(TEST_SOURCES)
	@echo "=== Running tests ==="
	java -jar $(JUNIT_JAR) \
		-cp $(BUILD_DIR)/classes:$(BUILD_DIR)/test-classes \
		--scan-classpath

# ============================================================
# Web (Spring Boot) — автогенерация gradlew при отсутствии
# ============================================================

GRADLEW = ./gradlew
GRADLE_VERSION = 9.4.1

check-gradle:
	@if [ ! -f $(GRADLEW) ]; then \
		echo "=== gradlew not found, generating... ==="; \
		gradle wrapper --gradle-version $(GRADLE_VERSION); \
	fi

web: check-gradle
	@echo "=== Starting Spring Boot (http://localhost:8080) ==="
	$(GRADLEW) bootRun

web-build: check-gradle
	@echo "=== Building Spring Boot JAR ==="
	$(GRADLEW) build -x test

web-run: web-build
	@echo "=== Running Spring Boot JAR (http://localhost:8080) ==="
	java --enable-native-access=ALL-UNNAMED -jar $$(find build/libs -name 'maze-*.jar' -not -name '*-plain.jar' | head -1)

web-test: check-gradle
	@echo "=== Running Spring Boot tests ==="
	$(GRADLEW) test --rerun
