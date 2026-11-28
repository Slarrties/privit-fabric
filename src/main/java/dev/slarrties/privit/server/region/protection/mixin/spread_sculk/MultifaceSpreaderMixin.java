package dev.slarrties.privit.server.region.protection.mixin.spread_sculk;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.tracking.context.SculkBloomContext;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.MultifaceSpreader;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;
import java.util.Optional;

@AssociatedRule(Rule.SPREAD_SCULK)
@Mixin(MultifaceSpreader.class)
public abstract class MultifaceSpreaderMixin {

    @Inject(method = "spreadToFace", at = @At("HEAD"), cancellable = true)
    private void privit$denyVeinSpreadIntoRegion(
            LevelAccessor level,
            MultifaceSpreader.SpreadPos spreadPos,
            boolean postProcess,
            CallbackInfoReturnable<Optional<MultifaceSpreader.SpreadPos>> cir
    ) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        UUID responsible = SculkBloomContext.getResponsible();
        if (responsible == null) return;

        if (!RegionPermissionChecker.isAllowed(responsible, Rule.SPREAD_SCULK, spreadPos.pos(), serverLevel)) {
            cir.setReturnValue(Optional.empty());
        }
    }
}