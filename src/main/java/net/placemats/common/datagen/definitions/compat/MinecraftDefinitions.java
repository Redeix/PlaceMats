package net.placemats.common.datagen.definitions.compat;

import net.placemats.common.datagen.definitions.Definition;
import net.placemats.common.datagen.definitions.IPlaceMatDefinition;

import java.util.ArrayList;
import java.util.List;

import static net.placemats.common.datagen.definitions.DefinitionHelpers.*;

public enum MinecraftDefinitions implements IPlaceMatDefinition
{
    // Food
    APPLE(new Definition("minecraft:apple").size(0.19f, 0.19f).scale(1f).flat(false)
        .model(Definition.parentModel("place_mats:render/minecraft/food/apple", "place_mats:render/3x3_food", new String[]{"0", "place_mats:item/render/tfc/food/red_apple"}))),
    CAKE(new Definition("minecraft:cake").size(0.45f, 0.45f, 0.25f).scale(0.5f).flat(false).maxStackSize(1).simulateBlock()),
    // Bottles
    GLASS_BOTTLE(genericBottle("minecraft:glass_bottle", "glass", "place_mats:item/render/empty", "potion")),
    HONEY_BOTTLE(genericBottle("minecraft:honey_bottle", "honey", "minecraft:block/honey_block_side", "potion")),
    POTION(genericBottle("minecraft:potion", "potion", "minecraft:block/water_flow", "potion")
            .tint(1, "#194ABC").maxStackSize(1)),
    SPLASH_POTION(genericBottle("minecraft:splash_potion", "splash", "minecraft:block/water_flow", "splash")
            .tint(1, "#194ABC").maxStackSize(1)),
    LINGERING_POTION(genericBottle("minecraft:lingering_potion", "lingering", "minecraft:block/water_flow", "lingering")
            .tint(1, "#194ABC").maxStackSize(1)),
    XP_BOTTLE(new Definition("minecraft:experience_bottle").size(3/16f, 3/16f, 0.24f).scale(1.2f).flat(false)
            .model("place_mats:render/xp_bottle")),
    // Equipment
    BUCKET(bucket("minecraft:bucket", "minecraft", "iron"));

    private final Definition definition;

    MinecraftDefinitions(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Definition getDefinition() {
        return definition;
    }

    public static IPlaceMatDefinition[] allDefinitions() {
        List<IPlaceMatDefinition> list = new ArrayList<>(List.of(values()));
        return list.toArray(IPlaceMatDefinition[]::new);
    }
}
