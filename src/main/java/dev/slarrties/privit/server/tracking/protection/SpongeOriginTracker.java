package dev.slarrties.privit.server.tracking.protection;

import dev.slarrties.privit.PrivitMod;
import dev.slarrties.privit.server.tracking.origin.TimestampedBlockOriginTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;

public class SpongeOriginTracker extends TimestampedBlockOriginTracker {
    public SpongeOriginTracker(ServerLevel level) { super(level); }
}
