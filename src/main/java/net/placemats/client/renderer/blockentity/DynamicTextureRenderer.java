package net.placemats.client.renderer.blockentity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;
import net.placemats.client.renderer.DynamicTexturedBakedModel;
import net.placemats.client.renderer.PlaceMatRenderTypes;
import net.placemats.common.blockentity.IDynamicTexturedBlockEntity;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import static net.placemats.client.renderer.DynamicTexturedBakedModel.isMaterialOrTextureTranslucent;

/**
 * Utility class providing rendering logic for dynamic textured and colored blocks.
 */
@SuppressWarnings("unused")
public final class DynamicTextureRenderer {

    private DynamicTextureRenderer() {}

    /**
     * Renders dynamic animated and translucent block model quads for block entities implementing {@link IDynamicTexturedBlockEntity}.
     */
    public static void renderDynamicBlock(
            BlockEntity be,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {

        if (!(be instanceof IDynamicTexturedBlockEntity dtbe)) {
            return;
        }

        BlockState state = be.getBlockState();
        BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        if (!(blockModel instanceof DynamicTexturedBakedModel dtbm)) {
            return;
        }

        BlockPos pos = be.getBlockPos();
        RandomSource rand = RandomSource.create(state.getSeed(pos));
        ModelData modelData = be.getModelData();
        boolean isAnimated = dtbe.hasRainbowColor() || dtbe.hasMultiColor();
        boolean isTranslucent = dtbe.hasTranslucentColor()
                || dtbm.getOriginalModel().getRenderTypes(state, rand, modelData).contains(RenderType.translucent())
                || isMaterialOrTextureTranslucent(dtbe.getDynamicMaterial(), dtbe.getDynamicTextures(), rand);

        if (!isAnimated && !isTranslucent) {
            return;
        }

        List<BakedQuad> remapped = !isAnimated ? dtbe.getCachedDynamicQuads() : null;
        if (remapped == null) {
            BlockState materialState = dtbe.getDynamicMaterial();
            BakedModel baseModel = dtbm.getOriginalModel();

            if (materialState != null && (!modelData.has(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY) || modelData.get(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY) == null)) {
                modelData = modelData.derive().with(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY, materialState).build();
            }
            if (be.getLevel() != null) {
                modelData = dtbm.getModelData(be.getLevel(), be.getBlockPos(), state, modelData);
            }

            List<BakedQuad> quads = new ArrayList<>();
            for (Direction side : Direction.values()) {
                quads.addAll(baseModel.getQuads(state, side, rand, modelData, null));
            }
            quads.addAll(baseModel.getQuads(state, null, rand, modelData, null));

            remapped = dtbm.remapQuads(
                    quads,
                    dtbe.getDynamicMaterials(),
                    dtbe.getDynamicTextures(),
                    dtbe.getDynamicColors(),
                    dtbe.getDynamicEmissives(),
                    modelData,
                    rand,
                    null
            );

            if (!isAnimated) {
                dtbe.setCachedDynamicQuads(remapped);
            }
        }

        if (remapped.isEmpty()) {
            return;
        }

        Vec3 camPos = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        final float camRelX = (float) (camPos.x - pos.getX());
        final float camRelY = (float) (camPos.y - pos.getY());
        final float camRelZ = (float) (camPos.z - pos.getZ());

        Level level = be.getLevel();
        List<BakedQuad> sortedQuads = new ArrayList<>(remapped.size());
        for (BakedQuad quad : remapped) {
            if (level != null && shouldCullBoundaryQuad(level, pos, state, quad)) {
                continue;
            }
            sortedQuads.add(quad);
        }
        sortedQuads.sort((q1, q2) -> Double.compare(
                getQuadCameraDistSq(q2, camRelX, camRelY, camRelZ),
                getQuadCameraDistSq(q1, camRelX, camRelY, camRelZ)
        ));

        VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.DYNAMIC_TRANSLUCENT_BLOCK);
        if (!dtbe.hasDynamicEmissives()) {
            itemRenderer.renderQuadList(poseStack, consumer, sortedQuads, ItemStack.EMPTY, packedLight, packedOverlay);
        } else {
            for (BakedQuad quad : sortedQuads) {
                int quadLight = getQuadLight(packedLight, quad);
                itemRenderer.renderQuadList(poseStack, consumer, Collections.singletonList(quad), ItemStack.EMPTY, quadLight, packedOverlay);
            }
        }
    }

