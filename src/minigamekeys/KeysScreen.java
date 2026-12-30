package minigamekeys;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.*;

final class KeysScreen extends Screen {
    private static final int HIGH = 20, STEP = 22;
    private final Game game;
    private Act waiting;

    KeysScreen(Game game) { super(Component.literal(game.title + " keys")); this.game = game; }

    @Override protected void init() {
        int n = game.acts.size(), fit = Math.max(1, (height - 34 - 32) / STEP), columns = Math.max(3, (n + fit - 1) / fit), rows = (n + columns - 1) / columns;
        int wide = Math.min(170, (width - 16) / columns - 4), left = (width - columns * (wide + 4) + 4) / 2, top = Math.max(34, (height - rows * STEP - 30) / 2);
        line(title.copy().withStyle(ChatFormatting.BOLD), top - 26);
        line(waiting == null ? Component.literal("They only count in " + game.title + ". Minecraft's own keys stay as they are.").withStyle(ChatFormatting.GRAY) : Component.literal("Press any key or mouse button. Escape: leave it as it is.").withStyle(ChatFormatting.YELLOW), top - 14);
        for (int i = 0; i < n; i++) {
            Act a = game.acts.get(i);
            addRenderableWidget(Button.builder(label(a), b -> { waiting = a; rebuildWidgets(); }).bounds(left + i / rows * (wide + 4), top + i % rows * STEP, wide, HIGH).build());
        }
        int y = top + rows * STEP + 6, w = Math.min(150, (width - 16) / 3 - 4), x = width / 2 - w * 3 / 2 - 4;
        addRenderableWidget(Button.builder(Component.literal("Back to Minecraft's keys"), b -> { Keys.change(game.keys::clear); waiting = null; rebuildWidgets(); }).bounds(x, y, w, HIGH).build());
        addRenderableWidget(Button.builder(Component.literal("Opens: " + (Keys.STORE.always ? "every time" : "first time")), b -> { Keys.change(() -> Keys.STORE.always = !Keys.STORE.always); rebuildWidgets(); }).tooltip(Tooltip.create(Component.literal("Whether this menu opens by itself every time you come into a game's lobby, or only the first time in each game."))).bounds(x + w + 4, y, w, HIGH).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(x + 2 * w + 8, y, w, HIGH).build());
    }

    private void line(Component text, int y) {
        StringWidget w = new StringWidget(text, font);
        w.setPosition((width - font.width(text)) / 2, y);
        addRenderableWidget(w);
    }

    private Component label(Act a) {
        String k = game.keys.key(a);
        MutableComponent key = a == waiting ? Component.literal("> ? <").withStyle(ChatFormatting.YELLOW) : k.equals(Layout.NONE) ? Component.literal(a.without()).withStyle(a.base() == null ? ChatFormatting.GRAY : ChatFormatting.RED) : Component.literal(Keys.name(k)).withStyle(game.keys.changed(a) ? ChatFormatting.GREEN : ChatFormatting.WHITE);
        return Component.literal(a.title() + ": ").append(key);
    }

    private void choose(InputConstants.Key key) {
        Act a = waiting;
        waiting = null;
        Keys.change(() -> game.keys.set(a, key.getName()));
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
