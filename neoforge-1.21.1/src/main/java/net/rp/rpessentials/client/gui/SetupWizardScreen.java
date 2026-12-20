package net.rp.rpessentials.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.client.skin.GuiSkin;
import net.rp.rpessentials.client.skin.SkinnedButton;
import net.rp.rpessentials.config.ModulesConfig.DisplayMode;
import net.rp.rpessentials.module.Modules;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.network.RequestOpenGuiPacket;
import net.rp.rpessentials.network.SetupActionPacket;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Setup wizard of the modules (see ModuleSetup): welcome, preset, display, summary, then a short tutorial of where
 * things are. Nothing changes before the red Apply button is clicked twice; the server makes a backup first.
 * "Later" asks again at the next login, "Cancel" stops asking (after a second click). Escape counts as "Later".
 */
@OnlyIn(Dist.CLIENT)
public class SetupWizardScreen extends net.rp.rpessentials.client.skin.CanvasScreen {

    private enum Step { WELCOME, PRESET, DISPLAY, MESSAGES, SUMMARY, TUTORIAL }

    /** TOP leaves room for the drawn / classic toggle above the panel, like the other screens. */
    private static final int MARGIN = 8, TOP = 18, FOOTER_H = 30;

    private final boolean existing;
    private final boolean fromConfig;
    /** Modules on the server when the wizard opened. */
    private final Map<String, Boolean> modulesOn = new HashMap<>();
    private final DisplayMode currentDisplay;
    /** Messages on the server when the wizard opened: MOD or CONFIG, language, language forced (MOD only). */
    private final boolean currentMod, currentForce;
    private final String currentLang;

    private Step step = Step.WELCOME;
    /** Chosen preset, null = keep the current modules. */
    private Modules.Preset preset;
    private DisplayMode display;
    private boolean msgMod, msgForce;
    private String msgLang;
    /** Red buttons clicked once: the next click does it. */
    private boolean armedApply = false, armedCancel = false;
    /** A button of the wizard already ended it: closing must not send "later". */
    private boolean ended = false;

    public SetupWizardScreen(boolean existing, String snapshot, boolean fromConfig, String messages) {
        super(Component.translatable("rpessentials.setup.title"));
        this.existing = existing;
        this.fromConfig = fromConfig;
        String[] parts = snapshot.split(";", 2);
        for (String entry : parts[0].split(",")) {
            String[] kv = entry.split("=", 2);
            if (kv.length == 2) modulesOn.put(kv[0], kv[1].equals("1"));
        }
        DisplayMode d = DisplayMode.ADVANCED;
        if (parts.length == 2) try { d = DisplayMode.valueOf(parts[1]); } catch (IllegalArgumentException ignored) {}
        this.currentDisplay = d;
        // A server that already ran the mod keeps its modules unless another choice is made.
        this.preset = existing ? null : Modules.Preset.FULL;
        this.display = existing ? currentDisplay : Modules.Preset.FULL.display();
        String[] m = messages.split(";", 3);
        this.currentMod = m.length > 0 && m[0].equals("MOD");
        this.currentLang = m.length > 1 && net.rp.rpessentials.lang.ServerLang.LANGUAGES.contains(m[1]) ? m[1] : "en_us";
        this.currentForce = m.length > 2 && Boolean.parseBoolean(m[2]);
        this.msgMod = currentMod;
        this.msgLang = currentLang;
        this.msgForce = currentForce;
    }

    /** "MOD;fr_fr;false" for the server. */
    private String messages() { return (msgMod ? "MOD" : "CONFIG") + ";" + msgLang + ";" + msgForce; }

    private boolean messagesChanged() {
        return msgMod != currentMod || (msgMod && (!msgLang.equals(currentLang) || msgForce != currentForce));
    }

    private static String languageName(String code) {
        var info = net.minecraft.client.Minecraft.getInstance().getLanguageManager().getLanguage(code);
        return info == null ? code : info.toComponent().getString();
    }

    private String messagesName(boolean mod, String lang, boolean force) {
        if (!mod) return I18n.get("rpessentials.setup.messages.config");
        return I18n.get("rpessentials.setup.messages.mod") + " · " + (force
                ? I18n.get("rpessentials.setup.messages.forced", languageName(lang))
                : I18n.get("rpessentials.setup.messages.client", languageName(lang)));
    }

    // ── What the choice changes ───────────────────────────────────────────────

