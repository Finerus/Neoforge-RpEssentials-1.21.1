package net.rp.rpessentials.module;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.rp.rpessentials.config.Cfg;
import net.rp.rpessentials.config.ModulesConfig;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * A part of the mod that can be turned off (rpessentials-modules.toml). Off, it disappears: its commands are removed from
 * the command tree of every player, its events do nothing, its screens and tabs are hidden. Nothing is deleted.
 * <p>
 * {@link #on()} only says whether the module exists on the server: the options of the module (enableSchedule...) still
 * say how it behaves while it is on.
 */
public enum RpModule {

    NAME_BLUR(Group.IDENTITY, () -> ModulesConfig.NAME_BLUR, "rpessentials blurtab"),
    NICKNAMES(Group.IDENTITY, () -> ModulesConfig.NICKNAMES, "rpessentials nick", "rpessentials whois", "whois"),
    SELF_NICK(Group.IDENTITY, () -> ModulesConfig.SELF_NICK, "rp selfnick"),
    CHARACTER_SHEETS(Group.IDENTITY, () -> ModulesConfig.CHARACTER_SHEETS),

    PROFESSIONS(Group.PROFESSIONS, () -> ModulesConfig.PROFESSIONS, "rpessentials license", "myprofession", "myjob"),

    CHAT_FORMAT(Group.CHAT, () -> ModulesConfig.CHAT_FORMAT),
    PROXIMITY_CHAT(Group.CHAT, () -> ModulesConfig.PROXIMITY_CHAT, "rpessentials staff proximityspy"),
    JOIN_LEAVE(Group.CHAT, () -> ModulesConfig.JOIN_LEAVE),
    COLORS(Group.CHAT, () -> ModulesConfig.COLORS, "colors"),

    DICE(Group.ROLEPLAY, () -> ModulesConfig.DICE, "roll"),
    RP_ACTIONS(Group.ROLEPLAY, () -> ModulesConfig.RP_ACTIONS, "me", "rp action", "rp commerce", "rp annonce", "rp incognito"),
    AFK(Group.ROLEPLAY, () -> ModulesConfig.AFK, "rp afk"),
    SPAWN(Group.ROLEPLAY, () -> ModulesConfig.SPAWN, "rp spawn"),

    SCHEDULE(Group.SCHEDULE, () -> ModulesConfig.SCHEDULE, "schedule", "calendar", "horaires"),
    DEATH_HOURS(Group.SCHEDULE, () -> ModulesConfig.DEATH_HOURS),
    HRP_HOURS(Group.SCHEDULE, () -> ModulesConfig.HRP_HOURS),
    WELCOME(Group.SCHEDULE, () -> ModulesConfig.WELCOME),

    WORLD_BORDER(Group.WORLD, () -> ModulesConfig.WORLD_BORDER),
    NAMED_ZONES(Group.WORLD, () -> ModulesConfig.NAMED_ZONES, "rpessentials zone"),
    DEATH_RP(Group.WORLD, () -> ModulesConfig.DEATH_RP, "rpessentials deathrp"),

    WARNS(Group.MODERATION, () -> ModulesConfig.WARNS, "rpessentials warn", "mywarn"),
    MUTES(Group.MODERATION, () -> ModulesConfig.MUTES, "rpessentials mute", "rpessentials unmute"),
    REPORTS(Group.MODERATION, () -> ModulesConfig.REPORTS, "rp report", "rpessentials reports"),
    NOTES(Group.MODERATION, () -> ModulesConfig.NOTES, "rpessentials note"),
    HISTORY(Group.MODERATION, () -> ModulesConfig.HISTORY, "rpessentials history"),
    VANISH(Group.MODERATION, () -> ModulesConfig.VANISH, "rpessentials vanish", "vanish"),
    SILENT_COMMANDS(Group.MODERATION, () -> ModulesConfig.SILENT_COMMANDS,
            "rpessentials staff gamemode", "rpessentials staff tp", "rpessentials staff effect"),
    PLATFORMS(Group.MODERATION, () -> ModulesConfig.PLATFORMS, "platform", "setplatform", "rpessentials staff platform"),
    ABSENCES(Group.MODERATION, () -> ModulesConfig.ABSENCES, "rpessentials absence"),
    LAST_CONNECTION(Group.MODERATION, () -> ModulesConfig.LAST_CONNECTION, "rpessentials lastconnection"),
    AUTO_UNWHITELIST(Group.MODERATION, () -> ModulesConfig.AUTO_UNWHITELIST),

    BACKUPS(Group.SERVER, () -> ModulesConfig.BACKUPS),
    DISCORD(Group.SERVER, () -> ModulesConfig.DISCORD, "rpessentials discord"),
    WIKI(Group.SERVER, () -> ModulesConfig.WIKI, "rp wiki");

    /** Groups of the modules, in the order they are shown. */
    public enum Group {
        IDENTITY, PROFESSIONS, CHAT, ROLEPLAY, SCHEDULE, WORLD, MODERATION, SERVER;

        public String key() { return name().toLowerCase(Locale.ROOT); }
    }

    private final Group group;
    private final Supplier<ModConfigSpec.BooleanValue> option;
    private final List<String> commands;

    RpModule(Group group, Supplier<ModConfigSpec.BooleanValue> option, String... commands) {
        this.group = group;
        this.option = option;
        this.commands = List.of(commands);
    }

    /** True when the module exists on this server (true while the config is not loaded yet). */
    public boolean on() { return Cfg.get(option.get(), true); }

    public Group group() { return group; }

    /** Its switch in rpessentials-modules.toml. */
    public ModConfigSpec.BooleanValue option() { return option.get(); }

    /** Its name in the file and in the commands ("nameBlur"). */
    public String id() { return option.get().getPath().get(option.get().getPath().size() - 1); }

    /** Commands removed while it is off, as their path from the root ("rpessentials warn"). */
    public List<String> commands() { return commands; }

    public static RpModule byId(String id) {
        for (RpModule m : values()) if (m.id().equalsIgnoreCase(id)) return m;
        return null;
    }
}
