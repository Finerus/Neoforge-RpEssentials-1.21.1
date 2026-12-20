package net.rp.rpessentials.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.network.WikiRequestPacket;
import net.rp.rpessentials.network.WikiSyncPacket;
import net.rp.rpessentials.wiki.WikiIndex;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the server sent for the wiki: the list of the pages, the texts written on the server, its images (asked when a
 * page shows them) and the values of the variables of the player (asked when a page uses them). Reset at logout.
 */
@OnlyIn(Dist.CLIENT)
public final class WikiClientData {

    /** An image of the server, ready to draw. */
    public record Image(ResourceLocation id, int width, int height) {}

    private static final Image MISSING = new Image(null, 0, 0);

    private static List<WikiIndex.Page> pages;
    private static final Map<String, Map<String, String>> TEXTS = new HashMap<>();
    private static List<WikiIndex.Page> nextPages;
    private static final Map<String, Map<String, String>> NEXT_TEXTS = new HashMap<>();

    private static final Map<String, Image> IMAGES = new HashMap<>();
    private static final Set<String> ASKED_IMAGES = new HashSet<>();
    private static final Map<String, String> VALUES = new HashMap<>();
    private static final Set<String> ASKED_VALUES = new HashSet<>();

    private WikiClientData() {}

    // ── Pages ────────────────────────────────────────────────────────────────

    /** The pages in the order of the list: those sent by the server, or those of the mods when it sent none. */
    public static List<WikiIndex.Page> pages() {
        return pages != null ? pages : WikiIndex.sorted(WikiIndex.pages());
    }

    /** Texts of the server for a page: language → text ("" = every language). */
    public static Map<String, String> serverTexts(String id) {
        return TEXTS.getOrDefault(id, Map.of());
    }

    public static void receive(WikiSyncPacket packet) {
        if (packet.part() == 0) {
            nextPages = new ArrayList<>(packet.pages());
            NEXT_TEXTS.clear();
        }
        if (nextPages == null) return; // the first part was lost
        for (WikiSyncPacket.Text t : packet.texts()) NEXT_TEXTS.computeIfAbsent(t.id(), k -> new HashMap<>()).put(t.lang(), t.text());
        if (packet.part() < packet.parts() - 1) return;
        pages = List.copyOf(nextPages);
        TEXTS.clear();
        TEXTS.putAll(NEXT_TEXTS);
        nextPages = null;
        NEXT_TEXTS.clear();
        // An image may have changed with the texts: asked again when shown.
        releaseImages();
        changed();
    }

    // ── Images ───────────────────────────────────────────────────────────────

    /**
     * An image of the server (wiki/images/&lt;name&gt;): null while it is asked, {@link #missing} when the server has
     * none.
     */
    public static Image image(String name) {
        String key = name.toLowerCase(java.util.Locale.ROOT);
        Image img = IMAGES.get(key);
        if (img != null) return img;
        if (Minecraft.getInstance().getConnection() == null) return MISSING;
        if (ASKED_IMAGES.add(key)) PacketDistributor.sendToServer(new WikiRequestPacket(true, List.of(key)));
        return null;
    }

    public static boolean missing(Image img) { return img == MISSING; }

    public static void receiveImage(String name, byte[] bytes) {
        String key = name.toLowerCase(java.util.Locale.ROOT);
        Image img = MISSING;
        if (bytes.length > 0) {
            try {
                NativeImage native_ = NativeImage.read(bytes);
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID,
                        "wiki_server/" + key.replaceAll("[^a-z0-9_.-]", "_"));
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(native_));
                img = new Image(id, native_.getWidth(), native_.getHeight());
            } catch (Exception e) {
                RpEssentials.LOGGER.warn("[Wiki] Image {} of the server cannot be read: {}", name, e.getMessage());
            }
        }
        Image old = IMAGES.put(key, img);
        if (old != null && old.id() != null && !old.id().equals(img.id())) Minecraft.getInstance().getTextureManager().release(old.id());
        changed();
    }

    private static void releaseImages() {
        for (Image img : IMAGES.values()) if (img.id() != null) Minecraft.getInstance().getTextureManager().release(img.id());
        IMAGES.clear();
        ASKED_IMAGES.clear();
    }

    // ── Variables ────────────────────────────────────────────────────────────

    /** Value of %rpessentials:name% for the local player, null while unknown. */
    public static String value(String name) { return VALUES.get(name); }

    /** Asks the server the values not known yet. */
    public static void ask(Collection<String> names) {
        List<String> missing = new ArrayList<>();
        for (String n : names) if (!VALUES.containsKey(n) && ASKED_VALUES.add(n)) missing.add(n);
        if (missing.isEmpty() || Minecraft.getInstance().getConnection() == null) return;
        for (int i = 0; i < missing.size(); i += 32) {
            PacketDistributor.sendToServer(new WikiRequestPacket(false, missing.subList(i, Math.min(missing.size(), i + 32))));
        }
    }

    public static void receiveValues(Map<String, String> values) {
        VALUES.putAll(values);
        changed();
    }

    /** The values change (play time, warns...): asked again each time the wiki is opened. */
    public static void forgetValues() {
        VALUES.clear();
        ASKED_VALUES.clear();
    }

    // ── ────────────────────────────────────────────────────────────────────

    private static void changed() {
        if (Minecraft.getInstance().screen instanceof net.rp.rpessentials.client.gui.WikiScreen wiki) wiki.dataChanged();
    }

    public static void reset() {
        pages = null;
        TEXTS.clear();
        nextPages = null;
        NEXT_TEXTS.clear();
        releaseImages();
        forgetValues();
    }
}
