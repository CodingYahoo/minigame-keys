package siegekeys;

import java.util.*;

public final class LayoutTest {
    static int passed, failed;

    static void check(String name, boolean ok, Object got) { if (ok) passed++; else if (failed++ < 10) System.out.println("FAIL " + name + " -> " + got); }

    public static void main(String[] args) {
        Map<Act, String> usual = new EnumMap<>(Act.class);
        for (int i = 0; i < 9; i++) usual.put(Act.values()[i], "key.keyboard." + (i + 1));
        usual.put(Act.RELOAD, "key.keyboard.q"); usual.put(Act.QUICK, "key.keyboard.f"); usual.put(Act.PING, "key.mouse.middle"); usual.put(Act.PRONE, Layout.NONE); usual.put(Act.THROW, Layout.NONE);
        usual.put(Act.FIRE, "key.mouse.left"); usual.put(Act.AIM, "key.mouse.right"); usual.put(Act.FORWARD, "key.keyboard.w"); usual.put(Act.BACK, "key.keyboard.s"); usual.put(Act.LEFT, "key.keyboard.a"); usual.put(Act.RIGHT, "key.keyboard.d");
        usual.put(Act.JUMP, "key.keyboard.space"); usual.put(Act.SNEAK, "key.keyboard.left.shift"); usual.put(Act.SPRINT, "key.keyboard.left.control"); usual.put(Act.LIST, "key.keyboard.tab");
        Layout l = new Layout(usual::get);
        check("nothing changed at first", l.empty() && l.acts("key.keyboard.3").equals(List.of(Act.GADGET)), l.write());
        l.set(Act.GADGET, "key.keyboard.g");
        check("a free key", l.acts("key.keyboard.g").equals(List.of(Act.GADGET)) && l.acts("key.keyboard.3").isEmpty(), l.write());
        l.set(Act.RELOAD, "key.keyboard.g");
        check("a taken key swaps", l.key(Act.GADGET).equals("key.keyboard.q") && l.key(Act.RELOAD).equals("key.keyboard.g"), l.write());
        l.set(Act.RELOAD, "key.keyboard.q"); l.set(Act.GADGET, "key.keyboard.3");
        check("back where it was", l.empty(), l.write());
        l.set(Act.PRONE, "key.keyboard.r");
        l.set(Act.THROW, "key.keyboard.4");
        check("an action without a key takes one away", l.key(Act.ABILITY).equals(Layout.NONE) && l.acts(Layout.NONE).isEmpty(), l.write());
        Random r = new Random(2);
        List<String> keys = new ArrayList<>(usual.values()); for (char c = 'a'; c <= 'z'; c++) keys.add("key.keyboard." + c); for (int i = 4; i < 9; i++) keys.add("key.mouse." + i);
        for (int i = 0; i < 20000; i++) {
            Act a = Act.values()[r.nextInt(Act.values().length)]; String k = keys.get(r.nextInt(keys.size())); if (k.equals(Layout.NONE)) continue;
            l.set(a, k);
            Map<String, Integer> n = new HashMap<>(); for (Act b : Act.values()) n.merge(l.key(b), 1, Integer::sum); n.remove(Layout.NONE);
            check("one action per key " + i, l.key(a).equals(k) && n.values().stream().allMatch(v -> v == 1), l.write());
            Layout o = new Layout(usual::get); o.read(l.write());
            if (i % 50 == 0) check("saved and loaded", o.write().equals(l.write()), o.write());
        }
        l.clear();
        check("cleared", l.empty(), l.write());
        for (String[] t : new String[][]{{"key.keyboard.g", "G", "G"}, {"key.mouse.4", "Button 4", "M4"}, {"key.mouse.left", "Left Button", "M1"}, {"key.keyboard.left.alt", "Left Alt", "LA"}, {"key.keyboard.f10", "F10", "F10"}, {"key.keyboard.caps.lock", "Caps Lock", "CL"}, {"key.keyboard.keypad.5", "Keypad 5", "N5"}, {"key.keyboard.unknown", "Not Bound", "-"}, {"key.keyboard.semicolon", ";", ";"}, {"key.keyboard.world.1", "\u00f6", "?"}})
            check("short name of " + t[0], Layout.brief(t[0], t[1]).equals(t[2]), Layout.brief(t[0], t[1]));
        System.out.println(passed + " ok, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
