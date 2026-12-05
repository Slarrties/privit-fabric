package dev.slarrties.privit.server.region.protection.mixin.interact_with_lecterns;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.tracking.context.LecternMenuDuck;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.INTERACT_WITH_LECTERNS)
@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityMixin {

    @Inject(method = "createMenu", at = @At("RETURN"))
    private void onMenuCreated(int containerId, Inventory inventory, Player player, CallbackInfoReturnable<AbstractContainerMenu> cir) {
        AbstractContainerMenu menu = cir.getReturnValue();
        if (menu instanceof LecternMenuDuck duck) {
            LecternBlockEntity self = (LecternBlockEntity) (Object) this;
            duck.setLecternPos(self.getBlockPos());
        }
    }
}