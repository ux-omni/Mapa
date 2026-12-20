# Mapa

Mapa adds a fullscreen world map, a minimap, and waypoints to Better than Adventure! (BTA). It also includes a browser map for dedicated servers.

## Installation

Download the JAR for BTA 8.0.1 from [GitHub Releases](https://github.com/ux-omni/Mapa/releases) and place it in the BTA instance's `mods` folder. Use Java 17 or newer.

## Default controls

| Key | Action |
| --- | --- |
| M | Open the world map |
| J | Open the waypoint list |
| K | Add a waypoint |
| X | Enlarge the minimap |

On a dedicated server, the browser map listens on `http://127.0.0.1:8080` by default.

## Feedback

[Report a bug or suggest a feature](https://github.com/ux-omni/Mapa/issues/new/choose).

## Build

Use the Gradle wrapper to build the mod. The project targets Java 17 and uses the Adoptium toolchain.

- Windows: `gradlew.bat jar`
- Linux and macOS: `./gradlew jar`

The mod JAR is written under `build/libs/`.
