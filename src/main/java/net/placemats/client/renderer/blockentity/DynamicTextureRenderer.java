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
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.data.ModelData;
import net.placemats.client.renderer.DynamicTexturedBakedModel;
import net.placemats.common.blockentity.IDynamicTexturedBlockEntity;

/**
 * Utility class providing rendering logic for dynamic textured and colored blocks.
 */
@SuppressWarnings("unused")
public final class DynamicTextureRenderer {

    private DynamicTextureRenderer() {}

    /**
     * Renders dynamic animated block model quads (ex. rainbow cycling) for block entities implementing {@link IDynamicTexturedBlockEntity}.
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

        boolean isAnimated = dtbe.hasRainbowColor() || dtbe.hasMultiColor();
        boolean isTranslucent = dtbe.hasTranslucentColor();
        if (!isAnimated && !isTranslucent) {
            return;
        }

        BlockState state = be.getBlockState();
        BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        if (!(blockModel instanceof DynamicTexturedBakedModel dtbm)) {
            return;
        }

        List<BakedQuad> remapped = !isAnimated ? dtbe.getCachedDynamicQuads() : null;
        if (remapped == null) {
            BlockState materialState = dtbe.getDynamicMaterial();
            BakedModel baseModel = dtbm.getOriginalModel();
            ModelData modelData = be.getModelData();

            if (materialState != null && (!modelData.has(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY) || modelData.get(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY) == null)) {
                modelData = modelData.derive().with(DynamicTexturedBakedModel.MATERIAL_STATE_PROPERTY, materialState).build();
            }
            if (be.getLevel() != null) {
                modelData = dtbm.getModelData(be.getLevel(), be.getBlockPos(), state, modelData);
            }

            RandomSource rand = RandomSource.create(42L);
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

        VertexConsumer consumer = buffer.getBuffer(Sheets.translucentCullBlockSheet());
        if (!dtbe.hasDynamicEmissives()) {
            // Submit all quads in a single batch.
            itemRenderer.renderQuadList(poseStack, consumer, remapped, ItemStack.EMPTY, packedLight, packedOverlay);
        } else {
            for (BakedQuad quad : remapped) {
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
                itemRenderer.renderQuadList(poseStack, consumer, Collections.singletonList(quad), ItemStack.EMPTY, quadLight, packedOverlay);
            }
        }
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
        VertexConsumer consumer = buffer.getBuffer(Sheets.translucentCullBlockSheet());
        for (BakedQuad quad : remapped) {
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
            itemRenderer.renderQuadList(poseStack, consumer, Collections.singletonList(quad), ItemStack.EMPTY, quadLight, packedOverlay);
        }
    }
}
