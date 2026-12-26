package net.placemats.compat.tfc;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.google.gson.JsonElement;
import net.minecraftforge.fluids.FluidStack;
import net.placemats.common.block.PlaceMatApronTableBlock;
import net.placemats.common.block.PlaceMatApronTallTableBlock;
import net.placemats.common.block.PlaceMatAttachedStairsBlock;
import net.placemats.common.block.PlaceMatBlock;
import net.placemats.common.block.PlaceMatCardinalBlock;
import net.placemats.common.block.PlaceMatStairsBlock;
import net.placemats.common.block.PlaceMatTableBlock;
import net.placemats.common.block.PlaceMatTallTableBlock;
import net.placemats.common.block.InvisibleMatBlock;
import org.jetbrains.annotations.Nullable;

public class NoTFCCompat implements TFCCompat {
    @Override public boolean eatCakeSlice(Player player, BlockState state, int defaultNutrition, float defaultSaturation) { return false; }
    @Override public void applyTrait(ItemStack stack, ResourceLocation traitId) {}
    @Override public void applyTrait(ItemStack stack, Object trait) {}
    @Override public void removeTrait(ItemStack stack, Object trait) {}
    @Override public Object getTrait(ResourceLocation id) { return null; }
    @Override public boolean hasTrait(ItemStack stack, ResourceLocation traitId) { return false; }
    @Override public boolean hasTrait(ItemStack stack, Object trait) { return false; }
    @Override public boolean isRotten(ItemStack stack) { return false; }
    @Override public float getAverageTemperature(Level level, BlockPos pos) { return 0; }
    @Override public boolean hasFoodCapability(ItemStack stack) { return false; }
    @Override public void setCraftingInput(List<ItemStack> items) {}
    @Override public void clearCraftingInput() {}
    @Override public void addFoodTooltipInfo(ItemStack stack, List<Component> text) {}
    @Override public ItemStack getStackFromProvider(Object provider, ItemStack input) { return ItemStack.EMPTY; }
    @Override public Object readResultFromJson(JsonElement json) { return null; }
    @Override public Object readResultFromNetwork(FriendlyByteBuf buffer) { return null; }
    @Override public void writeResultToNetwork(FriendlyByteBuf buffer, Object provider) {}
    @Override public Block createPlaceMatBlock(Block.Properties properties, boolean cardinal) {
        return cardinal ? new PlaceMatCardinalBlock(properties) : new PlaceMatBlock(properties);
    }
    @Override public Block createPlaceMatStairsBlock(Block.Properties properties) {
        return new PlaceMatStairsBlock(properties);
    }
    @Override public Block createPlaceMatAttachedStairsBlock(Block.Properties properties) {
        return new PlaceMatAttachedStairsBlock(properties);
    }
    @Override public Block createPlaceMatTableBlock(Block.Properties properties) {
        return new PlaceMatTableBlock(properties);
    }
    @Override public Block createPlaceMatApronTableBlock(Block.Properties properties) {
        return new PlaceMatApronTableBlock(properties);
    }
    @Override public Block createPlaceMatTallTableBlock(Block.Properties properties) {
        return new PlaceMatTallTableBlock(properties);
    }
    @Override public Block createPlaceMatApronTallTableBlock(Block.Properties properties) {
        return new PlaceMatApronTallTableBlock(properties);
    }
    @Override public Block createPlaceMatTopBlock(Block.Properties properties) {
        return new InvisibleMatBlock(properties);
    }
    @Override public FluidStack getContainedFluid(ItemStack stack) {
        return FluidStack.EMPTY;
    }
    @Override public boolean isFluidContainer(ItemStack stack) {
        return false;
    }
    @Override public long getCalendarTicks(Level level) {
        return 0L;
    }
    @Override public Component getTimeDelta(Level level, long ticks) {
        return Component.empty();
    }
    @Override public long getTicksInDay() {
        return 24000L;
    }
    @Override public boolean fitsSizeAndWeight(ItemStack stack, @Nullable TFCItemSize maxSize, @Nullable TFCItemWeight maxWeight) {
        return true;
    }
    @Override public boolean isIngot(ItemStack stack) {
        return false;
    }
    @Override public boolean isDoubleIngot(ItemStack stack) {
        return false;
    }
    @Override public boolean isValidIngot(ItemStack stack) {
        return false;
    }
}
