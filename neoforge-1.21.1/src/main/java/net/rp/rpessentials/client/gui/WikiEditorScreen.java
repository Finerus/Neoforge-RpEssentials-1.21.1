package net.rp.rpessentials.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.client.WikiClientData;
import net.rp.rpessentials.client.skin.GuiSkin;
import net.rp.rpessentials.client.skin.SkinnedButton;
import net.rp.rpessentials.client.skin.SkinnedEditBox;
import net.rp.rpessentials.network.WikiEditPacket;
import net.rp.rpessentials.wiki.WikiIndex;
import net.rp.rpessentials.wiki.WikiText;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * Editor of a page of the wiki of the server (permission {@code wiki.edit}): the text of the file on the left, header
 * included, with buttons that write the format at the cursor; the page as players will see it on the right, made again
 * while typing. Saved in config/rpessentials/wiki/ (for every language or for one), shown to the players at once.
 */
@OnlyIn(Dist.CLIENT)
public class WikiEditorScreen extends WikiScreen {

    private static final String K = "rpessentials.wiki.editor.";
    private static final int SWATCH = 12, M = 8, MAX = 100_000;
    private static final String HEADER = """
            ---
            # section: &6Server
            # icon: minecraft:book
            # order: 10
            # perms: moderation.warn
            # modules: dice
            # hidden: true
            ---
            """;

    private final WikiScreen back;
    private final boolean isNew;
    private final List<String> fileLangs;
    /** Languages the file can be written for: "" (every language), the one of the game, those with a file. */
    private final List<String> langs = new ArrayList<>();
    private final String original, originalLang;
    /** Sent back with the save, to know whether the page changed since it was opened (see WikiEditPacket#save). */
    private final String asked;
    private final int base;
    /** The save was refused: the page changed meanwhile. The next save overwrites it. */
    private final boolean conflict;
    private String id, lang, value, idText = "";

    private MultiLineEditBox editor;
    private EditBox idBox;
    private Button saveButton;
    private int previewX, previewY, previewW, previewH;
    private boolean previewDirty, confirmCancel, confirmDelete;

    public WikiEditorScreen(WikiScreen back, String id, String lang, String content, List<String> fileLangs, boolean exists, boolean isNew,
                            String asked, int base, boolean conflict) {
        super(back == null ? null : back.parent, null);
        this.back = back;
        this.id = id;
        this.lang = lang == null ? "" : lang;
        this.value = content == null ? "" : content;
        this.original = this.value;
        this.originalLang = this.lang;
        this.fileLangs = fileLangs;
        this.isNew = isNew;
        this.asked = asked == null ? "" : asked;
        this.base = base;
        this.conflict = conflict;
        langs.add("");
        String game = Minecraft.getInstance().getLanguageManager().getSelected();
        if (!langs.contains(game)) langs.add(game);
        if (!langs.contains(this.lang)) langs.add(this.lang);
        for (String l : fileLangs) if (!langs.contains(l)) langs.add(l);
    }

    private boolean dirty() {
        return isNew || conflict || !value.equals(original) || !lang.equals(originalLang);
    }

    private String targetId() {
        return isNew ? WikiText.pageId(idText) : id;
    }

    // ── Widgets ───────────────────────────────────────────────────────────────

