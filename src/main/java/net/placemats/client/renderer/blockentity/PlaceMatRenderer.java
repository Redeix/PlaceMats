package net.placemats.client.renderer.blockentity;

import java.util.*;

import net.minecraftforge.client.RenderTypeHelper;
import net.placemats.common.commands.DebugDevView;
import net.placemats.config.PlaceMatConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import net.placemats.client.ClientProxy;
import net.placemats.client.renderer.PlaceMatRenderTypes;
import net.placemats.common.block.PlaceMatBlock;
import net.placemats.common.block.PlaceMatCardinalBlock;
import net.placemats.common.block.PlacementRange;
import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;
import net.placemats.common.data.resource.DefaultPlaceMatDefinitions;
import net.placemats.common.data.resource.DefinitionManager;
import net.placemats.common.simulation.SimulatedBlockHelper;
import net.placemats.compat.ModCompat;
import net.placemats.compat.tfc.TFCClientCompat;
import net.placemats.compat.tfc.TFCCompat;
import org.joml.Vector3f;
import org.joml.Vector4f;

@SuppressWarnings({"deprecation", "unused"})
public class PlaceMatRenderer implements BlockEntityRenderer<PlaceMatBlockEntity> {
    private static final Map<PlaceMatBlockEntity, QueuedTranslucentRender> QUEUED_TRANSLUCENT_RENDERS = new LinkedHashMap<>();

    private static final VertexConsumer NO_OP_VERTEX_CONSUMER = new VertexConsumer() {
        @Override
        public @NotNull VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public @NotNull VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public @NotNull VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public @NotNull VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public @NotNull VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {}

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {}

        @Override
        public void unsetDefaultColor() {}
    };

    private record QueuedTranslucentRender(PlaceMatBlockEntity be, int packedLight, int packedOverlay, boolean anyMoving) {}

    private final ItemRenderer itemRenderer;

