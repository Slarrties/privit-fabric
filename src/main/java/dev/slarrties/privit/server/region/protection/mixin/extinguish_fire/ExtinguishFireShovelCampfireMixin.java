package dev.slarrties.privit.server.region.protection.mixin.extinguish_fire;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.CampfireOriginTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.EXTINGUISH_FIRE)
@Mixin(CampfireBlock.class)
public abstract class ExtinguishFireShovelCampfireMixin {

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void preventExtinguish(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                   InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        if (level.isClientSide()) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        if (!stack.is(ItemTags.DOUSES_CAMPFIRES)) return;
        if (!(state.getBlock() instanceof CampfireBlock)) return;
        if (!state.getValue(CampfireBlock.LIT)) return;

        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.EXTINGUISH_FIRE, pos, serverPlayer.level())) {
            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_EXTINGUISH_FIRE, Color.RED);
            cir.setReturnValue(InteractionResult.FAIL);
        } else if (level instanceof ServerLevel serverLevel) {
            CampfireOriginTracker tracker = WorldRegistry.get(serverLevel)
                    .getTrackerManager()
                    .getCampfireOriginTracker();
            tracker.remove(pos);
        }
    }
}