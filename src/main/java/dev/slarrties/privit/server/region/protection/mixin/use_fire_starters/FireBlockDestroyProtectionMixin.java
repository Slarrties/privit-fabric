package dev.slarrties.privit.server.region.protection.mixin.use_fire_starters;

import dev.slarrties.privit.PrivitMod;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.world.WorldRegistry;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.tracking.protection.FireOriginTracker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.USE_FIRE_STARTERS)
@Mixin(Block.class)
public abstract class FireBlockDestroyProtectionMixin {

    @Inject(method = "playerWillDestroy", at = @At("HEAD"))
    private void onBreak(Level level, BlockPos pos, BlockState state, Player player, CallbackInfoReturnable<BlockState> cir) {
        if (!(state.getBlock() instanceof BaseFireBlock)) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        FireOriginTracker fireTracker = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getFireOriginTracker();
        fireTracker.remove(pos);
    }
}