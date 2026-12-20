package net.rp.rpessentials.wiki;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.lang.ServerLang;
import net.rp.rpessentials.network.WikiSyncPacket;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The wiki of the server: pages written in config/rpessentials/wiki/ (or given by the API), added to those of the
 * mods and sent to the players. A file there with the id of a page of the mod replaces its text.
 * <ul>
 *   <li>{@code wiki/<page>.md}: the page in every language; {@code wiki/<language>/<page>.md}: in one language.</li>
 *   <li>{@code wiki/images/<name>.png}: images of the pages, {@code ![](name.png)}, sent to the players when shown.</li>
 *   <li>Files whose name starts with {@code _} are left out (drafts, the example).</li>
 * </ul>
 * The folder is read again by itself when a file changes; {@code /rpessentials wiki reload} does it at once.
 */
public final class WikiServer {

    public static final int MAX_TEXT = 100_000, MAX_IMAGE = 1 << 20;
    private static final Pattern LANG = Pattern.compile("[a-z]{2,3}_[a-z]{2,4}");
    /** Key of the text written for every language. */
    public static final String ANY = "";

    /** One page of the server: its header and its texts by language ({@link #ANY} = every language). */
    private record Source(Map<String, String> meta, Map<String, String> texts) {
        Source() { this(new LinkedHashMap<>(), new ConcurrentHashMap<>()); }
    }

    private static final Map<String, Source> FILES = new ConcurrentHashMap<>();
    /** The files read: page id → language ({@link #ANY} = every language) → file, to write the same file again. */
    private static final Map<String, Map<String, Path>> PATHS = new ConcurrentHashMap<>();
    private static final Map<String, Source> API = new ConcurrentHashMap<>();
    private static final Map<String, byte[]> IMAGES = new ConcurrentHashMap<>();
    private static volatile List<WikiIndex.Page> list;
    private static volatile boolean dirty;
    private static long fingerprint;
    private static int ticks;

    private WikiServer() {}

    public static Path folder() {
        return FMLPaths.CONFIGDIR.get().resolve("rpessentials").resolve("wiki");
    }

    // ── Reading the folder ───────────────────────────────────────────────────

    /** Reads the folder again (and creates it, with an example, the first time). */
    public static synchronized void load() {
        Path dir = folder();
        try {
            if (!Files.isDirectory(dir)) createFolder(dir);
        } catch (IOException e) {
            RpEssentials.LOGGER.warn("[Wiki] Cannot create {}: {}", dir, e.getMessage());
        }
        Map<String, Source> read = new TreeMap<>();
        Map<String, Map<String, Path>> paths = new TreeMap<>();
        readFolder(dir, ANY, read, paths);
        try (Stream<Path> s = Files.list(dir)) {
            for (Path sub : s.filter(Files::isDirectory).toList()) {
                String name = sub.getFileName().toString().toLowerCase(Locale.ROOT);
                if (LANG.matcher(name).matches()) readFolder(sub, name, read, paths);
            }
        } catch (IOException ignored) {}
        FILES.clear();
        FILES.putAll(read);
        PATHS.clear();
        PATHS.putAll(paths);
        IMAGES.clear();
        fingerprint = fingerprint(dir);
        rebuild();
        RpEssentials.LOGGER.info("[Wiki] {} page(s) read in {}", read.size(), dir);
    }

    private static void readFolder(Path dir, String lang, Map<String, Source> into, Map<String, Map<String, Path>> paths) {
        try (Stream<Path> s = Files.list(dir)) {
            for (Path f : s.filter(Files::isRegularFile).sorted().toList()) {
                String file = f.getFileName().toString();
                if (!file.toLowerCase(Locale.ROOT).endsWith(".md") || file.startsWith("_") || file.startsWith(".")) continue;
                String id = id(file.substring(0, file.length() - 3));
                if (id.isEmpty()) continue;
                try {
                    String content = Files.readString(f, StandardCharsets.UTF_8);
                    if (content.length() > MAX_TEXT) content = content.substring(0, MAX_TEXT);
                    WikiText.Parsed parsed = WikiText.parse(content);
                    Source src = into.computeIfAbsent(id, k -> new Source());
                    // The header of the file for every language first, then those of the languages.
                    for (Map.Entry<String, String> m : parsed.meta().entrySet()) {
                        if (lang.equals(ANY)) src.meta().put(m.getKey(), m.getValue());
                        else src.meta().putIfAbsent(m.getKey(), m.getValue());
                    }
                    src.texts().put(lang, String.join("\n", parsed.lines()));
                    paths.computeIfAbsent(id, k -> new LinkedHashMap<>()).put(lang, f);
                } catch (IOException | RuntimeException e) {
                    RpEssentials.LOGGER.warn("[Wiki] Cannot read {}: {}", f, e.getMessage());
                }
            }
        } catch (IOException ignored) {}
    }

