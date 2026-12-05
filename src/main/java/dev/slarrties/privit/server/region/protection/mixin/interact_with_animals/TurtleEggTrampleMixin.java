package dev.slarrties.privit.server.region.protection.mixin.interact_with_animals;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@AssociatedRule(Rule.INTERACT_WITH_ANIMALS)
@Mixin(TurtleEggBlock.class)
public abstract class TurtleEggTrampleMixin {

    @Inject(method = "destroyEgg", at = @At("HEAD"), cancellable = true)
    private void preventEggDestruction(Level level, BlockState state, BlockPos pos,
                                       Entity entity, int randomness, CallbackInfo ci) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        UUID responsible = resolveResponsible(entity, serverLevel);
        if (responsible == null) return;
        if (!RegionPermissionChecker.isAllowed(responsible, Rule.INTERACT_WITH_ANIMALS, pos, serverLevel)) {
            if (entity instanceof ServerPlayer player) {
                PlayerNotification.trySend(player, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
            }
            ci.cancel();
        }
    }

    @Unique
    private static UUID resolveResponsible(Entity entity, ServerLevel level) {
        if (entity instanceof ServerPlayer player) return player.getUUID();
        return WorldRegistry.get(level)
                .getTrackerManager()
                .getInfluencedEntityTracker()
                .getResponsible(entity);
    }
}