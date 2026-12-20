package net.rp.rpessentials.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.rp.rpessentials.config.ModulesConfig.DisplayMode;
import net.rp.rpessentials.module.ModuleSetup;
import net.rp.rpessentials.module.Modules;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import java.util.Arrays;
import java.util.List;

/**
 * /rpessentials setup: the modules of the mod, alone or with a preset. Everything that turns something off asks for a
 * confirmation (click, or the same command again within 30 seconds).
 */
public final class RpSetupCommands {

    private static final String ROOT = "/rpessentials setup";

    private RpSetupCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("setup")
                .requires(RpPerms.cmd(RpPerm.CONFIG_MODULES))
                .executes(RpSetupCommands::menu)
                .then(Commands.literal("preset")
                        .then(Commands.literal("save")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Modules.customPresets().stream().map(Modules.Custom::name), b))
                                        .executes(RpSetupCommands::savePreset)))
                        .then(Commands.literal("delete")
                                .then(Commands.argument("name", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Modules.customPresets().stream().map(Modules.Custom::name), b))
                                        .executes(RpSetupCommands::deletePreset)))
                        .then(Commands.argument("preset", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(
                                        Arrays.stream(Modules.Preset.values()).map(Modules.Preset::key),
                                        Modules.customPresets().stream().map(Modules.Custom::name)), b))
                                .executes(RpSetupCommands::preset)))
                .then(Commands.literal("module")
                        .then(Commands.argument("module", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(RpModule.values()).map(RpModule::id), b))
                                .then(Commands.literal("on").executes(c -> module(c, true)))
                                .then(Commands.literal("off").executes(c -> module(c, false)))))
                .then(Commands.literal("undo").executes(RpSetupCommands::undo))
                .then(Commands.literal("wizard").executes(RpSetupCommands::wizard))
                .then(Commands.literal("later").executes(RpSetupCommands::later))
                .then(Commands.literal("dismiss").executes(RpSetupCommands::dismiss));
    }

    private static String who(CommandSourceStack src) {
        ServerPlayer p = RpPerms.actor(src);
        return p != null ? p.getStringUUID() : "#" + src.getTextName();
    }

    private static String actor(CommandSourceStack src) {
        ServerPlayer p = RpPerms.actor(src);
        return p != null ? p.getGameProfile().getName() : src.getTextName();
    }

    private static Component t(String key, Object... args) { return Component.translatable("rpessentials.modules." + key, args); }

    private static Component moduleName(RpModule m) { return Component.translatable("rpessentials.module." + m.id()); }

    private static Component presetName(Modules.Preset p) {
        return p == null ? t("preset.custom") : Component.translatable("rpessentials.modules.preset." + p.key());
    }

    private static Component displayName(DisplayMode d) { return t("display." + d.name().toLowerCase(java.util.Locale.ROOT)); }

    private static MutableComponent button(Component label, ChatFormatting color, String command, Component hover) {
        return Component.literal("[").append(label).append("]").withStyle(s -> s.withColor(color)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hover)));
    }

    /** Red button that runs the same command again (the confirmation). */
    private static Component confirmLine(String command) {
        return Component.empty().append(button(t("confirm.button"), ChatFormatting.RED, command, t("confirm.hover")).withStyle(ChatFormatting.BOLD))
                .append(Component.literal(" ")).append(t("confirm.hint").copy().withStyle(ChatFormatting.GRAY));
    }

    // ── Menu ─────────────────────────────────────────────────────────────────

    private static int menu(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        // One line per group (its name in bold, then its modules), blocks between short lines: it must fit in the
        // open chat (about 20 lines), so the help is on the title.
        MutableComponent out = Component.literal(RpChatUi.LINE).append("\n")
                .append(Component.literal(" ").append(t("title")).withStyle(s -> s.withColor(ChatFormatting.GOLD).withBold(true)
                        .withHoverEvent(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT,
                                t("menu.hint").copy().withStyle(ChatFormatting.GRAY))))).append("\n")
                .append(Component.literal(" ").append(t("label.preset", currentName())).withStyle(ChatFormatting.GRAY))
                .append(Component.literal("  ·  ").withStyle(ChatFormatting.DARK_GRAY))
                .append(t("label.display", displayName(Modules.displayMode())).copy().withStyle(ChatFormatting.GRAY))
                .append("\n").append(RpChatUi.MINI_LINE);
        for (RpModule.Group g : RpModule.Group.values()) {
            out.append("\n").append(Component.literal(" ").append(Component.translatable("rpessentials.modules.group." + g.key()))
                    .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD))
                    .append(Component.literal(" ▸ ").withStyle(ChatFormatting.DARK_GRAY));
            for (RpModule m : RpModule.values()) {
                if (m.group() != g) continue;
                boolean on = m.on();
                Component hover = Component.empty().append(moduleName(m).copy().withStyle(ChatFormatting.WHITE)).append("\n")
                        .append(Component.translatable("rpessentials.module." + m.id() + ".desc").copy().withStyle(ChatFormatting.GRAY)).append("\n")
                        .append(t(on ? "click.off" : "click.on").copy().withStyle(on ? ChatFormatting.RED : ChatFormatting.GREEN));
                out.append(button(Component.literal(on ? "● " : "○ ").append(moduleName(m)), on ? ChatFormatting.GREEN : ChatFormatting.RED,
                        ROOT + " module " + m.id() + (on ? " off" : " on"), hover)).append("  ");
            }
        }
        out.append("\n").append(RpChatUi.MINI_LINE)
                .append("\n").append(Component.literal(" ").append(t("label.presets")).withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD)).append(" ");
        for (Modules.Preset p : Modules.Preset.values()) {
            out.append(button(presetName(p), ChatFormatting.AQUA, ROOT + " preset " + p.key(),
                    Component.translatable("rpessentials.modules.preset." + p.key() + ".desc"))).append("  ");
        }
        for (Modules.Custom c : Modules.customPresets()) {
            out.append(button(Modules.customName(c.name()), ChatFormatting.DARK_AQUA, ROOT + " preset " + c.name(),
                    t("preset.own.desc"))).append("  ");
        }
        if (Modules.canUndo(src.getServer())) out.append(button(t("undo.button"), ChatFormatting.GOLD, ROOT + " undo",
                t("undo.hover_count", Modules.undoCount(src.getServer())))).append("  ");
        out.append(button(Component.translatable("rpessentials.setup.btn.open"), ChatFormatting.GREEN, ROOT + " wizard",
                Component.translatable("rpessentials.setup.btn.open_hover")));
        out.append("\n").append(RpChatUi.LINE);
        src.sendSystemMessage(out);
        return 1;
    }

    // ── Setup wizard ─────────────────────────────────────────────────────────

    /** Opens the setup wizard (a player with the mod: the screen comes from the client). */
    private static int wizard(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer p = RpPerms.actor(ctx.getSource());
        if (p == null) {
            ctx.getSource().sendFailure(Component.translatable("rpessentials.setup.players_only"));
            return 0;
        }
        ModuleSetup.openWizard(p, false);
        return 1;
    }

    private static int later(CommandContext<CommandSourceStack> ctx) {
        ServerPlayer p = RpPerms.actor(ctx.getSource());
        if (p != null) ModuleSetup.later(p);
        ctx.getSource().sendSuccess(() -> Component.translatable("rpessentials.setup.later").withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    /** Stops the invites for good, after a confirmation. */
    private static int dismiss(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        if (!ModuleSetup.pending(src.getServer())) {
            src.sendSuccess(() -> Component.translatable("rpessentials.setup.not_pending").withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        String command = ROOT + " dismiss";
        if (!Modules.confirmed(who(src), command)) {
            src.sendSystemMessage(Component.empty().append(Component.translatable("rpessentials.setup.ask_dismiss").withStyle(ChatFormatting.GOLD))
                    .append("\n").append(confirmLine(command)));
            return 1;
        }
        ModuleSetup.dismiss(src.getServer(), actor(src));
        src.sendSuccess(() -> Component.translatable("rpessentials.setup.dismissed").withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    // ── Preset ───────────────────────────────────────────────────────────────

    /** The name of the preset the switches match (of the mod or of the server), "custom" otherwise. */
    private static Component currentName() {
        Modules.Preset p = Modules.current();
        if (p != null) return presetName(p);
        Modules.Custom c = Modules.currentCustom();
        return c != null ? Modules.customName(c.name()) : presetName(null);
    }

    private static int savePreset(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name").toLowerCase(java.util.Locale.ROOT);
        if (!Modules.validName(name)) {
            src.sendFailure(t("preset.bad_name"));
            return 0;
        }
        boolean replaced = Modules.custom(name) != null;
        Modules.saveCustom(actor(src), name);
        src.sendSuccess(() -> t(replaced ? "preset.replaced" : "preset.saved", Modules.customName(name)).copy().withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    private static int deletePreset(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name").toLowerCase(java.util.Locale.ROOT);
        if (!Modules.deleteCustom(actor(src), name)) {
            src.sendFailure(t("unknown_preset"));
            return 0;
        }
        src.sendSuccess(() -> t("preset.deleted", Modules.customName(name)).copy().withStyle(ChatFormatting.YELLOW), true);
        return 1;
    }

    private static int preset(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        String key = StringArgumentType.getString(ctx, "preset").toLowerCase(java.util.Locale.ROOT);
        Modules.Preset preset = Modules.Preset.byKey(key);
        Modules.Custom custom = preset == null ? Modules.custom(key) : null;
        if (preset == null && custom == null) {
            src.sendFailure(t("unknown_preset"));
            return 0;
        }
        Modules.Target target = preset != null ? null : custom.target();
        Component name = preset != null ? presetName(preset) : Modules.customName(custom.name());
        List<Modules.Change> changes = preset != null ? Modules.changes(preset) : Modules.changes(target);
        DisplayMode wanted = preset != null ? preset.display() : target.display();
        boolean display = Modules.displayMode() != wanted;
        if (changes.isEmpty() && !display) {
            src.sendSuccess(() -> t("already", name), false);
            return 0;
        }
        String command = ROOT + " preset " + key;
        if (!Modules.confirmed(who(src), command)) {
            MutableComponent ask = Component.empty().append(t("ask.preset", name).copy().withStyle(ChatFormatting.GOLD));
            for (Modules.Change c : changes) {
                ask.append("\n  ").append(Component.literal(c.on() ? "+ " : "- ").append(moduleName(c.module()))
                        .append(Component.literal(c.on() ? " : OFF → ON" : " : ON → OFF"))
                        .withStyle(c.on() ? ChatFormatting.GREEN : ChatFormatting.RED));
            }
            if (display) {
                ask.append("\n  ").append(t("display.change", displayName(Modules.displayMode()), displayName(wanted)).copy().withStyle(ChatFormatting.AQUA));
            }
            ask.append("\n").append(t("ask.kept").copy().withStyle(ChatFormatting.GRAY)).append("\n").append(confirmLine(command));
            src.sendSystemMessage(ask);
            return 1;
        }
        src.sendSuccess(() -> t("backup_running").copy().withStyle(ChatFormatting.GRAY), false);
        if (preset != null) Modules.apply(src.getServer(), actor(src), preset, src::sendSystemMessage);
        else Modules.apply(src.getServer(), actor(src), custom, src::sendSystemMessage);
        return 1;
    }

    // ── One module ───────────────────────────────────────────────────────────

    private static int module(CommandContext<CommandSourceStack> ctx, boolean on) {
        CommandSourceStack src = ctx.getSource();
        RpModule module = RpModule.byId(StringArgumentType.getString(ctx, "module"));
        if (module == null) {
            src.sendFailure(t("unknown_module"));
            return 0;
        }
        if (module.on() == on) {
            src.sendSuccess(() -> t(on ? "already_on" : "already_off", moduleName(module)), false);
            return 0;
        }
        String command = ROOT + " module " + module.id() + " off";
        if (!on && !Modules.confirmed(who(src), command)) {
            src.sendSystemMessage(Component.empty().append(t("ask.off", moduleName(module)).copy().withStyle(ChatFormatting.GOLD))
                    .append("\n").append(Component.translatable("rpessentials.module." + module.id() + ".desc").copy().withStyle(ChatFormatting.GRAY))
                    .append("\n").append(t("ask.kept_one").copy().withStyle(ChatFormatting.GRAY)).append("\n").append(confirmLine(command)));
            return 1;
        }
        Modules.set(src.getServer(), actor(src), module, on);
        src.sendSuccess(() -> t(on ? "module_on" : "module_off", moduleName(module)).copy()
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.YELLOW), true);
        return 1;
    }

    // ── Undo ─────────────────────────────────────────────────────────────────

    private static int undo(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack src = ctx.getSource();
        if (!Modules.canUndo(src.getServer())) {
            src.sendFailure(t("nothing_to_undo"));
            return 0;
        }
        String command = ROOT + " undo";
        if (!Modules.confirmed(who(src), command)) {
            src.sendSystemMessage(Component.empty().append(t("ask.undo").copy().withStyle(ChatFormatting.GOLD)).append("\n").append(confirmLine(command)));
            return 1;
        }
        Modules.undo(src.getServer(), actor(src));
        src.sendSuccess(() -> t("undone").copy().withStyle(ChatFormatting.GREEN), true);
        return 1;
    }
}
