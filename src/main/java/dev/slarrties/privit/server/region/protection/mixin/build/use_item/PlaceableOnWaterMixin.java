package dev.slarrties.privit.server.region.protection.mixin.build.use_item;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.context.UseOnContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.BUILD)
@Mixin(BlockItem.class)
public abstract class PlaceableOnWaterMixin {

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void preventPlaceOnWater(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!((Object) this instanceof PlaceOnWaterBlockItem)) return;
        if (context.getLevel().isClientSide()) return;
        if (!(context.getPlayer() instanceof ServerPlayer serverPlayer)) return;

        BlockPos placePos = context.getClickedPos();

        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.BUILD, placePos, serverPlayer.level())) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_PLACE_BLOCK, Color.RED);
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}