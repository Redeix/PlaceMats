package net.placemats.common.simulation;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;

/**
 * Handles simulated blockstate interactions for placed items on a placemat.
 */
public interface ISimulatedBlockHandler {

    /**
     * Checks whether this handler supports the simulated blockstate.
     * @param state The simulated blockstate.
     */
    boolean supports(BlockState state);

    /**
     * Handles an interaction with the placed item's simulated blockstate.
     * @param placeMat The placemat block entity.
     * @param placedItem The targeted placed item.
     * @param player The interacting player.
     * @param hand The hand used.
     * @param hit Optional block hit result.
     * @return The interaction result.
     */
    InteractionResult interact(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Player player, InteractionHand hand, @Nullable BlockHitResult hit);

    /**
     * Determines whether the original placed item stack should be returned instead of
     * evaluating the simulated blockstate's loot table.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @return True to return the original item stack instead of simulated loot drops.
     */
    default boolean shouldDropOriginalItem(PlaceMatBlockEntity placeMat, PlacedItem item) {
        return false;
    }

    /**
     * Priority for handler resolution. Higher values run first.
     * @return The handler priority.
     */
    default int getPriority() {
        return 0;
    }
}
