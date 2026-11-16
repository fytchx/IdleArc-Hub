# Research index: imported evidence and where to go next

**As-of 2026-10-30.** First versioned research import. This page is a navigation guide, not a claim that all source snapshots represent IdleArc 1.3.13.

## Historical game-data snapshots

| Topic | Curated dataset | Origin | Confidence and limits |
| --- | --- | --- | --- |
| Pets / compounding / hatch bonuses and affixes | [Oct 9 pet rules](../data/verified/pets/pet-rules-2026-10-09.json) | [Arcana original](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/src/pet-rule-snapshot.js) | Source-backed October 9 snapshot only. Current game may differ. |
| Class skills / branches | [90 skills, 15 branches](../data/verified/skills/class-skill-trees-2026-10-09.json) | [Arcana original](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/src/verified-class-skills.js) | Source-backed October 9 descriptions/ranks. Recheck game version. |
| Item stat ranges | [40 T6 ranges](../data/verified/items/implicit-t6-ranges-2026-10-21.json) | [Formula audit](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/upgrade-optimizer-slot-scaling-evidence-2026-10-25.md) | T6 source rolls, **not** confirmed A1+0 stats. |
| Item affix definitions | [26 ordinary affixes](../data/verified/items/ordinary-affix-rolls-2026-09-30.json) | [Formula audit](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/upgrade-optimizer-slot-scaling-evidence-2026-10-25.md) | Raw rolls, not enhanced/awakened final values. |
| ML biome requirements | [12 biome unlocks](../data/verified/mastery/biome-unlocks-2026-10-28.json) | [Arcana model](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/src/pathfinder-ml-xp.js) | Source-backed dated config; XP bases are model inputs. |
| ML XP/kill estimator | [ML 1–500 estimated data](../data/estimated/mastery/ml-xp-journey-2026-10-30.json) | [Research notes](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/PATHFINDER-ML-XP-185-500-2026-10-28.md) | Reported screenshot values and piecewise fits. **Not exact server math.** |

## Additional historical records

- [24 runewords](../data/verified/runes/runewords-2026-10-09.json), including rune types and bonus definitions from Oct 9.
- [7 rune families and six shapes](../data/verified/runes/families-2026-10-09.json), with primary/suggested secondary labels from older config.
- [Passive tree snapshot](../data/verified/skills/passive-tree-2026-10-09.json): 20 tiers and 200 rows.
- [Pity/failure cost model](../data/estimated/upgrades/pity-planning-model-2026-10-17.json): **conditional model**, not confirmed guarantee behavior.
- [Damage calculator model](../data/estimated/combat/manual-damage-model-2026-10-23.json): Attack, Pet and Retaliation manual inputs. **Exact rounding unverified.**
- Equipment implicit range rows now have their [stable item IDs](../data/verified/items/implicit-t6-ranges-2026-10-21.json), matched to Arcana's Oct 21 item catalog.

## Other primary research (indexed by origin, not copied as current facts)

- Upgrade/pity costs: [Arcana compressed material table](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/src/pathfinder-upgrade-materials.mjs) based on [Drive spreadsheet](https://docs.google.com/spreadsheets/d/11A8cQNrQreUcteugeEBHCAoeFA-AN_E5/edit?usp=drivesdk&ouid=108614518077399810240&rtpof=true&sd=true). This is a **2026-10-17 source**, not 1.3.13.
- Oct 28 Halloween: [Hallowed Harvest notes](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/IDLEARC-1.3.9-HALLOWED-HARVEST.md) backed by in-game screenshots and older .apks, not automatically current.
- Equipment arithmetic pitfalls: [Slot-scaling audit](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/upgrade-optimizer-slot-scaling-evidence-2026-10-25.md). Need to validate exact A1 base, order of multipliers, and displayed rounding before computing A8 Defense.
- Damage model: [Arcana damage formula notes](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/damage-formula.md); do not assume live validation.
- [Fandom import workflow](https://github.com/fytchx/Arcana/blob/81368e2300748a4f438b7a818de4bf45f57e1727/docs/fandom-import-manager.md) documents style/attribution risks and lossless source retention requirements.

## Wiki export baseline

The historical [Fandom XML inventory](../wiki/EXPORT-INVENTORY-2026-10-27.md) contains 217 main pages and 745 file-description pages. All 217 main titles now appear in the [wiki page registry](../wiki/manifests/pages.json), each marked **unreviewed**. A separate 52-page correction XML is a candidate input only, not an imported update.

## Snapshot versus today's game

- **Source-backed, older:** config tables and documented unlocks are known within their source snapshot.
- **Estimated:** ML XP requirements, XP/kill progression outside screenshots, extrapolated item stats and any unverified formulas.
- **Pending:** [1.3.13 client package](../intake/source-registry.json). It is linked but not extracted here; never treat the existence of this ZIP as proof that older data remains current.

## Where new evidence goes

- Unstructured screenshot, XML export or raw ZIP: [Intake](../intake/README.md) with original location and tags.
- Reviewed factual table: [manifest](../data/manifests/datasets.json) plus versioned data file.
- Estimates: [estimated directory](../data/estimated/README.md), with source samples and model assumptions.
- Wiki edits: [restoration checklist](../wiki/RESTORATION-QUEUE.md), reviewed export, deliberate manual publication.
