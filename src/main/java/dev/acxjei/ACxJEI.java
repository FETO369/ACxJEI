package dev.acxjei;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Client-side search bridge between AnvilCraft's storage screens and JEI.
 */
@Mod(ACxJEI.MOD_ID)
public final class ACxJEI {
    public static final String MOD_ID = "acxjei";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ACxJEI() {
        LOGGER.info("ACxJEI loaded: AnvilCraft storage search <-> JEI search");
    }
}
