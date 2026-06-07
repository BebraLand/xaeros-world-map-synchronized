package net.fivew14.xaerosync.networking.packets;

import net.fivew14.xaerosync.XaeroSync;
import net.fivew14.xaerosync.client.sync.ClientSyncManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Server -> Client: Broadcasts a single chunk registry update to all players.
 * Sent when a player uploads a new/updated chunk so other players can download it.
 */
public class S2CRegistryUpdatePacket implements CustomPacketPayload {
    public static final Type<S2CRegistryUpdatePacket> TYPE = new Type<>(XaeroSync.id("registry_update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, S2CRegistryUpdatePacket> STREAM_CODEC =
            CustomPacketPayload.codec(S2CRegistryUpdatePacket::encode, S2CRegistryUpdatePacket::decode);

    private final String dimension;
    private final int x;
    private final int z;
    private final long timestamp;

    public S2CRegistryUpdatePacket(String dimension, int x, int z, long timestamp) {
        this.dimension = dimension;
        this.x = x;
        this.z = z;
        this.timestamp = timestamp;
    }

    public static void encode(S2CRegistryUpdatePacket packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.dimension);
        buf.writeVarInt(packet.x);
        buf.writeVarInt(packet.z);
        buf.writeVarLong(packet.timestamp);
    }

    public static S2CRegistryUpdatePacket decode(FriendlyByteBuf buf) {
        return new S2CRegistryUpdatePacket(
                buf.readUtf(),
                buf.readVarInt(),
                buf.readVarInt(),
                buf.readVarLong()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(S2CRegistryUpdatePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ClientSyncManager manager = ClientSyncManager.getInstance();
            if (manager != null) {
                manager.handleRegistryUpdate(packet);
            } else {
                XaeroSync.LOGGER.warn("ClientSyncManager not initialized, ignoring registry update packet");
            }
        });
    }

    // Getters
    public String getDimension() {
        return dimension;
    }

    public int getX() {
        return x;
    }

    public int getZ() {
        return z;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
