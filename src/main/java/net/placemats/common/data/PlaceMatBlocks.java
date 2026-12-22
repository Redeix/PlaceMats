package net.placemats.common.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.placemats.PlaceMatMain;
import net.placemats.common.block.*;
import net.placemats.common.sound.PlaceMatSoundTypes;
import net.placemats.compat.tfc.TFCCompat;

import static net.minecraft.world.level.block.Block.box;
import static net.placemats.common.data.resource.RegistryHelpers.*;

@SuppressWarnings({ "unused" })
public final class PlaceMatBlocks {

    // Storage Rack
    public static final BlockEntry<PlaceMatCardinalBlock> STORAGE_RACK = PlaceMatRegistries.REGISTRATE.storageRack("storage_rack", true)
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .onRegister(block -> {
            block.containerSize(18);
            block.disableZoneRotation();
            block.addRange(basicPlacementRange(box(0, 0, 0, 16, 7, 16), 7 / 16F));
            block.addRange(basicPlacementRange(box(0, 8, 0, 16, 15, 16), 15 / 16F));
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_bar")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.bars")
                )
            );
        })
        .blockstate((ctx, prov) -> {
            var model = prov.models().withExistingParent(ctx.getName(), prov.modLoc("block/storage_rack_parent"))
                    .texture("0", prov.modLoc("block/storage_rack_base"));
            prov.horizontalBlock(ctx.getEntry(), model);
        })
        .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.STORAGE_RACKS, PlaceMatTags.Blocks.DOUBLE_SHELVES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.STORAGE_RACKS, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DOUBLE_SHELVES, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
        .build()
        .register();

    // Ornate Shelf
    public static final BlockEntry<PlaceMatAttachedStairsBlock> ORNATE_SHELF = PlaceMatRegistries.REGISTRATE.floatingShelf("ornate_shelf")
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .blockstate(attachedStairsBlockState(
            List.of(
                new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/storage_rack_base"))),
            "ornate_shelf"
        ))
        .onRegister(block -> {
            block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
            block.containerSize(18);
            block.disableZoneRotation();
            block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/ornate_bracket_side")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.brackets")
                )
            );
            block.previewYOffset(-28.0f);
        })
        .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.ORNATE_SHELVES, PlaceMatTags.Blocks.SINGLE_SHELVES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.ORNATE_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.SINGLE_SHELVES, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
        .build()
        .register();

    // Floating Shelf
    public static final BlockEntry<PlaceMatAttachedStairsBlock> FLOATING_SHELF = PlaceMatRegistries.REGISTRATE.floatingShelf("floating_shelf")
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .blockstate(attachedStairsBlockState(
            List.of(
                new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/storage_rack_base")),
                new TextureConfig("1", ResourceLocation.fromNamespaceAndPath("minecraft","block/smooth_stone"))),
            "floating_shelf"
        ))
        .onRegister(block -> {
            block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
            block.containerSize(18);
            block.disableZoneRotation();
            block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath("minecraft","block/smooth_stone")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.brackets")
                )
            );
            block.previewYOffset(-18.0f);
        })
        .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.FLOATING_SHELVES, PlaceMatTags.Blocks.SINGLE_SHELVES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.FLOATING_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.SINGLE_SHELVES, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
        .build()
        .register();

    // Ornate Double Shelf
    public static final BlockEntry<PlaceMatAttachedStairsBlock> ORNATE_DOUBLE_SHELF = PlaceMatRegistries.REGISTRATE.floatingShelf("ornate_double_shelf")
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .blockstate(attachedStairsBlockState(
            List.of(
                new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/storage_rack_base"))),
            "ornate_double_shelf"
        ))
        .onRegister(block -> {
            block.containerSize(18);
            stairsShelvesShapes().accept(block);
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/ornate_bracket_side")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.brackets")
                )
            );
            block.previewYOffset(-5.0f);
        })
        .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.ORNATE_DOUBLE_SHELVES, PlaceMatTags.Blocks.DOUBLE_SHELVES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.ORNATE_DOUBLE_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DOUBLE_SHELVES, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
        .build()
        .register();

    // Coffee Table
    public static final BlockEntry<PlaceMatTableBlock> COFFEE_TABLE = PlaceMatRegistries.REGISTRATE.coffeeTable("coffee_table")
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .blockstate(tableBlockState(
            List.of(
                new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_bar"))),
            "coffee_table"
        ))
        .onRegister(block -> {
            block.containerSize(18);
            block.disableZoneRotation();
            block.boundingBox(Block.box(0, 0, 0, 16, 8, 16));
            block.collisionShape(Block.box(0, 7, 0, 16, 8, 16));
            block.dynamicItemShape();
            block.addRange(basicPlacementRange(Block.box(0, 8, 0, 16, 16, 16), 16 / 16F));
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_bar")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.legs")
                )
            );
            block.previewYOffset(-5.0f);
            block.previewItemModel();
        })
        .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.COFFEE_TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.COFFEE_TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
        .build()
        .register();

    // Fluted Coffee Table
    public static final BlockEntry<PlaceMatTableBlock> COFFEE_TABLE_FLUTED = PlaceMatRegistries.REGISTRATE.coffeeTable("coffee_table_fluted")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Coffee Table [Fluted]")
            .blockstate(tableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")),
                            new TextureConfig("2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1"))),
                    "coffee_table_fluted"
            ))
            .onRegister(block -> {
                block.containerSize(18);
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 8, 16));
                block.collisionShape(Block.box(0, 7, 0, 16, 8, 16));
                block.dynamicItemShape();
                block.addRange(basicPlacementRange(Block.box(0, 8, 0, 16, 16, 16), 16 / 16F));
                block.dynamicBlock(3,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"),
                                "2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs"),
                                2, Component.translatable("gui.place_mats.cabinet_maker.key.trim")
                        )
                );
                block.previewYOffset(-5.0f);
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.COFFEE_TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.COFFEE_TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Modern Coffee Table
    public static final BlockEntry<PlaceMatTableBlock> COFFEE_TABLE_MODERN = PlaceMatRegistries.REGISTRATE.coffeeTable("coffee_table_modern")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Coffee Table [Modern]")
            .blockstate(tableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"))),
                    "coffee_table_modern"
            ))
            .onRegister(block -> {
                block.containerSize(18);
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 8, 16));
                block.collisionShape(Block.box(0, 6, 0, 16, 8, 16));
                block.dynamicItemShape();
                block.addRange(basicPlacementRange(Block.box(0, 8, 0, 16, 16, 16), 16 / 16F));
                block.dynamicBlock(2,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs")
                        )
                );
                block.previewYOffset(-5.0f);
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.COFFEE_TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.COFFEE_TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Apron Coffee Table
    public static final BlockEntry<PlaceMatApronTableBlock> COFFEE_TABLE_APRON = PlaceMatRegistries.REGISTRATE.apronTable("coffee_table_apron")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Coffee Table [Apron]")
            .blockstate(apronTableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")),
                            new TextureConfig("2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1"))),
                    "coffee_table_apron"
            ))
            .onRegister(block -> {
                block.containerSize(18);
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 8, 16));
                block.collisionShape(Block.box(0, 5, 0, 16, 8, 16));
                block.dynamicItemShape();
                block.addRange(basicPlacementRange(Block.box(0, 8, 0, 16, 16, 16), 16 / 16F));
                block.dynamicBlock(3,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"),
                                "2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs"),
                                2, Component.translatable("gui.place_mats.cabinet_maker.key.trim")
                        )
                );
                block.previewYOffset(-5.0f);
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.COFFEE_TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.COFFEE_TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Invisible Placement Range
    public static final BlockEntry<InvisibleMatBlock> INVIS_PLACE_MAT = PlaceMatRegistries.REGISTRATE.invisibleMat("place_mat")
            .properties(p -> p.sound(PlaceMatSoundTypes.SILENT).pushReaction(PushReaction.BLOCK).noParticlesOnBreak().strength(Integer.MAX_VALUE, Integer.MAX_VALUE).noOcclusion().isViewBlocking((state, level, pos) -> false).noLootTable())
            .onRegister(block -> {
                block.containerSize(18);
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 16, 16));
                block.collisionShape(Shapes.empty());
                block.dynamicItemShape();
                block.addRange(basicPlacementRange(Block.box(0, 0, 0, 16, 16, 16), 16 / 16F));
            })
            .blockstate((ctx, prov) -> prov.simpleBlock(ctx.getEntry(), prov.models().getBuilder(ctx.getName())))
            .tag(PlaceMatTags.Blocks.PLACE_MATS)
            .register();

    // Apron Dining Table
    public static final BlockEntry<PlaceMatApronTallTableBlock> DINING_TABLE_APRON = PlaceMatRegistries.REGISTRATE.apronTallTable("dining_table_apron")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Dining Table [Apron]")
            .blockstate(apronTableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")),
                            new TextureConfig("2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1"))),
                    "dining_table_apron"
            ))
            .onRegister(block -> {
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 16, 16));
                block.collisionShape(Block.box(0, 12, 0, 16, 16, 16));
                block.dynamicBlock(3,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"),
                                "2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs"),
                                2, Component.translatable("gui.place_mats.cabinet_maker.key.trim")
                        )
                );
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TALL_TABLES, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TALL_TABLES, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Cloth Dining Table
    public static final BlockEntry<PlaceMatApronTallTableBlock> DINING_TABLE_CLOTH = PlaceMatRegistries.REGISTRATE.apronTallTable("dining_table_cloth")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Dining Table [Cloth]")
            .blockstate(apronTableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")),
                            new TextureConfig("2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1")),
                            new TextureConfig("3", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_2"))),
                    "dining_table_cloth"
            ))
            .onRegister(block -> {
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 16, 16));
                block.collisionShape(Block.box(0, 12, 0, 16, 16, 16));
                block.dynamicBlock(4,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"),
                                "2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1"),
                                "3", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_2")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs"),
                                2, Component.translatable("gui.place_mats.cabinet_maker.key.trim"),
                                3, Component.translatable("gui.place_mats.cabinet_maker.key.cloth")
                        )
                );
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TALL_TABLES, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TALL_TABLES, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Panel Dining Table
    public static final BlockEntry<PlaceMatApronTallTableBlock> DINING_TABLE_PANEL = PlaceMatRegistries.REGISTRATE.apronTallTable("dining_table_panel")
            .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
            .lang("Dining Table [Panel]")
            .blockstate(apronTableBlockState(
                    List.of(
                            new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base")),
                            new TextureConfig("1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg")),
                            new TextureConfig("2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1"))),
                    "dining_table_panel"
            ))
            .onRegister(block -> {
                block.disableZoneRotation();
                block.boundingBox(Block.box(0, 0, 0, 16, 16, 16));
                block.collisionShape(Block.box(0, 12, 0, 16, 16, 16));
                block.dynamicBlock(3,
                        Map.of(
                                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_fluted_leg"),
                                "2", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base_1")
                        ),
                        Map.of(
                                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                                1, Component.translatable("gui.place_mats.cabinet_maker.key.legs"),
                                2, Component.translatable("gui.place_mats.cabinet_maker.key.trim")
                        )
                );
                block.previewItemModel();
            })
            .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.TALL_TABLES, PlaceMatTags.Blocks.TABLES, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
            .loot(RegistrateBlockLootTables::dropSelf)
            .item()
            .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.TALL_TABLES, PlaceMatTags.Items.TABLES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
            .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
            .build()
            .register();

    // Dynamic Materials Seat
    /*
    Example Seat Block:

    public static final BlockEntry<PlaceMatAttachedStairsBlock> FLOATING_SEAT_TEST = PlaceMatRegistries.REGISTRATE.floatingShelf("floating_seat_test")
        .properties(p -> p.sound(SoundType.STONE).strength(2.0f).noOcclusion().isViewBlocking((state, level, pos) -> false))
        .blockstate(attachedStairsBlockState(
            List.of(
                new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/storage_rack_base")),
                new TextureConfig("1", ResourceLocation.fromNamespaceAndPath("minecraft","block/smooth_stone"))),
            "floating_shelf"
        ))
        .onRegister(block -> {
            block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
            block.disableZoneRotation();
            block.addRange(chairPlacementRange(box(0, 0, 0, 8, 4, 16)));
            block.addRange(chairPlacementRange(box(8, 0, 0, 16, 4, 16)));
            block.boundingBox(box(0, 0, 0, 16, 4, 16));
            block.dynamicBlock(2,
                Map.of(
                    "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                    "1", ResourceLocation.fromNamespaceAndPath("minecraft","block/smooth_stone")
                ),
                Map.of(
                    0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                    1, Component.translatable("gui.place_mats.cabinet_maker.key.brackets")
                )
            );
            block.previewYOffset(-18.0f);
        })
        .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.DYNAMIC_MATERIALS)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .tag(PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DYNAMIC_MATERIALS)
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
        .build()
        .register();
    */

    // Cabinetmaker's Table
    public static final BlockEntry<CabinetMakerTableBlock> CABINETMAKER_TABLE = PlaceMatRegistries.REGISTRATE.block("cabinetmaker_table", CabinetMakerTableBlock::new)
        .properties(WOOD_PROPERTIES)
        .lang("Cabinetmaker's Table")
        .blockstate((ctx, prov) -> {
            var model = prov.models().withExistingParent(ctx.getName(), prov.modLoc("block/cabinetmaker_table_parent"));
            prov.horizontalBlock(ctx.getEntry(), model);
        })
        .tag(BlockTags.MINEABLE_WITH_AXE)
        .loot(RegistrateBlockLootTables::dropSelf)
        .item()
        .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
        .build()
        .register();

    /*
    TODO: I'll have to figure out what I want to do with wood variants later.
    public static final List<BlockEntry<PlaceMatCardinalBlock>> WOOD_STORAGE_RACKS = registerWoodStorageRacks();
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> WOOD_ORNATE_SHELVES = registerWoodOrnateShelves();
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> ORNATE_SHELVES = WOOD_ORNATE_SHELVES;
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> WOOD_FLOATING_SHELVES = registerWoodFloatingShelves();
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> FLOATING_SHELVES = WOOD_FLOATING_SHELVES;
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> WOOD_ORNATE_DOUBLE_SHELVES = registerWoodOrnateDoubleShelves();
    public static final List<BlockEntry<PlaceMatAttachedStairsBlock>> ORNATE_DOUBLE_SHELVES = WOOD_ORNATE_DOUBLE_SHELVES;
    */

    public static void init() {
    }

    private static List<BlockEntry<PlaceMatCardinalBlock>> registerWoodStorageRacks() {
        List<BlockEntry<PlaceMatCardinalBlock>> list = new ArrayList<>();

        WoodType.values().forEach(woodType -> {
            String type = "storage_rack";
            String name = woodType.name() + "_" + type;

            BlockEntry<PlaceMatCardinalBlock> blockReg = PlaceMatRegistries.REGISTRATE.storageRack(name, true)
                .properties(WOOD_PROPERTIES)
                .onRegister(block -> {
                    block.containerSize(10);
                    block.disableZoneRotation();
                    block.addRange(basicPlacementRange(box(0, 0, 0, 16, 7, 16), 7 / 16F));
                    block.addRange(basicPlacementRange(box(0, 8, 0, 16, 15, 16), 15 / 16F));
                })
                .blockstate(basicWoodBlockState(woodType, "smooth_shelf", type))
                .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.STORAGE_RACKS, PlaceMatTags.Blocks.DOUBLE_SHELVES)
                .loot(RegistrateBlockLootTables::dropSelf)
                .item()
                .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.STORAGE_RACKS, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DOUBLE_SHELVES)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
                .build()
                .register();

            list.add(blockReg);
        });

        return list;
    }

    private static List<BlockEntry<PlaceMatAttachedStairsBlock>> registerWoodOrnateShelves() {
        List<BlockEntry<PlaceMatAttachedStairsBlock>> list = new ArrayList<>();

        WoodType.values().forEach(woodType -> {
            String type = "ornate_shelf";
            String name = woodType.name() + "_" + type;

            BlockEntry<PlaceMatAttachedStairsBlock> blockReg = PlaceMatRegistries.REGISTRATE.floatingShelf(name)
                .properties(WOOD_PROPERTIES)
                .blockstate(attachedStairsBlockState(
                    List.of(
                        new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/" + woodType.name() + "_shelf"))),
                    type
                ))
                .onRegister(block -> {
                    block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
                    block.containerSize(10);
                    block.disableZoneRotation();
                    block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
                })
                .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.ORNATE_SHELVES, PlaceMatTags.Blocks.SINGLE_SHELVES)
                .loot(RegistrateBlockLootTables::dropSelf)
                .item()
                .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.ORNATE_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.SINGLE_SHELVES)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
                .build()
                .register();

            list.add(blockReg);
        });

        return list;
    }

    private static List<BlockEntry<PlaceMatAttachedStairsBlock>> registerWoodFloatingShelves() {
        List<BlockEntry<PlaceMatAttachedStairsBlock>> list = new ArrayList<>();

        WoodType.values().forEach(woodType -> {
            String type = "floating_shelf";
            String name = woodType.name() + "_" + type;
            ResourceLocation strippedLog = getStrippedLogTexture(woodType);

            BlockEntry<PlaceMatAttachedStairsBlock> blockReg = PlaceMatRegistries.REGISTRATE.floatingShelf(name)
                .properties(WOOD_PROPERTIES)
                .blockstate(attachedStairsBlockState(
                    List.of(
                        new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/" + woodType.name() + "_shelf")),
                        new TextureConfig("1", strippedLog)),
                    type
                ))
                .onRegister(block -> {
                    block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
                    block.containerSize(10);
                    block.disableZoneRotation();
                    block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
                })
                .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.FLOATING_SHELVES, PlaceMatTags.Blocks.SINGLE_SHELVES)
                .loot(RegistrateBlockLootTables::dropSelf)
                .item()
                .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.FLOATING_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.SINGLE_SHELVES)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
                .build()
                .register();

            list.add(blockReg);
        });

        return list;
    }

    private static List<BlockEntry<PlaceMatAttachedStairsBlock>> registerWoodOrnateDoubleShelves() {
        List<BlockEntry<PlaceMatAttachedStairsBlock>> list = new ArrayList<>();

        WoodType.values().forEach(woodType -> {
            String type = "ornate_double_shelf";
            String name = woodType.name() + "_" + type;

            BlockEntry<PlaceMatAttachedStairsBlock> blockReg = PlaceMatRegistries.REGISTRATE.floatingShelf(name)
                .properties(WOOD_PROPERTIES)
                .blockstate(attachedStairsBlockState(
                    List.of(
                        new TextureConfig("0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID,"block/" + woodType.name() + "_shelf"))),
                    type
                ))
                .onRegister(block -> {
                    block.containerSize(10);
                    stairsShelvesShapes().accept(block);
                })
                .tag(PlaceMatTags.Blocks.PLACE_MATS, BlockTags.MINEABLE_WITH_AXE, PlaceMatTags.Blocks.ORNATE_DOUBLE_SHELVES, PlaceMatTags.Blocks.DOUBLE_SHELVES)
                .loot(RegistrateBlockLootTables::dropSelf)
                .item()
                .tag(PlaceMatTags.Items.PLACE_MATS, PlaceMatTags.Items.ORNATE_DOUBLE_SHELVES, PlaceMatTags.Items.PLACE_MAT_BLACKLIST, PlaceMatTags.Items.DOUBLE_SHELVES)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName() + "_attached")))
                .build()
                .register();

            list.add(blockReg);
        });

        return list;
    }

    // Generic methods for use with EveryCompat v

    public static PlaceMatCardinalBlock createStorageRack(BlockBehaviour.Properties properties) {
        PlaceMatCardinalBlock block = (PlaceMatCardinalBlock) TFCCompat.INSTANCE.createPlaceMatBlock(properties, true);
        block.containerSize(10);
        block.disableZoneRotation();
        block.addRange(basicPlacementRange(box(0, 0, 0, 16, 7, 16), 7 / 16F));
        block.addRange(basicPlacementRange(box(0, 8, 0, 16, 15, 16), 15 / 16F));
        block.dynamicBlock(2,
            Map.of(
                "0", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_base"),
                "1", ResourceLocation.fromNamespaceAndPath(PlaceMatMain.MOD_ID, "block/storage_rack_bar")
            ),
            Map.of(
                0, Component.translatable("gui.place_mats.cabinet_maker.key.base"),
                1, Component.translatable("gui.place_mats.cabinet_maker.key.bars")
            )
        );
        return block;
    }

    public static PlaceMatAttachedStairsBlock createOrnateShelf(BlockBehaviour.Properties properties) {
        PlaceMatAttachedStairsBlock block = (PlaceMatAttachedStairsBlock) TFCCompat.INSTANCE.createPlaceMatAttachedStairsBlock(properties);
        block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
        block.containerSize(10);
        block.disableZoneRotation();
        block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
        return block;
    }

    public static PlaceMatAttachedStairsBlock createFloatingShelf(BlockBehaviour.Properties properties) {
        PlaceMatAttachedStairsBlock block = (PlaceMatAttachedStairsBlock) TFCCompat.INSTANCE.createPlaceMatAttachedStairsBlock(properties);
        block.collisionShape(Block.box(0, 0, 0, 16, 2, 16));
        block.containerSize(10);
        block.disableZoneRotation();
        block.addRange(basicPlacementRange(box(0, 2, 0, 16, 16, 16), 16 / 16F));
        return block;
    }

    public static PlaceMatAttachedStairsBlock createOrnateDoubleShelf(BlockBehaviour.Properties properties) {
        PlaceMatAttachedStairsBlock block = (PlaceMatAttachedStairsBlock) TFCCompat.INSTANCE.createPlaceMatAttachedStairsBlock(properties);
        block.containerSize(10);
        stairsShelvesShapes().accept(block);
        return block;
    }
}
