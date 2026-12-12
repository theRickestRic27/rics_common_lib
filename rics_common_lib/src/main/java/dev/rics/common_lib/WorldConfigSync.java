package dev.rics.common_lib;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.permissions.Permissions;

/**
 * Operator Save packet + JOIN push + client apply for world-scoped config
 * ({@code config-sync-to-server.mdc}). Each mod owns its payload type and codec;
 * this class wires the common behaviour.
 *
 * <p>Call {@link #register} from the mod's common {@code ModInitializer}.
 * Client receivers are attached by this library's client entrypoint after every
 * main initializer has run.
 */
public final class WorldConfigSync {
    private static final List<ClientPending<?>> CLIENT_PENDING = new ArrayList<>();
    private static volatile boolean clientReady;

    private WorldConfigSync() {}

    /**
     * Callbacks for one config payload type. {@link #applyOnWorld} must validate
     * ranges itself or rely on {@link #valid}; it should write the world's config file.
     */
    public interface Handler<P extends CustomPacketPayload> {
        /** Reject bad packets before apply (type, range, array length). */
        boolean valid(P packet);

        /**
         * Apply on the dedicated / integrated world thread and persist.
         * Throw on I/O failure; the player gets {@link #saveFailedMessage}.
         */
        void applyOnWorld(P packet) throws Exception;

        /** Snapshot of the values currently in use on the world. */
        P current();

        /** Apply world values on the client (memory only; do not write the local file). */
        void applyOnClient(P packet);

        /** After disconnect from a multiplayer world that had pushed values, reload the local file. */
        void reloadLocal();

        /** Chat when a non-operator tries to Save. */
        String deniedMessage();

        /** Chat after a successful operator Save. */
        String savedMessage();

        default String saveFailedMessage(Exception ex) {
            return "Could not save the settings: " + ex.getMessage();
        }
    }

    /**
     * Registers serverbound + clientbound payload, operator Save handler, JOIN push,
     * and queues the client receiver for {@link #attachClientHandlers}.
     */
    public static <P extends CustomPacketPayload> void register(
            CustomPacketPayload.Type<P> type,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            Handler<P> handler) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(codec, "codec");
        Objects.requireNonNull(handler, "handler");

        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        PayloadTypeRegistry.clientboundPlay().register(type, codec);

        ServerPlayNetworking.registerGlobalReceiver(type, (packet, context) -> {
            var player = context.player();
            if (!player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
                player.sendSystemMessage(Component.literal(handler.deniedMessage()));
                return;
            }
            if (!handler.valid(packet)) return;
            try {
                handler.applyOnWorld(packet);
            } catch (Exception ex) {
                player.sendSystemMessage(Component.literal(handler.saveFailedMessage(ex)));
                return;
            }
            var server = context.server();
            P current = handler.current();
            for (var p : server.getPlayerList().getPlayers()) {
                if (ServerPlayNetworking.canSend(p, type)) ServerPlayNetworking.send(p, current);
            }
            player.sendSystemMessage(Component.literal(handler.savedMessage()));
        });

        ServerPlayConnectionEvents.JOIN.register((connection, sender, server) -> {
            if (!server.isSingleplayer()) sender.sendPacket(handler.current());
        });

        synchronized (CLIENT_PENDING) {
            CLIENT_PENDING.add(new ClientPending<>(type, handler));
        }
        if (clientReady && FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            attachClientHandlers();
        }
    }

    /** Convenience when valid is a separate predicate. */
    public static <P extends CustomPacketPayload> void register(
            CustomPacketPayload.Type<P> type,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            Predicate<P> valid,
            WorldApplier<P> applyOnWorld,
            Supplier<P> current,
            ClientApplier<P> applyOnClient,
            Runnable reloadLocal,
            String deniedMessage,
            String savedMessage) {
        register(type, codec, new Handler<>() {
            @Override public boolean valid(P packet) { return valid.test(packet); }
            @Override public void applyOnWorld(P packet) throws Exception { applyOnWorld.apply(packet); }
            @Override public P current() { return current.get(); }
            @Override public void applyOnClient(P packet) { applyOnClient.apply(packet); }
            @Override public void reloadLocal() { reloadLocal.run(); }
            @Override public String deniedMessage() { return deniedMessage; }
            @Override public String savedMessage() { return savedMessage; }
        });
    }

    @FunctionalInterface
    public interface WorldApplier<P> {
        void apply(P packet) throws Exception;
    }

    @FunctionalInterface
    public interface ClientApplier<P> {
        void apply(P packet);
    }

    /**
     * Called once from this library's client entrypoint. Idempotent for already-attached
     * entries; safe if no consumer registered anything.
     */
    public static void attachClientHandlers() {
        clientReady = true;
        List<ClientPending<?>> copy;
        synchronized (CLIENT_PENDING) {
            if (CLIENT_PENDING.isEmpty()) return;
            copy = new ArrayList<>(CLIENT_PENDING);
            CLIENT_PENDING.clear();
        }
        for (ClientPending<?> pending : copy) {
            pending.attach();
        }
    }

    private record ClientPending<P extends CustomPacketPayload>(
            CustomPacketPayload.Type<P> type, Handler<P> handler) {
        void attach() {
            WorldConfigSyncClientAttach.attach(type, handler);
        }
    }
}
