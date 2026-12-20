package net.rp.rpessentials.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.rp.rpessentials.permission.RpPerm;

/**
 * The modules of the mod (rpessentials-modules.toml): what exists on this server. A module turned off disappears
 * (commands, events, screens); its settings and data are kept and come back when it is turned on again.
 * The options of each module (for example enableSchedule) still say how it behaves while it is on.
 * See {@link net.rp.rpessentials.module.RpModule} and {@link net.rp.rpessentials.module.Modules}.
 */
public final class ModulesConfig {

    /** What the screens show: SIMPLE hides the advanced options, ADVANCED shows everything. */
    public enum DisplayMode { SIMPLE, ADVANCED }

    /** Who may open the wiki: everyone, or the staff only (rpessentials.staff). */
    public enum WikiAccess { EVERYONE, STAFF }

    public static final ModConfigSpec SPEC;

    // Identity
    public static final ModConfigSpec.BooleanValue NAME_BLUR, NICKNAMES, SELF_NICK, CHARACTER_SHEETS;
    // Professions
    public static final ModConfigSpec.BooleanValue PROFESSIONS;
    // Chat
    public static final ModConfigSpec.BooleanValue CHAT_FORMAT, PROXIMITY_CHAT, JOIN_LEAVE, COLORS;
    // Roleplay
    public static final ModConfigSpec.BooleanValue DICE, RP_ACTIONS, AFK, SPAWN;
    // Schedule
    public static final ModConfigSpec.BooleanValue SCHEDULE, DEATH_HOURS, HRP_HOURS, WELCOME;
    // World
    public static final ModConfigSpec.BooleanValue WORLD_BORDER, NAMED_ZONES, DEATH_RP;
    // Moderation
    public static final ModConfigSpec.BooleanValue WARNS, MUTES, REPORTS, NOTES, HISTORY, VANISH, SILENT_COMMANDS,
            PLATFORMS, ABSENCES, LAST_CONNECTION, AUTO_UNWHITELIST;
    // Server
    public static final ModConfigSpec.BooleanValue BACKUPS, DISCORD, WIKI;

    public static final ModConfigSpec.EnumValue<DisplayMode> DISPLAY_MODE;
    public static final ModConfigSpec.EnumValue<WikiAccess> WIKI_ACCESS;
    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> CUSTOM_PRESETS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("What exists on this server. false: the module disappears (commands, events, screens), its settings",
                "and data are kept. Changed at once, also with /rpessentials setup (presets, with a confirmation).",
                "The options of each module (in the other files) still say how it behaves while it is on.").push("Modules");

        b.push("Identity");
        NAME_BLUR = on(b, "nameBlur", "Names blurred in the tab list and above the heads, by distance (/rpessentials blurtab).");
        NICKNAMES = on(b, "nicknames", "Nicknames (/rpessentials nick, /whois). Off: everyone is shown with their Minecraft name.");
        SELF_NICK = on(b, "selfNick", "/rp selfnick: players choose their own nickname (also needs enableSelfNick).");
        CHARACTER_SHEETS = on(b, "characterSheets", "Character sheets in the Player Profile.");
        b.pop();

        b.push("Professions");
        PROFESSIONS = on(b, "professions", "Professions and licenses: restrictions, license items, /rpessentials license, /myprofession.");
        b.pop();

        b.push("Chat");
        CHAT_FORMAT = on(b, "chatFormat", "Chat format of the mod (names, prefixes, timestamps). Off: vanilla chat.");
        PROXIMITY_CHAT = on(b, "proximityChat", "Proximity chat and its spy (also needs enableProximityChat).");
        JOIN_LEAVE = on(b, "joinLeave", "Custom join and leave messages.");
        COLORS = on(b, "colors", "/colors, the list of the color codes.");
        b.pop();

        b.push("Roleplay");
        DICE = on(b, "dice", "Dice: /roll and the dice screen.");
        RP_ACTIONS = on(b, "rpActions", "/me, /rp action, /rp commerce, /rp annonce.");
        AFK = on(b, "afk", "/rp afk and the AFK zone.");
        SPAWN = on(b, "spawn", "/rp spawn (also needs enableSpawnCommand).");
        b.pop();

