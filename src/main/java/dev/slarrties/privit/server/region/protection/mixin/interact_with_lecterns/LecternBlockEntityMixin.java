package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.tracking.context.LecternMenuDuck;

import net.minecraft.screen.ScreenHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.block.entity.LecternBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityMixin {

    @Inject(method = "createMenu", at = @At("RETURN"))
    private void onMenuCreated(int i, PlayerInventory playerInventory, PlayerEntity playerEntity, CallbackInfoReturnable<ScreenHandler> cir) {
        ScreenHandler menu = cir.getReturnValue();
        if (menu instanceof LecternMenuDuck duck) {
            LecternBlockEntity self = (LecternBlockEntity) (Object) this;
            duck.setLecternPos(self.getPos());
        }
    }
}