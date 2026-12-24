package dev.slarrties.privit.client.render.adapter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.slarrties.privit.client.render.config.RenderConfig;
import dev.slarrties.privit.client.render.edge.Edge;
import dev.slarrties.privit.client.render.edge.EdgeTint;
import dev.slarrties.privit.client.render.edge.EdgeLayers;
import dev.slarrties.privit.client.render.edge.EdgeTintCache;
import dev.slarrties.privit.client.render.face.Face;
import dev.slarrties.privit.client.render.face.FaceTint;
import dev.slarrties.privit.client.render.face.FaceMesh;
import dev.slarrties.privit.client.render.face.FaceLayers;
import dev.slarrties.privit.client.render.face.FaceTintCache;
import dev.slarrties.privit.client.render.state.RegionRenderEntry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.feature.CustomFeatureRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;

import org.joml.Matrix4f;

import java.util.List;
import java.util.Objects;

public class RenderAdapter {

    private final RenderConfig profile;
    private final FaceTintCache faceTintCache;
    private final EdgeTintCache edgeTintCache;
    private final FaceLayers faceLayers;

    public RenderAdapter(RenderConfig profile, FaceTintCache faceTintCache,
                         EdgeTintCache edgeTintCache, FaceLayers faceLayers) {
        this.profile = Objects.requireNonNull(profile);
        this.faceTintCache = Objects.requireNonNull(faceTintCache);
        this.edgeTintCache = Objects.requireNonNull(edgeTintCache);
        this.faceLayers = Objects.requireNonNull(faceLayers);
    }

    public void renderFaces(List<FaceMesh> meshes, LevelRenderContext context) {
        PoseStack poseStack = context.poseStack();
        OrderedSubmitNodeCollector ordered = context.submitNodeCollector().order(0);

        if (!(ordered instanceof SubmitNodeCollection collection)) return;

        float inset = profile.inset();
        float scale = profile.textureScale();

        for (FaceMesh mesh : meshes) {
            if (mesh.isEmpty()) continue;

            for (Face face : mesh.faces()) {
                var layer = faceLayers.getLayer(face.type());
                FaceTint tint = faceTintCache.get(profile, face.color(), face.type());

                collection.afterTerrain.submit(new CustomFeatureRenderer.Submit(poseStack.last().copy(), layer, (pose, buffer) -> {
                            Matrix4f matrix = pose.pose();

                            face.emitQuad(
                                    (x, y, z, u, v, nx, ny, nz) ->
                                            buffer.addVertex(matrix, x, y, z)
                                                    .setColor(tint.red(), tint.green(), tint.blue(), tint.alpha())
                                                    .setUv(u, v)
                                                    .setUv1(0, 10)
                                                    .setUv2(0xF0, 0xF0)
                                                    .setNormal(nx, ny, nz),
                                    inset,
                                    scale
                            );
                        }
                ));
            }
        }
    }

    public void renderEdges(List<RegionRenderEntry> entries, LevelRenderContext context) {
        PoseStack poseStack = context.poseStack();
        OrderedSubmitNodeCollector ordered = context.submitNodeCollector().order(0);

        if (!(ordered instanceof SubmitNodeCollection collection)) return;

        for (RegionRenderEntry entry : entries) {
            EdgeTint tint = edgeTintCache.get(profile, entry.color());
            float red = tint.red();
            float green = tint.green();
            float blue = tint.blue();
            float alpha = tint.alpha();

            collection.afterTerrain.submit(new CustomFeatureRenderer.Submit(poseStack.last().copy(), EdgeLayers.EDGE_QUADS,
                    (pose, buffer) -> {
                        Matrix4f matrix = pose.pose();

                        for (Edge edge : entry.cachedEdges().solid()) {
                            emitSolidLine(buffer, matrix, edge, red, green, blue, alpha);
                        }

                        for (Edge edge : entry.cachedEdges().dashed()) {
                            emitDashedLine(buffer, matrix, edge, red, green, blue, alpha);
                        }
                    }
            ));
        }
    }

    private void emitSolidLine(VertexConsumer buffer, Matrix4f matrix, Edge edge,
                               float red, float green, float blue, float alpha) {
        emitRibbon(buffer, matrix,
                (float) edge.x1(), (float) edge.y1(), (float) edge.z1(),
                (float) edge.x2(), (float) edge.y2(), (float) edge.z2(),
                red, green, blue, alpha);
    }

    private void emitDashedLine(VertexConsumer buffer, Matrix4f matrix, Edge edge,
                                float red, float green, float blue, float alpha) {
        double dx = edge.x2() - edge.x1();
        double dy = edge.y2() - edge.y1();
        double dz = edge.z2() - edge.z1();

        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.001) return;

        double dashLength = profile.dashLength();
        double dashGap = profile.dashGap();
        double segmentLength = dashLength + dashGap;

