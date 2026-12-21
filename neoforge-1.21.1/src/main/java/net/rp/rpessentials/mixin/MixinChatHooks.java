package net.rp.rpessentials.mixin;
//#neoforge-only (Forge: its own file, ForgeHooks)

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.CommonHooks;
import net.rp.rpessentials.identity.ProximityScope;
import org.spongepowered.asm.mixin.Mixin;

/** Around the chat event: what the other mods send to everyone meanwhile follows the proximity chat. */
@Mixin(value = CommonHooks.class, remap = false)
public abstract class MixinChatHooks {

    @WrapMethod(method = "onServerChatSubmittedEvent")
    private static Component rpessentials$proximity(ServerPlayer player, String plain, Component decorated, Operation<Component> original) {
        ProximityScope.begin(player, plain);
        Component text = null;
        try {
            text = original.call(player, plain, decorated);
            return text;
        } finally {
            ProximityScope.end(text == null); // null: a mod canceled the message
        }
    }
}
