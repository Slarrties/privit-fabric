package dev.slarrties.privit.server.region.protection.mixin.interact_with_animals;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.ai.goal.StepAndDestroyBlockGoal;
import net.minecraft.server.world.ServerWorld;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.INTERACT_WITH_ANIMALS)
@Mixin(StepAndDestroyBlockGoal.class)
public abstract class StepAndDestroyBlockGoalMixin {

    @Shadow @Final
    private MobEntity stepAndDestroyMob;

    @Shadow @Final
    private Block targetBlock;

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;removeBlock(Lnet/minecraft/util/math/BlockPos;Z)Z"
            ),
            cancellable = true
    )
    private void preventEggRemoval(CallbackInfo ci, @Local(ordinal = 1) BlockPos eggPos) {
        if (this.targetBlock != Blocks.TURTLE_EGG) return;
        if (!(this.stepAndDestroyMob.getWorld() instanceof ServerWorld serverWorld)) return;

        UUID responsible = WorldRegistry.get(serverWorld)
                .getTrackerManager()
                .getInfluencedEntityTracker()
                .getResponsible(this.stepAndDestroyMob);
        if (responsible == null) return;

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.INTERACT_WITH_ANIMALS, eggPos, serverWorld)) {
            ci.cancel();
        }
    }
}