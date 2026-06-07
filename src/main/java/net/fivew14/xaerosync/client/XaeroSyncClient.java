package net.fivew14.xaerosync.client;

import net.fivew14.xaerosync.XaeroSync;
import net.fivew14.xaerosync.client.commands.XaeroSyncClientCommands;
import net.fivew14.xaerosync.client.sync.ClientSyncManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Client-side initialization and event handling for XaeroSync.
 */
public class XaeroSyncClient {

    private static boolean initialized = false;

    public static void init() {
        if (initialized) return;
        initialized = true;

        // Initialize the client sync manager
        ClientSyncManager.init();

        // Register event handlers
        NeoForge.EVENT_BUS.register(new ClientEventHandler());

        XaeroSync.LOGGER.info("XaeroSync client module initialized");
    }

    /**
     * Client-side event handler.
     */
    public static class ClientEventHandler {

        @SubscribeEvent
        public void onClientPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
            XaeroSync.LOGGER.info("Client player logging in");
            ClientSyncManager.getInstance().onConnect();
        }

        @SubscribeEvent
        public void onClientPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            XaeroSync.LOGGER.info("Client player logging out");
            ClientSyncManager.getInstance().onDisconnect();
        }

        @SubscribeEvent
        public void onClientTick(ClientTickEvent.Post event) {
            ClientSyncManager.getInstance().onTick();
        }

        @SubscribeEvent
        public void onRegisterClientCommands(RegisterClientCommandsEvent event) {
            XaeroSyncClientCommands.register(event.getDispatcher());
            XaeroSync.LOGGER.info("Registered client commands");
        }
    }
}
