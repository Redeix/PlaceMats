package net.placemats.common.datagen.definitions;

/**
 * Premade definitions for common items
 */
@SuppressWarnings("unused")
public class DefinitionHelpers {

    /**
     * Generates a standard 3x3 food Definition. Used by a lot of fruits.
     * <li>Size: 0.19f
     * <li>Scale: 1f
     * <li>Flat: false
     * <li>Rotten: false
     * @param id The item id string (ex. "tfc:food/red_apple")
     * @param namespace The item namespace string (ex. "tfc")
     * @param name The food name string (ex. "red_apple", "green_apple")
     * @return A pre-configured Definition object.
     */
    public static Definition food3x3(String id, String namespace, String name) {
        String modelPath = "place_mats:render/" + namespace + "/food/" + name;
        String texturePath = "place_mats:item/render/" + namespace + "/food/" + name;

        return new Definition(id)
            .size(0.19f, 0.19f)
            .scale(1f)
            .flat(false)
            .model(Definition.parentModel(modelPath, "place_mats:render/3x3_food", new String[]{"0", texturePath}));
    }

    /**
     * Generates a standard 3x3 food Definition. Used by a lot of fruits.
     * <li>Size: 0.19f
     * <li>Scale: 1f
     * <li>Flat: false
     * <li>Rotten: false
     * @param id The item id string (ex. "minecraft:apple")
     * @param name The food name string (ex. "apple")
     * @return A pre-configured Definition object.
     */
    public static Definition minecraftFood3x3(String id, String name) {
        return food3x3(id, "minecraft", name);
    }

    /**
     * Generates a standard 3x3 food Definition. Used by a lot of fruits.
     * <li>Size: 0.19f
     * <li>Scale: 1f
     * <li>Flat: false
     * <li>Rotten: true
     * @param id The item id string (ex. "tfc:food/red_apple")
     * @param namespace The item namespace string (ex. "tfc")
     * @param name The food name string (ex. "red_apple", "green_apple")
     * @return A pre-configured Definition object.
     */
    public static Definition rottenFood3x3(String id, String namespace, String name) {
        String modelPath = "place_mats:render/" + namespace + "/food/" + name;
        String texturePath = "place_mats:item/render/" + namespace + "/food/" + name;

        String modelRottenPath = "place_mats:render/" + namespace + "/food/" + name + "_rotten";
        String textureRottenPath = "place_mats:item/render/" + namespace + "/food/" + name + "_rotten";

        return new Definition(id)
            .size(0.19f, 0.19f)
            .scale(1f)
            .flat(false)
            .model(Definition.parentModel(modelPath, "place_mats:render/3x3_food", new String[]{"0", texturePath}))
            .condition(Condition.isRotten(), d -> d.model(Definition.parentModel(modelRottenPath, "place_mats:render/3x3_food", new String[]{"0", textureRottenPath})));
    }

    /**
     * Generates a standard 3x3 food Definition. Used by a lot of fruits.
     * <li>Size: 0.19f
     * <li>Scale: 1f
     * <li>Flat: false
     * <li>Rotten: true
     * @param id The item id string (ex. "tfc:food/red_apple")
     * @param name The food name string (ex. "red_apple", "green_apple")
     * @return A pre-configured Definition object.
     */
    public static Definition tfcFood3x3(String id, String name) {
        return rottenFood3x3(id, "tfc", name);
    }

    /**
     * Generates a TFC Jar Definition.
     * <li>pos: 0.28f x 0f x 0.28f
     * <li>Size: 3/16f x 3/16f x 0.24f
     * <li>Scale: 0.6f
     * <li>Flat: false
     * @param id The item id string (ex. "tfc:jar/blackberry")
     * @param modelPath The model path string (ex. "tfc:block/jar/blackberry")
     * @return A pre-configured Definition object.
     */
    public static Definition tfcJar(String id, String modelPath) {
        return new Definition(id)
                .pos(0.28f, 0f, 0.28f)
                .size(3/16f, 3/16f, 0.24f)
                .scale(0.6f)
                .flat(false)
                .model(modelPath)
                .condition(Condition.isRotten(), d -> d.tint(-1, "#94DE69"));
    }

