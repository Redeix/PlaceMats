package net.placemats.compat.kjs;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.registries.ForgeRegistries;

import dev.latvian.mods.kubejs.generator.AssetJsonGenerator;
import dev.latvian.mods.kubejs.generator.DataJsonGenerator;
import dev.latvian.mods.kubejs.typings.Info;

import net.placemats.common.data.resource.DefaultPlaceMatDefinitions;
import net.placemats.common.data.resource.DefinitionManager;
import net.placemats.common.datagen.definitions.Condition;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

@SuppressWarnings("unused")
public class PlaceMatDefinitionBuilder {
    public final ResourceLocation id;
    private final boolean isRoot;
    private String item;
    private Float itemWidth;
    private Float itemDepth;
    private ResourceLocation model;
    private ResourceLocation modelRotten;
    private Float itemScale;
    private Boolean layFlat;
    private Float itemHeight;
    private Boolean stackable;
    private Boolean allowsStackingOnTop;
    private Integer maxStackSize;
    private Boolean ignoreItemTints;
    private String fluidTextureIndex;
    private final Map<Integer, Integer> tintColors = new LinkedHashMap<>();
    private Vector3f pos;
    private Vector3f rot;
    private Boolean simulateBlockState;
    private Boolean simulateLootTable;
    private Boolean simulateInteraction;
    private ResourceLocation simulatedBlock;
    private final JsonObject textures = new JsonObject();
    private final JsonObject texturesRotten = new JsonObject();
    private final List<ConditionEntry> conditions = new ArrayList<>();

    private record ConditionEntry(Condition condition, PlaceMatDefinitionBuilder builder) {}

    public PlaceMatDefinitionBuilder(ResourceLocation id) {
        this.id = id;
        this.isRoot = true;
        this.layFlat = true;
    }

    private PlaceMatDefinitionBuilder(ResourceLocation id, boolean isRoot) {
        this.id = id;
        this.isRoot = isRoot;
    }

    @Info("Sets the item for this definition.")
    public PlaceMatDefinitionBuilder item(Object item) {
        this.item = item.toString();
        return this;
    }

    @Info("Sets the physical width of the item box. (float ratio of 16x16. 1px is 0.0625f)")
    public PlaceMatDefinitionBuilder width(float width) {
        this.itemWidth = width;
        return this;
    }

    @Info("Sets the physical depth of the item box. (float ratio of 16x16. 1px is 0.0625f)")
    public PlaceMatDefinitionBuilder depth(float depth) {
        this.itemDepth = depth;
        return this;
    }

    @Info("Sets the physical width and depth of the item box.")
    public PlaceMatDefinitionBuilder size(float width, float depth) {
        this.itemWidth = width;
        this.itemDepth = depth;
        return this;
    }

    @Info("Sets the physical width, depth, and height of the item box.")
    public PlaceMatDefinitionBuilder size(float width, float depth, float height) {
        this.itemWidth = width;
        this.itemDepth = depth;
        this.itemHeight = height;
        return this;
    }

    @Info("Sets the manual model position offset (x, y, z) where 1f is 16px.")
    public PlaceMatDefinitionBuilder pos(float x, float y, float z) {
        this.pos = new org.joml.Vector3f(x, y, z);
        return this;
    }

    @Info("Sets the manual model rotation offset (roll, pitch, yaw) in degrees.")
    public PlaceMatDefinitionBuilder rot(float roll, float pitch, float yaw) {
        this.rot = new org.joml.Vector3f(roll, pitch, yaw);
        return this;
    }

    @Info("Sets the manual model rotation offset (roll, pitch, yaw) in degrees.")
    public PlaceMatDefinitionBuilder rotation(float roll, float pitch, float yaw) {
        return rot(roll, pitch, yaw);
    }

    @Info("Sets the custom model for the item. (ResourceLocation)")
    public PlaceMatDefinitionBuilder model(Object model) {
        this.model = model == null ? null : ResourceLocation.parse(model.toString());
        return this;
    }

    @Info("Uses TFC's ingot pile model when TFC is loaded and the item has the `#tfc:pileable_ingots` tag.")
    public PlaceMatDefinitionBuilder tfcIngotModel() {
        this.model = DefaultPlaceMatDefinitions.TFC_INGOT_MODEL;
        return this;
    }

