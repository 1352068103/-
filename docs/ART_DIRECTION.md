# Art Direction: Fantasy Toy Kingdom

## 1. Visual identity
- Direction: polished chibi cartoon built from plump jelly, gummy candy, soft resin, and glazed toy materials; fixed 2.5D isometric view, miniature diorama atmosphere.
- Mood: warm, whimsical, readable, lively. The world is a floating candy-toy kingdom with soft, squeezable forms and luminous color.
- Core rule: clarity before decoration. Silhouettes stay distinct, but corners, joints, leaves, stones, and mechanisms should feel rounded and touchable.
- Avoid pixel placeholders as final art, photorealism, harsh black outlines, excessive metallic shine, neon saturation, and effects that obscure enemies or paths.

## 2. Camera and rendering
- Use a consistent orthographic 2.5D camera. Initial art target: about 45-degree horizontal rotation and 35-degree elevation; validate against the actual gameplay viewport before locking.
- Keep logical/grid coordinates separate from screen coordinates.
- Establish draw order from ground depth/foot points. Define explicit anchors for towers, enemies, projectiles, and effects.
- Keep gameplay silhouettes readable at the smallest supported phone size.

## 3. Palette and materials
| Role | Color |
|---|---|
| Grass | #A8CE91 |
| Cream stone | #E9D4A9 |
| Sky | #8FBDCE |
| Warm wood | #DDAE86 |
| Arcane purple | #B9A2D6 |
| Physical impact | #F1A34A |
| Fire | #E66D5C |
| Frost | #65BFE0 |
| Lightning | #E8D45E |
| Poison | #A477C9 |

- Jelly / gummy: saturated but gentle body color, darker translucent-looking edge, upper-left radial light, a broad softbox reflection, two tiny pin highlights, and a subtle lower bounce light. Use layered gradients rather than stacked flat circles.
- Grass: soft candy-matte base with tiny glossy dew beads; keep tufts sparse.
- Stone: rounded sugar-rock forms with a soft glazed edge and restrained pores, not sharp realistic rubble.
- Wood: warm caramel grain with rounded ends and a satin glaze.
- Metal: painted toy metal with rounded bevels and small specular accents, never mirror chrome.
- Magic crystal: translucent color, inner glow, and crisp facet highlights.
- Main light comes consistently from upper-left; shadows remain soft and short.

## 4. Maps
All maps share the same camera, tile scale, lighting, road readability, and build-area language. Terrain tiles show a subtle side thickness and soft contact shadow. Decorations must not overlap the enemy collision corridor or hide legal build spaces.
- Desert: apricot gold, ochre, weathered ruins, cactus and broken pillars.
- Orchard: fresh greens and warm browns, fruit trees, fences and baskets.
- Sakura courtyard: pink-white blossoms, pale teal water, stone lanterns and petals.
- Snow valley: ice blue and snow white, pines, snowdrifts and crystals.
- Lava ruins: muted dark ochre and rock gray, rune stones, crystal clusters and restrained embers.

### Biome signature details
- Orchard: keep the grass lively with tiny white daisies, leaf tufts, and occasional fallen apples. Orchard trees retain glossy red/gold fruit.
- Desert: use wind-carved sand strokes, warm pebble chips, and sparse miniature succulents. Trees use muted sage/olive crowns with golden date-like fruit; avoid lush lawn details.
- Snow valley: use pale ice glints, small faceted crystals, and soft snow patches. Trees carry white snow caps and cool blue fruit/crystal accents; avoid green grass tufts.
- Sakura courtyard: use drifting pink petal clusters, tiny blossom rosettes, and restrained teal ground leaves. Trees carry brighter blossom clusters rather than orchard fruit.
- Lava ruins: use dark basalt chips, thin contained lava seams, and a few warm ember points. Trees use muted olive foliage with small glowing ember accents; keep glow subtle so roads and enemies remain readable.
- Decoration is deterministic per tile and must stay within its existing empty, non-road, non-occupied tile. Never draw over path corridors, tower footprints, tactical terrain labels, or obstacle silhouettes.
- Every biome uses the same camera, scale, upper-left light direction, and outline language. Distinction comes from material, motif, and restrained accent color, not from changing gameplay geometry.

