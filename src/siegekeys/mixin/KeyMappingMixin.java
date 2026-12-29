package siegekeys.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import siegekeys.SiegeKeys;

@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
    @Inject(method = "set", at = @At("HEAD"), cancellable = true)
    private static void siegekeys$set(InputConstants.Key key, boolean down, CallbackInfo c) { if (SiegeKeys.set(key, down)) c.cancel(); }

    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void siegekeys$click(InputConstants.Key key, CallbackInfo c) { if (SiegeKeys.click(key)) c.cancel(); }

    @Inject(method = "setAll", at = @At("TAIL"))
    private static void siegekeys$held(CallbackInfo c) { SiegeKeys.held(); }
}
