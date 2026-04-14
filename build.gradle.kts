/*
 * build.gradle.kts — Gradle Kotlin DSL, Spring Boot 3.3
 *
 * Сборка:
 *   ./gradlew bootRun         — запуск (localhost:8080)
 *   ./gradlew build           — компиляция + тесты + JAR
 *   ./gradlew build -x test   — без тестов
 *   ./gradlew test            — тесты
 *   ./gradlew javadoc         — документация
 */

plugins {
    java
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
}

group = "edu.maze"
version = "0.1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<Test>("test") {
    useJUnitPlatform()

    testLogging {
        events("passed", "failed", "skipped")
        showExceptions = true
        showCauses = true
        showStackTraces = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }

    addTestListener(object : TestListener {
        override fun beforeSuite(suite: TestDescriptor) {}
        override fun beforeTest(testDescriptor: TestDescriptor) {}
        override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {}
        override fun afterSuite(suite: TestDescriptor, result: TestResult) {
            if (suite.parent == null) {
                println("\n=== Test Summary ===")
                println("Tests: ${result.testCount}, Passed: ${result.successfulTestCount}, " +
                        "Failed: ${result.failedTestCount}, Skipped: ${result.skippedTestCount}")
                println("Time: ${(result.endTime - result.startTime)}ms")
            }
        }
    })
}

tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    jvmArgs = listOf(
        "-Dfile.encoding=UTF-8",
        "--enable-native-access=ALL-UNNAMED"
    )
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName.set("${rootProject.name}-${project.version}.jar")
}

tasks.named<Javadoc>("javadoc") {
    source = sourceSets["main"].allJava
    options.encoding = "UTF-8"
    (options as StandardJavadocDocletOptions).apply {
        charSet = "UTF-8"
        docEncoding = "UTF-8"
        addBooleanOption("Xdoclint:none", true)
    }
    isFailOnError = false
}