    private static int getQuadLight(int packedLight, BakedQuad quad) {
        int quadLight = packedLight;
        int[] vertices = quad.getVertices();

        if (vertices.length >= IQuadTransformer.STRIDE) {
            int quadUV2 = vertices[IQuadTransformer.UV2];
            int block = LightTexture.block(packedLight);
            int sky = LightTexture.sky(packedLight);
            int quadSky = LightTexture.sky(quadUV2);
            int quadBlock = LightTexture.block(quadUV2);

            quadLight = LightTexture.pack(Math.max(block, quadBlock), Math.max(sky, quadSky));
        }
        return quadLight;
    }

    /**
     * Renders dynamic remapped quads for a block model and texture/color configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {
        renderDynamicQuads(originalModel, dynamicModel, state, (Map<String, BlockState>) null, textures, colors, Collections.emptyMap(), ModelData.EMPTY, poseStack, buffer, packedLight, packedOverlay, itemRenderer);
    }

    /**
     * Renders dynamic remapped quads for a block model, texture/color, and emissives configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            Map<String, Integer> emissives,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {
        renderDynamicQuads(originalModel, dynamicModel, state, (Map<String, BlockState>) null, textures, colors, emissives, ModelData.EMPTY, poseStack, buffer, packedLight, packedOverlay, itemRenderer);
    }

    /**
     * Renders dynamic remapped quads for a block model, material state, and texture/color configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            BlockState materialState,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            ModelData modelData,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {
        Map<String, BlockState> materials = materialState != null ? Collections.singletonMap("0", materialState) : null;
        renderDynamicQuads(originalModel, dynamicModel, state, materials, textures, colors, Collections.emptyMap(), modelData, poseStack, buffer, packedLight, packedOverlay, itemRenderer);
    }

    /**
     * Renders dynamic remapped quads for a block model, material state, texture/color, and emissives configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            BlockState materialState,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            Map<String, Integer> emissives,
            ModelData modelData,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {
        Map<String, BlockState> materials = materialState != null ? Collections.singletonMap("0", materialState) : null;
        renderDynamicQuads(originalModel, dynamicModel, state, materials, textures, colors, emissives, modelData, poseStack, buffer, packedLight, packedOverlay, itemRenderer);
    }

    /**
     * Renders dynamic remapped quads for a block model, materials mapping, and texture/color configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            Map<String, BlockState> materials,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            ModelData modelData,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {
        renderDynamicQuads(originalModel, dynamicModel, state, materials, textures, colors, Collections.emptyMap(), modelData, poseStack, buffer, packedLight, packedOverlay, itemRenderer);
    }

    /**
     * Renders dynamic remapped quads for a block model, materials mapping, texture/color, and emissives configuration.
     */
    public static void renderDynamicQuads(
            BakedModel originalModel,
            DynamicTexturedBakedModel dynamicModel,
            BlockState state,
            Map<String, BlockState> materials,
            Map<String, ResourceLocation> textures,
            Map<String, Integer> colors,
            Map<String, Integer> emissives,
            ModelData modelData,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {

        RandomSource rand = RandomSource.create(42L);
        List<BakedQuad> quads = new ArrayList<>();
        for (Direction side : Direction.values()) {
            quads.addAll(originalModel.getQuads(state, side, rand, modelData, null));
        }
        quads.addAll(originalModel.getQuads(state, null, rand, modelData, null));

        List<BakedQuad> remapped = dynamicModel.remapQuads(quads, materials, textures, colors, emissives, modelData, rand, null);
        if (remapped.isEmpty()) {
            return;
        }

        Matrix4f pose = poseStack.last().pose();
        List<BakedQuad> sortedQuads = new ArrayList<>(remapped);
        sortedQuads.sort((q1, q2) -> Double.compare(
                getQuadPoseDistSq(q2, pose),
                getQuadPoseDistSq(q1, pose)
        ));

        VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.DYNAMIC_TRANSLUCENT_BLOCK);
        for (BakedQuad quad : sortedQuads) {
            int quadLight = getQuadLight(packedLight, quad);
            itemRenderer.renderQuadList(poseStack, consumer, Collections.singletonList(quad), ItemStack.EMPTY, quadLight, packedOverlay);
        }
    }

