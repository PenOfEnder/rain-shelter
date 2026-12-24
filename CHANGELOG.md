# Changelog

## 1.0.0

- Initial release for Minecraft Java `26.4.1+` (Fabric Loader `>=0.20.1`, Java `25`, Fabric API required).
- Added `SeekRainShelterGoal` to eligible `PathfinderMob` entities (priority `4`, below swimming/panic/breeding/tempting and above random strolling).
- Two-tier shelter detection via `ShelterFinder`: prefers solid roofs and deeper interior spots over doorways, falling back to tree leaves when no reachable solid roof is within 16 blocks and periodically upgrading when one becomes reachable.
- Anti-oscillation behavior keeps sheltered animals dry until rain stops in their biome while preserving look, panic, breeding, floating, and tempt goals.
- Built-in leash limit (5 blocks), fence/wall/gate avoidance, fluid checks, and hazard block filtering.
- Data-driven entity list controlled by `data/rain_shelter/tags/entity_type/seeks_rain_shelter.json` (includes cows, mooshrooms, sheep, pigs, chickens, horses, donkeys, mules, llamas, trader llamas, and rabbits by default).
- Clean single-player and dedicated server support without requiring client-side code.