    private boolean on(RpModule m) { return modulesOn.getOrDefault(m.id(), true); }

    /** "+ Dice" / "- Dice", then the display mode; empty when nothing changes. */
    private List<String> changes() {
        List<String> out = new ArrayList<>();
        if (preset != null) {
            for (RpModule m : RpModule.values()) {
                if (on(m) != preset.wants(m)) out.add((preset.wants(m) ? "§a+ " : "§c- ") + I18n.get("rpessentials.module." + m.id()));
            }
        }
        if (display != currentDisplay) {
            out.add("§e" + I18n.get("rpessentials.modules.display.change", displayName(currentDisplay), displayName(display)));
        }
        if (messagesChanged()) {
            out.add("§b" + I18n.get("rpessentials.setup.messages.change", messagesName(currentMod, currentLang, currentForce),
                    messagesName(msgMod, msgLang, msgForce)));
        }
        return out;
    }

    private static String displayName(DisplayMode d) {
        return I18n.get("rpessentials.modules.display." + d.name().toLowerCase(Locale.ROOT));
    }

    private String presetName(Modules.Preset p) {
        return p == null ? I18n.get("rpessentials.setup.keep") : I18n.get("rpessentials.modules.preset." + p.key());
    }

    // ── Widgets ───────────────────────────────────────────────────────────────

    private int left() { return MARGIN + 10; }

    private int right() { return this.width - MARGIN - 10; }

    private int bodyTop() { return TOP + 30; }

