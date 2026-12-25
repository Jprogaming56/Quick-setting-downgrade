# Quick Setting Downgrade

Forge 1.20.1 client mod. The first time an instance loads, it sets graphics to the lowest settings.

## What it changes

- **Vanilla:** Fast graphics, render distance 2, simulation distance 5, clouds off, minimal particles,
  smooth lighting off, entity shadows off, entity distance 50%, biome blend off, mipmaps off,
  chunk builder "Threaded", frame cap 60, VSync off.
- **Embeddium / Rubidium:** fast weather and leaves, vignette off.
- **Oculus:** shaders off.
- **Distant Horizons:** LOD rendering disabled, LOD distance 32.

Restart the game once if the pop-up asks, so mod configs are reloaded.
Other mods (including OptiFine) are not changed.

It runs once. To run it again, delete `config/quicksettingdowngrade-1.1.done`.

## Freeze logger

A gameplay freeze of half a second or more is written to `logs/latest.log`, and shown in chat
(at most once every 30 seconds). If "memory cleanup" is most of the freeze time, the cause is Java memory.

## Getting the jar

Open the **Actions** tab, pick the latest successful **Build** run and download the artifact.
Unzip it and put the jar in the instance's `mods` folder.
