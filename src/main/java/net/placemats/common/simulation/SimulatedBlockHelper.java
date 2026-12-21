package net.placemats.common.simulation;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;
import net.placemats.common.data.resource.DefinitionManager;

/**
 * Utility helpers for resolving simulated blockstates and evaluating their loot tables.
 */
public final class SimulatedBlockHelper {

    private SimulatedBlockHelper() {}

    /**
     * Resolves the initial simulated {@link BlockState} for an item stack and definition.
     * @param stack The item stack being placed or previewed.
     * @param def The effective placement definition.
     * @return The initial blockstate, or null if simulation is disabled or no block applies.
     */
    public static @Nullable BlockState resolveInitialBlockState(ItemStack stack, DefinitionManager.PlaceMatDefinition def) {
        if (!def.simulateBlockState() || stack.isEmpty()) {
            return null;
        }

        Block block = null;
        if (def.simulatedBlock() != null) {
            block = ForgeRegistries.BLOCKS.getValue(def.simulatedBlock());
        } else if (stack.getItem() instanceof BlockItem blockItem) {
            block = blockItem.getBlock();
        }

        if (block == null || block == Blocks.AIR) {
            return null;
        }

        BlockState state = block.defaultBlockState();
        if (stack.hasTag() && stack.getTag() != null && stack.getTag().contains(BlockItem.BLOCK_STATE_TAG, Tag.TAG_COMPOUND)) {
            state = applyBlockStateTag(state, stack.getTag().getCompound(BlockItem.BLOCK_STATE_TAG));
        }
        return state;
    }

    /**
     * Evaluates the loot table drops for a placed item's simulated blockstate.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @param level The server level.
     * @param player Optional player performing the pickup or break.
     * @return The list of dropped item stacks.
     */
    public static List<ItemStack> getSimulatedDrops(PlaceMatBlockEntity placeMat, PlacedItem item, ServerLevel level, @Nullable Player player) {
        BlockState simulatedState = item.getSimulatedState();
        if (simulatedState == null || SimulatedBlockRegistry.shouldDropOriginalItem(placeMat, item)) {
            return List.of(item.stack.copy());
        }

        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(placeMat.getBlockPos()))
                .withParameter(LootContextParams.TOOL, player != null ? player.getMainHandItem() : ItemStack.EMPTY)
                .withParameter(LootContextParams.BLOCK_STATE, simulatedState);
        if (player != null) {
            builder.withOptionalParameter(LootContextParams.THIS_ENTITY, player);
        }
        return simulatedState.getDrops(builder);
    }

    private static BlockState applyBlockStateTag(BlockState state, CompoundTag tag) {
        StateDefinition<Block, BlockState> stateDef = state.getBlock().getStateDefinition();
        for (String key : tag.getAllKeys()) {
            Property<?> property = stateDef.getProperty(key);
            if (property != null) {
                state = setPropertyFromString(state, property, tag.getString(key));
            }
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState setPropertyFromString(BlockState state, Property<T> property, String value) {
        Optional<T> parsed = property.getValue(value);
        return parsed.map(t -> state.setValue(property, t)).orElse(state);
    }
}
