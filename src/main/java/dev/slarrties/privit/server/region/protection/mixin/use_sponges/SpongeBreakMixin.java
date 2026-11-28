package dev.slarrties.privit.server.region.protection.mixin.use_sponges;

import dev.slarrties.privit.server.tracking.protection.SpongeOriginTracker;
import dev.slarrties.privit.server.world.WorldRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SpongeBlock;
import net.minecraft.world.level.block.WetSpongeBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class SpongeBreakMixin {

    // TODO: это работает, но сдвиг поршнем приведет к утечке
    @Inject(method = "destroy", at = @At("HEAD"))
    private void onSpongeRemove(LevelAccessor level, BlockPos pos, BlockState state, CallbackInfo ci) {
        boolean wasSponge = state.getBlock() instanceof SpongeBlock || state.getBlock() instanceof WetSpongeBlock;
        if (!wasSponge) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        SpongeOriginTracker tracker = WorldRegistry.get(serverLevel)
                .getTrackerManager()
                .getSpongeOriginTracker();
        tracker.remove(pos);
    }
}