    @Info("Uses TFC's double ingot pile model when TFC is loaded and the item has the `#tfc:pileable_double_ingots` tag.")
    public PlaceMatDefinitionBuilder tfcDoubleIngotModel() {
        this.model = DefaultPlaceMatDefinitions.TFC_DOUBLE_INGOT_MODEL;
        return this;
    }

    @Info("Sets the custom model for when the item is rotten. (ResourceLocation)")
    public PlaceMatDefinitionBuilder modelRotten(Object modelRotten) {
        this.modelRotten = modelRotten == null ? null : ResourceLocation.parse(modelRotten.toString());
        return this;
    }

    @Info("Sets the render scale of the item. (float multiplier)")
    public PlaceMatDefinitionBuilder scale(float scale) {
        this.itemScale = scale;
        return this;
    }

    @Info("Sets whether the item should default lay flat. (boolean)")
    public PlaceMatDefinitionBuilder layFlat(boolean layFlat) {
        this.layFlat = layFlat;
        return this;
    }

    @Info("Sets whether the item should default lay flat. (boolean)")
    public PlaceMatDefinitionBuilder flat(boolean flat) {
        return layFlat(flat);
    }

    @Info("Sets the physical height of the item box. (float ratio of 16x16. 1px is 0.0625f)")
    public PlaceMatDefinitionBuilder height(float height) {
        this.itemHeight = height;
        return this;
    }

    @Info("Sets whether this item can stack in a placed slot. (boolean)")
    public PlaceMatDefinitionBuilder stackable(boolean stackable) {
        this.stackable = stackable;
        return this;
    }

    @Info("Disables stacking for this item. (boolean)")
    public PlaceMatDefinitionBuilder disableStacking() {
        this.stackable = false;
        return this;
    }

    @Info("Sets whether other items can be stacked on top of this item. (boolean)")
    public PlaceMatDefinitionBuilder allowsStackingOnTop(boolean allowsStackingOnTop) {
        this.allowsStackingOnTop = allowsStackingOnTop;
        return this;
    }

    @Info("Prevents other items from being stacked on top of this item. (boolean)")
    public PlaceMatDefinitionBuilder preventStackingOnTop() {
        this.allowsStackingOnTop = false;
        return this;
    }

    @Info("Sets whether outside/base item tints should be ignored for this model.")
    public PlaceMatDefinitionBuilder ignoreItemTints(boolean ignore) {
        this.ignoreItemTints = ignore;
        return this;
    }

    @Info("Sets whether outside/base item tints should be ignored for this model.")
    public PlaceMatDefinitionBuilder ignoreItemTints() {
        return ignoreItemTints(true);
    }

    @Info("Sets whether outside/base item tints should be ignored for this model.")
    public PlaceMatDefinitionBuilder overrideTints(boolean override) {
        return ignoreItemTints(override);
    }

    @Info("Sets whether outside/base item tints should be ignored for this model.")
    public PlaceMatDefinitionBuilder overrideTints() {
        return ignoreItemTints(true);
    }

    @Info("Sets the fluid texture index to be dynamically textured with contained fluid.")
    public PlaceMatDefinitionBuilder fluidTexture(int textureIndex) {
        this.fluidTextureIndex = String.valueOf(textureIndex);
        return this;
    }

    @Info("Sets the fluid texture index to be dynamically textured with contained fluid.")
    public PlaceMatDefinitionBuilder fluidTexture(String textureIndex) {
        this.fluidTextureIndex = textureIndex;
        return this;
    }

    @Info("Sets the fluid texture index to be dynamically textured with contained fluid.")
    public PlaceMatDefinitionBuilder fluidTextureIndex(int textureIndex) {
        return fluidTexture(textureIndex);
    }