        b.push("Schedule");
        SCHEDULE = on(b, "schedule", "Opening hours: /schedule, refused players while closed (also needs enableSchedule).");
        DEATH_HOURS = on(b, "deathHours", "Death hours (also needs deathHoursEnabled).");
        HRP_HOURS = on(b, "hrpHours", "HRP hours (also needs enableHrpHours).");
        WELCOME = on(b, "welcome", "Welcome message at login (also needs enableWelcome).");
        b.pop();

        b.push("World");
        WORLD_BORDER = on(b, "worldBorder", "Distance limit of the world (also needs enableWorldBorder).");
        NAMED_ZONES = on(b, "namedZones", "Named zones and their actions (/rpessentials zone).");
        DEATH_RP = on(b, "deathRp", "Death RP: permanent death (/rpessentials deathrp).");
        b.pop();

        b.push("Moderation");
        WARNS = on(b, "warns", "Warnings (/rpessentials warn, /mywarn).");
        MUTES = on(b, "mutes", "Mutes (/rpessentials mute, unmute).");
        REPORTS = on(b, "reports", "Reports of players (/rp report, /rpessentials reports, Reports tab).");
        NOTES = on(b, "notes", "Staff notes (/rpessentials note, Notes tab).");
        HISTORY = on(b, "history", "Player history (/rpessentials history, History tab).");
        VANISH = on(b, "vanish", "Vanish (/vanish).");
        SILENT_COMMANDS = on(b, "silentCommands", "Silent staff commands (/rpessentials staff gamemode, tp, effect).");
        PLATFORMS = on(b, "platforms", "Teleportation platforms (/platform, /setplatform).");
        ABSENCES = on(b, "absences", "Staff absences (/rpessentials absence).");
        LAST_CONNECTION = on(b, "lastConnection", "Last connections (/rpessentials lastconnection).");
        AUTO_UNWHITELIST = on(b, "autoUnwhitelist", "Inactive players removed from the whitelist (also needs autoUnwhitelistEnabled).");
        b.pop();

        b.push("Server");
        BACKUPS = on(b, "backups", "Automatic backups of the data of the mod (also needs enableBackups).");
        DISCORD = on(b, "discord", "Staff events sent to Discord (/rpessentials discord).");
        WIKI = on(b, "wiki", "In-game wiki (/rp wiki and its key). Who may open it: wikiAccess.");
        b.pop();

        b.pop();

        b.push("Wiki");
        WIKI_ACCESS = b.comment("Who may open the wiki: EVERYONE, or STAFF (players with rpessentials.staff, roles admin and moderator",
                        "by default). The pages are always filtered by the permissions of the reader and the modules that are on.")
                .defineEnum("wikiAccess", WikiAccess.EVERYONE);
        b.pop();

        b.push("Display");
        DISPLAY_MODE = b.comment("What the screens of the mod show: SIMPLE hides the advanced options, ADVANCED shows everything.",
                        "An advanced option changed in a file is shown anyway, with a note.")
                .defineEnum("configManagerView", DisplayMode.ADVANCED);
        b.pop();

        b.push("Presets");
        CUSTOM_PRESETS = b.comment("Presets of this server, saved with /rpessentials setup preset save <name> (the modules on and off,",
                        "and the display mode, at that moment). Applied like the others: confirmation, backup, undo.",
                        "Format: name=nameBlur=1,nicknames=0,...;SIMPLE (a module not listed stays as it is).")
                //#if forge
                //? .defineListAllowEmpty("customPresets", java.util.List.of(), o -> o instanceof String s && s.contains("="));
                //#else
                .defineList("customPresets", java.util.List.of(), o -> o instanceof String s && s.contains("="));
                //#endif
        b.pop();

        SPEC = b.build();
        ConfigAccess.file(RpPerm.CONFIG_MODULES, SPEC);
    }

    private static ModConfigSpec.BooleanValue on(ModConfigSpec.Builder b, String key, String what) {
        return b.comment(what).define(key, true);
    }

    private ModulesConfig() {}
}
