# AutoSmelt

A simple Fabric mod for **Minecraft 1.21.1** that automatically smelts ores when you mine them.

## Features

When you mine these blocks, you get the smelted version directly:

| Mined Block              | Result              |
|--------------------------|---------------------|
| Iron Ore / Deepslate     | Iron Ingot          |
| Gold Ore / Deepslate     | Gold Ingot          |
| Copper Ore / Deepslate   | Copper Ingot        |
| Nether Gold Ore          | Gold Ingot          |
| **Ancient Debris**       | **Netherite Scrap** |
| Raw Iron / Gold / Copper Block | 9 Ingots     |

Also gives a small amount of XP (more for Ancient Debris).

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

## Installation

1. Install Fabric Loader for Minecraft 1.21.1
2. Put the built JAR into your `mods` folder
3. Make sure you also have Fabric API installed

## License

MIT
