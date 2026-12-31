package dev.acxjei.client;

import mezz.jei.api.runtime.IIngredientFilter;
import org.jetbrains.annotations.Nullable;

/**
 * Holds the API exposed by JEI after its client runtime is ready.
 */
public final class JeiBridge {
    private static volatile @Nullable IIngredientFilter filter;

    private JeiBridge() {
    }

    public static @Nullable IIngredientFilter filter() {
        return filter;
    }

    public static void setFilter(@Nullable IIngredientFilter newFilter) {
        filter = newFilter;
    }
}
