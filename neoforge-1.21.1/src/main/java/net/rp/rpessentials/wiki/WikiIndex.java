package net.rp.rpessentials.wiki;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.rp.rpessentials.RpEssentials;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

/**
 * The wiki pages that come with the mods: those of RpEssentials (assets/rpessentials/wiki/pages.json), then those
 * added by other mods ({@link #register}). Their text is in assets/&lt;namespace&gt;/wiki/&lt;language&gt;/&lt;id&gt;.md,
 * read by the client, so a resource pack can change or translate it.
 * <p>
 * The server adds its own pages (config/rpessentials/wiki/, or written by the API: see {@link WikiServer}) and sends
 * the whole list to the players. A page is shown to someone who has one of its {@code perms} (none = everyone) while
 * one of its {@code modules} is on (none = always).
 */
public final class WikiIndex {

    public static final String PATH = "/assets/" + RpEssentials.MODID + "/wiki/pages.json";

    /** Sections of the mod; any other name is a section of the server, shown first, with its name as written. */
    public static final String PLAYERS = "players", STAFF = "staff";
    /** Namespace of the pages whose text comes from the server (files of config/rpessentials/wiki, or the API). */
    public static final String SERVER = "server";
    /** Order of a page of the server that does not give one: after the pages of the mod. */
    public static final int SERVER_ORDER = 1000;

    /**
     * @param namespace where its text is: assets/&lt;namespace&gt;/wiki/..., or {@link #SERVER}
     * @param id        name of the file without .md, unique among all the pages
     * @param section   {@link #PLAYERS}, {@link #STAFF} or a name of the server
     * @param icon      item shown before its name in the list ("" = none): an id, #tag or pattern
     * @param hidden    not in the list: opened only by a link, a command or the API
     * @param order     smaller first, in its section
     */
    public record Page(String namespace, String id, String section, List<String> perms, List<String> modules,
                       String icon, boolean hidden, int order) {

        public Page {
            section = section == null || section.isBlank() ? PLAYERS : section.trim();
            perms = List.copyOf(perms);
            modules = List.copyOf(modules);
            icon = icon == null ? "" : icon.trim();
        }

        /** {@code has}: permission keys of the reader; {@code moduleOn}: modules on the server. */
        public boolean visible(Predicate<String> has, Predicate<String> moduleOn) {
            if (!perms.isEmpty() && perms.stream().noneMatch(has)) return false;
            // The staff section without perms of its own: for the staff.
            if (perms.isEmpty() && staff() && !has.test(net.rp.rpessentials.permission.RpPerm.STAFF.key())) return false;
            return modules.isEmpty() || modules.stream().anyMatch(moduleOn);
        }

        public boolean fromServer() { return SERVER.equals(namespace); }

        public boolean staff() { return STAFF.equalsIgnoreCase(section); }

        public Page withNamespace(String ns) { return new Page(ns, id, section, perms, modules, icon, hidden, order); }
    }

    private static List<Page> own;
    private static final List<Page> ADDED = new CopyOnWriteArrayList<>();

    private WikiIndex() {}

    /** The pages of the mods (RpEssentials first), without those of the server. */
    public static synchronized List<Page> pages() {
        if (own == null) own = load();
        List<Page> out = new ArrayList<>(own);
        out.addAll(ADDED);
        return out;
    }

    public static Page byId(List<Page> pages, String id) {
        for (Page p : pages) if (p.id().equals(id)) return p;
        return null;
    }

    /**
     * Adds a page of another mod (call it on both sides, for example in the common setup). Its text goes in
     * assets/&lt;namespace&gt;/wiki/&lt;language&gt;/&lt;id&gt;.md (en_us is used when the language of the game has none).
     * A page with the same id replaces the old one.
     */
    public static void register(String namespace, String id, String section, List<String> perms, List<String> modules,
                                String icon, boolean hidden) {
        ADDED.removeIf(p -> p.id().equals(id));
        ADDED.add(new Page(namespace, id, section, perms, modules, icon, hidden, 500 + ADDED.size()));
        WikiServer.invalidate();
    }

    /**
     * The order of the list: the sections of the server first (in the order of their first page), then players, then
     * staff; in a section, by {@code order} then as given.
     */
    public static List<Page> sorted(List<Page> pages) {
        Map<String, Integer> sections = new LinkedHashMap<>();
        List<Page> byOrder = new ArrayList<>(pages);
        byOrder.sort(Comparator.comparingInt(Page::order)); // stable: equal orders keep the order given
        for (Page p : byOrder) sections.putIfAbsent(sectionKey(p.section()), sections.size());
        byOrder.sort(Comparator.comparingInt((Page p) -> rank(p.section(), sections)));
        return byOrder;
    }

    private static int rank(String section, Map<String, Integer> custom) {
        String k = sectionKey(section);
        if (k.equals(PLAYERS)) return 100_000;
        if (k.equals(STAFF)) return 200_000;
        return custom.getOrDefault(k, 0);
    }

    /** Same section whatever the case and the color codes. */
    public static String sectionKey(String section) {
        return net.rp.rpessentials.util.ColorHelper.stripAll(net.rp.rpessentials.util.ColorHelper.translateAlternateColorCodes(section))
                .trim().toLowerCase(Locale.ROOT);
    }

    private static List<Page> load() {
        List<Page> out = new ArrayList<>();
        try (InputStream in = WikiIndex.class.getResourceAsStream(PATH)) {
            if (in == null) return out;
            JsonArray array = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            int i = 0;
            for (JsonElement e : array) {
                JsonObject o = e.getAsJsonObject();
                out.add(new Page(RpEssentials.MODID, o.get("id").getAsString(),
                        o.has("section") ? o.get("section").getAsString() : PLAYERS,
                        strings(o, "perms"), strings(o, "modules"),
                        o.has("icon") ? o.get("icon").getAsString() : "", false, (i++) * 10));
            }
        } catch (Exception ex) {
            RpEssentials.LOGGER.error("[Wiki] Cannot read {}: {}", PATH, ex.getMessage());
        }
        return List.copyOf(out);
    }

    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        if (o.has(key)) for (JsonElement e : o.getAsJsonArray(key)) out.add(e.getAsString());
        return List.copyOf(out);
    }
}
