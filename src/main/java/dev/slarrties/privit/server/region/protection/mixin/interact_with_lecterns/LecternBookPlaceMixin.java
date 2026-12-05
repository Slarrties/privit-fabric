package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternBlock.class)
public abstract class LecternBookPlaceMixin {

    @Inject(method = "tryPlaceBook", at = @At("HEAD"), cancellable = true)
    private static void preventBookPlacement(@Nullable LivingEntity sourceEntity, Level level,
                                             BlockPos pos, BlockState state, ItemStack item, CallbackInfoReturnable<Boolean> cir) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!(sourceEntity instanceof ServerPlayer player)) return;

        boolean allowed = RegionPermissionChecker.isAllowed(player.getUUID(), Rule.INTERACT_WITH_LECTERNS, pos, serverLevel);

        if (!allowed) {
            PlayerNotification.trySend(player, NotificationType.DENY_INTERACT_LECTERN, Color.RED);
            cir.setReturnValue(false);
        }
    }
}