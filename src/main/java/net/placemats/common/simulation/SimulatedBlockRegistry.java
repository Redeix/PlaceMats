package net.placemats.common.simulation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;
import net.placemats.compat.firmalife.FirmaLifeCompat;

/**
 * Registry for {@link ISimulatedBlockHandler} implementations.
 */
public final class SimulatedBlockRegistry {

    private static final List<ISimulatedBlockHandler> HANDLERS = new ArrayList<>();

    static {
        registerHandler(new CakeSimulatedBlockHandler());
        FirmaLifeCompat.INSTANCE.registerSimulatedHandlers();
    }

    private SimulatedBlockRegistry() {}

    /**
     * Registers a simulated block handler, ordered by descending priority.
     * @param handler The handler to register.
     */
    public static void registerHandler(ISimulatedBlockHandler handler) {
        HANDLERS.add(handler);
        HANDLERS.sort(Comparator.comparingInt(ISimulatedBlockHandler::getPriority).reversed());
    }

    /**
     * Sends an interaction to the first matching handler for the item's simulated state.
     * @param placeMat The placemat block entity.
     * @param placedItem The targeted placed item.
     * @param player The interacting player.
     * @param hand The hand used.
     * @param hit Optional block hit result.
     * @return The interaction result, or PASS if no handler handled it.
     */
    public static InteractionResult interact(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Player player, InteractionHand hand, @Nullable BlockHitResult hit) {
        BlockState state = placedItem.getSimulatedState();
        if (state == null) {
            return InteractionResult.PASS;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                InteractionResult result = handler.interact(placeMat, placedItem, player, hand, hit);
                if (result != InteractionResult.PASS) {
                    return result;
                }
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Checks whether the first matching handler wants the original item stack returned
     * instead of evaluating the simulated blockstate's loot table.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @return True if the original item stack should be returned.
     */
    public static boolean shouldDropOriginalItem(PlaceMatBlockEntity placeMat, PlacedItem item) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return true;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                return handler.shouldDropOriginalItem(placeMat, item);
            }
        }
        return false;
    }

    /**
     * Checks whether the placed item can be extracted via right-click pickup.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @return True if right-click pickup is allowed.
     */
    public static boolean canPickup(PlaceMatBlockEntity placeMat, PlacedItem item) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return true;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                return handler.canPickup(placeMat, item);
            }
        }
        return true;
    }

    /**
     * Notifies the first matching handler of a climate validity change.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @param valid Whether the climate is valid.
     * @param isCellar Whether the climate type is a cellar.
     */
    public static void onClimateChanged(PlaceMatBlockEntity placeMat, PlacedItem item, boolean valid, boolean isCellar) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                handler.onClimateChanged(placeMat, item, valid, isCellar);
                return;
            }
        }
    }

    /**
     * Ticks the first matching handler for the placed item's simulated state.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @param level The level.
     */
    public static void tick(PlaceMatBlockEntity placeMat, PlacedItem item, Level level) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                handler.tick(placeMat, item, level);
                return;
            }
        }
    }

    /**
     * Appends Jade tooltip lines from the first matching handler.
     * @param placeMat The placemat block entity.
     * @param item The placed item.
     * @param level The level.
     * @param tooltip The tooltip line list.
     */
    public static void addJadeInfo(PlaceMatBlockEntity placeMat, PlacedItem item, @Nullable Level level, List<Component> tooltip) {
        if (level == null) {
            return;
        }
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return;
        }
        for (ISimulatedBlockHandler handler : HANDLERS) {
            if (handler.supports(state)) {
                handler.addJadeInfo(placeMat, item, level, tooltip);
                return;
            }
        }
    }
}
