package net.placemats.common.datagen.definitions.compat;

import net.placemats.common.datagen.definitions.Definition;
import net.placemats.common.datagen.definitions.IPlaceMatDefinition;

import java.util.ArrayList;
import java.util.List;

import static net.placemats.common.datagen.definitions.DefinitionHelpers.*;

public enum FirmalifeDefinitions implements IPlaceMatDefinition {
    // Jars
    FIG_JAM(tfcJar("firmalife:jar/fig", "firmalife:block/jar/fig")),
    FIG_JAM_UNSEALED(tfcJar("firmalife:jar/fig_unsealed", "firmalife:block/jar/fig_unsealed")),
    PINEAPPLE_JAM(tfcJar("firmalife:jar/pineapple", "firmalife:block/jar/pineapple")),
    PINEAPPLE_JAM_UNSEALED(tfcJar("firmalife:jar/pineapple_unsealed", "firmalife:block/jar/pineapple_unsealed")),
    RED_GRAPES_JAM(tfcJar("firmalife:jar/red_grapes", "firmalife:block/jar/red_grapes")),
    RED_GRAPES_JAM_UNSEALED(tfcJar("firmalife:jar/red_grapes_unsealed", "firmalife:block/jar/red_grapes_unsealed")),
    WHITE_GRAPES_JAM(tfcJar("firmalife:jar/white_grapes", "firmalife:block/jar/white_grapes")),
    WHITE_GRAPES_JAM_UNSEALED(tfcJar("firmalife:jar/white_grapes_unsealed", "firmalife:block/jar/white_grapes_unsealed")),
    COMPOST_JAR(tfcJar("firmalife:jar/compost", "firmalife:block/jar/compost")),
    ROTTEN_COMPOST_JAR(tfcJar("firmalife:jar/rotten_compost", "firmalife:block/jar/rotten_compost")),
    HONEY_JAR(tfcJar("firmalife:jar/honey", "firmalife:block/jar/honey")),
    GUANO(tfcJar("firmalife:jar/guano", "firmalife:block/jar/guano")),
    EMPTY_JAR_WITH_LID(tfcJar("firmalife:empty_jar_with_stainless_steel_lid", "tfc:block/jar")),
    // Wine
    OLIVINE_WINE(firmalifeWineBottle("firmalife:olivine_wine_bottle", "firmalife:block/olivine_wine_bottle")),
    OLIVINE_BOTTLE(firmalifeWineBottle("firmalife:empty_olivine_wine_bottle", "firmalife:block/olivine_wine_bottle")),
    HEMATITIC_WINE(firmalifeWineBottle("firmalife:hematitic_wine_bottle", "firmalife:block/hematitic_wine_bottle")),
    HEMATITIC_BOTTLE(firmalifeWineBottle("firmalife:empty_hematitic_wine_bottle", "firmalife:block/hematitic_wine_bottle")),
    VOLCANIC_WINE(firmalifeWineBottle("firmalife:volcanic_wine_bottle", "firmalife:block/volcanic_wine_bottle")),
    VOLCANIC_BOTTLE(firmalifeWineBottle("firmalife:empty_volcanic_wine_bottle", "firmalife:block/volcanic_wine_bottle")),
    WINE_GLASS(new Definition("firmalife:wine_glass").size(3/16f, 3/16f, 0.3f).scale(1.2f).flat(false)
            .maxStackSize(1).fluidTextureIndex(1).model("place_mats:render/wine_glass")),
    // Cheese Wheels
    CHEDDAR_WHEEL(firmalifeCheeseWheel("firmalife:cheddar_wheel")),
    CHEVRE_WHEEL(firmalifeCheeseWheel("firmalife:chevre_wheel")),
    FETA_WHEEL(firmalifeCheeseWheel("firmalife:feta_wheel")),
    GOUDA_WHEEL(firmalifeCheeseWheel("firmalife:gouda_wheel")),
    RAJYA_METOK_WHEEL(firmalifeCheeseWheel("firmalife:rajya_metok_wheel")),
    SHOSHA_WHEEL(firmalifeCheeseWheel("firmalife:shosha_wheel"));

    private final Definition definition;

    FirmalifeDefinitions(Definition definition) {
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
