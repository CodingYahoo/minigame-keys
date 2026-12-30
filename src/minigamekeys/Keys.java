package minigamekeys;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.resources.Identifier;
import minigamekeys.mixin.KeyAccess;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

/**
 * Keys that only count in one minigame. Minecraft's own settings are never changed; while playing, a press is only passed on to another action.
 *
 * The server says when, in cookies. "breachline:keys" is Siege's line, one byte: 0 not in Siege, 1 in its lobby, 2 playing, 3 open the menu.
 * "minigames:keys" is for all other games. First byte: 0 in no game; 1 still in the game named after the flags; 2 now in the game described after the flags;
 * 3 open the menu. Second byte, the flags: 1 if the player is waiting for a round, so that the menu may open by itself.
 */
public final class Keys {
    static final int VERSION = 2;
    private static final Identifier SIEGE = Identifier.fromNamespaceAndPath("breachline", "keys"), LINE = Identifier.fromNamespaceAndPath("minigames", "keys");
    private static final long SILENCE = 15_000, SETTLE = 3_000;
    static final Store STORE;
    private static ClientCommonPacketListenerImpl server;
    private static Game game;
    /** Whether the keys count now, or the player only waits in Siege's lobby. */
    private static boolean plays;
    private static long heard, came;
    private static boolean told, popped;

    static {
        Path d = FabricLoader.getInstance().getConfigDir();
        STORE = new Store(d.resolve("minigame-keys.properties"), d.resolve("siege-keys.properties"), Keys::real);
    }

    private Keys() {}

    private static boolean real(String key) { try { InputConstants.getKey(key); return true; } catch (IllegalArgumentException e) { return false; } }

    private static KeyMapping target(Act a) { return a.base() == null ? null : KeyAccess.minigamekeys$all().get(a.base()); }

    private static String usual(Act a) {
        KeyMapping k = target(a);
        return k == null ? Layout.NONE : k.saveString();
    }

    /** Only true while the server keeps saying that this player is in the game. */
    private static boolean active() {
        return game != null && plays && !game.keys.empty() && server != null && server == Minecraft.getInstance().getConnection() && System.currentTimeMillis() - heard < SILENCE;
    }

    public static void hear(ClientCommonPacketListenerImpl from, Identifier line, byte[] said) {
        boolean siege = line.equals(SIEGE);
        if (!siege && !line.equals(LINE) || said.length == 0 || siege && (said.length != 1 || said[0] < 0 || said[0] > 3)) return;
        boolean was = active();
        if (server != from) { server = from; enter(null); }
        if (siege) siege(said[0]); else other(said);
        if (active() != was) refresh();
    }

    private static void enter(Game g) {
        game = g; plays = false; told = false; popped = false;
        came = heard = System.currentTimeMillis();
    }

    private static void siege(int now) {
        boolean in = game != null && game.siege();
        if (now == 0) { if (in) enter(null); return; }
        if (!in) enter(new Game(Game.SIEGE, "Siege", Game.siegeActs(), STORE.keys(Game.SIEGE), Keys::usual));
        heard = System.currentTimeMillis();
        if (now == 3) { menu(); return; }
        plays = now == 2;
        if (!told) { told = true; tell(); }
        if (now == 1 && STORE.always) pop();
    }

    private static void other(byte[] said) {
        if (said[0] == 0) { if (game != null && !game.siege()) enter(null); return; }
        if (said[0] == 3) { if (game != null && !game.siege()) menu(); return; }
        if (said.length < 3 || said[0] != 1 && said[0] != 2) return;
        String text = new String(said, 2, said.length - 2, StandardCharsets.UTF_8);
        if (said[0] == 2) {
            Game g = Game.read(text, STORE::keys, Keys::usual);
            if (g == null) return;
            if (game == null || !game.id.equals(g.id)) enter(g); else game = g;
            plays = true;
            tell();
        } else if (game == null || !game.id.equals(text)) { answer("lost", true); return; }
        heard = System.currentTimeMillis();
        if ((said[1] & 1) != 0 && wants()) pop();
    }

    /** Whether the menu is still to open by itself. */
    private static boolean wants() { return !popped && (STORE.always || !STORE.seen.contains(game.id)); }

    /** Opens the menu by itself, once the player has arrived and nothing else is on the screen. */
    private static void pop() {
        Minecraft m = Minecraft.getInstance();
        if (popped || m.gui.screen() != null || m.level == null || System.currentTimeMillis() - came < SETTLE) return;
        menu();
    }

