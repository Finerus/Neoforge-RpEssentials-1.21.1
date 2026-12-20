package net.rp.rpessentials.module;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.Cfg;
import net.rp.rpessentials.config.ModulesConfig;
import net.rp.rpessentials.config.ModulesConfig.DisplayMode;
import net.rp.rpessentials.config.RpEssentialsConfig;
import net.rp.rpessentials.core.BackupManager;
import net.rp.rpessentials.gameplay.AfkPlatformInitializer;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Turning the modules on and off, alone or with a preset. A preset only changes the module switches and the display mode
 * (never the options of the modules or the data), is confirmed, makes a backup first and can be undone.
 */
public final class Modules {

    /** Sets of modules ready to use. Anything else is "custom". */
    public enum Preset {
        /** Everything, every option shown. */
        FULL(EnumSet.allOf(RpModule.class), DisplayMode.ADVANCED),
        /** Roleplay without professions, dice, Death RP and named zones; simple screens. */
        LIGHT(except(RpModule.PROFESSIONS, RpModule.DICE, RpModule.DEATH_RP, RpModule.NAMED_ZONES), DisplayMode.SIMPLE),
        /** Staff tools only: moderation, opening hours, backups, Discord; simple screens. */
        STAFF(staffTools(), DisplayMode.SIMPLE);

        private final Set<RpModule> on;
        private final DisplayMode display;

        Preset(Set<RpModule> on, DisplayMode display) {
            this.on = on;
            this.display = display;
        }

        public boolean wants(RpModule m) { return on.contains(m); }

        public DisplayMode display() { return display; }

        public String key() { return name().toLowerCase(java.util.Locale.ROOT); }

        public static Preset byKey(String key) {
            for (Preset p : values()) if (p.key().equalsIgnoreCase(key)) return p;
            return null;
        }
    }

    private static Set<RpModule> except(RpModule... off) {
        Set<RpModule> s = EnumSet.allOf(RpModule.class);
        for (RpModule m : off) s.remove(m);
        return s;
    }

    private static Set<RpModule> staffTools() {
        Set<RpModule> s = EnumSet.noneOf(RpModule.class);
        for (RpModule m : RpModule.values()) if (m.group() == RpModule.Group.MODERATION) s.add(m);
        s.addAll(List.of(RpModule.SCHEDULE, RpModule.WELCOME, RpModule.BACKUPS, RpModule.DISCORD, RpModule.WIKI));
        return s;
    }

    /** A module that a preset changes. */
    public record Change(RpModule module, boolean on) {}

    /** What a preset sets: the switch of some modules (the others stay as they are) and the display mode. */
    public record Target(Map<RpModule, Boolean> switches, DisplayMode display) {

        static Target of(Preset p, DisplayMode display) {
            Map<RpModule, Boolean> m = new java.util.EnumMap<>(RpModule.class);
            for (RpModule x : RpModule.values()) m.put(x, p.wants(x));
            return new Target(m, display);
        }

        /** "nameBlur=1,nicknames=0,...;ADVANCED" (unknown modules skipped; no display mode = the current one). */
        static Target parse(String snapshot) {
            String[] parts = snapshot.split(";", 2);
            Map<RpModule, Boolean> m = new java.util.EnumMap<>(RpModule.class);
            for (String entry : parts[0].split(",")) {
                String[] kv = entry.split("=", 2);
                RpModule x = kv.length == 2 ? RpModule.byId(kv[0].trim()) : null;
                if (x != null) m.put(x, kv[1].trim().equals("1"));
            }
            DisplayMode d = displayMode();
            if (parts.length == 2) {
                try { d = DisplayMode.valueOf(parts[1].trim()); } catch (IllegalArgumentException ignored) {}
            }
            return new Target(m, d);
        }

        public boolean wants(RpModule m) { return switches.getOrDefault(m, m.on()); }
    }

    /** A preset of the server (customPresets in rpessentials-modules.toml). */
    public record Custom(String name, String snapshot) {
        public Target target() { return Target.parse(snapshot); }
    }

    /** Name of a preset of the server: letters, digits, - and _ (not the name of a preset of the mod, nor save/delete). */
    public static boolean validName(String name) {
        return name.matches("[a-z0-9_-]{1,16}") && Preset.byKey(name) == null && !name.equals("save") && !name.equals("delete");
    }

