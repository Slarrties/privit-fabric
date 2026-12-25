package dev.slarrties.privit.server.region.protection.mixin.throw_potions;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.CampfireOriginTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@AssociatedRule(Rule.EXTINGUISH_FIRE)
@Mixin(AbstractThrownPotion.class)
public abstract class AbstractThrownPotionMixin {

    @Inject(method = "douseFire", at = @At("HEAD"), cancellable = true)
    private void filterDouseFire(BlockPos pos, CallbackInfo ci) {
        AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
        if (!(potion.level() instanceof ServerLevel serverLevel)) return;
        if (!(potion.getOwner() instanceof ServerPlayer thrower)) return;
        if (!RegionPermissionChecker.isAllowed(thrower.getUUID(), Rule.EXTINGUISH_FIRE, pos, serverLevel)) {
            PlayerNotification.trySend(thrower, NotificationType.DENY_EXTINGUISH_FIRE, Color.RED);
            ci.cancel();
            return;
        }

        BlockState state = serverLevel.getBlockState(pos);
        if (CampfireBlock.isLitCampfire(state)) {
            CampfireOriginTracker tracker = WorldRegistry.get(serverLevel)
                    .getTrackerManager()
                    .getCampfireOriginTracker();
            tracker.remove(pos);
        }
    }

    @WrapOperation(
            method = "affectEntitiesAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean filterWaterDamage(LivingEntity entity, ServerLevel level, DamageSource source,
                                      float amount, Operation<Boolean> original) {
        AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
        if (potion.getOwner() instanceof ServerPlayer thrower
                && !RegionPermissionChecker.isAllowed(thrower.getUUID(), Rule.EXTINGUISH_FIRE, entity.blockPosition(), level)) {
            return false;
        }

        return original.call(entity, level, source, amount);
    }

    @WrapOperation(
            method = "affectEntitiesAround",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;extinguishFire()V"
            )
    )
    private void filterEntityExtinguish(LivingEntity entity, Operation<Void> original) {
        AbstractThrownPotion potion = (AbstractThrownPotion) (Object) this;
        if (potion.getOwner() instanceof ServerPlayer thrower
                && potion.level() instanceof ServerLevel serverLevel
                && !RegionPermissionChecker.isAllowed(thrower.getUUID(), Rule.EXTINGUISH_FIRE, entity.blockPosition(), serverLevel)) {
            return;
        }
        original.call(entity);
    }
}