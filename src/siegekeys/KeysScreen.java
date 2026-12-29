package siegekeys;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.*;

final class KeysScreen extends Screen {
    private static final int COLUMNS = 3, HIGH = 20, STEP = 22;
    private Act waiting;

    KeysScreen() { super(Component.literal("Siege keys")); }

    @Override protected void init() {
        int rows = (Act.values().length + COLUMNS - 1) / COLUMNS, wide = Math.min(170, (width - 16) / COLUMNS - 4), left = (width - COLUMNS * (wide + 4) + 4) / 2, top = Math.max(34, (height - rows * STEP - 30) / 2);
        for (Component line : new Component[]{Component.literal("Siege keys").withStyle(ChatFormatting.BOLD), Component.literal(waiting == null ? "They only count while you play Siege. Minecraft's own keys stay as they are." : "Press any key or mouse button. Escape: leave it as it is.").withStyle(waiting == null ? ChatFormatting.GRAY : ChatFormatting.YELLOW)}) {
            StringWidget w = new StringWidget(line, font);
            w.setPosition((width - font.width(line)) / 2, top - (line.getStyle().isBold() ? 26 : 14));
            addRenderableWidget(w);
        }
        for (Act a : Act.values()) {
            int i = a.ordinal();
            addRenderableWidget(Button.builder(label(a), b -> { waiting = a; rebuildWidgets(); }).bounds(left + i / rows * (wide + 4), top + i % rows * STEP, wide, HIGH).build());
        }
        int y = top + rows * STEP + 6;
        addRenderableWidget(Button.builder(Component.literal("Back to Minecraft's keys"), b -> { SiegeKeys.LAYOUT.clear(); SiegeKeys.save(); waiting = null; rebuildWidgets(); }).bounds(width / 2 - 154, y, 150, HIGH).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width / 2 + 4, y, 150, HIGH).build());
    }

    private Component label(Act a) {
        String k = SiegeKeys.LAYOUT.key(a);
        MutableComponent key = a == waiting ? Component.literal("> ? <").withStyle(ChatFormatting.YELLOW) : k.equals(Layout.NONE) ? a == Act.PRONE || a == Act.THROW ? Component.literal(a == Act.PRONE ? "crouch twice" : "drone key twice").withStyle(ChatFormatting.GRAY) : Component.literal("no key").withStyle(ChatFormatting.RED) : Component.literal(SiegeKeys.name(k)).withStyle(SiegeKeys.LAYOUT.changed(a) ? ChatFormatting.GREEN : ChatFormatting.WHITE);
        return Component.literal(a.title + ": ").append(key);
    }

    private void choose(InputConstants.Key key) {
        SiegeKeys.LAYOUT.set(waiting, key.getName());
        SiegeKeys.save();
        waiting = null;
        rebuildWidgets();
    }

    @Override public boolean keyPressed(KeyEvent e) {
        if (waiting == null) return super.keyPressed(e);
        if (e.isEscape()) { waiting = null; rebuildWidgets(); } else choose(InputConstants.getKey(e));
        return true;
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (waiting == null) return super.mouseClicked(e, twice);
        choose(InputConstants.Type.MOUSE.getOrCreate(e.button()));
        return true;
    }

    @Override public boolean isPauseScreen() { return false; }
}
