package net.fivew14.xaerosync.networking;

import net.fivew14.xaerosync.networking.packets.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class XaeroSyncNetworking {
    public static final String PROTOCOL = "1";

    public static void init() {
        // Kept for common setup symmetry; payloads are registered on the mod event bus.
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL);

        registrar.playToClient(S2CSyncConfigPacket.TYPE, S2CSyncConfigPacket.STREAM_CODEC, S2CSyncConfigPacket::handle);
        registrar.playToClient(S2CRegistryChunkPacket.TYPE, S2CRegistryChunkPacket.STREAM_CODEC, S2CRegistryChunkPacket::handle);
        registrar.playToClient(S2CRegistryUpdatePacket.TYPE, S2CRegistryUpdatePacket.STREAM_CODEC, S2CRegistryUpdatePacket::handle);
        registrar.playToClient(S2CChunkDataPacket.TYPE, S2CChunkDataPacket.STREAM_CODEC, S2CChunkDataPacket::handle);
        registrar.playToClient(S2CUploadResultPacket.TYPE, S2CUploadResultPacket.STREAM_CODEC, S2CUploadResultPacket::handle);

        registrar.playToServer(C2SRequestChunksPacket.TYPE, C2SRequestChunksPacket.STREAM_CODEC, C2SRequestChunksPacket::handle);
        registrar.playToServer(C2SUploadChunkPacket.TYPE, C2SUploadChunkPacket.STREAM_CODEC, C2SUploadChunkPacket::handle);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }
}
