package dev.slarrties.privit.server.tracking.context;

import net.minecraft.world.item.ItemStack;

public final class DispenserDispenseContext {

    private static final ThreadLocal<DispenserDispenseContext> CURRENT = new ThreadLocal<>();

    private final ItemStack snapshot;
    private final long dispenserPos;

    private DispenserDispenseContext(ItemStack snapshot, long dispenserPos) {
        this.snapshot = snapshot;
        this.dispenserPos = dispenserPos;
    }

    public static void push(ItemStack snapshot, net.minecraft.core.BlockPos pos) {
        if (snapshot == null || pos == null) return;
        CURRENT.set(new DispenserDispenseContext(snapshot, pos.asLong()));
    }

    public static void pop() {
        CURRENT.remove();
    }

    public static DispenserDispenseContext getCurrent() {
        return CURRENT.get();
    }

    public ItemStack getSnapshot() {
        return snapshot;
    }

    public net.minecraft.core.BlockPos getDispenserPos() {
        return net.minecraft.core.BlockPos.of(dispenserPos);
    }
}