package net.rp.rpessentials.client.gui;

import net.rp.rpessentials.client.skin.SkinnedEditBox;
import net.rp.rpessentials.client.skin.SkinnedButton;
import net.rp.rpessentials.client.skin.GuiSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.config.ConfigInspector;
import net.rp.rpessentials.network.ConfigFileEntriesPacket;
import net.rp.rpessentials.network.ConfigGuiFilesPacket;
import net.rp.rpessentials.network.RequestConfigFilePacket;
import net.rp.rpessentials.network.SaveConfigEntriesPacket;

import java.util.*;

/**
 * Dynamic Config Manager GUI.
 * <p>
 * Layout:
 *  ┌──────────────┬──────────────────────────────────────────────┐
 *  │ File panel   │ Entries panel (scrollable)                   │
 *  │ ─────────── │ ─────────────────────────────────────────────│
 *  │ Core         │  [Section Header]                            │
 *  │ Chat         │  entryKey  [widget]  (i) comment indicator   │
 *  │ Schedule     │  entryKey  [widget]                          │
 *  │ Moderation   │  ...                                         │
 *  │ Professions  │ ─────────────────────────────────────────────│
 *  │ Messages     │  [Apply Changes]  [Discard]  [↑/↓ scroll]   │
 *  └──────────────┴──────────────────────────────────────────────┘
 * <p>
 * Scrolling: the file list and the entries are Minecraft list widgets (ButtonRowList).
 * Rebuilds widgets on scroll, file switch, or after server response.
 * <p>
 * Pending changes are stored in a Map<path, newValue> and highlighted in yellow.
 * "Apply" sends SaveConfigEntriesPacket; server responds with updated entries.
 */
@OnlyIn(Dist.CLIENT)
public class ConfigManagerScreen extends net.rp.rpessentials.client.skin.CanvasScreen {

    // =========================================================================
    // LAYOUT CONSTANTS
    // =========================================================================
    private static final int FILE_PANEL_W = 90;
    private static final int MARGIN       = 6;
    private static final int PANEL_TOP    = 16;
    private static final int FOOTER_H     = 30;
    /** Left edge of the right panel content, inside the frame (7 px border of the textures). */
    private static final int FORM_X       = FILE_PANEL_W + MARGIN * 3 + 6;

    /** Pixel height of each row of the entries list. */
    private static final int ENTRY_H   = 22;

    /** Widget widths for value editors. */
    private static final int BOOL_W    = 54;
    private static final int NUMERIC_W = 90;
    private static final int STRING_W  = 200;

    // =========================================================================
    // STATE
    // =========================================================================
    /** Config file list received from server. */
    private final List<ConfigGuiFilesPacket.FileEntry> files;

    /** Currently selected file id. null until first selection. */
    private String selectedFileId = null;

    /** Entries for the currently selected file. Null while loading. */
    private List<ConfigFileEntriesPacket.EntryTransfer> currentEntries = null;

    /** Pending edits: fullPath → new serialized value. Highlighted in yellow. */
    private final Map<String, String> pendingChanges = new LinkedHashMap<>();

    /** Current value of each EditBox, keyed by fullPath. */
    private final Map<String, String> editBoxValues  = new LinkedHashMap<>();

    /** "Loading…" state while waiting for server response. */
    private boolean loading = false;
    /** When the current file was last asked to the server, and how many times: the request is sent again until it answers. */
    private long requestSentAt = 0L;
    private int requestAttempts = 0;
    /** The server did not answer after every attempt: the Refresh button asks again. */
    private boolean loadFailed = false;
    private static final long RETRY_DELAY_MS = 1500L;
    private static final int MAX_ATTEMPTS = 5;

    private boolean pendingRebuild = false;
    private int pendingRemoveIdx = -1;
    private Button applyButton;
    /** Apply clicked once while the profession system switch is changed: the next click applies. */
    private boolean confirmProfessionToggle = false;
    /** Close was clicked once with unapplied changes: the next click (or Escape) closes. */
    private boolean confirmClose = false;
    /** File clicked once while changes are not applied: clicking it again opens it (changes dropped). */
    private String confirmFile = null;
    private Button discardButton;
    /** Reset button clicked once (path of its option): the next click puts the default value back. */
    private String pendingResetPath = null;
    /** Discard clicked once: the next click drops every change. */
    private boolean confirmDiscard = false;

    private record ModHeader(int y, String name, int color) {}
    private final List<ModHeader> modHeaders = new ArrayList<>();
    /** File list: Minecraft list widget, kept between rebuilds (scroll position). */
    private ButtonRowList fileList;

    /** Search: text typed, the field (kept between rebuilds so it keeps focus), and entries of every file. */
    private String searchQuery = "";
    private net.minecraft.client.gui.components.EditBox searchBox;
    private final Map<String, List<ConfigFileEntriesPacket.EntryTransfer>> fileCache = new java.util.HashMap<>();
    private boolean prefetched = false;
    /** Entries of the selected file: Minecraft list widget, kept between rebuilds (scroll position). */
    private ButtonRowList entriesList;

    /** State of the modules, sent by the server with every file (display mode, preset, undo). */
    private ConfigFileEntriesPacket.ModuleState moduleState = new ConfigFileEntriesPacket.ModuleState(false, "", 0, List.of());
    /** Simple display mode: the advanced options are shown anyway after a click (until the screen is closed). */
    private boolean showAdvanced = false;
    /** Preset key or "undo" clicked once on the Modules page: the next click applies it. */
    private String armedAction = null;
    /** Apply clicked once while modules are turned off: the next click applies. */
    private boolean confirmModulesOff = false;
    private static final String MODULES_FILE = "modules";

    /** Option to show when the Config Manager opens next (link of the wiki): file and path. */
    private static String nextFocusFile, nextFocusPath;
    /** Option highlighted (and scrolled to) for a few seconds after it opened. */
    private String focusPath;
    private long focusUntil = 0L;
    private boolean focusScrolled = false, focusExpired = false;
    private int focusIndex = -1;
    private static final long FOCUS_MS = 4000L;

    /** The next Config Manager opens on this option (file id, path "Section.option"), highlighted. */
    public static void focusOnOpen(String fileId, String path) {
        nextFocusFile = fileId;
        nextFocusPath = path;
    }

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    public ConfigManagerScreen(List<ConfigGuiFilesPacket.FileEntry> files) {
        super(Component.translatable("rpessentials.gui.config.title"));
        this.files = files;
        // A link of the wiki: that file and that option; otherwise the first file.
        String focusFile = nextFocusFile;
        if (focusFile != null && files.stream().anyMatch(f -> f.id().equals(focusFile))) {
            focusPath = nextFocusPath;
            requestFile(focusFile);
        } else if (!files.isEmpty()) {
            requestFile(files.get(0).id());
        }
        nextFocusFile = null;
        nextFocusPath = null;
    }

    // =========================================================================
    // PACKET CALLBACK — called by ConfigFileEntriesPacket handler
    // =========================================================================

    public void onFileDataReceived(ConfigFileEntriesPacket packet) {
        fileCache.put(packet.fileId(), packet.entries());
        moduleState = packet.modules();
        if (MODULES_FILE.equals(packet.fileId())) armedAction = null;
        if (selectedFileId != null && !packet.fileId().equals(selectedFileId)) {
            // Another file, fetched for the search: only the match counts change.
            rebuildKeepingSearchFocus();
            return;
        }
        selectedFileId  = packet.fileId();
        currentEntries  = packet.entries();
        loading         = false;
        loadFailed      = false;
        // The scroll position is kept after a save or a refresh; requestFile() goes back to the top for another file.
        // Preserve editBox values for entries that were already being edited
        // (happens on refresh after apply — keep any unsaved changes)
        // We only clear editBox values for entries that DON'T have pending changes
        for (ConfigFileEntriesPacket.EntryTransfer e : currentEntries) {
            if (!pendingChanges.containsKey(e.fullPath())) {
                editBoxValues.remove(e.fullPath());
            }
        }
        clearWidgets();
        init();
    }

    // =========================================================================
    // INIT — builds all visible widgets
    // =========================================================================

    @Override
    protected void initContent() {
        addRenderableWidget(GuiSkin.toggleButton(this.width, this::rebuildWidgets));

        buildSearchBox();
        buildFilePanel();
        if (loading) {
            buildLoadingPanel();
        } else if (currentEntries != null) {
            buildEntriesPanel();
        }
        buildFooter();
    }