## 5. Tower asset system
Each tower is assembled from a ground shadow, base, body, attack mechanism, decorative details, and animation anchors. Upgrades must change recognizable parts or mechanisms, not merely scale the sprite or add particles.
- Bottle Cannon: glass bottle, cork, visible colored core.
- Star Tower: crisp star-shaped crystal.
- Petrol Bottle: compact fuel canister and flame nozzle.
- Sludge Tower: playful clean cartoon mud/blob; never gross or realistic.
- Poison Needle: purple venom pod and sharp needle silhouette.
- Fishbone: fishbone-shaped crossbow mechanism.
- Sunflower: petal muzzle and sunny core.
- Lightning Orb: floating electric core with orbiting rings.
- Multi-arrow: clearly separated multi-limb bow or multi-tube launcher.
- Frost Star: faceted ice crystal and frost ring.
- Flashlight: focused lens and sturdy support.
- Rocket Launcher: rounded launcher tube and readable ammo chamber.
- Super Cannon: layered, weighty cannon body.
- Fortune Drum Cat: cat-shaped drum frame with coin motifs.

## 6. Enemies and bosses
- Normal enemies target roughly 1.5–2.5 heads tall, expressive faces, and distinct silhouettes. Required states: idle, walk, hit, death.
- Elite enemies need at least two clear differentiators among silhouette, ornament, animation, and status marker.
- Bosses receive unique silhouettes, telegraphed skill windups, phase-change cues, and a dedicated health/warning presentation.
- Do not rely on color alone to distinguish enemy classes.

## 7. Effects and combat readability
- Light: ordinary projectile trails and hit sparks.
- Medium: explosions, freeze, chain lightning.
- Heavy: boss skills and finisher attacks.
- Provide high/medium/low effect settings. Low settings may simplify particles and animation but must never change damage, timing, targeting, or collision logic.
- Effects must communicate damage type and impact without hiding enemies, paths, tower range, or important UI.

## 8. UI direction
- Rounded gummy-glass cards, soft contact shadows, pale outlines, candy bevels, and restrained specular highlights; typography remains high contrast and compact.
- Battle HUD priority: base health, wave/boss state, currency, build/upgrade actions, speed and pause.
- Show tower range only when selected; damage numbers should be optional; boss warnings must be prominent but brief.
- Apply one component language across main menu, battle HUD, tower details, relics, codex, wardrobe, gacha, and results.
- Preserve wardrobe and gacha business logic, unlock data, and save relationships while allowing their visual presentation to be redesigned.

## 9. Motion
- Towers: subtle idle motion, attack recoil, clear upgrade flourish.
- Enemies: readable walk cycle, brief hit reaction, concise death fade/pop.
- Bosses: strong windup, phase transition, signature attack.
- Environment: restrained cloud drift, flower/grass sway.
- UI: tactile press response, short panel transitions, satisfying reward reveal. Motion must not delay critical input.

## 10. Asset production and metadata
Suggested starting sizes, to be validated on-device: common towers 256–512 px; bosses 512–1024 px; enemies 256 px; terrain 256 px; UI icons 128–256 px; effects 256 px and up.
Suggested directories: assets/art/maps/, towers/, monsters/, effects/, ui/.
Use lowercase snake_case names. Record logical size, pivot/foot anchor, frame rate, frame dimensions, and intended render scale. Keep old assets until replacements pass acceptance.

## 11. Technical integration
- Keep Kotlin + Jetpack Compose unless profiling proves a specific renderer change necessary.
- Separate battle simulation from visual animation; visual quality settings must not affect gameplay outcomes.
- Centralize map rendering and asset loading; cache decoded assets and use atlases where beneficial.
- Separate logical position, screen position, depth ordering, and collision geometry.
- Support multiple aspect ratios and small phone screens without hiding controls.

## 12. Prototype gate
Before replacing the full art set, build one representative scene containing:
- one complete map and readable road/build zones;
- four representative towers;
- four normal/elite enemies and one boss;
- the battle HUD and representative combat effects.

Acceptance checks:
1. Units remain recognizable at actual phone scale without zooming.
2. Jelly materials read as soft, translucent, and glossy rather than flat plastic; highlights remain controlled and do not wash out colors.
2. Road, buildable areas, and tower range are unambiguous.
3. Several towers and enemies remain visually separable during combat.
4. Effects do not obscure enemy silhouettes or critical UI.
5. No floating, ground penetration, or incorrect depth overlap.
6. HUD remains legible on narrow screens.
7. Low-effects mode preserves gameplay behavior.
8. Old assets can be restored until the prototype is approved.

## 13. Production order
1. Lock camera, tile scale, lighting, and map/road language.
2. Produce one map and four representative towers.
3. Produce four enemies and one boss.
4. Integrate HUD and combat effects.
5. Validate on real devices and approve the prototype.
6. Expand to all towers, enemies, maps, and UI.
7. Remove obsolete assets only after replacement and regression checks.

## Guiding principle
Every visual element must help the player understand the world, the threat, or the action. Keep silhouettes clear, materials consistent, and effects informative.
