package dev.slarrties.privit.server.tracking.context;

import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public final class DispenserDispenseContext {

    private static final ThreadLocal<DispenserDispenseContext> CURRENT = new ThreadLocal<>();

    private final ItemStack snapshot;
    private final BlockPos dispenserPos;

    private DispenserDispenseContext(ItemStack snapshot, BlockPos dispenserPos) {
        this.snapshot = snapshot;
        this.dispenserPos = dispenserPos;
    }

    public static void push(ItemStack stack, BlockPos pos) {
        if (stack == null || pos == null) return;
        CURRENT.set(new DispenserDispenseContext(stack.copy(), pos));
    }

    public static void pop() {
        CURRENT.remove();
    }

    @Nullable
    public static DispenserDispenseContext getCurrent() {
        return CURRENT.get();
    }

    public ItemStack getSnapshot() {
        return snapshot;
    }

    public BlockPos getDispenserPos() {
        return dispenserPos;
    }
}