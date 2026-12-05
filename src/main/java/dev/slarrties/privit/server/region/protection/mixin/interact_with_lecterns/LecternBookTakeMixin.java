package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.context.LecternMenuDuck;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternMenu.class)
public abstract class LecternBookTakeMixin {

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void preventBookTake(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (buttonId != 3) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        if (!(serverPlayer.level() instanceof ServerLevel serverLevel)) return;

        BlockPos lecternPos = resolveLecternPos();
        if (lecternPos == null) return;
        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.INTERACT_WITH_LECTERNS, lecternPos, serverLevel)) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_INTERACT_LECTERN, Color.RED);
            cir.setReturnValue(false);
        }
    }

    @Unique
    private BlockPos resolveLecternPos() {
        LecternMenu self = (LecternMenu) (Object) this;
        if (self instanceof LecternMenuDuck duck)
            return duck.getLecternPos();

        return null;
    }
}