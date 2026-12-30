package minigamekeys;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;

/** The player's keys for all games, in one file on their computer. */
final class Store {
    private final Path file;
    private final Map<String, Map<String, String>> games = new TreeMap<>();
    /** The games whose menu has opened by itself once. */
    final Set<String> seen = new TreeSet<>();
    /** Whether the menu opens every time and not only the first time. */
    boolean always;

    /** old: the file of version 1, which only knew Siege. It is read if there is no new one yet, and stays as it is. */
    Store(Path file, Path old, Predicate<String> key) {
        this.file = file;
        Properties p = read(file);
        if (p == null) {
            p = read(old);
            if (p != null) for (String k : p.stringPropertyNames()) put(Game.SIEGE, k, p.getProperty(k), key);
            return;
        }
        for (String k : p.stringPropertyNames()) {
            int dot = k.indexOf('.');
            if (dot > 0) put(k.substring(0, dot), k.substring(dot + 1), p.getProperty(k), key);
        }
        for (String s : p.getProperty("seen", "").split(",")) if (Game.named(s)) seen.add(s);
        always = p.getProperty("always", "").equals("true");
    }

    private void put(String game, String act, String k, Predicate<String> key) { if (Game.named(game) && k.startsWith("key.") && key.test(k)) keys(game).put(act, k); }

    private static Properties read(Path f) {
        if (!Files.exists(f)) return null;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f, StandardCharsets.UTF_8)) { p.load(r); return p; } catch (IOException | IllegalArgumentException e) { return null; }
    }

    /** The changed keys of a game. Whatever is put in here is saved with the next {@link #save}. */
    Map<String, String> keys(String game) { return games.computeIfAbsent(game, k -> new TreeMap<>()); }

    void save() {
        Properties p = new Properties();
        games.forEach((g, m) -> m.forEach((a, k) -> p.setProperty(g + "." + a, k)));
        p.setProperty("seen", String.join(",", seen));
        p.setProperty("always", "" + always);
        try {
            Path t = file.resolveSibling(file.getFileName() + ".new");
            try (Writer w = Files.newBufferedWriter(t, StandardCharsets.UTF_8)) { p.store(w, "Keys that only count in the minigame they are for"); }
            Files.move(t, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) { System.err.println("[Minigame Keys] Couldn't save the keys: " + e); }
    }
}
