package siegekeys.mixin;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.common.ClientboundStoreCookiePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import siegekeys.SiegeKeys;

@Mixin(ClientCommonPacketListenerImpl.class)
abstract class CookieMixin {
    @Inject(method = "handleStoreCookie", at = @At("TAIL"))
    private void siegekeys$hear(ClientboundStoreCookiePacket p, CallbackInfo c) { SiegeKeys.hear((ClientCommonPacketListenerImpl) (Object) this, p.key(), p.payload()); }
}
