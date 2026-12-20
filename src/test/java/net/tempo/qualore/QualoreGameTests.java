package net.tempo.qualore;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.*;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;

public class QualoreGameTests implements FabricGameTest {
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void ladderExtensions(TestContext context) {
        BlockPos top = new BlockPos(3, 3, 3);
        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        int tested = 0;
        for (Block block : Registries.BLOCK) {
            if (!Registries.BLOCK.getId(block).getNamespace().equals(QualoreMod.MOD_ID)
                    || !(block instanceof TrapdoorBlock)) continue;
            tested++;
            BlockState state = block.getDefaultState();
            context.assertTrue(state.isIn(BlockTags.TRAPDOORS) && !state.isIn(BlockTags.AXE_MINEABLE),
                    "Incorrect trapdoor tags for " + block);
            for (Direction facing : Direction.Type.HORIZONTAL) {
                BlockPos support = top.down().offset(facing.getOpposite());
                context.setBlockState(support, Blocks.STONE);
                context.setBlockState(top.down(), Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, facing));
                BlockState open = state.with(TrapdoorBlock.FACING, facing).with(TrapdoorBlock.OPEN, true);
                for (BlockHalf half : BlockHalf.values()) {
                    checkClimbing(context, player, top, open.with(TrapdoorBlock.HALF, half), true);
                }
                checkClimbing(context, player, top, open.with(TrapdoorBlock.OPEN, false), false);
                checkClimbing(context, player, top, open.with(TrapdoorBlock.FACING, facing.getOpposite()), false);
                context.removeBlock(top.down());
                checkClimbing(context, player, top, open, false);
                context.removeBlock(support);
            }
        }
        context.assertTrue(tested == 14, "Expected 14 Qualore trapdoors, got " + tested);
        context.complete();
    }

    private static void checkClimbing(TestContext context, PlayerEntity player, BlockPos pos,
                                      BlockState state, boolean expected) {
        context.setBlockState(pos, state);
        // Crossing a block boundary invalidates the entity's cached block state.
        BlockPos absolute = context.getAbsolutePos(pos);
        player.setPosition(absolute.up().toCenterPos());
        player.setPosition(absolute.toBottomCenterPos());
        context.assertTrue(player.isClimbing() == expected, "Expected climbing=" + expected + " at " + state);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void handAndRedstone(TestContext context) {
        BlockPos pos = new BlockPos(3, 3, 3);
        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        int tested = 0;
        for (Block block : Registries.BLOCK) {
            if (!Registries.BLOCK.getId(block).getNamespace().equals(QualoreMod.MOD_ID)
                    || !(block instanceof TrapdoorBlock || block instanceof FenceGateBlock)) continue;
            tested++;
            context.setBlockState(pos, block);
            context.useBlock(pos, player);
            context.assertTrue(context.getBlockState(pos).get(TrapdoorBlock.OPEN), "Hand opening failed: " + block);
            context.useBlock(pos, player);
            context.assertTrue(!context.getBlockState(pos).get(TrapdoorBlock.OPEN), "Hand closing failed: " + block);
            context.setBlockState(pos.down(), Blocks.REDSTONE_BLOCK);
            context.assertTrue(context.getBlockState(pos).get(TrapdoorBlock.OPEN), "Power failed: " + block);
            context.removeBlock(pos.down());
            context.assertTrue(!context.getBlockState(pos).get(TrapdoorBlock.OPEN), "Power removal failed: " + block);
        }
        context.assertTrue(tested == 16, "Expected 14 trapdoors and 2 gates");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void pickaxeDrops(TestContext context) {
        int tested = 0;
        for (Block block : Registries.BLOCK) {
            if (!Registries.BLOCK.getId(block).getNamespace().equals(QualoreMod.MOD_ID)) continue;
            tested++;
            var tool = Items.IRON_PICKAXE.getDefaultStack();
            BlockState state = block.getDefaultState();
            context.assertTrue(tool.isSuitableFor(state), "Pickaxe cannot harvest " + block);
            var axe = Items.IRON_AXE.getDefaultStack();
            context.assertTrue(!axe.isSuitableFor(state) && axe.getMiningSpeedMultiplier(state) == 1.0F,
                    "Unexpected axe rule for " + block);
            var drops = Block.getDroppedStacks(state, context.getWorld(), context.getAbsolutePos(new BlockPos(2, 2, 2)),
                    null, null, tool);
            context.assertTrue(drops.size() == 1 && drops.getFirst().isOf(block.asItem())
                    && drops.getFirst().getCount() == 1, "Wrong drops for " + block);
        }
        context.assertTrue(Items.IRON_AXE.getDefaultStack().isSuitableFor(Blocks.OAK_FENCE_GATE.getDefaultState()),
                "Vanilla oak gates must still accept axes");
        context.assertTrue(tested == 37, "Expected 37 Qualore blocks, got " + tested);
        context.complete();
    }
}
