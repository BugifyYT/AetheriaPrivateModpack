# Aetheria Lock 1.1.2

Client-side Fabric mod for Minecraft 1.21.11 that turns the title screen into the Aetheria launcher's home screen.

## Behaviour
- **Play** connects directly to `aetheria.gleeze.com`.
- Home, Settings, Language and Accessibility use the same bold Hanken navigation font.
- Every navigation tab has the small Aetheria gold star beneath its label.
- Singleplayer and Realms are hidden and blocked.
- **CTRL + ALT + SHIFT + P** (on the title or connecting screen) shows Singleplayer and Multiplayer in the
  Aetheria style and unblocks singleplayer. Press again to hide them. The redesign stays either way.
- **Exit Game** replaces Quit, and replaces Disconnect / Save and Quit in the pause menu (unless the
  shortcut is active).

## Build
    ./gradlew clean build --no-daemon

The compiled jar is written to `build/libs/aetheria-lock-1.1.2.jar`.
