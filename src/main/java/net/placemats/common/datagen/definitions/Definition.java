package net.placemats.common.datagen.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Vector3f;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.placemats.common.data.resource.DefaultPlaceMatDefinitions;

@SuppressWarnings("unused")
public class Definition {
    public final String id;
    public Float width = 0.25f;
    public Float depth = 0.25f;
    public String model;
    public String modelRotten;
    public ModelData modelData;
    public ModelData modelRottenData;
    public Float height;
    public Float scale;
    public Boolean flat;
    public Boolean stackable;
    public Boolean allowsStackingOnTop;
    public Integer maxStackSize;
    public Boolean ignoreItemTints;
    public String fluidTextureIndex;
    public final Map<Integer, Integer> tintColors = new LinkedHashMap<>();
    public Vector3f pos;
    public Vector3f rot;
    public Boolean simulateBlockState;
    public Boolean simulateLootTable;
    public Boolean simulateInteraction;
    public String simulatedBlock;
    private final List<ConditionDefinition> conditions = new ArrayList<>();

    public Definition() {
        this.id = null;
        this.width = null;
        this.depth = null;
    }

    public Definition(String id) {
        this.id = id;
    }

    public Definition size(float width, float depth) {
        this.width = width;
        this.depth = depth;
        return this;
    }

    public Definition size(float width, float depth, float height) {
        this.width = width;
        this.depth = depth;
        this.height = height;
        return this;
    }

    public Definition pos(float x, float y, float z) {
        this.pos = new Vector3f(x, y, z);
        return this;
    }

    public Definition rot(float roll, float pitch, float yaw) {
        this.rot = new Vector3f(roll, pitch, yaw);
        return this;
    }

    public Definition rotation(float roll, float pitch, float yaw) {
        return rot(roll, pitch, yaw);
    }

    public Definition model(String model) {
        this.model = model;
        return this;
    }

    public Definition tfcIngotModel() {
        this.model = DefaultPlaceMatDefinitions.TFC_INGOT_MODEL.toString();
        return this;
    }

    public Definition tfcDoubleIngotModel() {
        this.model = DefaultPlaceMatDefinitions.TFC_DOUBLE_INGOT_MODEL.toString();
        return this;
    }

    public Definition model(ModelData modelData) {
        this.modelData = modelData;
        if (modelData.path() != null) {
            this.model = modelData.path();
        }
        return this;
    }

    @Deprecated
    public Definition modelRotten(String modelRotten) {
        this.modelRotten = modelRotten;
        return condition(Condition.isRotten(), d -> d.model(modelRotten));
    }

    @Deprecated
    public Definition modelRotten(ModelData modelRottenData) {
        this.modelRottenData = modelRottenData;
        if (modelRottenData.path() != null) {
            this.modelRotten = modelRottenData.path();
        }
        return condition(Condition.isRotten(), d -> d.model(modelRottenData));
    }

    public static ModelData parentModel(String parent, String[]... textures) {
        return parentModel(null, parent, textures);
    }

