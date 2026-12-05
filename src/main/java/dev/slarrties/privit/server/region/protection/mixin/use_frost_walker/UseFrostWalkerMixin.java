package dev.slarrties.privit.server.region.protection.mixin.use_frost_walker;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.enchantment.effects.ReplaceDisk;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import java.util.UUID;

@AssociatedRule(Rule.USE_FROST_WALKER)
@Mixin(ReplaceDisk.class)
public abstract class UseFrostWalkerMixin {

    @WrapOperation(
            method = "apply",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean preventFrostWalkerFreeze(ServerLevel serverLevel, BlockPos pos, BlockState blockState,
                                             Operation<Boolean> original, @Local(argsOnly = true) Entity entity) {
        UUID responsible = resolveResponsible(serverLevel, entity);
        ServerPlayer directPlayer = resolveDirectPlayer(entity);

        if (responsible == null) {
            if (!RegionPermissionChecker.isAllowed(null, Rule.USE_FROST_WALKER, pos, serverLevel)) {
                return false;
            }
            return original.call(serverLevel, pos, blockState);
        }

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.USE_FROST_WALKER, pos, serverLevel)) {
            if (directPlayer != null) {
                PlayerNotification.trySend(directPlayer, NotificationType.DENY_USE_FROST_WALKER, Color.RED);
            }
            return false;
        }

        return original.call(serverLevel, pos, blockState);
    }

    @Unique
    private static ServerPlayer resolveDirectPlayer(Entity entity) {
        return (entity instanceof ServerPlayer player) ? player : null;
    }

    @Unique
    private static UUID resolveResponsible(ServerLevel serverLevel, Entity entity) {
        if (entity instanceof ServerPlayer player) return player.getUUID();
        if (entity instanceof OwnableEntity ownable) {
            if (ownable.getOwner() instanceof ServerPlayer player)
                return player.getUUID();
        }
        InfluencedEntityTracker influenced = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getInfluencedEntityTracker();

        return influenced.getResponsible(entity);
    }
}