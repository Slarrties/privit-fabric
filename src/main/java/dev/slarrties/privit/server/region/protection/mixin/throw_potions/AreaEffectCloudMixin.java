package dev.slarrties.privit.server.region.protection.mixin.throw_potions;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@AssociatedRule(Rule.THROW_POTIONS)
@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudMixin {

    @WrapOperation(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean filterCloudEffect(LivingEntity entity, MobEffectInstance effect, Entity source, Operation<Boolean> original) {
        AreaEffectCloud cloud = (AreaEffectCloud) (Object) this;
        if (cloud.getOwner() instanceof ServerPlayer thrower
                && cloud.level() instanceof ServerLevel serverLevel
                && !RegionPermissionChecker.isAllowed(thrower.getUUID(), Rule.THROW_POTIONS, entity.blockPosition(), serverLevel)) {
            PlayerNotification.trySend(thrower, NotificationType.DENY_THROW_POTION, Color.RED);
            return false;
        }
        return original.call(entity, effect, source);
    }

    @WrapOperation(
            method = "serverTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffect;applyInstantaneousEffect(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"
            )
    )
    private void filterCloudInstantEffect(MobEffect effect, ServerLevel level, Entity cloudEntity, Entity owner,
                                          LivingEntity entity, int amplifier, double scale, Operation<Void> original) {
        AreaEffectCloud cloud = (AreaEffectCloud) (Object) this;
        if (cloud.getOwner() instanceof ServerPlayer thrower
                && !RegionPermissionChecker.isAllowed(thrower.getUUID(), Rule.THROW_POTIONS, entity.blockPosition(), level)) {
            PlayerNotification.trySend(thrower, NotificationType.DENY_THROW_POTION, Color.RED);
            return;
        }
        original.call(effect, level, cloudEntity, owner, entity, amplifier, scale);
    }
}