    private static double getQuadCameraDistSq(BakedQuad quad, float camRelX, float camRelY, float camRelZ) {
        int[] v = quad.getVertices();
        int stride = IQuadTransformer.STRIDE;
        if (v.length < stride * 4) {
            return 0.0;
        }

        float cx = 0f, cy = 0f, cz = 0f;
        for (int i = 0; i < 4; i++) {
            int off = i * stride + IQuadTransformer.POSITION;
            cx += Float.intBitsToFloat(v[off]);
            cy += Float.intBitsToFloat(v[off + 1]);
            cz += Float.intBitsToFloat(v[off + 2]);
        }
        cx *= 0.25f;
        cy *= 0.25f;
        cz *= 0.25f;

        var normal = quad.getDirection().getNormal();
        cx += normal.getX() * 0.002f;
        cy += normal.getY() * 0.002f;
        cz += normal.getZ() * 0.002f;

        double dx = cx - camRelX;
        double dy = cy - camRelY;
        double dz = cz - camRelZ;
        return dx * dx + dy * dy + dz * dz;
    }

    private static double getQuadPoseDistSq(BakedQuad quad, Matrix4f pose) {
        int[] v = quad.getVertices();
        int stride = IQuadTransformer.STRIDE;
        if (v.length < stride * 4) {
            return 0.0;
        }

        float cx = 0f, cy = 0f, cz = 0f;
        for (int i = 0; i < 4; i++) {
            int off = i * stride + IQuadTransformer.POSITION;
            cx += Float.intBitsToFloat(v[off]);
            cy += Float.intBitsToFloat(v[off + 1]);
            cz += Float.intBitsToFloat(v[off + 2]);
        }
        cx *= 0.25f;
        cy *= 0.25f;
        cz *= 0.25f;

        var normal = quad.getDirection().getNormal();
        cx += normal.getX() * 0.002f;
        cy += normal.getY() * 0.002f;
        cz += normal.getZ() * 0.002f;

        Vector4f transformed = new Vector4f(cx, cy, cz, 1.0f).mul(pose);
        return (double) transformed.x() * transformed.x()
                + (double) transformed.y() * transformed.y()
                + (double) transformed.z() * transformed.z();
    }

    private static boolean shouldCullBoundaryQuad(Level level, BlockPos pos, BlockState state, BakedQuad quad) {
        Direction dir = quad.getDirection();
        if (isNotFlushWithBoundary(quad, dir)) {
            return false;
        }

        BlockPos neighborPos = pos.relative(dir);
        BlockState neighborState = level.getBlockState(neighborPos);
        if (neighborState.isAir()) {
            return false;
        }

        // Only cull against the same translucent block or solid full opaque faces.
        if (neighborState.getBlock() != state.getBlock()) {
            return false;
        }

        BakedModel neighborModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(neighborState);
        if (neighborModel instanceof DynamicTexturedBakedModel dtbm) {
            neighborModel = dtbm.getOriginalModel();
        }

        Direction opposite = dir.getOpposite();
        RandomSource rand = RandomSource.create(42L);
        ModelData neighborData = ModelData.EMPTY;
        var neighborBe = level.getBlockEntity(neighborPos);
        if (neighborBe != null) {
            neighborData = neighborBe.getModelData();
        }

        List<BakedQuad> neighborQuads = new ArrayList<>();
        neighborQuads.addAll(neighborModel.getQuads(neighborState, opposite, rand, neighborData, null));
        neighborQuads.addAll(neighborModel.getQuads(neighborState, null, rand, neighborData, null));

        float[] myBounds = getQuadBounds2D(quad, dir);
        if (myBounds == null) {
            return false;
        }

        return isCoveredByNeighbor(myBounds, opposite, neighborQuads);
    }

