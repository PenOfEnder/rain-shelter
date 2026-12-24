# Rain Shelter

Mod de **Fabric** para **Minecraft Java 26.4.1+** que hace que las vacas y otros animales de granja busquen un lugar con techo cuando comienza a llover.

## Características

- **Prioridad de techos sólidos:** Los animales prefieren refugios con techo sólido (establos, casas, cuevas, tejados, cristal, etc.) y evitan amontonarse en la entrada dando preferencia a las posiciones más cubiertas en el interior.
- **Respaldo bajo árboles:** Si no hay ningún techo sólido alcanzable en un radio de 16 bloques, buscan refugio bajo las hojas de los árboles y revisan periódicamente si aparece un techo sólido cercano para moverse hacia él.
- **Sin oscilación:** Mientras siga lloviendo en su bioma, los animales permanecen bajo el techo en lugar de volver a deambular hacia la lluvia. Siguen pudiendo mirar a su alrededor, huir del peligro, reproducirse, nadar si caen al agua y seguir al jugador si les muestra comida.
- **Compatible con correas:** Los animales atados con una correa no intentan alejarse más allá de su límite del poste o jugador.
- **Evita peligros y vallas:** No eligen bloques peligrosos (fuego, magma, cactus, nieve polvo, fogatas, bayas dulces, rosas del Wither) ni se suben a vallas o muros.
- **Solo servidor / un jugador:** No requiere código de cliente específico.

## Animales incluidos por defecto

La lista de animales está controlada por el tag de entidad `rain_shelter:seeks_rain_shelter`:

- `minecraft:cow`
- `minecraft:mooshroom`
- `minecraft:sheep`
- `minecraft:pig`
- `minecraft:chicken`
- `minecraft:horse`
- `minecraft:donkey`
- `minecraft:mule`
- `minecraft:llama`
- `minecraft:trader_llama`
- `minecraft:rabbit`

### Personalización con datapacks

Puedes añadir o quitar animales (incluyendo mobs de otros mods) sobrescribiendo o ampliando el archivo:

`data/rain_shelter/tags/entity_type/seeks_rain_shelter.json`

Ejemplo para añadir lobos y zorros:

```json
{
	"replace": false,
	"values": [
		"minecraft:wolf",
		"minecraft:fox"
	]
}
```

## Requisitos

- Minecraft Java `>=26.4.1`
- Java `25`
- Fabric Loader `>=0.20.1`
- Fabric API

## Compilar y probar

```bash
./gradlew build
```

El archivo `.jar` compilado se genera en `build/libs/rain-shelter-1.0.0.jar`.

Para lanzar un entorno de prueba:

```bash
./gradlew runClient   # Cliente
./gradlew runServer   # Servidor dedicado
```