    @Info("Sets the fluid texture index to be dynamically textured with contained fluid.")
    public PlaceMatDefinitionBuilder fluidTextureIndex(String textureIndex) {
        return fluidTexture(textureIndex);
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder tint(int tintIndex, int color) {
        if ((color & 0xFF000000) == 0) {
            color |= 0xFF000000;
        }
        this.tintColors.put(tintIndex, color);
        return this;
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder tint(int tintIndex, int r, int g, int b) {
        return tint(tintIndex, (255 << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder tint(int tintIndex, int a, int r, int g, int b) {
        return tint(tintIndex, ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
    }

    @Info("Sets custom tint color from a hex string (e.g. '#fc8c03' or 'fc8c03').")
    public PlaceMatDefinitionBuilder tint(int tintIndex, String hexColor) {
        if (hexColor.startsWith("#")) {
            hexColor = hexColor.substring(1);
        }
        long val = Long.parseLong(hexColor, 16);
        if (hexColor.length() <= 6) {
            val |= 0xFF000000L;
        }
        return tint(tintIndex, (int) val);
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder color(int tintIndex, int color) {
        return tint(tintIndex, color);
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder color(int tintIndex, int r, int g, int b) {
        return tint(tintIndex, r, g, b);
    }

    @Info("Sets custom tint color for a specific tint index.")
    public PlaceMatDefinitionBuilder color(int tintIndex, int a, int r, int g, int b) {
        return tint(tintIndex, a, r, g, b);
    }

    @Info("Sets custom tint color from a hex string.")
    public PlaceMatDefinitionBuilder color(int tintIndex, String hexColor) {
        return tint(tintIndex, hexColor);
    }

    @Info("Sets multiple tint colors.")
    public PlaceMatDefinitionBuilder tints(java.util.Map<Integer, Integer> tints) {
        tints.forEach(this::tint);
        return this;
    }

    @Info("Sets multiple tint colors.")
    public PlaceMatDefinitionBuilder colors(java.util.Map<Integer, Integer> colors) {
        return tints(colors);
    }

    @Info("Overrides a texture layer for the model.")
    public PlaceMatDefinitionBuilder modelTexture(String layer, String texture) {
        this.textures.addProperty(layer, texture);
        return this;
    }

    @Info("Overrides a texture layer for the rotten model.")
    public PlaceMatDefinitionBuilder modelRottenTexture(String layer, String texture) {
        this.texturesRotten.addProperty(layer, texture);
        return this;
    }

    @Info("Enables or disables blockstate simulation for this placed item.")
    public PlaceMatDefinitionBuilder simulateBlockState(boolean simulate) {
        this.simulateBlockState = simulate;
        return this;
    }

    @Info("Enables blockstate simulation for this placed item.")
    public PlaceMatDefinitionBuilder simulateBlockState() {
        return simulateBlockState(true);
    }

    @Info("Enables or disables loot table evaluation on pickup/break for this placed item.")
    public PlaceMatDefinitionBuilder simulateLootTable(boolean simulate) {
        this.simulateLootTable = simulate;
        return this;
    }

    @Info("Enables loot table evaluation on pickup/break for this placed item.")
    public PlaceMatDefinitionBuilder simulateLootTable() {
        return simulateLootTable(true);
    }

    @Info("Enables or disables simulated blockstate interaction events (ex. eating cake slices).")
    public PlaceMatDefinitionBuilder simulateInteraction(boolean simulate) {
        this.simulateInteraction = simulate;
        return this;
    }

    @Info("Enables simulated blockstate interaction events (ex. eating cake slices).")
    public PlaceMatDefinitionBuilder simulateInteraction() {
        return simulateInteraction(true);
    }

    @Info("Sets the block ID to simulate instead of the item's default BlockItem block.")
    public PlaceMatDefinitionBuilder simulatedBlock(Object block) {
        this.simulatedBlock = block == null ? null : ResourceLocation.parse(block.toString());
        return this;
    }

    @Info("Enables blockstate, loot table, and interaction simulation for this placed item.")
    public PlaceMatDefinitionBuilder simulateBlock() {
        this.simulateBlockState = true;
        this.simulateLootTable = true;
        this.simulateInteraction = true;
        return this;
    }

    @Info("Sets the maximum stack size for this item when placed on a placemat.")
    public PlaceMatDefinitionBuilder maxStackSize(int maxStackSize) {
        this.maxStackSize = maxStackSize;
        return this;
    }

    @Info("Adds a conditional override using a Condition.")
    public PlaceMatDefinitionBuilder condition(Condition condition, Consumer<PlaceMatDefinitionBuilder> consumer) {
        ResourceLocation childId = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), id.getPath() + "_cond_" + conditions.size());
        PlaceMatDefinitionBuilder nested = new PlaceMatDefinitionBuilder(childId, false);
        consumer.accept(nested);
        this.conditions.add(new ConditionEntry(condition, nested));
        return this;
    }

    @Info("Adds a negated conditional override using a Condition.")
    public PlaceMatDefinitionBuilder notCondition(Condition condition, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(condition.not(), consumer);
    }

    @Info("Adds a conditional override when stack size is at least count.")
    public PlaceMatDefinitionBuilder stackSize(int count, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.stackSize(count), consumer);
    }

    @Info("Adds a conditional override when stack size is at least percentage (0-1) of max stack.")
    public PlaceMatDefinitionBuilder stackSize(float percentage, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.stackSize(percentage), consumer);
    }

    @Info("Adds a conditional override when stack size is less than count.")
    public PlaceMatDefinitionBuilder notStackSize(int count, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.stackSize(count), consumer);
    }

    @Info("Adds a conditional override when stack size is less than percentage (0-1) of max stack.")
    public PlaceMatDefinitionBuilder notStackSize(float percentage, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.stackSize(percentage), consumer);
    }

    @Info("Adds a conditional override when the item is a fluid container.")
    public PlaceMatDefinitionBuilder isFluidContainer(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isFluidContainer(), consumer);
    }

    @Info("Adds a conditional override when the item is a fluid container (optionally requiring non-empty).")
    public PlaceMatDefinitionBuilder isFluidContainer(boolean requireNotEmpty, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isFluidContainer(requireNotEmpty), consumer);
    }

