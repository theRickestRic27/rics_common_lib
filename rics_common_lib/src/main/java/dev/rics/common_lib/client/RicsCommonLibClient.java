package dev.rics.common_lib.client;

import dev.rics.common_lib.WorldConfigSync;
import net.fabricmc.api.ClientModInitializer;

/** Client entry: attach queued world-config receivers. Keybind tick is registered on first use. */
public final class RicsCommonLibClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WorldConfigSync.attachClientHandlers();
    }
}
