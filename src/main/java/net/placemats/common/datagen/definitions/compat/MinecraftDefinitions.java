package net.placemats.common.datagen.definitions.compat;

import net.placemats.common.datagen.definitions.Definition;
import net.placemats.common.datagen.definitions.IPlaceMatDefinition;

public enum MinecraftDefinitions implements IPlaceMatDefinition
{
    APPLE(new Definition("minecraft:apple").size(0.19f, 0.19f).scale(1f).flat(false)
        .model(Definition.parentModel("place_mats:render/minecraft/food/apple", "place_mats:render/3x3_food", new String[]{"0", "place_mats:item/render/tfc/food/red_apple"}))),
    CAKE(new Definition("minecraft:cake").size(0.45f, 0.45f, 0.25f).scale(0.5f).flat(false).maxStackSize(1).simulateBlock());

    private final Definition definition;

    MinecraftDefinitions(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Definition getDefinition() {
        return definition;
    }
}