    @Override
    protected void initContent() {
        addRenderableWidget(GuiSkin.toggleButton(this.width, this::rebuildWidgets));
        int right = this.width - M;

        // Colors (same palette as the nicknames and the sheets), then the format.
        int x = M, y = 20;
        int colors = ColorPalette.count();
        for (int i = 1; i < colors; i++) { // the last one is "add a color"
            if (x + SWATCH > right) { x = M; y += SWATCH + 2; }
            final String code = ColorPalette.code(i);
            final boolean grad = ColorPalette.get(i).gradient();
            addRenderableWidget(Button.builder(ColorPalette.label(i, false, null),
                            b -> { if (grad) wrap(code, ColorPalette.GRAD_END); else insert(code); })
                    .pos(x, y).size(SWATCH, SWATCH)
                    .tooltip(Tooltip.create(ColorPalette.tooltip(i)))
                    .build(SkinnedButton.named("color")));
            x += SWATCH + 1;
        }
        x += 4;
        record Tool(String label, String key, int w, Runnable action) {}
        List<Tool> tools = List.of(
                new Tool("§7&r", "reset", 20, () -> insert("&r")),
                new Tool("§l B", "bold", 16, () -> wrap("**", "**")),
                new Tool("§o I", "italic", 16, () -> wrap("*", "*")),
                new Tool("§n U", "underline", 16, () -> wrap("__", "__")),
                new Tool("§m S", "strike", 16, () -> wrap("~~", "~~")),
                new Tool("§e`", "code", 14, () -> wrap("`", "`")),
                new Tool("§6H1", "h1", 20, () -> line("# ")),
                new Tool("§6H2", "h2", 20, () -> line("## ")),
                new Tool("§eH3", "h3", 20, () -> line("### ")),
                new Tool("§6•", "list", 14, () -> line("- ")),
                new Tool("§3▍", "tip", 14, () -> line("> ")),
                new Tool("§8—", "rule", 14, () -> insert("\n---\n")),
                new Tool("§bLink", "link", 26, () -> wrap("[", "](page:)")),
                new Tool("§b#", "anchor", 14, () -> wrap("[", "](#)")),
                new Tool("§aItem", "item", 26, this::insertItem),
                new Tool("§dImg", "image", 22, () -> wrap("![](", ".png)")),
                new Tool("§a%", "variable", 14, () -> wrap("%rpessentials:", "%")),
                new Tool("§7---", "header", 22, this::insertHeader));
        for (Tool t : tools) {
            if (x + t.w() > right) { x = M; y += SWATCH + 2; }
            addRenderableWidget(Button.builder(Component.literal(t.label()), b -> t.action().run())
                    .pos(x, y).size(t.w(), SWATCH)
                    .tooltip(Tooltip.create(Component.translatable(K + "tool." + t.key())))
                    .build(SkinnedButton.named("tool_" + t.key())));
            x += t.w() + 2;
        }
        int top = y + SWATCH + 6;

        // Id of a new page.
        if (isNew) {
            idBox = new SkinnedEditBox(this.font, M + 30, top, 140, 14, Component.translatable(K + "id")).skin("id");
            idBox.setMaxLength(64);
            idBox.setValue(idText);
            idBox.setHint(Component.literal("§8" + I18n.get(K + "id_hint")));
            idBox.setResponder(v -> idText = v);
            addRenderableWidget(idBox);
            top += 20;
        }

        // Text and preview: side by side, or one above the other on a small screen.
        int bottom = this.height - (conflict ? 56 : 32); // the counter under the text, then the conflict message
        int areaW = this.width - M * 2;
        boolean side = areaW >= 400;
        int editorW = side ? (areaW - 10) / 2 : areaW;
        int editorH = side ? bottom - top : (bottom - top) / 2 - 6;
        editor = new MultiLineEditBox(this.font, M, top, editorW, editorH,
                Component.translatable(K + "placeholder"), Component.literal(targetId()));
        editor.setCharacterLimit(MAX);
        editor.setValue(value);
        editor.setValueListener(v -> {
            value = v;
            previewDirty = true;
        });
        addRenderableWidget(editor);

        previewX = side ? M + editorW + 10 : M;
        previewY = side ? top : top + editorH + 12;
        previewW = side ? areaW - editorW - 10 : areaW;
        previewH = (side ? bottom - top : bottom - previewY);
        if (textList == null) textList = new ButtonRowList(Minecraft.getInstance(), LINE_H);
        textList.layout(previewX - 2, previewY + 12, previewW + 4, previewH - 12);
        refreshPreview();
        addRenderableWidget(textList);
        if (isNew && idText.isEmpty()) setInitialFocus(idBox);
        else setInitialFocus(editor);

        // Footer: Save, language, Delete, Cancel.
        int by = this.height - 26;
        String saveKey = conflict ? K + "overwrite" : K + "save";
        saveButton = Button.builder(Component.translatable(saveKey), b -> save())
                .pos(M, by).size(76, 20).build(SkinnedButton.named("save"));
        if (conflict) saveButton.setTooltip(Tooltip.create(Component.translatable(K + "overwrite.tooltip")));
        SaveUi.refresh(saveButton, I18n.get(saveKey), dirty());
        addRenderableWidget(saveButton);
        addRenderableWidget(Button.builder(Component.literal(langLabel()), b -> {
                    lang = langs.get((langs.indexOf(lang) + 1) % langs.size());
                    confirmDelete = false;
                    rebuildWidgets();
                })
                .pos(M + 80, by).size(130, 20)
                .tooltip(Tooltip.create(Component.translatable(K + "lang.tooltip", targetId())))
                .build(SkinnedButton.named("lang")));
        if (fileLangs.contains(lang)) {
            addRenderableWidget(Button.builder(Component.literal(confirmDelete ? "§c" + I18n.get(K + "delete_confirm") : I18n.get(K + "delete")), b -> delete())
                    .pos(M + 214, by).size(76, 20)
                    .tooltip(Tooltip.create(Component.translatable(K + "delete.tooltip")))
                    .build(SkinnedButton.named("delete")));
        }
        addRenderableWidget(Button.builder(Component.literal(confirmCancel
                                ? "§c" + I18n.get("rpessentials.gui.unsaved.discard") : I18n.get(K + "cancel")),
                        b -> onClose())
                .pos(this.width - M - 76, by).size(76, 20)
                .tooltip(SaveUi.closeTooltip(confirmCancel))
                .build(SkinnedButton.named("cancel")));
    }

