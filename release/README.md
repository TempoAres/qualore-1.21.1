# Qualore 1.0.0 Fabric builds

Use the JAR for your exact Minecraft Java Edition version. Install Fabric Loader 0.20.1 or later and the matching Fabric API. Install Qualore on the client and the server. Each release contains one mod JAR. The game and Fabric API are separate downloads.

The 1.16.1 and 1.16.5 builds include 34 blocks and 74 recipes. They omit the polished deepslate, deepslate tile and tuff trapdoors. All later builds include 37 blocks and 82 recipes. No release adds copper walls.

## Build from source

Use a JDK 25 installation on PATH, Python 3.10+ and curl. From the repository root, run any of the following commands.

```sh
python3 release/build.py 1.16.1
python3 release/build.py --smoke 1.21.1 26.4.1
python3 release/build.py all
```

The build downloads the versions listed in [targets.json](targets.json) from Mojang, Fabric, Modrinth and Maven Central. It caches the game libraries under `.gradle/qualore`. Allow several GB of space for the full matrix. The resulting JARs go to `build/releases`.

The compiler targets the Java version in each Minecraft manifest. For 1.x, Tiny Remapper converts the official client to intermediary and then Yarn names for compilation. It remaps only Qualore back to intermediary for distribution. The 26.x builds use the game's published names directly. The creative tabs, trapdoor and gate constructors, mining rules and rendering integrations vary across versions.

The catalog comes from the block declarations and creative tab order in the 1.21.1 development project. The packager converts the checked-in assets and data to the target version's paths, ingredient and result formats, item models, unlock criteria and loot schema. When changing the data generators, regenerate the 1.21.1 data first with JDK 21 and `./gradlew runDatagen`.

## Verification

Each build checks the archive, model references, tags, loot, translations, ingredients, recipe unlocks and loader entrypoints. The optional `--smoke` check runs the packaged mod with Fabric Loader, Fabric API and the matching vanilla server using `--initSettings` in a temporary directory. It checks the registration count and exit status. It does not start a multiplayer world. Set `JAVA_8`, `JAVA_16`, `JAVA_17`, `JAVA_21` or `JAVA_25` to an appropriate Java executable to override the test runtime for that target.

The Gradle project remains the 1.21.1 development harness. Its `./gradlew runGametest` task covers ladder climbing, manual and redstone operation, and pickaxe harvesting on that version.
