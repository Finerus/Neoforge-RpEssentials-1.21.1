package net.rp.rpessentials.client;

/** Server systems that are turned on, as sent by the server (SyncFeaturesPacket). Reset at logout. */
public final class ClientFeatures {

    private ClientFeatures() {}

    private static boolean professionsEnabled = true;
    /** Ids of the modules that are off on the server (RpModule.id()). */
    private static java.util.Set<String> off = java.util.Set.of();

    public static boolean professionsEnabled() {
        return professionsEnabled;
    }

    /** False when this module is off on the server: its screens, tabs and keys are hidden. */
    public static boolean moduleOn(String id) {
        return !off.contains(id);
    }

    public static void set(boolean professions, java.util.List<String> offModules) {
        off = java.util.Set.copyOf(offModules);
        boolean changed = professions != professionsEnabled;
        professionsEnabled = professions;
        if (changed && !professions) {
            ClientProfessionRestrictions.clear();
            ClientTooltipRestrictions.clear();
            net.rp.rpessentials.profession.ProfessionRestrictionEventHandler.clearTooltipCache();
        }
    }

    public static void reset() {
        professionsEnabled = true;
        off = java.util.Set.of();
    }
}
