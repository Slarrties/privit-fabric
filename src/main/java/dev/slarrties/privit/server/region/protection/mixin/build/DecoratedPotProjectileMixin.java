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

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.BlockState;
import net.minecraft.block.DecoratedPotBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;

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
    private void preventProjectileBreakingPot(World world, BlockState state, BlockHitResult hitResult, ProjectileEntity projectile, CallbackInfo ci) {
        if (!(world instanceof ServerWorld serverWorld)) return;

        UUID responsible = resolveResponsible(serverWorld, projectile);
        if (responsible == null) return;

        ServerPlayerEntity serverPlayer = serverWorld.getServer()
                .getPlayerManager()
                .getPlayer(responsible);
        if (serverPlayer == null) return;

        BlockPos pos = hitResult.getBlockPos();
        if (!RegionPermissionChecker.isAllowed(serverPlayer, Rule.BUILD, pos)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_BREAK_BLOCK, Color.RED);
            ci.cancel();
        }
    }

    @Unique
    private static UUID resolveResponsible(ServerWorld serverWorld, ProjectileEntity projectile) {
        if (projectile.getOwner() instanceof ServerPlayerEntity player) return player.getUuid();

        InfluencedEntityTracker influenced = WorldRegistry.get(serverWorld)
                .getTrackerManager()
                .getInfluencedEntityTracker();
        UUID tracked = influenced.getResponsible(projectile);
        if (tracked != null) return tracked;

        return DamageResponsibilityChecker.getResponsibleAttacker(projectile.getDamageSources().thrown(projectile, projectile.getOwner()), serverWorld);
    }
}