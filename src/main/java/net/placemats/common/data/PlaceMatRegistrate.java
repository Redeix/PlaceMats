package net.placemats.common.data;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.builders.BlockEntityBuilder;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.RegistryEntry;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.placemats.common.block.PlaceMatApronTableBlock;
import net.placemats.common.block.PlaceMatApronTallTableBlock;
import net.placemats.common.block.PlaceMatAttachedStairsBlock;
import net.placemats.common.block.PlaceMatBlock;
import net.placemats.common.block.PlaceMatCardinalBlock;
import net.placemats.common.block.PlaceMatStairsBlock;
import net.placemats.common.block.PlaceMatTableBlock;
import net.placemats.common.block.PlaceMatTallTableBlock;
import net.placemats.common.block.InvisibleMatBlock;
import net.placemats.compat.tfc.TFCCompat;

@SuppressWarnings("unused")
public class PlaceMatRegistrate extends AbstractRegistrate<PlaceMatRegistrate> {

    protected PlaceMatRegistrate(String modid) {
        super(modid);
    }

    public static PlaceMatRegistrate create(String modid) {
        return new PlaceMatRegistrate(modid);
    }

    public void register(IEventBus bus) {
        registerEventListeners(bus);
    }

    public <T> boolean isInCreativeTab(RegistryEntry<T> entry, RegistryEntry<CreativeModeTab> tab) {
        return isInCreativeTab(entry, tab.getKey());
    }

    public <T> boolean isInCreativeTab(RegistryEntry<T> entry, ResourceKey<CreativeModeTab> tab) {
        return false;
    }

    public <T extends Block> BlockBuilder<T, PlaceMatRegistrate> block(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(this, name, factory);
    }

    public <T extends Item> ItemBuilder<T, PlaceMatRegistrate> item(String name, NonNullFunction<Item.Properties, T> factory) {
        return item(this, name, factory);
    }

    public <T extends BlockEntity> BlockEntityBuilder<T, PlaceMatRegistrate> blockEntity(String name, BlockEntityBuilder.BlockEntityFactory<T> factory) {
        return blockEntity(this, name, factory);
    }

    public <T extends PlaceMatBlock> BlockBuilder<T, PlaceMatRegistrate> placeMatBlock(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(name, factory);
    }

    public BlockBuilder<PlaceMatBlock, PlaceMatRegistrate> placeMat(String name) {
        return placeMatBlock(name, p -> (PlaceMatBlock) TFCCompat.INSTANCE.createPlaceMatBlock(p, false));
    }

    public BlockBuilder<PlaceMatCardinalBlock, PlaceMatRegistrate> storageRack(String name, boolean cardinal) {
        return placeMatBlock(name, p -> (PlaceMatCardinalBlock) TFCCompat.INSTANCE.createPlaceMatBlock(p, cardinal));
    }

    public BlockBuilder<PlaceMatStairsBlock, PlaceMatRegistrate> ornateShelf(String name) {
        return placeMatBlock(name, p -> (PlaceMatStairsBlock) TFCCompat.INSTANCE.createPlaceMatStairsBlock(p));
    }
    public BlockBuilder<PlaceMatStairsBlock, PlaceMatRegistrate> ornateDoubleShelf(String name) {
        return placeMatBlock(name, p -> (PlaceMatStairsBlock) TFCCompat.INSTANCE.createPlaceMatStairsBlock(p));
    }

    public BlockBuilder<PlaceMatAttachedStairsBlock, PlaceMatRegistrate> floatingShelf(String name) {
        return placeMatBlock(name, p -> (PlaceMatAttachedStairsBlock) TFCCompat.INSTANCE.createPlaceMatAttachedStairsBlock(p));
    }

    public <T extends PlaceMatTableBlock> BlockBuilder<T, PlaceMatRegistrate> table(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(name, factory);
    }

    public BlockBuilder<PlaceMatTableBlock, PlaceMatRegistrate> table(String name) {
        return placeMatBlock(name, p -> (PlaceMatTableBlock) TFCCompat.INSTANCE.createPlaceMatTableBlock(p));
    }

    public BlockBuilder<PlaceMatTableBlock, PlaceMatRegistrate> coffeeTable(String name) {
        return table(name);
    }

    public <T extends PlaceMatApronTableBlock> BlockBuilder<T, PlaceMatRegistrate> apronTable(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(name, factory);
    }

    public BlockBuilder<PlaceMatApronTableBlock, PlaceMatRegistrate> apronTable(String name) {
        return placeMatBlock(name, p -> (PlaceMatApronTableBlock) TFCCompat.INSTANCE.createPlaceMatApronTableBlock(p));
    }

    public BlockBuilder<InvisibleMatBlock, PlaceMatRegistrate> invisibleMat(String name) {
        return placeMatBlock(name, p -> (InvisibleMatBlock) TFCCompat.INSTANCE.createPlaceMatTopBlock(p));
    }

    public <T extends PlaceMatTallTableBlock> BlockBuilder<T, PlaceMatRegistrate> tallTable(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(name, factory);
    }

    public BlockBuilder<PlaceMatTallTableBlock, PlaceMatRegistrate> tallTable(String name) {
        return placeMatBlock(name, p -> (PlaceMatTallTableBlock) TFCCompat.INSTANCE.createPlaceMatTallTableBlock(p));
    }

    public <T extends PlaceMatApronTallTableBlock> BlockBuilder<T, PlaceMatRegistrate> apronTallTable(String name, NonNullFunction<BlockBehaviour.Properties, T> factory) {
        return block(name, factory);
    }

    public BlockBuilder<PlaceMatApronTallTableBlock, PlaceMatRegistrate> apronTallTable(String name) {
        return placeMatBlock(name, p -> (PlaceMatApronTallTableBlock) TFCCompat.INSTANCE.createPlaceMatApronTallTableBlock(p));
    }
}
