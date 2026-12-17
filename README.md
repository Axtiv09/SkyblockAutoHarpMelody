# Melody Harp

A small client-side Fabric mod that plays Melody's Harp in Hypixel SkyBlock.

> [!WARNING]
> Automating the harp is against Hypixel's rules and **can get your account banned**. Use at your own risk.

## Features
- Clicks notes as they reach the bottom row, including back-to-back notes in one column
- Only active in `Harp - <song>` menus
- Hold **Shift** to pause
- No config, no mixins, one source file

## Requirements
| | Version |
|---|---|
| Minecraft | 26.2 |
| Fabric Loader | 0.19.3+ |
| Fabric API | for 26.2 |
| Java | 25 |

## Installation
1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api).
2. Download the jar from [Releases](../../releases) and put it in your `mods` folder.
3. Open Melody's Harp and start a song.

## Building
Requires JDK 21 to compile (the game itself runs it on Java 25).

```bash
chmod +x gradlew
./gradlew build        # Windows: gradlew.bat build
```

Output: `build/libs/melody-harp-1.4.0-mc26.2.jar`. The build prints the jar's SHA-256 and whether it matches the original release:

`d43b1880a50a4fb68c8e918a20188a9d136272564d98e74f72a10890c2dd994c`

The mod is compiled against the signature-only classes in `src/stubs/`, so the build doesn't download Minecraft. If you change which game or Fabric methods the mod uses, add them to the stubs too.

A byte-identical jar needs the same javac output and zlib (tested with Ubuntu OpenJDK 21.0.13). Other JDKs or distros can give a different hash for a working jar.

## Project layout
```
├── .github/workflows/        CI build + tagged releases
├── gradle/wrapper/           Gradle wrapper
├── src/main/java/            mod source
├── src/main/resources/       fabric.mod.json
├── src/stubs/java/           compile-time API stubs
└── build.gradle              build script
```

## Credits
The approach was worked out with reference to
[thegoettinger/auto-harp](https://github.com/thegoettinger/auto-harp) and
[Commandcracker/Melody-Mod](https://github.com/Commandcracker/Melody-Mod).

## License
[CC0 1.0](LICENSE)
