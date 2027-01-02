package net.placemats.compat.firmalife;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

import com.eerussianguy.firmalife.common.FLHelpers;
import com.eerussianguy.firmalife.common.blocks.CheeseWheelBlock;
import com.eerussianguy.firmalife.common.util.FoodAge;
import com.eerussianguy.firmalife.config.FLConfig;

import net.dries007.tfc.common.TFCTags;
import net.dries007.tfc.common.capabilities.food.FoodCapability;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.ICalendar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;

import net.placemats.common.blockentity.PlaceMatBlockEntity;
import net.placemats.common.blockentity.PlaceMatBlockEntity.PlacedItem;
import net.placemats.common.simulation.ISimulatedBlockHandler;

/**
 * Simulates knife slicing on any Firmalife {@link CheeseWheelBlock} placed on a placemat.
 */
public class CheeseWheelSimulatedBlockHandler implements ISimulatedBlockHandler {

    private static final int FULL_WHEEL_COUNT = 4;
    private static final @Nullable Field SLICE_FIELD = resolveSliceField();

    private static @Nullable Field resolveSliceField() {
        try {
            Field field = CheeseWheelBlock.class.getDeclaredField("slice");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof CheeseWheelBlock;
    }

    @Override
    public InteractionResult interact(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Player player, InteractionHand hand, @Nullable BlockHitResult hit) {
        Level level = placeMat.getLevel();
        BlockState state = placedItem.getSimulatedState();
        if (level == null || state == null || !(state.getBlock() instanceof CheeseWheelBlock cheeseWheel)) {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        if (!Helpers.isItem(held, TFCTags.Items.KNIVES)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        int count = state.getValue(CheeseWheelBlock.COUNT);
        ItemStack sliceStack = createSliceStack(cheeseWheel, state, placeMat, level, player);
        if (!sliceStack.isEmpty()) {
            FoodCapability.applyTrait(sliceStack, state.getValue(CheeseWheelBlock.AGE).getTrait());
            sliceStack.getCapability(FoodCapability.CAPABILITY).ifPresent(food -> food.setCreationDate(FoodCapability.getRoundedCreationDate()));
            ItemHandlerHelper.giveItemToPlayer(player, sliceStack);
        }

        BlockPos pos = placeMat.getBlockPos();
        SoundType soundType = cheeseWheel.getSoundType(state, level, pos, player);
        Helpers.playSound(level, pos, soundType.getBreakSound());

        if (count > 1) {
            placedItem.setSimulatedState(state.setValue(CheeseWheelBlock.COUNT, count - 1));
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
        return state.hasProperty(CheeseWheelBlock.COUNT) && state.getValue(CheeseWheelBlock.COUNT) == FULL_WHEEL_COUNT;
    }

    @Override
    public boolean canPickup(PlaceMatBlockEntity placeMat, PlacedItem item) {
        return false;
    }

    @Override
    public void onClimateChanged(PlaceMatBlockEntity placeMat, PlacedItem placedItem, boolean valid, boolean isCellar) {
        if (!isCellar) {
            return;
        }
        BlockState state = placedItem.getSimulatedState();
        if (state == null || !(state.getBlock() instanceof CheeseWheelBlock) || !state.hasProperty(CheeseWheelBlock.AGING)) {
            return;
        }
        if (state.getValue(CheeseWheelBlock.AGING) != valid) {
            placedItem.setSimulatedState(state.setValue(CheeseWheelBlock.AGING, valid));
            Level level = placeMat.getLevel();
            if (level != null) {
                placedItem.resetCalendarTick(level);
            }
            placeMat.setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(placeMat.getBlockPos(), placeMat.getBlockState(), placeMat.getBlockState(), 3);
            }
        }
    }

    @Override
    public void tick(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Level level) {
        if (level.isClientSide) {
            return;
        }
        BlockState state = placedItem.getSimulatedState();
        if (state == null || !(state.getBlock() instanceof CheeseWheelBlock)) {
            return;
        }

        boolean climateValid = placeMat.isClimateValid();
        if (state.getValue(CheeseWheelBlock.AGING) != climateValid) {
            placedItem.setSimulatedState(state.setValue(CheeseWheelBlock.AGING, climateValid));
            placedItem.resetCalendarTick(level);
            placeMat.setChanged();
            level.sendBlockUpdated(placeMat.getBlockPos(), placeMat.getBlockState(), placeMat.getBlockState(), 3);
            return;
        }

        FoodAge age = state.getValue(CheeseWheelBlock.AGE);
        if (!state.getValue(CheeseWheelBlock.AGING) || state.getValue(CheeseWheelBlock.COUNT) != FULL_WHEEL_COUNT || age == FoodAge.VINTAGE) {
            placedItem.setLastCalendarTick(Calendars.get(level).getTicks());
            return;
        }

        if (placedItem.getLastCalendarTick() < 0L) {
            placedItem.resetCalendarTick(level);
            placeMat.setChanged();
            level.sendBlockUpdated(placeMat.getBlockPos(), placeMat.getBlockState(), placeMat.getBlockState(), 3);
            return;
        }

        long days = placedItem.getTicksSinceCalendarUpdate(level) / ICalendar.TICKS_IN_DAY;
        if (age == FoodAge.FRESH && days >= FLConfig.SERVER.cheeseAgedDays.get()) {
            placedItem.setSimulatedState(state.setValue(CheeseWheelBlock.AGE, FoodAge.AGED));
            placedItem.resetCalendarTick(level);
            placeMat.setChanged();
            level.sendBlockUpdated(placeMat.getBlockPos(), placeMat.getBlockState(), placeMat.getBlockState(), 3);
        } else if (age == FoodAge.AGED && days >= FLConfig.SERVER.cheeseVintageDays.get()) {
            placedItem.setSimulatedState(state.setValue(CheeseWheelBlock.AGE, FoodAge.VINTAGE));
            placedItem.resetCalendarTick(level);
            placeMat.setChanged();
            level.sendBlockUpdated(placeMat.getBlockPos(), placeMat.getBlockState(), placeMat.getBlockState(), 3);
        }
    }

    @Override
    public void addJadeInfo(PlaceMatBlockEntity placeMat, PlacedItem placedItem, Level level, List<Component> tooltip) {
        BlockState state = placedItem.getSimulatedState();
        if (state == null || !(state.getBlock() instanceof CheeseWheelBlock)) {
            return;
        }
        if (state.getValue(CheeseWheelBlock.AGING) && state.getValue(CheeseWheelBlock.COUNT) == FULL_WHEEL_COUNT) {
            tooltip.add(Component.translatable("firmalife.jade.aging").withStyle(ChatFormatting.GREEN));
            FoodAge age = state.getValue(CheeseWheelBlock.AGE);
            if (age == FoodAge.FRESH || age == FoodAge.AGED) {
                int targetDays = age == FoodAge.FRESH ? FLConfig.SERVER.cheeseAgedDays.get() : FLConfig.SERVER.cheeseVintageDays.get();
                long targetTicks = (long) targetDays * ICalendar.TICKS_IN_DAY;
                long ticksLeft = Math.max(0L, targetTicks - placedItem.getTicksSinceCalendarUpdate(level));
                tooltip.add(Component.translatable("tfc.jade.time_left", Calendars.get(level).getTimeDelta(ticksLeft)));
            }
        } else {
            tooltip.add(Component.translatable("firmalife.jade.not_aging").withStyle(ChatFormatting.DARK_PURPLE));
        }
        tooltip.add(Component.translatable("firmalife.jade.food_age", FLHelpers.translateEnum(state.getValue(CheeseWheelBlock.AGE))));

        if (Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("firmalife.jade.slices", state.getValue(CheeseWheelBlock.COUNT)));
            tooltip.add(Component.translatable("place_mats.tooltip.cheese_slice.0").withStyle(ChatFormatting.WHITE));
            tooltip.add(Component.translatable("place_mats.tooltip.cheese_slice.1").withStyle(ChatFormatting.WHITE));
        } else {
            tooltip.add(Component.translatable("place_mats.tooltip.shift_hint").withStyle(ChatFormatting.YELLOW, ChatFormatting.ITALIC));
        }
    }

    @SuppressWarnings("unchecked")
    private static ItemStack createSliceStack(CheeseWheelBlock cheeseWheel, BlockState state, PlaceMatBlockEntity placeMat, Level level, Player player) {
        if (SLICE_FIELD != null) {
            try {
                Supplier<? extends Item> sliceSupplier = (Supplier<? extends Item>) SLICE_FIELD.get(cheeseWheel);
                if (sliceSupplier != null) {
                    return new ItemStack(sliceSupplier.get());
                }
            } catch (IllegalAccessException ignored) {
                // Fall back to loot table evaluation below.
            }
        }

        if (level instanceof ServerLevel serverLevel) {
            BlockState singleSliceState = state.setValue(CheeseWheelBlock.COUNT, 1);
            LootParams.Builder lootBuilder = new LootParams.Builder(serverLevel)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(placeMat.getBlockPos()))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.THIS_ENTITY, player);
            List<ItemStack> drops = singleSliceState.getDrops(lootBuilder);
            if (!drops.isEmpty()) {
                ItemStack drop = drops.get(0).copy();
                drop.setCount(1);
                return drop;
            }
        }
        return ItemStack.EMPTY;
    }
}
