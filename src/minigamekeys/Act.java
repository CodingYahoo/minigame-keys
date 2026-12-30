package minigamekeys;

/**
 * Something a player can do in a game. base: the Minecraft key that stands for it, or null. word: what the server is told instead of a key press, or null.
 * without: what the menu says while it has no key of its own.
 */
record Act(String id, String title, String base, String word, String without) {
    Act(String id, String title, String base) { this(id, title, base, null, "no key"); }
}
