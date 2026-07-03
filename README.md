# EntityFrameBoost

EntityFrameBoost is an aggressive client-side Fabric performance mod for Minecraft 26.1.2. It targets entity-heavy and shader-heavy scenes by reducing visual entity update work and trimming low-value entity render detail without changing server-side behavior.

It does not change entity AI, movement, hitboxes, attacks, damage, collision, inventory, or interactions.

No mod can guarantee higher FPS on every PC, shader pack, world, and mod stack. EntityFrameBoost is designed to improve the cases where entity rendering is the bottleneck: mob farms, villages, armor stand displays, dropped item piles, passive mob crowds, and crowded servers.

## What It Does

- Scores rendered entities by distance, view direction, crosshair proximity, type importance, local entity density, and current FPS.
- Keeps nearby threats, players, projectiles, bosses, and crosshair-focused entities smooth.
- Updates lower-priority visual render states less often:
  - medium priority: roughly every 2-4 frames
  - low priority: roughly every 4-8 frames
  - very low priority: roughly every 10-24 frames depending on strength and FPS pressure
- Uses adaptive mode to become stronger when FPS is below the configured target and relax when FPS is stable above target.
- Adds shader-friendly simplifications for low-priority far entities:
  - reduces tiny far entity shadow draws
  - skips expensive distant living-entity layers when safe
  - hides distant low-priority name tags
  - suppresses far low-priority fire billboards
- Draws an optional debug overlay with FPS, optimized entities, skipped animation updates, simplified entities, skipped layer passes, current mode, and nearby entity count.

## Compatibility

EntityFrameBoost is designed to work alongside Sodium, Lithium, FerriteCore, ImmediatelyFast, ModernFix, Iris, and Entity Culling.

It does not perform occlusion culling. If Entity Culling is installed, that mod should continue to handle hidden entities while EntityFrameBoost focuses on reducing visual update frequency and low-value render detail for visible entities.

## Config

The config file is created at `config/entityframeboost.json`. If an older `config/smartentityoptimizer.json` exists, EntityFrameBoost can migrate from it and save the new config file.

Options:

- `enabled`
- `targetFps`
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

## Client-Side Only

This mod is client-side only. Installing it on a server is not required and provides no server-side behavior changes.

## Building

```bash
./gradlew build
```

The built jar is emitted under `build/libs/`.
