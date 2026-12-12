# Boxing Cat

*[Leer en español](README.es.md)*

A client-side Fabric mod for Minecraft **1.21.2** that replaces the player with a rigged, animated 3D cat. Break a block and the cat throws a boxing combo. In first person you see the cat's paws instead of the vanilla hand, and both of them punch while you mine.

The cat is a smooth skinned mesh with a 24-bone skeleton, not a cube model, so it moves like a character.

![Boxing Cat in third person](docs/screenshots/third-person.jpg)

| | |
|---|---|
| ![First-person paw](docs/screenshots/first-person-paw.jpg) | ![Walking](docs/screenshots/walking.jpg) |
| ![Swimming](docs/screenshots/swimming.jpg) | ![In the End](docs/screenshots/the-end.jpg) |

## Requirements

| | |
|---|---|
| Minecraft | 1.21.2 |
| Fabric Loader | 0.16.0 or newer (built with 0.20.1) |
| Fabric API | not required |
| Java | 21 or newer |
| Environment | client only, nothing to install on the server |

Other players only see you as a cat if they install the mod too. Otherwise they see your normal skin, and they can still join your server or LAN world.

## What it does

| What you do | Animation |
|---|---|
| Break any block (hold the click) | `combobox` |
| Stand still | `comboboxstandby` or `Phone_Conversation`, picked at random |
| Walk | `Walking` or `Skip_Forward`, picked at random |
| Sprint | `RunFast` or `Running`, picked at random |
| Swim | `Swim_Forward` |
| Climb ladders, vines, scaffolding | `climbing_up_wall`, played in place (Minecraft does the moving) |
| Attack a mob | `Punch_Combo_1` |

- Animations are cross-faded, and the random ones are re-rolled every time you change state.
- In first person the vanilla hand is replaced by the cat's arm. While you mine or attack, both forearms and paws are drawn and punch.
- Armor, held items and the name tag are not drawn while the mod is active.
- If anything fails to load, the mod logs the error once and falls back to the normal player instead of crashing.

## Installation

Install Fabric for Minecraft 1.21.2 and put `BoxingCat-fabric-mc1.21.2-1.0.0.jar` from the [Releases](https://github.com/daniotrix/boxingcat/releases) page into your `mods` folder. Press F5 in game to see yourself. More detail in [MANUAL_INSTALACION.md](MANUAL_INSTALACION.md) (Spanish).

## How it was made

1. **Model.** The cat was generated and rigged with Meshy, with a set of animations, and exported as a `.glb`.
2. **Conversion.** `exportar_modelo_glb.py` reads the GLB and writes a compact binary file (`cat.bin`): the mesh decimated to about 10k triangles, UVs, normals, skin weights, the 24-joint hierarchy with inverse bind matrices, and every animation clip. The texture goes to `cat.png`. A second file, `arms.bin`, holds the arm meshes used in first person.
3. **Runtime.** The mod loads those files straight from the jar. Each frame it samples the active clip, blends it with the previous pose, skins the vertices on the CPU and submits them as quads with the entity cutout render layer.
4. **Root motion.** The clips came with the character walking away from the origin, which made loops snap. The mod detrends the hips translation so every animation plays in place, and for climbing it also removes the vertical displacement.
5. **State machine.** `CatControl` maps what the player is doing (breaking, attacking, climbing, swimming, sprinting, walking, idle) to a clip, in that priority order.

### Things that went wrong along the way

- Without Fabric API installed, the mod's textures did not reach the resource manager and the cat rendered black and purple. The texture is now loaded from the jar with `NativeImage` and registered by the mod itself.
- On Windows the arm mesh failed to load when read through the resource manager. It is now read through the class loader, and every draw path is wrapped so a failure falls back to vanilla.
- In first person the paws were mostly off screen. The fix was to draw only the forearms and hands (joints 10, 11, 14, 15) and move the camera behind the cat's head.

## Known limitations

- Only tested on Minecraft 1.21.2 and Fabric. No Forge or NeoForge.
- Other mods that replace the player model or renderer may conflict.
- Armor and held items are not rendered on the cat.
- The cat is the same for every player. There is no model or skin selection yet.

## Building

This is a standard Fabric Loom project (Gradle 8.10, JDK 21):

```sh
./gradlew build       # produces build/libs/BoxingCat-fabric-mc1.21.2-1.0.0.jar
./gradlew runClient   # launches a dev client with the mod
```

## Project layout

- `CatControl`: picks the animation for each action and draws the cat, including the first-person paws.
- `CatPose` and `CatData`: animation sampling, blending, CPU skinning, and loading of `cat.bin` with root motion removed.
- `CatArms`: arm meshes for first person.
- `CatTexture`: loads the texture from the jar, no Fabric API needed.
- `mixin/`: `LivingEntityRendererMixin` swaps the player model, `PlayerEntityRendererMixin` replaces the first-person arm, `HeldItemRendererMixin` draws the animated paws while mining.
- `exportar_modelo_glb.py`: converts a rigged `.glb` with a 24-bone skeleton into `cat.bin`.

## Links

- Source and issues: https://github.com/daniotrix/boxingcat

## License

Everything in this repository (code, 3D model, textures and animations) is released under CC0, see [LICENSE](LICENSE). No attribution required.
