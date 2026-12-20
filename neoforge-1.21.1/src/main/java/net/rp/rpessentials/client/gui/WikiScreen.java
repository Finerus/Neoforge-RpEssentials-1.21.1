package net.rp.rpessentials.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.client.ClientFeatures;
import net.rp.rpessentials.client.ClientPerms;
import net.rp.rpessentials.client.WikiClientData;
import net.rp.rpessentials.client.skin.GuiSkin;
import net.rp.rpessentials.client.skin.SkinnedButton;
import net.rp.rpessentials.client.skin.SkinnedEditBox;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.util.ColorHelper;
import net.rp.rpessentials.util.ItemIcons;
import net.rp.rpessentials.wiki.WikiIndex;
import net.rp.rpessentials.wiki.WikiText;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The in-game wiki: pages on the left (sections of the server, players, then staff), the page on the right. Only the
 * pages the player may use are listed (permissions of the player, modules on the server).
 * <p>
 * Texts, first found: written on the server for the language of the game, written on the server for every language,
 * assets/&lt;namespace&gt;/wiki/&lt;language&gt;/&lt;id&gt;.md of the mod (a resource pack can change them), then
 * the same in English. Format: see {@link WikiText}.
 */
@OnlyIn(Dist.CLIENT)
public class WikiScreen extends net.rp.rpessentials.client.skin.CanvasScreen {

    private static final int LIST_W = 110, MARGIN = 6, TOP = 16, FOOTER_H = 28, ICON = 17;
    static final int LINE_H = 10;
    /** Rows of the page list are small: a page takes 3 of them, a heading of the contents 2. */
    private static final int LIST_ROW = 6;
    private static final Pattern IMAGE = Pattern.compile("!\\[([^]]*)]\\((\\S+)((?:\\s+[^\\s)]+)*)\\s*\\)");
    private static final Pattern SIZE = Pattern.compile("(\\d+)?x(\\d+)?|(\\d+)");

    final Screen parent;
    private String pageId;
    private String query = "";
    private EditBox searchBox;
    private ButtonRowList pageList;
    /** The page (the preview in the editor). */
    ButtonRowList textList;
    /** Texts read once per screen: id → lines of the page. */
    private final Map<String, List<String>> texts = new HashMap<>();
    /** Size of the images of the resources, read once. */
    private static final Map<ResourceLocation, int[]> SIZES = new HashMap<>();
    /** Headings of the page shown, and the row of the page where each one is. */
    List<WikiText.Heading> headings = List.of();
    final List<Integer> headingRows = new ArrayList<>();
    /** Heading to show once the page is built (link page:id#anchor). */
    private String pendingAnchor;
    /** Heading clicked in the contents, shown as the current one while the page is not scrolled again. */
    private String clickedAnchor;
    private double clickedScroll = -1;

    /** {@code parent}: screen to go back to (null = none); {@code pageId}: page to open (null = the first one). */
    public WikiScreen(Screen parent, String pageId) {
        super(Component.translatable("rpessentials.wiki.title"));
        this.parent = parent;
        WikiClientData.forgetValues();
        String anchor = null;
        if (pageId != null && pageId.indexOf('#') >= 0) {
            anchor = pageId.substring(pageId.indexOf('#') + 1);
            pageId = pageId.substring(0, pageId.indexOf('#'));
        }
        List<WikiIndex.Page> shown = visiblePages();
        this.pageId = pageId != null && canOpen(pageId) ? pageId : shown.isEmpty() ? null : shown.get(0).id();
        if (anchor != null && !anchor.isBlank() && this.pageId != null && this.pageId.equals(pageId)) this.pendingAnchor = WikiText.anchor(anchor);
    }

    // ── Pages ─────────────────────────────────────────────────────────────────

    /** May the local player open the wiki (module on, and staff when the server keeps it for the staff)? */
    public static boolean allowed() {
        if (!ClientFeatures.moduleOn("wiki")) return false;
        return ClientFeatures.moduleOn(net.rp.rpessentials.module.Modules.WIKI_STAFF) || ClientPerms.has(RpPerm.STAFF);
    }

    private static boolean has(String key) {
        RpPerm perm = RpPerm.byKey(key);
        return perm != null && ClientPerms.has(perm);
    }

