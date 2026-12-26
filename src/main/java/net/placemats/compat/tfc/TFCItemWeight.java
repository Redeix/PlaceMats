package net.placemats.compat.tfc;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * Mirror of TFC's {@code Weight} enum.
 */
public enum TFCItemWeight {
    VERY_LIGHT,
    LIGHT,
    MEDIUM,
    HEAVY,
    VERY_HEAVY;

    @Nullable
    public static TFCItemWeight fromString(@Nullable String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        for (TFCItemWeight value : values()) {
            if (value.name().equals(normalized)) {
                return value;
            }
        }
        return null;
    }
}
