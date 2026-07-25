# Changelog

## 2.4.0

- Restored Mod Menu and Cloth Config settings integration for Minecraft 1.21.11.
- Updated the 1.21.11 build toolchain and retained its crash-safe client mixin refmap.

## 2.3.1

- Fixed the Minecraft 1.21.11 startup crash by packaging the client mixin refmap required to translate legacy renderer and HUD method names at runtime.

## 2.3.0

- Added dedicated Fabric jars for Minecraft 1.21.11 and 26.2 alongside the default 26.1.2 build.
- Added version-specific renderer and debug-overlay adapters for 1.21.11.
- Added the Minecraft 26.2 renderer adapter for its extracted camera render state.
- Added `build-all-versions.ps1` to build and collect all supported jars reproducibly.
- Kept Mod Menu and Cloth Config support on the 26.x builds, with a safe JSON-config fallback on 1.21.11.

## 2.2.0

- Avoided vanilla's expensive shadow-block scan for eligible far, low-priority entity states instead of only removing the finished shadow draw.
- Cached each entity's priority decision per frame to remove duplicate scoring work during full render-state extraction.
- Protected primed TNT, lightning bolts, and end crystals from visual throttling.
- Raised the performance-first default optimization range to 256 blocks.
- Added the skipped-shadow-scan counter to the debug overlay.

## 2.1.0

- Restored the public mod name, mod id, artifact name, config path, and GitHub-facing docs to SmartEntityOptimizer.
- Removed the target FPS config option.
- Changed the optimizer to performance-first mode instead of threshold-based target FPS adaptation.
- Kept the stronger shader-friendly optimizations from 2.0.0.
- Made TURBO the default optimization strength.

## 2.0.0

- Short-lived renamed build; superseded by 2.1.0 to keep the SmartEntityOptimizer name.
- Increased default target FPS to 75, default strength to HIGH, and default optimization range to 128 blocks.
- Added TURBO optimization strength.
- Added shader-friendly visual simplifications for low-priority distant entities.
- Added far entity shadow reduction, distant low-priority name tag hiding, and far low-priority fire billboard suppression.
- Added living-entity layer skipping for safe distant low-priority entities.
- Expanded the debug overlay with simplified entity and skipped layer pass counters.
- Changed the config path temporarily; superseded by 2.1.0.

## 1.0.0

- Initial Minecraft 26.1.2 Fabric release.
- Added adaptive visual render-state throttling for lower-priority entities.
- Added distance, direction, crosshair, entity type, density, and FPS-aware scoring.
- Added JSON config, Mod Menu integration, optional Cloth Config screen, and debug HUD overlay.
