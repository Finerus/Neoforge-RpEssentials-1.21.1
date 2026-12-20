package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.api.RpPlaceholders;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.wiki.WikiServer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Packet CLIENT → SERVER, from the wiki screen: an image of the server ({@code wiki/images/<name>}) or the values of
 * variables ({@code %rpessentials:<name>%}) for the page shown. The answer is a {@link WikiDataPacket}.
 */
public record WikiRequestPacket(boolean image, List<String> names) implements CustomPacketPayload {

    private static final int MAX_NAMES = 32;

    public static final Type<WikiRequestPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "wiki_request"));

    public static final StreamCodec<FriendlyByteBuf, WikiRequestPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WikiRequestPacket decode(FriendlyByteBuf buf) {
            boolean image = buf.readBoolean();
            int n = buf.readVarInt();
            if (n < 0 || n > MAX_NAMES) throw new io.netty.handler.codec.DecoderException("Too many names: " + n);
            List<String> names = new ArrayList<>(n);
            for (int i = 0; i < n; i++) names.add(buf.readUtf(64));
            return new WikiRequestPacket(image, names);
        }

        @Override
        public void encode(FriendlyByteBuf buf, WikiRequestPacket p) {
            buf.writeBoolean(p.image());
            int n = Math.min(p.names().size(), MAX_NAMES);
            buf.writeVarInt(n);
            for (int i = 0; i < n; i++) buf.writeUtf(p.names().get(i), 64);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnServer(WikiRequestPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player) || !RpModule.WIKI.on()) return;
            if (packet.image()) {
                if (!net.rp.rpessentials.module.Modules.wikiAllowed(player.createCommandSourceStack())) return;
                for (String name : packet.names().subList(0, Math.min(4, packet.names().size()))) {
                    // 32 images a minute at most for each player (a page shows a few; each one is asked once).
                    if (!PacketGuard.allow(player, "wiki_image", 32, 60_000L)) return;
                    byte[] bytes = WikiServer.image(name);
                    PacketDistributor.sendToPlayer(player, WikiDataPacket.image(name, bytes));
                }
                return;
            }
            // Variables of the player themself: what any command of theirs could show them.
            Map<String, String> values = new LinkedHashMap<>();
            for (String name : packet.names()) {
                String v = RpPlaceholders.get(player, name);
                if (v != null) values.put(name, v);
            }
            PacketDistributor.sendToPlayer(player, WikiDataPacket.values(values));
        });
    }
}
