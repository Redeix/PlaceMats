package net.placemats.common.blockentity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.network.Connection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.placemats.common.block.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import lombok.Getter;
import lombok.Setter;

import net.placemats.common.data.PlaceMatTags;
import net.placemats.common.data.resource.DefinitionManager;
import net.placemats.common.simulation.SimulatedBlockHelper;
import net.placemats.common.simulation.SimulatedBlockRegistry;
import net.placemats.compat.firmalife.FirmaLifeCompat;
import net.placemats.compat.tfc.TFCCompat;

/**
 * Place mat base block entity class.
 * Handles logic for stacking, positioning, rotation, and preservation of items on the placemat surface.
 * Place mats support various logistics, including insertItem, extractItem, events, and recipes.
 * <p>
 * I should probably divide this class out more in the future...
 */
@SuppressWarnings("unused")
@Getter
public class PlaceMatBlockEntity extends BlockEntity implements IDynamicTexturedBlockEntity {

    private final List<PlacedItem> placedItems = new ArrayList<>();
    private final Map<String, ResourceLocation> dynamicTextures = new HashMap<>();
    private final Map<String, Integer> dynamicColors = new HashMap<>();
    private final Map<String, Integer> dynamicEmissives = new HashMap<>();
    private final Map<String, BlockState> dynamicMaterials = new HashMap<>();
    @Nullable
    private BlockState dynamicMaterial;
    @Setter
    private float currentRotation = 0;
    @Setter
    private float currentPitch = 0;
    @Setter
    private float currentRoll = 0;
    @Setter
    private float currentHeight = 0;
    private long lastPlacementTick = -1;
    private long lastInteractionTick = -1;
    public long lastTickNanos = 0L;
    public long lastRenderNanos = 0L;
    @Setter
    private long lastCalendarTick = -1L;
    private boolean climateValid = false;
    @Setter
    @Getter
    @Nullable
    private UUID lockedBy = null;
    @Nullable
    private VoxelShape cachedDynamicShape = null;
    @Nullable
    private BlockState cachedShapeState = null;

    @Nullable
    private transient Map<Object, List<Object>> cachedStaticItemQuads = null;
    @Nullable
    private transient List<BakedQuad> cachedDynamicQuads = null;
    @Nullable
    private transient List<PlacedItem> cachedDynamicRenderItems = null;

    public void invalidateItemRenderBatch() {
        this.cachedStaticItemQuads = null;
        this.cachedDynamicRenderItems = null;
    }

    @Nullable
    public Map<Object, List<Object>> getCachedStaticItemQuads() {
        return this.cachedStaticItemQuads;
    }

    @Nullable
    public List<PlacedItem> getCachedDynamicRenderItems() {
        return this.cachedDynamicRenderItems;
    }

    public void setCachedItemRenderBatch(@Nullable Map<Object, List<Object>> staticQuads, @Nullable List<PlacedItem> dynamicItems) {
        this.cachedStaticItemQuads = staticQuads;
        this.cachedDynamicRenderItems = dynamicItems;
    }

    @Override
    @Nullable
    public List<BakedQuad> getCachedDynamicQuads() {
        return this.cachedDynamicQuads;
    }

    @Override
    public void setCachedDynamicQuads(@Nullable List<BakedQuad> quads) {
        this.cachedDynamicQuads = quads;
    }

    /**
     * Invalidates the cached dynamic shape of the place mat block entity.
     */
    public void invalidateDynamicShape() {
        this.cachedDynamicShape = null;
        this.cachedShapeState = null;
    }

    /**
     * Accesses the cached dynamic shape of the place mat block entity.
     * @param state The block state of the place mat.
     * @param baseShape The base shape of the place mat.
     * @param includeAllItems Whether to include all items in the shape computation.
     * @param rotateZones Whether to rotate the zones.
     * @return The cached dynamic shape of the place mat.
     */
    public VoxelShape getOrComputeDynamicShape(BlockState state, VoxelShape baseShape, boolean includeAllItems, boolean rotateZones) {
        if (this.cachedDynamicShape != null && this.cachedShapeState == state) {
            return this.cachedDynamicShape;
        }
        this.cachedShapeState = state;
        this.cachedDynamicShape = computeClusteredShape(state, baseShape, includeAllItems, rotateZones);
        return this.cachedDynamicShape;
    }

    /**
     * Computes the clustered shape of the place mat block entity using {@link #mergeBoxes(List, int, double)}.
     * @param state The block state of the place mat.
     * @param baseShape The base shape of the place mat.
     * @param includeAllItems Whether to include all items in the shape computation.
     * @param rotateZones Whether to rotate the zones.
     * @return The clustered shape of the place mat.
     */
    public VoxelShape computeClusteredShape(BlockState state, VoxelShape baseShape, boolean includeAllItems, boolean rotateZones) {
        if (placedItems.isEmpty()) {
            return baseShape;
        }

        Direction facing = state.hasProperty(PlaceMatCardinalBlock.FACING)
                ? state.getValue(PlaceMatCardinalBlock.FACING)
                : Direction.NORTH;

        List<AABB> boxes = new ArrayList<>(placedItems.size());
        for (PlacedItem item : placedItems) {
            if (!includeAllItems) {
                PlacementRange range = getRangeForItem(item);
                if (range == null || !range.dynamicItemShape()) {
                    continue;
                }
            }
            AABB box = item.getLogicalBox();
            if (rotateZones && facing != Direction.NORTH) {
                box = PlaceMatShapeHelper.rotateAABB(facing, box);
            }
            boxes.add(box);
        }

        if (boxes.isEmpty()) {
            return baseShape;
        }

        List<AABB> merged = mergeBoxes(boxes, 8, 0.015);

        VoxelShape combined = baseShape;
        for (AABB box : merged) {
            combined = Shapes.joinUnoptimized(combined, Shapes.create(box), BooleanOp.OR);
        }
        return combined.optimize();
    }

    /**
     * Merges a list of AABBs into a smaller number of AABBs, while minimizing the total volume of the merged boxes.
     * @param input The list of AABBs to merge.
     * @param maxBoxes The maximum number of AABBs to merge into.
     * @param maxAddedVolume The maximum volume that can be added to the total volume of the merged boxes.
     * @return The merged list of AABBs.
     */
    @SuppressWarnings("SameParameterValue")
    public static List<AABB> mergeBoxes(List<AABB> input, int maxBoxes, double maxAddedVolume) {
        List<AABB> clusters = new ArrayList<>(input);

        while (clusters.size() > 1) {
            int bestI = -1;
            int bestJ = -1;
            double bestWaste = Double.MAX_VALUE;
            AABB bestUnion = null;

            for (int i = 0; i < clusters.size(); i++) {
                AABB a = clusters.get(i);
                double volA = boxVolume(a);
                for (int j = i + 1; j < clusters.size(); j++) {
                    AABB b = clusters.get(j);
                    AABB union = a.minmax(b);
                    double waste = boxVolume(union) - Math.max(volA, boxVolume(b));
                    if (waste < bestWaste) {
                        bestWaste = waste;
                        bestI = i;
                        bestJ = j;
                        bestUnion = union;
                    }
                }
            }

            if (clusters.size() <= maxBoxes && bestWaste > maxAddedVolume) {
                break;
            }
            if (bestI == -1) {
                break;
            }

            clusters.set(bestI, bestUnion);
            clusters.remove(bestJ);
        }

        return clusters;
    }

    private static double boxVolume(AABB b) {
        return Math.max(0, b.maxX - b.minX) * Math.max(0, b.maxY - b.minY) * Math.max(0, b.maxZ - b.minZ);
    }

    public LockType getLockType() {
        return PlaceMatBlock.getLockType(getBlockState());
    }

    public boolean isLocked() {
        return PlaceMatBlock.isLocked(getBlockState());
    }

    public boolean preventsInteraction() {
        return PlaceMatBlock.preventsInteraction(getBlockState());
    }

