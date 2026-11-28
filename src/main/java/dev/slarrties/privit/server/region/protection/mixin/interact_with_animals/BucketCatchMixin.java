package dev.slarrties.privit.server.region.protection.mixin.interact_with_animals;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.slarrties.privit.common.notification.NotificationType;
import dev.slarrties.privit.common.region.Color;
import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.region.protection.RegionPermissionChecker;
import dev.slarrties.privit.server.util.PlayerNotification;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;

import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@AssociatedRule(Rule.INTERACT_WITH_ANIMALS)
@Mixin(BucketItem.class)
public abstract class BucketCatchMixin {

    // TODO: does not work
//    @WrapOperation(
//            method = "use",
//            at = @At(
//                    value = "INVOKE",
//                    target = "Lnet/minecraft/world/level/block/BucketPickup;pickupBlock(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;"
//            )
//    )
//    private ItemStack preventCatchInProtectedRegion(
//            BucketPickup instance,
//            LivingEntity livingEntity,
//            LevelAccessor levelAccessor,
//            BlockPos blockPos,
//            BlockState blockState,
//            Operation<ItemStack> original
//    ) {
//        BucketItem self = (BucketItem) (Object) this;
//        if (self.getContent() != Fluids.EMPTY) {
//            return original.call(instance, livingEntity, levelAccessor, blockPos, blockState);
//        }
//        if (!(livingEntity instanceof ServerPlayer serverPlayer)) {
//            return original.call(instance, livingEntity, levelAccessor, blockPos, blockState);
//        }
//        if (!(levelAccessor instanceof net.minecraft.server.level.ServerLevel level)) {
//            return original.call(instance, livingEntity, levelAccessor, blockPos, blockState);
//        }
//
//        Vec3 center = blockPos.getCenter();
//        boolean hasBucketable = !level.getEntitiesOfClass(
//                Entity.class,
//                new AABB(blockPos).inflate(2.0),
//                e -> e instanceof Bucketable && e.position().distanceToSqr(center) <= 9.0
//        ).isEmpty();
//
//        if (!RegionPermissionChecker.isAllowed(serverPlayer.getUUID(), Rule.INTERACT_WITH_ANIMALS, blockPos, level)) {
//            PlayerNotification.trySend(serverPlayer, NotificationType.DENY_ANIMAL_TAME_AND_BREED, Color.RED);
//            return ItemStack.EMPTY;
//        }
//
//        return original.call(instance, livingEntity, levelAccessor, blockPos, blockState);
//    }
}