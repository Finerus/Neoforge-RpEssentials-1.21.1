package net.rp.rpessentials.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.rp.rpessentials.RpEssentials;

/** Server systems that can be turned off, for the client (screens, license item, tooltips). */
public record SyncFeaturesPacket(boolean professionsEnabled, java.util.List<String> offModules) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncFeaturesPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "sync_features"));

    public static final StreamCodec<ByteBuf, SyncFeaturesPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncFeaturesPacket::professionsEnabled,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(64)), SyncFeaturesPacket::offModules,
            SyncFeaturesPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
