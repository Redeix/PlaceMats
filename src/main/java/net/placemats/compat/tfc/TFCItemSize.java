package net.placemats.compat.tfc;

import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * Mirror of TFC's {@code Size} enum.
 */
public enum TFCItemSize {
    TINY,
    VERY_SMALL,
    SMALL,
    NORMAL,
    LARGE,
    VERY_LARGE,
    HUGE;

    @Nullable
    public static TFCItemSize fromString(@Nullable String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        for (TFCItemSize value : values()) {
            if (value.name().equals(normalized)) {
                return value;
            }
        }
        return null;
    }
}
