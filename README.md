# SmartEntityOptimizer

SmartEntityOptimizer is an aggressive client-side Fabric performance mod for Minecraft 26.1.2, 1.21.11, and 26.2. It targets entity-heavy and shader-heavy scenes by reducing visual entity update work and trimming low-value entity render detail without changing server-side behavior.

It does not change entity AI, movement, hitboxes, attacks, damage, collision, inventory, or interactions.

No mod can guarantee higher FPS on every PC, shader pack, world, and mod stack. SmartEntityOptimizer is designed to improve the cases where entity rendering is the bottleneck: mob farms, villages, armor stand displays, dropped item piles, passive mob crowds, and crowded servers.

## What It Does

- Scores rendered entities by distance, view direction, crosshair proximity, type importance, and local entity density.
- Keeps nearby threats, players, projectiles, bosses, and crosshair-focused entities smooth.
- Runs in performance-first mode by default instead of chasing a configurable target FPS.
- Updates lower-priority visual render states less often:
  - medium priority: roughly every 2-4 frames
  - low priority: roughly every 4-8 frames
  - very low priority: roughly every 10-24 frames depending on strength and entity density
- Adds shader-friendly simplifications for low-priority far entities:
  - avoids vanilla's shadow-block scan and its draw work for eligible entities
  - skips expensive distant living-entity layers when safe
  - hides distant low-priority name tags
  - suppresses far low-priority fire billboards
- Draws an optional debug overlay with FPS, optimized entities, skipped animation updates, skipped shadow scans, simplified entities, skipped layer passes, current mode, and nearby entity count.

## Compatibility

SmartEntityOptimizer is designed to work alongside Sodium, Lithium, FerriteCore, ImmediatelyFast, ModernFix, Iris, and Entity Culling.

It does not perform occlusion culling. If Entity Culling is installed, that mod should continue to handle hidden entities while SmartEntityOptimizer focuses on reducing visual update frequency and low-value render detail for visible entities.

## Supported Versions

| Minecraft | Java | Optional integrations |
| --- | --- | --- |
| 26.1.2 | 25 | Mod Menu and Cloth Config |
| 26.2 | 25 | Mod Menu and Cloth Config |
| 1.21.11 | 21 | JSON config and in-game debug overlay |

The 1.21.11 build uses version-specific renderer and HUD adapters while retaining the same entity scoring and visual render-plan logic. Its optional settings-screen integrations are omitted for stability because the legacy Mod Menu and Cloth Config artifacts use a different mapping format. The JSON config remains fully supported.

## Config

The config file is created at `config/smartentityoptimizer.json`. If a short-lived 2.0.0 config exists, SmartEntityOptimizer can migrate from it and save the restored config file.

Options:

- `enabled`
- `optimizationStrength`: `LOW`, `MEDIUM`, `HIGH`, or `TURBO`
- `maxOptimizedDistance`
- `ignorePlayers`
- `ignoreHostileMobs`
- `shaderFriendlyMode`
- `simplifyDistantEntityLayers`
- `reduceFarEntityShadows`
- `hideDistantLowPriorityNameTags`
- `debugOverlay`

Mod Menu and Cloth Config are supported when installed. Without them, the JSON config still works.

The performance-first defaults use `TURBO` strength and a 256-block optimization range. Important and crosshair-focused entities remain protected.

## Client-Side Only

This mod is client-side only. Installing it on a server is not required and provides no server-side behavior changes.

## Building

```bash
./gradlew build
```

This builds the default 26.1.2 jar under `build/libs/`. On Windows, build all supported versions with:

```powershell
.\build-all-versions.ps1
```

The script places the three release jars under `releases/`. Minecraft 26.x uses the mapping format supplied by those game releases, so its source remains available in this repository instead of a separate remapped `-sources.jar` artifact.
