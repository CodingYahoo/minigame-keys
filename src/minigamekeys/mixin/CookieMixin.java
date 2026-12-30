package minigamekeys.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import minigamekeys.Keys;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class CookieMixin {
    @Inject(method = "handleStoreCookie", at = @At("TAIL"))
    private void minigamekeys$hear(ClientboundStoreCookiePacket p, CallbackInfo c) { Keys.hear((ClientCommonPacketListenerImpl) (Object) this, p.key(), p.payload()); }
}
