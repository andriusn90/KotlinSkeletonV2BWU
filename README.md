# BwuV2ScriptKotlinSkeleton

An independent Kotlin starter for the [BotWithUs V2 Java host](https://github.com/BotWithUs/BWUJavaScriptingFramework/tree/v1.5.0). It observes local player availability, counts tick events and displays elapsed time. It sends no game actions.

**Target** — Java host v1.5.0, JDK 25, Kotlin/JVM 2.4.20 and Gradle 9.5.1. The published API uses class-file version 69. The older [Java 24 examples](https://github.com/BotWithUs/BwuV2ScriptSkeleton) use a different SPI and dependencies absent from the current public Maven tree. This JAR targets the `BotScript` host only.

## Build

Install a full JDK 25, point `JAVA_HOME` at it and put its `bin` directory on `PATH`. Check `java -version` and `javac -version`. Clone or extract this project and open the directory containing `settings.gradle.kts`. The wrapper downloads Gradle on first use. Dependencies require access to the Gradle Plugin Portal, Maven Central and [BotWithUs Maven](https://github.com/BotWithUs/maven). No credentials or local Maven installation are required.

**Windows PowerShell**

```powershell
.\gradlew.bat clean build test check dependencies
```

**Linux or macOS**

```sh
./gradlew clean build test check dependencies
```

For everyday use, `build` includes tests and packaging. From a ZIP on Unix, run `chmod +x gradlew` if needed. The output is **`build/libs/BwuV2ScriptKotlinSkeleton-1.0.0.jar`**. Builds leave the host directory untouched. The test report is `build/reports/tests/test/index.html`.

- **IntelliJ IDEA** — Open the project directory, trust your checkout, select the wrapper and use JDK 25 for both the project SDK and Gradle JVM. Sync Gradle and run `build`.
- **Visual Studio Code** — Open the same directory with Kotlin language support, Gradle for Java and Java language support for the module descriptor. Launch VS Code with `JAVA_HOME` set to JDK 25, import the Gradle project and use the integrated terminal for the wrapper commands.

## Load on Windows

1. Use a compatible Java host with a legitimate client connection. The host uses Windows transports. The cross-platform build does not require the client.
2. Copy the output JAR into the active scripts directory. The [release loader](https://github.com/BotWithUs/BWUJavaScriptingFramework/blob/v1.5.0/core/src/main/java/com/botwithus/bot/core/runtime/LocalScriptLoader.java) checks the JVM override `-Dbotwithus.scripts.dir=…` first, then an existing `scripts` folder in the host working directory, then `%USERPROFILE%\.botwithus\scripts`. Keep one version per module.
3. Restart the host or use its `reload` command. Find **Kotlin Skeleton** under **Installed scripts** in Advanced mode and start it on a connected client.
4. In **Settings**, edit the loop delay. The script accepts 100–5000 ms and defaults to 1000 ms. In **Script UI**, toggle counting and reset the tick counter. The checkbox affects counting only. Stop and restart to check the session resets.

## How it works

| File | Responsibility |
| --- | --- |
| `src/main/kotlin/botwithus/KotlinSkeleton.kt` | Public no-argument service provider, manifest, logging, live settings and lifecycle |
| `src/main/kotlin/botwithus/ScriptState.kt` | Per-start session, monotonic time, player state and tick listener |
| `src/main/kotlin/botwithus/KotlinSkeletonGraphicsContext.kt` | Host-framed ImGui panel |
| `src/main/java/module-info.java` | JVM module and service registration only |
| `src/test/kotlin/botwithus/` | Lifecycle, configuration, isolated discovery and archive tests |
| `build.gradle.kts`, `gradle/`, `gradlew*` | Toolchain, dependencies, packaging and pinned wrapper |

`onStart` creates a session and registers a listener. `onLoop` reads the nullable local player, publishes `WAITING` or `OBSERVING` and returns the delay in milliseconds. Returning -1 requests termination. `onStop` detaches the session, unregisters the same listener and releases the context. UI and event threads share volatile state and an atomic counter. The UI never reads the game API. Keep ImGui calls inside `render` and let the host supply the window.

| Component | V1 Java | V1 Kotlin | Older V2 Java | Current V2 Kotlin |
| --- | --- | --- | --- | --- |
| Entry | Three-argument LoopingScript | Same via primary constructor | No-arg Script | No-arg BotScript implementation |
| Discovery | script.ini | script.ini | @Info and JPMS in example modules | @ScriptManifest and JPMS provides |
| Execution | onLoop and delays | onLoop and when | activation, run, deactivation | onStart, timed onLoop, onStop |
| UI | Context in constructor | Context in initialize | onDraw with Workspace | getUI and ScriptUI.render |
| State | Enum and accessors | Enum and properties | Example-specific | Session with two observation states |
| Build | Java, XAPI bundled | JVM 20, Kotlin 1.9, XAPI bundled | Java 24, optional Kotlin example | JVM 25, private Kotlin runtime |

The current [Java example](https://github.com/BotWithUs/BWUJavaScriptingFramework/tree/v1.5.0/example-script) and this project share the same service contract. Kotlin provides the no-arg constructor implicitly. No object singleton, static factory, reflection library, `script.ini` or `META-INF/services` file is required. The module descriptor registers the provider with `ServiceLoader`.

The host supplies `com.botwithus:bot-api:1.5.0`, its transitive `org.slf4j:slf4j-api:2.0.16` and `io.github.spair:imgui-java-binding:1.90.0`. They are compile-only for the script. Tests use `bot-test-support:1.5.0`, JUnit Jupiter 5.12.1 and SLF4J Simple. The host does not declare a Kotlin runtime dependency. The JAR embeds only Kotlin stdlib 2.4.20 as a private runtime, dropping its descriptor and manifest. `requires static kotlin.stdlib` allows compilation without demanding that module at runtime. The build patches the compiled Kotlin output into javac's module view so it can check the provider.

## Create your own script

1. Start a repository from these files. Change `rootProject.name` in `settings.gradle.kts` and the group and version in `build.gradle.kts`. Pick a unique module name and update both `module-info.java` and the `--patch-module` argument.
2. Refactor `KotlinSkeleton`, its file and the graphics class in your IDE. Update the fully qualified provider in `provides … with …` and test references. If changing the package, adjust the archive test's allowed package path.
3. Set a unique name, author, description and version in `@ScriptManifest`. Keep the provider public and constructible without arguments.
4. Extend the state and loop, add configuration keys in both config callbacks, and edit `render` for new controls. Keep the loop nonblocking and release resources on stop. Update tests for the new settings and behavior.
5. Clean, build and replace the old JAR. Verify discovery, start, configuration, UI and stop on your host.

## Troubleshooting and verification

- **Unsupported class version 69** — Check the wrapper JVM with `gradlew.bat --version` or `./gradlew --version` and the IDE Gradle JVM. Both need JDK 25 for this setup.
- **Dependency resolution fails** — Check network access to the three repositories above. Use `--refresh-dependencies` after fixing connectivity.
- **Missing script** — Check the host log, active folder, duplicate modules and manifest. Run `jar --describe-module --file build/libs/BwuV2ScriptKotlinSkeleton-1.0.0.jar` and look for the BotScript provider.
- **Missing ImGui or Kotlin classes** — Check the host version and deploy the complete wrapper-built JAR. An IDE class export can omit the runtime or descriptor.
- **Waiting or zero ticks** — A missing player is valid while disconnected. Confirm a live session, incoming tick events and the checkbox setting.

Windows build and isolated tests passed. A separate smoke harness ran the v1.5.0 loader and native ImGui with a mock context. Live connection, host panel interaction and other operating systems remain unverified. See the [implementation report](REPORT.md) for evidence and reference revisions.

## License

GPL-3.0 under [LICENSE](LICENSE). See [NOTICE](NOTICE) for BotWithUs attribution and [Apache-2.0.txt](Apache-2.0.txt) for the Gradle wrapper and Kotlin standard library. This project is independent of BotWithUs.
