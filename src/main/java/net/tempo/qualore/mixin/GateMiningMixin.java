package net.tempo.qualore.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.tempo.qualore.block.QualoreBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ToolComponent.class)
abstract class GateMiningMixin {
    // Vanilla includes all fence gates in mineable/axe. Keep the gate tag for
    // connections and pathfinding, but skip that tool rule for our brick gates.
    @WrapOperation(method = {"getSpeed", "isCorrectForDrops"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/BlockState;isIn(Lnet/minecraft/registry/entry/RegistryEntryList;)Z"))
    private boolean qualore$matchesMiningRule(BlockState state, RegistryEntryList<Block> blocks,
                                              Operation<Boolean> original) {
        if (state.getBlock() instanceof FenceGateBlock
                && (state.isOf(QualoreBlocks.NETHER_BRICK_FENCE_GATE)
                || state.isOf(QualoreBlocks.RED_NETHER_BRICK_FENCE_GATE))
                && BlockTags.AXE_MINEABLE.equals(blocks.getTagKey().orElse(null))) {
            return false;
        }
        return original.call(state, blocks);
    }
}
