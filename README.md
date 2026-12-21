# Light Visuals 1.1.0 — Winter Edition

Client-side Fabric project for Minecraft 1.21.11.

## Included in this first build
- Right Shift keybind opens the client menu.
- Winter dark-blue / cyan interface.
- Main, PvP, Server, Survival and Settings tabs.
- Clickable local UI toggles (currently visual/demo toggles; they do not yet change gameplay or render overlays).

## Build
1. Install Java 21 and IntelliJ IDEA.
2. Open this folder as a Gradle project.
3. Let Gradle download Fabric Loom, Minecraft and Fabric API dependencies.
4. Run the Gradle task `build`.
5. The remapped mod JAR will be in `build/libs/`.

Dependencies are pinned in `gradle.properties`. This project targets Fabric Loader 0.18.1, Minecraft 1.21.11 and Fabric API 0.141.1+1.21.11.
