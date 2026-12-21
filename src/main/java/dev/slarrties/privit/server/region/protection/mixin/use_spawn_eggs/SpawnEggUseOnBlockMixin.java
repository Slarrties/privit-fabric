package dev.slarrties.privit.server.region.protection.mixin.use_spawn_eggs;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.tracking.context.EntitySpawnContext;
import dev.slarrties.privit.server.region.protection.AssociatedRule;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.USE_SPAWN_EGGS)
@Mixin(SpawnEggItem.class)
public abstract class SpawnEggUseOnBlockMixin {

    @Inject(
            method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD")
    )
    private void pushSpawnContext(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(context.getPlayer() instanceof ServerPlayer serverPlayer)) return;

        BlockPos clickedPos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(clickedPos);
        BlockPos spawnPos = state.getCollisionShape(context.getLevel(), clickedPos).isEmpty() ?
                clickedPos : clickedPos.relative(context.getClickedFace());

        EntitySpawnContext.push(serverPlayer, Vec3.atLowerCornerOf(spawnPos));
    }

    @Inject(
            method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At("RETURN")
    )
    private void popSpawnContext(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        EntitySpawnContext.pop();
    }
}