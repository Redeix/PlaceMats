package net.placemats.common.datagen.definitions.compat;

import net.dries007.tfc.common.items.Food;
import net.placemats.common.datagen.definitions.Definition;
import net.placemats.common.datagen.definitions.IPlaceMatDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static net.placemats.common.datagen.definitions.DefinitionHelpers.*;

public enum TFCDefinitions implements IPlaceMatDefinition {
    // Ingredients
    ONION(tfcFood3x3("tfc:food/onion", "onion")),
    ORANGE(tfcFood3x3("tfc:food/orange", "orange")),
    PEACH(tfcFood3x3("tfc:food/peach", "peach")),
    PLUM(tfcFood3x3("tfc:food/plum", "plum")),
    RED_BELL_PEPPER(tfcFood3x3("tfc:food/red_bell_pepper", "red_bell_pepper")),
    GREEN_BELL_PEPPER(tfcFood3x3("tfc:food/green_bell_pepper", "green_bell_pepper")),
    YELLOW_BELL_PEPPER(tfcFood3x3("tfc:food/yellow_bell_pepper", "yellow_bell_pepper")),
    SQUASH(tfcFood3x3("tfc:food/squash", "squash")),
    TOMATO(tfcFood3x3("tfc:food/tomato", "tomato")),
    RED_APPLE(tfcFood3x3("tfc:food/red_apple", "red_apple")),
    GREEN_APPLE(tfcFood3x3("tfc:food/green_apple", "green_apple")),
    // Meals,
    CAKE(new Definition("tfc:cake").size(0.45f, 0.45f, 0.25f).scale(0.5f).flat(false).maxStackSize(1).simulateBlock()),
    // Bottles
    SILICA_GLASS_BOTTLE(tfcBottle("tfc:silica_glass_bottle", "silica")),
    OLIVINE_GLASS_BOTTLE(tfcBottle("tfc:olivine_glass_bottle", "olivine")),
    HEMATITIC_GLASS_BOTTLE(tfcBottle("tfc:hematitic_glass_bottle", "hematitic")),
    VOLCANIC_GLASS_BOTTLE(tfcBottle("tfc:volcanic_glass_bottle", "volcanic")),
    // Buckets
    WOODEN_BUCKET(bucket("tfc:wooden_bucket", "tfc", "wood")),
    RED_STEEL_BUCKET(bucket("tfc:metal/bucket/red_steel", "tfc", "red_steel")),
    BLUE_STEEL_BUCKET(bucket("tfc:metal/bucket/blue_steel", "tfc", "blue_steel")),
    // Jars
    EMPTY_JAR(tfcJar("tfc:empty_jar", "tfc:block/jar/empty")),
    EMPTY_JAR_WITH_LID(tfcJar("tfc:empty_jar_with_lid", "tfc:block/jar"));

    private final Definition definition;

    TFCDefinitions(Definition definition) {
        this.definition = definition;
    }

    @Override
    public Definition getDefinition() {
        return definition;
    }

    public static IPlaceMatDefinition[] allDefinitions() {
        List<IPlaceMatDefinition> list = new ArrayList<>(List.of(values()));
        for (Food food : Food.values()) {
            if (food.isFruit()) {
                // Jams
                String name = food.name().toLowerCase(Locale.ROOT);
                Definition jarDef = tfcJar("tfc:jar/" + name, "tfc:block/jar/" + name);
                list.add(() -> jarDef);
                Definition unsealedJarDef = tfcJar("tfc:jar/" + name + "_unsealed", "tfc:block/jar/" + name + "_unsealed");
                list.add(() -> unsealedJarDef);
            }
        }
        return list.toArray(IPlaceMatDefinition[]::new);
    }
}
