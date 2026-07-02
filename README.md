# SmartEntityOptimizer

SmartEntityOptimizer is a client-side Fabric performance mod for Minecraft 26.1.2. It reduces visual entity update work in entity-heavy areas without changing server-side behavior, entity AI, movement, hitboxes, attacks, or interactions.

The mod targets places where entity rendering becomes expensive: mob farms, villages, armor stand displays, dropped item piles, and crowded multiplayer hubs.

## What It Does

- Scores rendered entities by distance, view direction, crosshair proximity, type importance, local entity density, and current FPS.
- Keeps nearby threats, players, projectiles, bosses, and crosshair-focused entities smooth.
- Updates lower-priority visual render states less often:
  - medium priority: roughly every 2-3 frames
  - low priority: roughly every 4-8 frames
  - very low priority: roughly every 10-20 frames depending on strength and FPS pressure
- Uses adaptive mode to become stronger when FPS is below the configured target and relax when FPS is stable above target.
- Draws an optional debug overlay with FPS, optimized entities, skipped animation updates, current mode, and nearby entity count.

## Compatibility

SmartEntityOptimizer is designed to work alongside Sodium, Lithium, FerriteCore, ImmediatelyFast, ModernFix, Iris, and Entity Culling.

It does not perform occlusion culling. If Entity Culling is installed, that mod should continue to handle hidden entities while SmartEntityOptimizer focuses on reducing visual render-state update frequency for visible entities.

## Config

The config file is created at `config/smartentityoptimizer.json`.

Options:

- `enabled`
- `targetFps`
- `optimizationStrength`: `LOW`, `MEDIUM`, or `HIGH`
- `maxOptimizedDistance`
- `ignorePlayers`
- `ignoreHostileMobs`
- `debugOverlay`

Mod Menu and Cloth Config are supported when installed. Without them, the JSON config still works.

## Client-Side Only

This mod is client-side only. Installing it on a server is not required and provides no server-side behavior changes.

## Building

```bash
./gradlew build
```

The built jar is emitted under `build/libs/`.