    private String langLabel() {
        String name = lang.isEmpty() ? I18n.get(K + "lang.all") : lang;
        return I18n.get(K + "lang", name) + (fileLangs.contains(lang) ? " §a●" : "");
    }

    // ── Typing ────────────────────────────────────────────────────────────────

    /** Types {@code text} at the cursor, as if it was typed on the keyboard. */
    private void insert(String text) {
        setFocused(editor);
        editor.setFocused(true);
        for (char c : text.toCharArray()) editor.charTyped(c, 0);
    }

    /** Types {@code open + close} and puts the cursor between them. */
    private void wrap(String open, String close) {
        insert(open + close);
        for (int i = 0; i < close.length(); i++) editor.keyPressed(GLFW.GLFW_KEY_LEFT, 0, 0);
    }

    /** Types {@code prefix} at the start of the line of the cursor (headings, lists, tips). */
    private void line(String prefix) {
        setFocused(editor);
        editor.setFocused(true);
        editor.keyPressed(GLFW.GLFW_KEY_HOME, 0, 0);
        insert(prefix);
    }

    /** [item:...] of the item in the hand, or an empty one to fill. */
    private void insertItem() {
        ItemStack held = Minecraft.getInstance().player == null ? ItemStack.EMPTY : Minecraft.getInstance().player.getMainHandItem();
        if (held.isEmpty()) wrap("[item:minecraft:", "]");
        else insert("[item:" + BuiltInRegistries.ITEM.getKey(held.getItem()) + "]");
    }

    /** The header (every key, commented) at the top of the text, when it has none. */
    private void insertHeader() {
        if (value.startsWith("---")) return;
        editor.setValue(HEADER + value);
        value = editor.getValue();
        previewDirty = true;
    }

    // ── Preview ───────────────────────────────────────────────────────────────

