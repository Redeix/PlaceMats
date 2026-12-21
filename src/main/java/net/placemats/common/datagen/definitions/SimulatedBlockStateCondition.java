package net.placemats.common.datagen.definitions;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Condition that checks whether a placed item's simulated {@link BlockState} has a specific property value.
 */
public record SimulatedBlockStateCondition(String property, String value) implements Condition {

    @Override
    public ConditionType getType() {
        return ConditionType.IS_BLOCK_STATE;
    }

    @Override
    public boolean test(ConditionContext context) {
        BlockState simulated = context.simulatedState();
        if (simulated == null) {
            return false;
        }
        Property<?> prop = simulated.getBlock().getStateDefinition().getProperty(property);
        if (prop == null || !simulated.hasProperty(prop)) {
            return false;
        }
        return getPropertyValueName(simulated, prop).equals(value);
    }

    private static <T extends Comparable<T>> String getPropertyValueName(BlockState state, Property<T> prop) {
        return prop.getName(state.getValue(prop));
    }

    @Override
    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("condition", getType().getId().toString());
        json.addProperty("property", property);
        json.addProperty("value", value);
        return json;
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeEnum(getType());
        buffer.writeUtf(property);
        buffer.writeUtf(value);
    }
}
