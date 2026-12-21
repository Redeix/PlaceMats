package net.placemats.network.packet;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import net.placemats.common.block.PlaceMatBlock;
import net.placemats.common.block.PlacementRange;
import net.placemats.common.blockentity.PlaceMatBlockEntity;

public class PlaceMatPacket {
    private final BlockPos pos;
    private final Vec2 placementPos;
    private final Vec3 hitLocation;
    private final float rotation;
    private final float pitch;
    private final float roll;
    private final float height;
    private final int count;

    public PlaceMatPacket(BlockPos pos, Vec2 placementPos, Vec3 hitLocation, float rotation, float pitch, float roll, float height, int count) {
        this.pos = pos;
        this.placementPos = placementPos;
        this.hitLocation = hitLocation;
        this.rotation = rotation;
        this.pitch = pitch;
        this.roll = roll;
        this.height = height;
        this.count = count;
    }

    public static void encode(PlaceMatPacket message, FriendlyByteBuf buffer) {
        buffer.writeBlockPos(message.pos);
        buffer.writeFloat(message.placementPos.x);
        buffer.writeFloat(message.placementPos.y);
        buffer.writeDouble(message.hitLocation.x);
        buffer.writeDouble(message.hitLocation.y);
        buffer.writeDouble(message.hitLocation.z);
        buffer.writeFloat(message.rotation);
        buffer.writeFloat(message.pitch);
        buffer.writeFloat(message.roll);
        buffer.writeFloat(message.height);
        buffer.writeVarInt(message.count);
    }

    public static PlaceMatPacket decode(FriendlyByteBuf buffer) {
        return new PlaceMatPacket(
                buffer.readBlockPos(),
                new Vec2(buffer.readFloat(), buffer.readFloat()),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()),
                buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat(),
                buffer.readVarInt());
    }

    public static void handle(PlaceMatPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                if (context.getSender().level().getBlockEntity(message.pos) instanceof PlaceMatBlockEntity pmbe) {
                    final PlacementRange[] targetedRange = { null };
                    if (pmbe.getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
                        targetedRange[0] = pmb.getTargetedPlacementRange(pmbe.getBlockState(), message.hitLocation);
                    }

                    if (targetedRange[0] != null) {
                        // Project ray onto the box's bottom plane.
                        var player = context.getSender();
                        Vec3 eyePos = player.getEyePosition(1.0f);
                        Vec3 lookVec = player.getViewVector(1.0f);
                        double planeY = message.pos.getY() + targetedRange[0].box().minY;

                        if (Math.abs(lookVec.y) > 1e-6) {
                            double t = (planeY - eyePos.y) / lookVec.y;
                            if (t > 0) {
                                eyePos.add(lookVec.scale(t));
                            }
                        }

                        Vec2 serverPlacementPos = message.placementPos;
                        var def = pmbe.getEffectiveDefinition(player.getMainHandItem(), targetedRange[0]);
                        float multiplier = pmbe.getScaleMultiplier(targetedRange[0]);

                        float minX = (float) targetedRange[0].box().minX;
                        float maxX = (float) targetedRange[0].box().maxX - def.size().x * multiplier;
                        float minZ = (float) targetedRange[0].box().minZ;
                        float maxZ = (float) targetedRange[0].box().maxZ - def.size().y * multiplier;

                        float clampedX = Math.max(minX, Math.min(maxX, serverPlacementPos.x));
                        float clampedZ = Math.max(minZ, Math.min(maxZ, serverPlacementPos.y));
                        serverPlacementPos = new Vec2(clampedX, clampedZ);

                        if (pmbe.canPlace(player.getMainHandItem(), serverPlacementPos, message.height, targetedRange[0]) && !player.isSpectator()) {
                            ItemStack held = player.getMainHandItem();
                            int toPlaceCount = Math.min(message.count, held.getCount());
                            PlaceMatBlock pmbBlock = (PlaceMatBlock) pmbe.getBlockState().getBlock();
                            int maxStack = Math.min(held.getMaxStackSize(), Math.min(pmbBlock.getMaxStackSize(), Math.min(targetedRange[0].maxStackSize(), def.maxStackSize())));
                            toPlaceCount = Math.min(toPlaceCount, maxStack);

                            if (toPlaceCount > 0) {
                                ItemStack toPlace = held.copy();
                                toPlace.setCount(toPlaceCount);
                                pmbe.placeItem(toPlace, serverPlacementPos, message.rotation, message.pitch, message.roll, message.height, targetedRange[0]);
                                if (!player.isCreative()) {
                                    held.shrink(toPlaceCount);
                                }
                            }
                        }
                    }
                }
            }
        });
        context.setPacketHandled(true);
    }
}
