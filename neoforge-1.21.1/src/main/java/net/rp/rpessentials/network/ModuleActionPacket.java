package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.ConfigInspector;
import net.rp.rpessentials.module.Modules;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

/**
 * Packet CLIENT → SERVER: a preset ("full", "light", "staff") or "undo", from the Modules page of the Config Manager.
 * The screen already asked for a confirmation (second click on the red button). Same rules as /rpessentials setup:
 * backup first, staff notified, written in the log.
 */
public record ModuleActionPacket(String action) implements CustomPacketPayload {

    public static final Type<ModuleActionPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "module_action"));

    public static final StreamCodec<FriendlyByteBuf, ModuleActionPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ModuleActionPacket decode(FriendlyByteBuf buf) { return new ModuleActionPacket(buf.readUtf(32)); }

        @Override
        public void encode(FriendlyByteBuf buf, ModuleActionPacket packet) { buf.writeUtf(packet.action(), 32); }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnServer(ModuleActionPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            if (!RpPerms.has(player, RpPerm.CONFIG_MODULES)) {
                if (PacketGuard.every(player, "modules_denied", 60_000L))
                    RpEssentials.LOGGER.warn("[Modules] {} tried '{}' without {}", player.getGameProfile().getName(), packet.action(), RpPerm.CONFIG_MODULES.node());
                return;
            }
            String actor = player.getGameProfile().getName();
            if (packet.action().equals("undo")) {
                player.sendSystemMessage(Modules.undo(player.getServer(), actor)
                        ? Component.translatable("rpessentials.modules.undone").withStyle(net.minecraft.ChatFormatting.GREEN)
                        : Component.translatable("rpessentials.modules.nothing_to_undo").withStyle(net.minecraft.ChatFormatting.GRAY));
                sendPage(player);
                return;
            }
            if (packet.action().startsWith("custom:")) {
                Modules.Custom custom = Modules.custom(packet.action().substring(7));
                if (custom == null) return;
                if (Modules.currentCustom() == custom || Modules.changes(custom.target()).isEmpty()
                        && Modules.displayMode() == custom.target().display()) {
                    player.sendSystemMessage(Component.translatable("rpessentials.modules.already", Modules.customName(custom.name()))
                            .withStyle(net.minecraft.ChatFormatting.GRAY));
                    return;
                }
                player.sendSystemMessage(Component.translatable("rpessentials.modules.backup_running").withStyle(net.minecraft.ChatFormatting.GRAY));
                Modules.apply(player.getServer(), actor, custom, result -> {
                    player.sendSystemMessage(result);
                    sendPage(player);
                });
                return;
            }
            Modules.Preset preset = Modules.Preset.byKey(packet.action());
            if (preset == null) return;
            if (Modules.current() == preset) {
                player.sendSystemMessage(Component.translatable("rpessentials.modules.already",
                        Component.translatable("rpessentials.modules.preset." + preset.key())).withStyle(net.minecraft.ChatFormatting.GRAY));
                return;
            }
            player.sendSystemMessage(Component.translatable("rpessentials.modules.backup_running").withStyle(net.minecraft.ChatFormatting.GRAY));
            Modules.apply(player.getServer(), actor, preset, result -> {
                player.sendSystemMessage(result);
                sendPage(player);
            });
        });
    }

    /** The Modules page again, with the new switches. */
    private static void sendPage(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, ConfigFileEntriesPacket.from("modules",
                ConfigInspector.getEntries("modules", p -> RpPerms.has(player, p))));
    }
}
