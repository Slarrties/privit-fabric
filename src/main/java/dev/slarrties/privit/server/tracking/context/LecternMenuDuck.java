package dev.slarrties.privit.server.tracking.context;

import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public interface LecternMenuDuck {

    @Nullable
    BlockPos getLecternPos();

    void setLecternPos(BlockPos pos);
}