    /** The pages of the list (hidden pages are left out: they open from a link). */
    static List<WikiIndex.Page> visiblePages() {
        List<WikiIndex.Page> out = new ArrayList<>();
        for (WikiIndex.Page p : WikiClientData.pages()) if (!p.hidden() && p.visible(WikiScreen::has, ClientFeatures::moduleOn)) out.add(p);
        return out;
    }

    private static boolean canOpen(String id) {
        WikiIndex.Page p = WikiIndex.byId(WikiClientData.pages(), id);
        return p != null && p.visible(WikiScreen::has, ClientFeatures::moduleOn);
    }

    private List<String> text(String id) {
        return texts.computeIfAbsent(id, WikiScreen::read);
    }

    private static List<String> read(String id) {
        WikiIndex.Page page = WikiIndex.byId(WikiClientData.pages(), id);
        String namespace = page == null ? RpEssentials.MODID : page.namespace();
        boolean own = page == null || !page.fromServer();
        String lang = Minecraft.getInstance().getLanguageManager().getSelected();
        Map<String, String> server = WikiClientData.serverTexts(id);
        String found = server.get(lang);
        if (found == null) found = server.get("");
        if (found == null && own) found = resource(namespace, id, lang);
        if (found == null) found = server.get("en_us");
        if (found == null && own) found = resource(namespace, id, "en_us");
        if (found == null && !server.isEmpty()) found = server.values().iterator().next();
        return found == null ? List.of("# " + id) : WikiText.parse(found).lines();
    }

