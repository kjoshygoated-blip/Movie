# Kartik Frames (Fabric, MC 26.3)

Record takes and replay them for videos, BBS-style, with a username skin picker.

## Use
1. Press **K** in a world -> **Create Frame** -> **Add Replay**.
2. Type a mob (e.g. `creeper`) or a username (e.g. `Notch`, or `@Notch` to force a username) -> **Pick**.
3. Click the replay to select it ([REC]), close the menu.
4. **Alt** = start recording, **Alt** again = stop (other replays in the Frame play while you record).
5. **Ctrl** = view the whole Frame, Ctrl again = stop.

Username replays use that player's real skin, and while recording one you also look like them (client-side, visual only).
Data is saved in `config/kartikframes/frames.json`.

## Build with GitHub
1. Edit `gradle.properties`: set `fabric_version` (and `loom_version` if needed). Easiest: copy them from your Kartik SMP mod.
2. Upload everything to a GitHub repo. Actions builds it -> download the artifact `kartik-frames-jar`.
3. Put the jar (not the -sources one) in your `mods` folder with Fabric API.
