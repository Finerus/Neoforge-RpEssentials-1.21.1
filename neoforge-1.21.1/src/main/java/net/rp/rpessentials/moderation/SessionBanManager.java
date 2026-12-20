package net.rp.rpessentials.moderation;

import com.google.gson.reflect.TypeToken;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.MessagesConfig;
import net.rp.rpessentials.core.JsonStore;
import net.rp.rpessentials.gameplay.RpEssentialsScheduleManager;
import net.rp.rpessentials.lang.ServerLang;
import net.rp.rpessentials.util.ColorHelper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Players excluded until the next session (manage action SESSION_BAN): refused at login like a ban, and let in again
 * by themselves when the next session starts:
 * <ul>
 *   <li>Opening hours on (or a forced state): when the server opens again (opening hours, or forced open after being
 *       closed), also when it closed and opened while the server was off. A restart in the middle of a session changes
 *       nothing.</li>
 *   <li>Server always open (schedule module or enableSchedule off, no forced state): at the next start of the server.</li>
 * </ul>
 * Pardon (manage PARDON) ends it at once. Kept in world/data/rpessentials/session_bans.json.
 */
public final class SessionBanManager {

    public static class Entry {
        public String name;
        public String reason;
        public String by;
        public long at;

        public Entry() {}

        Entry(String name, String reason, String by) {
            this.name = name;
            this.reason = reason;
            this.by = by;
            this.at = System.currentTimeMillis();
        }
    }

    private static final JsonStore<Map<String, Entry>> STORE = new JsonStore<>("session_bans.json",
            new TypeToken<Map<String, Entry>>() {}.getType(), "SessionBanManager");
    private static final Map<UUID, Entry> BANS = new ConcurrentHashMap<>();
    /** Key, in the file, of the time the server stopped (not a player: older versions skip it). */
    private static final String STOPPED = "stopped";
    /** When the server stopped last (ms), 0 when unknown (first start, crash). */
    private static long stoppedAt;
    /** Was the server open at the last check (null: not checked yet since the start). */
    private static Boolean wasOpen;
    private static int ticks;

    private SessionBanManager() {}

    // ── Data ─────────────────────────────────────────────────────────────────

    /** Server started: the file of this world; without opening hours, a start is a new session. */
    public static synchronized void reload() {
        STORE.reset();
        BANS.clear();
        wasOpen = null;
        stoppedAt = 0;
        Map<String, Entry> data = STORE.load();
        if (data != null) {
            Entry stopped = data.remove(STOPPED);
            if (stopped != null) stoppedAt = stopped.at;
            data.forEach((k, v) -> {
                try {
                    BANS.put(UUID.fromString(k), v);
                } catch (IllegalArgumentException ignored) {}
            });
        }
        if (!BANS.isEmpty() && !RpEssentialsScheduleManager.hasSessions()) liftAll("server start");
    }

    private static void save() {
        Map<String, Entry> out = new LinkedHashMap<>();
        BANS.forEach((k, v) -> out.put(k.toString(), v));
        if (stoppedAt > 0) {
            Entry stopped = new Entry();
            stopped.at = stoppedAt;
            out.put(STOPPED, stopped);
        }
        STORE.save(out);
    }

    public static boolean isBanned(UUID player) { return BANS.containsKey(player); }

    public static Entry get(UUID player) { return BANS.get(player); }

    public static Map<UUID, Entry> all() { return Map.copyOf(BANS); }

    public static void ban(UUID player, String name, String reason, String by) {
        BANS.put(player, new Entry(name, reason, by));
        save();
    }

    public static boolean lift(UUID player) {
        boolean had = BANS.remove(player) != null;
        if (had) save();
        return had;
    }

    /** The server stops: its time is kept, to know at the next start whether a session ended in between. */
    public static void onStop() { onStop(System.currentTimeMillis()); }

    /** Same, with the time of the stop (tests). */
    public static void onStop(long at) {
        stoppedAt = at;
        save();
    }

    /**
     * First check after a start: the bans whose session ended while the server was off (the opening hours closed it
     * between the stop and now). Not with a forced state: it was the same while the server was off.
     */
    private static void liftEndedWhileOff() {
        long stopped = stoppedAt;
        stoppedAt = 0;
        if (stopped <= 0) return;
        if (RpEssentialsScheduleManager.getForceState() == net.rp.rpessentials.api.event.ServerScheduleEvent.ForceState.NONE) {
            java.time.LocalDateTime now = RpEssentialsScheduleManager.now();
            java.time.ZoneId zone = net.rp.rpessentials.util.TimeHelper.zone();
            int before = BANS.size();
            BANS.entrySet().removeIf(e -> RpEssentialsScheduleManager.sessionEndedBetween(
                    java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(Math.max(e.getValue().at, stopped)), zone), now));
            if (BANS.size() < before) RpEssentials.LOGGER.info("[SessionBan] A session ended while the server was off: {} player(s) may come back.",
                    before - BANS.size());
        }
        save();
    }

    private static void liftAll(String why) {
        RpEssentials.LOGGER.info("[SessionBan] New session ({}): {} player(s) may come back.", why, BANS.size());
        BANS.clear();
        save();
    }

    // ── Login and sessions ───────────────────────────────────────────────────

    /** The screen of a player who is excluded (login refused, or kicked when excluded). */
    public static Component screen(Entry e) {
        String reason = e == null || e.reason == null || e.reason.isBlank() ? ServerLang.get(null, MessagesConfig.REASON_NONE) : e.reason;
        return ColorHelper.parseSection(ServerLang.get(null, MessagesConfig.SESSION_BAN_SCREEN, "reason", reason));
    }

    /** Why this player cannot log in, null when they can. */
    public static Component refusal(GameProfile profile) {
        if (profile == null || profile.getId() == null) return null;
        Entry e = BANS.get(profile.getId());
        return e == null ? null : screen(e);
    }

    /** Every second: the bans end when the server opens again (schedule module on). */
    public static void tick(MinecraftServer server) {
        if (++ticks < 20) return;
        ticks = 0;
        if (!RpEssentialsScheduleManager.hasSessions()) {
            // Always open: the bans end at the next start.
            wasOpen = null;
            return;
        }
        boolean open = RpEssentialsScheduleManager.isServerOpen();
        if (Boolean.FALSE.equals(wasOpen) && open && !BANS.isEmpty()) liftAll("server opened");
        else if (wasOpen == null) liftEndedWhileOff();
        wasOpen = open;
    }
}
