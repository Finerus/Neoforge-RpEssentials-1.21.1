package net.rp.rpessentials.module;

import java.util.HashMap;
import java.util.Map;

/**
 * The module each option of the config files belongs to, by its section (first part of its path) or by its key when a
 * section holds the options of several modules. The Config Manager hides the options of a module that is off; they
 * are kept, and come back with the module.
 */
public final class ModuleOptions {

    private static final Map<String, RpModule> SECTIONS = new HashMap<>();
    private static final Map<String, RpModule> KEYS = new HashMap<>();

    private ModuleOptions() {}

    private static void sections(String file, RpModule module, String... names) {
        for (String n : names) SECTIONS.put(file + ":" + n, module);
    }

    private static void keys(String file, RpModule module, String... names) {
        for (String n : names) KEYS.put(file + ":" + n, module);
    }

    static {
        sections("core", RpModule.NAME_BLUR, "Obfuscation Settings");
        sections("core", RpModule.WORLD_BORDER, "World Border");
        keys("core", RpModule.NAMED_ZONES, "enableNamedZones", "namedZones", "zoneActions", "zoneMessageMode");
        sections("core", RpModule.DEATH_RP, "DeathRP");
        sections("core", RpModule.BACKUPS, "Backups");
        sections("core", RpModule.DISCORD, "Discord Webhook");

        keys("chat", RpModule.CHAT_FORMAT, "enableChatFormat", "playerNameFormat", "chatMessageFormat", "chatMessageColor",
                "enableTimestamp", "timestampFormat", "markdownEnabled", "globalChatFormat");
        keys("chat", RpModule.PROXIMITY_CHAT, "enableProximityChat", "enableProximitySpy", "proximityChatDistance",
                "proximityChatBypassPrefix", "proximityChatFormat");
        keys("chat", RpModule.COLORS, "enableColorsCommand");
        sections("chat", RpModule.JOIN_LEAVE, "Join and Leave Messages");

        sections("schedule", RpModule.SCHEDULE, "Schedule System", "Days", "Schedule Messages", "Forced State", "Exceptions");
        sections("schedule", RpModule.WELCOME, "Welcome Message");
        sections("schedule", RpModule.DEATH_HOURS, "Death Hours");
        sections("schedule", RpModule.HRP_HOURS, "HRP Hours");

        sections("moderation", RpModule.SILENT_COMMANDS, "Silent Commands");
        sections("moderation", RpModule.PLATFORMS, "Teleportation Platforms");
        sections("moderation", RpModule.LAST_CONNECTION, "Last Connection");
        sections("moderation", RpModule.WARNS, "Warn System");
        sections("moderation", RpModule.NOTES, "Staff Notes");
        sections("moderation", RpModule.DEATH_RP, "Death RP History");
        sections("moderation", RpModule.MUTES, "Mute System");
        sections("moderation", RpModule.AUTO_UNWHITELIST, "Auto Unwhitelist");
        sections("moderation", RpModule.VANISH, "Vanish");
        sections("moderation", RpModule.HISTORY, "Player History");
        sections("moderation", RpModule.REPORTS, "Reports");

        sections("professions", RpModule.PROFESSIONS, "Profession System", "Global Restrictions", "Profession Overrides",
                "Messages", "Licenses");

        sections("rp", RpModule.AFK, "AFK");
        sections("rp", RpModule.SPAWN, "Spawn");
        sections("rp", RpModule.RP_ACTIONS, "Action", "RP Cooldowns", "Annonce");
        sections("rp", RpModule.DICE, "Dice System", "Dice Rolls");
        sections("rp", RpModule.SELF_NICK, "Self Nick");
        sections("rp", RpModule.CHARACTER_SHEETS, "Character Sheet");

        sections("messages", RpModule.WARNS, "Warn System", "Staff Warns");
        sections("messages", RpModule.LAST_CONNECTION, "Last Connection", "Staff Last Connection");
        sections("messages", RpModule.DEATH_RP, "Death RP", "Staff DeathRP", "Death RP History");
        sections("messages", RpModule.NICKNAMES, "Whois", "Staff Nicknames");
        sections("messages", RpModule.PROFESSIONS, "Profession Restrictions", "Licenses", "Staff Licenses");
        sections("messages", RpModule.SCHEDULE, "Schedule Display", "Schedule Commands", "Staff Schedule", "Schedule System",
                "Schedule Exceptions", "Schedule Forced");
        sections("messages", RpModule.RP_ACTIONS, "RP Commands", "Staff RP Commands", "RP Cooldowns");
        sections("messages", RpModule.PROXIMITY_CHAT, "Proximity Chat");
        sections("messages", RpModule.MUTES, "Mute System", "Staff Mutes");
        sections("messages", RpModule.NOTES, "Staff Notes", "Staff Notes Commands");
        sections("messages", RpModule.DICE, "Dice", "Dice Extra");
        sections("messages", RpModule.NAMED_ZONES, "Staff Zones");
        sections("messages", RpModule.VANISH, "Staff Vanish", "Vanish System Messages");
        sections("messages", RpModule.NAME_BLUR, "Staff BlurTab");
        sections("messages", RpModule.ABSENCES, "Staff Absences");
        sections("messages", RpModule.HISTORY, "Player History");
        sections("messages", RpModule.REPORTS, "Reports");
        sections("messages", RpModule.DISCORD, "Discord");
        sections("messages", RpModule.CHARACTER_SHEETS, "Character Sheet");
    }

    /** The module of an option ({@code path}: "Section.key"), null when it belongs to none. */
    public static RpModule of(String fileId, String path) {
        int dot = path.indexOf('.');
        String key = path.substring(path.lastIndexOf('.') + 1);
        RpModule byKey = KEYS.get(fileId + ":" + key);
        if (byKey != null) return byKey;
        return dot < 0 ? null : SECTIONS.get(fileId + ":" + path.substring(0, dot));
    }

    /** Every "file:section" and "file:key" listed (tests: each one must exist). */
    public static java.util.Set<String> listed(boolean keys) {
        return java.util.Set.copyOf((keys ? KEYS : SECTIONS).keySet());
    }

    /** False when the option belongs to a module that is off. */
    public static boolean shown(String fileId, String path) {
        RpModule m = of(fileId, path);
        return m == null || m.on();
    }
}
