# Battle System Redesign

## Design goal

Make each wave feel like a readable tactical encounter with moments of escalation, player decisions, and visible payoff. Do not solve boredom by only increasing monster HP, tower DPS, or spawn count.

The existing engine already contains multi-route maps, tower targeting, terrain bonuses, evolutions, relic drafts, monster affixes, boss phases, combo fever, carrot storm, plant food, and wave events. The redesign should connect these systems into a clearer combat loop instead of replacing them.

## Combat loop

1. **Read the wave**: show the incoming formation, route pressure, special enemy roles, and boss warning before the first spawn.
2. **Shape the kill zone**: placement should reward overlapping lanes, terrain, choke points, and deliberate coverage gaps.
3. **Build a response**: towers have distinct jobs (burst, sustained damage, shield break, armor break, control, economy, support).
4. **Create a chain reaction**: status effects and tower combinations should produce visible battlefield interactions.
5. **Spend a clutch resource**: plant food is a tower-specific overdrive; carrot storm is a rare whole-field emergency finisher.
6. **Draft a run identity**: relic and evolution choices should change how the player solves the next encounter.

## First implementation slice: combo finishers

Kill streaks currently grant passive attack, speed, crit, and gold bonuses. Add visible, active battlefield payoff at major milestones:

| Streak | Burst damage | Control | Feedback |
|---|---:|---:|---|
| 10 | 4% of wave base HP to all live enemies | 0.35s stun | Small shockwave |
| 25 | 8% | 0.52s stun | Bright shockwave |
| 50 | 12% | 0.70s stun | Large fever burst |
| 100 | 18% | 0.90s stun | Full-field finisher |

Damage is true damage but still respects the engine's existing boss per-hit cap. Existing shields continue to interact through the shared secondary-damage path. Milestones trigger once per streak threshold and do not alter save data.

## Next combat slices

### Wave director and telegraphs
- Make formation identity mechanically obvious, not just a label.
- Preview the next wave's key threat and recommended counter roles.
- Give each route a visible spawn pressure indicator when multiple lanes are active.
- Keep wave count and enemy health scaling separate from encounter complexity.

### Enemy role clarity
- Preserve current normal, fast, armored, shielded, swarm, elite, and boss identities.
- Add a small number of readable support roles only where they create counterplay: healer, banner carrier, summoner, and lane disruptor.
- Give special enemies a telegraph and a clear interruption/counter window.
- Avoid stacking so many affixes that enemies become unreadable.

### Tower identity and combo reactions
- Keep each tower's existing signature niche.
- Make combinations legible: wet/frozen targets amplify lightning; armor break opens a short burst window; poison spread rewards clustered kills; knockback and slow create extra firing time.
- Make upgrades/evolutions produce a visible change in behavior, not only larger stats.
- Add target-priority feedback so the player can understand why a tower chose its target.

### Boss encounters
- Make each boss phase a short tactical puzzle with a telegraphed action, a counter window, and a clear punishment/reward.
- Ensure boss mechanics test different tower roles rather than only requiring more DPS.
- Preserve boss HP caps, shield rules, and existing rewards unless balance tests justify a change.

### Battle readability and feel
- Prioritize impact hierarchy: hit confirmation, shield break, crit, kill, combo milestone, elite arrival, boss phase.
- Limit simultaneous floating text and redundant rings; reserve the strongest effects for meaningful events.
- Add brief hit-stop / screen shake only to major events and keep accessibility options for motion intensity.
- Keep simulation-time and visual-frame-time separated.

## Guardrails

- Do not change outfit IDs, wardrobe inventory, gacha odds, pity counters, or save schema as part of battle work.
- Do not delete existing tower, relic, affix, boss, or map content just to simplify the redesign.
- Preserve endless mode and multi-route free placement.
- Keep simulation deterministic where practical and cover pure balance formulas with unit tests.
- Validate both unit tests and Debug APK builds before asking for an on-device playtest.
