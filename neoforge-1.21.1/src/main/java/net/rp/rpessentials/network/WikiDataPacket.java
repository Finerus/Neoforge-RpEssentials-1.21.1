package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.wiki.WikiServer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Packet SERVER → CLIENT, answer to a {@link WikiRequestPacket}: an image of the server ({@code bytes} empty when it
 * does not exist), or the values of variables.
 */
public record WikiDataPacket(String image, byte[] bytes, Map<String, String> values) implements CustomPacketPayload {

    public static WikiDataPacket image(String name, byte[] bytes) {
        return new WikiDataPacket(name, bytes == null ? new byte[0] : bytes, Map.of());
    }

    public static WikiDataPacket values(Map<String, String> values) {
        return new WikiDataPacket("", new byte[0], values);
    }

    public static final Type<WikiDataPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "wiki_data"));

    public static final StreamCodec<FriendlyByteBuf, WikiDataPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WikiDataPacket decode(FriendlyByteBuf buf) {
            String image = buf.readUtf(64);
            byte[] bytes = buf.readByteArray(WikiServer.MAX_IMAGE);
            int n = Math.min(buf.readVarInt(), 64);
            Map<String, String> values = new LinkedHashMap<>();
            for (int i = 0; i < n; i++) values.put(buf.readUtf(64), buf.readUtf(1024));
            return new WikiDataPacket(image, bytes, values);
        }

        @Override
        public void encode(FriendlyByteBuf buf, WikiDataPacket p) {
            buf.writeUtf(p.image(), 64);
            buf.writeByteArray(p.bytes());
            buf.writeVarInt(Math.min(p.values().size(), 64));
            int i = 0;
            for (Map.Entry<String, String> e : p.values().entrySet()) {
                if (i++ >= 64) break;
                String v = e.getValue();
                buf.writeUtf(e.getKey(), 64);
                buf.writeUtf(v.length() > 1024 ? v.substring(0, 1024) : v, 1024);
            }
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnClient(WikiDataPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) return;
            if (!packet.image().isEmpty()) net.rp.rpessentials.client.WikiClientData.receiveImage(packet.image(), packet.bytes());
            else net.rp.rpessentials.client.WikiClientData.receiveValues(packet.values());
        });
    }
}
