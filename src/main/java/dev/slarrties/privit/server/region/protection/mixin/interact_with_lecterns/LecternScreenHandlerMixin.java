package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.tracking.context.LecternMenuDuck;

import net.minecraft.util.math.BlockPos;
import net.minecraft.screen.LecternScreenHandler;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternScreenHandler.class)
public abstract class LecternScreenHandlerMixin implements LecternMenuDuck {

    @Unique
    private BlockPos lecternPos;

    @Override
    public BlockPos getLecternPos() { return lecternPos; }

    @Override
    public void setLecternPos(BlockPos pos) { this.lecternPos = pos; }
}