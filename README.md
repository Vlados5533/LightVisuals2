# Light Visuals 1.3.0

Client-side Fabric mod for Minecraft 1.21.11 (Java 21).

## Controls
- Right Shift: open or close the in-game menu.
- The menu does not pause single-player or multiplayer gameplay.

## Working modules in this source
- Visuals: cyan crosshair dot.
- HUD: FPS, XYZ coordinates, local clock, compact layout.
- Units: multiplayer ping display.
- Markers: save your current XYZ position, show it in the HUD, or clear it.
- Configs: save and reset settings in `config/lightvisuals.properties`.
- Friends: interface placeholder; friend profiles are not implemented yet.

## Build
Requires Java 21 and Gradle 9.2.1 or newer compatible with Fabric Loom 1.14.
Run `gradle build --no-daemon`. The remapped mod JAR is created in `build/libs/`.
