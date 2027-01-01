# NPC and world art assets

## Repository inventory
- `npc/residents/`: 6 named resident portraits (林芽、周砚、许照、白露、库梨、喵闹).
- `npc/characters/`: 35 PNG files covering doctor, engineer, guard, player and common zombie variants.
- `npc/zombies/`: 17 PNG files, including 3 mutant animation sets (idle/walk1/walk2) and a mutant atlas.
- `world/survival_art_pack_v2/sprites/buildings_and_turrets/`: 29 individual PNG sprites.
- `world/survival_art_pack_v2/sprites/characters_and_enemies/`: 31 PNG sprites.
- `world/survival_art_pack_v2/sprites/terrain_and_props/`: 32 PNG sprites.
- `world/survival_art_pack_v2/sprites/ui_and_effects/`: 49 PNG sprites.

## Current SurvivalScreen wiring (source inspection, 2026-12-31)
- Resident portraits: all 6 named resident PNGs are loaded by AssetManager.
- Building art: 6 of 29 building/turret sprites are loaded (IDs 006, 007, 009, 010, 011, 012).
- Role art: doctor_01, engineer_01 and guard_01 are loaded from the 35-file character folder.
- Common zombies: zombie_01 through zombie_07 are loaded from the character folder.
- Mutant zombies: 9 individual frames (3 sets x idle/walk1/walk2) are loaded; the atlas is present but is not loaded by this screen.
- The remaining sprite collections are present in assets; their use elsewhere in the app has not yet been exhaustively audited.

## Status rules
- "Present" means the file exists in the Android assets tree.
- "Loaded" means SurvivalScreen currently calls AssetManager for it.
- "Rendered" means a draw call uses the loaded bitmap.
- "Animated" means frame/state switching is implemented; merely loading multiple frames does not prove animation.
- Do not describe an asset as integrated or animated unless the corresponding source path has been checked.