    @Override
    protected void initContent() {
        addRenderableWidget(GuiSkin.toggleButton(this.width, this::rebuildWidgets));
        int y = this.height - FOOTER_H - 2;
        int w = right() - left();

        switch (step) {
            case PRESET -> {
                int bw = 130, by = bodyTop() + 14;
                List<Modules.Preset> choices = new ArrayList<>();
                if (existing) choices.add(null);
                for (Modules.Preset p : Modules.Preset.values()) choices.add(p);
                if (!existing) choices.add(null);
                for (Modules.Preset p : choices) {
                    boolean selected = p == preset;
                    addRenderableWidget(Button.builder(Component.literal((selected ? "§e▶ " : "§7") + presetName(p)), b -> {
                        preset = p;
                        display = p == null ? currentDisplay : p.display();
                        armedApply = false;
                        rebuildWidgets();
                    }).pos(left(), by).size(bw, 18).build(SkinnedButton.row(selected, "setup_preset")));
                    by += 22;
                }
            }
            case DISPLAY -> {
                int bw = 130, by = bodyTop() + 14;
                for (DisplayMode d : DisplayMode.values()) {
                    boolean selected = d == display;
                    addRenderableWidget(Button.builder(Component.literal((selected ? "§e▶ " : "§7") + displayName(d)), b -> {
                        display = d;
                        armedApply = false;
                        rebuildWidgets();
                    }).pos(left(), by).size(bw, 18).build(SkinnedButton.row(selected, "setup_display")));
                    by += 22;
                }
            }
            case MESSAGES -> {
                int bw = 130, by = bodyTop() + 14;
                for (boolean mod : new boolean[]{false, true}) {
                    boolean selected = mod == msgMod;
                    addRenderableWidget(Button.builder(Component.literal(UiLayout.fit(this.font, (selected ? "§e▶ " : "§7")
                                    + I18n.get(mod ? "rpessentials.setup.messages.btn_mod" : "rpessentials.setup.messages.btn_config"), bw - 6)), b -> {
                        msgMod = mod;
                        armedApply = false;
                        rebuildWidgets();
                    }).pos(left(), by).size(bw, 18).build(SkinnedButton.row(selected, "setup_messages")));
                    by += 22;
                }
                if (msgMod) {
                    // MOD: the language (fallback, or for everyone when forced), then whether it is forced.
                    by += 12;
                    for (String code : net.rp.rpessentials.lang.ServerLang.LANGUAGES) {
                        boolean selected = code.equals(msgLang);
                        addRenderableWidget(Button.builder(Component.literal(UiLayout.fit(this.font, (selected ? "§e▶ " : "§7") + languageName(code), bw - 6)), b -> {
                            msgLang = code;
                            armedApply = false;
                            rebuildWidgets();
                        }).pos(left(), by).size(bw, 18).build(SkinnedButton.row(selected, "setup_language")));
                        by += 22;
                    }
                    by += 4;
                    addRenderableWidget(Button.builder(Component.literal(UiLayout.fit(this.font, I18n.get(msgForce
                                    ? "rpessentials.setup.messages.btn_forced" : "rpessentials.setup.messages.btn_client"), bw - 6)), b -> {
                        msgForce = !msgForce;
                        armedApply = false;
                        rebuildWidgets();
                    }).tooltip(Tooltip.create(Component.translatable("rpessentials.setup.messages.force_hover")))
                            .pos(left(), by).size(bw, 18).build(SkinnedButton.named("setup_force_language")));
                }
            }
            default -> { }
        }

        if (step == Step.TUTORIAL) {
            if (WikiScreen.allowed()) addRenderableWidget(Button.builder(Component.translatable("rpessentials.wiki.open"),
                            b -> net.minecraft.client.Minecraft.getInstance().setScreen(new WikiScreen(this, "start")))
                    .tooltip(WikiScreen.tooltip())
                    .pos(right() - 184, y).size(90, 20).build(SkinnedButton.named("setup_wiki")));
            addRenderableWidget(Button.builder(Component.translatable("rpessentials.setup.btn.close"), b -> onClose())
                    .pos(right() - 90, y).size(90, 20).build(SkinnedButton.named("setup_close")));
            return;
        }

        // Footer: Cancel | Later ........ Back | Next / Apply
        String cancel = armedCancel ? "§c§l" + I18n.get("rpessentials.setup.btn.dismiss_confirm") : "§c" + I18n.get("rpessentials.setup.btn.dismiss");
        addRenderableWidget(Button.builder(Component.literal(UiLayout.fit(this.font, cancel, 84)), b -> {
            if (!armedCancel) { armedCancel = true; rebuildWidgets(); return; }
            end(new SetupActionPacket("dismiss"));
        }).tooltip(Tooltip.create(Component.translatable(armedCancel ? "rpessentials.setup.btn.dismiss_confirm_hover" : "rpessentials.setup.btn.dismiss_hover")))
                .pos(left(), y).size(90, 20).build(SkinnedButton.named("setup_dismiss")));
        addRenderableWidget(Button.builder(Component.translatable("rpessentials.setup.btn.later"), b -> end(new SetupActionPacket("later")))
                .tooltip(Tooltip.create(Component.translatable("rpessentials.setup.btn.later_hover")))
                .pos(left() + 94, y).size(80, 20).build(SkinnedButton.named("setup_later")));

        int nx = right() - 110;
        if (step != Step.WELCOME) {
            addRenderableWidget(Button.builder(Component.translatable("rpessentials.setup.btn.back"), b -> go(Step.values()[step.ordinal() - 1]))
                    .pos(nx - 74, y).size(70, 20).build(SkinnedButton.named("setup_back")));
        }
        if (step != Step.SUMMARY) {
            addRenderableWidget(Button.builder(Component.literal("§l" + I18n.get("rpessentials.setup.btn.next")), b -> go(Step.values()[step.ordinal() + 1]))
                    .pos(nx, y).size(110, 20).build(SkinnedButton.named("setup_next")));
            return;
        }
        // Summary: nothing changes → Finish; otherwise the red Apply, clicked twice.
        boolean nothing = changes().isEmpty();
        String label = nothing ? "§a§l" + I18n.get("rpessentials.setup.btn.finish")
                : armedApply ? "§c§l" + I18n.get("rpessentials.gui.config.confirm_short") : "§c§l" + I18n.get("rpessentials.setup.btn.apply");
        addRenderableWidget(Button.builder(Component.literal(UiLayout.fit(this.font, label, 104)), b -> {
            if (!nothing && !armedApply) { armedApply = true; rebuildWidgets(); return; }
            PacketDistributor.sendToServer(new SetupActionPacket("finish", preset == null ? "" : preset.key(), display.name(), messages()));
            ended = true;
            armedApply = false;
            go(Step.TUTORIAL);
        }).tooltip(Tooltip.create(Component.translatable(nothing ? "rpessentials.setup.btn.finish_hover"
                        : armedApply ? "rpessentials.gui.config.confirm_tooltip" : "rpessentials.setup.btn.apply_hover")))
                .pos(nx, y).size(110, 20).build(SkinnedButton.named("setup_apply")));
    }

    private void go(Step next) {
        step = next;
        armedApply = false;
        armedCancel = false;
        rebuildWidgets();
    }