    // ── File panel (left side) ─────────────────────────────────────────────
    private void buildFilePanel() {
        modHeaders.clear();
        if (fileList == null) fileList = new ButtonRowList(Minecraft.getInstance(), 18);
        fileList.layout(MARGIN - 4, PANEL_TOP + 20, FILE_PANEL_W + 5, this.height - 13 - (PANEL_TOP + 20));
        int rw = fileList.rowWidth();
        List<ButtonRowList.Row> rows = new ArrayList<>();
        String lastMod = null;
        for (ConfigGuiFilesPacket.FileEntry file : files) {
            if (!file.mod().isEmpty() && !file.mod().equals(lastMod)) {
                lastMod = file.mod();
                int color = file.modColor() == 0 ? 0xFFD700 : file.modColor();
                net.minecraft.client.gui.components.StringWidget title = new net.minecraft.client.gui.components.StringWidget(
                        rw, 16, Component.literal(this.font.plainSubstrByWidth(file.mod(), rw)).withStyle(s -> s.withColor(color)), this.font);
                title.alignLeft();
                rows.add(new ButtonRowList.Row().add(title, 2));
            }
            final String fid = file.id();
            final boolean selected = fid.equals(selectedFileId);
            int matches = searching() ? matchCount(fid) : -1;
            String count = !searching() ? "" : matches < 0 ? " §8…" : " §8(" + matches + ")";
            boolean dim = searching() && matches == 0;
            Component label = dim
                    ? Component.literal((selected ? "§8▶ " : "§8  ") + file.displayName() + count)
                    : file.color() == 0
                    ? Component.literal((selected ? "§e§l▶ " : "§7  ") + file.displayName() + count)
                    : Component.literal((selected ? "▶ " : "  ") + file.displayName()).withStyle(s -> s.withColor(file.color()).withBold(selected))
                            .append(Component.literal(count));
            boolean armed = fid.equals(confirmFile);
            if (armed) label = Component.literal(UiLayout.fit(this.font,
                    "§c" + I18n.get("rpessentials.gui.unsaved.discard_switch"), rw - 6));
            rows.add(new ButtonRowList.Row().add(Button.builder(label, btn -> {
                        if (!pendingChanges.isEmpty() && !fid.equals(selectedFileId) && !fid.equals(confirmFile)) {
                            confirmFile = fid;
                            rebuild();
                            return;
                        }
                        confirmFile = null;
                        requestFile(fid);
                    })
                    .tooltip(armed ? Tooltip.create(Component.translatable("rpessentials.gui.unsaved.discard_switch_tooltip")) : null)
                    .size(rw, 16).build(SkinnedButton.row(selected, "files")), 0));
        }
        fileList.setRows(rows);
        addRenderableWidget(fileList);
    }

    private ConfigGuiFilesPacket.FileEntry selectedEntry() {
        for (ConfigGuiFilesPacket.FileEntry f : files) if (f.id().equals(selectedFileId)) return f;
        return null;
    }

    // ── Loading placeholder ────────────────────────────────────────────────
    private void buildLoadingPanel() {
        int cx = (FORM_X + this.width) / 2;
        int cy = this.height / 2;
        // Text drawn in render(); the request is sent again by tick(). Refresh only shows once every attempt failed.
        if (!loadFailed) return;
        addRenderableWidget(Button.builder(
                        Component.translatable("rpessentials.gui.config.btn_refresh"),
                        btn -> refreshFile())
                .pos(cx - 30, cy + 10).size(60, 18).build(SkinnedButton.named("retry")));
    }

    // ── Entries panel (right side, scrollable) ─────────────────────────────

    private void buildEntriesPanel() {
        if (currentEntries == null || currentEntries.isEmpty()) return;

        int formX  = FORM_X;
        int formW  = this.width - formX - MARGIN * 2;
        int startY = PANEL_TOP + 30;
        if (entriesList == null) entriesList = new ButtonRowList(Minecraft.getInstance(), ENTRY_H);
        entriesList.layout(formX - 7, startY, formW + 8, this.height - FOOTER_H - 10 - startY);
        int rw = entriesList.rowWidth();

        List<ButtonRowList.Row> rows = new ArrayList<>();
        if (MODULES_FILE.equals(selectedFileId)) {
            focusIndex = -1;
            buildModulesRows(rows, rw);
            entriesList.setRows(rows);
            scrollToFocus();
            addRenderableWidget(entriesList);
            return;
        }
        List<ConfigFileEntriesPacket.EntryTransfer> shown = filtered(currentEntries);
        int hidden = searching() ? 0 : hiddenCount(currentEntries);
        if (shown.isEmpty() && hidden == 0) {
            rows.add(new ButtonRowList.Row().text("§8" + I18n.get("rpessentials.gui.config.search_none"), 4, 7));
        }
        focusIndex = -1;
        for (ConfigFileEntriesPacket.EntryTransfer entry : shown) {
            if (entry.fullPath().equals(focusPath)) focusIndex = rows.size();
            rows.add(entry.isSection() ? sectionRow(formatSectionName(entry.key()))
                    : optionRow(entry, rw, formatKeyName(entry.key()), entry.comment()));
        }
        // Simple display mode: how many advanced options are hidden, and the button that shows them.
        if (!searching() && moduleState.simple() && (hidden > 0 || showAdvanced)) {
            String text = showAdvanced ? I18n.get("rpessentials.gui.config.advanced_shown")
                    : I18n.get("rpessentials.gui.config.advanced_hidden", hidden);
            String btn = I18n.get(showAdvanced ? "rpessentials.gui.config.advanced_hide" : "rpessentials.gui.config.advanced_show");
            int bw = Math.min(this.font.width(btn) + 12, rw / 2);
            rows.add(new ButtonRowList.Row()
                    .text("§8" + UiLayout.fit(this.font, text, rw - bw - 14), 6, 7)
                    .add(Button.builder(Component.literal(btn), b -> { showAdvanced = !showAdvanced; rebuild(); })
                            .tooltip(Tooltip.create(Component.translatable("rpessentials.gui.config.advanced_tooltip")))
                            .size(bw, 16).build(SkinnedButton.named("advanced")), rw - bw - 2, 2));
        }
        entriesList.setRows(rows);
        scrollToFocus();
        addRenderableWidget(entriesList);
    }

    /** Once, when the option of a wiki link is in the list: scrolled to, highlighted for a few seconds. */
    private void scrollToFocus() {
        if (focusPath == null || focusScrolled || focusIndex < 0) return;
        focusScrolled = true;
        focusUntil = net.minecraft.Util.getMillis() + FOCUS_MS;
        entriesList.setScrollAmount(Math.max(0, focusIndex * ENTRY_H - entriesList.getHeight() / 3));
    }

    private boolean focused(ConfigFileEntriesPacket.EntryTransfer e) {
        return !focusExpired && e.fullPath().equals(focusPath);
    }

    private ButtonRowList.Row sectionRow(String title) {
        return new ButtonRowList.Row().block("section_header", 0xBB1A1A1A, 0, 1)
                .text(Component.literal(title).withStyle(s -> s.withBold(true).withColor(sectionColor())).getVisualOrderText(), 4, 7);
    }