    public boolean preventsDestruction() {
        return PlaceMatBlock.preventsDestruction(getBlockState());
    }

    public boolean preventsOutlines() {
        return PlaceMatBlock.preventsOutlines(getBlockState());
    }

    public Map<String, ResourceLocation> getDynamicTextures() {
        return Collections.unmodifiableMap(dynamicTextures);
    }

    public void setDynamicTextures(Map<String, ResourceLocation> textures) {
        this.dynamicTextures.clear();
        if (textures != null) {
            this.dynamicTextures.putAll(textures);
        }
        invalidateDynamicRenderCache();
        setChanged();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
        }
    }

    public Map<String, Integer> getDynamicColors() {
        return Collections.unmodifiableMap(dynamicColors);
    }

    public void setDynamicColors(Map<String, Integer> colors) {
        this.dynamicColors.clear();
        if (colors != null) {
            this.dynamicColors.putAll(colors);
        }
        invalidateDynamicRenderCache();
        setChanged();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
        }
    }

    @Override
    public Map<String, Integer> getDynamicEmissives() {
        return Collections.unmodifiableMap(this.dynamicEmissives);
    }

    @Override
    public void setDynamicEmissives(Map<String, Integer> emissives) {
        this.dynamicEmissives.clear();
        if (emissives != null) {
            this.dynamicEmissives.putAll(emissives);
        }
        invalidateDynamicRenderCache();
        setChanged();
        if (this.level != null && this.level.isClientSide) {
            requestModelDataUpdate();
        }
    }

    @Override
    public Map<String, BlockState> getDynamicMaterials() {
        if (!this.dynamicMaterials.isEmpty()) {
            return Collections.unmodifiableMap(this.dynamicMaterials);
        }
        if (this.dynamicMaterial != null) {
            return Collections.singletonMap("0", this.dynamicMaterial);
        }
        Map<String, BlockState> resolved = IDynamicTexturedBlock.resolveBlockStatesFromTextures(this.dynamicTextures);
        if (!resolved.isEmpty()) {
            return resolved;
        }
        return Collections.emptyMap();
    }

    @Override
    public void setDynamicMaterials(Map<String, BlockState> materials) {
        this.dynamicMaterials.clear();
        if (materials != null) {
            this.dynamicMaterials.putAll(materials);
        }
        this.dynamicMaterial = this.dynamicMaterials.get("0");
        invalidateDynamicRenderCache();
        setChanged();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
        }
    }

    @Override
    @Nullable
    public BlockState getDynamicMaterial() {
        if (this.dynamicMaterials.containsKey("0")) {
            return this.dynamicMaterials.get("0");
        }
        if (this.dynamicMaterial != null) {
            return this.dynamicMaterial;
        }
        return IDynamicTexturedBlock.resolveBlockStateFromTextures(this.dynamicTextures);
    }

    @Override
    public void setDynamicMaterial(@Nullable BlockState material) {
        this.dynamicMaterial = material;
        if (material != null) {
            this.dynamicMaterials.put("0", material);
        } else {
            this.dynamicMaterials.remove("0");
        }
        invalidateDynamicRenderCache();
        setChanged();
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
        }
    }

    @Override
    public @NotNull ModelData getModelData() {
        return getDynamicModelData(super.getModelData());
    }

    @Getter
    private final LazyOptional<IItemHandler> itemHandler = LazyOptional.of(() -> new IItemHandler() {
        @Override
        public int getSlots() {
            if (level == null)
                return 0;
            BlockState state = level.getBlockState(worldPosition);
            if (state.getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(IItemHandler::getSlots).orElse(0);
                }
                return 0;
            }
            if (state.getBlock() instanceof PlaceMatBlock pmb) {
                return pmb.getContainerSize();
            }
            return 12;
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            if (level != null && getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(h -> h.getStackInSlot(slot)).orElse(ItemStack.EMPTY);
                }
                return ItemStack.EMPTY;
            }
            if (slot >= 0 && slot < placedItems.size()) {
                return placedItems.get(slot).stack;
            }
            return ItemStack.EMPTY;
        }

        /**
         * This method allows inserting items into existing stacks within the corresponding slot range or placing
         * items in a new slot if available. A lot of checks are needed to validate whether the item can be
         * inserted into the designated range or random position, and whether the stack can be merged with an
         * existing item or placed as a new item.
         * I really need to research more into optimal stacking algorithms. This method works fine for small
         * items, but larger ones fail many attempts which slows down logistics.
         */
        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            if (level == null || stack.isEmpty())
                return stack;
            if (getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(h -> h.insertItem(slot, stack, simulate)).orElse(stack);
                }
                return stack;
            }
            if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb) || PlaceMatBlock.preventsInteraction(getBlockState()))
                return stack;

            if (slot >= 0 && slot < placedItems.size()) {
                PlacedItem target = placedItems.get(slot);
                // Try to stack into existing item.
                if (ItemHandlerHelper.canItemStacksStack(target.stack, stack) && isDefaultSimulatedState(target)) {
                    // Find the range this item belongs to.
                    PlacementRange range = null;
                    for (PlacementRange r : pmb.getPlacementRanges(getBlockState())) {
                        if (Math.abs(target.baseHeight - r.box().minY) < 0.001f) {
                            float multiplier = getScaleMultiplier(r);
                            DefinitionManager.PlaceMatDefinition targetDef = getEffectiveDefinition(target.stack, r);
                            if (target.pos.x >= r.box().minX && target.pos.x <= r.box().maxX &&
                                    target.pos.y >= r.box().minZ && target.pos.y <= r.box().maxZ) {
                                range = r;
                                break;
                            }
                        }
                    }
                    if (range != null && isInsertable(range, stack)) {
                        DefinitionManager.PlaceMatDefinition targetDef = getEffectiveDefinition(target.stack, range, target.getSimulatedState());
                        int maxStack = Math.min(stack.getMaxStackSize(), Math.min(pmb.getMaxStackSize(), Math.min(range.maxStackSize(), targetDef.maxStackSize())));
                        int space = maxStack - target.stack.getCount();
                        int toAdd = Math.min(space, stack.getCount());
                        if (toAdd > 0) {
                            if (!simulate) {
                                target.stack.grow(toAdd);
                                updateTargetHeights();
                                applyTraits(target.stack, range);
                                setChanged();
                                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                            }
                            ItemStack remainder = stack.copy();
                            remainder.shrink(toAdd);
                            return remainder;
                        }
                    }
                }
                // You can't park there mate.
                return stack;
            } else if (slot >= placedItems.size() && slot < getSlots()) {
                // Try to find a random position for a new item.
                DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(stack, null);
                for (PlacementRange range : pmb.getPlacementRanges(getBlockState())) {
                    if (!isInsertable(range, stack))
                        continue;

                    float multiplier = getScaleMultiplier(range);
                    DefinitionManager.PlaceMatDefinition rangeDef = getEffectiveDefinition(stack, range);

                    // Try random positions.
                    for (int i = 0; i < 20; i++) {
                        float minX = (float) range.box().minX;
                        float maxX = (float) range.box().maxX - rangeDef.size().x * multiplier;
                        float minZ = (float) range.box().minZ;
                        float maxZ = (float) range.box().maxZ - rangeDef.size().y * multiplier;

                        if (maxX < minX || maxZ < minZ)
                            continue;

                        float rx = minX + level.random.nextFloat() * (maxX - minX);
                        float rz = minZ + level.random.nextFloat() * (maxZ - minZ);
                        Vec2 pos = new Vec2(rx, rz);

                        // We check if it can be placed at base level of the range.
                        if (canPlace(stack, pos, 0, range)) {
                            int maxStack = Math.min(stack.getMaxStackSize(), Math.min(pmb.getMaxStackSize(), Math.min(range.maxStackSize(), rangeDef.maxStackSize())));
                            int toPlaceCount = Math.min(stack.getCount(), maxStack);
                            if (!simulate) {
                                ItemStack toPlace = stack.copy();
                                toPlace.setCount(toPlaceCount);
                                placeItem(toPlace, pos, 0, 0, 0, 0, range);
                            }
                            ItemStack remainder = stack.copy();
                            remainder.shrink(toPlaceCount);
                            return remainder;
                        }
                    }
                }
            }
            return stack;
        }

        /**
         * Who would have guessed that removing an item from a rendered display is easier than
         * trying to place a new one like a tetris piece.
         * But we do add a little extra "simulation" for items falling with gravity.
         */
        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (level == null || amount <= 0)
                return ItemStack.EMPTY;

            if (getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(h -> h.extractItem(slot, amount, simulate)).orElse(ItemStack.EMPTY);
                }
                return ItemStack.EMPTY;
            }

            if (PlaceMatBlock.preventsInteraction(getBlockState()))
                return ItemStack.EMPTY;

            if (slot >= 0 && slot < placedItems.size()) {
                PlacedItem item = placedItems.get(slot);
                if (!isExtractable(item))
                    return ItemStack.EMPTY;

                ItemStack stack = item.stack;
                if (stack.isEmpty())
                    return ItemStack.EMPTY;

                // Simulated Blockstates
                PlacementRange range = getRangeForItem(item);
                DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(stack, range, item.getSimulatedState());
                if (def.simulateLootTable() && item.getSimulatedState() != null && !SimulatedBlockRegistry.shouldDropOriginalItem(PlaceMatBlockEntity.this, item)) {
                    if (!(level instanceof ServerLevel serverLevel)) {
                        return ItemStack.EMPTY;
                    }
                    List<ItemStack> drops = SimulatedBlockHelper.getSimulatedDrops(PlaceMatBlockEntity.this, item, serverLevel, null);
                    if (drops.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                    ItemStack drop = drops.get(0).copy();
                    int extractAmount = Math.min(amount, drop.getCount());
                    drop.setCount(extractAmount);
                    if (!simulate) {
                        if (extractAmount >= stack.getCount()) {
                            placedItems.remove(slot);
                        } else {
                            stack.shrink(extractAmount);
                        }
                        updateTargetHeights();
                        removeTraits(drop, range);
                        setChanged();
                        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                    } else {
                        removeTraits(drop, range);
                    }
                    return drop;
                }

                int extractAmount = Math.min(amount, stack.getCount());
                ItemStack result = stack.copy();
                result.setCount(extractAmount);

                if (!simulate) {
                    if (extractAmount >= stack.getCount()) {
                        placedItems.remove(slot);
                    } else {
                        stack.shrink(extractAmount);
                    }
                    updateTargetHeights();
                    removeTraits(result, getRangeForItem(item));
                    setChanged();
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                } else {
                    removeTraits(result, getRangeForItem(item));
                }
                return result;
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            if (level != null && getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(h -> h.getSlotLimit(slot)).orElse(0);
                }
                return 0;
            }
            if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
                return pmb.getMaxStackSize();
            }
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            if (level != null && getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = worldPosition.above();
                if (level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getItemHandler().map(h -> h.isItemValid(slot, stack)).orElse(false);
                }
                return false;
            }
            if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
                return fitsSizeAndWeight(pmb, null, stack);
            }
            return true;
        }
    });

    public PlaceMatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private boolean shouldStackOn(float myManualHeight, int myIndex, float otherManualHeight, int otherIndex) {
        if (myManualHeight > otherManualHeight + 0.001f)
            return true;
        if (otherManualHeight > myManualHeight + 0.001f)
            return false;
        return myIndex > otherIndex;
    }

    /**
     * Updates the target heights of the placed items on the placemat block.
     * <p>
     * This method recalculates the `targetHeight` property for each placed item by considering interactions
     * between items, their stacking behavior, the placement range definitions, and manual offsets. Items
     * are processed in the order of their manual heights, with ties broken by index order.
     * <p>
     * Preconditions:
     * - Items in the `placedItems` list are assumed to be associated with valid `manualHeight`, `range`,
     *   and `definition` properties.
     * - Placement ranges and definitions are retrieved dynamically for each item.
     * <p>
     * Effect:
     * - Each item's `targetHeight` is updated to the maximum allowable height based on stacking rules
     *   and interactions with other placed items.
     */
    public void updateTargetHeights() {
        int n = placedItems.size();
        if (n == 0) {
            invalidateDynamicShape();
            return;
        }

        List<Integer> sortedIndices = new ArrayList<>();
        for (int i = 0; i < n; i++)
            sortedIndices.add(i);

        sortedIndices.sort((i, j) -> {
            float mi = placedItems.get(i).manualHeight;
            float mj = placedItems.get(j).manualHeight;
            if (Math.abs(mi - mj) > 0.001f)
                return Float.compare(mi, mj);
            return Integer.compare(i, j);
        });

        float[] results = new float[n];
        for (int idx : sortedIndices) {
            PlacedItem item = placedItems.get(idx);
            PlacementRange range = getRangeForItem(item);
            DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(item.stack, range);
            float multiplier = getScaleMultiplier(range);

            float currentMax = item.manualHeight;

            boolean stackingEnabled = (range == null || range.stackingEnabled()) && (range == null || !range.restricted());
            boolean collisionDisabled = range != null && range.collisionDisabled();

            if (stackingEnabled && !collisionDisabled && def.stackable()) {
                for (int otherIdx : sortedIndices) {
                    if (otherIdx == idx)
                        break;

                    PlacedItem other = placedItems.get(otherIdx);
                    if (Math.abs(other.baseHeight - item.baseHeight) > 0.001f)
                        continue;

                    PlacementRange otherRange = getRangeForItem(other);
                    DefinitionManager.PlaceMatDefinition otherDef = getEffectiveDefinition(other.stack, otherRange);
                    float otherMultiplier = getScaleMultiplier(otherRange);
                    if (!otherDef.allowsStackingOnTop())
                        continue;

                    if (intersects2D(item.pos, new Vec2(def.size().x * multiplier, def.size().y * multiplier),
                            other.pos, new Vec2(otherDef.size().x * otherMultiplier, otherDef.size().y * otherMultiplier))) {
                        float otherTop = results[otherIdx] + otherDef.getItemHeight() * otherMultiplier + 0.005f;
                        if (otherTop > currentMax) {
                            currentMax = otherTop;
                        }
                    }
                }
            }
            results[idx] = currentMax;
        }

        for (int i = 0; i < n; i++) {
            placedItems.get(i).targetHeight = results[i];
        }
        invalidateDynamicShape();
        invalidateItemRenderBatch();
    }

    /**
     * Calculates the effective height at which an item should be placed on the PlaceMatBlock.
     * The height is determined based on stacking rules, the manual height offset, and any
     * placement range restrictions or conditions.
     */
    public float calculateEffectiveHeight(ItemStack stack, Vec2 pos, float manualHeight, @Nullable PlacementRange targetRange) {
        DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(stack, targetRange);
        float multiplier = getScaleMultiplier(targetRange);

        if (targetRange != null && targetRange.restricted()) {
            if (targetRange.snapToCenter()) {
                float centerY = (float) (targetRange.box().minY + targetRange.box().maxY) / 2f;
                float itemHalfHeight = (def.getItemHeight() * multiplier) / 2f;
                return centerY - (float) targetRange.box().minY - itemHalfHeight;
            }
            return 0;
        }

        float effectiveHeight = manualHeight;

        boolean stackingEnabled = targetRange == null || targetRange.stackingEnabled();
        boolean collisionDisabled = targetRange != null && targetRange.collisionDisabled();
        if (stackingEnabled && !collisionDisabled && def.stackable()) {
            AABB targetBox = targetRange != null ? targetRange.box() : null;
            float baseHeight = targetBox != null ? (float) targetBox.minY : 0.0625f;

            boolean changed;
            int safety = 0;
            do {
                changed = false;
                for (int i = 0; i < placedItems.size(); i++) {
                    PlacedItem placed = placedItems.get(i);
                    if (Math.abs(placed.baseHeight - baseHeight) > 0.001f)
                        continue;
                    if (!shouldStackOn(manualHeight, placedItems.size(), placed.manualHeight, i))
                        continue;

                    PlacementRange otherRange = getRangeForItem(placed);
                    DefinitionManager.PlaceMatDefinition placedDef = getEffectiveDefinition(placed.stack, otherRange);
                    float placedMultiplier = getScaleMultiplier(otherRange);
                    if (!placedDef.allowsStackingOnTop())
                        continue;

                    if (intersects2D(pos, new Vec2(def.size().x * multiplier, def.size().y * multiplier),
                            placed.pos, new Vec2(placedDef.size().x * placedMultiplier, placedDef.size().y * placedMultiplier))) {
                        float newHeight = (placed.targetHeight + placedDef.getItemHeight() * placedMultiplier) + 0.005f;
                        if (newHeight > effectiveHeight) {
                            effectiveHeight = newHeight;
                            changed = true;
                        }
                    }
                }
                safety++;
            } while (changed && safety < 10);
        }

        return effectiveHeight;
    }

    private boolean intersects2D(Vec2 pos1, Vec2 size1, Vec2 pos2, Vec2 size2) {
        return pos1.x < pos2.x + size2.x && pos1.x + size1.x > pos2.x &&
                pos1.y < pos2.y + size2.y && pos1.y + size1.y > pos2.y;
    }

    /**
     * Determines whether an item can be placed at a specific position and height on the PlaceMatBlock.
     */
    public boolean canPlace(ItemStack stack, Vec2 pos, float height, @Nullable PlacementRange targetRange) {
        if (stack.isEmpty() || stack.is(PlaceMatTags.Items.PLACE_MAT_BLACKLIST) || PlaceMatBlock.preventsInteraction(getBlockState())) {
            return false;
        }

        PlaceMatBlock pmb = getBlockState().getBlock() instanceof PlaceMatBlock ? (PlaceMatBlock) getBlockState().getBlock() : null;
        if (!fitsSizeAndWeight(pmb, targetRange, stack)) {
            return false;
        }
        if (targetRange != null) {
            TagKey<Item> whitelist = targetRange.whitelistTag();
            if (whitelist != null && !stack.is(whitelist)) {
                return false;
            }

            if (targetRange.restricted()) {
                AABB targetBox = targetRange.box();
                for (PlacedItem placed : placedItems) {
                    if (Math.abs(placed.baseHeight - targetBox.minY) < 0.001f) {
                        if (placed.pos.x >= targetBox.minX && placed.pos.x <= targetBox.maxX &&
                                placed.pos.y >= targetBox.minZ && placed.pos.y <= targetBox.maxZ) {
                            if (ItemHandlerHelper.canItemStacksStack(placed.stack, stack)) {
                                DefinitionManager.PlaceMatDefinition placedDef = getEffectiveDefinition(placed.stack, targetRange, placed.getSimulatedState());
                                int maxStackSize = Math.min(stack.getMaxStackSize(), Math.min(pmb != null ? pmb.getMaxStackSize() : 64, Math.min(targetRange.maxStackSize(), placedDef.maxStackSize())));
                                return placed.stack.getCount() < maxStackSize;
                            }
                            return false;
                        }
                    }
                }
            }
        }
        if (pmb != null) {
            if (placedItems.size() >= pmb.getContainerSize()) {
                return false;
            }
        } else {
            if (placedItems.size() >= 10) {
                return false;
            }
        }

        DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(stack, targetRange);
        float multiplier = getScaleMultiplier(targetRange);

        // Placement test.
        float effectiveHeight = calculateEffectiveHeight(stack, pos, height, targetRange);

        if (effectiveHeight < -0.001f) {
            return false;
        }
        float absoluteTop = (targetRange != null ? (float) targetRange.box().minY : 0.0625f) + effectiveHeight + def.getItemHeight() * multiplier;
        float limit = targetRange != null ? targetRange.maxHeight() : 1.0f;
        if (absoluteTop > limit + 0.001f) {
            return false;
        }

        Vec2 simulatedPos = pos;
        float simulatedHeight = height;
        if (targetRange != null && targetRange.restricted()) {
            AABB targetBox = targetRange.box();
            float centerX = (float) (targetBox.minX + targetBox.maxX) / 2f;
            float centerZ = (float) (targetBox.minZ + targetBox.maxZ) / 2f;
            simulatedPos = new Vec2(centerX - def.size().x * multiplier / 2f, centerZ - def.size().y * multiplier / 2f);
            if (targetRange.snapToCenter()) {
                float centerY = (float) (targetBox.minY + targetBox.maxY) / 2f;
                float itemHalfHeight = (def.getItemHeight() * multiplier) / 2f;
                simulatedHeight = centerY - (float) targetBox.minY - itemHalfHeight;
            } else {
                simulatedHeight = 0;
            }
        }

        // Simulate addition to check if it pushes other items over their limits or causes 3D collisions.
        PlacedItem testItem = new PlacedItem(this, stack, simulatedPos, 0, 0, 0, simulatedHeight, targetRange != null ? (float) targetRange.box().minY : 0.0625f);
        placedItems.add(testItem);
        updateTargetHeights();

        boolean ok = true;
        for (PlacedItem placed : placedItems) {
            PlacementRange range = getRangeForItem(placed);
            float pLimit = range != null ? range.maxHeight() : 1.0f;
            DefinitionManager.PlaceMatDefinition pDef = getEffectiveDefinition(placed.stack, range);
            float pMultiplier = getScaleMultiplier(range);
            if (placed.baseHeight + placed.targetHeight + pDef.getItemHeight() * pMultiplier > pLimit + 0.001f) {
                ok = false;
                break;
            }

            boolean pCollisionDisabled = range != null && range.collisionDisabled();
            if (!pCollisionDisabled) {
                for (PlacedItem other : placedItems) {
                    if (placed == other)
                        continue;
                    PlacementRange otherRange = getRangeForItem(other);
                    if (otherRange != null && otherRange.collisionDisabled())
                        continue;

                    if (placed.getLogicalBox().intersects(other.getLogicalBox())) {
                        ok = false;
                        break;
                    }
                }
            }
            if (!ok)
                break;
        }

        placedItems.remove(placedItems.size() - 1);
        updateTargetHeights();

        return ok;
    }

    /**
     * Places an item at a specific position and height on the PlaceMatBlock.
     * Basic behavior is to check if the item can be placed at the specified position and height,
     * and if so, add it to the list of placed items while playing a sound effect.
     * @param stack the {@link ItemStack} to place.
     * @param pos the 2D position on the place mat where the item is to be placed.
     * @param rotation the rotation angle of the item.
     * @param pitch the pitch angle of the item.
     * @param roll the roll angle of the item.
     * @param height the height at which the item is to be placed.
     * @param targetRange an optional {@link PlacementRange} providing constraints.
     */
    public void placeItem(ItemStack stack, Vec2 pos, float rotation, float pitch, float roll, float height, @Nullable PlacementRange targetRange) {
        if (canPlace(stack, pos, height, targetRange)) {
            float finalRotation = rotation;
            float finalPitch = pitch;
            float finalRoll = roll;

            if (targetRange != null) {
                if (targetRange.yawDisabled())
                    finalRotation = 0;
                if (targetRange.pitchDisabled())
                    finalPitch = 0;
                if (targetRange.rollDisabled())
                    finalRoll = 0;

                if (targetRange.elevationDisabled() && (!(targetRange.stackingEnabled()) || targetRange.collisionDisabled()))
                    height = 0;
            }

            DefinitionManager.PlaceMatDefinition def = DefinitionManager.getDefinition(stack.getItem());
            // Clamp position within target box if provided.
            Vec2 effectivePos = pos;
            float manualHeight = height;
            AABB targetBox = targetRange != null ? targetRange.box() : null;
            if (targetRange != null) {
                DefinitionManager.PlaceMatDefinition defEffective = getEffectiveDefinition(stack, targetRange);
                float multiplier = getScaleMultiplier(targetRange);

                if (targetRange.restricted()) {
                    float centerX = (float) (targetBox.minX + targetBox.maxX) / 2f;
                    float centerZ = (float) (targetBox.minZ + targetBox.maxZ) / 2f;

                    effectivePos = new Vec2(centerX - defEffective.size().x * multiplier / 2f, centerZ - defEffective.size().y * multiplier / 2f);
                    if (targetRange.snapToCenter()) {
                        float centerY = (float) (targetBox.minY + targetBox.maxY) / 2f;
                        float itemHalfHeight = (defEffective.getItemHeight() * multiplier) / 2f;
                        manualHeight = centerY - (float) targetBox.minY - itemHalfHeight;
                    } else {
                        manualHeight = 0;
                    }
                } else {
                    float minX = (float) targetBox.minX;
                    float maxX = (float) targetBox.maxX - defEffective.size().x * multiplier;
                    float minZ = (float) targetBox.minZ;
                    float maxZ = (float) targetBox.maxZ - defEffective.size().y * multiplier;

                    float clampedX = Math.max(minX, Math.min(maxX, pos.x));
                    float clampedZ = Math.max(minZ, Math.min(maxZ, pos.y));
                    effectivePos = new Vec2(clampedX, clampedZ);
                }
            }

            if (targetRange != null && targetRange.restricted()) {
                // Try to merge with existing item in this range.
                for (PlacedItem placed : placedItems) {
                    if (Math.abs(placed.baseHeight - targetBox.minY) < 0.001f) {
                        if (placed.pos.x >= targetBox.minX && placed.pos.x <= targetBox.maxX &&
                                placed.pos.y >= targetBox.minZ && placed.pos.y <= targetBox.maxZ) {
                            if (ItemHandlerHelper.canItemStacksStack(placed.stack, stack)) {
                                PlaceMatBlock pmb2 = getBlockState().getBlock() instanceof PlaceMatBlock ? (PlaceMatBlock) getBlockState().getBlock() : null;
                                DefinitionManager.PlaceMatDefinition placedDef = getEffectiveDefinition(placed.stack, targetRange, placed.getSimulatedState());
                                int maxStack = Math.min(stack.getMaxStackSize(), Math.min(pmb2 != null ? pmb2.getMaxStackSize() : 64, Math.min(targetRange.maxStackSize(), placedDef.maxStackSize())));
                                int space = maxStack - placed.stack.getCount();
                                int toAdd = Math.min(space, stack.getCount());
                                if (toAdd > 0) {
                                    placed.stack.grow(toAdd);
                                    applyTraits(placed.stack, targetRange);
                                    updateTargetHeights();
                                    lastPlacementTick = level != null ? level.getGameTime() : -1;
                                    setChanged();
                                    if (level != null) {
                                        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                                        level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_TURTLE, SoundSource.BLOCKS, 0.2f, 2.0f);
                                    }
                                    return;
                                }
                            }
                        }
                    }
                }
            }

            ItemStack toPlace = stack.copy();
            applyTraits(toPlace, targetRange);
            float baseHeight = targetBox != null ? (float) targetBox.minY : 0.0625f;
            PlacedItem placedItem = new PlacedItem(this, toPlace, effectivePos, finalRotation, finalPitch, finalRoll, manualHeight, baseHeight);
            if (level != null) {
                placedItem.resetCalendarTick(level);
            }
            DefinitionManager.PlaceMatDefinition effectiveDef = getEffectiveDefinition(toPlace, targetRange);
            if (effectiveDef.simulateBlockState()) {
                placedItem.setSimulatedState(SimulatedBlockHelper.resolveInitialBlockState(toPlace, effectiveDef));
                if (placedItem.getSimulatedState() != null) {
                    SimulatedBlockRegistry.onClimateChanged(this, placedItem, this.climateValid, true);
                }
            }
            placedItems.add(placedItem);
            updateTargetHeights();
            lastPlacementTick = level != null ? level.getGameTime() : -1;
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
                level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_TURTLE, SoundSource.BLOCKS, 0.2f, 2.0f);
            }
        }
    }

    /**
     * Determines whether the {@code PlacedItem} can be extracted from the PlaceMatBlock.
     * Checks conditions like the current level state, block type,
     * extraction settings, and the item's position relative to defined placement ranges.
     */
    public boolean isExtractable(PlacedItem item) {
        if (level == null)
            return false;
        if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb) || PlaceMatBlock.preventsInteraction(getBlockState()))
            return false;
        if (pmb.isExtractionDisabled())
            return false;

        for (PlacementRange range : pmb.getPlacementRanges(getBlockState())) {
            if (Math.abs(item.baseHeight - range.box().minY) < 0.001f) {
                if (item.pos.x >= range.box().minX && item.pos.x <= range.box().maxX &&
                        item.pos.y >= range.box().minZ && item.pos.y <= range.box().maxZ) {
                    return !range.extractionDisabled();
                }
            }
        }
        return true;
    }

    /**
     * Determines whether the {@link ItemStack} can be inserted into the PlaceMatBlock by checking `isInsertionDisabled()`.
     */
    public boolean isInsertable(PlacementRange range, ItemStack stack) {
        if (level == null)
            return false;
        if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb) || PlaceMatBlock.preventsInteraction(getBlockState()))
            return false;
        if (pmb.isInsertionDisabled())
            return false;
        if (range.insertionDisabled())
            return false;
        if (!fitsSizeAndWeight(pmb, range, stack))
            return false;
        return range.whitelistTag() == null || stack.is(range.whitelistTag());
    }

    private static boolean fitsSizeAndWeight(@Nullable PlaceMatBlock pmb, @Nullable PlacementRange range, ItemStack stack) {
        if (pmb != null && !TFCCompat.INSTANCE.fitsSizeAndWeight(stack, pmb.getMaxItemSize(), pmb.getMaxItemWeight())) {
            return false;
        }
        return range == null || TFCCompat.INSTANCE.fitsSizeAndWeight(stack, range.getMaxItemSize(), range.getMaxItemWeight());
    }

    /**
     * Removes a single item from the PlaceMatBlock.
     */
    public void removeItem(PlacedItem item) {
        if (placedItems.remove(item)) {
            if (level != null && !level.isClientSide) {
                removeTraits(item.stack, getRangeForItem(item));
            }
            updateTargetHeights();
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    /**
     * Removes a specified amount of items from the PlaceMatBlock.
     */
    public void removeItem(PlacedItem item, int amount) {
        if (amount >= item.stack.getCount()) {
            removeItem(item);
        } else {
            item.stack.shrink(amount);
            updateTargetHeights();
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    /**
     * Retrieves the food trait for the PlaceMatBlock based on firmalife cellar levels.
     */
    public Object getFoodTrait() {
        if (level != null) {
            final float temp = TFCCompat.INSTANCE.getAverageTemperature(level, getBlockPos());
            if (temp < FirmaLifeCompat.INSTANCE.getCellarLevel3Temperature()) {
                return FirmaLifeCompat.INSTANCE.getShelved3Trait();
            }
            if (temp < FirmaLifeCompat.INSTANCE.getCellarLevel2Temperature()) {
                return FirmaLifeCompat.INSTANCE.getShelved2Trait();
            }
        }
        return FirmaLifeCompat.INSTANCE.getShelvedTrait();
    }

    public Object[] getPossibleTraits() {
        return FirmaLifeCompat.INSTANCE.getPossibleShelvedTraits();
    }

    /**
     * Updates item preservation status based on cellar validation.
     */
    public void updatePreservation(boolean preserved) {
        for (PlacedItem placed : placedItems) {
            if (preserved) {
                TFCCompat.INSTANCE.applyTrait(placed.stack, getFoodTrait());
            } else {
                for (Object trait : getPossibleTraits()) {
                    TFCCompat.INSTANCE.removeTrait(placed.stack, trait);
                }
            }
        }
    }

    public void setClimateValid(boolean valid, boolean isCellar) {
        if (isCellar) {
            this.climateValid = valid;
            updatePreservation(valid);
            for (PlacedItem placed : placedItems) {
                if (placed.getSimulatedState() != null) {
                    SimulatedBlockRegistry.onClimateChanged(this, placed, valid, isCellar);
                }
            }
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            updatePreservation(climateValid);
        }
    }

    public void removeTraitsFromStack(ItemStack stack, PlacedItem item) {
        removeTraits(stack, getRangeForItem(item));
    }

    private void applyTraits(ItemStack stack, @Nullable PlacementRange range) {
        if (level == null || level.isClientSide) {
            return;
        }
        if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb)) {
            return;
        }

        if (climateValid) {
            TFCCompat.INSTANCE.applyTrait(stack, getFoodTrait());
        }

        ResourceLocation blockTraitId = pmb.getFoodTrait();
        if (blockTraitId != null) {
            TFCCompat.INSTANCE.applyTrait(stack, blockTraitId);
        }

        if (range != null) {
            ResourceLocation rangeTraitId = range.foodTrait();
            if (rangeTraitId != null) {
                TFCCompat.INSTANCE.applyTrait(stack, rangeTraitId);
            }
        }
    }

    private void removeTraits(ItemStack stack, @Nullable PlacementRange range) {
        if (level == null || level.isClientSide) {
            return;
        }
        if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb)) {
            return;
        }

        for (Object trait : getPossibleTraits()) {
            TFCCompat.INSTANCE.removeTrait(stack, trait);
        }

        ResourceLocation blockTraitId = pmb.getFoodTrait();
        if (blockTraitId != null) {
            Object trait = TFCCompat.INSTANCE.getTrait(blockTraitId);
            if (trait != null) {
                TFCCompat.INSTANCE.removeTrait(stack, trait);
            }
        }

        if (range != null) {
            ResourceLocation rangeTraitId = range.foodTrait();
            if (rangeTraitId != null) {
                Object trait = TFCCompat.INSTANCE.getTrait(rangeTraitId);
                if (trait != null) {
                    TFCCompat.INSTANCE.removeTrait(stack, trait);
                }
            }
        }
    }

    @Nullable
    public PlacementRange getRangeForItem(PlacedItem item) {
        if (!(getBlockState().getBlock() instanceof PlaceMatBlock pmb)) {
            return null;
        }
        for (PlacementRange range : pmb.getPlacementRanges(getBlockState())) {
            if (Math.abs(item.baseHeight - range.box().minY) < 0.001f) {
                if (item.pos.x >= range.box().minX && item.pos.x <= range.box().maxX &&
                        item.pos.y >= range.box().minZ && item.pos.y <= range.box().maxZ) {
                    return range;
                }
            }
        }
        return null;
    }

    public DefinitionManager.PlaceMatDefinition getEffectiveDefinition(ItemStack stack, @Nullable PlacementRange range) {
        return getEffectiveDefinition(stack, range, null);
    }

    public DefinitionManager.PlaceMatDefinition getEffectiveDefinition(ItemStack stack, @Nullable PlacementRange range, @Nullable BlockState simulatedState) {
        DefinitionManager.PlaceMatDefinition def = DefinitionManager.getEffectiveDefinition(stack, getBlockState(), range, simulatedState);
        if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
            if (pmb.isDisableCustomModels() || (range != null && range.disableCustomModels())) {
                return DefinitionManager.PlaceMatDefinition.DEFAULT(stack.getItem());
            }
        }
        return def;
    }

    private static boolean isDefaultSimulatedState(PlacedItem item) {
        BlockState simulated = item.getSimulatedState();
        return simulated == null || simulated.equals(simulated.getBlock().defaultBlockState());
    }

    public float getScaleMultiplier(@Nullable PlacementRange range) {
        if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
            float multiplier = pmb.getScaleMultiplier();
            if (range != null) {
                multiplier *= range.scaleMultiplier();
            }
            return multiplier;
        }
        return 1.0f;
    }

    public float getEffectiveElevation(@Nullable PlacementRange range) {
        if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
            float elevation = pmb.getDefaultElevation();
            if (range != null) {
                elevation += range.defaultElevation();
            }
            return elevation;
        }
        return 0.0f;
    }

    public float[] getEffectiveRotation(@Nullable PlacementRange range) {
        if (getBlockState().getBlock() instanceof PlaceMatBlock pmb) {
            float yaw = pmb.getDefaultYaw();
            float pitch = pmb.getDefaultPitch();
            float roll = pmb.getDefaultRoll();
            if (range != null) {
                yaw += range.defaultYaw();
                pitch += range.defaultPitch();
                roll += range.defaultRoll();
            }
            return new float[] { yaw, pitch, roll };
        }
        return new float[] { 0, 0, 0 };
    }

    /**
     * Retrieves the targeted PlacedItem based on the given eye position/look vector calculation.
     */
    @Nullable
    public PlacedItem getTargetedItem(Vec3 eyePos, Vec3 lookVec, BlockPos pos, @Nullable PlacementRange targetedRange) {
        double minDistance = Double.MAX_VALUE;
        PlacedItem targeted = null;

        BlockState state = getBlockState();
        Direction facing = (state.getBlock() instanceof PlaceMatBlock pmb && !pmb.isRotateZones()) ? Direction.NORTH : (state.hasProperty(PlaceMatCardinalBlock.FACING) ? state.getValue(PlaceMatCardinalBlock.FACING) : Direction.NORTH);
        Vec3 localEyePos = PlaceMatBlock.getLocalHitVec(state, eyePos.subtract(pos.getX(), pos.getY(), pos.getZ()));
        Vec3 localLookVec = PlaceMatBlock.rotateDirectionInverse(facing, lookVec);

        for (PlacedItem placed : placedItems) {
            if (targetedRange != null) {
                if (placed.baseHeight < targetedRange.box().minY - 0.001 || placed.baseHeight > targetedRange.box().maxY + 0.001) {
                    continue;
                }
            }

            // Makes the hitbox slightly larger to help with aiming.
            AABB box = (level != null && level.isClientSide ? placed.getVisualBox() : placed.getLogicalBox()).inflate(0.02);
            var result = box.clip(localEyePos, localEyePos.add(localLookVec.scale(8)));
            if (result.isPresent()) {
                double dist = result.get().distanceToSqr(localEyePos);
                if (dist < minDistance) {
                    minDistance = dist;
                    targeted = placed;
                }
            }
        }
        return targeted;
    }

    /**
     * Retrieves the targeted PlacedItem based on the given eye position/look vector calculation.
     */
    @Nullable
    public PlacedItem getTargetedItem(Vec3 eyePos, Vec3 lookVec, BlockPos pos) {
        return getTargetedItem(eyePos, lookVec, pos, null);
    }

    private AABB getBoxForItem(Vec2 pos, Vec2 size, float height, @Nullable AABB targetBox, float itemHeight) {
        float yMin = targetBox != null ? (float) targetBox.minY : 0.0625f;
        float y = yMin + height;
        return new AABB(pos.x, y, pos.y, (double) pos.x + size.x, (double) y + itemHeight, (double) pos.y + size.y);
    }

    /**
     * Drops all items in the placedItems list.
     * Used mostly when destroying the PlaceMatBlockEntity.
     */
    public void dropItems() {
        if (level != null) {
            for (PlacedItem placed : placedItems) {
                PlacementRange range = getRangeForItem(placed);
                DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition(placed.stack, range, placed.getSimulatedState());
                if (def.simulateLootTable() && placed.getSimulatedState() != null && !SimulatedBlockRegistry.shouldDropOriginalItem(this, placed) && level instanceof ServerLevel serverLevel) {
                    List<ItemStack> drops = SimulatedBlockHelper.getSimulatedDrops(this, placed, serverLevel, null);
                    for (ItemStack drop : drops) {
                        if (!drop.isEmpty()) {
                            removeTraits(drop, range);
                            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), drop);
                        }
                    }
                } else {
                    removeTraits(placed.stack, range);
                    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), placed.stack);
                }
            }
            placedItems.clear();
            invalidateDynamicShape();
            invalidateItemRenderBatch();
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void setBlockState(@NotNull BlockState newState) {
        BlockState oldState = getBlockState();
        super.setBlockState(newState);
        if (!oldState.equals(newState)) {
            invalidateDynamicRenderCache();
        }
        if (!oldState.isAir() && level != null && !level.isClientSide && !placedItems.isEmpty()) {
            boolean onlyLockChanged = oldState.hasProperty(PlaceMatBlock.LOCKED) && newState.hasProperty(PlaceMatBlock.LOCKED)
                    && oldState.setValue(PlaceMatBlock.LOCKED, LockType.NONE).equals(newState.setValue(PlaceMatBlock.LOCKED, LockType.NONE));
            if (!onlyLockChanged && !oldState.equals(newState)) {
                dropItems();
            }
        }
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        long start = !level.isClientSide ? System.nanoTime() : 0L;

        if (!placedItems.isEmpty()) {
            boolean isClient = level.isClientSide;
            boolean checkRotten = isClient && (level.getGameTime() % 20L == 0L);
            boolean anyRottenChanged = false;
            for (PlacedItem placed : placedItems) {
                if (isClient) {
                    placed.tick();
                    if (checkRotten && placed.hasRottenStateChanged()) {
                        placed.invalidateRenderCache();
                        anyRottenChanged = true;
                    }
                } else if (placed.getSimulatedState() != null) {
                    SimulatedBlockRegistry.tick(this, placed, level);
                }
            }
            if (anyRottenChanged) {
                invalidateItemRenderBatch();
            }
        }

        if (!level.isClientSide) {
            long elapsed = System.nanoTime() - start;
            this.lastTickNanos = (this.lastTickNanos == 0L)
                    ? elapsed
                    : (long) (this.lastTickNanos * 0.9 + elapsed * 0.1);
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (this.level != null && this.getBlockState().getBlock() instanceof PlaceMatTallTableBlock) {
                BlockPos topPos = this.worldPosition.above();
                if (this.level.getBlockEntity(topPos) instanceof PlaceMatBlockEntity topBE && this.level.getBlockState(topPos).getBlock() instanceof InvisibleMatBlock) {
                    return topBE.getCapability(cap, side);
                }
                return LazyOptional.empty();
            }
            return itemHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        itemHandler.invalidate();
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("climateValid", climateValid);
        if (lastCalendarTick >= 0L) {
            tag.putLong("lastCalendarTick", lastCalendarTick);
        }
        if (lockedBy != null) {
            tag.putUUID("lockedBy", lockedBy);
        }
        saveDynamicData(tag);
        ListTag list = new ListTag();
        for (PlacedItem placed : placedItems) {
            CompoundTag itemTag = new CompoundTag();
            placed.stack.save(itemTag);
            itemTag.putFloat("x", placed.pos.x);
            itemTag.putFloat("y", placed.pos.y);
            itemTag.putFloat("rotation", placed.rotation);
            itemTag.putFloat("pitch", placed.pitch);
            itemTag.putFloat("roll", placed.roll);
            itemTag.putFloat("height", placed.manualHeight);
            itemTag.putFloat("baseHeight", placed.baseHeight);
            if (placed.getLastCalendarTick() >= 0L) {
                itemTag.putLong("LastCalendarTick", placed.getLastCalendarTick());
            }
            if (placed.getSimulatedState() != null) {
                itemTag.put("SimulatedState", NbtUtils.writeBlockState(placed.getSimulatedState()));
            }
            list.add(itemTag);
        }
        tag.put("Items", list);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        this.climateValid = tag.getBoolean("climateValid");
        this.lastCalendarTick = tag.contains("lastCalendarTick", Tag.TAG_ANY_NUMERIC) ? tag.getLong("lastCalendarTick") : -1L;
        if (tag.hasUUID("lockedBy")) {
            this.lockedBy = tag.getUUID("lockedBy");
        } else {
            this.lockedBy = null;
        }
        loadDynamicData(tag);
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
        }
        List<PlacedItem> oldItems = new ArrayList<>(placedItems);
        placedItems.clear();
        ListTag list = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag itemTag = list.getCompound(i);
            ItemStack stack = ItemStack.of(itemTag);
            float x = itemTag.getFloat("x");
            float y = itemTag.getFloat("y");
            float rotation = itemTag.getFloat("rotation");
            float pitch = itemTag.getFloat("pitch");
            float roll = itemTag.getFloat("roll");
            float height = itemTag.getFloat("height");
            float baseHeight = itemTag.contains("baseHeight") ? itemTag.getFloat("baseHeight") : 0.0625f;

            PlacedItem newItem = new PlacedItem(this, stack, new Vec2(x, y), rotation, pitch, roll, height, baseHeight);
            if (itemTag.contains("LastCalendarTick", Tag.TAG_ANY_NUMERIC)) {
                newItem.setLastCalendarTick(itemTag.getLong("LastCalendarTick"));
            }
            if (itemTag.contains("SimulatedState", Tag.TAG_COMPOUND)) {
                newItem.setSimulatedState(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), itemTag.getCompound("SimulatedState")));
            }

            for (int j = 0; j < oldItems.size(); j++) {
                PlacedItem old = oldItems.get(j);
                if (old.pos.x == x && old.pos.y == y && ItemStack.isSameItemSameTags(old.stack, stack)) {
                    newItem.setVisualHeight(old.getVisualHeight());
                    newItem.setVelocity(old.getVelocity());
                    oldItems.remove(j);
                    break;
                }
            }

            placedItems.add(newItem);
        }
        invalidateItemRenderBatch();
        updateTargetHeights();
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        assert pkt.getTag() != null;
        load(pkt.getTag());
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1.0);
    }

    public boolean wasPlacedThisTick() {
        return level != null && level.getGameTime() == lastPlacementTick;
    }

    public boolean canInteract() {
        return level == null || lastInteractionTick == -1 || level.getGameTime() - lastInteractionTick >= 20;
    }

    public void markInteracted() {
        if (level != null) {
            this.lastInteractionTick = level.getGameTime();
        }
    }

    /**
     * Resets the placemat's TFC calendar tick baseline to the current calendar time.
     */
    public void resetCalendarTick() {
        if (level != null) {
            this.lastCalendarTick = TFCCompat.INSTANCE.getCalendarTicks(level);
            setChanged();
        }
    }

    /**
     * Returns elapsed TFC calendar ticks since the placemat's last calendar update.
     */
    public long getTicksSinceCalendarUpdate() {
        if (level == null || lastCalendarTick < 0L) {
            return 0L;
        }
        return Math.max(0L, TFCCompat.INSTANCE.getCalendarTicks(level) - lastCalendarTick);
    }

    public @Nullable PlacementRange getRangeByIndex(int zoneIndex) {
        if (zoneIndex < 0 || !(getBlockState().getBlock() instanceof PlaceMatBlock pmb)) {
            return null;
        }
        List<PlacementRange> ranges = pmb.getPlacementRanges(getBlockState());
        if (zoneIndex < ranges.size()) {
            return ranges.get(zoneIndex);
        }
        return null;
    }

    public @Nullable Entity getEntityInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getEntityInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public @Nullable UUID getEntityUUIDInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getEntityUUIDInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public @Nullable EntityType<?> getEntityTypeInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getEntityTypeInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public boolean hasEntityInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.hasEntityInRange(level, worldPosition, getBlockState(), range);
        }
        return false;
    }

    public @Nullable Mob getMobInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getMobInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public @Nullable UUID getMobUUIDInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getMobUUIDInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public @Nullable EntityType<?> getMobTypeInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.getMobTypeInRange(level, worldPosition, getBlockState(), range);
        }
        return null;
    }

    public boolean hasMobInRange(@Nullable PlacementRange range) {
        if (level != null) {
            return PlaceMatBlock.hasMobInRange(level, worldPosition, getBlockState(), range);
        }
        return false;
    }

    public @Nullable Entity getEntityInZone(int zoneIndex) {
        return getEntityInRange(getRangeByIndex(zoneIndex));
    }

    public @Nullable UUID getEntityUUIDInZone(int zoneIndex) {
        return getEntityUUIDInRange(getRangeByIndex(zoneIndex));
    }

    public @Nullable EntityType<?> getEntityTypeInZone(int zoneIndex) {
        return getEntityTypeInRange(getRangeByIndex(zoneIndex));
    }

    public boolean hasEntityInZone(int zoneIndex) {
        return hasEntityInRange(getRangeByIndex(zoneIndex));
    }

    public @Nullable Mob getMobInZone(int zoneIndex) {
        return getMobInRange(getRangeByIndex(zoneIndex));
    }

    public @Nullable UUID getMobUUIDInZone(int zoneIndex) {
        return getMobUUIDInRange(getRangeByIndex(zoneIndex));
    }

    public @Nullable EntityType<?> getMobTypeInZone(int zoneIndex) {
        return getMobTypeInRange(getRangeByIndex(zoneIndex));
    }

    public boolean hasMobInZone(int zoneIndex) {
        return hasMobInRange(getRangeByIndex(zoneIndex));
    }

    public static class PlacedItem {
        @Getter
        private final PlaceMatBlockEntity parent;
        @Getter
        public ItemStack stack;
        @Getter
        public final Vec2 pos;
        @Getter
        public final float rotation;
        @Getter
        public final float pitch;
        @Getter
        public final float roll;
        @Getter
        public final float manualHeight;
        @Getter
        public final float baseHeight;

        @Getter
        @Setter
        private float visualHeight;
        @Getter
        @Setter
        private float targetHeight;
        @Getter
        @Setter
        private float velocity;
        @Getter
        @Nullable
        private BlockState simulatedState;
        @Getter
        @Setter
        private long lastCalendarTick = -1L;

        @Nullable
        private transient PlacementRange cachedRange;
        private transient boolean rangeResolved = false;
        @Nullable
        private transient Object cachedRenderModel;
        @Nullable
        private transient DefinitionManager.PlaceMatDefinition cachedRenderDef;
        @Getter
        private transient boolean cachedModelRotten = false;
        @Nullable
        private transient DefinitionManager.PlaceMatDefinition cachedDefinition;
        private transient boolean cachedDefinitionRotten = false;

        public DefinitionManager.PlaceMatDefinition getOrResolveDefinition(PlaceMatBlockEntity be, @Nullable PlacementRange range) {
            boolean isRotten = TFCCompat.INSTANCE.isRotten(this.stack);
            if (this.cachedDefinition == null || this.cachedDefinitionRotten != isRotten) {
                this.cachedDefinition = be.getEffectiveDefinition(this.stack, range, this.simulatedState);
                this.cachedDefinitionRotten = isRotten;
                this.cachedRenderModel = null;
                this.cachedRenderDef = null;
            }
            return this.cachedDefinition;
        }

        public boolean hasRottenStateChanged() {
            return this.cachedDefinition != null && this.cachedDefinitionRotten != TFCCompat.INSTANCE.isRotten(this.stack);
        }

        public void invalidateRenderCache() {
            this.cachedRange = null;
            this.rangeResolved = false;
            this.cachedRenderModel = null;
            this.cachedRenderDef = null;
            this.cachedDefinition = null;
            this.cachedDefinitionRotten = false;
        }

        @Nullable
        public PlacementRange getOrResolveRange(PlaceMatBlockEntity be) {
            if (!this.rangeResolved) {
                this.cachedRange = be.getRangeForItem(this);
                this.rangeResolved = true;
            }
            return this.cachedRange;
        }

        @Nullable
        public Object getCachedRenderModel() {
            return this.cachedRenderModel;
        }

        @Nullable
        public DefinitionManager.PlaceMatDefinition getCachedRenderDef() {
            return this.cachedRenderDef;
        }

        public void setCachedRenderModel(@Nullable Object model, @Nullable DefinitionManager.PlaceMatDefinition def, boolean rotten) {
            this.cachedRenderModel = model;
            this.cachedRenderDef = def;
            this.cachedModelRotten = rotten;
        }

        public void setSimulatedState(@Nullable BlockState simulatedState) {
            this.simulatedState = simulatedState;
            invalidateRenderCache();
            if (this.parent != null) {
                this.parent.invalidateItemRenderBatch();
            }
        }

        /**
         * Resets this placed item's TFC calendar tick baseline to the current calendar time.
         * @param level The level.
         */
        public void resetCalendarTick(Level level) {
            this.lastCalendarTick = TFCCompat.INSTANCE.getCalendarTicks(level);
        }

        /**
         * Returns elapsed TFC calendar ticks since this placed item's last calendar update.
         * @param level The level.
         * @return Elapsed calendar ticks, or 0 if untracked.
         */
        public long getTicksSinceCalendarUpdate(Level level) {
            if (lastCalendarTick < 0L) {
                return 0L;
            }
            return Math.max(0L, TFCCompat.INSTANCE.getCalendarTicks(level) - lastCalendarTick);
        }

        public PlacedItem(PlaceMatBlockEntity parent, ItemStack stack, Vec2 pos, float rotation, float pitch, float roll, float manualHeight, float baseHeight) {
            this.parent = parent;
            this.stack = stack;
            this.pos = pos;
            this.rotation = rotation;
            this.pitch = pitch;
            this.roll = roll;
            this.manualHeight = manualHeight;
            this.baseHeight = baseHeight;
            this.targetHeight = manualHeight;
            this.visualHeight = manualHeight;
            this.velocity = 0;
        }

        public void tick() {
            if (visualHeight > targetHeight + 0.001f) {
                velocity -= 0.005f; // Gravity
                visualHeight += velocity;
                if (visualHeight <= targetHeight) {
                    visualHeight = targetHeight;
                    velocity = 0;
                }
            } else if (visualHeight < targetHeight - 0.001f) {
                visualHeight = targetHeight;
                velocity = 0;
            } else {
                visualHeight = targetHeight;
                velocity = 0;
            }
        }

        public float getEffectiveHeight() {
            return targetHeight;
        }

        public DefinitionManager.PlaceMatDefinition getEffectiveDefinition() {
            return parent.getEffectiveDefinition(stack, parent.getRangeForItem(this), simulatedState);
        }

        public AABB getLogicalBox() {
            PlacementRange range = parent.getRangeForItem(this);
            float multiplier = parent.getScaleMultiplier(range);
            float elevation = parent.getEffectiveElevation(range);
            float y = baseHeight + targetHeight + elevation;
            DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition();
            return new AABB(pos.x, y, pos.y, (double) pos.x + def.size().x * multiplier, (double) y + def.getItemHeight() * multiplier, (double) pos.y + def.size().y * multiplier);
        }

        public AABB getVisualBox() {
            PlacementRange range = parent.getRangeForItem(this);
            float multiplier = parent.getScaleMultiplier(range);
            float elevation = parent.getEffectiveElevation(range);
            float y = baseHeight + visualHeight + elevation;
            DefinitionManager.PlaceMatDefinition def = getEffectiveDefinition();
            return new AABB(pos.x, y, pos.y, (double) pos.x + def.size().x * multiplier, (double) y + def.getItemHeight() * multiplier, (double) pos.y + def.size().y * multiplier);
        }

        @Deprecated
        public AABB getBox() {
            return getLogicalBox();
        }
    }
}
