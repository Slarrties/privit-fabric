package dev.slarrties.privit.server.region.protection.mixin.use_spawn_eggs;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.USE_SPAWN_EGGS)
@Mixin(EntityType.class)
public abstract class SpawnEggSpawnMixin {

    @Inject(
            method = "spawnFromItemStack(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/SpawnReason;ZZ)Lnet/minecraft/entity/Entity;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void guardSpawnFromItemStack(ServerWorld world, ItemStack stack, PlayerEntity player, BlockPos pos,
                                                SpawnReason reason, boolean alignPosition, boolean invertY, CallbackInfoReturnable<Entity> cir) {
        if (reason != SpawnReason.SPAWN_EGG) return;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUuid(), Rule.USE_SPAWN_EGGS, pos, world)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_USE_SPAWN_EGG, Color.RED);
            cir.setReturnValue(null);
        }
    }
}