    /** One option: reset button, name (comment on hover), range, advanced note, value widget. */
    private ButtonRowList.Row optionRow(ConfigFileEntriesPacket.EntryTransfer entry, int rw, String name, String comment) {
        {
            ButtonRowList.Row row = new ButtonRowList.Row();
            boolean isPending = pendingChanges.containsKey(entry.fullPath());
            // A value the option does not accept (typo in the file, or typed here): the row turns red.
            String problem = problemOf(entry, editBoxValues.getOrDefault(entry.fullPath(), entry.currentValue()));
            // Simple display mode: an advanced option (shown because it was changed, or with "Show them") has a purple row,
            // like the red row of a wrong value; drawn mode: sprite list_row_advanced when it exists.
            boolean advanced = moduleState.simple() && entry.advanced();
            boolean edited = advanced && edited(entry);
            int background = problem != null ? 0x55FF3333 : focused(entry) ? 0x6633CCFF : isPending ? 0x33FFAA00
                    : advanced ? (edited ? 0x559944FF : 0x339944FF) : 0x22FFFFFF;
            row.block(GuiSkin.LIST_ROW, advanced && problem == null && !isPending ? "advanced" : null, background, 0, 1);

            // Key label and ℹ icon; hovering either shows the comment of the option
            // (and what is expected when the value is wrong).
            String keyLabel = (problem != null ? "⚠ " : "") + name;
            int labelColor = problem != null ? 0xFF6666 : isPending ? 0xFFDD44 : 0xCCCCCC;
            net.minecraft.client.gui.components.StringWidget label = new net.minecraft.client.gui.components.StringWidget(
                    this.font.width(keyLabel), 9, Component.literal(keyLabel).withStyle(s -> s.withColor(labelColor)), this.font);
            Tooltip tip = null;
            if (problem != null) {
                net.minecraft.network.chat.MutableComponent text = Component.translatable(
                        "rpessentials.gui.config.invalid_tooltip", problem).withStyle(net.minecraft.ChatFormatting.RED);
                if (!comment.isBlank()) {
                    text.append(Component.literal("\n\n" + comment).withStyle(net.minecraft.ChatFormatting.WHITE));
                }
                tip = Tooltip.create(text);
            } else if (!comment.isBlank()) {
                tip = Tooltip.create(Component.literal(comment));
            }
            label.setTooltip(tip);
            row.add(label, 18, 6);
            int infoX = 18 + this.font.width(keyLabel) + 5;
            // The star of an advanced option, right after its name (the purple row says the rest).
            if (advanced) {
                String star = edited ? "§d◆" : "§5◆";
                net.minecraft.client.gui.components.StringWidget note = new net.minecraft.client.gui.components.StringWidget(
                        this.font.width(star), 9, Component.literal(star), this.font);
                note.setTooltip(Tooltip.create(Component.translatable(edited
                        ? "rpessentials.gui.config.advanced_edited_tooltip" : "rpessentials.gui.config.advanced_tag_tooltip")));
                row.add(note, infoX, 6);
                infoX += this.font.width(star) + 6;
            }
            if (!comment.isBlank()) {
                net.minecraft.client.gui.components.StringWidget info = new net.minecraft.client.gui.components.StringWidget(
                        this.font.width("ℹ"), 9, Component.literal("ℹ").withStyle(net.minecraft.ChatFormatting.DARK_GRAY), this.font);
                info.setTooltip(tip);
                row.add(info, infoX, 6);
                infoX += this.font.width("ℹ") + 6;
            }
            if (entry.hasRange()) {
                String range = "§8[" + formatNum(entry.rangeMin()) + " – " + formatNum(entry.rangeMax()) + "]";
                row.text(range, infoX, 6);
                infoX += this.font.width(range) + 4;
            }

            // Value widget(s), built at row coordinates (0, 0) then placed in the row.
            List<net.minecraft.client.gui.components.AbstractWidget> widgets = new ArrayList<>();
            buildEntryWidget(entry, 0, rw, 0, widgets);
            int widgetsX = rw;
            for (net.minecraft.client.gui.components.AbstractWidget w : widgets) {
                row.add(w, w.getX(), w.getY());
                if (w.getX() > 18) widgetsX = Math.min(widgetsX, w.getX());
            }
            return row;
        }
    }

    // ── Modules page ──────────────────────────────────────────────────────────

    /** Entry of the modules file whose key is {@code key}, null when not received. */
    private ConfigFileEntriesPacket.EntryTransfer moduleEntry(String key) {
        if (currentEntries == null) return null;
        for (ConfigFileEntriesPacket.EntryTransfer e : currentEntries) if (!e.isSection() && e.key().equals(key)) return e;
        return null;
    }

    private String value(ConfigFileEntriesPacket.EntryTransfer e) {
        return editBoxValues.getOrDefault(e.fullPath(), e.currentValue());
    }

    /**
     * The Modules page: presets (red, confirmed by a second click), undo, the modules by group (name and description
     * translated), the display mode. Module switches are applied with the Apply button, like any option.
     */
    private void buildModulesRows(List<ButtonRowList.Row> rows, int rw) {
        String presetName = moduleState.preset().isEmpty() ? I18n.get("rpessentials.modules.preset.custom")
                : moduleState.preset().startsWith("custom:") ? I18n.get("rpessentials.modules.preset.own", moduleState.preset().substring(7))
                : I18n.get("rpessentials.modules.preset." + moduleState.preset());
        String display = I18n.get(moduleState.simple() ? "rpessentials.modules.display.simple" : "rpessentials.modules.display.advanced");
        rows.add(new ButtonRowList.Row().text(UiLayout.fit(this.font, "§7" + I18n.get("rpessentials.modules.label.preset", "§e" + presetName)
                + "   §7" + I18n.get("rpessentials.modules.label.display", "§e" + display), rw - 8), 4, 7));

        // Presets and undo: red, a second click applies (backup first, on the server).
        List<String> actions = new ArrayList<>();
        for (net.rp.rpessentials.module.Modules.Preset p : net.rp.rpessentials.module.Modules.Preset.values()) actions.add(p.key());
        for (String c : moduleState.customs()) actions.add("custom:" + c);
        if (moduleState.canUndo()) actions.add("undo");
        // Four buttons a row at most (the presets of the server come after those of the mod).
        for (int from = 0; from < actions.size(); from += 4) {
            List<String> row = actions.subList(from, Math.min(actions.size(), from + 4));
            int gap = 4, bw = (rw - 8 - gap * 3) / 4;
            ButtonRowList.Row presetRow = new ButtonRowList.Row();
            int x = 4;
            for (String action : row) {
                presetRow.add(actionButton(action, bw), x, 2);
                x += bw + gap;
            }
            rows.add(presetRow);
        }
        // The hint, cut to the width of the list: whole on hover.
        String hint = UiLayout.fit(this.font, "§8" + I18n.get("rpessentials.gui.config.modules_hint"), rw - 8);
        net.minecraft.client.gui.components.StringWidget hintWidget = new net.minecraft.client.gui.components.StringWidget(
                this.font.width(hint), 9, Component.literal(hint), this.font);
        hintWidget.setTooltip(Tooltip.create(Component.translatable("rpessentials.gui.config.modules_hint")));
        rows.add(new ButtonRowList.Row().add(hintWidget, 4, 7));

        java.util.Set<String> done = new java.util.HashSet<>();
        // Display mode, right under the presets: a switch Simple / Advanced.
        choiceRow(rows, done, rw, "configManagerView", "rpessentials.gui.config.display_section", "rpessentials.gui.config.display_mode",
                "rpessentials.gui.config.display_mode_tooltip", "display_mode",
                new String[]{"SIMPLE", "ADVANCED"}, new String[]{"rpessentials.modules.display.simple", "rpessentials.modules.display.advanced"});
        // Who may open the wiki: everyone or the staff.
        choiceRow(rows, done, rw, "wikiAccess", "rpessentials.gui.config.wiki_section", "rpessentials.gui.config.wiki_access",
                "rpessentials.gui.config.wiki_access_tooltip", "wiki_access",
                new String[]{"EVERYONE", "STAFF"}, new String[]{"rpessentials.gui.config.wiki_access.everyone", "rpessentials.gui.config.wiki_access.staff"});

        String q = searchQuery.trim().toLowerCase(java.util.Locale.ROOT);
        for (net.rp.rpessentials.module.RpModule.Group group : net.rp.rpessentials.module.RpModule.Group.values()) {
            List<ButtonRowList.Row> groupRows = new ArrayList<>();
            for (net.rp.rpessentials.module.RpModule m : net.rp.rpessentials.module.RpModule.values()) {
                if (m.group() != group) continue;
                ConfigFileEntriesPacket.EntryTransfer e = moduleEntry(m.id());
                if (e == null) continue;
                done.add(e.fullPath());
                String name = I18n.get("rpessentials.module." + m.id());
                String desc = I18n.get("rpessentials.module." + m.id() + ".desc");
                if (searching() && !matches(e) && !name.toLowerCase(java.util.Locale.ROOT).contains(q)
                        && !desc.toLowerCase(java.util.Locale.ROOT).contains(q)) continue;
                if (e.fullPath().equals(focusPath)) focusIndex = rows.size() + 1 + groupRows.size();
                groupRows.add(optionRow(e, rw, name, desc));
            }
            if (groupRows.isEmpty()) continue;
            rows.add(sectionRow(I18n.get("rpessentials.modules.group." + group.key())));
            rows.addAll(groupRows);
        }

        // Anything else of the file (another version of the mod): the usual rows.
        for (ConfigFileEntriesPacket.EntryTransfer e : currentEntries) {
            if (!e.isSection() && !done.contains(e.fullPath()) && (!searching() || matches(e))) {
                if (e.fullPath().equals(focusPath)) focusIndex = rows.size();
                rows.add(optionRow(e, rw, formatKeyName(e.key()), e.comment()));
            }
        }
    }