    private static boolean isCoveredByNeighbor(float[] modelBounds, Direction opposite, List<BakedQuad> neighborQuads) {
        final float eps = 0.002f;
        List<float[]> rects = new ArrayList<>();

        for (BakedQuad nq : neighborQuads) {
            if (nq.getDirection() != opposite || isNotFlushWithBoundary(nq, opposite)) {
                continue;
            }
            float[] nb = getQuadBounds2D(nq, opposite);
            if (nb != null) {
                rects.add(nb);
            }
        }

        if (rects.isEmpty()) {
            return false;
        }

        // Single neighbor quad fully encloses modelBounds.
        for (float[] nb : rects) {
            if (nb[0] <= modelBounds[0] + eps && nb[1] >= modelBounds[1] - eps
                    && nb[2] <= modelBounds[2] + eps && nb[3] >= modelBounds[3] - eps) {
                return true;
            }
        }

        // Verify all 4 corners + center of modelBounds fall inside at least one neighbor quad.
        float[][] samplePoints = new float[][]{
                {modelBounds[0] + eps, modelBounds[2] + eps},
                {modelBounds[1] - eps, modelBounds[2] + eps},
                {modelBounds[0] + eps, modelBounds[3] - eps},
                {modelBounds[1] - eps, modelBounds[3] - eps},
                {(modelBounds[0] + modelBounds[1]) * 0.5f, (modelBounds[2] + modelBounds[3]) * 0.5f}
        };

        for (float[] pt : samplePoints) {
            boolean covered = false;
            for (float[] nb : rects) {
                if (pt[0] >= nb[0] - eps && pt[0] <= nb[1] + eps
                        && pt[1] >= nb[2] - eps && pt[1] <= nb[3] + eps) {
                    covered = true;
                    break;
                }
            }
            if (!covered) {
                return false;
            }
        }
        return true;
    }

    private static float[] getQuadBounds2D(BakedQuad quad, Direction dir) {
        int[] v = quad.getVertices();
        int stride = IQuadTransformer.STRIDE;

        if (v.length < stride * 4) {
            return null;
        }

        int axisA, axisB;
        switch (dir.getAxis()) {
            case X -> { axisA = 1; axisB = 2; }
            case Y -> { axisA = 0; axisB = 2; }
            default -> { axisA = 0; axisB = 1; }
        }

        float minA = Float.MAX_VALUE, maxA = -Float.MAX_VALUE;
        float minB = Float.MAX_VALUE, maxB = -Float.MAX_VALUE;

        for (int i = 0; i < 4; i++) {
            int off = i * stride + IQuadTransformer.POSITION;
            float a = Float.intBitsToFloat(v[off + axisA]);
            float b = Float.intBitsToFloat(v[off + axisB]);
            minA = Math.min(minA, a);
            maxA = Math.max(maxA, a);
            minB = Math.min(minB, b);
            maxB = Math.max(maxB, b);
        }
        return new float[]{minA, maxA, minB, maxB};
    }

    private static boolean isNotFlushWithBoundary(BakedQuad quad, Direction dir) {
        int[] v = quad.getVertices();
        int stride = IQuadTransformer.STRIDE;

        if (v.length < stride * 4) {
            return true;
        }

        int axis = dir.getAxis().ordinal();
        float expected = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 1.0f : 0.0f;

        for (int i = 0; i < 4; i++) {
            float coord = Float.intBitsToFloat(v[i * stride + IQuadTransformer.POSITION + axis]);
            if (Math.abs(coord - expected) > 0.001f) {
                return true;
            }
        }
        return false;
    }
}