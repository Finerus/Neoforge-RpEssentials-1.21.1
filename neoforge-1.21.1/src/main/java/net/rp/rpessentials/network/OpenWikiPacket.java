package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;

/** Packet SERVER → CLIENT: opens the wiki (/rp wiki), on a page ("" = the first one; "page#anchor": at a heading). */
public record OpenWikiPacket(String page) implements CustomPacketPayload {

    public static final Type<OpenWikiPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "open_wiki"));

    public static final StreamCodec<FriendlyByteBuf, OpenWikiPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenWikiPacket decode(FriendlyByteBuf buf) { return new OpenWikiPacket(buf.readUtf(256)); }

        @Override
        public void encode(FriendlyByteBuf buf, OpenWikiPacket p) { buf.writeUtf(p.page(), 256); }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnClient(OpenWikiPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) return;
            ClientGuiOpener.openWiki(packet.page().isEmpty() ? null : packet.page());
        });
    }
}