        int segments = (int) Math.ceil(length / segmentLength);

        for (int i = 0; i < segments; i++) {
            double start = i * segmentLength / length;
            double end = Math.min((i * segmentLength + dashLength) / length, 1.0);

            if (start >= 1.0) break;

            emitRibbon(buffer, matrix,
                    (float) (edge.x1() + dx * start),
                    (float) (edge.y1() + dy * start),
                    (float) (edge.z1() + dz * start),
                    (float) (edge.x1() + dx * end),
                    (float) (edge.y1() + dy * end),
                    (float) (edge.z1() + dz * end),
                    red, green, blue, alpha
            );
        }
    }

    private void emitRibbon(VertexConsumer buffer, Matrix4f matrix,
                            float x1, float y1, float z1,
                            float x2, float y2, float z2,
                            float red, float green, float blue, float alpha) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;

        float length = Math.max((float) Math.sqrt(dx * dx + dy * dy + dz * dz), 1.0e-6f);

        float nx = dx / length;
        float ny = dy / length;
        float nz = dz / length;

        var cameraPos = Minecraft.getInstance().gameRenderer.mainCamera().position();

        float midWorldX = (x1 + x2) * 0.5f;
        float midWorldY = (y1 + y2) * 0.5f;
        float midWorldZ = (z1 + z2) * 0.5f;

        float cameraX = (float) cameraPos.x - midWorldX;
        float cameraY = (float) cameraPos.y - midWorldY;
        float cameraZ = (float) cameraPos.z - midWorldZ;

        float distance = (float) Math.sqrt(cameraX * cameraX + cameraY * cameraY + cameraZ * cameraZ);
        float halfWidth = profile.edgeQuadHalfThickness() * (1.0f + distance * 0.08f);

        float sideX = cameraY * nz - cameraZ * ny;
        float sideY = cameraZ * nx - cameraX * nz;
        float sideZ = cameraX * ny - cameraY * nx;

        float sideLength = (float) Math.sqrt(sideX * sideX + sideY * sideY + sideZ * sideZ);

        if (sideLength < 1.0e-4f) {
            if (Math.abs(ny) < 0.9f) {
                sideX = nz;
                sideY = 0;
                sideZ = -nx;
            } else {
                sideX = 0;
                sideY = -nz;
                sideZ = ny;
            }

            sideLength = (float) Math.sqrt(sideX * sideX + sideY * sideY + sideZ * sideZ);
        }

        sideX = sideX / sideLength * halfWidth;
        sideY = sideY / sideLength * halfWidth;
        sideZ = sideZ / sideLength * halfWidth;

        float m0x = x1 - sideX;
        float m0y = y1 - sideY;
        float m0z = z1 - sideZ;

        float m1x = x2 - sideX;
        float m1y = y2 - sideY;
        float m1z = z2 - sideZ;

        float m2x = x2 + sideX;
        float m2y = y2 + sideY;
        float m2z = z2 + sideZ;

        float m3x = x1 + sideX;
        float m3y = y1 + sideY;
        float m3z = z1 + sideZ;

        float edge1X = m1x - m0x;
        float edge1Y = m1y - m0y;
        float edge1Z = m1z - m0z;

        float edge2X = m3x - m0x;
        float edge2Y = m3y - m0y;
        float edge2Z = m3z - m0z;

        float quadNormalX = edge1Y * edge2Z - edge1Z * edge2Y;
        float quadNormalY = edge1Z * edge2X - edge1X * edge2Z;
        float quadNormalZ = edge1X * edge2Y - edge1Y * edge2X;

        if (quadNormalX * cameraX + quadNormalY * cameraY + quadNormalZ * cameraZ < 0) {
            float tempX = m1x;
            float tempY = m1y;
            float tempZ = m1z;

            m1x = m3x;
            m1y = m3y;
            m1z = m3z;

            m3x = tempX;
            m3y = tempY;
            m3z = tempZ;
        }

        buffer.addVertex(matrix, m0x, m0y, m0z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5f, 0.5f)
                .setUv2(0xFF, 0xFF)
                .setNormal(nx, ny, nz);

        buffer.addVertex(matrix, m1x, m1y, m1z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5f, 0.5f)
                .setUv2(0xFF, 0xFF)
                .setNormal(nx, ny, nz);

        buffer.addVertex(matrix, m2x, m2y, m2z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5f, 0.5f)
                .setUv2(0xFF, 0xFF)
                .setNormal(nx, ny, nz);

        buffer.addVertex(matrix, m3x, m3y, m3z)
                .setColor(red, green, blue, alpha)
                .setUv(0.5f, 0.5f)
                .setUv2(0xFF, 0xFF)
                .setNormal(nx, ny, nz);
    }
}