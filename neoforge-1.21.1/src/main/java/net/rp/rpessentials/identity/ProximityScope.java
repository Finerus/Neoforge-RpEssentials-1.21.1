package net.rp.rpessentials.identity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.rp.rpessentials.config.Cfg;
import net.rp.rpessentials.config.ChatConfig;
import net.rp.rpessentials.config.MessagesConfig;
import net.rp.rpessentials.lang.ServerLang;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;
import net.rp.rpessentials.util.ColorHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Proximity chat when another mod writes the message itself (a title, a disguise): it cancels the chat event and sends
 * its own text to everyone, so {@link RpChatEvents} never runs. While a chat message is handled, such a text (it holds
 * what the player wrote) is only sent to the players who would have read the message.
 */
public final class ProximityScope {

    private static final class Scope {
        final ServerPlayer sender;
        final String text;
        final List<Held> held = new ArrayList<>();
        ServerChatEvent event;
        boolean ours;

        Scope(ServerPlayer sender, String text) {
            this.sender = sender;
            this.text = text;
        }

        /** How much this text looks like the message, as written or as another mod changed it (word filter). */
        int rank(Component c) {
            int rank = rank(c, text);
            return event == null ? rank : Math.max(rank, rank(c, event.getMessage().getString().trim()));
        }

        /** 0: not in it. 1: somewhere in it, as whole words. 2: a part of its own. 3: the end of it, like a chat line. */
        private static int rank(Component c, String text) {
            if (text.isEmpty()) return 0;
            String line = CODES.matcher(c.getString()).replaceAll("").trim();
            if (line.endsWith(text) && whole(line, line.length() - text.length(), text)) return 3;
            boolean part = c.visit(s -> CODES.matcher(s).replaceAll("").trim().equals(text)
                    ? Optional.of(true) : Optional.<Boolean>empty()).isPresent();
            if (part) return 2;
            for (int i = line.indexOf(text); i >= 0; i = line.indexOf(text, i + 1)) if (whole(line, i, text)) return 1;
            return 0;
        }

        /** Not a piece of a longer word ("a" is not in "Dev has won"). */
        private static boolean whole(String line, int at, String text) {
            int end = at + text.length();
            boolean before = at > 0 && Character.isLetterOrDigit(text.charAt(0)) && Character.isLetterOrDigit(line.charAt(at - 1));
            boolean after = end < line.length() && Character.isLetterOrDigit(text.charAt(text.length() - 1)) && Character.isLetterOrDigit(line.charAt(end));
            return !before && !after;
        }
    }

    /** A text not sent yet to a player who is too far: is it the message, or an announcement that holds the same words? */
    private record Held(ServerPlayer to, Component text, boolean overlay, int rank) {}

    private static final Pattern CODES = Pattern.compile("§.");
    private static final ThreadLocal<Scope> CURRENT = new ThreadLocal<>();

    private ProximityScope() {}

    /** Is the proximity chat in use (module, chat format and option)? */
    public static boolean enabled() {
        return RpModule.CHAT_FORMAT.on() && Cfg.get(ChatConfig.ENABLE_CHAT_FORMAT, true)
                && RpModule.PROXIMITY_CHAT.on() && Cfg.get(ChatConfig.ENABLE_PROXIMITY_CHAT, false);
    }

    /** The prefix that sends a message to everyone ("" = none). */
    public static String bypass() { return Cfg.get(ChatConfig.PROXIMITY_CHAT_BYPASS_PREFIX, "!"); }

    /** Does this player read what {@code sender} says without the global prefix? */
    public static boolean hears(ServerPlayer p, ServerPlayer sender) {
        if (p.getUUID().equals(sender.getUUID())) return true;
        double distance = Cfg.get(ChatConfig.PROXIMITY_CHAT_DISTANCE, 32);
        return p.level() == sender.level() && p.distanceToSqr(sender) <= distance * distance;
    }

    /** What the staff who spy the proximity chat read, null for the others. */
    public static Component spy(ServerPlayer p, ServerPlayer sender, String text) {
        if (!Cfg.get(ChatConfig.ENABLE_PROXIMITY_SPY, false) || !RpPerms.has(p, RpPerm.CHAT_SPY)) return null;
        return ColorHelper.parseColors(RpEssentialsChatFormatter.resolveRpPlaceholders(
                ServerLang.get(p, MessagesConfig.PROXIMITY_CHAT_SPY_FORMAT, "msg", text,
                        "distance", String.valueOf(Cfg.get(ChatConfig.PROXIMITY_CHAT_DISTANCE, 32))), sender));
    }

    /** A chat message starts being handled by the mods. */
    public static void begin(ServerPlayer sender, String text) {
        CURRENT.remove();
        if (sender == null || sender.getServer() == null || text == null || text.isBlank() || !enabled()) return;
        String bypass = bypass();
        if (!bypass.isEmpty() && text.startsWith(bypass)) return;
        CURRENT.set(new Scope(sender, text.trim()));
    }

    /** The event of the message being handled: its text can still change. */
    public static void follow(ServerChatEvent event) {
        Scope scope = CURRENT.get();
        if (scope != null && scope.sender == event.getPlayer()) scope.event = event;
    }

    /** {@link RpChatEvents} sends the message itself: no other mod took it over. */
    public static void ours() {
        Scope scope = CURRENT.get();
        if (scope != null) scope.ours = true;
    }

    /**
     * The mods are done with the message. When one of them took it over ({@code canceled}, and not by us), the texts that
     * look the most like it are the message: the players too far do not get them. Everything else is sent now.
     */
    public static void end(boolean canceled) {
        Scope scope = CURRENT.get();
        CURRENT.remove();
        if (scope == null || scope.held.isEmpty()) return;
        int message = canceled && !scope.ours ? scope.held.stream().mapToInt(Held::rank).max().getAsInt() : Integer.MAX_VALUE;
        Set<UUID> spies = new HashSet<>();
        for (Held h : scope.held) {
            if (h.rank() < message) h.to().sendSystemMessage(h.text(), h.overlay());
            else if (spies.add(h.to().getUUID())) {
                Component spy = spy(h.to(), scope.sender, scope.text);
                if (spy != null) h.to().sendSystemMessage(spy);
            }
        }
    }

    /** Who receives a text sent to everyone: when it holds the message being handled, the players too far wait for {@link #end}. */
    public static Function<ServerPlayer, Component> limit(Function<ServerPlayer, Component> texts, boolean overlay) {
        Scope scope = CURRENT.get();
        if (scope == null) return texts;
        return p -> {
            Component c = texts.apply(p);
            if (c == null || hears(p, scope.sender)) return c;
            int rank = scope.rank(c);
            if (rank == 0) return c;
            scope.held.add(new Held(p, c, overlay, rank));
            return null;
        };
    }
}
