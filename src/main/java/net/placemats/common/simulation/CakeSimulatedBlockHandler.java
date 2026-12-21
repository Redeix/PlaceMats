package net.placemats.common.simulation;

import java.util.Collections;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;
import net.placemats.compat.tfc.TFCCompat;

/**
 * Simulates eating slices from any {@link CakeBlock} or subclass placed on a placemat.
 */
public class CakeSimulatedBlockHandler implements ISimulatedBlockHandler {

    private static final int DEFAULT_NUTRITION = 2;
    private static final float DEFAULT_SATURATION = 0.1F;

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof CakeBlock;
    }

    @Override
    public InteractionResult interact(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Player player, InteractionHand hand, @Nullable BlockHitResult hit) {
        Level level = placeMat.getLevel();
        BlockState state = placedItem.getSimulatedState();
        if (level == null || state == null || !player.canEat(false)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        IntegerProperty bitesProperty = findBitesProperty(state);
        if (bitesProperty == null) {
            return InteractionResult.PASS;
        }

        BlockPos pos = placeMat.getBlockPos();
        player.awardStat(Stats.EAT_CAKE_SLICE);
        if (!TFCCompat.INSTANCE.eatCakeSlice(player, state, DEFAULT_NUTRITION, DEFAULT_SATURATION)) {
            player.getFoodData().eat(DEFAULT_NUTRITION, DEFAULT_SATURATION);
        }
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.EAT, pos);

        int currentBites = state.getValue(bitesProperty);
        int maxBites = Collections.max(bitesProperty.getPossibleValues());
        if (currentBites < maxBites) {
            placedItem.setSimulatedState(state.setValue(bitesProperty, currentBites + 1));
            placeMat.updateTargetHeights();
            placeMat.setChanged();
            level.sendBlockUpdated(pos, placeMat.getBlockState(), placeMat.getBlockState(), 3);
        } else {
            placeMat.removeItem(placedItem);
            level.gameEvent(player, GameEvent.BLOCK_DESTROY, pos);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean shouldDropOriginalItem(PlaceMatBlockEntity placeMat, PlacedItem item) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return true;
        }
        IntegerProperty bitesProperty = findBitesProperty(state);
        return bitesProperty != null && state.getValue(bitesProperty) == 0;
    }

    @Override
    public boolean canPickup(PlaceMatBlockEntity placeMat, PlacedItem item) {
        BlockState state = item.getSimulatedState();
        if (state == null) {
            return true;
        }
        IntegerProperty bitesProperty = findBitesProperty(state);
        return bitesProperty == null || state.getValue(bitesProperty) == 0;
    }

    private static @Nullable IntegerProperty findBitesProperty(BlockState state) {
        if (state.hasProperty(CakeBlock.BITES)) {
            return CakeBlock.BITES;
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty intProp && "bites".equals(property.getName())) {
                return intProp;
            }
        }
        return null;
    }
}
