package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;
import net.rp.rpessentials.config.ModulesConfig.DisplayMode;
import net.rp.rpessentials.module.ModuleSetup;
import net.rp.rpessentials.module.Modules;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;

/**
 * Packet CLIENT → SERVER: a button of the setup wizard. {@code action} = "later", "dismiss" or "finish";
 * for "finish", {@code preset} ("" = keep the current modules), {@code display} (SIMPLE / ADVANCED) and {@code messages}
 * ("MOD;fr_fr;false": source, language, forced).
 * The wizard already asked for the confirmation (second click on the red button).
 */
public record SetupActionPacket(String action, String preset, String display, String messages) implements CustomPacketPayload {

    public SetupActionPacket(String action) { this(action, "", "", ""); }

    public static final Type<SetupActionPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "setup_action"));

    public static final StreamCodec<FriendlyByteBuf, SetupActionPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public SetupActionPacket decode(FriendlyByteBuf buf) {
            return new SetupActionPacket(buf.readUtf(16), buf.readUtf(16), buf.readUtf(16), buf.readUtf(64));
        }

        @Override
        public void encode(FriendlyByteBuf buf, SetupActionPacket p) {
            buf.writeUtf(p.action(), 16);
            buf.writeUtf(p.preset(), 16);
            buf.writeUtf(p.display(), 16);
            buf.writeUtf(p.messages(), 64);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnServer(SetupActionPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer player)) return;
            if (!RpPerms.has(player, RpPerm.CONFIG_MODULES)) {
                if (PacketGuard.every(player, "setup_denied", 60_000L))
                    RpEssentials.LOGGER.warn("[Modules] {} tried the setup wizard without {}", player.getGameProfile().getName(), RpPerm.CONFIG_MODULES.node());
                return;
            }
            switch (packet.action()) {
                case "later" -> ModuleSetup.later(player);
                case "dismiss" -> {
                    if (ModuleSetup.dismiss(player.getServer(), player.getGameProfile().getName()))
                        player.sendSystemMessage(Component.translatable("rpessentials.setup.dismissed").withStyle(net.minecraft.ChatFormatting.GRAY));
                }
                case "finish" -> {
                    DisplayMode display;
                    try { display = DisplayMode.valueOf(packet.display()); } catch (IllegalArgumentException e) { return; }
                    Modules.Preset preset = packet.preset().isEmpty() ? null : Modules.Preset.byKey(packet.preset());
                    if (!packet.preset().isEmpty() && preset == null) return;
                    ModuleSetup.finish(player, preset, display, packet.messages());
                }
                default -> { }
            }
        });
    }
}
