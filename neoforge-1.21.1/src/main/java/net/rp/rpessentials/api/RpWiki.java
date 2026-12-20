package net.rp.rpessentials.api;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.network.OpenWikiPacket;
import net.rp.rpessentials.wiki.WikiIndex;
import net.rp.rpessentials.wiki.WikiServer;
import net.rp.rpessentials.wiki.WikiText;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The in-game wiki for other mods and scripts: read a page (or one of its sections) to put it in an item, a book or
 * the chat, write pages, open the wiki for a player. Server side, after the server started.
 * <p>
 * Three ways to add a page:
 * <ul>
 *   <li>a file in config/rpessentials/wiki/ (no code at all; see the "Writing pages" page of the wiki);</li>
 *   <li>{@link #setPage} / {@link #setText}: a page given while the server runs (not saved), or {@link #save} to
 *       write it in that folder;</li>
 *   <li>{@link RpEssentialsAPI#registerWikiPage}: a page whose text is in the assets of a mod (both sides).</li>
 * </ul>
 * The players get the changes at the next tick. Text format: see {@link WikiText}.
 */
public final class RpWiki {

    private RpWiki() {}

    // ── Reading ──────────────────────────────────────────────────────────────

    /** Every page, in the order of the list (hidden pages too). */
    public static List<WikiIndex.Page> pages() { return WikiServer.pages(); }

    /** A page, null when there is none with this id. */
    public static WikiIndex.Page page(String id) { return WikiServer.page(id); }

    /**
     * The text of a page in a language ("fr_fr"...; null = English), as a player of that language reads it, without
     * its header. Null for an unknown page.
     */
    public static String getText(String id, String lang) { return WikiServer.text(id, lang); }

    /** The title of a page (its {@code # } line, with its color codes), the id when it has none. */
    public static String getTitle(String id, String lang) {
        String text = getText(id, lang);
        return text == null ? null : WikiText.title(List.of(text.split("\n")), id);
    }

    /**
     * The lines under a {@code ## heading} of a page (case and colors ignored), or the whole page without its title
     * when {@code heading} is null. Empty when the page or the heading does not exist.
     */
    public static List<String> getSection(String id, String lang, String heading) {
        String text = getText(id, lang);
        return text == null ? List.of() : WikiText.section(List.of(text.split("\n", -1)), heading);
    }

    /**
     * A page (or one of its sections) made into texts, one per line, in the language of the player and with their
     * variables (%rpessentials:...%): ready for the lines of an item, a book or the chat. Lines are not wrapped:
     * write short lines in the page. Empty when the page or the heading does not exist.
     */
    public static List<Component> getLines(ServerPlayer player, String id, String heading) {
        return toComponents(player, getSection(id, WikiServer.lang(player), heading));
    }

    /** Lines written in the wiki format made into texts (variables of {@code player}, who may be null). */
    public static List<Component> toComponents(ServerPlayer player, List<String> lines) {
        return WikiText.toComponents(lines, player == null ? null : name -> RpPlaceholders.get(player, name));
    }

    // ── Writing ──────────────────────────────────────────────────────────────

    /**
     * Gives a page (or changes one of the mod or of the files) while the server runs; null values keep what the page
     * had. {@code section}: "players", "staff" or a name of your own (sections of the server come first);
     * {@code perms}: RpEssentials permission keys, one is enough (empty = everyone); {@code modules}: RpEssentials
     * modules, one on is enough; {@code icon}: an item id, #tag or pattern; {@code hidden}: not in the list.
     */
    public static void setPage(String id, String section, List<String> perms, List<String> modules, String icon,
                               Boolean hidden, Integer order) {
        Map<String, String> meta = new LinkedHashMap<>();
        meta.put("section", section);
        meta.put("perms", perms == null ? null : String.join(", ", perms));
        meta.put("modules", modules == null ? null : String.join(", ", modules));
        meta.put("icon", icon);
        meta.put("hidden", hidden == null ? null : hidden.toString());
        meta.put("order", order == null ? null : order.toString());
        WikiServer.define(id, meta);
    }

    /**
     * The text of a page while the server runs (not saved): {@code lang} null for every language, else "fr_fr"...;
     * null {@code text} takes it away. It goes before the files and the text of the mod.
     */
    public static void setText(String id, String lang, String text) { WikiServer.setText(id, lang, text); }

    /** Takes away everything {@link #setPage} and {@link #setText} gave for this page. */
    public static boolean forget(String id) { return WikiServer.forget(id); }

    /**
     * Writes the page in config/rpessentials/wiki/ ({@code lang} null: for every language), so it stays after a
     * restart; it may start with a header ({@code ---}). False when it cannot be written.
     */
    public static boolean save(String id, String lang, String content) { return WikiServer.save(id, lang, content); }

    /** Deletes the file of a page in config/rpessentials/wiki/. */
    public static boolean delete(String id, String lang) { return WikiServer.delete(id, lang); }

    // ── Showing ──────────────────────────────────────────────────────────────

    /** Opens the wiki for a player, on a page ("" or null = the first one; "page#anchor" = at one of its headings). */
    public static void open(ServerPlayer player, String page) {
        PacketDistributor.sendToPlayer(player, new OpenWikiPacket(page == null ? "" : page));
    }
}