    private void refreshPreview() {
        previewDirty = false;
        List<String> lines = WikiText.parse(value).lines();
        headingRows.clear();
        headings = WikiText.headings(lines);
        textList.setRows(pageRows(lines, textList.rowWidth() - 6));
    }

    @Override
    public void tick() {
        super.tick();
        if (previewDirty && textList != null) refreshPreview();
        SaveUi.refresh(saveButton, I18n.get(conflict ? K + "overwrite" : K + "save"), dirty() && !targetId().isEmpty());
    }

    /** Images or values arrived: the preview is made again. */
    @Override
    public void dataChanged() {
        previewDirty = true;
    }

    /** In the preview, only the links to a heading of the same page work (the text would be lost otherwise). */
    @Override
    void linkClicked(Style style) {
        ClickEvent e = style == null ? null : style.getClickEvent();
        if (e != null && e.getAction() == ClickEvent.Action.CHANGE_PAGE && e.getValue().startsWith("page:#")) {
            scrollTo(WikiText.anchor(e.getValue().substring(6)));
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void save() {
        String target = targetId();
        if (target.isEmpty()) return;
        for (WikiEditPacket p : WikiEditPacket.save(target, lang, value, asked, base)) PacketDistributor.sendToServer(p);
        back.showPage(target);
        Minecraft.getInstance().setScreen(back);
    }

    private void delete() {
        if (!confirmDelete) {
            confirmDelete = true;
            rebuildWidgets();
            return;
        }
        PacketDistributor.sendToServer(WikiEditPacket.delete(id, lang));
        back.showPage(id);
        Minecraft.getInstance().setScreen(back);
    }

    /** Cancel / Escape: asks again when the text was changed. */
    @Override
    public void onClose() {
        if (!isNew && dirty() && !confirmCancel || isNew && !value.equals(original) && !confirmCancel) {
            confirmCancel = true;
            rebuildWidgets();
            return;
        }
        Minecraft.getInstance().setScreen(back);
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float delta) {
        GuiSkin.background(g, this.width, this.height, 0xAA000000);
        GuiSkin.panel(g, "content", previewX - 4, previewY - 2, previewX + previewW + 4, previewY + previewH + 2, 0xBB111111);
        String shown = targetId().isEmpty() ? I18n.get(K + "new_page") : targetId();
        g.drawCenteredString(this.font, "§6✎ " + I18n.get(K + "title", shown), this.width / 2, 7, 0xFFD700);
        String title = WikiText.title(WikiText.parse(value).lines(), shown);
        String filled = net.rp.rpessentials.util.ColorHelper.translateAlternateColorCodes(WikiText.fill(title, WikiClientData::value));
        g.drawString(this.font, UiLayout.fit(this.font, "§8" + I18n.get(K + "preview") + " §6" + filled, previewW),
                previewX, previewY + 1, 0xFFFFFF, GuiSkin.textShadow());
        if (isNew && idBox != null) {
            g.drawString(this.font, "§7" + I18n.get(K + "id"), M, idBox.getY() + 3, 0xFFFFFF, GuiSkin.textShadow());
            String target = targetId();
            String hint = target.isEmpty() ? "" : "§8→ §7" + target
                    + (WikiIndex.byId(WikiClientData.pages(), target) != null ? " §6" + I18n.get(K + "exists") : "");
            g.drawString(this.font, UiLayout.fit(this.font, hint, this.width - (idBox.getX() + idBox.getWidth() + 6) - M),
                    idBox.getX() + idBox.getWidth() + 6, idBox.getY() + 3, 0xFFFFFF, GuiSkin.textShadow());
        }
        if (conflict) {
            g.drawString(this.font, UiLayout.fit(this.font, "§c⚠ " + I18n.get(K + "conflict"), this.width - 2 * M),
                    M, this.height - 39, 0xFFFFFF, GuiSkin.textShadow());
        }
        renderScreen(g, mouseX, mouseY, delta);
    }
}
