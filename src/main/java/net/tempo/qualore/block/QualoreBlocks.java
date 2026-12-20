package net.tempo.qualore.block;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.block.*;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.tempo.qualore.QualoreMod;

public class QualoreBlocks {
    // TrapdoorBlock takes its placement and break sounds from the block set.
    private static BlockSetType stoneSet(String name, BlockSoundGroup sounds) {
        return BlockSetTypeBuilder.copyOf(BlockSetType.COPPER)
                .openableByHand(true)
                .soundGroup(sounds)
                .register(Identifier.of(QualoreMod.MOD_ID, name));
    }

    private static final BlockSetType STONE = stoneSet("stone", BlockSoundGroup.STONE);
    private static final BlockSetType TILES = stoneSet("deepslate_tiles", BlockSoundGroup.DEEPSLATE_TILES);
    private static final BlockSetType POLISHED = stoneSet("polished_deepslate", BlockSoundGroup.POLISHED_DEEPSLATE);
    private static final BlockSetType TUFF = stoneSet("tuff", BlockSoundGroup.TUFF);
    private static final WoodType BRICK_GATE = new WoodTypeBuilder()
            .soundGroup(BlockSoundGroup.NETHER_BRICKS)
            .fenceGateOpenSound(SoundEvents.BLOCK_COPPER_DOOR_OPEN)
            .fenceGateCloseSound(SoundEvents.BLOCK_COPPER_DOOR_CLOSE)
            .build(Identifier.of(QualoreMod.MOD_ID, "nether_brick"), STONE);

//Qualore Trapdoors
    public static final Block ANDESITE_TRAPDOOR = registerBlock("andesite_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.ANDESITE).nonOpaque()));
    public static final Block BLACKSTONE_TRAPDOOR = registerBlock("blackstone_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.BLACKSTONE).nonOpaque()));
    public static final Block DEEPSLATE_TILE_TRAPDOOR = registerBlock("deepslate_tile_trapdoor", new TrapdoorBlock(TILES, AbstractBlock.Settings.copy(Blocks.DEEPSLATE_TILES).nonOpaque()));
    public static final Block DIORITE_TRAPDOOR = registerBlock("diorite_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.DIORITE).nonOpaque()));
    public static final Block END_STONE_TRAPDOOR = registerBlock("end_stone_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.END_STONE).nonOpaque()));
    public static final Block GRANITE_TRAPDOOR = registerBlock("granite_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.GRANITE).nonOpaque()));
    public static final Block POLISHED_DEEPSLATE_TRAPDOOR = registerBlock("polished_deepslate_trapdoor", new TrapdoorBlock(POLISHED, AbstractBlock.Settings.copy(Blocks.POLISHED_DEEPSLATE).nonOpaque()));
    public static final Block PRISMARINE_BRICK_TRAPDOOR = registerBlock("prismarine_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.PRISMARINE_BRICKS).nonOpaque()));
    public static final Block PURPUR_TRAPDOOR = registerBlock("purpur_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.PURPUR_BLOCK).nonOpaque()));
    public static final Block QUARTZ_TRAPDOOR = registerBlock("quartz_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.QUARTZ_BLOCK).nonOpaque()));
    public static final Block RED_SANDSTONE_TRAPDOOR = registerBlock("red_sandstone_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.RED_SANDSTONE).nonOpaque()));
    public static final Block SANDSTONE_TRAPDOOR = registerBlock("sandstone_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.SANDSTONE).nonOpaque()));
    public static final Block STONE_TRAPDOOR = registerBlock("stone_trapdoor", new TrapdoorBlock(STONE, AbstractBlock.Settings.copy(Blocks.STONE).nonOpaque()));
    public static final Block TUFF_TRAPDOOR = registerBlock("tuff_trapdoor", new TrapdoorBlock(TUFF, AbstractBlock.Settings.copy(Blocks.TUFF).nonOpaque()));
//Qualore Walls
    public static final Block SMOOTH_STONE_WALL = registerBlock("smooth_stone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block STONE_WALL = registerBlock("stone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block POLISHED_ANDESITE_WALL = registerBlock("polished_andesite_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block POLISHED_DIORITE_WALL = registerBlock("polished_diorite_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block POLISHED_GRANITE_WALL = registerBlock("polished_granite_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.DIRT_BROWN).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block SMOOTH_SANDSTONE_WALL = registerBlock("smooth_sandstone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block SMOOTH_RED_SANDSTONE_WALL = registerBlock("smooth_red_sandstone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block CUT_SANDSTONE_WALL = registerBlock("cut_sandstone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block CUT_RED_SANDSTONE_WALL = registerBlock("cut_red_sandstone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block PRISMARINE_BRICK_WALL = registerBlock("prismarine_brick_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.DIAMOND_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block DARK_PRISMARINE_WALL = registerBlock("dark_prismarine_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.DIAMOND_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block PURPUR_WALL = registerBlock("purpur_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.MAGENTA).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(1.5F, 6.0F)));
    public static final Block QUARTZ_WALL = registerBlock("quartz_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(0.8F)));
    public static final Block SMOOTH_QUARTZ_WALL = registerBlock("smooth_quartz_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.OFF_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(0.8F)));
    public static final Block END_STONE_WALL = registerBlock("end_stone_wall", new WallBlock(AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(3.0F, 9.0F)));
//Qualore Stairs
    public static final Block SMOOTH_STONE_STAIRS = registerBlock("smooth_stone_stairs", new StairsBlock(Blocks.SMOOTH_STONE.getDefaultState(),AbstractBlock.Settings.create().mapColor(MapColor.STONE_GRAY).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block END_STONE_STAIRS = registerBlock("end_stone_stairs", new StairsBlock(Blocks.END_STONE.getDefaultState(),AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(3.0F, 9.0F)));
    public static final Block CUT_SANDSTONE_STAIRS = registerBlock("cut_sandstone_stairs", new StairsBlock(Blocks.CUT_SANDSTONE.getDefaultState(),AbstractBlock.Settings.create().mapColor(MapColor.PALE_YELLOW).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
    public static final Block CUT_RED_SANDSTONE_STAIRS = registerBlock("cut_red_sandstone_stairs", new StairsBlock(Blocks.CUT_RED_SANDSTONE.getDefaultState(),AbstractBlock.Settings.create().mapColor(MapColor.ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F)));
//Qualore Slabs
    public static final Block END_STONE_SLAB = registerBlock("end_stone_slab", new SlabBlock(AbstractBlock.Settings.copy(Blocks.END_STONE)));
//Qualore Gates
    public static final Block NETHER_BRICK_FENCE_GATE = registerBlock("nether_brick_fence_gate", new FenceGateBlock(BRICK_GATE, AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F).sounds(BlockSoundGroup.NETHER_BRICKS)));
    public static final Block RED_NETHER_BRICK_FENCE_GATE = registerBlock("red_nether_brick_fence_gate", new FenceGateBlock(BRICK_GATE, AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F).sounds(BlockSoundGroup.NETHER_BRICKS)));
//Qualore Fences
    public static final Block RED_NETHER_BRICK_FENCE = registerBlock("red_nether_brick_fence", new FenceBlock(AbstractBlock.Settings.create().mapColor(MapColor.DARK_RED).instrument(NoteBlockInstrument.BASEDRUM).requiresTool().strength(2.0F, 6.0F).sounds(BlockSoundGroup.NETHER_BRICKS)));


    //RegisterBlock Method
    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(QualoreMod.MOD_ID, name), block);
    }
    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(QualoreMod.MOD_ID, name), new BlockItem(block, new Item.Settings()));
    }
    public static void registerModBlocks() {
        QualoreMod.LOGGER.info("Registering Mod Blocks for " + QualoreMod.MOD_ID);

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> {
//Qualore Walls
            entries.add(QualoreBlocks.SMOOTH_STONE_WALL);
            entries.add(QualoreBlocks.STONE_WALL);
            entries.add(QualoreBlocks.POLISHED_ANDESITE_WALL);
            entries.add(QualoreBlocks.POLISHED_DIORITE_WALL);
            entries.add(QualoreBlocks.POLISHED_GRANITE_WALL);
            entries.add(QualoreBlocks.SMOOTH_SANDSTONE_WALL);
            entries.add(QualoreBlocks.SMOOTH_RED_SANDSTONE_WALL);
            entries.add(QualoreBlocks.CUT_SANDSTONE_WALL);
            entries.add(QualoreBlocks.CUT_RED_SANDSTONE_WALL);
            entries.add(QualoreBlocks.PRISMARINE_BRICK_WALL);
            entries.add(QualoreBlocks.DARK_PRISMARINE_WALL);
            entries.add(QualoreBlocks.PURPUR_WALL);
            entries.add(QualoreBlocks.QUARTZ_WALL);
            entries.add(QualoreBlocks.SMOOTH_QUARTZ_WALL);
            entries.add(QualoreBlocks.END_STONE_WALL);
//Qualore Stairs
            entries.add(QualoreBlocks.SMOOTH_STONE_STAIRS);
            entries.add(QualoreBlocks.END_STONE_STAIRS);
            entries.add(QualoreBlocks.CUT_SANDSTONE_STAIRS);
            entries.add(QualoreBlocks.CUT_RED_SANDSTONE_STAIRS);
//Qualore Slabs
            entries.add(QualoreBlocks.END_STONE_SLAB);
//Qualore Gates
            entries.add(QualoreBlocks.NETHER_BRICK_FENCE_GATE);
            entries.add(QualoreBlocks.RED_NETHER_BRICK_FENCE_GATE);
//Qualore Fences
            entries.add(QualoreBlocks.RED_NETHER_BRICK_FENCE);
//Qualore Trapdoors
            entries.add(QualoreBlocks.ANDESITE_TRAPDOOR);
            entries.add(QualoreBlocks.BLACKSTONE_TRAPDOOR);
            entries.add(QualoreBlocks.DEEPSLATE_TILE_TRAPDOOR);
            entries.add(QualoreBlocks.DIORITE_TRAPDOOR);
            entries.add(QualoreBlocks.END_STONE_TRAPDOOR);
            entries.add(QualoreBlocks.GRANITE_TRAPDOOR);
            entries.add(QualoreBlocks.POLISHED_DEEPSLATE_TRAPDOOR);
            entries.add(QualoreBlocks.PRISMARINE_BRICK_TRAPDOOR);
            entries.add(QualoreBlocks.PURPUR_TRAPDOOR);
            entries.add(QualoreBlocks.QUARTZ_TRAPDOOR);
            entries.add(QualoreBlocks.RED_SANDSTONE_TRAPDOOR);
            entries.add(QualoreBlocks.SANDSTONE_TRAPDOOR);
            entries.add(QualoreBlocks.STONE_TRAPDOOR);
            entries.add(QualoreBlocks.TUFF_TRAPDOOR);
        });
    }
}