    /**
     * Generates a Firmalife Wine Bottle Definition.
     * <li>Size: 3/16f
     * <li>Scale: 0.6f
     * <li>Flat: false
     * @param id The item id string (ex. "firmalife:olivine_wine_bottle")
     * @param modelPath The model path string (ex. "firmalife:block/olivine_wine_bottle")
     * @return A pre-configured Definition object.
     */
    public static Definition firmalifeWineBottle(String id, String modelPath) {
        return new Definition(id)
                .pos(0.0f, 0f, 0.0f)
                .size(3/16f, 3/16f, 3/16f)
                .scale(0.5f)
                .flat(false)
                .model(modelPath);
    }

    /**
     * Generates a Firmalife Cheese Wheel Definition.
     * <li>Size: 0.375f x 0.375f x 0.22f
     * <li>Scale: 0.5f
     * <li>Flat: false
     * @param id The item id string (ex. "firmalife:gouda_wheel")
     * @return A pre-configured Definition object.
     */
    public static Definition firmalifeCheeseWheel(String id) {
        return new Definition(id)
                .size(0.5f, 0.5f, 0.3f)
                .scale(1.35f)
                .flat(false)
                .maxStackSize(1)
                .simulateBlock();
    }

    /**
     * Generates a TFC Bottle Definition.
     * <li>Size: 3/16f x 3/16f x 0.24f
     * <li>Scale: 1.2f
     * <li>Flat: false
     * @param id The item id string (ex. "tfc:olivine_glass_bottle")
     * @param type The glass type (ex. "olivine")
     * @return A pre-configured Definition object.
     */
    public static Definition tfcBottle(String id, String type) {
        String modelPath = "place_mats:render/bottles/" + type + "_glass_bottle";
        String texturePath = "place_mats:item/render/bottles/" + type + "_glass_bottle";
        return new Definition(id)
                .size(3/16f, 3/16f, 0.24f)
                .scale(1.2f)
                .flat(false)
                .maxStackSize(1)
                .fluidTextureIndex(1)
                .model(Definition.parentModel(modelPath, "place_mats:render/bottle_parent",
                    new String[]{"0", texturePath},
                    new String[]{"1", "place_mats:item/render/empty"}
                ));
    }

    /**
     * Generates a Bottle Definition.
     * <li>Size: 3/16f x 3/16f x 0.24f
     * <li>Scale: 1.2f
     * <li>Flat: false
     * @param id The item id string (ex. "minecraft:honey_bottle")
     * @param name The definition name used for the generated model (ex. "honey")
     * @param fillTexture Fill texture resourceLocation (ex. "minecraft:block/honey_block_side")
     * @param type Bottle shape type (ex. "potion", "splash", "lingering")
     * @return A pre-configured Definition object.
     */
    public static Definition genericBottle(String id, String name, String fillTexture, String type) {
        String modelPath = "place_mats:render/bottles/" + name + type + "_bottle";
        return new Definition(id)
                .size(3/16f, 3/16f, 0.24f)
                .scale(1.2f)
                .flat(false)
                .model(Definition.parentModel(modelPath, "place_mats:render/" + type + "_bottle",
                        new String[]{"0", "place_mats:item/render/bottles/glass_bottle_w_cork"},
                        new String[]{"1", fillTexture}
                ));
    }

    /**
     * Generates a Bucket Definition.
     * <li>Size: 5/16f x 5/16f x 6/16f
     * <li>Scale: 1f
     * <li>Flat: false
     * @param id The item id string (ex. "tfc:wooden_bucket")
     * @param namespace The mod namespace string (ex. "tfc")
     * @param type The bucket type (ex. "wood", "iron", "blue_steel", "red_steel")
     * @return A pre-configured Definition object.
     */
    public static Definition bucket(String id, String namespace, String type) {
        String modelPath = "place_mats:render/" + namespace + "/" + type + "_bucket";
        String texturePath = "place_mats:item/render/buckets/" + type + "_bucket";

        return new Definition(id)
            .size(5/16f, 5/16f, 6/16f)
            .pos(0, -0.26f, 0.075f)
            .scale(1f)
            .flat(false)
            .maxStackSize(1)
            .fluidTextureIndex(1)
            .model(Definition.parentModel(modelPath, "place_mats:render/bucket_parent",
                new String[]{"0", texturePath},
                new String[]{"1", "place_mats:item/render/empty"}
            ));
    }
}