    /** A file name made into a page id: "Règles du serveur" → "regles-du-serveur". */
    public static String id(String name) {
        return WikiText.pageId(name);
    }

    private static void createFolder(Path dir) throws IOException {
        Files.createDirectories(dir.resolve("images"));
        try (InputStream in = WikiServer.class.getResourceAsStream("/data/rpessentials/wiki/_example.md")) {
            if (in != null) Files.write(dir.resolve("_example.md"), in.readAllBytes());
        }
    }

    /** Names, sizes and dates of the files: changes when one is added, removed or saved. */
    private static long fingerprint(Path dir) {
        long h = 17;
        try (Stream<Path> s = Files.walk(dir, 2)) {
            for (Path f : s.filter(Files::isRegularFile).sorted().toList()) {
                h = h * 31 + f.toString().hashCode();
                h = h * 31 + Files.size(f);
                h = h * 31 + Files.getLastModifiedTime(f).toMillis();
            }
        } catch (IOException | RuntimeException e) {
            return 0;
        }
        return h;
    }

    // ── The list ─────────────────────────────────────────────────────────────

    /** Every page: those of the mods, changed or completed by those of the server, in the order of the list. */
    public static List<WikiIndex.Page> pages() {
        List<WikiIndex.Page> l = list;
        if (l == null) {
            rebuild();
            l = list;
        }
        return l;
    }

    public static WikiIndex.Page page(String id) { return WikiIndex.byId(pages(), id); }

    private static synchronized void rebuild() {
        Map<String, WikiIndex.Page> out = new LinkedHashMap<>();
        for (WikiIndex.Page p : WikiIndex.pages()) out.put(p.id(), p);
        Map<String, Source> server = new LinkedHashMap<>(FILES);
        API.forEach((id, src) -> server.merge(id, src, (file, api) -> {
            Map<String, String> meta = new LinkedHashMap<>(file.meta());
            meta.putAll(api.meta());
            return new Source(meta, file.texts());
        }));
        for (Map.Entry<String, Source> e : server.entrySet()) {
            WikiIndex.Page base = out.get(e.getKey());
            out.put(e.getKey(), apply(base, e.getKey(), e.getValue().meta()));
        }
        list = WikiIndex.sorted(new ArrayList<>(out.values()));
    }

    /** The header of a file over a page of the mod (or over a new page of the server). */
    private static WikiIndex.Page apply(WikiIndex.Page base, String id, Map<String, String> meta) {
        String ns = base != null ? base.namespace() : WikiIndex.SERVER;
        String section = meta.getOrDefault("section", base != null ? base.section() : WikiIndex.PLAYERS);
        List<String> perms = meta.containsKey("perms") ? WikiText.list(meta.get("perms")) : base != null ? base.perms() : List.of();
        List<String> modules = meta.containsKey("modules") ? WikiText.list(meta.get("modules")) : base != null ? base.modules() : List.of();
        String icon = meta.getOrDefault("icon", base != null ? base.icon() : "");
        boolean hidden = meta.containsKey("hidden") ? List.of("true", "yes", "oui").contains(meta.get("hidden").trim().toLowerCase(Locale.ROOT))
                : base != null && base.hidden();
        int order = base != null ? base.order() : WikiIndex.SERVER_ORDER;
        try {
            if (meta.containsKey("order")) order = Integer.parseInt(meta.get("order").trim());
        } catch (NumberFormatException ignored) {}
        return new WikiIndex.Page(ns, id, section, perms, modules, icon, hidden, order);
    }

    // ── Texts ────────────────────────────────────────────────────────────────

    /** The texts of the server for a page (language → text, {@link #ANY} = every language); the API wins. */
    public static Map<String, String> serverTexts(String id) {
        Map<String, String> out = new LinkedHashMap<>();
        Source f = FILES.get(id), a = API.get(id);
        if (f != null) out.putAll(f.texts());
        if (a != null) out.putAll(a.texts());
        return out;
    }