    public PlaceMatRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(PlaceMatBlockEntity be, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        long start = DebugDevView.ENABLED ? System.nanoTime() : 0L;
        try {
            BlockState state = be.getBlockState();
            if (!(state.getBlock() instanceof PlaceMatBlock pmb))
                return;

            DynamicTextureRenderer.renderDynamicBlock(be, poseStack, buffer, packedLight, packedOverlay, this.itemRenderer);

            List<PlaceMatBlockEntity.PlacedItem> items = be.getPlacedItems();
            if (items.isEmpty()) {
                return;
            }

            Direction facing = (pmb.isRotateZones() && state.hasProperty(PlaceMatCardinalBlock.FACING)) ? state.getValue(PlaceMatCardinalBlock.FACING) : Direction.NORTH;

            poseStack.pushPose();
            poseStack.translate(0.5, 0, 0.5);
            if (facing != Direction.NORTH) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
            }
            poseStack.translate(-0.5, 0, -0.5);

            // Check if any item is still falling.
            boolean anyMoving = false;
            for (PlacedItem item : items) {
                if (Math.abs(item.getVisualHeight() - item.getTargetHeight()) > 0.001f || item.getVelocity() != 0f) {
                    anyMoving = true;
                    break;
                }
            }

            boolean canDeferTranslucent = be.getLevel() != null && be.getLevel() == Minecraft.getInstance().level;
            TranslucentDeferringBuffer deferringBuffer = canDeferTranslucent ? new TranslucentDeferringBuffer(buffer) : null;
            MultiBufferSource itemBuffer = canDeferTranslucent ? deferringBuffer : wrapBufferForPlacedItems(buffer);

            if (anyMoving) {
                be.invalidateItemRenderBatch();
                for (PlacedItem placed : items) {
                    renderSinglePlacedItem(be, pmb, placed, poseStack, itemBuffer, packedLight, packedOverlay, this.itemRenderer);
                }
                if (canDeferTranslucent && deferringBuffer.hasTranslucent) {
                    QUEUED_TRANSLUCENT_RENDERS.put(be, new QueuedTranslucentRender(be, packedLight, packedOverlay, true));
                }
            } else {
                Map<Object, List<Object>> staticBatch = be.getCachedStaticItemQuads();
                List<PlacedItem> dynamicItems = be.getCachedDynamicRenderItems();

                if (staticBatch == null || dynamicItems == null) {
                    staticBatch = new LinkedHashMap<>();
                    dynamicItems = new ArrayList<>();
                    buildStaticItemBatch(be, pmb, items, staticBatch, dynamicItems);
                    be.setCachedItemRenderBatch(staticBatch, dynamicItems);
                }

                // Render opaque static batches first. Translucent batches are sent after translucent blocks.
                for (Map.Entry<Object, List<Object>> entry : staticBatch.entrySet()) {
                    RenderType rt = (RenderType) entry.getKey();
                    if (rt == PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT) {
                        continue;
                    }
                    List<BakedQuad> quads = (List<BakedQuad>) (List<?>) entry.getValue();
                    if (!quads.isEmpty()) {
                        VertexConsumer consumer = buffer.getBuffer(rt);
                        itemRenderer.renderQuadList(poseStack, consumer, quads, ItemStack.EMPTY, packedLight, packedOverlay);
                    }
                }

                // Render any items that require special dynamic renderers.
                for (PlacedItem placed : dynamicItems) {
                    renderSinglePlacedItem(be, pmb, placed, poseStack, itemBuffer, packedLight, packedOverlay, this.itemRenderer);
                }

                List<Object> translucentQuads = staticBatch.get(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
                boolean hasTranslucentStatic = translucentQuads != null && !translucentQuads.isEmpty();
                if (canDeferTranslucent) {
                    if (hasTranslucentStatic || deferringBuffer.hasTranslucent) {
                        QUEUED_TRANSLUCENT_RENDERS.put(be, new QueuedTranslucentRender(be, packedLight, packedOverlay, false));
                    }
                } else if (hasTranslucentStatic) {
                    List<BakedQuad> quads = (List<BakedQuad>) (List<?>) translucentQuads;
                    VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
                    itemRenderer.renderQuadList(poseStack, consumer, quads, ItemStack.EMPTY, packedLight, packedOverlay);
                }
            }

            if (!canDeferTranslucent && buffer instanceof MultiBufferSource.BufferSource bufferSource) {
                bufferSource.endBatch(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
            }

            poseStack.popPose();
        } finally {
            if (DebugDevView.ENABLED && start != 0L) {
                long elapsed = System.nanoTime() - start;
                be.lastRenderNanos = (be.lastRenderNanos == 0L)
                        ? elapsed
                        : (long) (be.lastRenderNanos * 0.9 + elapsed * 0.1);
            }
        }
    }

    private void buildStaticItemBatch(
            PlaceMatBlockEntity be,
            PlaceMatBlock pmb,
            List<PlacedItem> items,
            Map<Object, List<Object>> staticBatchOut,
            List<PlacedItem> dynamicItemsOut) {

        RandomSource rand = RandomSource.create(42L);
        PoseStack localPose = new PoseStack();

        for (PlacedItem placed : items) {
            ItemStack stackToRender = placed.stack;
            PlacementRange range = placed.getOrResolveRange(be);
            boolean disableLayFlat = pmb.isDisableLayFlat() || (range != null && range.disableLayFlat());
            boolean disableCustomModels = pmb.isDisableCustomModels() || (range != null && range.disableCustomModels());

            DefinitionManager.PlaceMatDefinition def = placed.getOrResolveDefinition(be, range);
            if (disableCustomModels) {
                def = DefinitionManager.PlaceMatDefinition.DEFAULT(stackToRender.getItem());
            }

            // Special models or items relying on dynamic ItemColors use the standard path.
            if (!disableCustomModels && isSpecialModel(def)) {
                dynamicItemsOut.add(placed);
                continue;
            }

            BakedModel model = resolveOrCachePlacedModel(this.itemRenderer, be, placed, def, stackToRender, disableCustomModels);
            if (model.isCustomRenderer()) {
                dynamicItemsOut.add(placed);
                continue;
            }

            // If the transformed model still has tinted quads relying on ItemColors, keep normal path so colors stay.
            if (hasTintedQuads(model, rand)) {
                dynamicItemsOut.add(placed);
                continue;
            }

            localPose.pushPose();
            applyPlacedItemPose(be, placed, range, def, model, disableLayFlat, localPose);

            BakedModel transformedModel = model.applyTransform(ItemDisplayContext.FIXED, localPose, false);
            localPose.translate(-0.5F, -0.5F, -0.5F);

            Matrix4f poseMat = localPose.last().pose();
            Matrix3f normalMat = localPose.last().normal();

            for (BakedModel pass : transformedModel.getRenderPasses(stackToRender, false)) {
                List<RenderType> renderTypes = pass.getRenderTypes(stackToRender, false);
                RenderType rt = renderTypes.isEmpty()
                        ? RenderTypeHelper.getFallbackItemRenderType(stackToRender, pass, false)
                        : renderTypes.get(0);
                RenderType batchRt = remapPlacedItemRenderType(rt);

                List<Object> batchList = staticBatchOut.computeIfAbsent(batchRt, k -> new ArrayList<>());

                boolean foundAny = false;
                for (Direction side : Direction.values()) {
                    rand.setSeed(42L);
                    List<BakedQuad> sideQuads = pass.getQuads(null, side, rand, ModelData.EMPTY, rt);
                    if (!sideQuads.isEmpty()) {
                        foundAny = true;
                        for (BakedQuad quad : sideQuads) {
                            batchList.add(transformBakedQuadToPose(quad, poseMat, normalMat));
                        }
                    }
                }
                rand.setSeed(42L);
                List<BakedQuad> generalQuads = pass.getQuads(null, null, rand, ModelData.EMPTY, rt);
                if (!generalQuads.isEmpty()) {
                    foundAny = true;
                    for (BakedQuad quad : generalQuads) {
                        batchList.add(transformBakedQuadToPose(quad, poseMat, normalMat));
                    }
                }

                if (!foundAny) {
                    for (Direction side : Direction.values()) {
                        rand.setSeed(42L);
                        for (BakedQuad quad : pass.getQuads(null, side, rand, ModelData.EMPTY, null)) {
                            batchList.add(transformBakedQuadToPose(quad, poseMat, normalMat));
                        }
                    }
                    rand.setSeed(42L);
                    for (BakedQuad quad : pass.getQuads(null, null, rand, ModelData.EMPTY, null)) {
                        batchList.add(transformBakedQuadToPose(quad, poseMat, normalMat));
                    }
                }
            }

            localPose.popPose();
        }
    }

    /**
     * Renders all queued translucent placed items after translucent world blocks so they
     * blend over placemat blocks without being occluded or culling geometry behind them.
     */
    @SuppressWarnings("unchecked")
    public static void renderQueuedTranslucentItems(PoseStack poseStack, MultiBufferSource.BufferSource buffer, Vec3 camPos) {
        if (QUEUED_TRANSLUCENT_RENDERS.isEmpty()) {
            return;
        }

        List<QueuedTranslucentRender> renders = new ArrayList<>(QUEUED_TRANSLUCENT_RENDERS.values());
        QUEUED_TRANSLUCENT_RENDERS.clear();

        renders.sort((a, b) -> Double.compare(
                b.be().getBlockPos().getCenter().distanceToSqr(camPos),
                a.be().getBlockPos().getCenter().distanceToSqr(camPos)
        ));

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        MultiBufferSource translucentOnlyBuffer = wrapBufferTranslucentOnly(buffer);

        for (QueuedTranslucentRender entry : renders) {
            PlaceMatBlockEntity be = entry.be();
            if (be.isRemoved() || be.getLevel() == null) {
                continue;
            }
            BlockState state = be.getBlockState();
            if (!(state.getBlock() instanceof PlaceMatBlock pmb)) {
                continue;
            }
            List<PlacedItem> items = be.getPlacedItems();
            if (items.isEmpty()) {
                continue;
            }

            BlockPos pos = be.getBlockPos();
            Direction facing = (pmb.isRotateZones() && state.hasProperty(PlaceMatCardinalBlock.FACING)) ? state.getValue(PlaceMatCardinalBlock.FACING) : Direction.NORTH;

            poseStack.pushPose();
            try {
                poseStack.translate(pos.getX() - camPos.x, pos.getY() - camPos.y, pos.getZ() - camPos.z);
                poseStack.translate(0.5, 0, 0.5);
                if (facing != Direction.NORTH) {
                    poseStack.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
                }
                poseStack.translate(-0.5, 0, -0.5);

                if (entry.anyMoving()) {
                    for (PlacedItem placed : items) {
                        renderSinglePlacedItem(be, pmb, placed, poseStack, translucentOnlyBuffer, entry.packedLight(), entry.packedOverlay(), itemRenderer);
                    }
                } else {
                    Map<Object, List<Object>> staticBatch = be.getCachedStaticItemQuads();
                    if (staticBatch != null) {
                        List<Object> translucentQuads = staticBatch.get(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
                        if (translucentQuads != null && !translucentQuads.isEmpty()) {
                            List<BakedQuad> quads = (List<BakedQuad>) (List<?>) translucentQuads;
                            VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
                            itemRenderer.renderQuadList(poseStack, consumer, quads, ItemStack.EMPTY, entry.packedLight(), entry.packedOverlay());
                        }
                    }

                    List<PlacedItem> dynamicItems = be.getCachedDynamicRenderItems();
                    if (dynamicItems != null) {
                        for (PlacedItem placed : dynamicItems) {
                            renderSinglePlacedItem(be, pmb, placed, poseStack, translucentOnlyBuffer, entry.packedLight(), entry.packedOverlay(), itemRenderer);
                        }
                    }
                }
            } finally {
                poseStack.popPose();
            }
        }

        buffer.endBatch(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT);
    }

    private static MultiBufferSource wrapBufferForPlacedItems(MultiBufferSource buffer) {
        return rt -> buffer.getBuffer(remapPlacedItemRenderType(rt));
    }

    private static MultiBufferSource wrapBufferTranslucentOnly(MultiBufferSource buffer) {
        return rt -> isTranslucentPlacedItemRenderType(rt)
                ? buffer.getBuffer(PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT)
                : NO_OP_VERTEX_CONSUMER;
    }

    private static boolean isTranslucentPlacedItemRenderType(RenderType rt) {
        return rt == PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT
                || rt == RenderType.translucent()
                || rt == Sheets.translucentCullBlockSheet()
                || rt == Sheets.translucentItemSheet();
    }

    private static RenderType remapPlacedItemRenderType(RenderType rt) {
        if (isTranslucentPlacedItemRenderType(rt)) {
            return PlaceMatRenderTypes.PLACED_ITEM_TRANSLUCENT;
        }
        return rt;
    }

    private static final class TranslucentDeferringBuffer implements MultiBufferSource {
        private final MultiBufferSource delegate;
        private boolean hasTranslucent = false;

        private TranslucentDeferringBuffer(MultiBufferSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public @NotNull VertexConsumer getBuffer(@NotNull RenderType rt) {
            if (isTranslucentPlacedItemRenderType(rt)) {
                this.hasTranslucent = true;
                return NO_OP_VERTEX_CONSUMER;
            }
            return this.delegate.getBuffer(rt);
        }
    }

    private static boolean hasTintedQuads(BakedModel model, RandomSource rand) {
        rand.setSeed(42L);
        for (Direction side : Direction.values()) {
            for (BakedQuad q : model.getQuads(null, side, rand, ModelData.EMPTY, null)) {
                if (q.isTinted()) return true;
            }
        }
        rand.setSeed(42L);
        for (BakedQuad q : model.getQuads(null, null, rand, ModelData.EMPTY, null)) {
            if (q.isTinted()) return true;
        }
        return false;
    }

    private static BakedQuad transformBakedQuadToPose(BakedQuad quad, Matrix4f poseMat, Matrix3f normalMat) {
        int[] v = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        int stride = IQuadTransformer.STRIDE;

        Vector4f posVec = new Vector4f();
        Vector3f normVec = new Vector3f();

        for (int i = 0; i < 4; i++) {
            int base = i * stride;
            int posOff = base + IQuadTransformer.POSITION;
            float x = Float.intBitsToFloat(v[posOff]);
            float y = Float.intBitsToFloat(v[posOff + 1]);
            float z = Float.intBitsToFloat(v[posOff + 2]);

            posVec.set(x, y, z, 1.0f).mul(poseMat);
            v[posOff] = Float.floatToRawIntBits(posVec.x());
            v[posOff + 1] = Float.floatToRawIntBits(posVec.y());
            v[posOff + 2] = Float.floatToRawIntBits(posVec.z());

            int packedNorm = v[base + IQuadTransformer.NORMAL];
            float nx = ((byte) (packedNorm & 0xFF)) / 127.0f;
            float ny = ((byte) ((packedNorm >> 8) & 0xFF)) / 127.0f;
            float nz = ((byte) ((packedNorm >> 16) & 0xFF)) / 127.0f;

            normVec.set(nx, ny, nz).mul(normalMat).normalize();
            int bnx = ((byte) Math.round(normVec.x() * 127.0f)) & 0xFF;
            int bny = ((byte) Math.round(normVec.y() * 127.0f)) & 0xFF;
            int bnz = ((byte) Math.round(normVec.z() * 127.0f)) & 0xFF;
            v[base + IQuadTransformer.NORMAL] = bnx | (bny << 8) | (bnz << 16) | (packedNorm & 0xFF000000);
        }

        return new BakedQuad(v, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static void renderSinglePlacedItem(
            PlaceMatBlockEntity be,
            PlaceMatBlock pmb,
            PlacedItem placed,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay,
            ItemRenderer itemRenderer) {

        poseStack.pushPose();

        ItemStack stackToRender = placed.stack;
        PlacementRange range = placed.getOrResolveRange(be);

        boolean disableLayFlat = pmb.isDisableLayFlat() || (range != null && range.disableLayFlat());
        boolean disableCustomModels = pmb.isDisableCustomModels() || (range != null && range.disableCustomModels());

        DefinitionManager.PlaceMatDefinition def = placed.getOrResolveDefinition(be, range);
        if (disableCustomModels) {
            def = DefinitionManager.PlaceMatDefinition.DEFAULT(stackToRender.getItem());
        }

        if (!disableCustomModels && isSpecialModel(def)) {
            float multiplier = be.getScaleMultiplier(range);
            float elevation = be.getEffectiveElevation(range);
            float[] rotation = be.getEffectiveRotation(range);

            float itemHalfHeight = (def.getItemHeight() * multiplier) / 2.0f;
            float collisionCenterX = placed.pos.x + (def.size().x * multiplier) / 2.0f;
            float collisionCenterY = placed.baseHeight + placed.getVisualHeight() + elevation + itemHalfHeight;
            float collisionCenterZ = placed.pos.y + (def.size().y * multiplier) / 2.0f;

            poseStack.translate(collisionCenterX, collisionCenterY, collisionCenterZ);

            float extraRoll = def.rot() != null ? def.rot().x : 0f;
            float extraPitch = def.rot() != null ? def.rot().y : 0f;
            float extraYaw = def.rot() != null ? def.rot().z : 0f;

            poseStack.mulPose(Axis.XP.rotationDegrees(placed.pitch + rotation[1] + extraPitch));
            poseStack.mulPose(Axis.ZP.rotationDegrees(placed.roll + rotation[2] + extraRoll));
            poseStack.mulPose(Axis.YP.rotationDegrees(placed.rotation + rotation[0] + extraYaw));

            float effectiveScale = def.scale() * multiplier;
            poseStack.scale(effectiveScale, effectiveScale, effectiveScale);

            float offsetX = def.pos() != null ? def.pos().x : 0f;
            float offsetY = def.pos() != null ? def.pos().y : 0f;
            float offsetZ = def.pos() != null ? def.pos().z : 0f;
            float localHalfHeight = effectiveScale > 0 ? (itemHalfHeight / effectiveScale) : itemHalfHeight;
            poseStack.translate(offsetX, offsetY - localHalfHeight, offsetZ);

            if (tryRenderSpecialModel(def, stackToRender, poseStack, buffer, packedLight, packedOverlay)) {
                poseStack.popPose();
                return;
            }
            poseStack.popPose();
            poseStack.pushPose();
        }

        BakedModel model = resolveOrCachePlacedModel(itemRenderer, be, placed, def, stackToRender, disableCustomModels);
        applyPlacedItemPose(be, placed, range, def, model, disableLayFlat, poseStack);

        itemRenderer.render(stackToRender, ItemDisplayContext.FIXED, false, poseStack, buffer, packedLight, packedOverlay, model);

        poseStack.popPose();
    }

    private static void applyPlacedItemPose(
            PlaceMatBlockEntity be,
            PlacedItem placed,
            @Nullable PlacementRange range,
            DefinitionManager.PlaceMatDefinition def,
            BakedModel model,
            boolean disableLayFlat,
            PoseStack poseStack) {

        float multiplier = be.getScaleMultiplier(range);
        float elevation = be.getEffectiveElevation(range);
        float[] rotation = be.getEffectiveRotation(range);

        float itemHalfHeight = (def.getItemHeight() * multiplier) / 2.0f;
        float collisionCenterX = placed.pos.x + (def.size().x * multiplier) / 2.0f;
        float collisionCenterY = placed.baseHeight + placed.getVisualHeight() + elevation + itemHalfHeight;
        float collisionCenterZ = placed.pos.y + (def.size().y * multiplier) / 2.0f;

        // Transform to 3D centerpoint of item collision shape.
        poseStack.translate(collisionCenterX, collisionCenterY, collisionCenterZ);

        float extraRoll = def.rot() != null ? def.rot().x : 0f;
        float extraPitch = def.rot() != null ? def.rot().y : 0f;
        float extraYaw = def.rot() != null ? def.rot().z : 0f;

        // Rotate around the 3D centerpoint of the collision shape.
        poseStack.mulPose(Axis.XP.rotationDegrees(placed.pitch + rotation[1] + extraPitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(placed.roll + rotation[2] + extraRoll));
        poseStack.mulPose(Axis.YP.rotationDegrees(placed.rotation + rotation[0] + extraYaw));

        float effectiveScale = def.scale() * multiplier;
        poseStack.scale(effectiveScale, effectiveScale, effectiveScale);

        // Apply model position offset and move from 3D center down to model base.
        float offsetX = def.pos() != null ? def.pos().x : 0f;
        float offsetY = def.pos() != null ? def.pos().y : 0f;
        float offsetZ = def.pos() != null ? def.pos().z : 0f;
        float localHalfHeight = effectiveScale > 0 ? (itemHalfHeight / effectiveScale) : itemHalfHeight;
        poseStack.translate(offsetX, offsetY - localHalfHeight, offsetZ);

        var fixedTransform = model.getTransforms().getTransform(ItemDisplayContext.FIXED);

        if (!disableLayFlat && def.flat()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            // Counteract model specific fixed translations.
            poseStack.translate(-fixedTransform.translation.x() / 16.0, -fixedTransform.translation.y() / 16.0, -fixedTransform.translation.z() / 16.0);
            // Move so it sits on the surface.
            poseStack.translate(0, 0, -0.0625 * fixedTransform.scale.z());
        } else {
            poseStack.translate(-fixedTransform.translation.x() / 16.0, -fixedTransform.translation.y() / 16.0, -fixedTransform.translation.z() / 16.0);
            if (model.isGui3d()) {
                // 3D models are centered at 0.5. Move up by half their height.
                poseStack.translate(0, 0.5 * fixedTransform.scale.y(), 0);
            }
        }
    }

    private static BakedModel resolveOrCachePlacedModel(
            ItemRenderer itemRenderer,
            PlaceMatBlockEntity be,
            PlacedItem placed,
            DefinitionManager.PlaceMatDefinition def,
            ItemStack stackToRender,
            boolean disableCustomModels) {

        boolean isRotten = !disableCustomModels && def.modelRotten() != null && TFCCompat.INSTANCE.isRotten(stackToRender);
        if (placed.getCachedRenderModel() instanceof BakedModel cached
                && placed.isCachedModelRotten() == isRotten
                && placed.getCachedRenderDef() == def) {
            return cached;
        }

        BakedModel model;
        if (isRotten) {
            model = itemRenderer.getItemModelShaper().getModelManager().getModel(def.modelRotten());
            if (model == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
                model = resolvePlacedFallbackModel(itemRenderer, stackToRender, placed.getSimulatedState(), be, disableCustomModels);
            }
        } else if (!disableCustomModels && def.model() != null && DefaultPlaceMatDefinitions.isNotVirtualModel(def.model())) {
            model = itemRenderer.getItemModelShaper().getModelManager().getModel(def.model());
            if (model == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
                model = resolvePlacedFallbackModel(itemRenderer, stackToRender, placed.getSimulatedState(), be, disableCustomModels);
            }
        } else {
            model = resolvePlacedFallbackModel(itemRenderer, stackToRender, placed.getSimulatedState(), be, disableCustomModels);
        }
        if (!disableCustomModels) {
            model = getTransformedModel(model, def, stackToRender);
        }
        placed.setCachedRenderModel(model, def, isRotten);
        return model;
    }

    private static boolean isSpecialModel(DefinitionManager.PlaceMatDefinition def) {
        if (!ModCompat.TFC_LOADED || def.model() == null) {
            return false;
        }
        return DefaultPlaceMatDefinitions.TFC_INGOT_MODEL.equals(def.model())
                || DefaultPlaceMatDefinitions.TFC_DOUBLE_INGOT_MODEL.equals(def.model());
    }

    public static void renderBounds(PoseStack poseStack, MultiBufferSource buffer, PlacementRange range, float r, float g, float b) {
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, range.box(), r, g, b, 1.0f);
    }

    public static void renderItemOutline(PoseStack poseStack, MultiBufferSource buffer, PlacedItem placed, float r, float g, float b) {
        if (Minecraft.getInstance().options.hideGui || (Minecraft.getInstance().player != null && Minecraft.getInstance().player.isSpectator())) {
            return;
        }
        AABB box = placed.getVisualBox();
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, box, r, g, b, 1.0f);
    }

    @SuppressWarnings("deprecation")
    public static void renderPreview(PoseStack poseStack, MultiBufferSource buffer, Vec2 pos, Vec2 size, float scale, float rotation, float pitch, float roll, float height, boolean valid,
                                     ItemStack stack, ItemRenderer itemRenderer, PlacementRange targetRange, PlaceMatBlock pmb) {
        poseStack.pushPose();

        boolean disableLayFlat = pmb.isDisableLayFlat() || targetRange.disableLayFlat();
        boolean disableCustomModels = pmb.isDisableCustomModels() || targetRange.disableCustomModels();
        float multiplier = pmb.getScaleMultiplier() * targetRange.scaleMultiplier();

        // Render ghost item.
        poseStack.pushPose();
        double yMin = targetRange.box().minY;
        float elevation = pmb.getDefaultElevation() + targetRange.defaultElevation();
        float yawOffset = pmb.getDefaultYaw() + targetRange.defaultYaw();
        float pitchOffset = pmb.getDefaultPitch() + targetRange.defaultPitch();
        float rollOffset = pmb.getDefaultRoll() + targetRange.defaultRoll();

        DefinitionManager.PlaceMatDefinition def = DefinitionManager.getEffectiveDefinition(stack, pmb.defaultBlockState(), targetRange);
        if (disableCustomModels) {
            def = DefinitionManager.PlaceMatDefinition.DEFAULT(stack.getItem());
        }

        float itemHalfHeight = (def.getItemHeight() * multiplier) / 2.0f;
        float collisionCenterX = pos.x + (size.x * multiplier) / 2.0f;
        float collisionCenterY = (float) (yMin + height + elevation) + itemHalfHeight;
        float collisionCenterZ = pos.y + (size.y * multiplier) / 2.0f;

        // Transform to 3D centerpoint of item collision shape.
        poseStack.translate(collisionCenterX, collisionCenterY, collisionCenterZ);

        float extraRoll = def.rot() != null ? def.rot().x : 0f;
        float extraPitch = def.rot() != null ? def.rot().y : 0f;
        float extraYaw = def.rot() != null ? def.rot().z : 0f;

        poseStack.pushPose();
        // Rotate around the 3D centerpoint of the collision shape.
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch + pitchOffset + extraPitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll + rollOffset + extraRoll));
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation + yawOffset + extraYaw));

        float effectiveScale = scale * multiplier;
        poseStack.scale(effectiveScale, effectiveScale, effectiveScale);

        // Apply model position offset and move from 3D center down to model base.
        float offsetX = def.pos() != null ? def.pos().x : 0f;
        float offsetY = def.pos() != null ? def.pos().y : 0f;
        float offsetZ = def.pos() != null ? def.pos().z : 0f;
        float localHalfHeight = effectiveScale > 0 ? (itemHalfHeight / effectiveScale) : itemHalfHeight;
        poseStack.translate(offsetX, offsetY - localHalfHeight, offsetZ);

        if (!disableCustomModels && tryRenderSpecialModel(def, stack, poseStack, buffer, 15728880, OverlayTexture.NO_OVERLAY)) {
            poseStack.popPose();
            poseStack.popPose();
        } else {
            BakedModel model;
            BlockState previewSimulatedState = (!disableCustomModels && def.simulateBlockState()) ? SimulatedBlockHelper.resolveInitialBlockState(stack, def) : null;
            if (!disableCustomModels && def.modelRotten() != null && TFCCompat.INSTANCE.isRotten(stack)) {
                model = itemRenderer.getItemModelShaper().getModelManager().getModel(def.modelRotten());
                if (model == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
                    model = resolvePlacedFallbackModel(itemRenderer, stack, previewSimulatedState, null, disableCustomModels);
                }
            } else if (!disableCustomModels && def.model() != null && DefaultPlaceMatDefinitions.isNotVirtualModel(def.model())) {
                model = itemRenderer.getItemModelShaper().getModelManager().getModel(def.model());
                if (model == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
                    model = resolvePlacedFallbackModel(itemRenderer, stack, previewSimulatedState, null, disableCustomModels);
                }
            } else {
                model = resolvePlacedFallbackModel(itemRenderer, stack, previewSimulatedState, null, disableCustomModels);
            }
            if (!disableCustomModels) {
                model = getTransformedModel(model, def, stack);
            }

            var fixedTransform = model.getTransforms().getTransform(ItemDisplayContext.FIXED);

            if (!disableLayFlat && def.flat()) {
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                // Counteract model specific fixed translations.
                poseStack.translate(-fixedTransform.translation.x() / 16.0, -fixedTransform.translation.y() / 16.0, -fixedTransform.translation.z() / 16.0);
                // Move so it sits on the surface.
                poseStack.translate(0, 0, -0.0625 * fixedTransform.scale.z());
            } else {
                poseStack.translate(-fixedTransform.translation.x() / 16.0, -fixedTransform.translation.y() / 16.0, -fixedTransform.translation.z() / 16.0);
                if (model.isGui3d()) {
                    poseStack.translate(0, 0.5 * fixedTransform.scale.y(), 0);
                }
            }

            itemRenderer.render(stack, ItemDisplayContext.FIXED, false, poseStack, buffer, 15728880, OverlayTexture.NO_OVERLAY, model);
            poseStack.popPose();
            poseStack.popPose();
        }

        // Render bounding box.
        float y = (float) yMin + height + elevation;
        AABB box = new AABB(pos.x, y, pos.y, (double) pos.x + size.x * multiplier, (double) y + def.getItemHeight() * multiplier, (double) pos.y + size.y * multiplier);
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lines());
        float r = valid ? 0 : 1;
        float g = valid ? 1 : 0;
        float b = 0;
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, box, r, g, b, 1.0f);

        // Render snap box locked to the bottom.
        AABB snapBox = new AABB(pos.x, yMin, pos.y, (double) pos.x + size.x * multiplier, yMin + 0.01, (double) pos.y + size.y * multiplier);
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, snapBox, r, g, b, 0.5f);

        if (buffer instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch();
        }

        // Render HUD rotation guide centered at collision center.
        poseStack.pushPose();
        poseStack.translate(collisionCenterX, collisionCenterY, collisionCenterZ);
        renderHudArrows(poseStack, buffer, itemRenderer, size, multiplier, def.getItemHeight());
        renderHudCompass(poseStack, buffer, itemRenderer, size, multiplier, def.getItemHeight(), pitch + pitchOffset + extraPitch, roll + rollOffset + extraRoll, rotation + yawOffset + extraYaw);
        poseStack.popPose();

        if (buffer instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch();
        }

        poseStack.popPose();
    }

    private static boolean tryRenderSpecialModel(DefinitionManager.PlaceMatDefinition def, ItemStack stack, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!ModCompat.TFC_LOADED || def.model() == null) {
            return false;
        }
        if (DefaultPlaceMatDefinitions.TFC_INGOT_MODEL.equals(def.model())) {
            return TFCClientCompat.renderIngotModel(stack, false, poseStack, buffer, packedLight, packedOverlay);
        }
        if (DefaultPlaceMatDefinitions.TFC_DOUBLE_INGOT_MODEL.equals(def.model())) {
            return TFCClientCompat.renderIngotModel(stack, true, poseStack, buffer, packedLight, packedOverlay);
        }
        return false;
    }

    private BakedModel resolvePlacedFallbackModel(ItemStack stack, @Nullable BlockState simulatedState, @Nullable PlaceMatBlockEntity be, boolean disableCustomModels) {
        return resolvePlacedFallbackModel(itemRenderer, stack, simulatedState, be, disableCustomModels);
    }

    private static BakedModel resolvePlacedFallbackModel(ItemRenderer itemRenderer, ItemStack stack, @Nullable BlockState simulatedState, @Nullable PlaceMatBlockEntity be, boolean disableCustomModels) {
        if (!disableCustomModels && simulatedState != null) {
            BakedModel blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(simulatedState);
            if (blockModel != itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
                return wrapSimulatedBlockModel(blockModel, simulatedState);
            }
        }
        return itemRenderer.getModel(stack, be != null ? be.getLevel() : null, null, be != null ? (int) be.getBlockPos().asLong() : 0);
    }

    /**
     * Wrapper to allow simulated block models that use a multipart system to receive the simulated state properly instead of null.
     */
    private static BakedModel wrapSimulatedBlockModel(BakedModel model, BlockState simulatedState) {
        return new BakedModelWrapper<>(model) {
            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
                return super.getQuads(state != null ? state : simulatedState, side, rand);
            }

            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType) {
                return this.originalModel.getQuads(state != null ? state : simulatedState, side, rand, extraData, renderType);
            }

            @Override
            public @NotNull BakedModel applyTransform(@NotNull ItemDisplayContext cameraTransformType, @NotNull PoseStack poseStack, boolean applyLeftHandTransform) {
                super.applyTransform(cameraTransformType, poseStack, applyLeftHandTransform);
                return this;
            }

            @Override
            public @NotNull List<BakedModel> getRenderPasses(@NotNull ItemStack itemStack, boolean fabulous) {
                List<BakedModel> originalPasses = this.originalModel.getRenderPasses(itemStack, fabulous);
                if (originalPasses.isEmpty()) {
                    return Collections.emptyList();
                }
                if (originalPasses.size() == 1 && originalPasses.get(0) == this.originalModel) {
                    return Collections.singletonList(this);
                }
                List<BakedModel> wrappedPasses = new ArrayList<>(originalPasses.size());
                for (BakedModel pass : originalPasses) {
                    wrappedPasses.add(pass == this.originalModel ? this : wrapSimulatedBlockModel(pass, simulatedState));
                }
                return wrappedPasses;
            }
        };
    }

    public static TextureAtlasSprite getBlockAtlasSprite(ResourceLocation textureLocation) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(textureLocation);
    }

    /**
     * Renders the placeable items transformation arrows guide display.
     */
    public static void renderHudArrows(PoseStack poseStack, MultiBufferSource buffer, ItemRenderer itemRenderer, Vec2 size, float multiplier, float itemHeight) {
        if (!PlaceMatConfig.CLIENT.renderTransformationArrows.get()) {
            return;
        }

        BakedModel hudArrowsModel = itemRenderer.getItemModelShaper().getModelManager().getModel(ClientProxy.HUD_ARROWS_MODEL);
        if (hudArrowsModel == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
            return;
        }

        poseStack.pushPose();

        float previewSize = Math.max(size.x * multiplier, Math.max(size.y * multiplier, itemHeight * multiplier));
        float hudScale = previewSize * 2f;
        poseStack.scale(hudScale, hudScale, hudScale);
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        List<BakedQuad> quads = new ArrayList<>();
        RandomSource rand = RandomSource.create(42L);
        for (Direction side : Direction.values()) {
            quads.addAll(hudArrowsModel.getQuads(null, side, rand, ModelData.EMPTY, null));
        }
        quads.addAll(hudArrowsModel.getQuads(null, null, rand, ModelData.EMPTY, null));

        VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.HUD_TRANSLUCENT);
        itemRenderer.renderQuadList(poseStack, consumer, quads, ItemStack.EMPTY, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    /**
     * Renders the placeable items transformation compass guide display that rotates with the item.
     */
    public static void renderHudCompass(PoseStack poseStack, MultiBufferSource buffer, ItemRenderer itemRenderer, Vec2 size, float multiplier, float itemHeight, float pitch, float roll, float yaw) {
        if (!PlaceMatConfig.CLIENT.renderTransformationCompass.get()) {
            return;
        }

        BakedModel hudCompassModel = itemRenderer.getItemModelShaper().getModelManager().getModel(ClientProxy.HUD_COMPASS_MODEL);
        if (hudCompassModel == itemRenderer.getItemModelShaper().getModelManager().getMissingModel()) {
            return;
        }

        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
        poseStack.mulPose(Axis.ZP.rotationDegrees(roll));
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));

        float previewSize = Math.max(size.x * multiplier, Math.max(size.y * multiplier, itemHeight * multiplier));
        float hudScale = previewSize * 2f;
        poseStack.scale(hudScale, hudScale, hudScale);
        poseStack.translate(-0.5f, -0.5f, -0.5f);

        List<BakedQuad> quads = new ArrayList<>();
        RandomSource rand = RandomSource.create(42L);
        for (Direction side : Direction.values()) {
            quads.addAll(hudCompassModel.getQuads(null, side, rand, ModelData.EMPTY, null));
        }
        quads.addAll(hudCompassModel.getQuads(null, null, rand, ModelData.EMPTY, null));

        VertexConsumer consumer = buffer.getBuffer(PlaceMatRenderTypes.HUD_TRANSLUCENT);
        itemRenderer.renderQuadList(poseStack, consumer, quads, ItemStack.EMPTY, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public static void renderOverlay(PoseStack poseStack, MultiBufferSource buffer, AABB box, float borderR, float borderG, float borderB, float borderA, int packedLight, TextureAtlasSprite sprite) {
        renderOverlay(poseStack, buffer, box, borderR, borderG, borderB, borderA, 1.0f, 1.0f, 1.0f, 1.0f, packedLight, sprite);
    }

    public static void renderOverlay(PoseStack poseStack, MultiBufferSource buffer, AABB box, float borderR, float borderG, float borderB, float borderA, float faceR, float faceG, float faceB, float faceA, int packedLight, TextureAtlasSprite sprite) {
        if (borderA > 0.0f) {
            VertexConsumer lineConsumer = buffer.getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox(poseStack, lineConsumer, box, borderR, borderG, borderB, borderA);
        }

        if (sprite != null && faceA > 0.0f) {
            VertexConsumer faceConsumer = buffer.getBuffer(RenderType.translucent());
            renderFaces(poseStack, faceConsumer, box, sprite, faceR, faceG, faceB, faceA, packedLight);
        }
    }

    public static void renderOverlay(PoseStack poseStack, MultiBufferSource buffer, AABB box, float borderR, float borderG, float borderB, float borderA, int packedLight, ResourceLocation textureLocation) {
        TextureAtlasSprite sprite = textureLocation != null ? getBlockAtlasSprite(textureLocation) : null;
        renderOverlay(poseStack, buffer, box, borderR, borderG, borderB, borderA, packedLight, sprite);
    }

    public static void renderOverlay(PoseStack poseStack, MultiBufferSource buffer, VoxelShape shape, float borderR, float borderG, float borderB, float borderA, int packedLight, TextureAtlasSprite sprite) {
        for (AABB box : shape.toAabbs()) {
            renderOverlay(poseStack, buffer, box, borderR, borderG, borderB, borderA, packedLight, sprite);
        }
    }

    public static void renderOverlay(PoseStack poseStack, MultiBufferSource buffer, VoxelShape shape, float borderR, float borderG, float borderB, float borderA, int packedLight, ResourceLocation textureLocation) {
        for (AABB box : shape.toAabbs()) {
            renderOverlay(poseStack, buffer, box, borderR, borderG, borderB, borderA, packedLight, textureLocation);
        }
    }

    public static void renderFaces(PoseStack poseStack, VertexConsumer consumer, AABB box, TextureAtlasSprite sprite, float r, float g, float b, float a, int packedLight) {
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Down
        consumer.vertex(pose, minX, minY, minZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV(minZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, -1, 0).endVertex();
        consumer.vertex(pose, maxX, minY, minZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV(minZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, -1, 0).endVertex();
        consumer.vertex(pose, maxX, minY, maxZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV(maxZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, -1, 0).endVertex();
        consumer.vertex(pose, minX, minY, maxZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV(maxZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, -1, 0).endVertex();

        // Up
        consumer.vertex(pose, minX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV(maxZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(pose, maxX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV(maxZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(pose, maxX, maxY, minZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV(minZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();
        consumer.vertex(pose, minX, maxY, minZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV(minZ * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 1, 0).endVertex();

        // North
        consumer.vertex(pose, minX, maxY, minZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, -1).endVertex();
        consumer.vertex(pose, maxX, maxY, minZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, -1).endVertex();
        consumer.vertex(pose, maxX, minY, minZ).color(r, g, b, a).uv(sprite.getU(maxX * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, -1).endVertex();
        consumer.vertex(pose, minX, minY, minZ).color(r, g, b, a).uv(sprite.getU(minX * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, -1).endVertex();

        // South
        consumer.vertex(pose, maxX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - maxX) * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, 1).endVertex();
        consumer.vertex(pose, minX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - minX) * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, 1).endVertex();
        consumer.vertex(pose, minX, minY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - minX) * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, 1).endVertex();
        consumer.vertex(pose, maxX, minY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - maxX) * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 0, 0, 1).endVertex();

        // West
        consumer.vertex(pose, minX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - maxZ) * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, -1, 0, 0).endVertex();
        consumer.vertex(pose, minX, maxY, minZ).color(r, g, b, a).uv(sprite.getU((1.0 - minZ) * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, -1, 0, 0).endVertex();
        consumer.vertex(pose, minX, minY, minZ).color(r, g, b, a).uv(sprite.getU((1.0 - minZ) * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, -1, 0, 0).endVertex();
        consumer.vertex(pose, minX, minY, maxZ).color(r, g, b, a).uv(sprite.getU((1.0 - maxZ) * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, -1, 0, 0).endVertex();

        // East
        consumer.vertex(pose, maxX, maxY, minZ).color(r, g, b, a).uv(sprite.getU(minZ * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 1, 0, 0).endVertex();
        consumer.vertex(pose, maxX, maxY, maxZ).color(r, g, b, a).uv(sprite.getU(maxZ * 16.0), sprite.getV((1.0 - maxY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 1, 0, 0).endVertex();
        consumer.vertex(pose, maxX, minY, maxZ).color(r, g, b, a).uv(sprite.getU(maxZ * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 1, 0, 0).endVertex();
        consumer.vertex(pose, maxX, minY, minZ).color(r, g, b, a).uv(sprite.getU(minZ * 16.0), sprite.getV((1.0 - minY) * 16.0)).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(packedLight).normal(normal, 1, 0, 0).endVertex();
    }

    public static FluidStack getContainedFluid(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return FluidStack.EMPTY;

        ItemStack single = stack.getCount() == 1 ? stack : stack.copyWithCount(1);

        // TFC compat.
        try {
            FluidStack tfcFluid = TFCCompat.INSTANCE.getContainedFluid(single);
            if (!tfcFluid.isEmpty()) {
                return tfcFluid;
            }
        } catch (Exception ignored) {}

        // FluidUtil.getFluidContained
        try {
            Optional<FluidStack> contained = FluidUtil.getFluidContained(single);
            if (contained.isPresent() && !contained.get().isEmpty()) {
                return contained.get();
            }
        } catch (Exception ignored) {}

        // FLUID_HANDLER_ITEM capability.
        try {
            LazyOptional<IFluidHandlerItem> cap = single.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM);
            if (cap.isPresent()) {
                FluidStack inTank = cap.map(h -> {
                    for (int i = 0; i < h.getTanks(); i++) {
                        FluidStack f = h.getFluidInTank(i);
                        if (!f.isEmpty()) return f;
                    }
                    return FluidStack.EMPTY;
                }).orElse(FluidStack.EMPTY);
                if (!inTank.isEmpty()) return inTank;
            }
        } catch (Exception ignored) {}

        // FLUID_HANDLER capability.
        try {
            var cap = single.getCapability(ForgeCapabilities.FLUID_HANDLER);
            if (cap.isPresent()) {
                FluidStack inTank = cap.map(h -> {
                    for (int i = 0; i < h.getTanks(); i++) {
                        FluidStack f = h.getFluidInTank(i);
                        if (!f.isEmpty()) return f;
                    }
                    return FluidStack.EMPTY;
                }).orElse(FluidStack.EMPTY);
                if (!inTank.isEmpty()) return inTank;
            }
        } catch (Exception ignored) {}

        // BucketItem.
        if (stack.getItem() instanceof BucketItem bucket && bucket.getFluid() != Fluids.EMPTY) {
            return new FluidStack(bucket.getFluid(), 1000);
        }

        // MilkBucketItem.
        if (stack.getItem() instanceof MilkBucketItem || stack.getItem() == Items.MILK_BUCKET) {
            try {
                return new FluidStack(ForgeMod.MILK.get(), 1000);
            } catch (Exception ignored) {}
        }

        return FluidStack.EMPTY;
    }

    private static final int POTION_TINT_INDEX = 1;

    private static int getPotionTintColor(ItemStack stack) {
        int color = Minecraft.getInstance().getItemColors().getColor(stack, 0);
        if (color == -1) {
            color = PotionUtils.getColor(stack);
        }
        if ((color & 0xFF000000) == 0) {
            color |= 0xFF000000;
        }
        return color;
    }

    public static BakedModel getTransformedModel(BakedModel model, DefinitionManager.PlaceMatDefinition def, ItemStack stack) {
        boolean hasTint = def.tintColors() != null && !def.tintColors().isEmpty();
        boolean hasFluid = def.fluidTextureIndex() != null;
        boolean ignoreTints = def.ignoreItemTints();
        boolean hasPotionTint = !ignoreTints && stack.getItem() instanceof PotionItem
                && (def.tintColors() == null || !def.tintColors().containsKey(POTION_TINT_INDEX));
        if (!hasTint && !hasFluid && !ignoreTints && !hasPotionTint) {
            return model;
        }

        FluidStack fluidStack = hasFluid ? getContainedFluid(stack) : FluidStack.EMPTY;
        TextureAtlasSprite fluidSprite = null;
        int fluidTintColor = -1;
        if (!fluidStack.isEmpty()) {
            Fluid fluid = fluidStack.getFluid();
            IClientFluidTypeExtensions clientExt = IClientFluidTypeExtensions.of(fluid);
            ResourceLocation still = clientExt.getStillTexture(fluidStack);
            if (still == null) {
                still = clientExt.getStillTexture();
            }
            if (still != null) {
                fluidSprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(still);
                fluidTintColor = clientExt.getTintColor(fluidStack);
                if (fluidTintColor == -1 || (fluidTintColor & 0xFF000000) == 0) {
                    int defTint = clientExt.getTintColor();
                    if (defTint != -1) {
                        fluidTintColor = defTint;
                    }
                }
                if (fluidTintColor != -1 && (fluidTintColor & 0xFF000000) == 0) {
                    fluidTintColor |= 0xFF000000;
                }
            }
        }

        final TextureAtlasSprite finalFluidSprite = fluidSprite;
        final int finalFluidTintColor = fluidTintColor;
        final String fluidTextureIndex = def.fluidTextureIndex();
        Map<Integer, Integer> resolvedTintColors = def.tintColors();
        if (hasPotionTint) {
            Map<Integer, Integer> mergedTintColors = resolvedTintColors != null ? new HashMap<>(resolvedTintColors) : new HashMap<>();
            mergedTintColors.put(POTION_TINT_INDEX, getPotionTintColor(stack));
            resolvedTintColors = mergedTintColors;
        }
        final Map<Integer, Integer> tintColors = resolvedTintColors;
        final boolean isFluidContainerEmpty = hasFluid && fluidStack.isEmpty();

        // Bake transformed quads per direction once.
        RandomSource bakeRand = RandomSource.create(42L);
        final Map<Direction, List<BakedQuad>> bakedSideQuads = new EnumMap<>(Direction.class);
        for (Direction side : Direction.values()) {
            bakeRand.setSeed(42L);
            List<BakedQuad> original = model.getQuads(null, side, bakeRand, ModelData.EMPTY, null);
            List<BakedQuad> result = new ArrayList<>(original.size());

            for (BakedQuad quad : original) {
                BakedQuad transformed = transformQuad(quad, fluidTextureIndex, finalFluidSprite, finalFluidTintColor, tintColors, isFluidContainerEmpty, ignoreTints);
                if (transformed != null) {
                    result.add(transformed);
                }
            }
            bakedSideQuads.put(side, Collections.unmodifiableList(result));
        }

        bakeRand.setSeed(42L);
        List<BakedQuad> originalGeneral = model.getQuads(null, null, bakeRand, ModelData.EMPTY, null);
        List<BakedQuad> generalResult = new ArrayList<>(originalGeneral.size());

        for (BakedQuad quad : originalGeneral) {
            BakedQuad transformed = transformQuad(quad, fluidTextureIndex, finalFluidSprite, finalFluidTintColor, tintColors, isFluidContainerEmpty, ignoreTints);
            if (transformed != null) {
                generalResult.add(transformed);
            }
        }
        final List<BakedQuad> bakedGeneralQuads = Collections.unmodifiableList(generalResult);

        return new BakedModelWrapper<>(model) {
            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand) {
                return side != null ? bakedSideQuads.get(side) : bakedGeneralQuads;
            }

            @Override
            public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, @NotNull RandomSource rand, @NotNull ModelData extraData, @Nullable RenderType renderType) {
                return side != null ? bakedSideQuads.get(side) : bakedGeneralQuads;
            }

            @Override
            public @NotNull BakedModel applyTransform(@NotNull ItemDisplayContext cameraTransformType, @NotNull PoseStack poseStack, boolean applyLeftHandTransform) {
                super.applyTransform(cameraTransformType, poseStack, applyLeftHandTransform);
                return this;
            }

            @Override
            public @NotNull List<BakedModel> getRenderPasses(@NotNull ItemStack itemStack, boolean fabulous) {
                List<BakedModel> originalPasses = this.originalModel.getRenderPasses(itemStack, fabulous);
                if (originalPasses.isEmpty()) {
                    return Collections.emptyList();
                }
                if (originalPasses.size() == 1 && originalPasses.get(0) == this.originalModel) {
                    return Collections.singletonList(this);
                }
                List<BakedModel> wrappedPasses = new ArrayList<>(originalPasses.size());
                for (BakedModel pass : originalPasses) {
                    wrappedPasses.add(pass == this.originalModel ? this : getTransformedModel(pass, def, stack));
                }
                return wrappedPasses;
            }
        };
    }

    private static boolean matchesFluidIndex(BakedQuad quad, @Nullable String fluidTextureIndex) {
        if (fluidTextureIndex == null) return false;
        String cleanIndex = fluidTextureIndex.startsWith("#") ? fluidTextureIndex.substring(1) : fluidTextureIndex;
        try {
            int idx = Integer.parseInt(cleanIndex);
            if (quad.getTintIndex() == idx) {
                return true;
            }
        } catch (NumberFormatException ignored) {}
        String spriteName = quad.getSprite().contents().name().toString();
        return spriteName.equals(fluidTextureIndex) || spriteName.contains(fluidTextureIndex)
                || spriteName.equals(cleanIndex) || spriteName.contains(cleanIndex)
                || spriteName.endsWith("/" + cleanIndex) || spriteName.endsWith(":" + cleanIndex);
    }

    private static @Nullable BakedQuad transformQuad(
            BakedQuad quad,
            @Nullable String fluidTextureIndex,
            @Nullable TextureAtlasSprite fluidSprite,
            int fluidTintColor,
            @Nullable Map<Integer, Integer> tintColors,
            boolean isFluidContainerEmpty,
            boolean ignoreItemTints) {

        boolean isFluidMatch = matchesFluidIndex(quad, fluidTextureIndex);

        if (isFluidMatch) {
            if (fluidSprite != null) {
                return remapSprite(quad, fluidSprite, fluidTintColor);
            } else if (isFluidContainerEmpty) {
                // If the item has a fluidTexture definition but currently contains no fluid ignore the fluid quad.
                return null;
            }
        }

        if (tintColors != null && tintColors.containsKey(quad.getTintIndex())) {
            int color = tintColors.get(quad.getTintIndex());
            return applyQuadColor(quad, color);
        }

        if (ignoreItemTints && quad.isTinted()) {
            return stripQuadTint(quad);
        }

        return quad;
    }

    private static BakedQuad stripQuadTint(BakedQuad quad) {
        return new BakedQuad(quad.getVertices(), -1, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static BakedQuad remapSprite(BakedQuad quad, TextureAtlasSprite newSprite, int tintColor) {
        TextureAtlasSprite oldSprite = quad.getSprite();
        int[] v = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        int stride = IQuadTransformer.STRIDE;

        float origU0 = oldSprite.getU0();
        float origV0 = oldSprite.getV0();
        float origW = oldSprite.getU1() - origU0;
        float origH = oldSprite.getV1() - origV0;

        float newU0 = newSprite.getU0();
        float newV0 = newSprite.getV0();
        float newW = newSprite.getU1() - newU0;
        float newH = newSprite.getV1() - newV0;

        for (int i = 0; i < 4; i++) {
            int offset = i * stride + IQuadTransformer.UV0;
            float u = Float.intBitsToFloat(v[offset]);
            float vCoord = Float.intBitsToFloat(v[offset + 1]);

            float normU = origW > 0 ? (u - origU0) / origW : 0;
            float normV = origH > 0 ? (vCoord - origV0) / origH : 0;

            float targetU = newU0 + normU * newW;
            float targetV = newV0 + normV * newH;

            v[offset] = Float.floatToRawIntBits(targetU);
            v[offset + 1] = Float.floatToRawIntBits(targetV);

            if (tintColor != -1) {
                int abgr = QuadTransformers.toABGR(tintColor);
                v[i * stride + IQuadTransformer.COLOR] = abgr;
            }
        }

        return new BakedQuad(v, -1, quad.getDirection(), newSprite, quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static BakedQuad applyQuadColor(BakedQuad quad, int argbColor) {
        int[] v = Arrays.copyOf(quad.getVertices(), quad.getVertices().length);
        int stride = IQuadTransformer.STRIDE;
        int abgr = QuadTransformers.toABGR(argbColor);
        for (int i = 0; i < 4; i++) {
            v[i * stride + IQuadTransformer.COLOR] = abgr;
        }
        return new BakedQuad(v, -1, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }
}
