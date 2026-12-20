# Aetheria Modpack

Minecraft **1.21.11 + Fabric** modpack repository for the Aetheria launcher.

## How the launcher downloads the pack

The launcher is configured to read the manifest from this GitHub Release asset:

`https://github.com/BugifyYT/AetheriaPrivateModpack/releases/download/manifest/manifest.json`

The manifest points to files attached to the `files` release:

`https://github.com/BugifyYT/AetheriaPrivateModpack/releases/download/files/<asset-filename>`

## Release layout

- **`files`**: attach the modpack files as individual release assets. Keep each asset's filename exactly as it will appear in the manifest.
- **`manifest`**: attach the completed `manifest.json` as a release asset.

GitHub Release assets use flat filenames. The manifest's `path` field controls where each downloaded file is installed, for example `mods/example.jar`.

## Manifest requirements

Each entry in `files` must contain:
- `path`: destination inside the modpack instance.
- `sha256`: real lowercase SHA-256 hash of the uploaded file.
- `url`: exact download URL for the matching `files` release asset.

The top-level manifest also needs the modpack version, Minecraft version, and the Fabric Loader version supported by Minecraft 1.21.11.

## Current setup status

- [x] Repository created.
- [x] `files` release created.
- [ ] Upload modpack assets to the `files` release.
- [ ] Generate the manifest using the final asset names and real SHA-256 hashes.
- [ ] Publish the `manifest` release with `manifest.json`.
- [ ] Test the launcher's download and update flow.

Do not add placeholder hashes or guessed download URLs to the manifest. Only redistribute mod files when their licenses and authors' permissions allow it.
