package com.supermartijn642.oregrowth.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.supermartijn642.oregrowth.OreGrowth;
import com.supermartijn642.oregrowth.OreGrowthConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Created 17/07/2026 by SuperMartijn642
 */
@Mixin(PistonBaseBlock.class)
public class PistonBaseBlockMixin {

    @WrapOperation(
        method = "moveBlocks",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/piston/PistonBaseBlock;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"
        )
    )
    private void dropOnlyItemsForCrystals(BlockState state, LevelAccessor level, BlockPos pos, BlockEntity entity, Operation<Void> original){
        if(!OreGrowth.isOreGrowthBlock(state.getBlock()))
            original.call(state, level, pos, entity);
        else if((OreGrowthConfig.allowPistonToBypassToolRequirement.get() || !state.requiresCorrectToolForDrops()) && level instanceof ServerLevel serverLevel)
            // Skip spawnAfterBreak, so pistons don't drop experience
            Block.getDrops(state, serverLevel, pos, entity, null, ItemStack.EMPTY).forEach(stack -> Block.popResource(serverLevel, pos, stack));
    }
}
