# Boxing Cat — Manual de instalación

Mod para **Minecraft Java Edition** que cambia tu personaje por un gato 3D con esqueleto y animaciones
(boxeo al picar, caminar, correr, nadar, trepar, golpear y estar quieto). También cambia la mano en primera persona.

---

## 1. Versiones compatibles

| Componente | Versión |
|---|---|
| **Minecraft Java** | **1.21.2** (solo esta) |
| **Fabric Loader** | **0.16.0 o más nuevo** (compilado con **0.20.1**, que es el que usé) |
| **Java** | **21** (el launcher oficial ya lo trae) |
| **Fabric API** | **No es necesaria.** El mod carga su modelo y su textura directo de su `.jar` (si usas otros mods que la piden, instálala sin problema) |
| **Entorno** | Solo **cliente**. No hace falta instalarlo en el servidor |

Qué NO funciona:
- **Minecraft 1.21.3, 1.21.4 y posteriores, y 1.21.1 o anteriores.** El mod usa clases internas de Minecraft que cambiaron entre versiones, así que el juego lo rechaza o falla. Para otra versión hay que recompilar el mod (ver sección 7).
- **Forge y NeoForge.** Solo Fabric (o Quilt, que normalmente acepta mods de Fabric, sin probar).
- **Bedrock, Pocket Edition y consolas.**

> Aviso de honestidad: el mod compila sin errores contra 1.21.2, pero lo escribí sin poder abrirlo en el juego antes de entregarlo. Si algo falla, el archivo `logs/latest.log` de tu carpeta de juego dice por qué (ver sección 6).

---

## 2. Qué hay en este repositorio

- El `.jar` listo para jugar está en **Releases** (`BoxingCat-fabric-mc1.21.2-1.0.0.jar`).
- El resto es el código fuente (proyecto Gradle) para recompilar o modificar.

---

## 3. Instalar Fabric (una sola vez)

1. Descarga el instalador de <https://fabricmc.net/use/installer/> (`.jar`; en Mac también hay `.dmg`, en Windows `.exe`).
2. Ábrelo y elige **Minecraft Version: `1.21.2`** y **Loader: `0.20.1`** (o el más reciente). Deja marcado **Create Profile** y pulsa **Install**.
3. Abre el **Launcher de Minecraft**. Debe aparecer un perfil `fabric-loader-1.21.2`.

## 4. Instalar el mod

1. Abre la carpeta de juego (en el launcher: *Instalaciones → tu perfil → ⋯ → Carpeta del juego*, o a mano):

   | Sistema | Carpeta por defecto |
   |---|---|
   | macOS | `~/Library/Application Support/minecraft` |
   | Windows | `%appdata%\.minecraft` |
   | Linux | `~/.minecraft` |

2. Entra a la carpeta **`mods`** (créala si no existe) y copia ahí **`BoxingCat-fabric-mc1.21.2-1.0.0.jar`**. No lo descomprimas.
3. Si ya tienes otros mods, deben ser para **1.21.2**. Un mod de otra versión impide que el juego abra.
4. Abre el launcher, elige el perfil Fabric de 1.21.2 y pulsa **Jugar**.

> Recomendado: en el launcher, edita el perfil Fabric y ponle un **directorio de juego propio** (opción *Game directory*) para no mezclar mods con tu Minecraft normal.

## 5. Cómo usarlo

El mod no tiene menús ni comandos: al entrar a un mundo, tu personaje ya es el gato.

- Pulsa **F5** para verte en tercera persona.
- En **primera persona** verás el brazo del gato en lugar de la mano. Al picar o golpear verás las dos patas animadas.

| Acción en el juego | Animación del gato |
|---|---|
| Romper cualquier bloque (mantener clic) | `combobox` (combos de boxeo) |
| Parado sin hacer nada | `comboboxstandby` o `Phone_Conversation`, al azar |
| Caminar | `Walking` o `Skip_Forward`, al azar |
| Correr (esprintar) | `RunFast` o `Running`, al azar |
| Nadar | `Swim_Forward` |
| Subir escaleras, lianas, andamios | `climbing_up_wall` |
| Atacar a un mob | `Punch_Combo_1` |

