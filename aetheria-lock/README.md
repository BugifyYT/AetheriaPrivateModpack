# Aetheria Lock 1.1.1

Client-side Fabric mod (Minecraft 1.21.11) that turns the title screen into the Aetheria launcher's home screen.

## Behaviour
- **Play** runs the vanilla Multiplayer button: the server list opens and the player picks a server.
  Nothing connects automatically.
- Singleplayer and Realms are hidden and blocked.
- **CTRL + ALT + SHIFT + P** (on the title or connecting screen) shows Singleplayer and Multiplayer in the
  Aetheria style and unblocks singleplayer. Press again to hide them. The redesign stays either way.
- **Exit Game** replaces Quit, and replaces Disconnect / Save and Quit in the pause menu (unless the
  shortcut is active).

## Build
    ./gradlew build          # standard Fabric Loom build; output in build/libs

The distributed jar was built with `tools/offline-build` (no access to Mojang/Fabric servers):

    sh tools/offline-build/build.sh . <FabricMC/yarn checkout, branch 1.21.11> aetheria-lock-1.0.0.jar

The 1.1.1 patch invokes matrix scaling through JOML's stable `Matrix3x2f` base type. This avoids linking against a covariant `Matrix3x2fStack.scale` return descriptor that is not present in Minecraft 1.21.11's bundled JOML. A successful Gradle build and an in-game launch are still required before distribution.

## Releasing
Keep the filename `aetheria-lock-1.0.0.jar`: the launcher copies files over an existing install without
deleting old ones, and two jars with the mod id `aetherialock` stop Fabric from starting.

1. In the `manifest` release, replace the asset `aetheria-lock-1.0.0.jar`.
2. Then replace the `manifest.json` asset (version, sha256 and size change).

## Credits
Background art and logo come from the Aetheria launcher. Fonts: Hanken Grotesk and Jacquard 24 (SIL OFL 1.1,
licences in `src/main/resources/assets/aetherialock/licenses`).


The repository's GitHub Actions workflow builds this project on pushes to the compatibility-fix branch from the `aetheria-lock` directory.
