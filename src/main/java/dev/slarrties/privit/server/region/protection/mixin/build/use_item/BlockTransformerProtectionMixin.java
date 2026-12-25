package dev.slarrties.privit.server.region.protection.mixin.build.use_item;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.util.PlayerNotification;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.BUILD)
@Mixin(BlockTransformer.class)
public abstract class BlockTransformerProtectionMixin {

    @Inject(method = "transformBlock", at = @At("HEAD"), cancellable = true)
    private void guardBlockTransform(
            UseOnContext context,
            CallbackInfoReturnable<InteractionResult> cir
    ) {
        if (context.getLevel().isClientSide()) return;
        if (!(context.getPlayer() instanceof ServerPlayer serverPlayer)) return;

        ItemStack stack = context.getItemInHand();
        Holder<BlockTransformer> transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null) return;

        BlockPos pos = context.getClickedPos();

        if (transformer.is(BlockTransformers.SHOVEL)) {
            BlockState state = context.getLevel().getBlockState(pos);

            if (state.getBlock() instanceof CampfireBlock) {
                return;
            }

            if (!RegionPermissionChecker.isAllowed(
                    serverPlayer.getUUID(), Rule.BUILD, pos, serverPlayer.level())) {
                PlayerNotification.trySend(
                        serverPlayer, NotificationType.DENY_BREAK_BLOCK, Color.RED);
                cir.setReturnValue(InteractionResult.FAIL);
            }
            return;
        }

        if (transformer.is(BlockTransformers.AXE)) {
            if (!RegionPermissionChecker.isAllowed(
                    serverPlayer.getUUID(), Rule.BUILD, pos, serverPlayer.level())) {
                PlayerNotification.trySend(
                        serverPlayer, NotificationType.DENY_BREAK_BLOCK, Color.RED);
                cir.setReturnValue(InteractionResult.FAIL);
            }
            return;
        }

        if (transformer.is(BlockTransformers.HOE)) {
            if (!RegionPermissionChecker.isAllowed(
                    serverPlayer.getUUID(), Rule.BUILD, pos, serverPlayer.level())) {
                PlayerNotification.trySend(
                        serverPlayer, NotificationType.DENY_BREAK_BLOCK, Color.RED);
                cir.setReturnValue(InteractionResult.PASS);
            }
        }
    }
}