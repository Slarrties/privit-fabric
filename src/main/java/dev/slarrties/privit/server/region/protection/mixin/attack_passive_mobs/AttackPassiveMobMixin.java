package dev.slarrties.privit.server.region.protection.mixin.attack_passive_mobs;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.util.math.BlockPos;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Bucketable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.projectile.ProjectileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@AssociatedRule({Rule.ATTACK_PASSIVE_MOBS, Rule.INTERACT_WITH_ANIMALS})
@Mixin(LivingEntity.class)
public abstract class AttackPassiveMobMixin {

    @Inject(method = "damage", at = @At("HEAD"), cancellable = true)
    private void preventPassiveDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity target = (LivingEntity) (Object) this;
        if (target.getWorld().isClient()) return;
        if (!isPassive(target)) return;

        ServerWorld serverWorld = (ServerWorld) target.getWorld();
        UUID responsiblePlayerUuid = getResponsibleAttacker(source, serverWorld);
        if (responsiblePlayerUuid == null) return;

        BlockPos pos = target.getBlockPos();
        if (!RegionPermissionChecker.isAllowed(responsiblePlayerUuid, Rule.ATTACK_PASSIVE_MOBS, pos, serverWorld)) {
            cir.setReturnValue(false);
            if (source.getSource() instanceof ServerPlayerEntity serverPlayer) {
                PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ATTACK_PASSIVE_MOB, Color.RED);
            }
            return;
        }

        if (isCoveredByInteractRule(target) && !RegionPermissionChecker.isAllowed(responsiblePlayerUuid, Rule.INTERACT_WITH_ANIMALS, pos, serverWorld)) {
            cir.setReturnValue(false);
            if (source.getSource() instanceof ServerPlayerEntity serverPlayer) {
                PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
            }
        }
    }

    @Unique
    private UUID getResponsibleAttacker(DamageSource source, ServerWorld world) {
        Entity attacker = source.getSource();
        if (attacker == null) return null;
        if (attacker instanceof ServerPlayerEntity player) return player.getUuid();
        if (attacker instanceof MobEntity mob) {
            InfluencedEntityTracker tracker = WorldRegistry.get(world)
                    .getTrackerManager()
                    .getInfluencedEntityTracker();
            return tracker.getResponsible(mob);
        }

        if (attacker instanceof ProjectileEntity projectile) {
            Entity owner = projectile.getOwner();
            if (owner instanceof ServerPlayerEntity player) return player.getUuid();
            if (owner instanceof MobEntity mob) {
                InfluencedEntityTracker tracker = WorldRegistry.get(world)
                        .getTrackerManager()
                        .getInfluencedEntityTracker();
                return tracker.getResponsible(mob);
            }
        }
        return null;
    }

    @Unique
    private static boolean isPassive(LivingEntity entity) {
        return entity instanceof PathAwareEntity && !(entity instanceof HostileEntity);
    }

    @Unique
    private static boolean isCoveredByInteractRule(LivingEntity entity) {
        return entity instanceof AnimalEntity
                || entity instanceof WaterCreatureEntity
                || entity instanceof Bucketable;
    }
}