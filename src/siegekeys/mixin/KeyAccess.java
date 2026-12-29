package siegekeys.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(KeyMapping.class)
public interface KeyAccess {
    @Accessor("ALL") static Map<String, KeyMapping> siegekeys$all() { throw new AssertionError(); }

    @Accessor("clickCount") int siegekeys$clicks();

    @Accessor("clickCount") void siegekeys$clicks(int n);
}
