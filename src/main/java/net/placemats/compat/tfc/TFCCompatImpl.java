package net.placemats.compat.tfc;

import java.util.ArrayList;
import java.util.List;
import net.dries007.tfc.common.blocks.TFCCakeBlock;
import net.dries007.tfc.common.capabilities.Capabilities;
import net.dries007.tfc.common.capabilities.food.FoodCapability;
import net.dries007.tfc.common.capabilities.food.FoodData;
import net.dries007.tfc.common.capabilities.food.FoodHandler;
import net.dries007.tfc.common.capabilities.food.FoodTrait;
import net.dries007.tfc.common.capabilities.food.IFood;
import net.dries007.tfc.common.capabilities.food.Nutrient;
import net.dries007.tfc.common.capabilities.food.TFCFoodData;
import net.dries007.tfc.common.capabilities.size.IItemSize;
import net.dries007.tfc.common.capabilities.size.ItemSizeManager;
import net.dries007.tfc.common.capabilities.size.Size;
import net.dries007.tfc.common.capabilities.size.Weight;
import net.dries007.tfc.common.items.FluidContainerItem;
import net.dries007.tfc.common.recipes.RecipeHelpers;
import net.dries007.tfc.config.TFCConfig;
import net.dries007.tfc.util.Helpers;
import net.dries007.tfc.util.Metal;
import net.dries007.tfc.util.calendar.Calendars;
import net.dries007.tfc.util.calendar.ICalendar;
import net.dries007.tfc.util.climate.Climate;
import net.dries007.tfc.common.recipes.outputs.ItemStackProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.client.gui.screens.Screen;
import net.placemats.common.block.InvisibleMatBlock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TFCCompatImpl implements TFCCompat {

    @Override
    public boolean eatCakeSlice(Player player, BlockState state, int defaultNutrition, float defaultSaturation) {
        if (player.getFoodData() instanceof TFCFoodData foodData) {
            if (state.getBlock() instanceof TFCCakeBlock) {
                foodData.eat(TFCCakeBlock.CAKE_EAT);
            } else {
                foodData.eat(new FoodData(defaultNutrition, 0f, defaultSaturation, 0f, 0f, 0f, 0f, 0f, 0));
            }
            return true;
        }
        return false;
    }

    @Override
    public void applyTrait(ItemStack stack, ResourceLocation traitId) {
        FoodTrait trait = FoodTrait.getTrait(traitId);
        if (trait != null) {
            FoodCapability.applyTrait(stack, trait);
        }
    }

    @Override
    public void applyTrait(ItemStack stack, Object trait) {
        if (trait instanceof FoodTrait foodTrait) {
            FoodCapability.applyTrait(stack, foodTrait);
        }
    }

    @Override
    public void removeTrait(ItemStack stack, Object trait) {
        if (trait instanceof FoodTrait foodTrait) {
            FoodCapability.removeTrait(stack, foodTrait);
        }
    }

    @Override
    public Object getTrait(ResourceLocation id) {
        return FoodTrait.getTrait(id);
    }

    @Override
    public boolean hasTrait(ItemStack stack, ResourceLocation traitId) {
        FoodTrait trait = FoodTrait.getTrait(traitId);
        if (trait != null) {
            return hasTrait(stack, trait);
        }
        return false;
    }

    @Override
    public boolean hasTrait(ItemStack stack, Object trait) {
        if (trait instanceof FoodTrait foodTrait) {
            return stack.getCapability(FoodCapability.CAPABILITY).map(food -> food.getTraits().contains(foodTrait)).orElse(false);
        }
        return false;
    }

    @Override
    public boolean isRotten(ItemStack stack) {
        return stack.getCapability(FoodCapability.CAPABILITY).map(IFood::isRotten).orElse(false);
    }

    @Override
    public float getAverageTemperature(Level level, BlockPos pos) {
        return Climate.getAverageTemperature(level, pos);
    }

    @Override
    public boolean hasFoodCapability(ItemStack stack) {
        return FoodCapability.has(stack);
    }

    @Override
    public void setCraftingInput(List<ItemStack> items) {
        RecipeHelpers.setCraftingInput(new SimulatedCraftingContainer(items));
    }

    @Override
    public void clearCraftingInput() {
        RecipeHelpers.clearCraftingInput();
    }

    @Override
    public void addFoodTooltipInfo(ItemStack stack, List<Component> text) {
        IFood food = FoodCapability.get(stack);
        if (food != null) {
            // Expiration.
            if (Screen.hasAltDown()) {
                if (food.isRotten()) {
                    text.add(Component.translatable("tfc.tooltip.food_rotten").withStyle(ChatFormatting.RED));
                } else {
                    final long rottenDate = food.getRottenDate();
                    if (rottenDate == FoodHandler.NEVER_DECAY_DATE) {
                        if (!food.isTransientNonDecaying()) {
                            text.add(Component.translatable("tfc.tooltip.food_infinite_expiry").withStyle(ChatFormatting.GOLD));
                        }
                    } else {
                        final long rottenCalendarTime = Calendars.CLIENT.ticksToCalendarTicks(rottenDate);
                        final long ticksRemaining = rottenDate - Calendars.CLIENT.getTicks();

                        final MutableComponent expiryTooltip = switch (TFCConfig.CLIENT.foodExpiryTooltipStyle.get()) {
                            case EXPIRY -> Component.translatable("tfc.tooltip.food_expiry_date", ICalendar.getTimeAndDate(rottenCalendarTime, Calendars.CLIENT.getCalendarDaysInMonth()));
                            case TIME_LEFT -> Component.translatable("tfc.tooltip.food_expiry_left", Calendars.CLIENT.getTimeDelta(ticksRemaining));
                            case BOTH -> Component.translatable("tfc.tooltip.food_expiry_date_and_left", ICalendar.getTimeAndDate(rottenCalendarTime, Calendars.CLIENT.getCalendarDaysInMonth()),
                                    Calendars.CLIENT.getTimeDelta(ticksRemaining));
                            default -> null;
                        };
                        if (expiryTooltip != null) {
                            text.add(expiryTooltip.withStyle(ChatFormatting.DARK_GREEN));
                        }
                    }
                }

                // Nutrition.
                text.add(Component.translatable("tfc.tooltip.nutrition").withStyle(ChatFormatting.GRAY));

                boolean any = false;
                if (!food.isRotten()) {
                    final FoodData data = food.getData();

                    float saturation = data.saturation();
                    if (saturation > 0) {
                        text.add(Component.translatable("tfc.tooltip.nutrition_saturation", String.format("%d", (int) (saturation * 5))).withStyle(ChatFormatting.GRAY));
                        any = true;
                    }
                    int water = (int) data.water();
                    if (water > 0) {
                        text.add(Component.translatable("tfc.tooltip.nutrition_water", String.format("%d", water)).withStyle(ChatFormatting.GRAY));
                        any = true;
                    }

                    for (Nutrient nutrient : Nutrient.VALUES) {
                        float value = data.nutrient(nutrient);
                        if (value > 0) {
                            text.add(Component.literal(" - ")
                                    .append(Helpers.translateEnum(nutrient))
                                    .append(": " + String.format("%.1f", value))
                                    .withStyle(nutrient.getColor()));
                            any = true;
                        }
                    }
                }
                if (!any) {
                    text.add(Component.translatable("tfc.tooltip.nutrition_none").withStyle(ChatFormatting.GRAY));
                }
            }

            // Add info for each trait.
            for (FoodTrait trait : food.getTraits()) {
                trait.addTooltipInfo(stack, text);
            }
        }
    }

    @Override
    public ItemStack getStackFromProvider(Object provider, ItemStack input) {
        if (provider instanceof ItemStackProvider stackProvider) {
            return stackProvider.getStack(input);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public Object readResultFromJson(JsonElement json) {
        if (json.isJsonObject()) {
            return ItemStackProvider.fromJson(json.getAsJsonObject());
        } else {
            JsonObject obj = new JsonObject();
            obj.addProperty("stack", json.getAsString());
            return ItemStackProvider.fromJson(obj);
        }
    }

    @Override
    public Object readResultFromNetwork(FriendlyByteBuf buffer) {
        return ItemStackProvider.fromNetwork(buffer);
    }

    @Override
    public void writeResultToNetwork(FriendlyByteBuf buffer, Object provider) {
        if (provider instanceof ItemStackProvider stackProvider) {
            stackProvider.toNetwork(buffer);
        }
    }

    @Override
    public Block createPlaceMatBlock(Block.Properties properties, boolean cardinal) {
        return cardinal ? new TFCPlaceMatBlock.Cardinal(properties) : new TFCPlaceMatBlock(properties);
    }

    @Override
    public Block createPlaceMatStairsBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.Stairs(properties);
    }

    @Override
    public Block createPlaceMatAttachedStairsBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.AttachedStairs(properties);
    }

    @Override
    public Block createPlaceMatTableBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.Table(properties);
    }

    @Override
    public Block createPlaceMatApronTableBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.ApronTable(properties);
    }

    @Override
    public Block createPlaceMatTallTableBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.TallTable(properties);
    }

    @Override
    public Block createPlaceMatApronTallTableBlock(Block.Properties properties) {
        return new TFCPlaceMatBlock.ApronTallTable(properties);
    }

    @Override
    public Block createPlaceMatTopBlock(Block.Properties properties) {
        return new InvisibleMatBlock(properties);
    }

    @Override
    public FluidStack getContainedFluid(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return FluidStack.EMPTY;
        if (stack.hasTag() && stack.getTag() != null) {
            if (stack.getTag().contains("fluid", 10)) {
                FluidStack fromNbt = FluidStack.loadFluidStackFromNBT(stack.getTag().getCompound("fluid"));
                if (!fromNbt.isEmpty()) return fromNbt;
            } else if (stack.getTag().contains("Fluid", 10)) {
                FluidStack fromNbt = FluidStack.loadFluidStackFromNBT(stack.getTag().getCompound("Fluid"));
                if (!fromNbt.isEmpty()) return fromNbt;
            }
        }
        ItemStack single = stack.getCount() == 1 ? stack : stack.copyWithCount(1);
        IFluidHandler handler = Helpers.getCapability(single, Capabilities.FLUID_ITEM);
        if (handler != null) {
            for (int i = 0; i < handler.getTanks(); i++) {
                FluidStack fluid = handler.getFluidInTank(i);
                if (!fluid.isEmpty()) return fluid;
            }
        }
        IFluidHandler fluidHandler = Helpers.getCapability(single, Capabilities.FLUID);
        if (fluidHandler != null) {
            for (int i = 0; i < fluidHandler.getTanks(); i++) {
                FluidStack fluid = fluidHandler.getFluidInTank(i);
                if (!fluid.isEmpty()) return fluid;
            }
        }
        return FluidStack.EMPTY;
    }

    @Override
    public boolean isFluidContainer(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.getItem() instanceof FluidContainerItem) {
            return true;
        }
        ItemStack single = stack.getCount() == 1 ? stack : stack.copyWithCount(1);
        return Helpers.getCapability(single, Capabilities.FLUID_ITEM) != null
            || Helpers.getCapability(single, Capabilities.FLUID) != null;
    }

    @Override
    public long getCalendarTicks(Level level) {
        return Calendars.get(level).getTicks();
    }

    @Override
    public Component getTimeDelta(Level level, long ticks) {
        return Calendars.get(level).getTimeDelta(ticks);
    }

    @Override
    public long getTicksInDay() {
        return ICalendar.TICKS_IN_DAY;
    }

    @Override
    public boolean fitsSizeAndWeight(ItemStack stack, @Nullable TFCItemSize maxSize, @Nullable TFCItemWeight maxWeight) {
        if (stack.isEmpty() || (maxSize == null && maxWeight == null)) {
            return true;
        }
        IItemSize itemSize = ItemSizeManager.get(stack);
        if (maxSize != null) {
            Size tfcMaxSize = Size.valueOf(maxSize.ordinal());
            if (!itemSize.getSize(stack).isEqualOrSmallerThan(tfcMaxSize)) {
                return false;
            }
        }
        if (maxWeight != null) {
            Weight tfcMaxWeight = Weight.valueOf(maxWeight.ordinal());
            return itemSize.getWeight(stack).ordinal() <= tfcMaxWeight.ordinal();
        }
        return true;
    }

    @Override
    public boolean isIngot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        TagKey<Item> ingotPileTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tfc", "pileable_ingots"));
        return stack.is(ingotPileTag);
    }

    @Override
    public boolean isDoubleIngot(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        TagKey<Item> doubleIngotPileTag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("tfc", "pileable_double_ingots"));
        return stack.is(doubleIngotPileTag);
    }

    @Override
    public boolean isValidIngot(ItemStack stack) {
        return stack != null && !stack.isEmpty() && Metal.getFromIngot(stack) != null;
    }

    private static class SimulatedCraftingContainer implements CraftingContainer {
        private final List<ItemStack> _items = new ArrayList<>();

        public SimulatedCraftingContainer(List<ItemStack> items) {
            for (ItemStack itemStack : items) {
                if (itemStack.isEmpty()) {
                    _items.add(ItemStack.EMPTY);
                } else {
                    for (int i = 0; i < itemStack.getCount(); i++) {
                        _items.add(itemStack.copyWithCount(1));
                    }
                }
            }
        }

        @Override public int getContainerSize() { return _items.size(); }
        @Override public boolean isEmpty() { return _items.isEmpty(); }
        @Override public @NotNull ItemStack getItem(int pSlot) { return pSlot >= _items.size() ? ItemStack.EMPTY : _items.get(pSlot); }
        @Override public @NotNull ItemStack removeItem(int pSlot, int pAmount) { return pSlot >= _items.size() ? ItemStack.EMPTY : _items.get(pSlot); }
        @Override public @NotNull ItemStack removeItemNoUpdate(int pSlot) { return ItemStack.EMPTY; }
        @Override public void setItem(int pSlot, @NotNull ItemStack pStack) {}
        @Override public void setChanged() {}
        @Override public boolean stillValid(@NotNull Player pPlayer) { return false; }
        @Override public void clearContent() {}
        @Override public void fillStackedContents(@NotNull StackedContents pContents) {}
        @Override public int getWidth() { return 1; }
        @Override public int getHeight() { return 1; }
        @Override public @NotNull List<ItemStack> getItems() { return _items; }
    }
}
