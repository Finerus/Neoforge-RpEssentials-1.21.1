package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;
import net.rp.rpessentials.wiki.WikiServer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Packet CLIENT → SERVER, from the editor of the wiki (permission {@code wiki.edit}):
 * <ul>
 *   <li>OPEN: asks for the text of a page to change it; the answer is a {@link WikiSourcePacket}.</li>
 *   <li>SAVE: writes the page in config/rpessentials/wiki/, sent in parts ({@link #CHUNK} characters each).</li>
 *   <li>DELETE: deletes the file of the page for that language.</li>
 * </ul>
 * {@code lang}: "" for every language, else a language (fr_fr).
 */
public record WikiEditPacket(Action action, String id, String lang, int part, int total, String text, String asked, int base)
        implements CustomPacketPayload {

    public enum Action { OPEN, SAVE, DELETE }

    public static final int CHUNK = 8000;
    private static final int MAX_PARTS = WikiServer.MAX_TEXT / CHUNK + 1;

    /** A save being received: the text so far, the page, and the next part expected. */
    private record Pending(StringBuilder text, String id, String lang, int total, int[] next) {}

    /** Parts of a save received so far, by player. */
    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    public static final Type<WikiEditPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "wiki_edit"));

    public static final StreamCodec<FriendlyByteBuf, WikiEditPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public WikiEditPacket decode(FriendlyByteBuf buf) {
            Action action = buf.readEnum(Action.class);
            String id = buf.readUtf(128);
            String lang = buf.readUtf(16);
            int part = buf.readVarInt(), total = buf.readVarInt();
            String text = buf.readUtf(CHUNK);
            return new WikiEditPacket(action, id, lang, part, total, text, buf.readUtf(16), buf.readInt());
        }

        @Override
        public void encode(FriendlyByteBuf buf, WikiEditPacket p) {
            buf.writeEnum(p.action());
            buf.writeUtf(p.id(), 128);
            buf.writeUtf(p.lang(), 16);
            buf.writeVarInt(p.part());
            buf.writeVarInt(p.total());
            buf.writeUtf(p.text(), CHUNK);
            buf.writeUtf(p.asked(), 16);
            buf.writeInt(p.base());
        }
    };

    /**
     * The packets that send a whole text (one at least, even when it is empty). {@code asked} and {@code base}: the
     * language asked when the editor opened and {@link WikiServer#version} of the text it got then; the save is refused
     * when the page changed since. {@link #FORCE}: written anyway.
     */
    public static List<WikiEditPacket> save(String id, String lang, String content, String asked, int base) {
        List<WikiEditPacket> out = new ArrayList<>();
        int total = Math.max(1, (content.length() + CHUNK - 1) / CHUNK);
        for (int i = 0; i < total; i++) {
            out.add(new WikiEditPacket(Action.SAVE, id, lang, i, total,
                    content.substring(i * CHUNK, Math.min(content.length(), (i + 1) * CHUNK)), asked, base));
        }
        return out;
    }

    /** Base of a save that overwrites whatever the page is now. */
    public static final int FORCE = Integer.MIN_VALUE;

    public static WikiEditPacket open(String id, String lang) {
        return new WikiEditPacket(Action.OPEN, id, lang, 0, 1, "", "", 0);
    }

    public static WikiEditPacket delete(String id, String lang) {
        return new WikiEditPacket(Action.DELETE, id, lang, 0, 1, "", "", 0);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnServer(WikiEditPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            if (!RpModule.WIKI.on() || !RpPerms.has(player, RpPerm.WIKI_EDIT)) {
                player.sendSystemMessage(Component.translatable("rpessentials.wiki.edit.denied"));
                return;
            }
            String id = WikiServer.id(packet.id());
            if (id.isEmpty()) return;
            switch (packet.action()) {
                case OPEN -> {
                    WikiServer.Draft d = WikiServer.draft(id, packet.lang());
                    PacketDistributor.sendToPlayer(player, new WikiSourcePacket(id, d.lang(), d.content(), d.fileLangs(),
                            WikiServer.page(id) != null, packet.lang(), WikiServer.version(id, packet.lang()), false));
                }
                case DELETE -> {
                    boolean done = WikiServer.delete(id, packet.lang());
                    if (done) RpEssentials.LOGGER.info("[Wiki] {} deleted the page {} ({})", player.getGameProfile().getName(), id, label(packet.lang()));
                    player.sendSystemMessage(Component.translatable(done ? "rpessentials.wiki.edit.deleted" : "rpessentials.wiki.edit.delete_failed", id));
                }
                case SAVE -> {
                    if (packet.total() < 1 || packet.total() > MAX_PARTS || packet.part() < 0 || packet.part() >= packet.total()) return;
                    UUID who = player.getUUID();
                    if (packet.part() == 0) PENDING.put(who, new Pending(new StringBuilder(), id, packet.lang(), packet.total(), new int[]{0}));
                    Pending p = PENDING.get(who);
                    // Parts in order, all of the same save: anything else drops it.
                    if (p == null || p.next()[0] != packet.part() || p.total() != packet.total()
                            || !p.id().equals(id) || !p.lang().equals(packet.lang())) {
                        PENDING.remove(who);
                        return;
                    }
                    p.next()[0]++;
                    StringBuilder sb = p.text();
                    sb.append(packet.text());
                    if (sb.length() > WikiServer.MAX_TEXT) {
                        PENDING.remove(who);
                        return;
                    }
                    if (packet.part() < packet.total() - 1) return;
                    PENDING.remove(who);
                    int now = WikiServer.version(id, packet.asked());
                    if (packet.base() != FORCE && packet.base() != now) {
                        // Changed by someone else since the editor opened: nothing written, the editor comes back
                        // with this text, and the next save overwrites.
                        RpEssentials.LOGGER.info("[Wiki] {} did not save the page {}: it changed since they opened it",
                                player.getGameProfile().getName(), id);
                        WikiServer.Draft d = WikiServer.draft(id, packet.asked());
                        PacketDistributor.sendToPlayer(player, new WikiSourcePacket(id, packet.lang(), sb.toString(), d.fileLangs(),
                                WikiServer.page(id) != null, packet.asked(), now, true));
                        return;
                    }
                    boolean done = WikiServer.save(id, packet.lang(), sb.toString());
                    if (done) RpEssentials.LOGGER.info("[Wiki] {} saved the page {} ({})", player.getGameProfile().getName(), id, label(packet.lang()));
                    player.sendSystemMessage(Component.translatable(done ? "rpessentials.wiki.edit.saved" : "rpessentials.wiki.edit.save_failed", id));
                }
            }
        });
    }

    private static String label(String lang) {
        return lang == null || lang.isBlank() ? "all languages" : lang;
    }

    public static void onLogout(UUID player) {
        PENDING.remove(player);
    }
}
