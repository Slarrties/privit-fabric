package dev.slarrties.privit.server.region.protection.mixin.attack_passive_mobs;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Bucketable;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule({Rule.ATTACK_PASSIVE_MOBS, Rule.INTERACT_WITH_ANIMALS})
@Mixin(Entity.class)
public abstract class LightningStruckPassiveMobsMixin {

    @Inject(
            method = "onStruckByLightning(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/entity/LightningEntity;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void preventLightningStrikeOnPassiveMobs(ServerWorld world, LightningEntity lightning, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;

        if (entity.getWorld().isClient() || !(entity.getWorld() instanceof ServerWorld serverWorld)) return;
        if (!isPassive(entity)) return;

        UUID responsible = WorldRegistry.get(serverWorld)
                .getTrackerManager()
                .getLightningOriginTracker()
                .getResponsible(lightning);

        if (responsible == null) {
            ServerPlayerEntity cause = lightning.getChanneler();
            if (cause != null) responsible = cause.getUuid();
        }

        if (responsible == null) return;

        BlockPos pos = entity.getBlockPos();
        ServerPlayerEntity serverPlayer = serverWorld.getServer()
                .getPlayerManager()
                .getPlayer(responsible);

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.ATTACK_PASSIVE_MOBS, pos, serverWorld)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ATTACK_PASSIVE_MOB, Color.RED);
            ci.cancel();
            return;
        }

        if (isCoveredByInteractRule(entity)
                && !RegionPermissionChecker.isAllowed(responsible, Rule.INTERACT_WITH_ANIMALS, pos, serverWorld)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
            ci.cancel();
        }
    }

    @Unique
    private static boolean isPassive(Entity entity) {
        return entity instanceof PathAwareEntity && !(entity instanceof HostileEntity);
    }

    @Unique
    private static boolean isCoveredByInteractRule(Entity entity) {
        return entity instanceof AnimalEntity
                || entity instanceof WaterCreatureEntity
                || entity instanceof Bucketable;
    }
}