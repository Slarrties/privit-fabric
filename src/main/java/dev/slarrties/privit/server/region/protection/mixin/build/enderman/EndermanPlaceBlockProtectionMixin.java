package dev.slarrties.privit.server.region.protection.mixin.build.enderman;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.server.world.ServerWorld;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.BUILD)
@Mixin(targets = "net.minecraft.entity.mob.EndermanEntity$PlaceBlockGoal")
public abstract class EndermanPlaceBlockProtectionMixin {

    @Shadow @Final private EndermanEntity enderman;

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"
            ),
            cancellable = true
    )
    private void guardPlaceBlock(CallbackInfo ci, @Local(ordinal = 0) BlockPos pos) {
        if (!(this.enderman.getWorld() instanceof ServerWorld serverWorld)) return;

        InfluencedEntityTracker tracker = WorldRegistry.get(serverWorld)
                .getTrackerManager()
                .getInfluencedEntityTracker();
        UUID responsible = tracker.getResponsible(this.enderman);

        if (responsible == null) return;
        if (!RegionPermissionChecker.isAllowed(responsible, Rule.BUILD, pos, serverWorld)) ci.cancel();
    }
}