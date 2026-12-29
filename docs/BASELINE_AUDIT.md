# Baseline Architecture Audit

This is a source-level first pass on `art-redesign-rewrite`. It is an inventory and risk assessment, not a claim that profiling or a full test run has been completed.

## Current structure

| Area | Current location | Initial observation |
|---|---|---|
| App entry and navigation | `MainActivity.kt` | Large Compose entry point; inspect navigation/state ownership before changing screen contracts. |
| Battle simulation | `game/GameEngine.kt` | Approximately 170 KB source file. Owns mutable collections for towers, monsters, projectiles, beams, rings, floating text, ground zones, and other run state. |
| UI orchestration | `game/GameViewModel.kt` | Approximately 73 KB source file. Combines screen state, persistence coordination, progression, and gameplay-facing commands. |
| Game definitions | `game/GameModels.kt`, `MapDefinitions.kt`, catalogs | Definitions and content catalogs are already partly separated and should be reused rather than duplicated. |
| Battle rendering | `ui/MapCanvas.kt`, `MapArtDrawers.kt` | Rendering is separated from the engine at file level; coordinate conversion, draw order, and asset responsibilities need a focused audit. |
| Wardrobe | `game/CarrotOutfits.kt`, `ui/CarrotOutfitRenderer.kt`, `ui/CarrotWardrobeScreens.kt` | Treat ownership, equipped outfit, duplicates, and persistence as compatibility-critical. |
| Persistence | `data/MitamaDatabase.kt` | Room database currently declares schema version 7 and migrations 2→3 through 6→7. |
| Audio | `game/GameAudioEngine.kt` | Keep audio triggers at application/event boundaries; simulation should not depend on audio playback. |

## Verified risks and gaps

1. **Large simulation surface:** `GameEngine.kt` is a large mutable class with many entity/effect collections. A wholesale replacement would make behavior parity difficult to verify.
2. **Orchestration concentration:** `GameViewModel.kt` is also large. Avoid moving persistence, navigation, and UI state into the new simulation layer.
3. **Persistence fallback:** the Room builder registers migrations 2→3, 3→4, 4→5, 5→6, and 6→7, then enables `fallbackToDestructiveMigration(dropAllTables = true)`. A database opened from an unsupported version can therefore lose its tables. Do not remove the fallback until all supported upgrade paths, including the actual earliest shipped schema, have migration tests.
4. **Test coverage gap:** the current `app/src/test` tree contains only example Robolectric/unit test files. There is no visible suite of gameplay characterization tests yet.
5. **CI gap:** the existing workflow built a debug APK but did not run `:app:testDebugUnitTest`, and it did not run on pull requests.

## Changes already made on this branch

- `docs/ART_DIRECTION.md`: visual direction and prototype acceptance gate.
- `docs/REWRITE_PLAN.md`: staged core rewrite plan with compatibility constraints.
- `.github/workflows/build-apk.yml`: now runs unit tests and is triggered for pull requests.

## Next engineering steps

1. Add characterization tests for the current engine before extracting behavior.
2. Start with pure, low-coupling rules (damage, range, targeting priorities, wave/economy formulas) rather than rewriting the entire engine.
3. Introduce immutable simulation snapshots at the UI boundary while retaining the current engine behind an adapter.
4. Add Room migration tests using representative historical schemas before changing database fallback behavior.
5. Profile a repeatable endless-run scenario before optimizing allocations or entity scans.

## Validation status

- The supplied Codespaces screenshots show the Android debug build completing successfully after Android SDK installation.
- The supplied screenshots also show `:app:testDebugUnitTest` completing successfully with tasks up-to-date. This is not a substitute for a clean CI run on the updated workflow.
- No gameplay engine code or production save schema has been changed as part of this initial documentation/CI pass.
