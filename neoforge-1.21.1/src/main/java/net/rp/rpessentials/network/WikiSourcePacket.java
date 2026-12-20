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

import java.util.ArrayList;
import java.util.List;

/**
 * Packet SERVER → CLIENT, answer to {@link WikiEditPacket} OPEN: the text of a page to change it in the editor (the
 * file of the server with its header, or the text the players read), the language it is for ("" = every language),
 * the languages that have a file, and whether the page exists.
 */
/**
 * {@code asked} and {@code base}: what the editor sends back with its save to detect a change made meanwhile;
 * {@code conflict}: the save was refused because of one, {@code content} is the text of the editor.
 */
public record WikiSourcePacket(String id, String lang, String content, List<String> fileLangs, boolean exists,
                               String asked, int base, boolean conflict) implements CustomPacketPayload {

    public static final Type<WikiSourcePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "wiki_source"));

    public static final StreamCodec<FriendlyByteBuf, WikiSourcePacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WikiSourcePacket decode(FriendlyByteBuf buf) {
            String id = buf.readUtf(128);
            String lang = buf.readUtf(16);
            String content = buf.readUtf(WikiServer.MAX_TEXT);
            int n = Math.min(buf.readVarInt(), 64);
            List<String> langs = new ArrayList<>(n);
            for (int i = 0; i < n; i++) langs.add(buf.readUtf(16));
            return new WikiSourcePacket(id, lang, content, langs, buf.readBoolean(), buf.readUtf(16), buf.readInt(), buf.readBoolean());
        }

        @Override
        public void encode(FriendlyByteBuf buf, WikiSourcePacket p) {
            buf.writeUtf(p.id(), 128);
            buf.writeUtf(p.lang(), 16);
            String c = p.content();
            buf.writeUtf(c.length() > WikiServer.MAX_TEXT ? c.substring(0, WikiServer.MAX_TEXT) : c, WikiServer.MAX_TEXT);
            int n = Math.min(p.fileLangs().size(), 64);
            buf.writeVarInt(n);
            for (int i = 0; i < n; i++) buf.writeUtf(p.fileLangs().get(i), 16);
            buf.writeBoolean(p.exists());
            buf.writeUtf(p.asked(), 16);
            buf.writeInt(p.base());
            buf.writeBoolean(p.conflict());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnClient(WikiSourcePacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) return;
            ClientGuiOpener.openWikiEditor(packet);
        });
    }
}
