package dev.rics.common_lib;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client-only wiring for {@link WorldConfigSync}. Kept in a separate class so the
 * dedicated server never loads Fabric client networking.
 */
@Environment(EnvType.CLIENT)
final class WorldConfigSyncClientAttach {
    private WorldConfigSyncClientAttach() {}

    static <P extends CustomPacketPayload> void attach(
            CustomPacketPayload.Type<P> type, WorldConfigSync.Handler<P> handler) {
        final boolean[] fromServer = { false };
        ClientPlayNetworking.registerGlobalReceiver(type, (packet, context) -> {
            if (context.client().getSingleplayerServer() != null || !handler.valid(packet)) return;
            handler.applyOnClient(packet);
            fromServer[0] = true;
        });
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> {
            if (!fromServer[0]) return;
            fromServer[0] = false;
            handler.reloadLocal();
        });
    }
}