    public static List<Custom> customPresets() {
        List<Custom> out = new ArrayList<>();
        for (String line : Cfg.get(ModulesConfig.CUSTOM_PRESETS, List.<String>of())) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            String name = line.substring(0, eq).trim().toLowerCase(java.util.Locale.ROOT);
            if (validName(name)) out.add(new Custom(name, line.substring(eq + 1).trim()));
        }
        return out;
    }

    public static Custom custom(String name) {
        for (Custom c : customPresets()) if (c.name().equalsIgnoreCase(name)) return c;
        return null;
    }

    /** Saves the current switches and display mode as a preset of the server (replaces one of the same name). */
    public static boolean saveCustom(String actor, String name) {
        String n = name.toLowerCase(java.util.Locale.ROOT);
        if (!validName(n)) return false;
        List<String> lines = new ArrayList<>();
        for (Custom c : customPresets()) if (!c.name().equals(n)) lines.add(c.name() + "=" + c.snapshot());
        lines.add(n + "=" + snapshot());
        ModulesConfig.CUSTOM_PRESETS.set(lines);
        ModulesConfig.SPEC.save();
        RpEssentials.LOGGER.info("[Modules] {} saved the preset {}: {}", actor, n, snapshot());
        return true;
    }

    /** Removes a preset of the server. False when there is none with this name. */
    public static boolean deleteCustom(String actor, String name) {
        List<String> lines = new ArrayList<>();
        boolean found = false;
        for (Custom c : customPresets()) {
            if (c.name().equalsIgnoreCase(name)) found = true;
            else lines.add(c.name() + "=" + c.snapshot());
        }
        if (!found) return false;
        ModulesConfig.CUSTOM_PRESETS.set(lines);
        ModulesConfig.SPEC.save();
        RpEssentials.LOGGER.info("[Modules] {} deleted the preset {}", actor, name);
        return true;
    }

    /** The preset of the server the switches match, null when none does. */
    public static Custom currentCustom() {
        for (Custom c : customPresets()) {
            Target t = c.target();
            if (changes(t).isEmpty() && displayMode() == t.display()) return c;
        }
        return null;
    }

    /** Name shown for a preset of the server. */
    public static Component customName(String name) {
        return Component.translatable("rpessentials.modules.preset.own", name);
    }

    /** Time to confirm an action, by typing it again (or clicking its button). */
    private static final long CONFIRM_MS = 30_000L;

    private record Pending(String action, long at) {}

    private static final Map<String, Pending> PENDING = new ConcurrentHashMap<>();

    private Modules() {}

    // ── State ────────────────────────────────────────────────────────────────

    public static DisplayMode displayMode() { return Cfg.get(ModulesConfig.DISPLAY_MODE, DisplayMode.ADVANCED); }

    /** The preset the switches match, null when they match none (custom). */
    public static Preset current() {
        for (Preset p : Preset.values()) if (changes(p).isEmpty() && displayMode() == p.display()) return p;
        return null;
    }

    /** What applying the preset would change, in the order of the modules. */
    public static List<Change> changes(Preset preset) { return changes(Target.of(preset, preset.display())); }

    public static List<Change> changes(Target target) {
        List<Change> out = new ArrayList<>();
        for (RpModule m : RpModule.values()) if (m.on() != target.wants(m)) out.add(new Change(m, target.wants(m)));
        return out;
    }

    /** Modules that are off, for the clients (screens, tabs, keys). */
    public static List<String> off() {
        List<String> out = new ArrayList<>();
        for (RpModule m : RpModule.values()) if (!m.on()) out.add(m.id());
        if (RpModule.CHARACTER_SHEETS.on() && !Cfg.get(net.rp.rpessentials.config.RpConfig.SHEET_ENABLED, true))
            out.add(RpModule.CHARACTER_SHEETS.id());
        // The wiki for the staff only: the client checks rpessentials.staff (updated at once when roles change).
        if (RpModule.WIKI.on() && wikiStaffOnly()) out.add(WIKI_STAFF);
        return out;
    }

    /** In the list of {@link #off()}: the wiki is for the staff only. */
    public static final String WIKI_STAFF = "wiki.staff";

    public static boolean wikiStaffOnly() {
        return Cfg.get(ModulesConfig.WIKI_ACCESS, ModulesConfig.WikiAccess.EVERYONE) == ModulesConfig.WikiAccess.STAFF;
    }

    /** May this source open the wiki (module on, and staff when wikiAccess = STAFF)? */
    public static boolean wikiAllowed(net.minecraft.commands.CommandSourceStack src) {
        return RpModule.WIKI.on() && (!wikiStaffOnly() || RpPerms.has(src, RpPerm.STAFF));
    }

    // ── Confirmation ─────────────────────────────────────────────────────────

    /** True when {@code who} asked for the same action less than 30 seconds ago; remembers it otherwise. */
    public static boolean confirmed(String who, String action) {
        Pending asked = PENDING.remove(who);
        long now = System.currentTimeMillis();
        if (asked != null && asked.action().equals(action) && now - asked.at() <= CONFIRM_MS) return true;
        PENDING.put(who, new Pending(action, now));
        return false;
    }

    // ── Changes ──────────────────────────────────────────────────────────────

    /**
     * Applies a preset: backup of the data and the config first (nothing is changed when it fails), then the switches and
     * the display mode. {@code done} gets the result on the server thread.
     */
    public static void apply(MinecraftServer server, String actor, Preset preset, Consumer<Component> done) {
        apply(server, actor, preset, preset.display(), done, null);
    }

    /**
     * Same, with another display mode than the one of the preset (setup wizard); {@code applied} runs on the server
     * thread once everything is changed (not when the backup fails).
     */
    public static void apply(MinecraftServer server, String actor, Preset preset, DisplayMode display,
                             Consumer<Component> done, Runnable applied) {
        apply(server, actor, preset.key(), Component.translatable("rpessentials.modules.preset." + preset.key()),
                Target.of(preset, display), done, applied);
    }

    /** Applies a preset of the server, like a preset of the mod. */
    public static void apply(MinecraftServer server, String actor, Custom custom, Consumer<Component> done) {
        apply(server, actor, custom.name(), customName(custom.name()), custom.target(), done, null);
    }

    private static void apply(MinecraftServer server, String actor, String key, Component name, Target target,
                              Consumer<Component> done, Runnable applied) {
        String before = snapshot();
        BackupManager.run(Cfg.get(RpEssentialsConfig.BACKUP_KEEP, 10), result -> server.execute(() -> {
            if (result.file() == null) {
                done.accept(Component.translatable("rpessentials.modules.backup_failed", result.error()).withStyle(ChatFormatting.RED));
                return;
            }
            pushUndo(server, before);
            List<Change> changes = changes(target);
            for (RpModule m : RpModule.values()) m.option().set(target.wants(m));
            ModulesConfig.DISPLAY_MODE.set(target.display());
            ModulesConfig.SPEC.save();
            refresh(server);
            RpEssentials.LOGGER.info("[Modules] {} applied the preset {} (backup {}): {}", actor, key, result.file().getName(), describe(changes));
            notifyStaff(server, actor, Component.translatable("rpessentials.modules.notify.preset", actor, name, offCount(changes)));
            done.accept(Component.translatable("rpessentials.modules.preset_applied", name, result.file().getName()).withStyle(ChatFormatting.GREEN));
            if (applied != null) applied.run();
        }));
    }

    /** Changes only the display mode. False when it was already so. */
    public static boolean setDisplay(MinecraftServer server, String actor, DisplayMode display) {
        if (displayMode() == display) return false;
        ModulesConfig.DISPLAY_MODE.set(display);
        ModulesConfig.SPEC.save();
        refresh(server);
        RpEssentials.LOGGER.info("[Modules] {} set the display mode to {}", actor, display);
        return true;
    }

    /** Turns one module on or off. False when it was already so. */
    public static boolean set(MinecraftServer server, String actor, RpModule module, boolean on) {
        if (module.on() == on) return false;
        module.option().set(on);
        ModulesConfig.SPEC.save();
        refresh(server);
        RpEssentials.LOGGER.info("[Modules] {} turned the module {} {}", actor, module.id(), on ? "on" : "off");
        notifyStaff(server, actor, Component.translatable(on ? "rpessentials.modules.notify.on" : "rpessentials.modules.notify.off",
                actor, Component.translatable("rpessentials.module." + module.id())));
        return true;
    }

    /** Presets that can be undone, one after the other. */
    public static final int UNDO_STEPS = 5;

    private static List<String> undoSteps(MinecraftServer server) {
        String saved = AfkPlatformInitializer.state(server).moduleUndo();
        List<String> out = new ArrayList<>();
        for (String s : saved.split("\\|")) if (!s.isBlank()) out.add(s);
        return out;
    }

    /** Before a preset: the state to come back to (the oldest is forgotten past {@link #UNDO_STEPS}). */
    private static void pushUndo(MinecraftServer server, String snapshot) {
        List<String> steps = undoSteps(server);
        steps.add(snapshot);
        while (steps.size() > UNDO_STEPS) steps.remove(0);
        AfkPlatformInitializer.state(server).setModuleUndo(String.join("|", steps));
    }

    /** How many presets can be undone. */
    public static int undoCount(MinecraftServer server) { return server == null ? 0 : undoSteps(server).size(); }

    /** Puts the switches back as they were before the last preset (again for the one before). False when there is nothing to undo. */
    public static boolean undo(MinecraftServer server, String actor) {
        AfkPlatformInitializer.ModState state = AfkPlatformInitializer.state(server);
        List<String> steps = undoSteps(server);
        if (steps.isEmpty()) return false;
        restore(steps.remove(steps.size() - 1));
        state.setModuleUndo(String.join("|", steps));
        ModulesConfig.SPEC.save();
        refresh(server);
        RpEssentials.LOGGER.info("[Modules] {} undid the last preset", actor);
        notifyStaff(server, actor, Component.translatable("rpessentials.modules.notify.undo", actor));
        return true;
    }

    public static boolean canUndo(MinecraftServer server) { return undoCount(server) > 0; }

    /** "nameBlur=1,nicknames=0,...;ADVANCED" */
    public static String snapshot() {
        StringBuilder sb = new StringBuilder();
        for (RpModule m : RpModule.values()) sb.append(sb.isEmpty() ? "" : ",").append(m.id()).append('=').append(m.on() ? 1 : 0);
        return sb.append(';').append(displayMode().name()).toString();
    }

    static void restore(String snapshot) {
        String[] parts = snapshot.split(";", 2);
        for (String entry : parts[0].split(",")) {
            String[] kv = entry.split("=", 2);
            RpModule m = kv.length == 2 ? RpModule.byId(kv[0]) : null;
            if (m != null) m.option().set(kv[1].equals("1"));
        }
        if (parts.length == 2) {
            try { ModulesConfig.DISPLAY_MODE.set(DisplayMode.valueOf(parts[1])); } catch (IllegalArgumentException ignored) {}
        }
    }

    /** After any change of the switches (command, preset, file edited): every player gets the new commands and screens. */
    public static void refresh(MinecraftServer server) {
        if (server == null) return;
        net.rp.rpessentials.gameplay.TabBlur.reload();
        net.rp.rpessentials.commands.CommandToggles.resend(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) net.rp.rpessentials.profession.ProfessionSyncHelper.syncToPlayer(p);
        net.rp.rpessentials.moderation.VanishManager.refreshAll(server);
        // Wiki turned on or off, or kept for the staff: what each player may read.
        net.rp.rpessentials.wiki.WikiServer.syncAll(server);
        // AFK module turned on: its platform, if it was never placed.
        AfkPlatformInitializer.tryPlace(server);
    }

    private static int offCount(List<Change> changes) {
        int n = 0;
        for (Change c : changes) if (!c.on()) n++;
        return n;
    }

    private static String describe(List<Change> changes) {
        if (changes.isEmpty()) return "no module changed";
        StringBuilder sb = new StringBuilder();
        for (Change c : changes) sb.append(sb.isEmpty() ? "" : ", ").append(c.module().id()).append(c.on() ? " on" : " off");
        return sb.toString();
    }

    private static void notifyStaff(MinecraftServer server, String actor, MutableComponent text) {
        Component line = Component.literal("[RpEssentials] ").withStyle(ChatFormatting.GOLD).append(text.withStyle(ChatFormatting.YELLOW));
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (!p.getGameProfile().getName().equals(actor) && RpPerms.has(p, RpPerm.NOTIFY)) p.sendSystemMessage(line);
        }
    }
}
