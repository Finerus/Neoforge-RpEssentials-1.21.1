package net.rp.rpessentials.module;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.ModulesConfig.DisplayMode;
import net.rp.rpessentials.gameplay.AfkPlatformInitializer;
import net.rp.rpessentials.network.OpenSetupWizardPacket;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * First setup of the modules, once per server: an invite in the chat at login (after the welcome message) and the setup
 * wizard at the first opening of the Config Manager, for the staff who may change the modules (config.modules).
 * <ul>
 *   <li>"Later": asked again at the next login;</li>
 *   <li>"Cancel" (stop asking): never again, /rpessentials setup and the Modules page stay available;</li>
 *   <li>finished: a preset (or the current modules kept) and a display mode, with the same confirmation, backup,
 *       notice and log as /rpessentials setup.</li>
 * </ul>
 * A server that already ran the mod before the modules existed is told that nothing changes without a confirmation,
 * and the wizard offers to keep its current modules first.
 */
public final class ModuleSetup {

    public static final String NEW = "new", EXISTING = "existing", DONE = "done", DISMISSED = "dismissed";

    /** "Later" clicked: not asked again until the next login. */
    private static final Set<UUID> LATER = ConcurrentHashMap.newKeySet();
    /** The wizard already opened instead of the Config Manager since the last login. */
    private static final Set<UUID> SHOWN = ConcurrentHashMap.newKeySet();

    private ModuleSetup() {}

    private static AfkPlatformInitializer.ModState state(MinecraftServer server) { return AfkPlatformInitializer.state(server); }

    /** At server start, once per world: was the mod already used here before the modules existed? */
    public static void onServerStarted(MinecraftServer server, boolean usedBefore) {
        LATER.clear();
        SHOWN.clear();
        AfkPlatformInitializer.ModState s = state(server);
        if (s.setupState().isEmpty()) s.setSetupState(usedBefore ? EXISTING : NEW);
    }

    /** True while the first setup is neither done nor dismissed. */
    public static boolean pending(MinecraftServer server) {
        String s = state(server).setupState();
        return s.equals(NEW) || s.equals(EXISTING);
    }

    public static boolean existing(MinecraftServer server) { return state(server).setupState().equals(EXISTING); }

    private static boolean concerned(ServerPlayer p) { return RpPerms.has(p, RpPerm.CONFIG_MODULES); }

    // ── Invites ──────────────────────────────────────────────────────────────

    /** At login, after the welcome message: the invite, until the setup is done or dismissed. */
    public static void onLogin(ServerPlayer p) {
        LATER.remove(p.getUUID());
        SHOWN.remove(p.getUUID());
        MinecraftServer server = p.getServer();
        if (server == null || !pending(server) || !concerned(p)) return;
        p.sendSystemMessage(invite(existing(server)));
    }

