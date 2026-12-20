package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.wiki.WikiIndex;
import net.rp.rpessentials.wiki.WikiServer;

import java.util.ArrayList;
import java.util.List;

/**
 * Packet SERVER → CLIENT: the list of the wiki pages and the texts of the server (see WikiServer), in several parts
 * when it is big. The list is in the first part; the client uses it once the last part arrived.
 */
public record WikiSyncPacket(int part, int parts, List<WikiIndex.Page> pages, List<Text> texts) implements CustomPacketPayload {

    /** Text of a page written on the server; {@code lang} "" = every language. */
    public record Text(String id, String lang, String text) {}

    /** Characters of text in one part (a packet holds at most 1 MiB, and a character up to 3 bytes). */
    private static final int PART_CHARS = 200_000;

    public static final Type<WikiSyncPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "wiki_sync"));

    public static final StreamCodec<FriendlyByteBuf, WikiSyncPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WikiSyncPacket decode(FriendlyByteBuf buf) {
            int part = buf.readVarInt(), parts = buf.readVarInt();
            int n = Math.min(buf.readVarInt(), 4096);
            List<WikiIndex.Page> pages = new ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                pages.add(new WikiIndex.Page(buf.readUtf(64), buf.readUtf(64), buf.readUtf(128), strings(buf), strings(buf),
                        buf.readUtf(128), buf.readBoolean(), buf.readVarInt()));
            }
            int t = Math.min(buf.readVarInt(), 8192);
            List<Text> texts = new ArrayList<>(t);
            for (int i = 0; i < t; i++) texts.add(new Text(buf.readUtf(64), buf.readUtf(16), buf.readUtf(WikiServer.MAX_TEXT)));
            return new WikiSyncPacket(part, parts, pages, texts);
        }

        @Override
        public void encode(FriendlyByteBuf buf, WikiSyncPacket p) {
            buf.writeVarInt(p.part());
            buf.writeVarInt(p.parts());
            buf.writeVarInt(p.pages().size());
            for (WikiIndex.Page page : p.pages()) {
                buf.writeUtf(page.namespace(), 64);
                buf.writeUtf(page.id(), 64);
                buf.writeUtf(page.section(), 128);
                writeStrings(buf, page.perms());
                writeStrings(buf, page.modules());
                buf.writeUtf(page.icon(), 128);
                buf.writeBoolean(page.hidden());
                buf.writeVarInt(page.order());
            }
            buf.writeVarInt(p.texts().size());
            for (Text t : p.texts()) {
                buf.writeUtf(t.id(), 64);
                buf.writeUtf(t.lang(), 16);
                buf.writeUtf(t.text(), WikiServer.MAX_TEXT);
            }
        }
    };

    private static List<String> strings(FriendlyByteBuf buf) {
        int n = Math.min(buf.readVarInt(), 64);
        List<String> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) out.add(buf.readUtf(64));
        return out;
    }

    private static void writeStrings(FriendlyByteBuf buf, List<String> l) {
        buf.writeVarInt(Math.min(l.size(), 64));
        for (int i = 0; i < Math.min(l.size(), 64); i++) buf.writeUtf(l.get(i), 64);
    }

    /** The packets to send: the list in the first one, the texts spread so that none is too big. */
    public static List<WikiSyncPacket> split(List<WikiIndex.Page> pages, List<Text> texts) {
        List<List<Text>> groups = new ArrayList<>();
        List<Text> cur = new ArrayList<>();
        int size = 0;
        for (Text t : texts) {
            if (!cur.isEmpty() && size + t.text().length() > PART_CHARS) {
                groups.add(cur);
                cur = new ArrayList<>();
                size = 0;
            }
            cur.add(t);
            size += t.text().length();
        }
        groups.add(cur);
        List<WikiSyncPacket> out = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) out.add(new WikiSyncPacket(i, groups.size(), i == 0 ? pages : List.of(), groups.get(i)));
        return out;
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnClient(WikiSyncPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) return;
            net.rp.rpessentials.client.WikiClientData.receive(packet);
        });
    }
}