    /** Sends a button of the wizard and closes it. */
    private void end(SetupActionPacket action) {
        PacketDistributor.sendToServer(action);
        ended = true;
        onClose();
    }

    @Override
    public void onClose() {
        // Escape: same as "Later".
        if (!ended) {
            PacketDistributor.sendToServer(new SetupActionPacket("later"));
            ended = true;
        }
        super.onClose();
        if (fromConfig) PacketDistributor.sendToServer(new RequestOpenGuiPacket(RequestOpenGuiPacket.GuiType.CONFIG_MANAGER));
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    /** Draws wrapped text, returns the y under it. */
    private int text(GuiGraphics g, Component c, int x, int y, int width, int color) {
        for (FormattedCharSequence line : this.font.split(c, width)) {
            g.drawString(this.font, line, x, y, color, GuiSkin.textShadow());
            y += 10;
        }
        return y;
    }

    private int text(GuiGraphics g, String key, int x, int y, int width, int color, Object... args) {
        return text(g, Component.translatable(key, args), x, y, width, color);
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float delta) {
        GuiSkin.background(g, this.width, this.height, 0x99000000);
        GuiSkin.panel(g, "setup", MARGIN, TOP, this.width - MARGIN, this.height - MARGIN, 0xDD111111);
        GuiSkin.accent(g, MARGIN, TOP, this.width - MARGIN, TOP + 2, 0xFF8B6914);
        g.drawString(this.font, I18n.get("rpessentials.setup.title"), left(), TOP + 8, 0xFFD700, GuiSkin.textShadow());
        if (step != Step.TUTORIAL) {
            String n = I18n.get("rpessentials.setup.step", step.ordinal() + 1, Step.values().length - 1);
            g.drawString(this.font, n, right() - this.font.width(n), TOP + 8, 0x888888, GuiSkin.textShadow());
        }
        GuiSkin.separator(g, "header", left(), TOP + 21, right(), TOP + 22, 0xFF444444);
        GuiSkin.separator(g, "footer", left(), this.height - FOOTER_H - 8, right(), this.height - FOOTER_H - 7, 0xFF444444);

        int x = left(), y = bodyTop(), w = right() - left();
        int sideX = left() + 140, sideW = right() - sideX;
        switch (step) {
            case WELCOME -> {
                y = text(g, "rpessentials.setup.welcome.title", x, y, w, 0xFFFFFF) + 4;
                y = text(g, "rpessentials.setup.welcome.body", x, y, w, 0xCCCCCC) + 6;
                if (existing) text(g, "rpessentials.setup.welcome.existing", x, y, w, 0xFFAA33);
                else text(g, "rpessentials.setup.welcome.new", x, y, w, 0x88CC88);
            }
            case PRESET -> {
                text(g, "rpessentials.setup.preset.ask", x, y, w, 0xFFFFFF);
                int sy = bodyTop() + 14;
                sy = text(g, Component.literal(preset == null ? I18n.get("rpessentials.setup.keep.desc")
                        : I18n.get("rpessentials.modules.preset." + preset.key() + ".desc")), sideX, sy, sideW, 0xCCCCCC) + 6;
                List<String> changes = changes();
                if (changes.isEmpty()) {
                    text(g, "rpessentials.setup.no_change", sideX, sy, sideW, 0x88CC88);
                } else {
                    sy = text(g, "rpessentials.setup.changes", sideX, sy, sideW, 0xFFDD44);
                    sy = list(g, changes, sideX, sy, sideW);
                }
            }
            case DISPLAY -> {
                text(g, "rpessentials.setup.display.ask", x, y, w, 0xFFFFFF);
                int sy = bodyTop() + 14;
                sy = text(g, "rpessentials.setup.display." + display.name().toLowerCase(Locale.ROOT), sideX, sy, sideW, 0xCCCCCC) + 6;
                text(g, "rpessentials.setup.display.later", sideX, sy, sideW, 0x888888);
            }
            case MESSAGES -> {
                text(g, "rpessentials.setup.messages.ask", x, y, w, 0xFFFFFF);
                if (msgMod) g.drawString(this.font, I18n.get("rpessentials.setup.messages.language"), x, bodyTop() + 14 + 44 + 2, 0x888888, GuiSkin.textShadow());
                int sy = bodyTop() + 14;
                if (!msgMod) {
                    sy = text(g, "rpessentials.setup.messages.config_desc", sideX, sy, sideW, 0xCCCCCC) + 6;
                } else {
                    sy = text(g, "rpessentials.setup.messages.mod_desc", sideX, sy, sideW, 0xCCCCCC) + 4;
                    sy = text(g, msgForce ? "rpessentials.setup.messages.forced_desc" : "rpessentials.setup.messages.client_desc", sideX, sy, sideW, 0xCCCCCC,
                            languageName(msgLang)) + 6;
                }
                // Both modes: these texts are written in their files, in one language, whatever is chosen.
                text(g, "rpessentials.setup.messages.by_hand", sideX, sy, sideW, 0xFFAA33);
            }
            case SUMMARY -> {
                y = text(g, Component.translatable("rpessentials.setup.summary.preset", "§e" + presetName(preset)), x, y, w, 0xFFFFFF);
                y = text(g, Component.translatable("rpessentials.setup.summary.display", "§e" + displayName(display)), x, y, w, 0xFFFFFF);
                y = text(g, Component.translatable("rpessentials.setup.summary.messages", "§e" + messagesName(msgMod, msgLang, msgForce)), x, y, w, 0xFFFFFF) + 4;
                List<String> changes = changes();
                if (changes.isEmpty()) {
                    y = text(g, "rpessentials.setup.no_change", x, y, w, 0x88CC88) + 4;
                } else {
                    y = text(g, "rpessentials.setup.changes", x, y, w, 0xFFDD44);
                    y = list(g, changes, x, y, w) + 4;
                    y = text(g, "rpessentials.gui.config.preset_kept", x, y, w, 0x888888) + 2;
                    if (existing) text(g, "rpessentials.setup.summary.existing", x, y, w, 0xFFAA33);
                }
            }
            case TUTORIAL -> {
                y = text(g, "rpessentials.setup.tutorial.title", x, y, w, 0xFFFFFF) + 4;
                y = text(g, "rpessentials.setup.tutorial.config", x, y, w, 0xCCCCCC, key(net.rp.rpessentials.client.RpKeyBindings.OPEN_CONFIG_MANAGER_GUI)) + 2;
                y = text(g, "rpessentials.setup.tutorial.modules", x, y, w, 0xCCCCCC) + 2;
                y = text(g, "rpessentials.setup.tutorial.profile", x, y, w, 0xCCCCCC, key(net.rp.rpessentials.client.RpKeyBindings.OPEN_PLAYER_PROFILE_GUI)) + 2;
                if (preset == null ? on(RpModule.PROFESSIONS) : preset.wants(RpModule.PROFESSIONS))
                    y = text(g, "rpessentials.setup.tutorial.professions", x, y, w, 0xCCCCCC, key(net.rp.rpessentials.client.RpKeyBindings.OPEN_PROFESSION_GUI)) + 2;
                y = text(g, "rpessentials.setup.tutorial.commands", x, y, w, 0xCCCCCC) + 2;
                y = text(g, "rpessentials.setup.tutorial.wiki", x, y, w, 0xCCCCCC, key(net.rp.rpessentials.client.RpKeyBindings.OPEN_WIKI)) + 2;
                text(g, "rpessentials.setup.tutorial.again", x, y, w, 0x888888);
            }
        }
        renderScreen(g, mouseX, mouseY, delta);
    }

    /** Lines of changes, in two columns when they do not fit. */
    private int list(GuiGraphics g, List<String> lines, int x, int y, int width) {
        int bottom = this.height - FOOTER_H - 14;
        int rows = Math.max(1, (bottom - y) / 10);
        int cols = lines.size() > rows ? 2 : 1;
        int colW = width / cols;
        for (int i = 0; i < lines.size(); i++) {
            int col = i / rows, row = i % rows;
            if (col >= cols) break;
            g.drawString(this.font, UiLayout.fit(this.font, lines.get(i), colW - 6), x + col * colW, y + row * 10, 0xFFFFFF, GuiSkin.textShadow());
        }
        return y + Math.min(lines.size(), rows) * 10;
    }

    private static String key(net.minecraft.client.KeyMapping k) {
        // Unbound by default: said plainly (the last tutorial line tells where to choose it).
        return k == null || k.isUnbound() ? I18n.get("rpessentials.setup.tutorial.unbound") : k.getTranslatedKeyMessage().getString();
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
}
