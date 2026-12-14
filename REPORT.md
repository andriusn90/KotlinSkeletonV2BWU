# Implementation and validation report

## Target selection

The [organization inventory](https://github.com/orgs/BotWithUs/repositories) and separate reference clones confirmed all requested repositories exist. The public Maven index distinguishes V1 artifacts from the Java host's `com.botwithus:bot-api`. Its 1.5.0 binary, Gradle metadata, source archive and matching host tag agree on Java 25. JDK 24 rejected the API module descriptor with unsupported class version 69. The older skeleton's `net.botwithus.api:api` and `net.botwithus.imgui:imgui` coordinates were absent from the indexed Maven checkout.

The standalone project follows the released host's `BotScript` SPI. The [README](README.md) contains the project layout, four-way comparison, exact dependencies, build commands and installation steps. The [Kotlin compatibility table](https://kotlinlang.org/docs/gradle-configure-project.html) covers the host's Gradle 9.5.1 wrapper with Kotlin 2.4.20. No gameplay, navigation, coroutine, XAPI or Kotlin reflection dependency was needed.

## Reference revisions

All repositories belong to BotWithUs. Each revision below identifies the checkout or historical change examined.

| Repository | Commit | Finding |
| --- | --- | --- |
| [BWUJavaScriptingFramework v1.5.0](https://github.com/BotWithUs/BWUJavaScriptingFramework/tree/v1.5.0) | `d4ff7922e5d25452677cb50498ebd0e8491ea9cc` | Release loader, runner, UI, example, test fixtures and dependency versions |
| BWUJavaScriptingFramework develop | `cfa95e48fff83569a92ddbfe5438e95309644350` | Cross-check of loader and Gradle wrapper source |
| [maven](https://github.com/BotWithUs/maven) | `808a3a29d46ed70bba674dbf0e642694e90ee5d8` | Published API, test support, metadata and sources |
| [BwuV2ScriptSkeleton](https://github.com/BotWithUs/BwuV2ScriptSkeleton) | `954aab10f2197adea0591886fe1ee7d6f5a91655` | Java 24 root sample, example module descriptors and DooglePicker |
| [BwuScriptKotlinSkeleton](https://github.com/BotWithUs/BwuScriptKotlinSkeleton) | `e93c08f662aa6e2411d329d751a5c67686c50049` | Kotlin properties, separate UI and initialization |
| [BwuScriptJavaSkeleton](https://github.com/BotWithUs/BwuScriptJavaSkeleton) | `013f8bed822e1d7dee196401d346f6186685ed65` | V1 constructor, loop, enum, registration and packaging |
| [BotWithUs-V2-API](https://github.com/BotWithUs/BotWithUs-V2-API) | `a5ddfe497f27628df4ab4d5579f86d70c9c1b7c3` | Older Script, Info and LocalRepository contract |
| [BWU-V2-XAPI-KT](https://github.com/BotWithUs/BWU-V2-XAPI-KT) | `277c0c2b1d9ef2c8bec0a79189bee4809b908b6d` | Kotlin extensions tied to older API and XAPI |
| [SkeletonPermissiveScript](https://github.com/BotWithUs/SkeletonPermissiveScript) | `cd27d8191fdf3913002edc57b7364790a991b8c7` | Older snapshot dependencies |
| [BwuWiki](https://github.com/BotWithUs/BwuWiki) | `c2ea66f288ad68ec5efd7e492d77488b9495c862` | First-script tutorial uses V1 LoopingScript |
| [launcher-guide](https://github.com/BotWithUs/launcher-guide) | `f3d1a7f565e07d7f97e784a6aaee5edf2d4433e8` | Launcher documentation, no script SPI dependency |

The V2 skeleton had no tags. `eb41dbfa697858645e2a1d0dd2df2c1090025709` added a minimal Kotlin Script subclass. `2e320f1b84e9c2c695a54c2f71e092ad87f4f643` removed it. `c8f9a73d3bcc83dc854d3dcb890c55252191998e` introduced the Kotlin DooglePicker example and is also the tip of the alternate sadness-herbcleaner3000 branch. Its JPMS service pattern remains useful. Its superclass and provider service changed in the released host.

## Results on Windows

- Temurin 25.0.5.1+2 and the checksum-pinned Gradle wrapper ran `.\gradlew.bat clean build test check dependencies --warning-mode all`. Dependency resolution, compilation and verification passed without compiler warnings or failed dependencies. The final offline run and a fresh local clone produced identical JARs.
- Six JUnit tests passed with no skips. Four use BotWithUs test support for null and present players, read-only behavior, configuration bounds, tick toggling, unsubscription and restart. Two inspect archive contents and discover the provider in isolated module layers without a parent Kotlin runtime.
- `jar --validate` passed. `jar --describe-module` and `javap -v` confirmed one named module, the BotScript provider, public no-arg constructor, runtime ScriptManifest, Java 25 bytecode and callback signatures. The archive has no duplicate entries or bundled host classes.
- Output is `build/libs/BwuV2ScriptKotlinSkeleton-1.0.0.jar`. SHA-256 is `0c339524e37e29f853564673be6f7a7ed0ae92930ce77e95ddd3391224cc2859` for the tested build.
- A separate temporary harness compiled the release's LocalScriptLoader and its staging helpers. With the API, logging, ImGui and test support on the module path, it discovered one provider, started it with MockScriptContext, published a tick, checked the 1000 ms delay and stopped it. Native ImGui 1.90.0 generated 338 and 344 vertices for two running frames and 76 for the stopped frame. The subsequent loop returned -1.
- No configured live BotWithUs host and connected game client were available. Authentication, real event delivery, persisted host settings, interactive controls and full client rendering still require a live smoke test. Linux, macOS and IDE imports were not run. The temporary smoke harness and reference clones are outside this repository.
