package dev.slarrties.privit.server.region.protection.mixin.attack_passive_mobs;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule({Rule.ATTACK_PASSIVE_MOBS, Rule.INTERACT_WITH_ANIMALS})
@Mixin(Entity.class)
public abstract class LightningStruckPassiveMobsMixin {

    @Inject(method = "thunderHit", at = @At("HEAD"), cancellable = true)
    private void preventLightningStrikeOnPassiveMobs(ServerLevel level, LightningBolt lightning, CallbackInfo ci) {
        Entity entity = (Entity) (Object) this;

        if (entity.level().isClientSide() || !(entity.level() instanceof ServerLevel serverLevel)) return;
        if (!isProtectedPassiveEntity(entity)) return;

        UUID responsible = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getLightningOriginTracker()
                .getResponsible(lightning);

        if (responsible == null) {
            ServerPlayer cause = lightning.getCause();
            if (cause != null) responsible = cause.getUUID();
        }

        if (responsible == null) return;

        BlockPos pos = entity.blockPosition();
        ServerPlayer serverPlayer = serverLevel.getServer()
                .getPlayerList()
                .getPlayer(responsible);

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.ATTACK_PASSIVE_MOBS, pos, serverLevel)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ATTACK_PASSIVE_MOB, Color.RED);
            ci.cancel();
            return;
        }

        if (isCoveredByInteractRule(entity) && !RegionPermissionChecker.isAllowed(responsible, Rule.INTERACT_WITH_ANIMALS, pos, serverLevel)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
            ci.cancel();
        }
    }

    @Unique
    private static boolean isProtectedPassiveEntity(Entity entity) {
        return entity instanceof Animal
                || entity instanceof WaterAnimal
                || entity instanceof Bucketable
                || entity instanceof Villager
                || entity instanceof Allay
                || entity instanceof WanderingTrader;
    }

    @Unique
    private static boolean isCoveredByInteractRule(Entity entity) {
        return entity instanceof AgeableMob || entity instanceof Bucketable;
    }
}