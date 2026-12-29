package siegekeys;

import java.util.*;
import java.util.function.Function;

/** Which key does what in Siege. An action without a key of its own follows Minecraft's own setting. */
final class Layout {
    static final String NONE = "key.keyboard.unknown";
    private final Map<Act, String> own = new EnumMap<>(Act.class);
    private final Function<Act, String> usual;

    Layout(Function<Act, String> usual) { this.usual = usual; }

    boolean empty() { return own.isEmpty(); }

    boolean changed(Act a) { return own.containsKey(a); }

    String key(Act a) {
        String k = own.get(a);
        return k != null ? k : usual.apply(a);
    }

    List<Act> acts(String key) {
        List<Act> l = new ArrayList<>(1);
        if (!key.equals(NONE)) for (Act a : Act.values()) if (key.equals(key(a))) l.add(a);
        return l;
    }

    /** Puts an action on a key. Whatever was there gets the old key of this action. */
    void set(Act a, String key) {
        String old = key(a);
        if (old.equals(key)) return;
        List<Act> had = acts(key);
        put(a, key);
        for (Act b : had) { put(b, old); old = NONE; }
    }

    private void put(Act a, String key) { if (key.equals(usual.apply(a))) own.remove(a); else own.put(a, key); }

    void clear() { own.clear(); }

    void read(Properties p) {
        own.clear();
        for (Act a : Act.values()) {
            String k = p.getProperty(a.name());
            if (k != null && k.startsWith("key.")) own.put(a, k);
        }
    }

    Properties write() {
        Properties p = new Properties();
        own.forEach((a, k) -> p.setProperty(a.name(), k));
        return p;
    }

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