La animación al azar se vuelve a sortear cada vez que cambias de estado (por ejemplo, al detenerte).
Las animaciones no mueven al modelo: Minecraft se encarga del desplazamiento y la animación solo mueve el cuerpo.

Cosas que cambian mientras lo usas:
- No se dibujan **armadura, objetos en la mano ni el nombre sobre la cabeza** del jugador.
- Es **solo visual y local**: en un servidor, los demás jugadores ven tu skin normal, y tú ves a los demás como gatos. No cambia la hitbox ni nada de jugabilidad.

## 6. Solución de problemas

| Problema | Qué revisar |
|---|---|
| El juego no abre o dice «Incompatible mods found» | El mod es para **1.21.2**. Revisa la versión del perfil y que los demás mods en `mods/` también sean 1.21.2 |
| El gato o la mano salen **negros y morados** (sin textura) | Tienes una versión vieja del `.jar`. Reemplázalo por el actual (más de 2.2 MB, con `CatTexture`). La versión anterior dependía de Fabric API para cargar la textura |
| Sigo viéndome como Steve | Estás con el perfil normal, no el de Fabric; o el `.jar` no está en la carpeta `mods` del **perfil que usas** (mira el *Game directory* del perfil) |
| Pantalla negra o el juego se cierra al entrar al mundo | Abre `logs/latest.log` de tu carpeta de juego y busca `gato_jugador`. Envíalo si quieres reportar el error |
| El gato sale girado, muy grande o muy pequeño | Se corrige en el código (`CatControl.java`, constante `SCALE` y la rotación). Ver sección 7 |
| Va lento (pocos FPS) | El modelo tiene 10 000 triángulos y se anima en CPU. Con muchos jugadores cerca puede pesar. Prueba bajar la distancia de renderizado |

## 7. Compilar o modificar el mod (opcional)

Necesitas **JDK 21** y conexión a internet (la primera vez descarga Minecraft y los mapeos).

```bash
./gradlew build          # en Windows: gradlew.bat build
```

El `.jar` queda en `build/libs/BoxingCat-fabric-mc1.21.2-1.0.0.jar`.

Dónde está cada cosa:

| Archivo | Para qué sirve |
|---|---|
| `src/main/java/com/otrix/gato/CatControl.java` | Qué animación usa cada acción, escala del gato, primera persona |
| `src/main/java/com/otrix/gato/CatPose.java` | Muestreo de animaciones y deformación del modelo (skinning) |
| `src/main/java/com/otrix/gato/CatData.java` | Carga del modelo y quita el desplazamiento de las animaciones |
| `src/main/java/com/otrix/gato/mixin/` | Los cambios al renderizado del jugador y de la mano |
| `src/main/resources/assets/gato_jugador/mesh/cat.bin` | El modelo con esqueleto y las 10 animaciones, ya convertido |
| `src/main/resources/assets/gato_jugador/mesh/arms.bin` | Los brazos del gato para la primera persona |
| `src/main/resources/assets/gato_jugador/textures/entity/cat.png` | Textura del gato |
| `exportar_modelo_glb.py` | Convierte un `.glb` rigged (Mixamo, 24 huesos) a `cat.bin`: `python3 exportar_modelo_glb.py modelo.glb cat.bin` |

Para **otra versión de Minecraft** cambia `minecraft_version`, `yarn_mappings` y `loader_version` en `gradle.properties` y arregla los errores que aparezcan: el renderizado de entidades cambia mucho entre versiones.

## 8. Licencia

Todo lo que hay en este repositorio (código, modelo 3D, texturas y animaciones) se publica bajo **CC0 1.0**: puedes usarlo, modificarlo y compartirlo sin pedir permiso ni dar crédito. Ver `LICENSE`.

«Minecraft» es marca de Mojang/Microsoft. Este mod no está afiliado a ellos.
