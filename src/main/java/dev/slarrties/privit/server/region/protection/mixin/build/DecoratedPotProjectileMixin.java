package dev.slarrties.privit.server.region.protection.mixin.build;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.region.util.DamageResponsibilityChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.BUILD)
@Mixin(DecoratedPotBlock.class)
public abstract class DecoratedPotProjectileMixin {

    @Inject(method = "onProjectileHit", at = @At("HEAD"), cancellable = true)
    private void preventProjectileBreakingPot(Level level, BlockState state, BlockHitResult hitResult, Projectile projectile, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        UUID responsible = resolveResponsible(serverLevel, projectile);
        if (responsible == null) return;

        BlockPos pos = hitResult.getBlockPos();
        if (!RegionPermissionChecker.isAllowed(responsible, Rule.BUILD, pos, serverLevel)) {
            Entity owner = projectile.getOwner();
            if (owner instanceof ServerPlayer directPlayer)
                PlayerNotification.trySend(directPlayer, NotificationType.DENY_BREAK_BLOCK, Color.RED);

            ci.cancel();
        }
    }

    @Unique
    private static UUID resolveResponsible(ServerLevel serverLevel, Projectile projectile) {
        if (projectile.getOwner() instanceof ServerPlayer player) return player.getUUID();

        InfluencedEntityTracker influenced = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getInfluencedEntityTracker();
        UUID tracked = influenced.getResponsible(projectile);
        if (tracked != null) return tracked;

        return DamageResponsibilityChecker.getResponsibleAttacker(projectile.damageSources().thrown(projectile, projectile.getOwner()), serverLevel);
    }
}