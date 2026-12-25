# Quick Setting Downgrade

Forge 1.20.1 client mod. The first time an instance loads, it sets graphics to the lowest settings.

## What it changes

- **Vanilla:** Fast graphics, render distance 2, simulation distance 5, clouds off, minimal particles,
  smooth lighting off, entity shadows off, entity distance 50%, biome blend off, mipmaps off,
  chunk builder "Threaded".
- **Embeddium / Rubidium:** fast weather and leaves, vignette off.
- **Oculus:** shaders off.
- **Distant Horizons:** LOD rendering disabled, LOD distance 32.

Restart the game once if the pop-up asks, so mod configs are reloaded.
Other mods (including OptiFine) are not changed.

It runs once. To run it again, delete `config/quicksettingdowngrade.done`.

## Getting the jar

Open the **Actions** tab, pick the latest successful **Build** run and download the artifact.
Unzip it and put the jar in the instance's `mods` folder.
