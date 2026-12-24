# Modrinth Listing — Rain Shelter

## Basic Info

- **Project Name:** `Rain Shelter`
- **Slug (suggested):** `rain-shelter`
- **Summary (short description):**
  `Farm animals seek cover under solid roofs (or trees as a fallback) when it rains.`
- **License:** `MIT`
- **Categories:** `Mobs`, `Game Mechanics`
- **Side Support:**
  - **Client:** Optional (needed only for Singleplayer)
  - **Server:** Required
- **Game Version:** `26.4.1`
- **Loader:** `Fabric`
- **Required Dependency:** `Fabric API`
- **Upload File:** `build/libs/rain-shelter-1.0.0.jar`
- **Icon:** `src/main/resources/assets/rain_shelter/icon.png`

---

## Project Description (copy & paste into Modrinth)

**Rain Shelter** gives farm animals a bit of common sense: when it starts raining (or thundering), they look for a dry place under a roof and wait out the storm.

### Features

- **Solid roofs first:** Animals scan a 16-block horizontal radius (`±4` blocks vertically) and prefer solid roofs such as barns, houses, overhangs, glass roofs, and caves. Covered interior tiles are scored higher than doorways so herds spread out naturally instead of bunching at the entrance.
- **Trees as a fallback:** If no reachable solid roof is nearby, animals shelter beneath tree leaves and periodically check if a solid roof becomes reachable so they can move inside.
- **No aimless wandering back into rain:** While rain continues in their biome, sheltered animals hold their spot instead of immediately strolling back outside. Higher-priority AI behaviors—swimming, panicking, breeding, and following food—still work normally.
- **Vanilla pathfinding untouched:** Uses Minecraft's built-in navigation (`createPath` / `moveTo`) with a modest speed boost (`1.15×` in rain, `1.25×` in thunderstorms), so animals only pick reachable spots and remain compatible with other mods.
- **Safety checks:** Respects leashes (max 5 blocks from holder), avoids fluids, skips fences/walls/fence gates as resting spots, and avoids hazards like fire, magma blocks, campfires, cacti, sweet berry bushes, wither roses, and powder snow.
- **Server-side / Singleplayer ready:** No client-only code required. Works in both Singleplayer and Dedicated Servers.

### Default Affected Animals

Controlled by the entity type tag `rain_shelter:seeks_rain_shelter`:

- Cow (`minecraft:cow`)
- Mooshroom (`minecraft:mooshroom`)
- Sheep (`minecraft:sheep`)
- Pig (`minecraft:pig`)
- Chicken (`minecraft:chicken`)
- Horse (`minecraft:horse`)
- Donkey (`minecraft:donkey`)
- Mule (`minecraft:mule`)
- Llama (`minecraft:llama`)
- Trader Llama (`minecraft:trader_llama`)
- Rabbit (`minecraft:rabbit`)

### Customization via Datapacks

Add or remove entities (including mobs from other mods) by overriding or extending:

`data/rain_shelter/tags/entity_type/seeks_rain_shelter.json`

```json
{
  "replace": false,
  "values": [
    "minecraft:wolf",
    "minecraft:fox"
  ]
}
```

### Requirements

- Minecraft Java `>=26.4.1`
- Fabric Loader `>=0.20.1`
- Fabric API
- Java `25`

### Notes for First Release

Recommended screenshots to upload on Modrinth:
1. A herd of cows standing dry under a wooden barn roof while rain falls outside.
2. Farm animals sheltering beneath tree leaves when no barn is nearby.

---

## Publishing Future Updates with Gradle (Minotaur)

1. After creating the project on Modrinth, update `modrinth_project_id` in `gradle.properties` with your Modrinth project ID or slug.
2. Generate a Modrinth Personal Access Token with **Create Versions** permission (`https://modrinth.com/settings/pats`).
3. Publish from the project folder:

```bash
export MODRINTH_TOKEN="your_token_here"
./gradlew build modrinth
```
