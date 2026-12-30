# Minigame Keys

A small Fabric mod for a minigame server. It lets you put every action of a minigame on **any key or mouse button**, with **different keys for each game**. The keys only count while you are in that game; everywhere else the mod does nothing, and Minecraft's own controls are never changed.

Until version 1.0.0 it was called **Siege Keys** and only worked in Siege. Your Siege keys are taken over.

You can play every game without it, with Minecraft's normal controls.

## Install

1. Have Minecraft **26.4.1** with the **Fabric loader** (0.16 or newer). Fabric API is not needed.
2. Download `MinigameKeys-2.0.0.jar` from [Releases](../../releases/latest).
3. Put it into your `mods` folder and start Minecraft again. If you have the old `SiegeKeys-1.0.0.jar`, delete it: Minecraft does not start with both.

| Launcher | How |
| --- | --- |
| Modrinth App | Open your Fabric instance, Content, Upload files |
| Lunar Client | Version 26.4.1 with the Fabric add-on, Mods, open the mods folder |
| Minecraft Launcher | Install Fabric from fabricmc.net, then put the file into `.minecraft/mods` |
| Others | Any launcher that runs Fabric on 26.4.1 and lets you add your own mods |

## Use

Join a game's lobby. Its key menu opens by itself the first time; with the button "Opens" it does so every time. Later you get it with `/keys` in any game, in Siege also under **Controls**.

Click an action, then press the key or mouse button you want. If it is taken, the two change places. Every game has its own keys, and hints on the screen that name a key show yours.

Your keys are saved on your computer in `config/minigame-keys.properties`.

## What it does, exactly

- The server tells the mod which game you are in and what can be done there. Only then a key press is passed on to the action you chose.
- When you leave the game, disconnect, or the server stops saying so for 15 seconds, everything is as Minecraft has it.
- It tells the server that you have the mod, and in Siege the names of your keys, so that your screen can show them. Nothing else is sent.

## For servers

The mod knows no game by name except Siege, so a new game needs no new version. A server sends the cookie `minigames:keys`; the first byte says what it is, the second holds flags, the rest is text:

| First byte | Meaning |
| --- | --- |
| 0 | in no game |
| 1 | still in the game whose id follows. Repeat it at least every 15 seconds |
| 2 | now in the game that follows, as `{"id":"tntrun","title":"TNT Run","acts":[["Jump","key.jump"],["Ready","key.hotbar.5"]]}` |
| 3 | open the menu |

Flag 1 says that the player is waiting for a round, so the menu may open by itself. The mod answers with the custom click `minigames:keys` and a compound: `version`, `wants` (the menu hasn't opened by itself yet) or `lost` (send 2 again).

## Build

`build.sh` compiles it with `javac` against the installed game and Fabric loader; there is no Gradle project. `test/KeysTest.java` checks the logic without the game.

## Credits

Made by [CodingYahoo](https://github.com/CodingYahoo) together with [Claude](https://claude.com/claude-code), who wrote the code.
