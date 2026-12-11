# Boxing Cat

*[Read in English](README.md)*

Un mod de Fabric (solo cliente) para Minecraft **1.21.2** que reemplaza el modelo del jugador por un gato 3D con esqueleto y animaciones. Usa una animación distinta para cada acción — combo de boxeo al romper bloques, postura de espera cuando estás quieto, caminar, correr, nadar, trepar y atacar — y cambia la mano de primera persona por el brazo del gato (las dos patas dan golpes mientras picas). El gato es una malla suave con skinning, no un modelo de cubos.

## Requisitos

| | |
|---|---|
| Minecraft | 1.21.2 |
| Fabric Loader | ≥ 0.16.0 (compilado con 0.20.1) |
| Fabric API | no hace falta |
| Java | ≥ 21 |
| Entorno | solo cliente (nada que instalar en el servidor) |

Los demás jugadores solo te ven como gato si también instalan el mod; si no, ven tu skin normal.

## Características

| Lo que haces | Animación |
|---|---|
| Romper cualquier bloque (mantener el clic) | `combobox` |
| Estar quieto | `comboboxstandby` o `Phone_Conversation`, al azar |
| Caminar | `Walking` o `Skip_Forward`, al azar |
| Correr | `RunFast` o `Running`, al azar |
| Nadar | `Swim_Forward` |
| Subir escaleras, lianas, andamios | `climbing_up_wall` (en su lugar — Minecraft te mueve) |
| Atacar a un mob | `Punch_Combo_1` |

- El modelo (10 mil triángulos, esqueleto de 24 huesos) se deforma en CPU en cada cuadro y se mezcla entre animaciones.
- A todas las animaciones se les quita el desplazamiento de la cadera, así que se reproducen en su lugar y el bucle no se corta.
- Si algo falla al cargar, el mod escribe el error en el log y usa el jugador normal en vez de cerrar el juego.
- Mientras el mod está activo no se dibujan la armadura, los objetos en la mano ni el nombre.

## Instalación

Mira [MANUAL_INSTALACION.md](MANUAL_INSTALACION.md): instala Fabric para 1.21.2 y copia `BoxingCat-fabric-mc1.21.2-1.0.0.jar`, de la página de [Releases](https://github.com/daniotrix/memegatomod/releases), a tu carpeta `mods`.

## Compilar y ejecutar

Es un proyecto estándar de Fabric Loom:

```sh
./gradlew build       # compila el .jar del mod
./gradlew runClient   # abre un cliente de desarrollo con el mod cargado
```

## Estructura del proyecto

- `CatControl` — elige la animación de cada acción y dibuja al gato, incluidas las patas en primera persona.
- `CatPose` / `CatData` — muestreo y mezcla de animaciones, skinning en CPU y carga del modelo (`cat.bin`) sin desplazamiento de la cadera.
- `CatArms` — los brazos que se ven en primera persona cuando no se está golpeando.
- `CatTexture` — carga la textura directo del jar (sin Fabric API).
- `mixin/` — `LivingEntityRendererMixin` (cambia el modelo del jugador), `PlayerEntityRendererMixin` (brazo en primera persona), `HeldItemRendererMixin` (patas animadas al picar).
- `exportar_modelo_glb.py` — convierte un `.glb` con esqueleto (estilo Mixamo, 24 huesos) al formato `cat.bin`.

## Licencia

Todo lo que hay en este repositorio — el código, el modelo 3D, las texturas y las animaciones — se publica bajo la licencia CC0 (ver [LICENSE](LICENSE)). No hace falta dar crédito.
