package net.rp.rpessentials.network;

import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import net.rp.rpessentials.config.Cfg;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.permission.RpEssentialsPermissions;
import net.rp.rpessentials.config.ConfigInspector;
import net.rp.rpessentials.config.ModerationConfig;
import net.rp.rpessentials.config.ProfessionConfig;
import net.rp.rpessentials.config.RpEssentialsConfig;
import net.rp.rpessentials.identity.NicknameManager;
import net.rp.rpessentials.moderation.*;
import net.rp.rpessentials.profession.LicenseManager;

import java.util.*;

/**
 * Packet CLIENT → SERVEUR : demande d'ouverture d'un GUI admin.
 */
public record RequestOpenGuiPacket(GuiType guiType) implements CustomPacketPayload {

    public enum GuiType { PROFESSION, PLAYER_PROFILE, CONFIG_MANAGER, ROLES }

    public static final Type<RequestOpenGuiPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "request_open_gui"));

    public static final StreamCodec<FriendlyByteBuf, RequestOpenGuiPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public RequestOpenGuiPacket decode(FriendlyByteBuf buf) {
                    int i = buf.readByte();
                    GuiType[] values = GuiType.values();
                    if (i < 0 || i >= values.length) throw new io.netty.handler.codec.DecoderException("Invalid GUI type");
                    return new RequestOpenGuiPacket(values[i]);
                }
                @Override
                public void encode(FriendlyByteBuf buf, RequestOpenGuiPacket packet) {
                    buf.writeByte(packet.guiType().ordinal());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    // =========================================================================
    // HANDLER — côté SERVEUR
    // =========================================================================

    public static void handleOnServer(RequestOpenGuiPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            boolean allowed = switch (packet.guiType()) {
                case PROFESSION -> RpPerms.has(player, RpPerm.PROFESSIONS_EDIT) || RpPerms.has(player, RpPerm.ROLES_MANAGE);
                case PLAYER_PROFILE -> RpPerms.has(player, RpPerm.PROFILE);
                case CONFIG_MANAGER -> RpPerms.has(player, RpPerm.CONFIG_GUI);
                case ROLES -> RpPerms.has(player, RpPerm.ROLES_MANAGE);
            };
            if (!allowed) return;

            switch (packet.guiType()) {
                case PROFESSION      -> handleProfessionGui(player);
                case PLAYER_PROFILE  -> handlePlayerProfileGui(player);
                case CONFIG_MANAGER  -> handleConfigManagerGui(player);
                case ROLES -> handleRolesGui(player);
            }
        });
    }

    // ── GUI Profession ─────────────────────────────────────────────────────────
    private static void handleProfessionGui(ServerPlayer player) {
        List<OpenProfessionGuiPacket.ProfessionEntry> profEntries = new ArrayList<>();
        List<OpenRolesGuiPacket.RoleEntry> roleEntries = new ArrayList<>();

        if (Cfg.ready(ProfessionConfig.SPEC)) {
            for (String line : ProfessionConfig.PROFESSIONS.get()) {
                String[] parts = line.split(";", 3);
                if (parts.length == 3) {
                    String id    = parts[0].trim();
                    String name  = parts[1].trim();
                    String color = parts[2].trim();
                    profEntries.add(new OpenProfessionGuiPacket.ProfessionEntry(
                            id, name, color,
                            collectForProfession(id, ProfessionConfig.PROFESSION_ALLOWED_CRAFTS.get()),
                            collectForProfession(id, ProfessionConfig.PROFESSION_ALLOWED_BLOCKS.get()),
                            collectForProfession(id, ProfessionConfig.PROFESSION_ALLOWED_ITEMS.get()),
                            collectForProfession(id, ProfessionConfig.PROFESSION_ALLOWED_EQUIPMENT.get())
                    ));
                }
            }
        } else {
            RpEssentials.LOGGER.warn("[GUI] ProfessionConfig not loaded yet");
        }

        if (Cfg.ready(RpEssentialsConfig.SPEC)) {
            for (String line : RpEssentialsConfig.ROLES.get()) {
                String[] parts = line.split(";", 3);
                if (parts.length < 1) continue;
                String id  = parts[0].trim();
                String lp  = parts.length >= 2 ? parts[1].trim() : id;
                List<String> perms = new ArrayList<>();
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    for (String p : parts[2].split(",")) {
                        String t = p.trim();
                        if (!t.isEmpty()) perms.add(t);
                    }
                }
                roleEntries.add(new OpenRolesGuiPacket.RoleEntry(id, lp, perms));
            }
        } else {
            RpEssentials.LOGGER.warn("[GUI] RpEssentialsConfig not loaded yet for roles");
        }

        PacketDistributor.sendToPlayer(player, new OpenProfessionGuiPacket(profEntries));
        PacketDistributor.sendToPlayer(player, new OpenRolesGuiPacket(roleEntries));

        List<String> gCrafts = new ArrayList<>(), gBlocks = new ArrayList<>(),
                gItems  = new ArrayList<>(), gEquip  = new ArrayList<>(),
                gContainers = new ArrayList<>();
        if (Cfg.ready(ProfessionConfig.SPEC)) {
            ProfessionConfig.GLOBAL_BLOCKED_CRAFTS.get().forEach(s -> gCrafts.add((String) s));
            ProfessionConfig.GLOBAL_UNBREAKABLE_BLOCKS.get().forEach(s -> gBlocks.add((String) s));
            ProfessionConfig.GLOBAL_BLOCKED_ITEMS.get().forEach(s -> gItems.add((String) s));
            ProfessionConfig.GLOBAL_BLOCKED_EQUIPMENT.get().forEach(s -> gEquip.add((String) s));
            ProfessionConfig.CONTAINER_OPEN_RESTRICTIONS.get().forEach(s -> gContainers.add((String) s));
        } else {
            RpEssentials.LOGGER.warn("[GUI] ProfessionConfig not loaded for global restrictions");
        }
        PacketDistributor.sendToPlayer(player,
                new OpenGlobalRestrictionsPacket(gCrafts, gBlocks, gItems, gEquip, gContainers));
    }

    private static List<String> collectForProfession(String profId, List<? extends String> source) {
        for (String line : source) {
            String[] parts = line.split(";", 2);
            if (parts.length == 2 && parts[0].trim().equalsIgnoreCase(profId)) {
                List<String> result = new ArrayList<>();
                for (String item : parts[1].split(",")) {
                    String t = item.trim();
                    if (!t.isEmpty()) result.add(t);
                }
                return result;
            }
        }
        return new ArrayList<>();
    }

    // ── GUI Profil Joueur ─────────────────────────────────────
    static void handlePlayerProfileGui(ServerPlayer admin) {
        MinecraftServer server = admin.getServer();
        List<OpenPlayerProfileGuiPacket.PlayerData> players = new ArrayList<>();
        Set<UUID> knownIds = new HashSet<>();

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (VanishManager.canHide(VanishManager.Aspect.GUI, admin, p.getUUID())) {
                knownIds.add(p.getUUID());
                continue;
            }
            players.add(buildPlayerData(admin, p));
            knownIds.add(p.getUUID());
        }

        for (var entry : LastConnectionManager.getAllSortedByLogin()) {
            UUID uuid = entry.getKey();
            if (knownIds.contains(uuid)) continue;
            players.add(buildOfflineKnownPlayerData(admin, uuid));
            knownIds.add(uuid);
        }

        for (net.rp.rpessentials.profession.PendingProfileManager.PendingEntry entry :
                net.rp.rpessentials.profession.PendingProfileManager.getAllPending()) {
            UUID uuid;
            try { uuid = UUID.fromString(entry.uuid); }
            catch (IllegalArgumentException e) { continue; }
            if (knownIds.contains(uuid)) continue;
            players.add(new OpenPlayerProfileGuiPacket.PlayerData(
                    uuid, entry.mcName, entry.nickname, entry.role,
                    new ArrayList<>(entry.licenses),
                    0, false, "", 0L, 0L, 0, false, List.of(), true));
            knownIds.add(uuid);
        }

        List<String> professionIds = new ArrayList<>();
        // Profession system turned off: no license part in the profile.
        if (Cfg.ready(ProfessionConfig.SPEC) && ProfessionConfig.enabled()) {
            for (String line : ProfessionConfig.PROFESSIONS.get()) {
                String[] parts = line.split(";", 2);
                if (parts.length >= 1 && !parts[0].trim().isEmpty())
                    professionIds.add(parts[0].trim());
            }
        }

        List<String> roleIds = new ArrayList<>();
        if (Cfg.ready(RpEssentialsConfig.SPEC)) {
            for (String entry : RpEssentialsConfig.ROLES.get()) {
                String[] parts = entry.split(";", 2);
                if (parts.length >= 1 && !parts[0].trim().isEmpty())
                    roleIds.add(parts[0].trim());
            }
        }

        List<String> platformIds = new ArrayList<>();
        if (Cfg.ready(ModerationConfig.SPEC)) {
            for (String p : ModerationConfig.PLATFORMS.get()) {
                String id = p.split(";", 2)[0].trim();
                if (!id.isEmpty()) platformIds.add(id);
            }
        }

        PacketDistributor.sendToPlayer(admin,
                new OpenPlayerProfileGuiPacket(players, professionIds, roleIds, platformIds,
                        RpPerms.has(admin, RpPerm.REPORTS)
                                ? net.rp.rpessentials.moderation.ReportManager.openCountsByTarget() : java.util.Map.of(),
                        sessionBans()));
    }

    /** Players excluded until the next session: uuid → reason. */
    private static java.util.Map<java.util.UUID, String> sessionBans() {
        java.util.Map<java.util.UUID, String> out = new java.util.HashMap<>();
        net.rp.rpessentials.moderation.SessionBanManager.all().forEach((id, e) -> out.put(id, e.reason == null ? "" : e.reason));
        return out;
    }

    /**
     * Construit les données d'un joueur hors ligne mais déjà connu (déjà connecté au moins une fois).
     * Le rôle n'est pas détectable hors ligne (les tags scoreboard nécessitent une entité chargée).
     */
    private static OpenPlayerProfileGuiPacket.PlayerData buildOfflineKnownPlayerData(ServerPlayer admin, UUID uuid) {
        LastConnectionManager.ConnectionEntry conn = LastConnectionManager.getEntry(uuid);
        String mcName = conn != null && conn.mcName != null ? conn.mcName : uuid.toString();
        String nick   = NicknameManager.hasNickname(uuid) ? NicknameManager.getNickname(uuid) : "";
        List<String> licenses = LicenseManager.getLicenses(uuid);

        int warnCount = 0;
        try { warnCount = WarnManager.getActiveWarns(uuid).size(); }
        catch (Exception ignored) {}

        boolean isMuted    = false;
        String  muteExpiry = "";
        try {
            isMuted = MuteManager.isMuted(uuid);
            if (isMuted) {
                MuteManager.MuteEntry muteEntry = MuteManager.getEntry(uuid);
                muteExpiry = muteEntry != null ? muteEntry.getFormattedExpiry(admin) : "";
            }
        } catch (Exception ignored) {}

        long playtimeMs = PlaytimeManager.getTotalPlaytimeMs(uuid);

        List<NoteManager.NoteEntry> rawNotes = new ArrayList<>();
        // The notes are only sent to those who may read them.
        if (RpPerms.has(admin, RpPerm.NOTE) && net.rp.rpessentials.module.RpModule.NOTES.on()) try { rawNotes = NoteManager.getNotes(uuid); } catch (Exception ignored) {}
        int noteCount = rawNotes.size();
        List<OpenPlayerProfileGuiPacket.PlayerData.NoteEntry> noteEntries = rawNotes.stream()
                .map(n -> new OpenPlayerProfileGuiPacket.PlayerData.NoteEntry(n.id, n.text, n.displayAuthor(), n.timestamp))
                .collect(java.util.stream.Collectors.toList());

        return new OpenPlayerProfileGuiPacket.PlayerData(
                uuid, mcName, nick, "", licenses,
                warnCount, isMuted, muteExpiry,
                playtimeMs, 0L, noteCount, false, noteEntries, false
        );
    }

    /**
     * Construit le snapshot complet d'un joueur en ligne pour le GUI.
     * Collecte warns, mute, playtime, notes.
     */
    private static OpenPlayerProfileGuiPacket.PlayerData buildPlayerData(ServerPlayer admin, ServerPlayer p) {
        UUID uuid     = p.getUUID();
        String mcName = p.getGameProfile().getName();
        String nick   = NicknameManager.hasNickname(uuid) ? NicknameManager.getNickname(uuid) : "";
        String role   = detectCurrentRole(p);
        List<String> licenses = LicenseManager.getLicenses(uuid);

        // Warns actifs
        int warnCount = 0;
        try { warnCount = WarnManager.getActiveWarns(uuid).size(); }
        catch (Exception ignored) {}

        // Mute
        boolean isMuted    = false;
        String  muteExpiry = "";
        try {
            isMuted = MuteManager.isMuted(uuid);
            if (isMuted) {
                MuteManager.MuteEntry muteEntry = MuteManager.getEntry(uuid);
                muteExpiry = muteEntry != null ? muteEntry.getFormattedExpiry(admin) : "";
            }
        } catch (Exception ignored) {}

        // Playtime
        long playtimeMs = PlaytimeManager.getTotalPlaytimeMs(uuid);
        long sessionMs  = PlaytimeManager.getCurrentSessionMs(uuid);

        List<NoteManager.NoteEntry> rawNotes = new ArrayList<>();
        // The notes are only sent to those who may read them.
        if (RpPerms.has(admin, RpPerm.NOTE) && net.rp.rpessentials.module.RpModule.NOTES.on()) try { rawNotes = NoteManager.getNotes(uuid); } catch (Exception ignored) {}
        int noteCount = rawNotes.size();

        List<OpenPlayerProfileGuiPacket.PlayerData.NoteEntry> noteEntries = rawNotes.stream()
                .map(n -> new OpenPlayerProfileGuiPacket.PlayerData.NoteEntry(n.id, n.text, n.displayAuthor(), n.timestamp))
                .collect(java.util.stream.Collectors.toList());

        return new OpenPlayerProfileGuiPacket.PlayerData(
                uuid, mcName, nick, role, licenses,
                warnCount, isMuted, muteExpiry,
                playtimeMs, sessionMs, noteCount, true, noteEntries, false
        );
    }

    private static String detectCurrentRole(ServerPlayer player) {
        if (Cfg.ready(RpEssentialsConfig.SPEC)) {
            for (String entry : RpEssentialsConfig.ROLES.get()) {
                String[] parts = entry.split(";", 2);
                if (parts.length >= 1) {
                    String roleTag = parts[0].trim();
                    if (player.getTags().contains(roleTag)) return roleTag;
                }
            }
        }
        return "";
    }

    // ── GUI Config Manager ─────────────────────────────────────────────────────
    private static void handleConfigManagerGui(ServerPlayer player) {
        // First opening since the login while the first setup waits: the wizard instead (Config Manager when it closes).
        if (net.rp.rpessentials.module.ModuleSetup.openInsteadOfConfig(player)) return;
        List<ConfigInspector.FileInfo> fileInfos = ConfigInspector.getFileInfos();
        // A file with nothing this staff member may change is not listed.
        List<ConfigGuiFilesPacket.FileEntry> entries = fileInfos.stream()
                .filter(fi -> ConfigInspector.anyVisible(fi.id(), p -> RpPerms.has(player, p)))
                .map(fi -> new ConfigGuiFilesPacket.FileEntry(fi.id(), fi.displayName(), fi.color(), fi.mod(), fi.modColor(),
                        fi.theme().accent(), fi.theme().section(), fi.theme().title()))
                .toList();
        PacketDistributor.sendToPlayer(player, new ConfigGuiFilesPacket(entries));
        RpEssentials.LOGGER.debug("[ConfigGUI] Sent {} config files to {}",
                entries.size(), player.getName().getString());
    }

    // ── GUI Role ─────────────────────────────────────────────────────
    private static void handleRolesGui(ServerPlayer player) {
        List<OpenRolesGuiPacket.RoleEntry> entries = new ArrayList<>();
        if (Cfg.ready(RpEssentialsConfig.SPEC)) {
            for (String line : RpEssentialsConfig.ROLES.get()) {
                String[] parts = line.split(";", 3);
                if (parts.length < 1) continue;
                String id    = parts[0].trim();
                String lp    = parts.length >= 2 ? parts[1].trim() : id;
                List<String> perms = new ArrayList<>();
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    for (String p : parts[2].split(",")) {
                        String t = p.trim();
                        if (!t.isEmpty()) perms.add(t);
                    }
                }
                entries.add(new OpenRolesGuiPacket.RoleEntry(id, lp, perms));
            }
        } else {
            RpEssentials.LOGGER.warn("[GUI] RpEssentialsConfig not loaded yet");
        }
        PacketDistributor.sendToPlayer(player, new OpenRolesGuiPacket(entries));
    }
}