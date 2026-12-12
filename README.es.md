# Boxing Cat

*[Read in English](README.md)*

Un mod de Fabric (solo cliente) para Minecraft **1.21.2** que reemplaza al jugador por un gato 3D con esqueleto y animaciones. Al romper un bloque, el gato lanza un combo de boxeo. En primera persona ves las patas del gato en lugar de la mano normal, y las dos golpean mientras picas.

El gato es una malla suave con un esqueleto de 24 huesos, no un modelo de cubos, así que se mueve como un personaje.

![Boxing Cat en tercera persona](docs/screenshots/third-person.jpg)

| | |
|---|---|
| ![Pata en primera persona](docs/screenshots/first-person-paw.jpg) | ![Caminando](docs/screenshots/walking.jpg) |
| ![Nadando](docs/screenshots/swimming.jpg) | ![En el End](docs/screenshots/the-end.jpg) |

## Requisitos

| | |
|---|---|
| Minecraft | 1.21.2 |
| Fabric Loader | 0.16.0 o superior (compilado con 0.20.1) |
| Fabric API | no hace falta |
| Java | 21 o superior |
| Entorno | solo cliente, nada que instalar en el servidor |

Los demás jugadores solo te ven como gato si también instalan el mod. Si no, ven tu skin normal y pueden entrar a tu servidor o mundo LAN igual.

## Qué hace

| Lo que haces | Animación |
|---|---|
| Romper cualquier bloque (mantener el clic) | `combobox` |
| Estar quieto | `comboboxstandby` o `Phone_Conversation`, al azar |
| Caminar | `Walking` o `Skip_Forward`, al azar |
| Correr | `RunFast` o `Running`, al azar |
| Nadar | `Swim_Forward` |
| Subir escaleras, lianas, andamios | `climbing_up_wall`, en su lugar (Minecraft hace el movimiento) |
| Atacar a un mob | `Punch_Combo_1` |

- Las animaciones se mezclan entre sí, y las aleatorias se vuelven a sortear cada vez que cambias de estado.
- En primera persona la mano normal se reemplaza por el brazo del gato. Al picar o atacar se dibujan los dos antebrazos y patas, y golpean.
- La armadura, los objetos en mano y el nombre no se dibujan mientras el mod está activo.
- Si algo falla al cargar, el mod registra el error una vez y vuelve al jugador normal en lugar de cerrarse.

## Instalación

Instala Fabric para Minecraft 1.21.2 y pon `BoxingCat-fabric-mc1.21.2-1.0.0.jar`, de la página de [Releases](https://github.com/daniotrix/boxingcat/releases), en tu carpeta `mods`. Pulsa F5 en el juego para verte. Más detalle en [MANUAL_INSTALACION.md](MANUAL_INSTALACION.md).

## Cómo se hizo

1. **Modelo.** El gato se generó y se le puso esqueleto con Meshy, junto con un conjunto de animaciones, y se exportó como `.glb`.
2. **Conversión.** `exportar_modelo_glb.py` lee el GLB y escribe un archivo binario compacto (`cat.bin`): la malla reducida a unos 10 mil triángulos, UVs, normales, pesos de piel, la jerarquía de 24 articulaciones con sus matrices inversas y todos los clips de animación. La textura va a `cat.png`. Un segundo archivo, `arms.bin`, guarda las mallas de brazos para primera persona.
3. **Ejecución.** El mod carga esos archivos directamente del jar. En cada fotograma toma el clip activo, lo mezcla con la pose anterior, deforma los vértices en la CPU y los envía como cuadriláteros con la capa de render de entidad con recorte.
4. **Movimiento de raíz.** Los clips traían al personaje alejándose del origen, y eso cortaba los bucles. El mod quita la deriva de la cadera para que cada animación se reproduzca en su lugar, y en la de trepar quita además el desplazamiento vertical.
5. **Máquina de estados.** `CatControl` asigna un clip a lo que hace el jugador (romper, atacar, trepar, nadar, correr, caminar, quieto), en ese orden de prioridad.

### Lo que falló por el camino

- Sin Fabric API instalada, las texturas del mod no llegaban al gestor de recursos y el gato salía negro y morado. Ahora la textura se carga desde el jar con `NativeImage` y la registra el propio mod.
- En Windows la malla de los brazos no cargaba al leerla con el gestor de recursos. Ahora se lee con el cargador de clases, y cada ruta de dibujo está protegida para volver al jugador normal si falla.
- En primera persona las patas quedaban casi fuera de pantalla. Se arregló dibujando solo antebrazos y manos (articulaciones 10, 11, 14, 15) y moviendo la cámara detrás de la cabeza del gato.

## Limitaciones conocidas

- Solo probado en Minecraft 1.21.2 con Fabric. No funciona en Forge ni NeoForge.
- Otros mods que reemplazan el modelo o el renderizado del jugador pueden dar conflicto.
- La armadura y los objetos en mano no se dibujan sobre el gato.
- El gato es el mismo para todos los jugadores. Todavía no hay selección de modelo ni de skin.

## Compilar

Es un proyecto estándar de Fabric Loom (Gradle 8.10, JDK 21):

```sh
./gradlew build       # genera build/libs/BoxingCat-fabric-mc1.21.2-1.0.0.jar
./gradlew runClient   # abre un cliente de desarrollo con el mod
```

## Estructura del proyecto

- `CatControl`: elige la animación de cada acción y dibuja al gato, incluidas las patas en primera persona.
- `CatPose` y `CatData`: muestreo y mezcla de animaciones, skinning en CPU, y carga de `cat.bin` sin movimiento de raíz.
- `CatArms`: mallas de brazos para primera persona.
- `CatTexture`: carga la textura desde el jar, sin Fabric API.
- `mixin/`: `LivingEntityRendererMixin` cambia el modelo del jugador, `PlayerEntityRendererMixin` reemplaza el brazo en primera persona, `HeldItemRendererMixin` dibuja las patas animadas al picar.
- `exportar_modelo_glb.py`: convierte un `.glb` con esqueleto de 24 huesos en `cat.bin`.

## Enlaces

- Código e incidencias: https://github.com/daniotrix/boxingcat

## Licencia

Todo lo de este repositorio (código, modelo 3D, texturas y animaciones) está bajo CC0, ver [LICENSE](LICENSE). No hace falta atribución.
