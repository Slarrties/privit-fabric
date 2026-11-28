package dev.slarrties.privit.server.region.protection.mixin.eat_chorus_fruits;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@AssociatedRule(Rule.EAT_CHORUS_FRUITS)
@Mixin(TeleportRandomlyConsumeEffect.class)
public abstract class EatChorusFruitMixin {

    @WrapOperation(
            method = "apply",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;randomTeleport(DDDZ)Z"
            )
    )
    private boolean preventTeleportToProtectedRegion(LivingEntity user, double x, double y, double z, boolean particle, Operation<Boolean> original) {
        if (!(user instanceof ServerPlayer serverPlayer) || !(user.level() instanceof ServerLevel serverLevel))
            return original.call(user, x, y, z, particle);

        BlockPos requestedPos = BlockPos.containing(x, y, z);
        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.EAT_CHORUS_FRUITS, requestedPos, serverLevel)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_EAT_CHORUS_FRUIT, Color.RED);
            return false;
        }

        double prevX = user.getX();
        double prevY = user.getY();
        double prevZ = user.getZ();

        boolean success = original.call(user, x, y, z, particle);
        if (success) {
            BlockPos actualPos = user.blockPosition();

            if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.EAT_CHORUS_FRUITS, actualPos, serverLevel)) {
                PlayerNotification.trySend(serverPlayer, NotificationType.DENY_EAT_CHORUS_FRUIT, Color.RED);
                user.teleportTo(prevX, prevY, prevZ);
                return false;
            }
        }

        return success;
    }
}