    private static void menu() {
        popped = true;
        if (STORE.seen.add(game.id)) STORE.save();
        Minecraft.getInstance().gui.setScreen(new KeysScreen(game));
        if (!game.siege()) tell();
    }

    private static void refresh() {
        KeyMapping.releaseAll();
        if (Minecraft.getInstance().gui.screen() == null) KeyMapping.setAll();
    }

    /** Siege shows the names of the keys on its screen, so it is told them. The other games only hear that the mod is there. */
    static void tell() {
        if (game == null) return;
        if (!game.siege()) { answer("wants", wants()); return; }
        CompoundTag t = new CompoundTag();
        t.putInt("version", VERSION);
        for (Act a : game.acts) if (a.base() != null || game.keys.changed(a)) {
            String k = game.keys.key(a);
            t.putString(a.id(), Layout.brief(k, name(k)) + "|" + Layout.plain(name(k), 16));
        }
        send(SIEGE, Optional.of(t));
    }

    private static void answer(String what, boolean yes) {
        CompoundTag t = new CompoundTag();
        t.putInt("version", VERSION);
        t.putBoolean(what, yes);
        send(LINE, Optional.of(t));
    }

    private static void send(Identifier line, Optional<net.minecraft.nbt.Tag> t) {
        if (server != null && server == Minecraft.getInstance().getConnection()) server.send(new ServerboundCustomClickActionPacket(line, t));
    }

    static String name(String key) { return real(key) ? InputConstants.getKey(key).getDisplayName().getString() : "?"; }

    /** What a text of the server that names one of Minecraft's keys should say instead, or null. The games' hints name the player's own keys that way. */
    public static Component shown(String base) {
        if (!active()) return null;
        for (Act a : game.acts) if (base.equals(a.base()) && game.keys.changed(a)) return InputConstants.getKey(game.keys.key(a)).getDisplayName();
        return null;
    }

    private static boolean ours(KeyMapping k) {
        for (Act a : game.acts) if (target(a) == k) return true;
        return false;
    }

    private static void click(KeyMapping k) { KeyAccess q = (KeyAccess) k; q.minigamekeys$clicks(q.minigamekeys$clicks() + 1); }

    /** A key went down or up. Returns true if Minecraft must not deal with it any more. */
    public static boolean set(InputConstants.Key key, boolean down) { return active() && pass(key, down, false); }

    /** The same press again, as something to count. */
    public static boolean click(InputConstants.Key key) { return active() && pass(key, true, true); }

    private static boolean pass(InputConstants.Key key, boolean down, boolean count) {
        List<Act> l = game.keys.on(key.getName());
        for (Act a : l) {
            KeyMapping k = target(a);
            if (a.word() != null) { if (count) send(Identifier.fromNamespaceAndPath("breachline", a.word()), Optional.empty()); }
            else if (k != null) { if (count) click(k); else k.setDown(down); }
        }
        if (!l.isEmpty()) return true;
        boolean taken = false;
        for (Act a : game.acts) { KeyMapping k = target(a); taken |= k != null && k.matches(key); }
        if (!taken) return false;
        for (KeyMapping k : KeyAccess.minigamekeys$all().values()) if (k.matches(key) && !ours(k)) { if (count) click(k); else k.setDown(down); }
        return true;
    }

    /** After a menu closes, Minecraft looks up which keys are held. Do the same for the changed ones. */
    public static void held() {
        if (!active()) return;
        Options o = Minecraft.getInstance().options;
        for (Act a : game.acts) {
            KeyMapping k = target(a);
            if (k == null || !game.keys.changed(a) || k == o.keyShift && o.toggleCrouch().get() || k == o.keySprint && o.toggleSprint().get()) continue;
            InputConstants.Key on = InputConstants.getKey(game.keys.key(a));
            k.setDown(on.getType() == InputConstants.Type.KEYBOARD && !on.equals(InputConstants.UNKNOWN) && InputConstants.isKeyDown(on.getValue()));
        }
    }

    /** Changes something about the keys, and has it count at once. */
    static void change(Runnable what) {
        boolean on = active();
        what.run();
        STORE.save();
        if (game != null && game.siege()) tell();
        if (on || active()) refresh();
    }
}
