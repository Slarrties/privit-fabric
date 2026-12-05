package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.context.LecternMenuDuck;

import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternScreenHandler.class)
public abstract class LecternBookTakeMixin {

    @Inject(method = "onButtonClick", at = @At("HEAD"), cancellable = true)
    private void preventBookTake(PlayerEntity player, int id, CallbackInfoReturnable<Boolean> cir) {
        if (id != 3) return;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
        if (!(serverPlayer.getWorld() instanceof ServerWorld serverWorld)) return;

        BlockPos lecternPos = resolveLecternPos();
        if (lecternPos == null) return;
        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUuid(), Rule.INTERACT_WITH_LECTERNS, lecternPos, serverWorld)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_INTERACT_LECTERN, Color.RED);
            cir.setReturnValue(false);
        }
    }

    @Unique
    private BlockPos resolveLecternPos() {
        LecternScreenHandler self = (LecternScreenHandler) (Object) this;
        if (self instanceof LecternMenuDuck duck)
            return duck.getLecternPos();

        return null;
    }
}