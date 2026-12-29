# Wardrobe & Gacha Redesign Specification

## Non-negotiable compatibility
- Preserve existing outfit IDs, ownership/unlock flags, equipped outfit, character association, currencies, banner IDs, pool definitions, pity counters, guarantee state, draw history and reward grants.
- Presentation changes must not silently change draw odds, pity behavior, duplicate conversion, costs or reward eligibility.
- Never delete old assets or rewrite save schemas as part of a visual-only pass.
- Add migration tests before any unavoidable schema change. Existing players must load with the same inventory and equipped look.

## Wardrobe experience

### Screen composition
1. Character stage: large centered character preview with stable framing, soft ground shadow and a subtle themed backdrop. The character remains the focal point.
2. Outfit identity: outfit name, set theme, rarity/quality, owned/equipped/locked state and concise acquisition source.
3. Category navigation: outfit sets first, then slots/categories only if the existing inventory supports them. Do not invent unsupported equipment slots.
4. Collection grid: consistent portrait cards, clear selected outline, locked state, new-item marker and rarity treatment.
5. Primary action: one obvious Wear/Equipped button. Previewing an unowned item must never equip it or mutate ownership.

### Outfit art quality bar
- Each outfit is a designed set, not a recolor. Define a silhouette, palette, material story, signature accessory and one memorable focal detail.
- Use coherent themes such as orchard explorer, sakura festival, snowfield keeper, starlight mage, desert caravan and moonlit formalwear.
- Make fabric read as fabric: seams, hems, folds, layered trims and appropriate highlights. Metal, leather, fur and translucent accessories need distinct material treatment.
- Keep the character's base anatomy, face identity and proportions consistent between outfits. Accessories must attach to documented anchors and not float or clip.
- Provide front-facing wardrobe preview art even if battle sprites use 2.5D projection. Match light direction and color language.
- Rarity may add craftsmanship and presentation, but common outfits still need finished silhouettes and clean materials.

### Interaction and states
- Owned: preview and equip.
- Locked: preview if current game rules allow it; show the actual acquisition route without fake buttons.
- Equipped: explicit state, no redundant equip action.
- Newly acquired: visible new marker until viewed/acknowledged, using existing data if available.
- Empty category: friendly empty state, not a blank grid.
- Loading/error: preserve current selection and never display a false ownership state.

## Gacha experience

### Banner page
- Large illustrated banner with a clear theme, featured reward and event duration only when the game already provides a real duration.
- Show the exact pool/featured details, costs, draw counts, rates and pity/guarantee rules from the existing game data. Never hardcode marketing claims that differ from runtime configuration.
- Single and ten-draw actions are visually distinct but use the same validated purchase/draw path.
- Currency count and insufficient-currency state are always visible before confirmation.
- Provide an accessible details sheet for full rates, pool contents, duplicate conversion and pity rules.

### Draw reveal sequence
1. Confirm action and cost before spending.
2. Execute the existing draw transaction exactly once; lock repeated taps while pending.
3. Present a short anticipation beat that can be skipped.
4. Reveal rewards with rarity-appropriate framing, without changing or delaying the already-determined result.
5. Show duplicate conversion/reward details accurately.
6. Provide clear actions to continue, view collection, or close.

Animation is presentation only. It must not roll again, alter result order, grant rewards twice, or consume currency twice. If the app is interrupted after the draw transaction, the granted result must still be recoverable from persisted state/history.

### Visual language
- Common: clean paper/cloth card, restrained glow.
- Uncommon/rare: stronger border, one controlled accent and a brief reveal flourish.
- Epic/legendary: bespoke frame, richer illustration crop, layered light and a distinct sound/animation cue.
- Do not rely on color alone; use labels, symbols and border patterns to communicate rarity.
- Keep reward art large enough to identify at phone scale. Avoid excessive particles over item names or buttons.

## Shared UI and motion rules
- Use the same typography, spacing, corner radii, shadows, button states and panel surfaces as the rest of the fantasy toy kingdom UI.
- Touch targets should be comfortable on narrow Android screens. Scroll areas must not steal taps from primary actions.
- Respect system reduced-motion preferences where practical; provide a skip path for long gacha reveals.
- Support low-effects mode without changing draw results or reward logic.
- Avoid fake countdowns, fake scarcity, misleading odds emphasis, and ambiguous currency pricing.

## Implementation sequence
1. Inventory current wardrobe and gacha screens, models, repositories, database entities, save fields and tests.
2. Record current behavior contracts and create regression tests for equip, unlock, purchase, single draw, ten draw, pity, duplicate conversion and interruption recovery.
3. Replace shared visual components and layout while keeping existing state flows.
4. Replace outfit/banner art in batches, validating anchors and aspect ratios on-device.
5. Run unit tests, assemble APK, inspect small-screen layouts and compare pre/post save data.
6. Remove obsolete assets only after all replacement screens and save-compatibility tests pass.

## Acceptance checklist
- Existing players retain every outfit, currency, banner state and pity counter.
- Previewing never changes equipped state; equipping never changes ownership.
- Draw costs and results match the existing authoritative draw logic.
- Repeated taps cannot double-spend or double-grant.
- Draw results survive process interruption after transaction commit.
- All text, rarity and action states remain readable on a narrow phone.
- Outfit art has distinct silhouettes/materials and no clipping/floating accessories.
- Gacha reveal is skippable and presentation cannot change rewards.
- Low-effects mode does not change gameplay or economy behavior.