package dev.slarrties.privit.server.region.protection.mixin.use_sponges;

import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.util.PlayerNotification;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.protection.FluidOriginTracker;
import dev.slarrties.privit.server.tracking.protection.SpongeOriginTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.TraversalNodeStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SpongeBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import java.util.UUID;
import java.util.function.Function;
import java.util.function.Consumer;
import java.util.function.BiConsumer;

@AssociatedRule({ Rule.USE_SPONGES, Rule.USE_FLUIDS })
@Mixin(SpongeBlock.class)
public abstract class SpongeAbsorbMixin {

    @WrapOperation(
            method = "removeWaterBreadthFirstSearch",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/BlockPos;breadthFirstTraversal(Lnet/minecraft/core/BlockPos;IILjava/util/function/BiConsumer;Ljava/util/function/Function;)I"
            )
    )
    private int wrapBreadthFirstTraversal(
            BlockPos startPos, int maxDepth, int maxCount,
            BiConsumer<BlockPos, Consumer<BlockPos>> neighborConsumer,
            Function<BlockPos, TraversalNodeStatus> originalStatusFunction,
            Operation<Integer> original,
            @Local(argsOnly = true) Level level
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return original.call(startPos, maxDepth, maxCount, neighborConsumer, originalStatusFunction);
        }

        SpongeOriginTracker tracker = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getSpongeOriginTracker();
        UUID responsible = tracker.getResponsible(startPos);
        if (responsible == null) {
            return original.call(startPos, maxDepth, maxCount, neighborConsumer, originalStatusFunction);
        }

        boolean[] notified = { false };
        Function<BlockPos, TraversalNodeStatus> wrappedStatusFunction = (pos) -> {
            if (!RegionPermissionChecker.isAllowed(responsible, Rule.USE_SPONGES, pos, serverLevel)) {
                notified[0] = true;
                return TraversalNodeStatus.SKIP;
            }

            TraversalNodeStatus status = originalStatusFunction.apply(pos);
            if (status == TraversalNodeStatus.ACCEPT) {
                FluidOriginTracker fluidTracker = WorldRegistry.get(serverLevel)
                        .getTrackerManager()
                        .getFluidOriginTracker();
                fluidTracker.remove(pos);
            }

            return status;
        };

        int result = original.call(startPos, maxDepth, maxCount, neighborConsumer, wrappedStatusFunction);

        if (notified[0]) {
            ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(responsible);
            PlayerNotification.trySend(player, NotificationType.DENY_USE_SPONGE, Color.RED);
        }

        return result;
    }
}