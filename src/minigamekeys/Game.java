package minigamekeys;

import com.google.gson.*;

import java.util.*;
import java.util.function.Function;

/** One of the server's games: what can be done in it, and on which keys this player has it. */
final class Game {
    static final String SIEGE = "breachline";
    static final int MOST = 40;
    /** The only keys of Minecraft that a server may offer for changing. */
    private static final Set<String> ALLOWED = Set.of("key.attack", "key.use", "key.pickItem", "key.drop", "key.swapOffhand", "key.inventory", "key.playerlist", "key.forward", "key.back", "key.left", "key.right", "key.jump", "key.sneak", "key.sprint",
            "key.hotbar.1", "key.hotbar.2", "key.hotbar.3", "key.hotbar.4", "key.hotbar.5", "key.hotbar.6", "key.hotbar.7", "key.hotbar.8", "key.hotbar.9");

    final String id, title;
    final List<Act> acts;
    final Layout keys;

    Game(String id, String title, List<Act> acts, Map<String, String> own, Function<Act, String> usual) { this.id = id; this.title = title; this.acts = List.copyOf(acts); keys = new Layout(this.acts, own, usual); }

    boolean siege() { return id.equals(SIEGE); }

    static boolean named(String id) { return id.matches("[a-z0-9_]{1,32}"); }

    /** Reads what a server says about a game, for example {"id":"tntrun","title":"TNT Run","acts":[["Jump","key.jump"]]}. Null if it makes no sense. */
    static Game read(String text, Function<String, Map<String, String>> own, Function<Act, String> usual) {
        try {
            JsonObject o = JsonParser.parseString(text).getAsJsonObject();
            String id = o.get("id").getAsString();
            if (!named(id) || id.equals(SIEGE)) return null;
            List<Act> l = new ArrayList<>();
            Set<String> had = new HashSet<>();
            for (JsonElement e : o.getAsJsonArray("acts")) {
                String base = e.getAsJsonArray().get(1).getAsString();
                if (ALLOWED.contains(base) && had.add(base) && l.size() < MOST) l.add(new Act(base.substring(4), clean(e.getAsJsonArray().get(0).getAsString(), 40), base));
            }
            return l.isEmpty() ? null : new Game(id, clean(o.get("title").getAsString(), 40), l, own.apply(id), usual);
        } catch (RuntimeException e) { return null; }
    }

    private static String clean(String s, int most) {
        String t = s.replaceAll("[\\p{Cntrl}\u00a7]", "").trim();
        return t.length() > most ? t.substring(0, most) : t;
    }

    /** Siege's server never says what can be done in it, because it came first. Its ids are what it expects to be told. */
    static List<Act> siegeActs() {
        List<Act> l = new ArrayList<>();
        String[] held = {"PRIMARY", "Primary weapon", "SIDEARM", "Sidearm", "GADGET", "Gadget", "ABILITY", "Operator ability", "DEVICE", "Drone or cameras", "KNIFE", "Knife", "HANDS", "Hammer, hands, defuser", "MENU", "Scoreboard", "LAST", "Switch weapons"};
        for (int i = 0; i < 9; i++) l.add(new Act(held[2 * i], held[2 * i + 1], "key.hotbar." + (i + 1), i == 4 ? "drone" : null, "no key"));
        l.add(new Act("RELOAD", "Reload", "key.drop"));
        l.add(new Act("QUICK", "Quick ability, pick up", "key.swapOffhand"));
        l.add(new Act("PING", "Ping", "key.pickItem"));
        l.add(new Act("PRONE", "Lie down", null, "prone", "crouch twice"));
        l.add(new Act("THROW", "Throw a new drone", null, "throw", "drone key twice"));
        String[] rest = {"FIRE", "Shoot", "key.attack", "AIM", "Aim", "key.use", "FORWARD", "Walk forward", "key.forward", "BACK", "Walk back", "key.back", "LEFT", "Walk left", "key.left", "RIGHT", "Walk right", "key.right", "JUMP", "Climb, rope", "key.jump", "SNEAK", "Crouch", "key.sneak", "SPRINT", "Sprint", "key.sprint", "LIST", "Player list", "key.playerlist"};
        for (int i = 0; i < rest.length; i += 3) l.add(new Act(rest[i], rest[i + 1], rest[i + 2]));
        return l;
    }
}
