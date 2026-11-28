package dev.slarrties.privit.server.region.protection.mixin.throw_potions;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@AssociatedRule(Rule.THROW_POTIONS)
@Mixin(ThrownLingeringPotion.class)
public abstract class ThrownLingeringPotionMixin {

    @WrapOperation(
            method = "onHitAsPotion",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean ensureCloudOwner(ServerLevel level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof AreaEffectCloud cloud && cloud.getOwner() == null) {
            ThrownLingeringPotion potion = (ThrownLingeringPotion) (Object) this;
            if (potion.getOwner() instanceof LivingEntity owner)
                cloud.setOwner(owner);
        }
        return original.call(level, entity);
    }
}