package dev.slarrties.privit.server.region.protection.mixin.interact_with_animals;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RemoveBlockGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.INTERACT_WITH_ANIMALS)
@Mixin(RemoveBlockGoal.class)
public abstract class RemoveBlockGoalMixin {

    @Shadow @Final
    private Mob removerMob;

    @Shadow @Final
    private Block blockToRemove;

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"
            ),
            cancellable = true
    )
    private void preventEggRemoval(CallbackInfo ci, @Local(ordinal = 1) BlockPos eatPos) {
        if (this.blockToRemove != Blocks.TURTLE_EGG) return;
        if (!(this.removerMob.level() instanceof ServerLevel serverLevel)) return;

        UUID responsible = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getInfluencedEntityTracker()
                .getResponsible(this.removerMob);
        if (responsible == null) return;
        if (!RegionPermissionChecker.isAllowed(
                responsible, Rule.INTERACT_WITH_ANIMALS, eatPos, serverLevel)) {
            ci.cancel();
        }
    }
}