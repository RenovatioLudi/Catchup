# Catchup

[![CurseForge downloads](https://cf.way2muchnoise.eu/1899628.svg)](https://www.curseforge.com/minecraft/mc-mods/catchup-modern)

Features from newer Minecraft, brought back to older versions, for Minecraft 1.20.1 (Forge, Fabric), 1.21.1,
26.1.2, 26.2 and 26.3 (NeoForge, Fabric). Not affiliated with Mojang or the GTNH team.

Fabric needs Fabric API. 26.4 has all of these already, so there is no 26.4 build.

## What you get

| Feature | From | 1.20.1 | 1.21.1 | 26.1.2 to 26.3 |
|---|---|---|---|---|
| F3 screen in titled panels | 26.4 | yes | yes | yes |
| Edit game rules from the options screen | 26.1 | yes | yes | |
| Keep a half-typed chat message | 1.21.9 | yes | yes | |
| Sprint Window slider | 1.21.9 | yes | yes | |
| Invert Mouse X | 1.21.9 | yes | yes | |
| Space or Enter repeats the last recipe | 1.21.2 | yes | yes | |
| Clouds to the horizon | 1.21.6 | yes | yes | |
| Menu backgrounds and Menu Background Blur | 1.20.5 | yes | | |
| Repeat Recipe/Trade key | 26.4 | yes | yes | yes |
| Inventory screens from the keyboard | 26.4 | yes | yes | yes |
| Haze that thickens in rain | 1.21.6 | yes | yes | |
| Soft world edge (Improved Fog) | 26.4 | yes | yes | |
| Night vision lighting | 26.1 | yes | yes | |
| Dimmer sunsets in rain | 1.21.11 | yes | yes | |
| Weather Effect Radius slider | 1.21.11 | yes | yes | |
| Resource pack search | 1.21.9 | yes | yes | |
| Music keeps playing while paused | 1.21.6 | yes | yes | |
| Shorter crossbow and firework tooltips | 1.21.5 | yes | yes | |
| Low disk space warning | 1.20.5 | yes | | |
| Names on renamed minecarts and boats | 1.20.3 | yes | | |
| Hide Splash Texts | 1.20.3 | yes | | |
| Sneaking onto slime takes no fall damage * | 1.21.2 | yes | yes | |
| Ender pearls keep chunks loaded * | 1.21.2 | yes | yes | |
| Shears cut leads and take off saddles, horse armor and carpets * | 1.21.6 | yes | yes | |
| Tie led mobs to another mob * | 1.21.6 | yes | yes | |
| Horses, donkeys and mules eat carrots * | 1.21.6 | yes | yes | |

\* These change the game's rules. In single player they just work. In multiplayer the server needs Catchup, and
the server's `config/catchup.properties` decides; players don't need it for these. A renamed boat keeping its name
when it is placed or broken is also up to the server, so it needs Catchup there too. Everything else only needs
Catchup on your own game.

The new options are in the settings screens where newer Minecraft has them. Every feature also has its own switch,
on the mod's config screen (Forge and NeoForge mod list, or Mod Menu on Fabric) and in `config/catchup.properties`.

Game rules can be edited in a world you host with cheats on, not on a remote server. With Sodium or Embeddium, or
while a shader pack is on, the clouds and fog are left alone. Repeat Recipe/Trade is on R, as in 26.4. With JEI or
NEI, R over an item opens its recipe as usual, and R elsewhere repeats. From the keyboard, the creative tabs and the
recipe book's tabs and buttons still need the mouse.

## Building

`tools/build.sh all` builds every version. The jars land in `dist/dev/`. `tools/build.sh 26.2` builds one.

License: LGPL-3.0. See `THIRD_PARTY_NOTICES.md`.
