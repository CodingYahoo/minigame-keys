# Siege Keys

A small Fabric mod for the Siege minigame. It lets you put every action on **any key or mouse button**. The keys only count while you play Siege; everywhere else the mod does nothing, and Minecraft's own controls are never changed.

You can play Siege without it. Then you choose from the keys a server can see: 1 to 9, drop, swap hands, pick block and sneaking twice.

## Install

1. Have Minecraft **26.4.1** with the **Fabric loader** (0.16 or newer). Fabric API is not needed.
2. Download `SiegeKeys-1.0.0.jar` from [Releases](../../releases/latest).
3. Put it into your `mods` folder and start Minecraft again.

| Launcher | How |
| --- | --- |
| Modrinth App | Open your Fabric instance, Content, Upload files |
| Lunar Client | Version 26.4.1 with the Fabric add-on, Mods, open the mods folder |
| Minecraft Launcher | Install Fabric from fabricmc.net, then put the file into `.minecraft/mods` |
| Others | Any launcher that runs Fabric on 26.4.1 and lets you add your own mods |

## Use

Join a Siege lobby. The key menu opens by itself the first time; later you find it under **Controls** in the lobby or with `/breach controls`. Click an action, then press the key or mouse button you want. If it is taken, the two change places.

Your keys are saved on your computer in `config/siege-keys.properties`.

## What it does, exactly

- The server tells the mod when you are playing Siege. Only then a key press is passed on to the action you chose.
- When you leave, disconnect, or the server stops saying so for 15 seconds, everything is as Minecraft has it.
- It sends the server the names of the keys you chose, so your screen in Siege can show them. Nothing else is sent.

## Build

`build.sh` compiles it with `javac` against the installed game and Fabric loader; there is no Gradle project. `test/LayoutTest.java` checks the key logic.

## Credits

Made by [CodingYahoo](https://github.com/CodingYahoo) together with [Claude](https://claude.com/claude-code), who wrote the code.
