package dev.acxjei.client;

import dev.acxjei.ACxJEI;
import dev.acxjei.mixin.StorageScreenAccessor;
import dev.dubhe.anvilcraft.client.gui.screen.StorageScreen;
import mezz.jei.api.runtime.IIngredientFilter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps the JEI search and the search of AnvilCraft's real storage screen in sync.
 *
 * <p>JEI's current search wins when a storage screen is opened, matching AE2's
 * synchronized search behavior. After that, edits made in either box are copied
 * to the other box. Closing the storage screen stops synchronization, so searching
 * in JEI does not change the saved storage search while no storage screen is open.</p>
 */
@EventBusSubscriber(modid = ACxJEI.MOD_ID, value = Dist.CLIENT)
public final class StorageSearchSync {
    /** JEI's search box accepts 128 characters; AnvilCraft's box otherwise defaults to 32. */
    private static final int JEI_SEARCH_LENGTH = 128;

    private static @Nullable StorageScreen attachedScreen;
    private static @Nullable EditBox attachedSearch;
    private static String observedStorageText = "";
    private static String observedJeiText = "";
    private static boolean accessorFailureLogged;

    private StorageSearchSync() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        IIngredientFilter filter = JeiBridge.filter();
        if (!(minecraft.screen instanceof StorageScreen storage) || storage.isPreview()) {
            detach();
            return;
        }
        if (filter == null) {
            detach();
            return;
        }

        EditBox search = getSearch(storage);
        if (search == null) {
            detach();
            return;
        }
        ensureCapacity(search, JEI_SEARCH_LENGTH);

        String storageText = search.getValue();
        String jeiText = filter.getFilterText();
        if (attachedScreen != storage || attachedSearch != search) {
            attach(storage, search, filter, storageText, jeiText);
            return;
        }

        boolean storageChanged = !storageText.equals(observedStorageText);
        boolean jeiChanged = !jeiText.equals(observedJeiText);
        if (!storageChanged && !jeiChanged) {
            return;
        }

        // Both boxes cannot normally be typed into in one tick. If another mod updates
        // both between ticks, the storage box is the local, directly visible choice.
        if (storageChanged) {
            observedStorageText = storageText;
            observedJeiText = storageText;
            filter.setFilterText(storageText);
            // JEI may normalize the value or notify other listeners synchronously.
            observedJeiText = filter.getFilterText();
            observedStorageText = search.getValue();
        } else {
            adoptJeiText(search, jeiText);
        }
    }

    private static void attach(
        StorageScreen storage,
        EditBox search,
        IIngredientFilter filter,
        String storageText,
        String jeiText
    ) {
        attachedScreen = storage;
        attachedSearch = search;
        observedStorageText = storageText;
        observedJeiText = jeiText;
        if (!storageText.equals(jeiText)) {
            // Set the observed JEI value before setValue: AnvilCraft's responder runs
            // synchronously and may notify clients that cause another text update.
            adoptJeiText(search, jeiText);
        }
        observedJeiText = filter.getFilterText();
    }

    private static void adoptJeiText(EditBox search, String jeiText) {
        // Do not let EditBox#setValue silently truncate a longer JEI query.
        ensureCapacity(search, Math.max(JEI_SEARCH_LENGTH, jeiText.length()));
        observedJeiText = jeiText;
        search.setValue(jeiText);
        // setValue runs AnvilCraft's responder, which updates its setting and reorders.
        observedStorageText = search.getValue();
    }

    private static @Nullable EditBox getSearch(StorageScreen storage) {
        try {
            return ((StorageScreenAccessor) storage).acxjei$getSearch();
        } catch (RuntimeException | LinkageError error) {
            if (!accessorFailureLogged) {
                accessorFailureLogged = true;
                ACxJEI.LOGGER.error(
                    "ACxJEI could not access AnvilCraft's storage search field; search synchronization is disabled",
                    error
                );
            }
            return null;
        }
    }

    private static void ensureCapacity(EditBox search, int requiredLength) {
        // EditBox#getMaxLength is private in vanilla. Keep at least the current text length
        // whenever raising the limit so setMaxLength cannot truncate it.
        search.setMaxLength(Math.max(requiredLength, search.getValue().length()));
    }

    private static void detach() {
        attachedScreen = null;
        attachedSearch = null;
    }
}
