package dev.slarrties.privit.server.region.protection.mixin.build.enderman;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.EnderMan;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.BUILD)
@Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanTakeBlockGoal")
public abstract class EnderManTakeBlockProtectionMixin {

    @Shadow @Final private EnderMan enderman;

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"
            ),
            cancellable = true
    )
    private void guardTakeBlock(CallbackInfo ci, @Local BlockPos pos) {
        if (!(this.enderman.level() instanceof ServerLevel serverLevel)) return;

        InfluencedEntityTracker tracker = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getInfluencedEntityTracker();
        UUID responsible = tracker.getResponsible(this.enderman);
        if (responsible == null) return;
        if (!RegionPermissionChecker.isAllowed(responsible, Rule.BUILD, pos, serverLevel)) ci.cancel();
    }
}