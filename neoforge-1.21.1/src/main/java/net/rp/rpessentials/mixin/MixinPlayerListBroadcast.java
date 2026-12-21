package net.rp.rpessentials.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.rp.rpessentials.identity.ProximityScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Function;

/** A chat message that another mod sends to everyone itself follows the proximity chat. */
@Mixin(PlayerList.class)
public abstract class MixinPlayerListBroadcast {

    @ModifyVariable(
            method = "broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Ljava/util/function/Function;Z)V",
            at = @At("HEAD"),
            //#if forge
            //? argsOnly = true
            //#else
            argsOnly = true,
            remap = false
            //#endif
    )
    private Function<ServerPlayer, Component> rpessentials$proximity(Function<ServerPlayer, Component> texts, Component message,
                                                                         Function<ServerPlayer, Component> same, boolean overlay) {
        return ProximityScope.limit(texts, overlay);
    }
}