    private static String resource(String namespace, String id, String lang) {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(namespace, "wiki/" + lang + "/" + id + ".md");
        Optional<net.minecraft.server.packs.resources.Resource> res = Minecraft.getInstance().getResourceManager().getResource(file);
        if (res.isEmpty()) return null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(res.get().open(), StandardCharsets.UTF_8))) {
            return String.join("\n", r.lines().toList());
        } catch (Exception e) {
            RpEssentials.LOGGER.warn("[Wiki] Cannot read {}: {}", file, e.getMessage());
            return null;
        }
    }

    private String title(String id) {
        return ColorHelper.translateAlternateColorCodes(WikiText.fill(WikiText.title(text(id), id), WikiClientData::value));
    }

    private boolean matches(String id) {
        if (query.isBlank()) return true;
        String q = query.trim().toLowerCase(Locale.ROOT);
        for (String line : text(id)) if (ColorHelper.stripAll(ColorHelper.translateAlternateColorCodes(line)).toLowerCase(Locale.ROOT).contains(q)) return true;
        return false;
    }

    private static String sectionTitle(String section) {
        String key = WikiIndex.sectionKey(section);
        if (key.equals(WikiIndex.PLAYERS) || key.equals(WikiIndex.STAFF)) return "§6§l" + I18n.get("rpessentials.wiki.section." + key);
        String s = ColorHelper.translateAlternateColorCodes(section);
        return s.indexOf('§') >= 0 ? s : "§6§l" + s;
    }

    /** Back from the editor: this page, its text read again (the server sends the new one in a moment). */
    void showPage(String id) {
        texts.clear();
        pageId = id;
        pendingAnchor = null;
        clickedAnchor = null;
        if (textList != null) textList.setScrollAmount(0);
    }

    /** New texts, images or values from the server: the screen is made again where it was. */
    public void dataChanged() {
        texts.clear();
        if (pageId != null && !canOpen(pageId)) pageId = null;
        if (pageId == null) {
            List<WikiIndex.Page> shown = visiblePages();
            if (!shown.isEmpty()) pageId = shown.get(0).id();
        }
        double scroll = textList == null ? 0 : textList.getScrollAmount();
        boolean focused = searchBox != null && searchBox.isFocused();
        rebuildWidgets();
        if (textList != null) textList.setScrollAmount(scroll);
        if (focused) setFocused(searchBox);
    }

    // ── Widgets ───────────────────────────────────────────────────────────────

    private int textX() { return LIST_W + MARGIN * 3 + 6; }

    @Override
    protected void initContent() {
        addRenderableWidget(GuiSkin.toggleButton(this.width, this::rebuildWidgets));

        int searchW = LIST_W + 2;
        if (searchBox == null) {
            searchBox = new SkinnedEditBox(this.font, MARGIN + 2, TOP + 6, searchW, 14, Component.translatable("rpessentials.wiki.search")).skin("search");
            searchBox.setHint(Component.literal("§7" + I18n.get("rpessentials.wiki.search")));
            searchBox.setMaxLength(48);
            searchBox.setResponder(v -> {
                query = v;
                // The page shown does not match any more: the first page that matches.
                if (pageId != null && !matches(pageId)) {
                    visiblePages().stream().filter(p -> matches(p.id())).findFirst().ifPresent(p -> {
                        pageId = p.id();
                        if (textList != null) textList.setScrollAmount(0);
                    });
                }
                boolean focused = searchBox.isFocused();
                rebuildWidgets();
                if (focused) setFocused(searchBox);
            });
        }
        addRenderableWidget(searchBox);

        // The page first: its headings make the contents shown under it in the list.
        int tx = textX(), tw = this.width - tx - MARGIN * 2;
        if (textList == null) textList = new ButtonRowList(Minecraft.getInstance(), LINE_H);
        textList.layout(tx - 7, TOP + 22, tw + 8, this.height - FOOTER_H - 10 - (TOP + 22));
        headingRows.clear();
        headings = pageId == null ? List.of() : WikiText.headings(text(pageId));
        textList.setRows(pageId == null ? List.of() : pageRows(text(pageId), textList.rowWidth() - 6));
        if (pendingAnchor != null) {
            scrollTo(pendingAnchor);
            pendingAnchor = null;
        }

        // Page list, with the section titles and the contents of the page shown.
        if (pageList == null) pageList = new ButtonRowList(Minecraft.getInstance(), LIST_ROW);
        pageList.layout(MARGIN - 4, TOP + 24, LIST_W + 8, this.height - 10 - (TOP + 24));
        int rw = pageList.rowWidth();
        List<ButtonRowList.Row> rows = new ArrayList<>();
        String last = null;
        boolean any = false;
        for (WikiIndex.Page p : visiblePages()) {
            if (!matches(p.id())) continue;
            any = true;
            String section = WikiIndex.sectionKey(p.section());
            if (!section.equals(last)) {
                last = section;
                ButtonRowList.Row title = new ButtonRowList.Row().text(UiLayout.fit(this.font, sectionTitle(p.section()), rw - 4), 2, 5);
                rows.add(title);
                rows.addAll(ButtonRowList.Row.under(title, 2));
            }
            boolean selected = p.id().equals(pageId);
            boolean icon = !p.icon().isEmpty() && !ItemIcons.cached(p.icon()).isEmpty();
            String label = UiLayout.fit(this.font, (selected ? "§e▶ " : "§7") + title(p.id()), rw - 8 - (icon ? ICON * 2 : 0));
            ButtonRowList.Row row = new ButtonRowList.Row().add(Button.builder(Component.literal(label), b -> open(p.id()))
                    .size(rw, 16).build(SkinnedButton.row(selected, "pages")), 0, 1);
            if (icon) row.add(new ItemIcon(p.icon(), false), 1, 1);
            rows.add(row);
            rows.addAll(ButtonRowList.Row.under(row, 2));
            if (selected) contents(rows, rw);
        }
        if (!any) rows.add(new ButtonRowList.Row().text("§8" + I18n.get("rpessentials.wiki.none"), 2, 5));
        pageList.setRows(rows);
        addRenderableWidget(pageList);
        addRenderableWidget(textList);

        // Footer: Back (when opened from another screen) and Close.
        int y = this.height - FOOTER_H - 2;
        if (parent != null) {
            addRenderableWidget(Button.builder(Component.translatable("rpessentials.wiki.back"), b -> Minecraft.getInstance().setScreen(parent))
                    .pos(tx, y).size(70, 20).build(SkinnedButton.named("back")));
        }
        int closeX = this.width - MARGIN * 2 - 70;
        addRenderableWidget(Button.builder(Component.translatable("rpessentials.wiki.close"), b -> closeAll())
                .pos(closeX, y).size(70, 20).build(SkinnedButton.named("close")));
        // Editor of the wiki of the server.
        if (ClientPerms.has(RpPerm.WIKI_EDIT)) {
            if (pageId != null) {
                addRenderableWidget(Button.builder(Component.literal("§e✎ §r" + I18n.get("rpessentials.wiki.edit")), b ->
                                net.neoforged.neoforge.network.PacketDistributor.sendToServer(net.rp.rpessentials.network.WikiEditPacket.open(
                                        pageId, Minecraft.getInstance().getLanguageManager().getSelected())))
                        .pos(closeX - 74, y).size(70, 20)
                        .tooltip(Tooltip.create(Component.translatable("rpessentials.wiki.edit.tooltip")))
                        .build(SkinnedButton.named("edit")));
            }
            addRenderableWidget(Button.builder(Component.literal("§a+ §r" + I18n.get("rpessentials.wiki.new")), b ->
                            Minecraft.getInstance().setScreen(new WikiEditorScreen(this, "", "", "# \n", List.of(), false, true, "", 0, false)))
                    .pos(closeX - 148, y).size(70, 20)
                    .tooltip(Tooltip.create(Component.translatable("rpessentials.wiki.new.tooltip")))
                    .build(SkinnedButton.named("new")));
        }
    }

    /** The headings of the page shown, under it in the list (indented by level). */
    private void contents(List<ButtonRowList.Row> rows, int rw) {
        if (headings.isEmpty()) return;
        int top = 9;
        for (WikiText.Heading h : headings) top = Math.min(top, h.level());
        for (WikiText.Heading h : headings) {
            int indent = 8 + (h.level() - top) * 7;
            ButtonRowList.Row row = new ButtonRowList.Row().add(new Contents(h, rw - indent), indent, 1);
            rows.add(row);
            rows.addAll(ButtonRowList.Row.under(row, 1));
        }
        rows.add(new ButtonRowList.Row());
    }

    private void open(String id) {
        open(id, null);
    }

    /** Opens a page (null id: the page shown) and goes to a heading (null: the top). */
    private void open(String id, String anchor) {
        boolean same = id == null || id.equals(pageId);
        if (!same) pageId = id;
        clickedAnchor = null;
        if (anchor == null || anchor.isBlank()) {
            if (textList != null) textList.setScrollAmount(0);
            if (!same || id != null) rebuildWidgets();
            return;
        }
        if (same && textList != null) {
            scrollTo(WikiText.anchor(anchor));
            return;
        }
        if (textList != null) textList.setScrollAmount(0);
        pendingAnchor = WikiText.anchor(anchor);
        rebuildWidgets();
    }

    /** Scrolls the page to a heading (an unknown one: nothing happens). */
    void scrollTo(String anchor) {
        for (int i = 0; i < headings.size() && i < headingRows.size(); i++) {
            if (headings.get(i).anchor().equals(anchor)) {
                textList.setScrollAmount(headingRows.get(i) * LINE_H);
                clickedAnchor = anchor;
                clickedScroll = textList.getScrollAmount();
                return;
            }
        }
    }

    /** Anchor of the heading the reader is at: the last one at the top of the page or above it. */
    private String currentAnchor() {
        if (textList == null || headings.isEmpty()) return null;
        double scroll = textList.getScrollAmount();
        if (clickedAnchor != null && Math.abs(scroll - clickedScroll) < 1) return clickedAnchor;
        clickedAnchor = null;
        String current = null;
        for (int i = 0; i < headings.size() && i < headingRows.size(); i++) {
            if (headingRows.get(i) * LINE_H <= scroll + LINE_H * 2) current = headings.get(i).anchor();
        }
        return current;
    }

    private void closeAll() {
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void onClose() {
        // Escape: back to the screen it was opened from.
        Minecraft.getInstance().setScreen(parent);
    }

    // ── Text ──────────────────────────────────────────────────────────────────

    /**
     * Lines of a page, wrapped to {@code width}. The row of each heading goes in {@link #headingRows}, in the order of
     * {@link WikiText#headings}.
     */
    List<ButtonRowList.Row> pageRows(List<String> lines, int width) {
        WikiClientData.ask(WikiText.placeholders(lines));
        List<ButtonRowList.Row> rows = new ArrayList<>();
        boolean gap = true; // nothing yet, or an empty line just added
        boolean title = false;
        for (String raw : lines) {
            String line = WikiText.fill(raw.stripTrailing(), WikiClientData::value);
            int level = WikiText.headingLevel(raw);
            if (level == 1 && !title) { title = true; continue; } // title, drawn above
            if (line.isBlank()) {
                if (!gap) rows.add(new ButtonRowList.Row());
                gap = true;
                continue;
            }
            if (level > 0 && level <= 2 && !gap) rows.add(new ButtonRowList.Row());
            gap = false;
            WikiText.ListItem item = WikiText.listItem(line);
            if (level > 0) {
                headingRows.add(rows.size());
                String text = line.substring(Math.min(line.length(), WikiText.headingLevel(line) + 1));
                add(rows, WikiText.inline(text, WikiText.headingStyle(level, Style.EMPTY), WikiScreen::link), 0, width);
                // A line under the headings of the first two levels: the parts of the page are easy to tell apart.
                if (level <= 2) rows.add(new ButtonRowList.Row().add(new Rule(width), 0, -3));
            } else if (line.startsWith("![")) {
                image(rows, line, width);
            } else if (line.trim().equals("---")) {
                rows.add(new ButtonRowList.Row().add(new Rule(width), 0, 0));
            } else if (item != null) {
                int indent = item.level() * 10;
                int mark = item.number() != null ? 17 : 10; // "12." is wider than a dot
                Style style = Style.EMPTY.withColor(WikiText.LIST);
                int before = rows.size();
                if (!items(rows, item.text(), style, indent + mark, width - indent - mark)) {
                    add(rows, WikiText.inline(item.text(), style, WikiScreen::link), indent + mark, width - indent - mark);
                }
                if (rows.size() > before) rows.get(before).text(item.number() != null ? "§6§l" + item.number() + "."
                        : item.level() == 0 ? "§6•" : "§6◦", indent + 2, 1);
            } else if (line.startsWith("> ")) {
                int before = rows.size();
                add(rows, WikiText.inline(line.substring(2), Style.EMPTY.withColor(WikiText.TIP).withItalic(true), WikiScreen::link), 7, width - 7);
                for (int i = before; i < rows.size(); i++) rows.get(i).text("§3▍", 0, 1);
            } else {
                Style style = Style.EMPTY.withColor(WikiText.TEXT);
                if (!items(rows, line, style, 0, width)) add(rows, WikiText.inline(line, style, WikiScreen::link), 0, width);
            }
        }
        return rows;
    }

    private void add(List<ButtonRowList.Row> rows, Component text, int x, int width) {
        for (FormattedCharSequence l : this.font.split(text, width)) rows.add(new ButtonRowList.Row().add(new Line(l, width), x, 1));
    }

    /**
     * A line that starts with [item:...]: the icons on the left (two rows high), the text beside them. False when the
     * line does not start with an item.
     */
    private boolean items(List<ButtonRowList.Row> rows, String line, Style style, int x, int width) {
        WikiText.LeadingItems li = WikiText.leadingItems(line);
        if (li == null) return false;
        int iconsW = li.items().size() * ICON;
        int textX = x + iconsW + 3, textW = Math.max(40, width - iconsW - 3);
        List<FormattedCharSequence> wrapped = li.rest().isBlank() ? List.of()
                : this.font.split(WikiText.inline(li.rest().trim(), style, WikiScreen::link), textW);
        ButtonRowList.Row first = new ButtonRowList.Row(), second = new ButtonRowList.Row();
        for (int i = 0; i < li.items().size(); i++) first.add(new ItemIcon(li.items().get(i), true), x + i * ICON, 2);
        if (wrapped.size() == 1) first.add(new Line(wrapped.get(0), textW), textX, 6);
        else if (wrapped.size() > 1) {
            first.add(new Line(wrapped.get(0), textW), textX, 2);
            second.add(new Line(wrapped.get(1), textW), textX, 2);
        }
        rows.add(first);
        rows.add(second);
        for (int i = 2; i < wrapped.size(); i++) rows.add(new ButtonRowList.Row().add(new Line(wrapped.get(i), textW), textX, 1));
        return true;
    }

    /**
     * {@code ![caption](target size align)}: target {@code namespace:path.png} (resources) or {@code name.png} (folder
     * wiki/images of the server); size {@code 120} (width), {@code x60} (height) or {@code 120x60}, else the size of
     * the image; align {@code left}, {@code center} (default) or {@code right}. Always made smaller to fit the page,
     * never stretched out of shape unless both sides are given.
     */
    private void image(List<ButtonRowList.Row> rows, String line, int width) {
        Matcher m = IMAGE.matcher(line.trim());
        if (!m.matches()) {
            add(rows, Component.literal(line).withStyle(ChatFormatting.DARK_GRAY), 0, width);
            return;
        }
        String caption = m.group(1).trim(), target = m.group(2);
        ResourceLocation id;
        int nw, nh;
        if (target.contains(":")) {
            id = ResourceLocation.tryParse(target);
            int[] size = id == null ? null : resourceSize(id);
            if (size == null) {
                missing(rows, target);
                return;
            }
            nw = size[0];
            nh = size[1];
        } else {
            WikiClientData.Image img = WikiClientData.image(target);
            if (img == null) {
                rows.add(new ButtonRowList.Row().text("§8" + I18n.get("rpessentials.wiki.image_loading"), 0, 1));
                return;
            }
            if (WikiClientData.missing(img)) {
                missing(rows, target);
                return;
            }
            id = img.id();
            nw = img.width();
            nh = img.height();
        }
        int w = nw, h = nh;
        String align = "center";
        for (String opt : m.group(3).trim().split("\\s+")) {
            String o = opt.toLowerCase(Locale.ROOT);
            if (o.equals("left") || o.equals("right") || o.equals("center")) { align = o; continue; }
            Matcher s = SIZE.matcher(o);
            if (!s.matches()) continue;
            if (s.group(3) != null) { w = Integer.parseInt(s.group(3)); h = Math.max(1, w * nh / Math.max(1, nw)); }
            else if (s.group(1) != null && s.group(2) != null) { w = Integer.parseInt(s.group(1)); h = Integer.parseInt(s.group(2)); }
            else if (s.group(1) != null) { w = Integer.parseInt(s.group(1)); h = Math.max(1, w * nh / Math.max(1, nw)); }
            else if (s.group(2) != null) { h = Integer.parseInt(s.group(2)); w = Math.max(1, h * nw / Math.max(1, nh)); }
        }
        w = Math.max(1, Math.min(w, 4096));
        h = Math.max(1, Math.min(h, 4096));
        if (w > width) { h = Math.max(1, h * width / w); w = width; }
        int x = align.equals("left") ? 0 : align.equals("right") ? width - w : (width - w) / 2;
        int count = (h + LINE_H - 1) / LINE_H;
        rows.add(new ButtonRowList.Row().add(new Picture(id, w, h), x, 0));
        for (int i = 1; i < count; i++) rows.add(new ButtonRowList.Row());
        if (!caption.isEmpty()) {
            Component c = WikiText.inline(caption, Style.EMPTY.withColor(0x999999).withItalic(true), WikiScreen::link);
            for (FormattedCharSequence l : this.font.split(c, width)) {
                int lw = this.font.width(l);
                int cx = align.equals("left") ? 0 : align.equals("right") ? width - lw : (width - lw) / 2;
                rows.add(new ButtonRowList.Row().add(new Line(l, lw), cx, 1));
            }
        }
    }

    private void missing(List<ButtonRowList.Row> rows, String target) {
        rows.add(new ButtonRowList.Row().text("§8[" + I18n.get("rpessentials.wiki.image_missing", target) + "]", 0, 1));
    }

    /** Width and height of a PNG of the resources, read in its header; null when it does not exist. */
    private static int[] resourceSize(ResourceLocation id) {
        return SIZES.computeIfAbsent(id, k -> {
            Optional<net.minecraft.server.packs.resources.Resource> res = Minecraft.getInstance().getResourceManager().getResource(k);
            if (res.isEmpty()) return null;
            try (InputStream in = res.get().open()) {
                byte[] head = in.readNBytes(24);
                if (head.length < 24) return null;
                int w = java.nio.ByteBuffer.wrap(head, 16, 4).getInt(), h = java.nio.ByteBuffer.wrap(head, 20, 4).getInt();
                return w > 0 && h > 0 ? new int[]{w, h} : null;
            } catch (Exception e) {
                return null;
            }
        });
    }

    // ── Links ────────────────────────────────────────────────────────────────

    /** [text](target): command, page:&lt;id&gt;, page:&lt;id&gt;#&lt;heading&gt;, #&lt;heading&gt;, config:&lt;file&gt;:&lt;path&gt; or an address. */
    private static Component link(String text, String target, Style base) {
        Style s = base.withColor(0x55DDFF).withUnderlined(true);
        String hover;
        ClickEvent click;
        if (target.startsWith("/")) {
            click = new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, target);
            hover = "rpessentials.wiki.link.command";
            s = s.withColor(ChatFormatting.YELLOW);
        } else if (target.startsWith("page:")) {
            click = new ClickEvent(ClickEvent.Action.CHANGE_PAGE, target);
            hover = "rpessentials.wiki.link.page";
        } else if (target.startsWith("#")) {
            // A heading of the same page.
            click = new ClickEvent(ClickEvent.Action.CHANGE_PAGE, "page:" + target);
            hover = "rpessentials.wiki.link.heading";
        } else if (target.startsWith("config:")) {
            // Only for who can open the Config Manager: a plain text for the others.
            if (!ClientPerms.has(RpPerm.CONFIG_GUI)) return Component.literal(text).withStyle(base.withColor(0xAAAAAA));
            click = new ClickEvent(ClickEvent.Action.CHANGE_PAGE, target);
            hover = "rpessentials.wiki.link.config";
            s = s.withColor(0x77EE99);
        } else {
            click = new ClickEvent(ClickEvent.Action.OPEN_URL, target);
            hover = "rpessentials.wiki.link.url";
        }
        return Component.literal(text).withStyle(s.withClickEvent(click).withHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT, Component.translatable(hover, target))));
    }

    /** A click on a link of the page. */
    void linkClicked(Style style) {
        ClickEvent e = style == null ? null : style.getClickEvent();
        if (e == null) return;
        String v = e.getValue();
        switch (e.getAction()) {
            case SUGGEST_COMMAND -> Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.ChatScreen(v));
            case CHANGE_PAGE -> {
                if (v.startsWith("page:")) {
                    String id = v.substring(5).trim(), anchor = null;
                    int hash = id.indexOf('#');
                    if (hash >= 0) {
                        anchor = id.substring(hash + 1);
                        id = id.substring(0, hash).trim();
                    }
                    if (id.isEmpty()) open(null, anchor);
                    else if (canOpen(id)) open(id, anchor);
                } else if (v.startsWith("config:")) {
                    String[] parts = v.substring(7).split(":", 2);
                    ConfigManagerScreen.focusOnOpen(parts[0], parts.length > 1 ? parts[1] : null);
                    net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                            new net.rp.rpessentials.network.RequestOpenGuiPacket(net.rp.rpessentials.network.RequestOpenGuiPacket.GuiType.CONFIG_MANAGER));
                }
            }
            default -> handleComponentClicked(style); // an address: the vanilla confirmation
        }
    }

    private void itemTooltip(ItemStack stack) {
        if (stack.isEmpty()) return;
        setTooltipForNextRenderPass(Screen.getTooltipFromItem(Minecraft.getInstance(), stack).stream()
                .map(Component::getVisualOrderText).toList());
    }

    /** One line of text whose links can be clicked and hovered. */
    private class Line extends AbstractWidget {
        private final FormattedCharSequence text;

        Line(FormattedCharSequence text, int width) {
            super(0, 0, width, LINE_H, Component.empty());
            this.text = text;
        }

        private Style styleAt(double mouseX) {
            return WikiScreen.this.font.getSplitter().componentStyleAtWidth(text, (int) (mouseX - getX()));
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            g.drawString(WikiScreen.this.font, text, getX(), getY(), 0xFFFFFF, GuiSkin.textShadow());
            if (!isHovered()) return;
            Style st = styleAt(mouseX);
            HoverEvent hover = st == null ? null : st.getHoverEvent();
            if (hover == null) return;
            Component tip = hover.getValue(HoverEvent.Action.SHOW_TEXT);
            if (tip != null) setTooltipForNextRenderPass(WikiScreen.this.font.split(tip, 220));
            HoverEvent.ItemStackInfo item = hover.getValue(HoverEvent.Action.SHOW_ITEM);
            if (item != null) itemTooltip(item.getItemStack());
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            linkClicked(styleAt(mouseX));
        }

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager sounds) {
            // Text: no click sound unless it is a link (sound played by the action itself).
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** An item icon (a tag or a pattern shows its items in turn), with its tooltip. */
    private class ItemIcon extends AbstractWidget {
        private final String item;
        private final boolean tooltip;

        ItemIcon(String item, boolean tooltip) {
            super(0, 0, 16, 16, Component.empty());
            this.item = item;
            this.tooltip = tooltip;
            this.active = false;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            ItemStack stack = ItemIcons.cycle(item);
            if (stack.isEmpty()) {
                g.drawString(WikiScreen.this.font, "§c?", getX() + 5, getY() + 4, 0xFFFFFF, false);
                return;
            }
            g.renderItem(stack, getX(), getY());
            if (tooltip && isHovered()) itemTooltip(stack);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {}
    }

    /** A heading in the contents of the page: a click goes to it; the one the reader is at is shown in yellow. */
    private class Contents extends AbstractWidget {
        private final WikiText.Heading heading;

        Contents(WikiText.Heading heading, int width) {
            super(0, 0, width, LIST_ROW * 2 - 1, Component.literal(WikiText.headingText(heading.text())));
            this.heading = heading;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            boolean current = heading.anchor().equals(currentAnchor());
            String text = WikiText.headingText(WikiText.fill(heading.text(), WikiClientData::value));
            String color = current ? "§e" : isHovered() ? "§f" : heading.level() <= 2 ? "§7" : "§8";
            if (current) g.fill(getX() - 4, getY(), getX() - 3, getY() + getHeight(), 0xFFFFD700);
            g.drawString(WikiScreen.this.font, UiLayout.fit(WikiScreen.this.font, color + text, getWidth()), getX(), getY() + 2, 0xFFFFFF, GuiSkin.textShadow());
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            scrollTo(heading.anchor());
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {
            defaultButtonNarrationText(out);
        }
    }

    /** {@code ---}: a line across the page. */
    private static class Rule extends AbstractWidget {
        Rule(int width) {
            super(0, 0, width, LINE_H, Component.empty());
            this.active = false;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            g.fill(getX(), getY() + 4, getX() + getWidth(), getY() + 5, 0xFF555555);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {}
    }

    /** A picture of the page, drawn at its size. */
    private static class Picture extends AbstractWidget {
        private final ResourceLocation id;

        Picture(ResourceLocation id, int w, int h) {
            super(0, 0, w, h, Component.empty());
            this.id = id;
            this.active = false;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float delta) {
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            g.blit(id, getX(), getY(), 0, 0, getWidth(), getHeight(), getWidth(), getHeight());
            com.mojang.blaze3d.systems.RenderSystem.disableBlend();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput out) {}
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float delta) {
        GuiSkin.background(g, this.width, this.height, 0x99000000);
        int listRight = LIST_W + MARGIN * 2;
        GuiSkin.panel(g, "pages", MARGIN - 2, TOP, listRight + 2, this.height - 6, 0xBB111111);
        GuiSkin.accent(g, MARGIN - 2, TOP, listRight + 2, TOP + 2, 0xFF8B6914);
        int tx = textX();
        GuiSkin.panel(g, "content", tx - 8, TOP, this.width - MARGIN + 2, this.height - 6, 0xBB111111);
        GuiSkin.accent(g, tx - 8, TOP, this.width - MARGIN + 2, TOP + 2, 0xFF8B6914);
        String title = pageId == null ? I18n.get("rpessentials.wiki.title") : title(pageId);
        g.drawString(this.font, UiLayout.fit(this.font, "§6✦ §6" + title, this.width - tx - MARGIN * 2), tx, TOP + 9, 0xFFD700, GuiSkin.textShadow());
        GuiSkin.separator(g, "footer", tx - 1, this.height - FOOTER_H - 7, this.width - MARGIN - 7, this.height - FOOTER_H - 6, 0xFF444444);
        if (pageId == null) {
            g.drawCenteredString(this.font, I18n.get("rpessentials.wiki.none"), (tx + this.width) / 2, this.height / 2, 0x888888);
        }
        renderScreen(g, mouseX, mouseY, delta);
    }

    @Override
    //#if forge
    //? public void renderBackground(GuiGraphics g) {
    //#else
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
    //#endif
        // Drawn in renderContent.
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** Tooltip of the buttons that open the wiki. */
    public static Tooltip tooltip() { return Tooltip.create(Component.translatable("rpessentials.wiki.open_hover")); }
}
