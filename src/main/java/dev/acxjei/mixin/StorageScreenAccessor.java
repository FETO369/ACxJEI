package dev.acxjei.mixin;

import dev.dubhe.anvilcraft.client.gui.screen.StorageScreen;
import net.minecraft.client.gui.components.EditBox;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the search widget AnvilCraft creates for its unified storage screen.
 * Calling EditBox#setValue runs AnvilCraft's responder, which persists the query
 * and asks the server to re-sort the storage.
 */
@Mixin(value = StorageScreen.class, remap = false)
public interface StorageScreenAccessor {
    @Accessor(value = "search", remap = false)
    @Nullable EditBox acxjei$getSearch();
}
