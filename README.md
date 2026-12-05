# Fluidez — más FPS con aspecto vanilla (Fabric · Minecraft 26.3)

Mod **solo de cliente** que quita trabajo inútil al juego sin cambiar cómo se ve ni cómo se juega.
Funciona en servidores vanilla y está pensado para usarse **junto a Sodium** (no se pisan: Sodium optimiza el motor de render, Fluidez evita trabajo que no hace falta).

## Qué hace

| Optimización | Qué ahorra | ¿Se nota visualmente? |
|---|---|---|
| **Recorte de entidades decorativas lejanas**: objetos en el suelo (48 bloques), orbes de XP (40), marcos y cuadros (56), soportes de armadura (56), flechas (48) | Extracción de estado, modelo y sombra de cada entidad. En bases con muchos marcos, granjas de items o servidores con hologramas es la mayor ganancia | No: a esa distancia ocupan unos pocos píxeles. Se escala con la opción vanilla "Distancia de entidades" |
| **Limitador de partículas**: no se crean partículas a más de 64 bloques y como máximo 1500 nuevas por tick | Picos de lag con TNT, fuegos artificiales, granjas de mobs, lluvia intensa | No en juego normal (nunca se llega al tope) |
| **FPS en segundo plano**: 30 FPS cuando la ventana no está enfocada (vanilla solo baja si está minimizada) | GPU/CPU, temperatura y batería mientras usas Discord o el navegador | No mientras juegas |

Nunca se ocultan: jugadores, la entidad de la cámara, jefes, entidades con brillo, vehículos ocupados. Los soportes con nombre visible (hologramas de servidor) reciben 16 bloques de margen extra.

## Configuración

Se crea `config/fluidez.json` la primera vez que arrancas. Cualquier distancia a `0` desactiva ese recorte.

```json
{
  "enabled": true,
  "entityCulling": true,
  "droppedItemDistance": 48,
  "xpOrbDistance": 40,
  "decorationDistance": 56,
  "armorStandDistance": 56,
  "arrowDistance": 48,
  "mobDistance": 0,
  "particleLimiter": true,
  "particleDistance": 64,
  "maxNewParticlesPerTick": 1500,
  "limitFpsWhenUnfocused": true,
  "unfocusedFps": 30
}
```

`mobDistance` está desactivado por defecto; ponlo en 64–96 si quieres recortar también mobs normales (útil en granjas enormes).

Comandos en el chat:
- `/fluidez` — estado, FPS y cuánto se ha recortado
- `/fluidez reload` — recarga el JSON sin reiniciar
- `/fluidez enabled false|true` — compara rendimiento con y sin el mod al momento

## Compilar

Requisitos: **JDK 25** (Temurin o similar) e internet la primera vez (descarga Minecraft y Fabric).

```bash
./gradlew build          # Windows: gradlew.bat build
```

El mod queda en `build/libs/fluidez-1.0.0.jar`. Cópialo a `.minecraft/mods/` junto con **Fabric API** para 26.3 y Fabric Loader ≥ 0.19.5.

Para probarlo sin instalar nada: `./gradlew runClient`.

Versiones usadas (en `gradle.properties`): Minecraft 26.3, Loader 0.19.5, Loom 1.17, Fabric API 0.166.2+26.3, Gradle 9.6.0. Si sale una versión más nueva, cámbiala allí (mira https://fabricmc.net/develop/).

## Si algo no compila o no se aplica

Desde 26.1 Minecraft no está ofuscado, así que los mixins apuntan directamente a los nombres de Mojang:

- `EntityRenderDispatcher#shouldRender(Entity, Frustum, double, double, double)`
- `ParticleEngine#add(Particle)`
- `FramerateLimitTracker#getFramerateLimit()`

Los inyectores son **no obligatorios** (`defaultRequire: 0`): si Mojang cambia una firma en un parche, esa optimización se desactiva sola en lugar de crashear el juego, y en el log aparece un aviso de Mixin. Para ajustarla, abre la clase en tu IDE (con `./gradlew genSources` tienes el código de Minecraft), mira la firma nueva y actualiza el mixin correspondiente en `src/main/java/dev/fluidez/mixin/`.

## Pack recomendado para el máximo de FPS

Fluidez sola da una mejora moderada (sobre todo en escenas cargadas). Para la máxima, combínala con mods que reescriben partes que este no toca:
- **Sodium** — motor de render de chunks (la mayor ganancia de todas)
- **Lithium** — lógica del juego/servidor integrado
- **FerriteCore** — memoria
- **ImmediatelyFast** — HUD, texto y entidades
- **EntityCulling** — oculta entidades detrás de paredes (complementa el recorte por distancia de Fluidez)