    /**
     * The text of a page in a language, as a player of that language reads it: the text of the server in that
     * language, the one for every language, the one of the mod in that language, then in English. Null for an unknown
     * page. The header is not in it.
     */
    public static String text(String id, String lang) {
        WikiIndex.Page page = page(id);
        if (page == null) return null;
        String l = lang == null ? "en_us" : lang.toLowerCase(Locale.ROOT);
        Map<String, String> server = serverTexts(id);
        if (server.containsKey(l)) return server.get(l);
        if (server.containsKey(ANY)) return server.get(ANY);
        String own = page.fromServer() ? null : modText(page.namespace(), id, l);
        if (own != null) return own;
        if (server.containsKey("en_us")) return server.get("en_us");
        if (!page.fromServer()) own = modText(page.namespace(), id, "en_us");
        if (own != null) return own;
        return server.isEmpty() ? "# " + id : server.values().iterator().next();
    }

    /** The text in the jar of a mod: assets/&lt;namespace&gt;/wiki/&lt;language&gt;/&lt;id&gt;.md. */
    private static String modText(String namespace, String id, String lang) {
        String path = "/assets/" + namespace + "/wiki/" + lang + "/" + id + ".md";
        try (InputStream in = WikiServer.class.getResourceAsStream(path)) {
            if (in != null) return WikiText.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8)).lines().stream()
                    .reduce((a, b) -> a + "\n" + b).orElse("");
        } catch (IOException ignored) {}
        try {
            var info = net.neoforged.fml.ModList.get().getModFileById(namespace);
            if (info == null) return null;
            Path p = info.getFile().findResource("assets", namespace, "wiki", lang, id + ".md");
            if (p != null && Files.exists(p)) return String.join("\n", WikiText.parse(Files.readString(p, StandardCharsets.UTF_8)).lines());
        } catch (IOException | RuntimeException ignored) {}
        return null;
    }

    // ── Written by the API ───────────────────────────────────────────────────

    /** Header of a page given by a mod (same keys as in a file); null values are left out. */
    public static void define(String id, Map<String, String> meta) {
        Source src = API.computeIfAbsent(id(id), k -> new Source());
        meta.forEach((k, v) -> { if (v != null) src.meta().put(k.toLowerCase(Locale.ROOT), v); });
        changed();
    }

    /** Text of a page, kept while the server runs ({@code lang} null or "" = every language); null removes it. */
    public static void setText(String id, String lang, String text) {
        String l = lang == null ? ANY : lang.toLowerCase(Locale.ROOT);
        Source src = API.computeIfAbsent(id(id), k -> new Source());
        if (text == null) src.texts().remove(l);
        else src.texts().put(l, cut(text));
        changed();
    }

    /** Takes away what the API gave for this page (the files stay). */
    public static boolean forget(String id) {
        boolean had = API.remove(id(id)) != null;
        if (had) changed();
        return had;
    }

    // ── Editing (in-game editor) ─────────────────────────────────────────────

    /**
     * What the editor starts from: {@code lang} the file is for ({@link #ANY} = every language), its content (header
     * included), whether that file exists, and the languages that have a file.
     */
    public record Draft(String lang, String content, boolean file, List<String> fileLangs) {}

    /**
     * The file of the server for that language, else the one for every language, else the text a player of that
     * language reads (a page of a mod is then written for that language only, so its other translations stay).
     */
    public static Draft draft(String id, String lang) {
        String clean = id(id);
        String l = lang == null || !LANG.matcher(lang.toLowerCase(Locale.ROOT)).matches() ? "en_us" : lang.toLowerCase(Locale.ROOT);
        Map<String, Path> files = PATHS.getOrDefault(clean, Map.of());
        List<String> langs = new ArrayList<>(files.keySet());
        for (String k : new String[]{l, ANY}) {
            Path f = files.get(k);
            if (f == null) continue;
            try {
                return new Draft(k, Files.readString(f, StandardCharsets.UTF_8), true, langs);
            } catch (IOException ignored) {}
        }
        WikiIndex.Page page = page(clean);
        if (page == null) return new Draft(ANY, "", false, langs);
        String text = text(clean, l);
        return new Draft(files.isEmpty() && page.fromServer() ? ANY : l, text == null ? "" : text, false, langs);
    }

    /** A number that changes when the text the editor gets for this page and language changes (conflicts). */
    public static int version(String id, String lang) {
        return draft(id, lang).content().hashCode();
    }

    /** The file of a page for a language: the one read from the folder when there is one, else &lt;id&gt;.md. */
    private static Path file(String id, String lang) {
        Path known = PATHS.getOrDefault(id, Map.of()).get(lang);
        return known != null ? known : (lang.equals(ANY) ? folder() : folder().resolve(lang)).resolve(id + ".md");
    }

    /** Writes the page in the folder of the server, so it stays after a restart. */
    public static boolean save(String id, String lang, String content) {
        String l = lang == null || lang.isBlank() ? ANY : lang.toLowerCase(Locale.ROOT);
        if (!l.equals(ANY) && !LANG.matcher(l).matches()) return false;
        String clean = id(id);
        if (clean.isEmpty()) return false;
        Path file = file(clean, l);
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, cut(content), StandardCharsets.UTF_8);
        } catch (IOException e) {
            RpEssentials.LOGGER.warn("[Wiki] Cannot write {}: {}", file, e.getMessage());
            return false;
        }
        load();
        dirty = true;
        return true;
    }

    /** Deletes the file of a page in the folder of the server. */
    public static boolean delete(String id, String lang) {
        String l = lang == null || lang.isBlank() ? ANY : lang.toLowerCase(Locale.ROOT);
        if (!l.equals(ANY) && !LANG.matcher(l).matches()) return false;
        String clean = id(id);
        if (clean.isEmpty()) return false;
        Path file = file(clean, l);
        try {
            if (!Files.deleteIfExists(file)) return false;
        } catch (IOException e) {
            return false;
        }
        load();
        dirty = true;
        return true;
    }

    /** A mod added a page: the list is made again and sent. */
    static void invalidate() {
        list = null;
        dirty = true;
    }

    private static String cut(String s) { return s.length() > MAX_TEXT ? s.substring(0, MAX_TEXT) : s; }

    private static void changed() {
        rebuild();
        dirty = true;
    }

    // ── Images ───────────────────────────────────────────────────────────────

    /** The PNG wiki/images/&lt;name&gt;, null when there is none (or too big, or not a PNG). */
    public static byte[] image(String name) {
        String clean = name.toLowerCase(Locale.ROOT);
        if (!clean.matches("[a-z0-9_.-]+\\.png") || clean.contains("..")) return null;
        byte[] known = IMAGES.get(clean);
        if (known != null) return known;
        // Only the images found are kept (any name can be asked for).
        Path f = folder().resolve("images").resolve(clean);
        try {
            if (!Files.isRegularFile(f) || Files.size(f) > MAX_IMAGE) return null;
            byte[] b = Files.readAllBytes(f);
            if (b.length <= 8 || (b[0] & 0xFF) != 0x89 || b[1] != 'P' || b[2] != 'N' || b[3] != 'G') return null;
            IMAGES.put(clean, b);
            return b;
        } catch (IOException e) {
            return null;
        }
    }

    // ── Sending to the players ───────────────────────────────────────────────

    /** The list and the texts of the server this player may read (texts of pages they cannot see are not sent). */
    public static void sync(ServerPlayer player) {
        // Wiki off, or kept for the staff: nothing of the server is sent (the pages of the mods are in their jars).
        boolean allowed = net.rp.rpessentials.module.Modules.wikiAllowed(player.createCommandSourceStack());
        List<WikiIndex.Page> pages = allowed ? pages() : List.of();
        List<WikiSyncPacket.Text> texts = new ArrayList<>();
        for (WikiIndex.Page p : pages) {
            if (!p.visible(k -> has(player, k), m -> true)) continue;
            serverTexts(p.id()).forEach((lang, text) -> texts.add(new WikiSyncPacket.Text(p.id(), lang, text)));
        }
        for (WikiSyncPacket packet : WikiSyncPacket.split(pages, texts)) PacketDistributor.sendToPlayer(player, packet);
    }

    private static boolean has(ServerPlayer player, String key) {
        RpPerm perm = RpPerm.byKey(key);
        return perm != null && RpPerms.has(player, perm);
    }

    public static void syncAll(MinecraftServer server) {
        dirty = false;
        if (server != null) for (ServerPlayer p : server.getPlayerList().getPlayers()) sync(p);
    }

    /** Each tick: sends what changed, and looks at the folder every 2 seconds. */
    public static void tick(MinecraftServer server) {
        if (++ticks >= 40) {
            ticks = 0;
            long now = fingerprint(folder());
            if (now != fingerprint) {
                load();
                dirty = true;
            }
        }
        if (dirty) syncAll(server);
    }

    /** Language of a player, for the API. */
    public static String lang(ServerPlayer player) { return player == null ? "en_us" : ServerLang.lang(player); }

    public static void clear() {
        API.clear();
        FILES.clear();
        IMAGES.clear();
        list = null;
        dirty = false;
    }
}
