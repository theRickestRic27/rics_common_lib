package dev.rics.common_lib;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric entry for Ric's Common Lib (API jar; no gameplay). */
public final class RicsCommonLib implements ModInitializer {
    public static final String MOD_ID = "rics_common_lib";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Ric's Common Lib 0.1.0");
    }
}
