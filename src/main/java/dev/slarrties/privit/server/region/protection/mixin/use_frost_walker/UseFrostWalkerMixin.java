package dev.slarrties.privit.server.region.protection.mixin.use_frost_walker;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.InfluencedEntityTracker;

import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Ownable;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.enchantment.effect.entity.ReplaceDiskEnchantmentEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import java.util.UUID;

@AssociatedRule(Rule.USE_FROST_WALKER)
@Mixin(ReplaceDiskEnchantmentEffect.class)
public abstract class UseFrostWalkerMixin {

    @WrapOperation(
            method = "apply(Lnet/minecraft/server/world/ServerWorld;ILnet/minecraft/enchantment/EnchantmentEffectContext;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/world/ServerWorld;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;)Z"
            )
    )
    private boolean preventFrostWalkerFreeze(ServerWorld world, BlockPos pos, BlockState newState,
                                             Operation<Boolean> original, @Local(argsOnly = true) Entity user) {
        UUID responsible = resolveResponsible(world, user);
        ServerPlayerEntity directPlayer = resolveDirectPlayer(user);

        if (responsible == null) {
            if (!RegionPermissionChecker.isAllowed(null, Rule.USE_FROST_WALKER, pos, world)) {
                return false;
            }
            return original.call(world, pos, newState);
        }

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.USE_FROST_WALKER, pos, world)) {
            if (directPlayer != null) {
                PlayerNotification.trySend(directPlayer, NotificationType.DENY_USE_FROST_WALKER, Color.RED);
            }
            return false;
        }

        return original.call(world, pos, newState);
    }

    @Unique
    private static ServerPlayerEntity resolveDirectPlayer(Entity entity) {
        return (entity instanceof ServerPlayerEntity player) ? player : null;
    }

    @Unique
    private static UUID resolveResponsible(ServerWorld world, Entity entity) {
        if (entity instanceof ServerPlayerEntity player) return player.getUuid();
        if (entity instanceof Ownable ownable) {
            if (ownable.getOwner() instanceof ServerPlayerEntity player)
                return player.getUuid();
        }

        InfluencedEntityTracker influenced = WorldRegistry.get(world)
                .getTrackerManager()
                .getInfluencedEntityTracker();

        return influenced.getResponsible(entity);
    }
}