package net.fivew14.xaerosync.server;

import net.fivew14.xaerosync.XaeroSync;
import net.fivew14.xaerosync.networking.packets.C2SRequestChunksPacket;
import net.fivew14.xaerosync.networking.packets.C2SUploadChunkPacket;
import net.fivew14.xaerosync.server.commands.XaeroSyncCommands;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server-side initialization and event handling for XaeroSync.
 */
public class XaeroSyncServer {

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;

        // Register event handlers (network packets are registered in common setup)
        NeoForge.EVENT_BUS.register(new ServerEventHandler());

        XaeroSync.LOGGER.info("XaeroSync server module initialized");
    }

    /**
     * Server-side event handler.
     */
    public static class ServerEventHandler {

        @SubscribeEvent
        public void onServerStarted(ServerStartedEvent event) {
            ServerSyncManager.init(event.getServer());
            XaeroSync.LOGGER.info("Server sync manager started");
        }

        @SubscribeEvent
        public void onServerStopping(ServerStoppingEvent event) {
            ServerSyncManager.shutdown();
            XaeroSync.LOGGER.info("Server sync manager stopped");
        }

        @SubscribeEvent
        public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                ServerSyncManager manager = ServerSyncManager.getInstance();
                if (manager != null) {
                    manager.onPlayerJoin(player);
                }
            }
        }

        @SubscribeEvent
        public void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                ServerSyncManager manager = ServerSyncManager.getInstance();
                if (manager != null) {
                    manager.onPlayerLeave(player);
                }
            }
        }

        @SubscribeEvent
        public void onServerTick(ServerTickEvent.Post event) {
            ServerSyncManager manager = ServerSyncManager.getInstance();
            if (manager != null) {
                manager.onTick();
            }
        }

        @SubscribeEvent
        public void onRegisterCommands(RegisterCommandsEvent event) {
            XaeroSyncCommands.register(event.getDispatcher());
            XaeroSync.LOGGER.info("Registered admin commands");
        }
    }

    /**
     * Handle chunk request packet from client.
     * Called from the packet handler.
     */
    public static void handleChunkRequest(C2SRequestChunksPacket packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
        }

        ServerSyncManager manager = ServerSyncManager.getInstance();
        if (manager != null) {
            manager.handleChunkRequest(player, packet);
        }
    }

    /**
     * Handle chunk upload packet from client.
     * Called from the packet handler.
     */
    public static void handleChunkUpload(C2SUploadChunkPacket packet, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player)) {
            return;
        }

        ServerSyncManager manager = ServerSyncManager.getInstance();
        if (manager != null) {
            manager.handleChunkUpload(player, packet);
        }
    }
}
