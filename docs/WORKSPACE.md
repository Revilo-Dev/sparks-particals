# Sparks workspace

## Layout

- `core`: Java 21 code without Minecraft dependencies; currently format identity/version constants only.
- `neoforge-1.21.1`: Java 21 bootstrap, NeoForge 21.1.266.
- `neoforge-26.3`: Java 25 bootstrap, NeoForge 26.3.0.114.
- `docs`: product report, future build prompt and proposed data contract.

Each platform compiles the shared core sources into its JAR. No separate core JAR is needed. Both target mods use ID `sparks`; install only the matching artifact. The legacy root `src` is excluded from the builds. Previously deleted LevelUP code remains deleted.

## Build and launch

The wrapper pins Gradle 9.2.1; ModDevGradle is 2.0.148. Install JDK 21 and JDK 25. The Java split follows the official [1.21.1 MDK](https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle) and [26.3 MDK](https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle). These are pinned baseline versions, not a claim to be the latest.

```bat
gradlew.bat build
gradlew.bat :neoforge-1.21.1:runClient
gradlew.bat :neoforge-26.3:runClient
gradlew.bat :neoforge-1.21.1:runServer
gradlew.bat :neoforge-26.3:runServer
```

Use `./gradlew` on Unix. Outputs are under each platform's `build/libs`. Client launch downloads assets as needed. The NeoForge development launcher may set development EULA acceptance automatically and create a test world; this occurred during verification. Production server EULA handling is separate. Development server ports are 25571 (1.21.1) and 25573 (26.3).

Open root `settings.gradle` in IntelliJ and import Gradle. Use JDK 21 or newer for Gradle; each module chooses its own toolchain. If installations are not discovered, configure `org.gradle.java.installations.paths` in personal Gradle properties or via `-P`. Do not commit machine-specific paths.

Example for this machine:

```bat
gradlew.bat build -Porg.gradle.java.installations.paths=C:\Users\revil\.jdks\ms-21.0.8,C:\Users\revil\.jdks\temurin-25.0.1
```

## Build environment

The sandbox needs approval to write lock files in the existing Gradle user cache. If Java reports PKIX errors on Windows, the following uses the operating system's trusted roots while preserving certificate verification:

```bat
gradlew.bat build -Djavax.net.ssl.trustStoreType=Windows-ROOT -Djavax.net.ssl.trustStore=NONE
```

Pass these flags to Gradle directly so they reach NeoForm Runtime. Offline Gradle mode does not guarantee the runtime avoids launcher-manifest requests. Never disable TLS verification to work around this.

## Verification

The final verification entry below records actual results. A compiled bootstrap does not prove editor, playback, lighting, in-game launch or multiplayer functionality.

### Results — 2 December 2026

- Gradle wrapper generated successfully.
- Shared core and both platform builds passed; runtime and sources JARs produced. No unit tests exist in this minimal bootstrap.
- Both dedicated-server launches logged Sparks loaded and reached Minecraft ready state. The initial concurrent launch caused a default-port conflict; isolated ports were added and 1.21.1 startup was repeated successfully.
- Initial game JVMs logged authentication-service certificate failures. Explicit trust-store settings are now forwarded to game launches; generated server launch configurations were verified, but a full launch after that forwarding change was not repeated.
- Final build and both prepareServerRun tasks passed. Both generated configurations contain their distinct ports and explicit trust-store settings.
- Test servers stopped; process inspection found no remaining Sparks game JVMs. Generated worlds/logs remain in ignored module run directories.
- Proposed effect JSON parses; this is syntax validation only, not an implemented schema/runtime check.
- git diff --check passed.
- Client UI, multiplayer, editor, export/runtime and emitted light have not been implemented or tested.
