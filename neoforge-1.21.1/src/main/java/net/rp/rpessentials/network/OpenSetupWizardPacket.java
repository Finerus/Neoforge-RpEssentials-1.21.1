package net.rp.rpessentials.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rp.rpessentials.RpEssentials;

/**
 * Packet SERVER → CLIENT: opens the setup wizard of the modules (see ModuleSetup).
 * {@code existing} = the mod ran here before the modules existed, {@code snapshot} = the modules now
 * ("nameBlur=1,...;ADVANCED"), {@code fromConfig} = opened instead of the Config Manager, which opens when it closes,
 * {@code messages} = where the messages come from ("MOD;fr_fr;false": source, language, forced; see ServerLang.settings).
 */
public record OpenSetupWizardPacket(boolean existing, String snapshot, boolean fromConfig, String messages) implements CustomPacketPayload {

    public static final Type<OpenSetupWizardPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RpEssentials.MODID, "open_setup_wizard"));

    public static final StreamCodec<FriendlyByteBuf, OpenSetupWizardPacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OpenSetupWizardPacket decode(FriendlyByteBuf buf) {
            return new OpenSetupWizardPacket(buf.readBoolean(), buf.readUtf(4096), buf.readBoolean(), buf.readUtf(64));
        }

        @Override
        public void encode(FriendlyByteBuf buf, OpenSetupWizardPacket p) {
            buf.writeBoolean(p.existing());
            buf.writeUtf(p.snapshot(), 4096);
            buf.writeBoolean(p.fromConfig());
            buf.writeUtf(p.messages(), 64);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleOnClient(OpenSetupWizardPacket packet, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (FMLEnvironment.dist != Dist.CLIENT) return;
            ClientGuiOpener.openSetupWizard(packet);
        });
    }
}
