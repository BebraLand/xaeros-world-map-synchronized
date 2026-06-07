package net.fivew14.xaerosync.networking.packets;

import net.fivew14.xaerosync.XaeroSync;
import net.fivew14.xaerosync.server.XaeroSyncServer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Client -> Server: Requests specific chunks from the server.
 * Client sends this after receiving registry data and determining which chunks it needs.
 */
public class C2SRequestChunksPacket implements CustomPacketPayload {
    public static final Type<C2SRequestChunksPacket> TYPE = new Type<>(XaeroSync.id("request_chunks"));
    public static final StreamCodec<RegistryFriendlyByteBuf, C2SRequestChunksPacket> STREAM_CODEC =
            CustomPacketPayload.codec(C2SRequestChunksPacket::encode, C2SRequestChunksPacket::decode);

    /**
     * A single chunk request.
     */
    public record ChunkRequest(String dimension, int x, int z) {
        public static void encode(ChunkRequest request, FriendlyByteBuf buf) {
            buf.writeUtf(request.dimension);
            buf.writeVarInt(request.x);
            buf.writeVarInt(request.z);
        }

        public static ChunkRequest decode(FriendlyByteBuf buf) {
            return new ChunkRequest(
                    buf.readUtf(),
                    buf.readVarInt(),
                    buf.readVarInt()
            );
        }
    }

    private final List<ChunkRequest> requests;

    public C2SRequestChunksPacket(List<ChunkRequest> requests) {
        this.requests = requests;
    }

    public static void encode(C2SRequestChunksPacket packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.requests.size());
        for (ChunkRequest request : packet.requests) {
            ChunkRequest.encode(request, buf);
        }
    }

    public static C2SRequestChunksPacket decode(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<ChunkRequest> requests = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            requests.add(ChunkRequest.decode(buf));
        }
        return new C2SRequestChunksPacket(requests);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(C2SRequestChunksPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> XaeroSyncServer.handleChunkRequest(packet, ctx));
    }

    // Getters
    public List<ChunkRequest> getRequests() {
        return requests;
    }
}
