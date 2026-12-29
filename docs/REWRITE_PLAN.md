# Core Rewrite Plan

## Goals and non-negotiable constraints

- Rebuild the battle/gameplay core in small, reviewable stages rather than replacing the whole application in one pass.
- Keep Kotlin + Jetpack Compose unless profiling demonstrates a concrete reason to change.
- Preserve the existing wardrobe and gacha systems' user-facing behavior, unlock ownership, save relationships, and migration compatibility. Their presentation may be redesigned.
- Preserve existing maps, tower/enemy content, relics, missions, and progression semantics unless a change is explicitly documented and tested.
- Keep the current production path buildable throughout the rewrite. Work only on `art-redesign-rewrite`; do not commit experimental work to `main`.
- Retain old art assets until the replacement prototype passes the visual acceptance gate.

## Phase 0: establish a reliable baseline

1. Record the current branch head and verify the Android build in the Codespaces environment.
2. Run unit tests and record existing failures before changing gameplay behavior.
3. Inspect the current engine, view model, render path, persistence entities/DAOs, and save migrations.
4. Capture a baseline inventory: towers, enemies, maps, relics, missions, game modes, and wardrobe/gacha data.
5. Confirm that local SDK configuration is environment-specific and is not committed as a developer's `local.properties`.

**Exit gate:** a reproducible build, a recorded test baseline, and a dependency map of the current game systems.

## Phase 1: define boundaries before rewriting

Introduce clear boundaries without changing gameplay rules:

- **Domain/model:** immutable definitions and runtime state for towers, enemies, projectiles, waves, relics, and rewards.
- **Simulation:** deterministic tick/update logic, targeting, movement, damage, status effects, economy, and wave progression.
- **Application orchestration:** commands from UI, lifecycle, pause/speed controls, and publishing snapshots.
- **Presentation:** Compose screens, map drawing, animation, effects, and input hit-testing.
- **Persistence:** repositories, database entities, migrations, and save/load mapping.

Avoid a giant-bang rewrite. Add adapters around existing behavior where needed, then move one responsibility at a time.

## Phase 2: deterministic battle simulation

1. Define a single simulation clock/tick contract and explicit pause/speed behavior.
2. Separate simulation state from Compose state and rendering objects.
3. Make targeting, movement, damage, status effects, and reward calculation deterministic for a given initial state and command sequence.
4. Replace repeated full-list copying and repeated target scans only where profiling or code inspection confirms a hot path; preserve iteration safety.
5. Publish compact immutable render snapshots at a controlled cadence instead of exposing mutable engine collections to UI.
6. Keep visual animation and particle updates outside gameplay calculations.

**Required tests:** movement/path progression, target selection, range checks, damage, armor/resistance, status effects, tower cooldowns, projectile hits, wave transitions, rewards, pause/speed, and deterministic replay.

## Phase 3: economy, progression, and persistence safety

- Centralize reward/economy rules and test their boundaries.
- Keep relic effects composable and order-independent where intended.
- Verify mission progress and reward claiming are idempotent.
- Audit database migrations and remove destructive fallback behavior only after all supported upgrade paths are covered by migration tests.
- Test save/load round trips for active progression, relics, wardrobe ownership/equipment, and gacha state.
- Never reset user data as a shortcut for schema changes.

## Phase 4: rendering and art integration

Follow `docs/ART_DIRECTION.md`.

1. Lock camera projection, tile scale, lighting, anchors, and depth sorting with one representative map.
2. Build a vertical-slice prototype: one map, four towers, four enemies, one boss, HUD, and representative combat effects.
3. Keep logical coordinates, screen coordinates, depth order, and collision geometry separate.
4. Cache decoded assets and avoid per-frame asset decoding or unnecessary allocations.
5. Ensure low-effects mode changes presentation only, never gameplay outcomes.
6. Preserve fallback access to old art until the new prototype is approved on real devices.

## Phase 5: migrate content incrementally

Migrate towers, enemies, maps, relics, missions, and UI one group at a time. Each migration must include:
- behavior parity tests or documented intentional balance changes;
- visual/readability checks at actual phone scale;
- save compatibility checks;
- regression tests for interactions with existing systems.

Do not change balance and architecture in the same patch unless the dependency is unavoidable and explicitly tested.

## Phase 6: performance and release hardening

- Profile representative low-, mid-, and high-load battles on real Android devices.
- Track frame time, allocations/GC, memory use, simulation tick time, and UI responsiveness.
- Add stress tests for long endless runs and high entity counts.
- Run unit tests, lint/static checks where configured, and release build before merging.
- Update CI so pull requests run unit tests as well as APK compilation.

## Immediate work order

1. Inspect the current branch and record baseline build/test status.
2. Map current engine responsibilities and persistence dependencies.
3. Add characterization tests around existing battle behavior.
4. Extract deterministic simulation contracts behind adapters.
5. Deliver and validate the art vertical slice.
6. Continue subsystem-by-subsystem migration only after the relevant tests pass.

## Definition of done

The rewrite is complete only when:
- gameplay behavior is covered by automated tests;
- long endless sessions remain stable and responsive;
- save data upgrades without destructive resets;
- wardrobe and gacha ownership/progression remain intact;
- all content and UI use the approved visual language;
- low-effects mode is gameplay-equivalent;
- CI validates tests and build; and
- the old implementation/assets can be removed without losing compatibility or rollback capability.
