package dev.slarrties.privit.server.region.protection.mixin.interact_with_animals;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.world.WorldRegistry;

import net.minecraft.world.World;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.block.TurtleEggBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.INTERACT_WITH_ANIMALS)
@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggTrampleMixin {

    @Inject(method = "tryBreakEgg", at = @At("HEAD"), cancellable = true)
    private void preventEggDestruction(World world, BlockState state, BlockPos pos,
                                       Entity entity, int inverseChance, CallbackInfo ci) {
        if (!(world instanceof ServerWorld serverWorld)) return;

        UUID responsible = resolveResponsible(entity, serverWorld);
        if (responsible == null) return;
        if (!RegionPermissionChecker.isAllowed(responsible, Rule.INTERACT_WITH_ANIMALS, pos, serverWorld)) {
            if (entity instanceof ServerPlayerEntity player) {
                PlayerNotification.trySend(player, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
            }
            ci.cancel();
        }
    }

    @Unique
    private static UUID resolveResponsible(Entity entity, ServerWorld world) {
        if (entity instanceof ServerPlayerEntity player) return player.getUuid();
        return WorldRegistry.get(world)
                .getTrackerManager()
                .getInfluencedEntityTracker()
                .getResponsible(entity);
    }
}