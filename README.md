# Boxing Cat

*[Leer en español](README.es.md)*

A client-side Fabric mod for Minecraft **1.21.2** that replaces the player model with a rigged, animated 3D cat. It plays a different animation for each thing you do — a boxing combo while you break blocks, a standing stance when idle, walking, running, swimming, climbing and attacking — and swaps the first-person hand for the cat's arm (both paws throw punches while you mine). The cat is a smooth skinned mesh, not a cube model.

## Requirements

| | |
|---|---|
| Minecraft | 1.21.2 |
| Fabric Loader | ≥ 0.16.0 (built with 0.20.1) |
| Fabric API | not required |
| Java | ≥ 21 |
| Environment | client only (nothing to install on the server) |

Other players only see you as a cat if they install the mod too; otherwise they see your normal skin.

## Features

| What you do | Animation |
|---|---|
| Break any block (hold the click) | `combobox` |
| Stand still | `comboboxstandby` or `Phone_Conversation`, picked at random |
| Walk | `Walking` or `Skip_Forward`, picked at random |
| Sprint | `RunFast` or `Running`, picked at random |
| Swim | `Swim_Forward` |
| Climb ladders, vines, scaffolding | `climbing_up_wall` (played in place — Minecraft moves you) |
| Attack a mob | `Punch_Combo_1` |

- The model (10k triangles, 24-bone skeleton) is skinned on the CPU every frame and cross-faded between animations.
- All root motion is removed from the animations, so they play in place and loop cleanly.
- If anything fails to load, the mod logs the error and falls back to the vanilla player instead of crashing.
- Armor, held items and the name tag are not drawn while the mod is active.

## Installation

See [MANUAL_INSTALACION.md](MANUAL_INSTALACION.md) (Spanish) — in short: install Fabric for 1.21.2 and drop `BoxingCat-fabric-mc1.21.2-1.0.0.jar` from the [Releases](https://github.com/daniotrix/memegatomod/releases) page into your `mods` folder.

## Building & running

This is a standard Fabric Loom project:

```sh
./gradlew build       # build the mod jar
./gradlew runClient   # launch a dev client with the mod loaded
```

## Project layout

- `CatControl` — picks the animation for each action and draws the cat, including the first-person paws.
- `CatPose` / `CatData` — animation sampling, blending, CPU skinning, and loading of the model (`cat.bin`) with root motion removed.
- `CatArms` — the arm meshes shown in first person when nothing is being punched.
- `CatTexture` — loads the texture straight from the jar (no Fabric API needed).
- `mixin/` — `LivingEntityRendererMixin` (swaps the player model), `PlayerEntityRendererMixin` (first-person arm), `HeldItemRendererMixin` (animated paws while mining).
- `exportar_modelo_glb.py` — converts a rigged `.glb` (Mixamo-style, 24 bones) into the `cat.bin` format.

## License

Everything in this repository — the code, the 3D model, the textures and the animations — is released under the CC0 license (see [LICENSE](LICENSE)). No attribution required.
