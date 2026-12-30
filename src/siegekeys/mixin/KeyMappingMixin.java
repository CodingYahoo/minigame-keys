package siegekeys.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import siegekeys.Keys;

import java.util.function.Supplier;

@Mixin(KeyMapping.class)
abstract class KeyMappingMixin {
    @Inject(method = "set", at = @At("HEAD"), cancellable = true)
    private static void siegekeys$set(InputConstants.Key key, boolean down, CallbackInfo c) { if (Keys.set(key, down)) c.cancel(); }

    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void siegekeys$click(InputConstants.Key key, CallbackInfo c) { if (Keys.click(key)) c.cancel(); }

    @Inject(method = "setAll", at = @At("TAIL"))
    private static void siegekeys$held(CallbackInfo c) { Keys.held(); }

    @Inject(method = "createNameSupplier", at = @At("RETURN"), cancellable = true)
    private static void siegekeys$name(String name, CallbackInfoReturnable<Supplier<Component>> c) {
        Supplier<Component> usual = c.getReturnValue();
        c.setReturnValue(() -> { Component own = Keys.shown(name); return own != null ? own : usual.get(); });
    }
}
