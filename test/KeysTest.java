package minigamekeys;

import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/** Everything that works without the game: swapping keys, what a server says about a game, and the file with the keys. */
public final class KeysTest {
    static int passed, failed;

    static void check(String name, boolean ok, Object got) { if (ok) passed++; else if (failed++ < 10) System.out.println("FAIL " + name + " -> " + got); }

    static final Map<String, String> USUAL = new HashMap<>();
    static String usual(Act a) { return a.base() == null ? Layout.NONE : USUAL.getOrDefault(a.base(), Layout.NONE); }
    static Act act(List<Act> l, String id) { return l.stream().filter(a -> a.id().equals(id)).findFirst().orElseThrow(); }

    public static void main(String[] args) throws Exception {
        for (int i = 1; i < 10; i++) USUAL.put("key.hotbar." + i, "key.keyboard." + i);
        USUAL.putAll(Map.of("key.drop", "key.keyboard.q", "key.swapOffhand", "key.keyboard.f", "key.pickItem", "key.mouse.middle", "key.attack", "key.mouse.left", "key.use", "key.mouse.right", "key.inventory", "key.keyboard.e", "key.playerlist", "key.keyboard.tab"));
        USUAL.putAll(Map.of("key.forward", "key.keyboard.w", "key.back", "key.keyboard.s", "key.left", "key.keyboard.a", "key.right", "key.keyboard.d", "key.jump", "key.keyboard.space", "key.sneak", "key.keyboard.left.shift", "key.sprint", "key.keyboard.left.control"));

        List<Act> s = Game.siegeActs();
        check("Siege has its 24 actions in the old order", s.stream().map(Act::id).collect(Collectors.joining(" ")).equals("PRIMARY SIDEARM GADGET ABILITY DEVICE KNIFE HANDS MENU LAST RELOAD QUICK PING PRONE THROW FIRE AIM FORWARD BACK LEFT RIGHT JUMP SNEAK SPRINT LIST"), s);
        check("three of them are told in words", s.stream().filter(a -> a.word() != null).map(a -> a.id() + "=" + a.word()).toList().equals(List.of("DEVICE=drone", "PRONE=prone", "THROW=throw")), s);
        Map<String, String> own = new TreeMap<>();
        Layout l = new Layout(s, own, KeysTest::usual);
        Act gadget = act(s, "GADGET"), reload = act(s, "RELOAD");
        check("nothing changed at first", l.empty() && l.on("key.keyboard.3").equals(List.of(gadget)), own);
        l.set(gadget, "key.keyboard.g");
        check("a free key", l.on("key.keyboard.g").equals(List.of(gadget)) && l.on("key.keyboard.3").isEmpty(), own);
        l.set(reload, "key.keyboard.g");
        check("a taken key swaps", l.key(gadget).equals("key.keyboard.q") && l.key(reload).equals("key.keyboard.g"), own);
        l.set(reload, "key.keyboard.q"); l.set(gadget, "key.keyboard.3");
        check("back where it was", l.empty(), own);
        l.set(act(s, "PRONE"), "key.keyboard.r"); l.set(act(s, "THROW"), "key.keyboard.4");
        check("an action without a key takes one away", l.key(act(s, "ABILITY")).equals(Layout.NONE) && l.on(Layout.NONE).isEmpty(), own);
        Random r = new Random(2);
        List<String> keys = new ArrayList<>(USUAL.values()); for (char c = 'a'; c <= 'z'; c++) keys.add("key.keyboard." + c); for (int i = 4; i < 9; i++) keys.add("key.mouse." + i);
        for (int i = 0; i < 20000; i++) {
            Act a = s.get(r.nextInt(s.size())); String k = keys.get(r.nextInt(keys.size()));
            l.set(a, k);
            Map<String, Integer> n = new HashMap<>(); for (Act b : s) n.merge(l.key(b), 1, Integer::sum); n.remove(Layout.NONE);
            check("one action per key " + i, l.key(a).equals(k) && n.values().stream().allMatch(v -> v == 1), own);
        }
        l.clear();
        check("cleared", l.empty() && own.isEmpty(), own);

        Map<String, Map<String, String>> all = new HashMap<>();
        Game g = Game.read("{\"id\":\"imposter\",\"title\":\"Imposter\",\"acts\":[[\"Use, report\",\"key.swapOffhand\"],[\"Vent\",\"key.sneak\"],[\"Crash\",\"key.debug.crash\"],[\"Twice\",\"key.sneak\"]]}", id -> all.computeIfAbsent(id, x -> new TreeMap<>()), KeysTest::usual);
        check("a game from the server", g != null && g.title.equals("Imposter") && g.acts.size() == 2 && g.acts.get(1).id().equals("sneak"), g == null ? null : g.acts);
        g.keys.set(g.acts.get(1), "key.mouse.4");
        check("its keys are its own", all.get("imposter").equals(Map.of("sneak", "key.mouse.4")) && own.isEmpty(), all);
        for (String bad : new String[]{"", "[]", "{}", "{\"id\":\"breachline\",\"title\":\"x\",\"acts\":[[\"a\",\"key.use\"]]}", "{\"id\":\"../x\",\"title\":\"x\",\"acts\":[[\"a\",\"key.use\"]]}", "{\"id\":\"x\",\"title\":\"x\",\"acts\":[]}", "{\"id\":\"x\",\"title\":\"x\",\"acts\":[[\"a\"]]}"})
            check("nonsense is ignored: " + bad, Game.read(bad, id -> new TreeMap<>(), KeysTest::usual) == null, bad);

        Path d = Files.createTempDirectory("keys-test"), f = d.resolve("minigame-keys.properties"), old = d.resolve("siege-keys.properties");
        try {
            Files.writeString(old, "#Keys that only count in Siege\nPRONE=key.keyboard.r\nGADGET=key.mouse.5\nPING=nonsense\n");
            Store a = new Store(f, old, k -> !k.contains("bad"));
            check("the keys from version 1 are taken over", a.keys("breachline").equals(Map.of("PRONE", "key.keyboard.r", "GADGET", "key.mouse.5")), a.keys("breachline"));
            a.keys("imposter").put("hotbar.1", "key.keyboard.x"); a.keys("tntrun").put("jump", "key.bad"); a.seen.add("imposter"); a.always = true; a.save();
            Store b = new Store(f, old, k -> !k.contains("bad"));
            check("saved and loaded", b.keys("breachline").equals(a.keys("breachline")) && b.keys("imposter").equals(Map.of("hotbar.1", "key.keyboard.x")) && b.seen.equals(Set.of("imposter")) && b.always, b.keys("imposter"));
            check("a key that doesn't exist is left out", b.keys("tntrun").isEmpty(), b.keys("tntrun"));
            b.keys("breachline").clear(); b.save();
            check("the old file doesn't come back", new Store(f, old, k -> true).keys("breachline").isEmpty(), "");
            check("the old file is untouched", Files.readString(old).contains("PING=nonsense"), "");
        } finally { try (Stream<Path> q = Files.list(d)) { for (Path p : q.toList()) Files.delete(p); } Files.delete(d); }

        for (String[] t : new String[][]{{"key.keyboard.g", "G", "G"}, {"key.mouse.4", "Button 4", "M4"}, {"key.mouse.left", "Left Button", "M1"}, {"key.keyboard.left.alt", "Left Alt", "LA"}, {"key.keyboard.f10", "F10", "F10"}, {"key.keyboard.caps.lock", "Caps Lock", "CL"}, {"key.keyboard.keypad.5", "Keypad 5", "N5"}, {"key.keyboard.unknown", "Not Bound", "-"}, {"key.keyboard.semicolon", ";", ";"}, {"key.keyboard.world.1", "\u00f6", "?"}})
            check("short name of " + t[0], Layout.brief(t[0], t[1]).equals(t[2]), Layout.brief(t[0], t[1]));
        System.out.println(passed + " ok, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
