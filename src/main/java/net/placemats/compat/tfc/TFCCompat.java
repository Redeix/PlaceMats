package net.placemats.compat.tfc;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import net.placemats.compat.ModCompat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.Nullable;

public interface TFCCompat {
    TFCCompat INSTANCE = ModCompat.TFC_LOADED ? new TFCCompatImpl() : new NoTFCCompat();

    boolean eatCakeSlice(Player player, BlockState state, int defaultNutrition, float defaultSaturation);

    void applyTrait(ItemStack stack, ResourceLocation traitId);
    void applyTrait(ItemStack stack, Object trait);
    void removeTrait(ItemStack stack, Object trait);
    Object getTrait(ResourceLocation id);
    boolean hasTrait(ItemStack stack, ResourceLocation traitId);
    boolean hasTrait(ItemStack stack, Object trait);
    boolean isRotten(ItemStack stack);
    float getAverageTemperature(Level level, BlockPos pos);
    boolean hasFoodCapability(ItemStack stack);
    void setCraftingInput(List<ItemStack> items);
    void clearCraftingInput();
    void addFoodTooltipInfo(ItemStack stack, List<Component> text);
    ItemStack getStackFromProvider(Object provider, ItemStack input);
    Object readResultFromJson(JsonElement json);
    Object readResultFromNetwork(FriendlyByteBuf buffer);
    void writeResultToNetwork(FriendlyByteBuf buffer, Object provider);
    Block createPlaceMatBlock(Block.Properties properties, boolean cardinal);
    Block createPlaceMatStairsBlock(Block.Properties properties);
    Block createPlaceMatAttachedStairsBlock(Block.Properties properties);
    Block createPlaceMatTableBlock(Block.Properties properties);
    Block createPlaceMatApronTableBlock(Block.Properties properties);
    Block createPlaceMatTallTableBlock(Block.Properties properties);
    Block createPlaceMatApronTallTableBlock(Block.Properties properties);
    Block createPlaceMatTopBlock(Block.Properties properties);
    FluidStack getContainedFluid(ItemStack stack);
    boolean isFluidContainer(ItemStack stack);
    long getCalendarTicks(Level level);
    Component getTimeDelta(Level level, long ticks);
    long getTicksInDay();
    boolean fitsSizeAndWeight(ItemStack stack, @Nullable TFCItemSize maxSize, @Nullable TFCItemWeight maxWeight);
    boolean isIngot(ItemStack stack);
    boolean isDoubleIngot(ItemStack stack);
    boolean isValidIngot(ItemStack stack);
}
