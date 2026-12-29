# Practice Client (Fabric, Minecraft Java 1.21.11)

A mod menu for singleplayer PvP practice. **Every feature is locked unless you are in your own
singleplayer world with LAN off.**

## Build it (on a computer)
1. Install **JDK 25** (free, from https://adoptium.net).
2. Unzip this folder.
3. Windows: double-click `build.bat`. Mac/Linux: run `sh build.sh`.
   The first build needs internet and takes several minutes.
4. Your mod is `build/libs/practiceclient-1.0.0.jar`.

## Or let GitHub build it (no Java needed)
Create a repository on github.com, upload everything inside this folder (including `.github`),
open the Actions tab, and download `PracticeClient-jar` from the finished run.

## Install
Put these in your `mods` folder, using a Fabric 1.21.11 profile (loader 0.18 or newer):
- `practiceclient-1.0.0.jar`
- Fabric API
- HeroBot (needed by Theobald's practice map)

Take the jar out before joining public servers. Many servers ban you for having it.

## Keys (change them in Options > Controls)
| Key | Does |
| --- | --- |
| Right Shift | Open the menu |
| C (hold) | Zoom |
| V | Freecam on/off |
| R | Aim assist on/off |

In freecam: WASD to fly, Space up, Shift down, Ctrl faster.

## If the build fails
Copy the red error text and send it to Claude. This code has not been compiled or played yet.
