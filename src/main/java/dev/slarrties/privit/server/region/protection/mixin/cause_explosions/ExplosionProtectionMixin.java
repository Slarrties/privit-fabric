package dev.slarrties.privit.server.region.protection.mixin.cause_explosions;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.context.BlockFallContext;
import dev.slarrties.privit.server.tracking.protection.FireOriginTracker;
import dev.slarrties.privit.server.tracking.protection.BlockFallOriginTracker;
import dev.slarrties.privit.server.tracking.protection.ExplosionOriginTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.damagesource.DamageSource;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@AssociatedRule({
        Rule.USE_FIRE_STARTERS,
        Rule.CAUSE_EXPLOSIONS,
        Rule.CAUSE_BLOCK_FALL,
        Rule.THROW_WIND_CHARGES,
})
@Mixin(ServerExplosion.class)
public abstract class ExplosionProtectionMixin {

    @Shadow @Final private ServerLevel level;
    @Shadow @Final private Entity source;
    @Shadow @Final private Vec3 center;

    @Unique private List<BlockPos> allowedBlocks = List.of();
    @Unique private boolean responsibleResolved;
    @Unique private UUID responsible;

    @Inject(method = "interactWithBlocks", at = @At("HEAD"))
    private void filterProtectedBlocks(List<BlockPos> targetBlocks, CallbackInfo ci) {
        UUID responsible = resolveResponsible();
        if (responsible == null) return;

        Rule rule = ruleToCheck();
        targetBlocks.removeIf(pos -> !RegionPermissionChecker.isAllowed(responsible, rule, pos, this.level));

        this.allowedBlocks = List.copyOf(targetBlocks);
    }

    @Inject(method = "interactWithBlocks", at = @At("RETURN"))
    private void recordExplosionBlockFall(CallbackInfo ci) {
        UUID responsible = resolveResponsible();
        if (responsible == null || this.allowedBlocks.isEmpty()) return;

        BlockFallOriginTracker fallTracker = WorldRegistry.get(this.level)
                .getTrackerManager()
                .getBlockFallOriginTracker();

        for (BlockPos pos : this.allowedBlocks)
            fallTracker.record(pos, responsible);

        BlockFallContext.push(responsible, BlockPos.containing(this.center));
    }

    @WrapOperation(
            method = "hurtEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean preventEntityDamage(Entity entity, ServerLevel level, DamageSource source, float amount, Operation<Boolean> original) {
        UUID responsible = resolveResponsible();
        if (responsible == null) return original.call(entity, level, source, amount);

        Rule rule = ruleToCheck();
        if (!RegionPermissionChecker.isAllowed(responsible, rule, entity.blockPosition(), level)) {
            sendDenyOnce(responsible, rule);
            return false;
        }

        return original.call(entity, level, source, amount);
    }

    @WrapOperation(
            method = "hurtEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;pushFromExplosion(Lnet/minecraft/world/phys/Vec3;)V"
            )
    )
    private void preventEntityPush(Entity entity, Vec3 push, Operation<Void> original) {
        UUID responsible = resolveResponsible();
        if (responsible == null) {
            original.call(entity, push);
            return;
        }

        Rule rule = ruleToCheck();
        if (RegionPermissionChecker.isAllowed(responsible, rule, entity.blockPosition(), this.level)) {
            original.call(entity, push);
        }
    }

    @WrapOperation(
            method = "hurtEntities",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object preventPlayerKnockback(Map<Object, Object> map, Object key, Object value, Operation<Object> original) {
        if (key instanceof ServerPlayer player) {
            UUID responsible = resolveResponsible();

            if (responsible != null) {
                Rule rule = ruleToCheck();
                boolean allowed = RegionPermissionChecker.isAllowed(responsible, rule, player.blockPosition(), this.level);
                if (!allowed) return null;
            }
        }
        return original.call(map, key, value);
    }

    @Inject(method = "createFire", at = @At("RETURN"))
    private void recordCreatedFire(List<BlockPos> targetBlocks, CallbackInfo ci) {
        UUID responsible = resolveResponsible();
        if (responsible == null) return;

        FireOriginTracker fireTracker = WorldRegistry.get(this.level)
                .getTrackerManager()
                .getFireOriginTracker();

        for (BlockPos pos : targetBlocks) {
            if (this.level.getBlockState(pos).is(Blocks.FIRE)) {
                fireTracker.record(pos, responsible);
            }
        }
    }

    @Unique
    private UUID resolveResponsible() {
        if (this.responsibleResolved) return this.responsible;
        this.responsibleResolved = true;
        if (this.source == null) return null;

        ExplosionOriginTracker tracker = WorldRegistry.get(this.level)
                .getTrackerManager()
                .getExplosionOriginTracker();

        UUID resolved = tracker.getResponsible(this.source);
        if (resolved != null) {
            this.responsible = resolved;
            return resolved;
        }

        if (this.source instanceof ServerPlayer player) {
            this.responsible = player.getUUID();
            return this.responsible;
        }

        if (this.source instanceof AbstractWindCharge windCharge) {
            Entity owner = windCharge.getOwner();

            if (owner instanceof ServerPlayer player) {
                this.responsible = player.getUUID();
                return this.responsible;
            }
            if (owner != null) {
                resolved = tracker.getResponsible(owner);
                if (resolved != null) {
                    this.responsible = resolved;
                    return resolved;
                }
            }
        }

        if (this.source instanceof WitherSkull skull) {
            Entity owner = skull.getOwner();

            if (owner instanceof WitherBoss wither) {
                resolved = tracker.getResponsible(wither);

                if (resolved != null) {
                    this.responsible = resolved;
                    return resolved;
                }
            }
        }

        if (this.source instanceof OwnableEntity ownable) {
            Entity owner = ownable.getOwner();

            if (owner instanceof ServerPlayer player) {
                this.responsible = player.getUUID();
                return this.responsible;
            }

            if (owner != null) {
                resolved = tracker.getResponsible(owner);

                if (resolved != null) {
                    this.responsible = resolved;
                    return resolved;
                }
            }
        }

        return null;
    }

    @Unique
    private Rule ruleToCheck() {
        return (this.source instanceof AbstractWindCharge)
                ? Rule.THROW_WIND_CHARGES
                : Rule.CAUSE_EXPLOSIONS;
    }

    @Unique
    private void sendDenyOnce(UUID responsible, Rule rule) {
        NotificationType type = (rule == Rule.THROW_WIND_CHARGES)
                ? NotificationType.DENY_THROW_WIND_CHARGE
                : NotificationType.DENY_CAUSE_EXPLOSION;
        ServerPlayer player = this.level.getServer().getPlayerList().getPlayer(responsible);

        PlayerNotification.trySend(player, type, Color.RED);
    }
}