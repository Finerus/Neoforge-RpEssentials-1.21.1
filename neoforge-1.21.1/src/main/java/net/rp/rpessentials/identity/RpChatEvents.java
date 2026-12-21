package net.rp.rpessentials.identity;

import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

import com.mojang.brigadier.context.CommandContextBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.CommandEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.Cfg;
import net.rp.rpessentials.config.ChatConfig;
import net.rp.rpessentials.config.MessagesConfig;
import net.rp.rpessentials.lang.ServerLang;
import net.rp.rpessentials.moderation.MuteManager;
import net.rp.rpessentials.permission.RpEssentialsRoleManager;
import net.rp.rpessentials.util.ColorHelper;

import java.util.Set;

/**
 * Nickname and chat through the official NeoForge events (they replace two mixins):
 * <ul>
 *   <li>{@link PlayerEvent.NameFormat}: the nickname becomes the player's display name, so Minecraft
 *       still adds the team formatting, the hover card and the click-to-/tell around it.</li>
 *   <li>{@link ServerChatEvent}: muted players are stopped first (before any other mod relays the
 *       message, whatever the chat format option), then the RP format and proximity chat are applied
 *       last, after the other mods saw the message.</li>
 * </ul>
 */
@EventBusSubscriber(modid = RpEssentials.MODID)
public final class RpChatEvents {

    private RpChatEvents() {}

    // =========================================================================
    // NICKNAME
    // =========================================================================
    /** Cached by Minecraft: {@link NicknameManager} calls refreshDisplayName() when a nickname changes. */
    @SubscribeEvent
    public static void onNameFormat(PlayerEvent.NameFormat event) {
        // Server side only: on the client the nametags come from the synced data (ClientNametagCache).
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String nickname = NicknameManager.getNickname(player.getUUID());
        if (nickname != null && !nickname.isEmpty()) {
            event.setDisplayname(ColorHelper.parseSection(nickname));
        }
    }

    // =========================================================================
    // CHAT
    // =========================================================================
    /** Muted players: the message is dropped before any other listener (Discord bridges...) sees it. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChatMuted(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!MuteManager.isMuted(player.getUUID())) return;
        event.setCanceled(true);
        MuteManager.MuteEntry entry = MuteManager.getEntry(player.getUUID());
        if (entry != null) {
            player.sendSystemMessage(ColorHelper.parseColors(
                    ServerLang.get(player, MessagesConfig.MUTE_BLOCKED_MESSAGE,
                            "expiry", entry.getFormattedExpiry(player))));
        }
    }

    /** The team chat of Minecraft ("/teammsg", "/tm", also after "/execute ... run"): refused to muted players like the rest. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onTeamChat(CommandEvent event) {
        CommandContextBuilder<CommandSourceStack> context = event.getParseResults().getContext();
        ServerPlayer player = RpPerms.actor(context.getSource());
        if (player == null) return;
        for (; context != null; context = context.getChild()) {
            if (context.getNodes().isEmpty() || !TEAM_CHAT.contains(context.getNodes().get(0).getNode().getName())) continue;
            if (MuteManager.denyIfMuted(player)) event.setCanceled(true);
            return;
        }
    }

    private static final Set<String> TEAM_CHAT = Set.of("teammsg", "tm");

    /** For the mods that write the message themselves: the global prefix is not part of the text. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChatPrefix(ServerChatEvent event) {
        ProximityScope.follow(event);
        String bypass = ProximityScope.bypass(), text = event.getMessage().getString();
        if (ProximityScope.enabled() && !bypass.isEmpty() && text.startsWith(bypass))
            event.setMessage(Component.literal(text.substring(bypass.length())));
    }

    /** RP format and proximity chat, last: the vanilla broadcast is replaced by ours. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChatFormat(ServerChatEvent event) {
        if (!net.rp.rpessentials.module.RpModule.CHAT_FORMAT.on() || !Cfg.get(ChatConfig.ENABLE_CHAT_FORMAT, true)) return;
        ServerPlayer player = event.getPlayer();
        String message = event.getRawText();
        if (message.startsWith("/")) return;

        event.setCanceled(true);
        ProximityScope.ours();

        boolean proximityEnabled = ProximityScope.enabled();
        boolean isGlobal = !proximityEnabled;
        String actualMessage = message;
        if (proximityEnabled) {
            String bypass = ProximityScope.bypass();
            if (!bypass.isEmpty() && message.startsWith(bypass)) {
                actualMessage = message.substring(bypass.length());
                isGlobal = true;
            }
        }

        Component formatted = RpEssentialsChatFormatter.formatChatMessage(player, actualMessage, isGlobal);
        if (player.getServer() == null) return;

        if (isGlobal) {
            player.getServer().getPlayerList().broadcastSystemMessage(formatted, false);
            return;
        }

        for (ServerPlayer p : player.getServer().getPlayerList().getPlayers()) {
            Component text = ProximityScope.hears(p, player) ? formatted : ProximityScope.spy(p, player, actualMessage);
            if (text != null) p.sendSystemMessage(text);
        }
    }
}
