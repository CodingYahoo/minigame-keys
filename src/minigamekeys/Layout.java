package minigamekeys;

import java.util.*;
import java.util.function.Function;

/** Which key does what in one game. An action without a key of its own follows Minecraft's own setting. */
final class Layout {
    static final String NONE = "key.keyboard.unknown";
    private final List<Act> acts;
    private final Map<String, String> own;
    private final Function<Act, String> usual;

    /** own: the changed keys by the id of the action. It is written to, so whoever keeps it sees every change. */
    Layout(List<Act> acts, Map<String, String> own, Function<Act, String> usual) { this.acts = acts; this.own = own; this.usual = usual; }

    boolean empty() { return own.isEmpty(); }

    boolean changed(Act a) { return own.containsKey(a.id()); }

    String key(Act a) {
        String k = own.get(a.id());
        return k != null ? k : usual.apply(a);
    }

    List<Act> on(String key) {
        List<Act> l = new ArrayList<>(1);
        if (!key.equals(NONE)) for (Act a : acts) if (key.equals(key(a))) l.add(a);
        return l;
    }

    /** Puts an action on a key. Whatever was there gets the old key of this action. */
    void set(Act a, String key) {
        String old = key(a);
        if (old.equals(key)) return;
        List<Act> had = on(key);
        put(a, key);
        for (Act b : had) { put(b, old); old = NONE; }
    }

    private void put(Act a, String key) { if (key.equals(usual.apply(a))) own.remove(a.id()); else own.put(a.id(), key); }

    void clear() { own.clear(); }

    /** At most three letters, for the small boxes on the screen. */
    static String brief(String key, String name) {
        if (key.equals(NONE)) return "-";
        if (key.startsWith("key.mouse.")) return switch (key.substring(10)) { case "left" -> "M1"; case "right" -> "M2"; case "middle" -> "M3"; default -> "M" + key.substring(10); };
        String k = key.startsWith("key.keyboard.") ? key.substring(13) : key;
        if (k.startsWith("keypad.")) { String r = k.substring(7); return "N" + (r.length() == 1 ? r : ""); }
        String[] parts = k.split("\\.");
        if (parts.length == 2 && (parts[0].equals("left") || parts[0].equals("right"))) return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        String s = switch (k) { case "space" -> "SP"; case "tab" -> "TB"; case "caps.lock" -> "CL"; case "enter" -> "EN"; case "backspace" -> "BS"; case "up", "down", "left", "right" -> k.substring(0, 2); default -> plain(name, 3); };
        return s.toUpperCase(Locale.ROOT);
    }

    static String plain(String name, int most) {
        StringBuilder b = new StringBuilder();
        for (char c : name.toCharArray()) if (c >= ' ' && c < 127 && b.length() < most) b.append(c);
        String s = b.toString().trim();
        return s.isEmpty() ? "?" : s;
    }
}