    @Info("Adds a conditional override when the item is a fluid container.")
    public PlaceMatDefinitionBuilder fluidContainer(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return isFluidContainer(consumer);
    }

    @Info("Adds a conditional override when the item is a fluid container (optionally requiring non-empty).")
    public PlaceMatDefinitionBuilder fluidContainer(boolean requireNotEmpty, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return isFluidContainer(requireNotEmpty, consumer);
    }

    @Info("Adds a conditional override when the item is not a fluid container.")
    public PlaceMatDefinitionBuilder notFluidContainer(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isFluidContainer(), consumer);
    }

    @Info("Adds a conditional override when the item is not a fluid container (or empty when requireNotEmpty is true).")
    public PlaceMatDefinitionBuilder notFluidContainer(boolean requireNotEmpty, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isFluidContainer(requireNotEmpty), consumer);
    }

    @Info("Adds a conditional override when the item holds a non-empty fluid.")
    public PlaceMatDefinitionBuilder hasFluid(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.hasFluid(), consumer);
    }

    @Info("Adds a conditional override when the item does not hold a fluid.")
    public PlaceMatDefinitionBuilder notHasFluid(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.hasFluid(), consumer);
    }

    @Info("Adds a conditional override when the item holds a non-empty fluid.")
    public PlaceMatDefinitionBuilder containsFluid(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.containsFluid(), consumer);
    }

    @Info("Adds a conditional override when the item does not hold a fluid.")
    public PlaceMatDefinitionBuilder notContainsFluid(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.containsFluid(), consumer);
    }

    @Info("Adds a conditional override matching the placemat block ID or #tag.")
    public PlaceMatDefinitionBuilder isPlacematBlock(String blockOrTag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isPlacematBlock(blockOrTag), consumer);
    }

    @Info("Adds a conditional override matching the placemat block ResourceLocation.")
    public PlaceMatDefinitionBuilder isPlacematBlock(ResourceLocation block, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isPlacematBlock(block), consumer);
    }

    @Info("Adds a conditional override matching a placemat block tag.")
    public PlaceMatDefinitionBuilder isPlacematBlock(TagKey<Block> tag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isPlacematBlock(tag), consumer);
    }

    @Info("Adds a conditional override when not on the matching placemat block ID or #tag.")
    public PlaceMatDefinitionBuilder notPlacematBlock(String blockOrTag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isPlacematBlock(blockOrTag), consumer);
    }

    @Info("Adds a conditional override when the item has TFC's rotten trait.")
    public PlaceMatDefinitionBuilder isRotten(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isRotten(), consumer);
    }

    @Info("Adds a conditional override when the item does not have TFC's rotten trait.")
    public PlaceMatDefinitionBuilder notRotten(Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isRotten(), consumer);
    }

    @Info("Adds a conditional override when placed in a specific placement zone index.")
    public PlaceMatDefinitionBuilder isPlacementRange(int rangeIndex, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isPlacementRange(rangeIndex), consumer);
    }

    @Info("Adds a conditional override when not placed in a specific placement zone index.")
    public PlaceMatDefinitionBuilder notPlacementRange(int rangeIndex, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isPlacementRange(rangeIndex), consumer);
    }

    @Info("Adds a conditional override when the item has a specific TFC food trait.")
    public PlaceMatDefinitionBuilder hasTrait(ResourceLocation trait, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.hasTrait(trait), consumer);
    }

    @Info("Adds a conditional override when the item has a specific TFC food trait.")
    public PlaceMatDefinitionBuilder hasTrait(String trait, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.hasTrait(trait), consumer);
    }

    @Info("Adds a conditional override when the item does not have a specific TFC food trait.")
    public PlaceMatDefinitionBuilder notTrait(ResourceLocation trait, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.hasTrait(trait), consumer);
    }

    @Info("Adds a conditional override when the item does not have a specific TFC food trait.")
    public PlaceMatDefinitionBuilder notTrait(String trait, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.hasTrait(trait), consumer);
    }

    @Info("Adds a conditional override matching the placed item ID or #tag.")
    public PlaceMatDefinitionBuilder isItem(String itemOrTag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isItem(itemOrTag), consumer);
    }

    @Info("Adds a conditional override matching the placed item ResourceLocation.")
    public PlaceMatDefinitionBuilder isItem(ResourceLocation item, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isItem(item), consumer);
    }

    @Info("Adds a conditional override matching a placed item tag.")
    public PlaceMatDefinitionBuilder isItem(TagKey<Item> tag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isItem(tag), consumer);
    }

    @Info("Adds a conditional override when not matching the placed item ID or #tag.")
    public PlaceMatDefinitionBuilder notItem(String itemOrTag, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isItem(itemOrTag), consumer);
    }

    @Info("Adds a conditional override matching a property and value on the simulated BlockState.")
    public PlaceMatDefinitionBuilder isBlockState(String property, String value, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return condition(Condition.isBlockState(property, value), consumer);
    }

    @Info("Adds a conditional override when a simulated BlockState property does not match value.")
    public PlaceMatDefinitionBuilder notBlockState(String property, String value, Consumer<PlaceMatDefinitionBuilder> consumer) {
        return notCondition(Condition.isBlockState(property, value), consumer);
    }

    public void apply(java.util.Map<Item, DefinitionManager.PlaceMatDefinition> definitions,
            java.util.Map<net.minecraft.tags.TagKey<Item>, DefinitionManager.PlaceMatDefinition> tagDefinitions) {
        if (item == null)
            return;
        DefinitionManager.PlaceMatDefinition def = getDef();

        // If textures are overridden, the model ResourceLocation in the definition needs to point to the generated one.
        if (textures.size() > 0) {
            def = new DefinitionManager.PlaceMatDefinition(def.size(), ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_item/" + id.getPath()), def.modelRotten(), def.scale(),
                    def.flat(), def.itemHeight(), def.stackable(), def.allowsStackingOnTop(), def.maxStackSize(), def.ignoreItemTints(), def.fluidTextureIndex(), def.tintColors(), pos, rot,
                    def.simulateBlockState(), def.simulateLootTable(), def.simulateInteraction(), def.simulatedBlock(), def.conditions());
        }
        if (texturesRotten.size() > 0) {
            def = new DefinitionManager.PlaceMatDefinition(def.size(), def.model(), ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_item/" + id.getPath() + "_rotten"), def.scale(),
                    def.flat(), def.itemHeight(), def.stackable(), def.allowsStackingOnTop(), def.maxStackSize(), def.ignoreItemTints(), def.fluidTextureIndex(), def.tintColors(), pos, rot,
                    def.simulateBlockState(), def.simulateLootTable(), def.simulateInteraction(), def.simulatedBlock(), def.conditions());
        }

        if (item.startsWith("#")) {
            var tagKey = Objects.requireNonNull(ForgeRegistries.ITEMS.tags()).createTagKey(ResourceLocation.parse(item.substring(1)));
            tagDefinitions.put(tagKey, def);
        } else {
            Item i = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(item));
            if (i != null) {
                definitions.put(i, def);
            }
        }
    }

    private DefinitionManager.@NotNull PlaceMatDefinition getDef()
    {
        boolean flat = !Boolean.FALSE.equals(layFlat);
        boolean ignoreTints = Boolean.TRUE.equals(ignoreItemTints);
        float w = itemWidth != null ? itemWidth : 0f;
        float d = itemDepth != null ? itemDepth : 0f;
        boolean canStack = !Boolean.FALSE.equals(stackable);
        boolean canStackOnTop = !Boolean.FALSE.equals(allowsStackingOnTop);
        return new DefinitionManager.PlaceMatDefinition(
                new Vec2(w * (flat ? 0.75f : 1.0f), d * (flat ? 0.75f : 1.0f)),
                model, modelRotten, itemScale != null ? itemScale : (flat ? 0.375f : 0.5f),
                flat, itemHeight, canStack, canStackOnTop, maxStackSize != null ? Math.max(1, maxStackSize) : 64, ignoreTints, fluidTextureIndex, tintColors.isEmpty() ? Map.of() : Map.copyOf(tintColors), pos, rot,
                Boolean.TRUE.equals(simulateBlockState), Boolean.TRUE.equals(simulateLootTable), Boolean.TRUE.equals(simulateInteraction), simulatedBlock, buildConditions());
    }

    private List<DefinitionManager.PlaceMatConditionDefinition> buildConditions() {
        if (conditions.isEmpty()) {
            return List.of();
        }
        List<DefinitionManager.PlaceMatConditionDefinition> built = new ArrayList<>(conditions.size());
        for (ConditionEntry entry : conditions) {
            built.add(entry.builder().toConditionDefinition(entry.condition()));
        }
        return List.copyOf(built);
    }

    private DefinitionManager.PlaceMatConditionDefinition toConditionDefinition(Condition condition) {
        Vec2 size = null;
        if (itemWidth != null && itemDepth != null) {
            boolean flat = !Boolean.FALSE.equals(layFlat);
            size = new Vec2(itemWidth * (flat ? 0.75f : 1.0f), itemDepth * (flat ? 0.75f : 1.0f));
        }
        ResourceLocation modelLoc = model;
        if (textures.size() > 0) {
            modelLoc = ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_item/" + id.getPath());
        }
        Integer clampedMaxStack = maxStackSize != null ? Math.max(1, maxStackSize) : null;
        return new DefinitionManager.PlaceMatConditionDefinition(
                condition,
                size,
                modelLoc,
                itemScale,
                layFlat,
                itemHeight,
                stackable,
                allowsStackingOnTop,
                clampedMaxStack,
                ignoreItemTints,
                fluidTextureIndex,
                tintColors.isEmpty() ? null : Map.copyOf(tintColors),
                pos,
                rot,
                simulateBlockState,
                simulateLootTable,
                simulateInteraction,
                simulatedBlock,
                buildConditions()
        );
    }

    public void generateDataJsons(DataJsonGenerator generator) {
        generator.json(ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_definitions/" + id.getPath()), createJson());
    }

    public void generateAssetJsons(AssetJsonGenerator generator) {
        generateModelJsons(generator);
        generator.json(ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_definitions/" + id.getPath()), createJson());
    }

    private void generateModelJsons(AssetJsonGenerator generator) {
        if (textures.size() > 0) {
            JsonObject modelJson = new JsonObject();
            modelJson.addProperty("parent", model != null ? model.toString() : "minecraft:item/generated");

            JsonObject mappedTextures = new JsonObject();
            textures.entrySet().forEach(entry -> mappedTextures.add(entry.getKey(), entry.getValue()));

            modelJson.add("textures", mappedTextures);
            generator.json(ResourceLocation.fromNamespaceAndPath("place_mats", "models/place_mat_item/" + id.getPath()), modelJson);
        }

        if (texturesRotten.size() > 0) {
            JsonObject modelJson = new JsonObject();
            modelJson.addProperty("parent", modelRotten != null ? modelRotten.toString() : "minecraft:item/generated");

            JsonObject mappedTextures = new JsonObject();
            texturesRotten.entrySet().forEach(entry -> mappedTextures.add(entry.getKey(), entry.getValue()));

            modelJson.add("textures", mappedTextures);
            generator.json(ResourceLocation.fromNamespaceAndPath("place_mats", "models/place_mat_item/" + id.getPath() + "_rotten"), modelJson);
        }

        for (ConditionEntry entry : conditions) {
            entry.builder().generateModelJsons(generator);
        }
    }

    private JsonObject createJson() {
        JsonObject json = new JsonObject();
        if (item != null) {
            if (item.startsWith("#")) {
                json.addProperty("tag", item.substring(1));
            } else {
                json.addProperty("item", item);
            }
        }
        float w = itemWidth != null ? itemWidth : 0f;
        float d = itemDepth != null ? itemDepth : 0f;
        if (w != 0.25f || d != 0.25f || itemHeight != null) {
            JsonArray arr = new JsonArray();
            arr.add(w);
            arr.add(d);
            if (itemHeight != null) {
                arr.add(itemHeight);
            }
            json.add("size", arr);
        } else {
            JsonArray arr = new JsonArray();
            arr.add(w);
            arr.add(d);
            json.add("size", arr);
        }

        appendCommonJsonProperties(json);
        return json;
    }

    private JsonArray serializeConditionsJson() {
        JsonArray array = new JsonArray();
        for (ConditionEntry entry : conditions) {
            JsonObject condObj = entry.condition().toJson();
            entry.builder().appendConditionJsonProperties(condObj);
            array.add(condObj);
        }
        return array;
    }

    private void appendConditionJsonProperties(JsonObject json) {
        if (itemWidth != null && itemDepth != null) {
            JsonArray arr = new JsonArray();
            arr.add(itemWidth);
            arr.add(itemDepth);
            if (itemHeight != null) {
                arr.add(itemHeight);
            }
            json.add("size", arr);
        } else {
            if (itemWidth != null)
                json.addProperty("item_width", itemWidth);
            if (itemDepth != null)
                json.addProperty("item_depth", itemDepth);
            if (itemHeight != null)
                json.addProperty("item_height", itemHeight);
        }
        appendCommonJsonProperties(json);
    }

    private void appendCommonJsonProperties(JsonObject json) {
        ResourceLocation modelLoc = model;
        if (textures.size() > 0) {
            modelLoc = ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_item/" + id.getPath());
        }

        ResourceLocation modelRottenLoc = modelRotten;
        if (texturesRotten.size() > 0) {
            modelRottenLoc = ResourceLocation.fromNamespaceAndPath("place_mats", "place_mat_item/" + id.getPath() + "_rotten");
        }

        if (modelLoc != null)
            json.addProperty("model", modelLoc.toString());
        if (modelRottenLoc != null)
            json.addProperty("model_rotten", modelRottenLoc.toString());
        if (itemScale != null)
            json.addProperty("scale", itemScale);
        if (layFlat != null)
            json.addProperty("lay_flat", layFlat);
        if (isRoot) {
            if (Boolean.FALSE.equals(stackable))
                json.addProperty("stackable", false);
            if (Boolean.FALSE.equals(allowsStackingOnTop))
                json.addProperty("allows_stacking_on_top", false);
        } else {
            if (stackable != null)
                json.addProperty("stackable", stackable);
            if (allowsStackingOnTop != null)
                json.addProperty("allows_stacking_on_top", allowsStackingOnTop);
        }
        if (maxStackSize != null)
            json.addProperty("max_stack_size", maxStackSize);
        if (pos != null) {
            JsonArray arr = new JsonArray();
            arr.add(pos.x);
            arr.add(pos.y);
            arr.add(pos.z);
            json.add("pos", arr);
        }
        if (rot != null) {
            JsonArray arr = new JsonArray();
            arr.add(rot.x);
            arr.add(rot.y);
            arr.add(rot.z);
            json.add("rot", arr);
        }
        if (ignoreItemTints != null)
            json.addProperty("ignore_item_tints", ignoreItemTints);
        if (fluidTextureIndex != null)
            json.addProperty("fluid_texture_index", fluidTextureIndex);
        if (!tintColors.isEmpty()) {
            JsonObject tints = new JsonObject();
            tintColors.forEach((idx, col) -> tints.addProperty(String.valueOf(idx), col));
            json.add("tint_colors", tints);
        }
        if (simulateBlockState != null)
            json.addProperty("simulate_block_state", simulateBlockState);
        if (simulateLootTable != null)
            json.addProperty("simulate_loot_table", simulateLootTable);
        if (simulateInteraction != null)
            json.addProperty("simulate_interaction", simulateInteraction);
        if (simulatedBlock != null)
            json.addProperty("simulated_block", simulatedBlock.toString());
        if (!conditions.isEmpty())
            json.add("conditions", serializeConditionsJson());
    }
}
