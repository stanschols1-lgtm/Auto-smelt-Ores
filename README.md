# Example Mod for Minecraft 1.21.1 (Fabric)

A minimal, build-ready Fabric mod project for **Minecraft Java Edition 1.21.1**.

## Versions

- Minecraft: `1.21.1`
- Yarn mappings: `1.21.1+build.1`
- Fabric Loader: `0.19.2`
- Fabric API: `0.116.13+1.21.1`
- Gradle: `8.7`
- Loom: `1.6.12`
- Java: `21`

## Building

```bash
./gradlew build
```

The mod JAR will be at `build/libs/example_mod-1.0.0.jar`.

> **Note:** If `gradle/wrapper/gradle-wrapper.jar` is missing, run the following once (requires a local Gradle installation) or download the official Gradle 8.7 distribution and copy the wrapper jar:
> ```bash
> gradle wrapper --gradle-version 8.7
> ```

## Requirements

- JDK 21
- Internet access on first build (to download Minecraft + dependencies)

## Project Structure

```
src/main/java/com/example/mod/ExampleMod.java
src/main/resources/fabric.mod.json
build.gradle
gradle.properties
settings.gradle
```

Feel free to rename the mod ID, name, and package as needed.
