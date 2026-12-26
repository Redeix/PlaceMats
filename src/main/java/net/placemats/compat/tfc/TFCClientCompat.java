package net.placemats.compat.tfc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.dries007.tfc.client.model.DoubleIngotPileBlockModel;
import net.dries007.tfc.client.model.IngotPileBlockModel;
import net.dries007.tfc.common.blockentities.IngotPileBlockEntity;
import net.dries007.tfc.common.blocks.TFCBlocks;
import net.dries007.tfc.common.blocks.devices.DoubleIngotPileBlock;
import net.dries007.tfc.common.blocks.devices.IngotPileBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.pipeline.QuadBakingVertexConsumer;

import java.util.ArrayList;
import java.util.List;

/**
 * Client TFC rendering helpers.
 */
@OnlyIn(Dist.CLIENT)
public final class TFCClientCompat {

    private static final float INGOT_CENTER_X = 0.12524f;
    private static final float DOUBLE_INGOT_CENTER_X = 0.17212f;
    private static final float INGOT_BOTTOM_Y = 0.015625f;
    private static final float INGOT_CENTER_Z = 0.24243f;

    private TFCClientCompat() {
    }

    /**
     * Renders a single TFC ingot or double ingot using TFC's pile block models if the item is valid.
     *
     * @param stack         Placed item stack.
     * @param isDouble      Whether to render as a double ingot.
     * @param poseStack     Current pose stack (positioned at bottom-center of item box).
     * @param buffer        Render buffer source.
     * @param packedLight   Packed light.
     * @param packedOverlay Packed overlay.
     * @return True if the item was valid and rendered, false to fall back to standard item rendering.
     */
    public static boolean renderIngotModel(ItemStack stack, boolean isDouble, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (isDouble ? !TFCCompat.INSTANCE.isDoubleIngot(stack) : !TFCCompat.INSTANCE.isIngot(stack)) {
            return false;
        }

        BlockState pileState = isDouble
                ? TFCBlocks.DOUBLE_INGOT_PILE.get().defaultBlockState().setValue(DoubleIngotPileBlock.DOUBLE_COUNT, 1)
                : TFCBlocks.INGOT_PILE.get().defaultBlockState().setValue(IngotPileBlock.COUNT, 1);

        IngotPileBlockEntity fakeEntity = new IngotPileBlockEntity(BlockPos.ZERO, pileState);
        fakeEntity.addIngot(stack.copyWithCount(1));

        List<BakedQuad> quads = new ArrayList<>();
        QuadBakingVertexConsumer quadBaker = new QuadBakingVertexConsumer(quads::add);
        PoseStack localPose = new PoseStack();

        if (isDouble) {
            DoubleIngotPileBlockModel.INSTANCE.render(fakeEntity, localPose, quadBaker, packedLight, packedOverlay);
        } else {
            IngotPileBlockModel.INSTANCE.render(fakeEntity, localPose, quadBaker, packedLight, packedOverlay);
        }

        poseStack.pushPose();
        try {
            float centerX = isDouble ? DOUBLE_INGOT_CENTER_X : INGOT_CENTER_X;
            poseStack.translate(-centerX, -INGOT_BOTTOM_Y, -INGOT_CENTER_Z);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS));
            PoseStack.Pose pose = poseStack.last();
            float[] brightness = new float[]{1.0f, 1.0f, 1.0f, 1.0f};
            int[] lightmap = new int[]{packedLight, packedLight, packedLight, packedLight};

            for (BakedQuad quad : quads) {
                consumer.putBulkData(pose, quad, brightness, 1.0f, 1.0f, 1.0f, lightmap, packedOverlay, true);
            }
        } finally {
            poseStack.popPose();
        }
        return true;
    }
}
