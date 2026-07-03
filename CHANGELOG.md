# Changelog

## 2.0.0

- Renamed the public mod to EntityFrameBoost.
- Increased default target FPS to 75, default strength to HIGH, and default optimization range to 128 blocks.
- Added TURBO optimization strength.
- Added shader-friendly visual simplifications for low-priority distant entities.
- Added far entity shadow reduction, distant low-priority name tag hiding, and far low-priority fire billboard suppression.
- Added living-entity layer skipping for safe distant low-priority entities.
- Expanded the debug overlay with simplified entity and skipped layer pass counters.
- Changed the config file to `entityframeboost.json` with legacy `smartentityoptimizer.json` migration.

## 1.0.0

- Initial Minecraft 26.1.2 Fabric release.
- Added adaptive visual render-state throttling for lower-priority entities.
- Added distance, direction, crosshair, entity type, density, and FPS-aware scoring.
- Added JSON config, Mod Menu integration, optional Cloth Config screen, and debug HUD overlay.