    public static ModelData parentModel(String path, String parent, String[]... textures) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String[] pair : textures) {
            if (pair.length >= 2) {
                map.put(pair[0], pair[1]);
            }
        }
        return new ModelData(path, parent, map);
    }

    public Definition height(float height) {
        this.height = height;
        return this;
    }

    public Definition scale(float scale) {
        this.scale = scale;
        return this;
    }

    public Definition flat(boolean flat) {
        this.flat = flat;
        return this;
    }

    public Definition stackable(boolean stackable) {
        this.stackable = stackable;
        return this;
    }

    public Definition allowsStackingOnTop(boolean allowsStackingOnTop) {
        this.allowsStackingOnTop = allowsStackingOnTop;
        return this;
    }

    public Definition simulateBlockState(boolean simulateBlockState) {
        this.simulateBlockState = simulateBlockState;
        return this;
    }

    public Definition simulateBlockState() {
        return simulateBlockState(true);
    }

    public Definition simulateLootTable(boolean simulateLootTable) {
        this.simulateLootTable = simulateLootTable;
        return this;
    }

    public Definition simulateLootTable() {
        return simulateLootTable(true);
    }

    public Definition simulateInteraction(boolean simulateInteraction) {
        this.simulateInteraction = simulateInteraction;
        return this;
    }

    public Definition simulateInteraction() {
        return simulateInteraction(true);
    }

    public Definition simulatedBlock(String simulatedBlock) {
        this.simulatedBlock = simulatedBlock;
        return this;
    }

    public Definition simulatedBlock(ResourceLocation simulatedBlock) {
        this.simulatedBlock = simulatedBlock != null ? simulatedBlock.toString() : null;
        return this;
    }

    public Definition simulateBlock(boolean simulate) {
        this.simulateBlockState = simulate;
        this.simulateLootTable = simulate;
        this.simulateInteraction = simulate;
        return this;
    }

    public Definition simulateBlock() {
        return simulateBlock(true);
    }

    public Definition maxStackSize(int maxStackSize) {
        this.maxStackSize = maxStackSize;
        return this;
    }

    public Definition ignoreItemTints(boolean ignoreItemTints) {
        this.ignoreItemTints = ignoreItemTints;
        return this;
    }

    public Definition ignoreItemTints() {
        return ignoreItemTints(true);
    }

    public Definition overrideTints(boolean overrideTints) {
        return ignoreItemTints(overrideTints);
    }

    public Definition overrideTints() {
        return ignoreItemTints(true);
    }

    public Definition fluidTextureIndex(int textureIndex) {
        this.fluidTextureIndex = String.valueOf(textureIndex);
        return this;
    }

    public Definition fluidTextureIndex(String textureIndex) {
        this.fluidTextureIndex = textureIndex;
        return this;
    }

    public Definition fluidTexture(int textureIndex) {
        return fluidTextureIndex(textureIndex);
    }

    public Definition fluidTexture(String textureIndex) {
        return fluidTextureIndex(textureIndex);
    }

    public Definition tint(int tintIndex, int color) {
        if ((color & 0xFF000000) == 0) {
            color |= 0xFF000000;
        }
        this.tintColors.put(tintIndex, color);
        return this;
    }

    public Definition tint(int tintIndex, int r, int g, int b) {
        return tint(tintIndex, (255 << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
    }

    public Definition tint(int tintIndex, int a, int r, int g, int b) {
        return tint(tintIndex, ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
    }

    public Definition tint(int tintIndex, String hexColor) {
        if (hexColor.startsWith("#")) {
            hexColor = hexColor.substring(1);
        }
        long val = Long.parseLong(hexColor, 16);
        if (hexColor.length() <= 6) {
            val |= 0xFF000000L;
        }
        return tint(tintIndex, (int) val);
    }

    public Definition tints(Map<Integer, Integer> tintColors) {
        tintColors.forEach(this::tint);
        return this;
    }

    public Definition color(int tintIndex, int color) {
        return tint(tintIndex, color);
    }

    public Definition color(int tintIndex, int r, int g, int b) {
        return tint(tintIndex, r, g, b);
    }

    public Definition color(int tintIndex, int a, int r, int g, int b) {
        return tint(tintIndex, a, r, g, b);
    }

    public Definition color(int tintIndex, String hexColor) {
        return tint(tintIndex, hexColor);
    }

    public Definition colors(Map<Integer, Integer> tintColors) {
        return tints(tintColors);
    }

    public Definition stackSize(int count, Consumer<Definition> consumer) {
        return condition(Condition.stackSize(count), consumer);
    }

    public Definition stackSize(float percentage, Consumer<Definition> consumer) {
        return condition(Condition.stackSize(percentage), consumer);
    }

    public Definition notStackSize(int count, Consumer<Definition> consumer) {
        return notCondition(Condition.stackSize(count), consumer);
    }

    public Definition notStackSize(float percentage, Consumer<Definition> consumer) {
        return notCondition(Condition.stackSize(percentage), consumer);
    }

    public Definition isFluidContainer(Consumer<Definition> consumer) {
        return condition(Condition.isFluidContainer(), consumer);
    }

    public Definition isFluidContainer(boolean requireNotEmpty, Consumer<Definition> consumer) {
        return condition(Condition.isFluidContainer(requireNotEmpty), consumer);
    }

    public Definition fluidContainer(Consumer<Definition> consumer) {
        return isFluidContainer(consumer);
    }

    public Definition fluidContainer(boolean requireNotEmpty, Consumer<Definition> consumer) {
        return isFluidContainer(requireNotEmpty, consumer);
    }

    public Definition notFluidContainer(Consumer<Definition> consumer) {
        return notCondition(Condition.isFluidContainer(), consumer);
    }

    public Definition notFluidContainer(boolean requireNotEmpty, Consumer<Definition> consumer) {
        return notCondition(Condition.isFluidContainer(requireNotEmpty), consumer);
    }

    public Definition condition(Condition condition, Consumer<Definition> consumer) {
        Definition nested = new Definition();
        consumer.accept(nested);
        this.conditions.add(new ConditionDefinition(condition, nested));
        return this;
    }

    public Definition condition(Condition condition, Definition nested) {
        this.conditions.add(new ConditionDefinition(condition, nested));
        return this;
    }

    public Definition notCondition(Condition condition, Consumer<Definition> consumer) {
        return condition(condition.not(), consumer);
    }

    public Definition notCondition(Condition condition, Definition nested) {
        return condition(condition.not(), nested);
    }

    public Definition hasFluid(Consumer<Definition> consumer) {
        return condition(Condition.hasFluid(), consumer);
    }

    public Definition notHasFluid(Consumer<Definition> consumer) {
        return notCondition(Condition.hasFluid(), consumer);
    }

    public Definition containsFluid(Consumer<Definition> consumer) {
        return condition(Condition.containsFluid(), consumer);
    }

    public Definition notContainsFluid(Consumer<Definition> consumer) {
        return notCondition(Condition.containsFluid(), consumer);
    }

    public Definition isPlacematBlock(String blockOrTag, Consumer<Definition> consumer) {
        return condition(Condition.isPlacematBlock(blockOrTag), consumer);
    }

    public Definition isPlacematBlock(ResourceLocation block, Consumer<Definition> consumer) {
        return condition(Condition.isPlacematBlock(block), consumer);
    }

    public Definition isPlacematBlock(TagKey<Block> tag, Consumer<Definition> consumer) {
        return condition(Condition.isPlacematBlock(tag), consumer);
    }

    public Definition notPlacematBlock(String blockOrTag, Consumer<Definition> consumer) {
        return notCondition(Condition.isPlacematBlock(blockOrTag), consumer);
    }

    public Definition isRotten(Consumer<Definition> consumer) {
        return condition(Condition.isRotten(), consumer);
    }

    public Definition notRotten(Consumer<Definition> consumer) {
        return notCondition(Condition.isRotten(), consumer);
    }

    public Definition isPlacementRange(int rangeIndex, Consumer<Definition> consumer) {
        return condition(Condition.isPlacementRange(rangeIndex), consumer);
    }

    public Definition notPlacementRange(int rangeIndex, Consumer<Definition> consumer) {
        return notCondition(Condition.isPlacementRange(rangeIndex), consumer);
    }

    public Definition hasTrait(ResourceLocation trait, Consumer<Definition> consumer) {
        return condition(Condition.hasTrait(trait), consumer);
    }

    public Definition hasTrait(String trait, Consumer<Definition> consumer) {
        return condition(Condition.hasTrait(trait), consumer);
    }

    public Definition notTrait(ResourceLocation trait, Consumer<Definition> consumer) {
        return notCondition(Condition.hasTrait(trait), consumer);
    }

    public Definition notTrait(String trait, Consumer<Definition> consumer) {
        return notCondition(Condition.hasTrait(trait), consumer);
    }

    public Definition isItem(String itemOrTag, Consumer<Definition> consumer) {
        return condition(Condition.isItem(itemOrTag), consumer);
    }

    public Definition isItem(ResourceLocation item, Consumer<Definition> consumer) {
        return condition(Condition.isItem(item), consumer);
    }

    public Definition isItem(TagKey<Item> tag, Consumer<Definition> consumer) {
        return condition(Condition.isItem(tag), consumer);
    }

    public Definition notItem(String itemOrTag, Consumer<Definition> consumer) {
        return notCondition(Condition.isItem(itemOrTag), consumer);
    }

    public Definition isBlockState(String property, String value, Consumer<Definition> consumer) {
        return condition(Condition.isBlockState(property, value), consumer);
    }

    public Definition notBlockState(String property, String value, Consumer<Definition> consumer) {
        return notCondition(Condition.isBlockState(property, value), consumer);
    }

    public List<ConditionDefinition> getConditions() {
        return Collections.unmodifiableList(conditions);
    }
}
