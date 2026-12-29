package siegekeys;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.resources.Identifier;
import siegekeys.mixin.KeyAccess;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Keys that only count in Siege. The server says when: 0 not in Siege, 1 in its lobby, 2 playing, 3 open the menu.
 * Minecraft's own settings are never changed; while playing, a press is only passed on to another action.
 */
public final class SiegeKeys {
    static final int VERSION = 1;
    private static final Identifier LINE = Identifier.fromNamespaceAndPath("breachline", "keys");
    private static final long SILENCE = 15_000;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("siege-keys.properties");
    static final Layout LAYOUT = new Layout(SiegeKeys::usual);
    private static ClientCommonPacketListenerImpl server;
    private static int mode;
    private static long heard;
    private static boolean told;

    static { load(); }

    private SiegeKeys() {}

    private static KeyMapping target(Act a) {
        Options o = Minecraft.getInstance().options;
        return switch (a) {
            case PRIMARY, SIDEARM, GADGET, ABILITY, DEVICE, KNIFE, HANDS, MENU, LAST -> o.keyHotbarSlots[a.ordinal()];
            case RELOAD -> o.keyDrop;
            case QUICK -> o.keySwapOffhand;
            case PING -> o.keyPickItem;
            case PRONE, THROW -> null;
            case FIRE -> o.keyAttack;
            case AIM -> o.keyUse;
            case FORWARD -> o.keyUp;
            case BACK -> o.keyDown;
            case LEFT -> o.keyLeft;
            case RIGHT -> o.keyRight;
            case JUMP -> o.keyJump;
            case SNEAK -> o.keyShift;
            case SPRINT -> o.keySprint;
            case LIST -> o.keyPlayerList;
        };
    }

    /** What the server is told instead of a key press, for actions that no Minecraft key stands for. */
    private static String word(Act a) { return switch (a) { case PRONE -> "prone"; case THROW -> "throw"; case DEVICE -> "drone"; default -> null; }; }

    private static String usual(Act a) {
        KeyMapping k = target(a);
        return k == null ? Layout.NONE : k.saveString();
    }

    /** Only true while the server keeps saying that this player is playing Siege. */
    private static boolean active() {
        return mode == 2 && !LAYOUT.empty() && server != null && server == Minecraft.getInstance().getConnection() && System.currentTimeMillis() - heard < SILENCE;
    }

    public static void hear(ClientCommonPacketListenerImpl from, Identifier key, byte[] said) {
        if (!key.equals(LINE) || said.length != 1) return;
        int now = said[0];
        if (now < 0 || now > 3) return;
        boolean was = active();
        if (server != from) { server = from; mode = 0; told = false; }
        heard = System.currentTimeMillis();
        if (now == 3) { Minecraft.getInstance().gui.setScreen(new KeysScreen()); return; }
        mode = now;
        if (now == 0) told = false; else if (!told) { told = true; tell(); }
        if (active() != was) refresh();
    }

    private static void refresh() {
        KeyMapping.releaseAll();
        if (Minecraft.getInstance().gui.screen() == null) KeyMapping.setAll();
    }

    static void tell() {
        if (server == null || server != Minecraft.getInstance().getConnection()) return;
        CompoundTag t = new CompoundTag();
        t.putInt("version", VERSION);
        for (Act a : Act.values()) if (target(a) != null || LAYOUT.changed(a)) {
            String k = LAYOUT.key(a);
            t.putString(a.name(), Layout.brief(k, name(k)) + "|" + Layout.plain(name(k), 16));
        }
        server.send(new ServerboundCustomClickActionPacket(LINE, Optional.of(t)));
    }

    static String name(String key) {
        try { return InputConstants.getKey(key).getDisplayName().getString(); } catch (IllegalArgumentException e) { return "?"; }
    }

    private static boolean ours(KeyMapping k) {
        for (Act a : Act.values()) if (target(a) == k) return true;
        return false;
    }

    private static void click(KeyMapping k) { KeyAccess q = (KeyAccess) k; q.siegekeys$clicks(q.siegekeys$clicks() + 1); }

    /** A key went down or up. Returns true if Minecraft must not deal with it any more. */
    public static boolean set(InputConstants.Key key, boolean down) { return active() && pass(key, down, false); }

    /** The same press again, as something to count. */
    public static boolean click(InputConstants.Key key) { return active() && pass(key, true, true); }

    private static boolean pass(InputConstants.Key key, boolean down, boolean count) {
        List<Act> l = LAYOUT.acts(key.getName());
        for (Act a : l) {
            KeyMapping k = target(a);
            String word = word(a);
            if (word != null) { if (count) server.send(new ServerboundCustomClickActionPacket(Identifier.fromNamespaceAndPath("breachline", word), Optional.empty())); }
            else if (count) click(k); else k.setDown(down);
        }
        if (!l.isEmpty()) return true;
        boolean taken = false;
        for (Act a : Act.values()) { KeyMapping k = target(a); taken |= k != null && k.matches(key); }
        if (!taken) return false;
        for (KeyMapping k : KeyAccess.siegekeys$all().values()) if (k.matches(key) && !ours(k)) { if (count) click(k); else k.setDown(down); }
        return true;
    }

    /** After a menu closes, Minecraft looks up which keys are held. Do the same for the changed ones. */
    public static void held() {
        if (!active()) return;
        Options o = Minecraft.getInstance().options;
        for (Act a : Act.values()) {
            KeyMapping k = target(a);
            if (k == null || !LAYOUT.changed(a) || a == Act.SNEAK && o.toggleCrouch().get() || a == Act.SPRINT && o.toggleSprint().get()) continue;
            InputConstants.Key on = InputConstants.getKey(LAYOUT.key(a));
            k.setDown(on.getType() == InputConstants.Type.KEYBOARD && !on.equals(InputConstants.UNKNOWN) && InputConstants.isKeyDown(on.getValue()));
        }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) { p.load(r); } catch (IOException | IllegalArgumentException e) { return; }
        for (String k : List.copyOf(p.stringPropertyNames())) try { InputConstants.getKey(p.getProperty(k)); } catch (IllegalArgumentException e) { p.remove(k); }
        LAYOUT.read(p);
    }

    static void save() {
        boolean on = active();
        try (Writer w = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) { LAYOUT.write().store(w, "Keys that only count in Siege"); } catch (IOException e) { System.err.println("[Siege Keys] Couldn't save the keys: " + e); }
        tell();
        if (on || active()) refresh();
    }
}
