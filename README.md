Qualore
==============
For reasons unknown to mankind Mojang doesn't add Quartz walls or Smooth Stone Stairs. Qualore does.
The list of additions can be found below, releases on GitHub and Modrinth.

Fabric 1.0.0
=========
Download the JAR for your exact Minecraft version from [GitHub Releases](https://github.com/TempoAres/qualore-1.21.1/releases).
Install Fabric Loader 0.20.1 or later, the matching Fabric API and Qualore on both client and server.

[Build and verify a release](release/README.md) for any of the 24 supported versions from 1.16.1 through 26.4.1.
The two 1.16 builds omit the three trapdoors made from deepslate or tuff.

Developing on Minecraft 1.21.1
=========
Use JDK 21. Run `./gradlew build` on Linux or macOS, or `.\gradlew.bat build` on Windows.
Install the JAR from `build/libs` without the `-sources` suffix alongside Fabric API for Minecraft 1.21.1.

Run `./gradlew runGametest` to test ladder climbing, hand and redstone controls, and mining drops.
After editing the data providers, run `./gradlew runDatagen` before rebuilding.

Trapdoors and ladders
=========
Open a trapdoor directly above the top ladder, with both facing the same direction.
You can climb through either a top or bottom trapdoor. Closing it stops the climb.
All 14 materials work by hand and with redstone. Use a pickaxe to collect them.

Crafting
=========
Craft two trapdoors with six matching blocks in two adjacent columns, like a door.
Use the base material named in the list below. For example, End Stone Trapdoors use plain End Stone.

To craft three Red Nether Brick Fences, fill two rows. In each row, put one Nether Brick item between two Red Nether Bricks blocks.
Six Red Nether Bricks in two full rows still make vanilla walls.

Addition List
=========
* Stairs/Slabs/Walls
  * Smooth Stone: Stair, Wall
  * Stone: Wall
  * Polished Granite/Diorite/Andesite: Wall
  * Smooth Sandstone: Wall
  * Smooth Red Sandstone: Wall
  * Cut Sandstone: Stair, Wall
  * Cut Red Sandstone: Stair, Wall
  * Prismarine Brick: Wall
  * Dark Prismarine: Wall
  * Purpur: Wall
  * Quartz: Wall
  * Smooth Quartz: Wall
  * End Stone: Stair, Slab, Wall
* Fences/Gates
  * Nether Brick: Gate
  * Red Nether Brick: Fence, Gate
* Trapdoors:
  * Stone
  * Andesite/Diorite/Granite
  * Polished Deepslate
  * Deepslate Tiles
  * Tuff
  * Sandstone/Red Sandstone
  * Prismarine Brick
  * Blackstone
  * End Stone
  * Purpur
  * Quartz