    private static MutableComponent button(String key, ChatFormatting color, String command, String hover) {
        return Component.literal("[").append(Component.translatable(key)).append("]").withStyle(st -> st.withColor(color)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable(hover))));
    }

    static MutableComponent invite(boolean existing) {
        MutableComponent out = Component.literal("§6[RpEssentials] ").append(Component.translatable("rpessentials.setup.invite").withStyle(ChatFormatting.YELLOW));
        if (existing) out.append("\n").append(Component.translatable("rpessentials.setup.invite_existing").withStyle(ChatFormatting.GOLD));
        return out.append("\n")
                .append(button("rpessentials.setup.btn.open", ChatFormatting.GREEN, "/rpessentials setup wizard", "rpessentials.setup.btn.open_hover"))
                .append(" ")
                .append(button("rpessentials.setup.btn.later", ChatFormatting.GRAY, "/rpessentials setup later", "rpessentials.setup.btn.later_hover"))
                .append(" ")
                .append(button("rpessentials.setup.btn.dismiss", ChatFormatting.RED, "/rpessentials setup dismiss", "rpessentials.setup.btn.dismiss_hover"));
    }

    // ── Wizard ───────────────────────────────────────────────────────────────

    /** Opens the wizard on the client of {@code p}; {@code fromConfig} = the Config Manager opens when it closes. */
    public static void openWizard(ServerPlayer p, boolean fromConfig) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        SHOWN.add(p.getUUID());
        PacketDistributor.sendToPlayer(p, new OpenSetupWizardPacket(existing(server), Modules.snapshot(), fromConfig,
                net.rp.rpessentials.lang.ServerLang.settings()));
    }

    /**
     * Config Manager asked: the first time since the login, while the setup is waiting, the wizard opens instead.
     * True when it did.
     */
    public static boolean openInsteadOfConfig(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || !pending(server) || !concerned(p)) return false;
        if (LATER.contains(p.getUUID()) || SHOWN.contains(p.getUUID())) return false;
        openWizard(p, true);
        return true;
    }

    /** Messages of the wizard: "MOD;fr_fr;false" (source, language, forced). */
    private static void applyMessages(ServerPlayer p, String actor, String messages) {
        if (messages == null || messages.isEmpty()) return;
        String[] m = messages.split(";", 3);
        if (m.length < 3 || !net.rp.rpessentials.lang.ServerLang.LANGUAGES.contains(m[1])) return;
        if (net.rp.rpessentials.lang.ServerLang.applySettings(m[0].equals("MOD"), m[1], Boolean.parseBoolean(m[2]))) {
            RpEssentials.LOGGER.info("[Modules] {} set the messages to {}", actor, messages);
            p.sendSystemMessage(Component.translatable("rpessentials.setup.messages_set").withStyle(ChatFormatting.GREEN));
        }
    }

    /** "Later": asked again at the next login. */
    public static void later(ServerPlayer p) {
        LATER.add(p.getUUID());
    }

    /** "Cancel": the invites stop for good on this server. False when the setup was not waiting. */
    public static boolean dismiss(MinecraftServer server, String actor) {
        if (!pending(server)) return false;
        state(server).setSetupState(DISMISSED);
        RpEssentials.LOGGER.info("[Modules] {} dismissed the setup wizard", actor);
        return true;
    }

    /** Same, keeping the messages as they are. */
    public static void finish(ServerPlayer p, Modules.Preset preset, DisplayMode display) {
        finish(p, preset, display, "");
    }

    /**
     * End of the wizard: {@code preset} (null = keep the current modules), the display mode and the messages
     * ("MOD;fr_fr;false", "" = unchanged). A preset goes through {@link Modules#apply} (backup first); the setup counts
     * as done once it is applied.
     */
    public static void finish(ServerPlayer p, Modules.Preset preset, DisplayMode display, String messages) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        String actor = p.getGameProfile().getName();
        applyMessages(p, actor, messages);
        Runnable done = () -> {
            state(server).setSetupState(DONE);
            RpEssentials.LOGGER.info("[Modules] {} finished the setup wizard ({}, {})", actor, preset == null ? "modules kept" : preset.key(), display);
        };
        boolean changes = preset != null && (!Modules.changes(preset).isEmpty() || Modules.displayMode() != display);
        if (changes) {
            p.sendSystemMessage(Component.translatable("rpessentials.modules.backup_running").withStyle(ChatFormatting.GRAY));
            Modules.apply(server, actor, preset, display, p::sendSystemMessage, () -> {
                done.run();
                p.sendSystemMessage(Component.translatable("rpessentials.setup.finished").withStyle(ChatFormatting.GREEN));
            });
            return;
        }
        if (Modules.setDisplay(server, actor, display)) {
            p.sendSystemMessage(Component.translatable("rpessentials.modules.label.display",
                    Component.translatable("rpessentials.modules.display." + display.name().toLowerCase(java.util.Locale.ROOT))).withStyle(ChatFormatting.GREEN));
        }
        done.run();
        p.sendSystemMessage(Component.translatable("rpessentials.setup.finished").withStyle(ChatFormatting.GREEN));
    }
}