    /** A section with one option that has a few words, shown as a button that goes to the next word. */
    private void choiceRow(List<ButtonRowList.Row> rows, java.util.Set<String> done, int rw, String key, String sectionKey,
                           String labelKey, String tooltipKey, String skin, String[] values, String[] valueKeys) {
        ConfigFileEntriesPacket.EntryTransfer entry = moduleEntry(key);
        if (entry == null || searching()) return;
        done.add(entry.fullPath());
        rows.add(sectionRow(I18n.get(sectionKey)));
        int current = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equalsIgnoreCase(value(entry))) current = i;
        String next = values[(current + 1) % values.length];
        boolean pending = pendingChanges.containsKey(entry.fullPath());
        String label = I18n.get(labelKey);
        net.minecraft.client.gui.components.StringWidget l = new net.minecraft.client.gui.components.StringWidget(
                this.font.width(label), 9, Component.literal(label).withStyle(st -> st.withColor(pending ? 0xFFDD44 : 0xCCCCCC)), this.font);
        l.setTooltip(Tooltip.create(Component.translatable(tooltipKey)));
        int w = 80;
        if (entry.fullPath().equals(focusPath)) focusIndex = rows.size();
        rows.add(new ButtonRowList.Row().block(GuiSkin.LIST_ROW, focused(entry) ? 0x6633CCFF : pending ? 0x33FFAA00 : 0x22FFFFFF, 0, 1).add(l, 18, 6)
                .add(Button.builder(Component.literal(UiLayout.fit(this.font, I18n.get(valueKeys[current]), w - 6)),
                                b -> { markChange(entry.fullPath(), next, entry.currentValue()); rebuild(); })
                        .tooltip(Tooltip.create(Component.translatable(tooltipKey)))
                        .size(w, 16).build(SkinnedButton.named(skin)), rw - w - 2, 2));
    }

    /** A preset or the undo button: red, the first click asks, the second one sends it. */
    private Button actionButton(String action, int width) {
        boolean undo = action.equals("undo");
        boolean own = action.startsWith("custom:");
        boolean current = action.equals(moduleState.preset());
        boolean armed = action.equals(armedAction);
        String name = undo ? I18n.get("rpessentials.gui.config.undo_short")
                : own ? I18n.get("rpessentials.modules.preset.own", action.substring(7))
                : I18n.get("rpessentials.modules.preset." + action);
        String label = armed ? "§c§l" + I18n.get("rpessentials.gui.config.confirm_short")
                : current ? "§a✔ " + name : "§c" + name;
        net.minecraft.network.chat.MutableComponent tip = Component.empty();
        if (undo) {
            tip.append(Component.translatable("rpessentials.modules.undo.hover_count", moduleState.undo()));
        } else {
            net.rp.rpessentials.module.Modules.Preset preset = net.rp.rpessentials.module.Modules.Preset.byKey(action);
            tip.append(Component.translatable(own ? "rpessentials.modules.preset.own.desc" : "rpessentials.modules.preset." + action + ".desc"));
            if (own && !current) {
                tip.append("\n\n").append(Component.translatable("rpessentials.gui.config.preset_own_apply", name).withStyle(net.minecraft.ChatFormatting.YELLOW));
                tip.append("\n\n").append(Component.translatable("rpessentials.gui.config.preset_kept").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
            if (current) {
                tip.append("\n\n").append(Component.translatable("rpessentials.modules.already", name).withStyle(net.minecraft.ChatFormatting.GRAY));
            } else if (preset != null) {
                tip.append("\n\n").append(Component.translatable("rpessentials.modules.ask.preset", name).withStyle(net.minecraft.ChatFormatting.YELLOW));
                for (String line : presetChanges(preset)) tip.append("\n").append(Component.literal(line));
                tip.append("\n\n").append(Component.translatable("rpessentials.gui.config.preset_kept").withStyle(net.minecraft.ChatFormatting.GRAY));
            }
        }
        if (!pendingChanges.isEmpty()) {
            tip.append("\n\n").append(Component.translatable("rpessentials.gui.config.apply_first").withStyle(net.minecraft.ChatFormatting.RED));
        } else if (armed) {
            tip.append("\n\n").append(Component.translatable("rpessentials.gui.config.confirm_tooltip").withStyle(net.minecraft.ChatFormatting.RED));
        }
        Button b = Button.builder(Component.literal(UiLayout.fit(this.font, label, width - 6)), btn -> {
            if (!action.equals(armedAction)) { armedAction = action; rebuild(); return; }
            armedAction = null;
            PacketDistributor.sendToServer(new net.rp.rpessentials.network.ModuleActionPacket(action));
            rebuild();
        }).tooltip(Tooltip.create(tip)).size(width, 16).build(SkinnedButton.named(undo ? "modules_undo" : "preset"));
        b.active = !current && pendingChanges.isEmpty();
        return b;
    }

    /** What a preset would change, from the switches shown ("+ Dice" / "- Dice", then the display mode). */
    private List<String> presetChanges(net.rp.rpessentials.module.Modules.Preset preset) {
        List<String> out = new ArrayList<>();
        for (net.rp.rpessentials.module.RpModule m : net.rp.rpessentials.module.RpModule.values()) {
            ConfigFileEntriesPacket.EntryTransfer e = moduleEntry(m.id());
            if (e == null) continue;
            boolean on = "true".equalsIgnoreCase(e.currentValue());
            if (on != preset.wants(m)) out.add((preset.wants(m) ? "§a+ " : "§c- ") + I18n.get("rpessentials.module." + m.id()));
        }
        ConfigFileEntriesPacket.EntryTransfer mode = moduleEntry("configManagerView");
        if (mode != null && !mode.currentValue().equalsIgnoreCase(preset.display().name())) {
            out.add("§e" + I18n.get("rpessentials.modules.display.change",
                    I18n.get("rpessentials.modules.display." + mode.currentValue().toLowerCase(java.util.Locale.ROOT)),
                    I18n.get("rpessentials.modules.display." + preset.display().name().toLowerCase(java.util.Locale.ROOT))));
        }
        if (out.isEmpty()) out.add("§8-");
        return out;
    }

    /** Module switches turned off by the changes not applied yet. */
    private int modulesTurnedOff() {
        if (!MODULES_FILE.equals(selectedFileId) || currentEntries == null) return 0;
        int n = 0;
        for (net.rp.rpessentials.module.RpModule m : net.rp.rpessentials.module.RpModule.values()) {
            ConfigFileEntriesPacket.EntryTransfer e = moduleEntry(m.id());
            if (e != null && "false".equalsIgnoreCase(pendingChanges.get(e.fullPath()))) n++;
        }
        return n;
    }

    /**
     * Creates the appropriate widget for one entry row, positioned at (formX, y).
     * The key label and comment indicator are drawn in render() for performance.
     */
    private void buildEntryWidget(ConfigFileEntriesPacket.EntryTransfer entry,
                                  int formX, int formW, int y,
                                  List<net.minecraft.client.gui.components.AbstractWidget> out) {
        String currentEdit = editBoxValues.getOrDefault(entry.fullPath(), entry.currentValue());
        int widgetY = y + 2;

        switch (entry.type()) {
            case BOOLEAN -> {
                // Toggle button
                boolean boolVal = "true".equalsIgnoreCase(currentEdit);
                String label = boolVal
                        ? I18n.get("rpessentials.gui.config.bool_on")
                        : I18n.get("rpessentials.gui.config.bool_off");
                out.add(Button.builder(Component.literal(label), btn -> {
                    boolean cur = "true".equalsIgnoreCase(
                            editBoxValues.getOrDefault(entry.fullPath(), entry.currentValue()));
                    String newVal = cur ? "false" : "true";
                    markChange(entry.fullPath(), newVal, entry.currentValue());
                    rebuild();
                }).pos(formX + formW - BOOL_W - 2, widgetY).size(BOOL_W, 16).build(SkinnedButton.named("bool")));
            }

            case INT, LONG, DOUBLE -> {
                // Numeric EditBox
                int w = Math.min(NUMERIC_W, formW / 3);
                EditBox box = new SkinnedEditBox(this.font,
                        formX + formW - w - 2, widgetY, w, 16,
                        Component.literal(entry.key())).skin("number");
                box.setMaxLength(32);
                box.setValue(currentEdit);
                box.setTextColor(textColor(entry, currentEdit));
                box.setResponder(val -> {
                    markChange(entry.fullPath(), val, entry.currentValue());
                    box.setTextColor(textColor(entry, val));
                });
                out.add(box);
                editBoxValues.put(entry.fullPath(), currentEdit);
            }

            case STRING -> {
                // String EditBox — wider
                int w = Math.min(STRING_W, formW - labelWidth(entry.key()) - 12);
                w = Math.max(w, 80);
                EditBox box = new SkinnedEditBox(this.font,
                        formX + formW - w - 2, widgetY, w, 16,
                        Component.literal(entry.key())).skin("text");
                box.setMaxLength(512);
                box.setValue(currentEdit);
                box.setTextColor(textColor(entry, currentEdit));
                box.setResponder(val -> {
                    markChange(entry.fullPath(), val, entry.currentValue());
                    box.setTextColor(textColor(entry, val));
                });
                out.add(box);
                editBoxValues.put(entry.fullPath(), currentEdit);
            }

            case LIST_STRING, LIST_INT -> {
                int btnW = 40;
                int boxW = Math.max(formW - labelWidth(entry.key()) - btnW - 16, 80);
                int boxX = formX + formW - boxW - btnW - 4;

                EditBox box = new SkinnedEditBox(this.font, boxX, widgetY, boxW, 16, Component.literal(entry.key())).skin("list");
                box.setMaxLength(8192);
                box.setValue(currentEdit.replace("\n", " | "));
                box.setEditable(false);
                out.add(box);
                editBoxValues.put(entry.fullPath(), currentEdit);

                final String path = entry.fullPath();
                final String entryKey = entry.key();
                final String original = entry.currentValue();
                out.add(Button.builder(Component.literal(
                                        I18n.get("rpessentials.gui.config.edit_list")),
                                btn -> openListEditor(path, entryKey, currentEdit, original))
                        .pos(boxX + boxW + 2, widgetY).size(btnW, 16).build(SkinnedButton.named("edit_list")));
            }

            default -> {
                // UNKNOWN: render as string EditBox
                int w = Math.min(STRING_W, formW / 2);
                EditBox box = new SkinnedEditBox(this.font,
                        formX + formW - w - 2, widgetY, w, 16,
                        Component.literal(entry.key())).skin("value");
                box.setMaxLength(512);
                box.setValue(currentEdit);
                box.setTextColor(textColor(entry, currentEdit));
                box.setResponder(val -> {
                    markChange(entry.fullPath(), val, entry.currentValue());
                    box.setTextColor(textColor(entry, val));
                });
                out.add(box);
                editBoxValues.put(entry.fullPath(), currentEdit);
            }
        }

        // ── "Reset to default" button ────────────────────────────────────────
        if (!entry.defaultValue().isBlank()
                && !entry.isSection()
                && entry.type() != ConfigInspector.ValueType.UNKNOWN) {
            String def = entry.defaultValue();
            boolean differs = !editBoxValues.getOrDefault(entry.fullPath(), entry.currentValue()).equals(def);
            // Two clicks: the first one arms the button ("!"), the second one puts the default value back.
            boolean armed = entry.fullPath().equals(pendingResetPath);
            out.add(Button.builder(Component.literal(armed ? "§c!" : differs ? "§e↺" : "§8↺"),
                            btn -> {
                                if (!differs) return;
                                if (!entry.fullPath().equals(pendingResetPath)) {
                                    pendingResetPath = entry.fullPath();
                                    rebuild();
                                    return;
                                }
                                pendingResetPath = null;
                                markChange(entry.fullPath(), def, entry.currentValue());
                                editBoxValues.put(entry.fullPath(), def);
                                rebuild();
                            })
                    .pos(formX + 2, y + 2).size(14, 16)
                    .tooltip(Tooltip.create(Component.translatable(armed
                            ? "rpessentials.gui.config.reset_confirm" : "rpessentials.gui.config.reset_tooltip", def)))
                    .build(SkinnedButton.named("reset")));
        }
    }

    // ── Scroll buttons ─────────────────────────────────────────────────────



    // ── Footer (Apply / Discard buttons) ──────────────────────────────────

    private void buildFooter() {
        int y     = this.height - FOOTER_H - 4;
        int formX = FORM_X;
        int formW = this.width - formX - MARGIN * 2;
        int closeW = 52;
        // Apply | Discard | Refresh ............ Close
        // ... | Refresh ..... Wiki | Close
        int[] r = UiLayout.row(formX, formW - closeW - 20 - UiLayout.GAP * 3, UiLayout.GAP, 160, 60, 20);

        // Apply button
        applyButton = Button.builder(Component.literal(""), btn -> {
            if (pendingChanges.isEmpty()) return;
            // Turning the profession system on / off changes the whole mod: asks once more.
            if (professionTogglePending() != null && !confirmProfessionToggle) {
                confirmProfessionToggle = true;
                rebuild();
                return;
            }
            // Turning modules off makes them disappear for everyone at once: asks once more too.
            if (modulesTurnedOff() > 0 && !confirmModulesOff) {
                confirmModulesOff = true;
                rebuild();
                return;
            }
            confirmProfessionToggle = false;
            confirmModulesOff = false;
            applyChanges();
        }).pos(r[0], y).size(r[1], 20)
                .tooltip(confirmProfessionToggle && professionTogglePending() != null
                        ? Tooltip.create(Component.translatable("true".equals(professionTogglePending())
                                ? "rpessentials.gui.config.professions_enable_tooltip"
                                : "rpessentials.gui.config.professions_disable_tooltip"))
                        : confirmModulesOff && modulesTurnedOff() > 0
                        ? Tooltip.create(Component.translatable("rpessentials.gui.config.modules_off_tooltip"))
                        : null)
                .build(SkinnedButton.named("apply"));
        applyButton.active = !pendingChanges.isEmpty();
        addRenderableWidget(applyButton);

        // Discard
        // Discard asks once too: it drops every change typed.
        discardButton = Button.builder(Component.literal(confirmDiscard
                        ? "§c" + I18n.get("rpessentials.gui.config.btn_discard_confirm")
                        : I18n.get("rpessentials.gui.config.btn_discard")), btn -> {
            if (!confirmDiscard) {
                confirmDiscard = true;
                rebuild();
                return;
            }
            confirmDiscard = false;
            pendingChanges.clear();
            editBoxValues.clear();
            rebuild();
        }).pos(r[2], y).size(r[3], 20)
                .tooltip(confirmDiscard ? Tooltip.create(Component.translatable("rpessentials.gui.config.btn_discard_confirm_tooltip")) : null)
                .build(SkinnedButton.named("discard"));
        discardButton.active = !pendingChanges.isEmpty();
        addRenderableWidget(discardButton);

        addRenderableWidget(net.rp.rpessentials.client.skin.IconButton.refresh(r[4], y, r[5], 20, btn -> refreshFile()));

        // Close (asks again when changes are not applied)
        String closeLabel = SaveUi.closeLabel(confirmClose, "rpessentials.gui.config.btn_close");
        int cw = Math.max(closeW, this.font.width(closeLabel) + 10);

        // Wiki, on the page of the file shown (back here with Back or Escape).
        if (WikiScreen.allowed()) addRenderableWidget(Button.builder(Component.literal("?"),
                        btn -> Minecraft.getInstance().setScreen(new WikiScreen(this, wikiPage(selectedFileId))))
                .pos(formX + formW - cw - UiLayout.GAP - 20, y).size(20, 20)
                .tooltip(WikiScreen.tooltip())
                .build(SkinnedButton.named("wiki")));
        addRenderableWidget(Button.builder(Component.literal(closeLabel), btn -> onClose())
                .pos(formX + formW - cw, y).size(cw, 20)
                .tooltip(SaveUi.closeTooltip(confirmClose))
                .build(SkinnedButton.named("close")));
    }

    // =========================================================================
    // RENDER
    // =========================================================================

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float delta) {
        boolean hasChanges = !pendingChanges.isEmpty();
        if (applyButton != null) applyButton.active = hasChanges;
        if (discardButton != null) discardButton.active = hasChanges;

        if (pendingRebuild) {
            pendingRebuild = false;
        }
        // Dim background
        GuiSkin.background(g, this.width, this.height, 0x99000000);

        // ── File panel background ────────────────────────────────────────────
        int panelRight = FILE_PANEL_W + MARGIN * 2;
        GuiSkin.panel(g, "files", MARGIN - 2, PANEL_TOP, panelRight + 2, this.height - 6, 0xBB111111);
        GuiSkin.accent(g, MARGIN - 2, PANEL_TOP, panelRight + 2, PANEL_TOP + 2, modBarColor());
        g.drawString(this.font, UiLayout.fit(this.font, I18n.get("rpessentials.gui.config.files_header"), FILE_PANEL_W + 6),
                MARGIN + 6, PANEL_TOP + 9, 0xFFD700, net.rp.rpessentials.client.skin.GuiSkin.textShadow());
        for (ModHeader h : modHeaders) {
            g.drawString(this.font, this.font.plainSubstrByWidth(h.name(), FILE_PANEL_W),
                    MARGIN + 6, h.y() + 2, h.color(), net.rp.rpessentials.client.skin.GuiSkin.textShadow());
        }

        // ── Entries panel background ─────────────────────────────────────────
        int formX = FORM_X;
        GuiSkin.panel(g, "content", formX - 8, PANEL_TOP, this.width - MARGIN + 2, this.height - 6, 0xBB111111);
        GuiSkin.accent(g, formX - 8, PANEL_TOP, this.width - MARGIN + 2, PANEL_TOP + 2, accentColor());

        // Title + file name
        String title = selectedFileId != null
                ? I18n.get("rpessentials.gui.config.title_with_file", selectedFileId)
                : I18n.get("rpessentials.gui.config.title");
        int titleW = (searchBox != null ? searchBox.getX() : this.width - MARGIN) - formX - UiLayout.GAP;
        g.drawString(this.font, UiLayout.fit(this.font, title, titleW), formX, PANEL_TOP + 10, titleColor(), net.rp.rpessentials.client.skin.GuiSkin.textShadow());

        // Pending indicator
        if (!pendingChanges.isEmpty()) {
            g.drawString(this.font, I18n.get("rpessentials.gui.config.unsaved", pendingChanges.size()),
                    formX, PANEL_TOP + 20, 0xFFDD44, net.rp.rpessentials.client.skin.GuiSkin.textShadow());
        }

        // ── Entries ──────────────────────────────────────────────────────────

        if (loading) {
            if (loadFailed) {
                g.drawCenteredString(this.font, I18n.get("rpessentials.gui.config.load_failed"),
                        (formX + this.width) / 2, this.height / 2 - 10, 0xFF6666);
            } else {
                String dots = ".".repeat((int) (net.minecraft.Util.getMillis() / 400 % 4));
                g.drawCenteredString(this.font, I18n.get("rpessentials.gui.config.loading") + dots,
                        (formX + this.width) / 2, this.height / 2 - 10, 0x888888);
            }
        } else if (currentEntries != null && currentEntries.isEmpty()) {
            g.drawCenteredString(this.font, I18n.get("rpessentials.gui.config.empty_file"),
                    (formX + this.width) / 2, this.height / 2, 0x666666);
        } else if (currentEntries != null) {
            // Entries: list widget, drawn with the other widgets.
        } else {
            g.drawCenteredString(this.font, I18n.get("rpessentials.gui.config.select_file"),
                    (formX + this.width) / 2, this.height / 2, 0x666666);
        }

        // Footer separator
        GuiSkin.separator(g, "footer", formX - 1, this.height - FOOTER_H - 7, this.width - MARGIN - 7,
                this.height - FOOTER_H - 6, 0xFF444444);

        if (confirmProfessionToggle && professionTogglePending() == null) { confirmProfessionToggle = false; rebuild(); }
        if (confirmModulesOff && modulesTurnedOff() == 0) { confirmModulesOff = false; rebuild(); }
        if (applyButton != null) {
            // Bold when there is something to apply, like every save button.
            String applyLabel = confirmProfessionToggle && professionTogglePending() != null
                    ? "§c§l" + I18n.get("true".equals(professionTogglePending())
                            ? "rpessentials.gui.config.professions_enable_confirm"
                            : "rpessentials.gui.config.professions_disable_confirm")
                    : confirmModulesOff && modulesTurnedOff() > 0
                    ? "§c§l" + I18n.get("rpessentials.gui.config.modules_off_confirm", modulesTurnedOff())
                    : !pendingChanges.isEmpty()
                    ? "§l" + I18n.get("rpessentials.gui.config.btn_apply", pendingChanges.size())
                    : I18n.get("rpessentials.gui.config.btn_no_change");
            if (!applyButton.getMessage().getString().equals(applyLabel)) applyButton.setMessage(Component.literal(applyLabel));
        }
        if (confirmClose && pendingChanges.isEmpty()) { confirmClose = false; rebuild(); }
        if (confirmFile != null && pendingChanges.isEmpty()) { confirmFile = null; rebuild(); }
        if (confirmDiscard && pendingChanges.isEmpty()) { confirmDiscard = false; rebuild(); }

        // Render all widgets (EditBox, Button…)
        renderScreen(g, mouseX, mouseY, delta);

    }




    @Override
    //#if forge
    //? public void renderBackground(GuiGraphics g) {
    //#else
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
    //#endif
        // Intentionally empty — we draw our own background in render()
    }

    @Override
    public void onClose() {
        if (!pendingChanges.isEmpty() && !confirmClose) {
            confirmClose = true;
            rebuild();
            return;
        }
        super.onClose();
    }

    // =========================================================================
    // MOUSE WHEEL SCROLL
    // =========================================================================

    // =========================================================================
    // ACTIONS
    // =========================================================================

    // ── Search ──────────────────────────────────────────────────────────────
    private boolean searching() {
        return !searchQuery.isBlank();
    }

    private void buildSearchBox() {
        int searchW = Math.min(150, (this.width - FILE_PANEL_W - MARGIN * 5) / 2);
        int x = this.width - MARGIN - 8 - searchW;
        if (searchBox == null) {
            searchBox = new net.rp.rpessentials.client.skin.SkinnedEditBox(this.font, x, PANEL_TOP + 8, searchW, 14,
                    Component.translatable("rpessentials.gui.config.search_hint")).skin("search");
            searchBox.setHint(Component.literal(UiLayout.fit(this.font, "§7" + I18n.get("rpessentials.gui.config.search_hint"), searchW - 8)));
            searchBox.setTooltip(Tooltip.create(Component.translatable("rpessentials.gui.config.search_tooltip")));
            searchBox.setMaxLength(64);
            searchBox.setResponder(val -> {
                searchQuery = val;
                if (searching() && !prefetched) prefetchAllFiles();
                if (entriesList != null) entriesList.setScrollAmount(0);
                rebuildKeepingSearchFocus();
            });
        } else {
            searchBox.setX(x);
            searchBox.setWidth(searchW);
        }
        addRenderableWidget(searchBox);
    }

    /** Asks the server for every file once, so the file list can show how many options match. */
    private void prefetchAllFiles() {
        prefetched = true;
        for (ConfigGuiFilesPacket.FileEntry f : files) {
            if (!fileCache.containsKey(f.id()) && !f.id().equals(selectedFileId)) {
                PacketDistributor.sendToServer(new RequestConfigFilePacket(f.id()));
            }
        }
    }

    private void rebuildKeepingSearchFocus() {
        boolean focused = searchBox != null && searchBox.isFocused();
        rebuild();
        if (focused) setFocused(searchBox);
    }

    private boolean matches(ConfigFileEntriesPacket.EntryTransfer e) {
        String q = searchQuery.trim().toLowerCase(java.util.Locale.ROOT);
        return e.key().toLowerCase(java.util.Locale.ROOT).contains(q)
                || formatKeyName(e.key()).toLowerCase(java.util.Locale.ROOT).contains(q)
                || e.comment().toLowerCase(java.util.Locale.ROOT).contains(q)
                || e.currentValue().toLowerCase(java.util.Locale.ROOT).contains(q);
    }

    /** Matching options of a file, -1 while it has not been received yet. */
    private int matchCount(String fileId) {
        List<ConfigFileEntriesPacket.EntryTransfer> entries =
                fileId.equals(selectedFileId) && currentEntries != null ? currentEntries : fileCache.get(fileId);
        if (entries == null) return -1;
        int n = 0;
        for (var e : entries) if (!e.isSection() && matches(e)) n++;
        return n;
    }

    /** Simple display mode, and the advanced options not asked for. */
    private boolean simpleView() {
        return moduleState.simple() && !showAdvanced;
    }

    /** The value is not the default one (changed here or in the file). */
    private static boolean edited(ConfigFileEntriesPacket.EntryTransfer e) {
        return !e.currentValue().equals(e.defaultValue());
    }

    /**
     * Shown in the list: a search shows every match (advanced too); otherwise the Simple display mode hides the
     * advanced options that still have their default value.
     */
    private boolean shown(ConfigFileEntriesPacket.EntryTransfer e) {
        if (searching()) return matches(e);
        return !simpleView() || !e.advanced() || edited(e) || pendingChanges.containsKey(e.fullPath()) || e.fullPath().equals(focusPath);
    }

    /** Options hidden by the Simple display mode. */
    private int hiddenCount(List<ConfigFileEntriesPacket.EntryTransfer> all) {
        int n = 0;
        for (var e : all) if (!e.isSection() && !shown(e)) n++;
        return n;
    }

    /** Entries shown: all of them, or the shown options with their section titles. */
    private List<ConfigFileEntriesPacket.EntryTransfer> filtered(List<ConfigFileEntriesPacket.EntryTransfer> all) {
        if (!searching() && !simpleView()) return all;
        List<ConfigFileEntriesPacket.EntryTransfer> out = new ArrayList<>();
        ConfigFileEntriesPacket.EntryTransfer section = null;
        for (var e : all) {
            if (e.isSection()) { section = e; continue; }
            if (!shown(e)) continue;
            if (section != null) { out.add(section); section = null; }
            out.add(e);
        }
        return out;
    }

    private void requestFile(String fileId) {
        if (fileId.equals(selectedFileId) && currentEntries != null) return;
        selectedFileId  = fileId;
        currentEntries  = null;
        if (entriesList != null) entriesList.setScrollAmount(0);
        pendingChanges.clear();
        editBoxValues.clear();
        List<ConfigFileEntriesPacket.EntryTransfer> cached = fileCache.get(fileId);
        if (cached != null) {
            // Already received (search prefetch): shown at once.
            currentEntries = cached;
            loading = false;
            loadFailed = false;
            rebuild();
            return;
        }
        sendRequest(fileId);
        rebuild();
    }

    /** Asks the server for a file; tick() sends it again while no answer came. */
    private void sendRequest(String fileId) {
        loading = true;
        loadFailed = false;
        requestAttempts = 1;
        requestSentAt = net.minecraft.Util.getMillis();
        PacketDistributor.sendToServer(new RequestConfigFilePacket(fileId));
    }

    @Override
    public void tick() {
        super.tick();
        // The highlight of a wiki link ends after a few seconds (the option stays shown until the screen closes).
        if (focusPath != null && focusScrolled && !focusExpired && net.minecraft.Util.getMillis() >= focusUntil) {
            focusExpired = true;
            rebuild();
        }
        if (!loading || loadFailed || selectedFileId == null) return;
        long now = net.minecraft.Util.getMillis();
        if (now - requestSentAt < RETRY_DELAY_MS) return;
        if (requestAttempts >= MAX_ATTEMPTS) {
            loadFailed = true;
            rebuild();
            return;
        }
        requestAttempts++;
        requestSentAt = now;
        PacketDistributor.sendToServer(new RequestConfigFilePacket(selectedFileId));
    }

    private void markChange(String fullPath, String newValue, String originalValue) {
        if (newValue.equals(originalValue) && !pendingChanges.containsKey(fullPath)) return;
        if (newValue.equals(originalValue)) {
            pendingChanges.remove(fullPath);
        } else {
            pendingChanges.put(fullPath, newValue);
        }
        editBoxValues.put(fullPath, newValue);

        pendingRebuild = true;
    }

    /**
     * What the option expects when {@code value} is not accepted (wrong word, not a number, out of range,
     * not true / false), null when the value is fine.
     */
    private String problemOf(ConfigFileEntriesPacket.EntryTransfer e, String value) {
        if (value == null || e.isSection()) return null;
        String v = value.trim();
        switch (e.type()) {
            case BOOLEAN -> { return v.equalsIgnoreCase("true") || v.equalsIgnoreCase("false") ? null : "true / false"; }
            case INT, LONG, DOUBLE -> {
                String range = e.hasRange() ? formatNum(e.rangeMin()) + " – " + formatNum(e.rangeMax()) : null;
                double d;
                try {
                    d = e.type() == ConfigInspector.ValueType.DOUBLE ? Double.parseDouble(v) : Long.parseLong(v);
                } catch (NumberFormatException ex) {
                    return range != null ? range : I18n.get("rpessentials.gui.config.expected_number");
                }
                return e.hasRange() && (d < e.rangeMin() || d > e.rangeMax()) ? range : null;
            }
            case LIST_STRING, LIST_INT -> { return null; }
            // The rule of this file's option: another file (an add-on) may have an option at the same path.
            default -> { return net.rp.rpessentials.config.ConfigRules.problem(selectedFileId, e.fullPath(), value); }
        }
    }

    private int textColor(ConfigFileEntriesPacket.EntryTransfer e, String value) {
        return problemOf(e, value) != null ? 0xFF5555 : 0xE0E0E0;
    }

    /** New value ("true" / "false") of the profession system switch when it is changed, null otherwise. */
    private String professionTogglePending() {
        if (!"professions".equals(selectedFileId) || currentEntries == null) return null;
        for (ConfigFileEntriesPacket.EntryTransfer e : currentEntries) {
            if (e.key().equals(net.rp.rpessentials.config.ProfessionConfig.ENABLE_KEY)) {
                String v = pendingChanges.get(e.fullPath());
                return v == null ? null : v.trim().toLowerCase(java.util.Locale.ROOT);
            }
        }
        return null;
    }

    private void applyChanges() {
        if (selectedFileId == null || pendingChanges.isEmpty()) return;
        // Nothing is sent while a value is wrong: its row turns red and the chat says how many to fix.
        if (currentEntries != null) {
            int wrong = 0;
            net.minecraft.network.chat.MutableComponent which = Component.empty();
            for (ConfigFileEntriesPacket.EntryTransfer e : currentEntries) {
                String pending = pendingChanges.get(e.fullPath());
                String problem = pending == null ? null : problemOf(e, pending);
                if (problem == null) continue;
                wrong++;
                // Which option, what was typed and what it expects: the line may be far in the list.
                which.append("\n").append(Component.translatable("rpessentials.gui.config.invalid_value_line",
                        formatKeyName(e.key()), pending.length() > 40 ? pending.substring(0, 37) + "..." : pending, problem)
                        .withStyle(net.minecraft.ChatFormatting.GRAY));
            }
            if (wrong > 0) {
                if (Minecraft.getInstance().player != null) {
                    Minecraft.getInstance().player.displayClientMessage(
                            Component.translatable("rpessentials.gui.config.invalid_values", wrong)
                                    .withStyle(net.minecraft.ChatFormatting.RED).append(which), false);
                }
                rebuild();
                return;
            }
        }
        Map<String, String> batch = new HashMap<>();
        List<String> sent = new ArrayList<>();
        int size = 0;
        int tooLong = 0;
        for (Map.Entry<String, String> e : pendingChanges.entrySet()) {
            if (e.getValue().length() > 8000) { tooLong++; continue; }
            int entrySize = e.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8).length
                    + e.getValue().getBytes(java.nio.charset.StandardCharsets.UTF_8).length + 10;
            if (!batch.isEmpty() && size + entrySize > 20000) {
                PacketDistributor.sendToServer(new SaveConfigEntriesPacket(selectedFileId, batch));
                batch = new HashMap<>();
                size = 0;
            }
            batch.put(e.getKey(), e.getValue());
            sent.add(e.getKey());
            size += entrySize;
        }
        if (!batch.isEmpty()) PacketDistributor.sendToServer(new SaveConfigEntriesPacket(selectedFileId, batch));
        sent.forEach(pendingChanges::remove);
        if (tooLong > 0 && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.translatable("rpessentials.gui.config.too_long", tooLong), false);
        }
    }

    /**
     * Opens the ListEditorSubScreen for a LIST_STRING entry.
     * The sub-screen calls back via onListEdited().
     */
    private void openListEditor(String fullPath, String key, String current, String original) {
        Minecraft.getInstance().setScreen(new ListEditorSubScreen(this, fullPath, key, current, original));
    }

    /** Called by ListEditorSubScreen when the user saves the list. */
    public void onListEdited(String fullPath, String newCommaValue, String originalValue) {
        markChange(fullPath, newCommaValue, originalValue);
        editBoxValues.put(fullPath, newCommaValue);
        Minecraft.getInstance().setScreen(this);
        rebuild();
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    private void rebuild() { if (this.minecraft == null) return; /* not shown yet: init() will run when it opens */ clearWidgets(); init(); }

    /**
     * Computes which entry indices are visible given the available pixel height.
     * Returns {firstVisible, lastVisible}.
     */
    private int labelWidth(String key) {
        return this.font.width(formatKeyName(key)) + 20;
    }

    /**
     * Converts camelCase/snake_case config keys to human-readable labels.
     * e.g. "enableBlur" → "Enable Blur", "worldBorderDistance" → "World Border Distance"
     */
    private static String formatKeyName(String key) {
        if (key == null || key.isEmpty()) return key;
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = true;
        for (char c : key.toCharArray()) {
            if (c == '_' || c == '.') {
                sb.append(' ');
                nextUpper = true;
            } else if (Character.isUpperCase(c) && !nextUpper) {
                sb.append(' ').append(c);
            } else if (nextUpper) {
                sb.append(Character.toUpperCase(c));
                nextUpper = false;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Section names from the spec path (e.g. "Obfuscation Settings" → "Obfuscation Settings").
     * Preserves spaces that come from NeoForge's push("Section Name") calls.
     */
    private static String formatSectionName(String name) {
        if (name == null) return "";
        // The raw key from ModConfigSpec paths uses the exact string passed to push()
        return name;
    }

    /** Returns only the first line of a multi-line comment. */
    private static String firstLine(String comment) {
        if (comment == null || comment.isBlank()) return "";
        int nl = comment.indexOf('\n');
        return nl >= 0 ? comment.substring(0, nl) : comment;
    }

    /** Formats a double as int if it has no fractional part, otherwise 2 decimals. */
    private static String formatNum(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.format("%.2f", d);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private int accentColor() {
        ConfigGuiFilesPacket.FileEntry f = selectedEntry();
        if (f != null) {
            if (f.accent() != 0) return 0xFF000000 | f.accent();
            if (f.color() != 0) return 0xFF000000 | f.color();
        }
        return 0xFF8B6914;
    }

    private int titleColor() {
        ConfigGuiFilesPacket.FileEntry f = selectedEntry();
        return f != null && f.title() != 0 ? f.title() : 0xFFD700;
    }

    private int sectionColor() {
        ConfigGuiFilesPacket.FileEntry f = selectedEntry();
        return f != null && f.section() != 0 ? f.section() : 0xFFD700;
    }

    private int modBarColor() {
        ConfigGuiFilesPacket.FileEntry f = selectedEntry();
        return f != null && f.modColor() != 0 ? 0xFF000000 | f.modColor() : 0xFF8B6914;
    }

    // =========================================================================
    // LIST EDITOR SUB-SCREEN
    // =========================================================================
    /**
     * Sub-screen for editing LIST_STRING values as individual lines.
     * Each line = one list element. The user can add, remove, and reorder entries.
     */
    @OnlyIn(Dist.CLIENT)
    private static class ListEditorSubScreen extends net.rp.rpessentials.client.skin.CanvasScreen {

        private final ConfigManagerScreen parent;
        private final String              fullPath;
        private final String              originalComma;
        private final List<String>        items;
        private int pendingRemoveIdx = -1;
        private ButtonRowList list;

        /** Adds a widget built at screen x to a list row, relative to the row (originX = left of the row). */
        private static void rowAdd(ButtonRowList.Row row, int originX, net.minecraft.client.gui.components.AbstractWidget w) {
            row.add(w, w.getX() - originX, w.getY());
        }

        ListEditorSubScreen(ConfigManagerScreen parent, String fullPath, String key,
                            String rawValue, String originalValue) {
            super(Component.literal(I18n.get("rpessentials.gui.config.list.title",
                    ConfigManagerScreen.formatKeyName(key))));
            this.parent = parent;
            this.fullPath = fullPath;
            this.originalComma = originalValue;
            this.items = new ArrayList<>();
            for (String s : rawValue.split("\n")) {
                String t = s.trim();
                if (!t.isEmpty()) this.items.add(t);
            }
        }

        @Override
        protected void initContent() {
            int midX = this.width / 2;
            int startY = 40;
            int rowH = 22;
            // Minecraft list widget: one editable value per row, remove and move up / down buttons.
            if (list == null) list = new ButtonRowList(Minecraft.getInstance(), rowH);
            list.layout(midX - 166, startY, 338, this.height - 52 - startY);
            List<ButtonRowList.Row> listRows = new ArrayList<>();

            for (int i = 0; i < items.size(); i++) {
                final int idx = i;
                int rowY = 0;
                ButtonRowList.Row row = new ButtonRowList.Row();
                listRows.add(row);

                EditBox box = new SkinnedEditBox(this.font, midX - 160, rowY, 290, 18, Component.empty()).skin("list_value");
                box.setMaxLength(512);
                box.setValue(items.get(i));
                box.setResponder(val -> items.set(idx, val));
                rowAdd(row, midX - 160, box);

                boolean confirmRemove = pendingRemoveIdx == idx;
                rowAdd(row, midX - 160, Button.builder(Component.literal(confirmRemove ? "§c!" : "§c✗"),
                                btn -> {
                                    if (pendingRemoveIdx == idx) {
                                        pendingRemoveIdx = -1;
                                        items.remove(idx);
                                    } else {
                                        pendingRemoveIdx = idx;
                                    }
                                    rebuild();
                                })
                        .pos(midX + 134, rowY).size(16, 18).build(SkinnedButton.named("remove")));

                if (i > 0)
                    rowAdd(row, midX - 160, Button.builder(Component.literal("▲"),
                                    btn -> {
                                        pendingRemoveIdx = -1;
                                        Collections.swap(items, idx, idx - 1);
                                        rebuild();
                                    })
                            .pos(midX + 152, rowY).size(14, 8).build(SkinnedButton.named("move_up")));

                if (i < items.size() - 1)
                    rowAdd(row, midX - 160, Button.builder(Component.literal("▼"),
                                    btn -> {
                                        pendingRemoveIdx = -1;
                                        Collections.swap(items, idx, idx + 1);
                                        rebuild();
                                    })
                            .pos(midX + 152, rowY + 10).size(14, 8).build(SkinnedButton.named("move_down")));
            }

            list.setRows(listRows);
            addRenderableWidget(list);

            int btnY = this.height - 48;

            addRenderableWidget(Button.builder(Component.translatable("rpessentials.gui.config.list.btn_add"),
                            btn -> {
                                pendingRemoveIdx = -1;
                                items.add("");
                                rebuild();
                            })
                    .pos(midX - 170, btnY).size(110, 20).build(SkinnedButton.named("add")));

            addRenderableWidget(Button.builder(Component.translatable("rpessentials.gui.config.list.btn_save"), btn -> {
                items.removeIf(String::isBlank);
                parent.onListEdited(fullPath, String.join("\n", items), originalComma);
            }).pos(midX - 55, btnY).size(110, 20).build(SkinnedButton.named("save")));

            addRenderableWidget(Button.builder(Component.translatable("rpessentials.gui.config.list.btn_cancel"),
                            btn -> net.minecraft.client.Minecraft.getInstance().setScreen(parent))
                    .pos(midX + 59, btnY).size(70, 20).build(SkinnedButton.named("cancel")));
        }

        private void rebuild() { if (this.minecraft == null) return; /* not shown yet: init() will run when it opens */ clearWidgets(); init(); }

        @Override
        protected void renderContent(GuiGraphics g, int mx, int my, float delta) {
            renderScreen(g, mx, my, delta);
            g.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFD700);
            g.drawCenteredString(this.font,
                    I18n.get("rpessentials.gui.config.list.entries", items.size()),
                    this.width / 2, 26, 0x666666);
        }

        /** Vanilla background in the legacy look; on the canvas the window is already darkened. */
        @Override
        //#if forge
        //? public void renderBackground(GuiGraphics g) {
            //? if (!canvasActive()) super.renderBackground(g);
        //#else
        public void renderBackground(GuiGraphics g, int mx, int my, float partial) {
            if (!canvasActive()) super.renderBackground(g, mx, my, partial);
        //#endif
        }

        @Override
        public boolean isPauseScreen() { return false; }
    }

    /** Wiki page that explains a config file. */
    private static String wikiPage(String fileId) {
        if (fileId == null) return "config";
        return switch (fileId) {
            case "modules" -> "modules";
            case "chat" -> "chat";
            case "schedule" -> "schedule-staff";
            case "moderation" -> "moderation";
            case "professions" -> "professions-staff";
            case "rp" -> "rp-actions";
            default -> "config";
        };
    }

    private void refreshFile() {
        if (selectedFileId == null) return;
        currentEntries = null;
        fileCache.remove(selectedFileId);
        pendingChanges.clear();
        editBoxValues.clear();
        sendRequest(selectedFileId);
        rebuild();
    }
}