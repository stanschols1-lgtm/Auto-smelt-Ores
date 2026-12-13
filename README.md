# AutoSmelt

A simple Fabric mod for **Minecraft 1.21.1** that automatically smelts certain ores when you mine them.

## Features

When you mine these ores, you get the smelted version directly:

- Iron Ore / Deepslate Iron Ore → Iron Ingot
- Gold Ore / Deepslate Gold Ore → Gold Ingot
- Copper Ore / Deepslate Copper Ore → Copper Ingot

Also gives a tiny bit of XP (like using a furnace).

## Versions

- Minecraft: `1.21.1`
- Yarn mappings: `1.21.1+build.1`
- Fabric Loader: `0.19.2`
- Fabric API: `0.116.13+1.21.1`
- Java: `21`

## Building

```bash
./gradlew build
```

The mod JAR will be at `build/libs/autosmelt-1.0.0.jar`.

> **Note:** If you get `Could not find or load main class org.gradle.wrapper.GradleWrapperMain`, download the wrapper jar:
> ```bash
> mkdir -p gradle/wrapper
> curl -L -o gradle/wrapper/gradle-wrapper.jar https://github.com/gradle/gradle/raw/v8.10.2/gradle/wrapper/gradle-wrapper.jar
> chmod +x gradlew
> ```

## Installation

1. Install Fabric Loader for Minecraft 1.21.1
2. Put the built JAR into your `mods` folder
3. Make sure you also have Fabric API installed

## License

MIT
