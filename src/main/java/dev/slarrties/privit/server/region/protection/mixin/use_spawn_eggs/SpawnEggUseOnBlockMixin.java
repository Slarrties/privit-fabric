package dev.slarrties.privit.server.region.protection.mixin.use_spawn_eggs;

import dev.slarrties.privit.common.region.rule.Rule;
import dev.slarrties.privit.server.region.protection.AssociatedRule;
import dev.slarrties.privit.server.tracking.context.EntitySpawnContext;

import net.minecraft.block.BlockState;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.network.ServerPlayerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@AssociatedRule(Rule.USE_SPAWN_EGGS)
@Mixin(SpawnEggItem.class)
public abstract class SpawnEggUseOnBlockMixin {

    @Inject(method = "useOnBlock", at = @At("HEAD"))
    private void pushSpawnContext(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (!(context.getPlayer() instanceof ServerPlayerEntity serverPlayer)) return;

        BlockPos clickedPos = context.getBlockPos();
        BlockState state = context.getWorld().getBlockState(clickedPos);
        BlockPos spawnPos = state.getCollisionShape(context.getWorld(), clickedPos).isEmpty() ?
                clickedPos : clickedPos.offset(context.getSide());

        EntitySpawnContext.push(serverPlayer, new Vec3d(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ()));
    }

    @Inject(method = "useOnBlock", at = @At("RETURN"))
    private void popSpawnContext(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        EntitySpawnContext.pop();
    }
}