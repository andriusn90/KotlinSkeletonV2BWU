# Maintaining BwuV2ScriptKotlinSkeleton

This repository is a small Kotlin starter for the BotWithUs V2 Java host v1.5.0. Keep the default demonstration passive and reusable.

## Evidence and compatibility

Use the [released Java host](https://github.com/BotWithUs/BWUJavaScriptingFramework/tree/v1.5.0), published API bytecode, sources and [Maven repository](https://github.com/BotWithUs/maven) first. Check the matching example-script, LocalScriptLoader and ScriptRunner. Then consult [V2 Java](https://github.com/BotWithUs/BwuV2ScriptSkeleton), its Kotlin history and DooglePicker, [V1 Kotlin](https://github.com/BotWithUs/BwuScriptKotlinSkeleton), [V1 Java](https://github.com/BotWithUs/BwuScriptJavaSkeleton), then general Kotlin conventions. See REPORT.md for pinned revisions.

Verify every new API method and dependency against the targeted release using sources or javap. Never invent signatures. Do not mix in V1 LoopingScript, script.ini, old Java 24 Script/Info, legacy XAPI or Workspace callbacks. Keep reference clones outside the repository.

## Implementation

- Use idiomatic Kotlin in src/main/kotlin/botwithus. Keep module-info.java as the sole Java descriptor. Preserve a public no-arg BotScript provider, runtime ScriptManifest and JPMS provides declaration.
- Keep lifecycle and configuration in KotlinSkeleton, per-run state in ScriptState.kt and drawing in KotlinSkeletonGraphicsContext. Publish thread-safe state. Never perform game calls from render. Unsubscribe the original listener on stop.
- Use JDK 25, Kotlin/JVM 2.4.20 and the pinned Gradle 9.5.1 wrapper. Keep the patch-module name aligned with module-info.java. Scope host libraries to compilation and tests. Bundle only stdlib without its module descriptor. Keep license notices. Avoid extra frameworks.
- Run `.\gradlew.bat clean build test check dependencies` on Windows or `./gradlew clean build test check dependencies` on Unix. Check the dependency report for failures. Extend lifecycle and packaging tests with behavioral changes. Inspect the built JAR with `jar --describe-module --file` and javap when changing the SPI.
- Keep the isolated loader test independent of the test runner's Kotlin classes. Never claim a mock context proves live compatibility. Document what was actually tested and keep README.md current. Keep credentials, generated files and IDE state out of Git.
