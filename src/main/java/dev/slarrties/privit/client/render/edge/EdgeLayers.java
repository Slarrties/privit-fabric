package dev.slarrties.privit.client.render.edge;

import dev.slarrties.privit.PrivitMod;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class EdgeLayers {

    private static final Identifier WHITE_TEX = Identifier.fromNamespaceAndPath(PrivitMod.MOD_ID, "textures/region/white.png");

    public static final RenderType EDGE_QUADS = RenderTypes.textSeeThrough(WHITE_TEX);

    private EdgeLayers() {}
}