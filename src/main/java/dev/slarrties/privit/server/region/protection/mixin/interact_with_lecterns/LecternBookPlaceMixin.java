package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;

import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.LecternBlock;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.network.ServerPlayerEntity;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternBlock.class)
public abstract class LecternBookPlaceMixin {

    @Inject(method = "putBookIfAbsent", at = @At("HEAD"), cancellable = true)
    private static void preventBookPlacement(@Nullable LivingEntity entity, World world,
                                             BlockPos pos, BlockState state, ItemStack stack,
                                             CallbackInfoReturnable<Boolean> cir) {
        if (world.isClient()) return;
        if (!(world instanceof ServerWorld serverWorld)) return;
        if (!(entity instanceof ServerPlayerEntity player)) return;

        if (!RegionPermissionChecker.isAllowed(player.getUuid(), Rule.INTERACT_WITH_LECTERNS, pos, serverWorld)) {
            PlayerNotification.trySend(player, NotificationType.DENY_INTERACT_LECTERN, Color.RED);
            cir.setReturnValue(false);
        }
    }
}