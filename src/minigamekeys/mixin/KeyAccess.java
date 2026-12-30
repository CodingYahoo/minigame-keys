package minigamekeys.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(KeyMapping.class)
public interface KeyAccess {
    @Accessor("ALL") static Map<String, KeyMapping> minigamekeys$all() { throw new AssertionError(); }

    @Accessor("clickCount") int minigamekeys$clicks();

    @Accessor("clickCount") void minigamekeys$clicks(int n);
}
