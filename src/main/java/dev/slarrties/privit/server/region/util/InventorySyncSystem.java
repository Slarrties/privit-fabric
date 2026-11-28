package dev.slarrties.privit.server.region.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;

public final class InventorySyncSystem {

    private InventorySyncSystem() {}

    public static void syncHandSlot(ServerPlayer player, InteractionHand hand) {
        if (player == null) return;

        ItemStack stackInHand = player.getItemInHand(hand).copy();
        int slotId = handSlotId(player, hand);
        int stateId = player.containerMenu.incrementStateId();
        player.connection.send(new ClientboundContainerSetSlotPacket(player.containerMenu.containerId, stateId, slotId, stackInHand));
    }

    public static void syncHandSlotStrong(ServerPlayer player, InteractionHand hand) {
        if (player == null) return;

        ItemStack stackInHand = player.getItemInHand(hand).copy();
        int slotId = handSlotId(player, hand);
        int stateId = player.containerMenu.incrementStateId();

        player.connection.send(new ClientboundContainerSetSlotPacket(
                player.containerMenu.containerId,
                stateId,
                slotId,
                stackInHand
        ));
    }

    public static void syncFullInventory(ServerPlayer player) {
        if (player == null) return;

        player.containerMenu.incrementStateId();
        player.containerMenu.broadcastChanges();
        player.getInventory().setChanged();
    }

    private static int handSlotId(ServerPlayer player, InteractionHand hand) {
        if (hand == InteractionHand.OFF_HAND) return 45;
        int selected = player.getInventory().getSelectedSlot();
        return (selected >= 0 ? selected : 0) + 36;
    }
}