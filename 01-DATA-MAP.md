# How to use the actual data

| Question | Primary files |
| --- | --- |
| AD, PD, Retaliation builds | `sources/hub/data/verified/skills/class-skill-trees-2026-10-09.json` + `sources/hub/data/verified/skills/passive-tree-2026-10-09.json` + newer full config |
| Newer archived class skill descriptions/stats | `sources/hub/data/verified/config/game-config-2026-10-30-007.json`; human index `sources/hub/docs/LIVE-CONFIG-DIGEST.md` |
| Equipment implicit ranges and affix roll pools | `sources/hub/data/verified/items/` (T6 implicit ranges are not A1 level-zero base stats) |
| Pet affixes, bonuses, compounding, equalization | `sources/hub/data/verified/pets/` + newest archived config; client UI evidence in `sources/hub/docs/PET-MANAGEMENT-UPDATE-1.3.15.md` |
| Runes and exact runewords | `sources/hub/data/verified/runes/` (rune families + 24 verified historical runewords) |
| Biomes/ML | `sources/hub/data/verified/mastery/` + full server config |
| ML XP and time estimates | `sources/hub/data/estimated/mastery/` (estimated, not confirmed formula) |
| Item upgrades and pity | `sources/hub/data/estimated/upgrades/` (planning model only) + full config |
| Damage calculator | `sources/hub/data/estimated/combat/` (not exact server-side formula) |
| Terminology, guide coverage, writing examples | `sources/arcana/next/handbook-content.js`, `sources/arcana/next/guides-content.js` |
| Other data, dates and known unknowns | `sources/hub/CATALOG.md`, `sources/hub/docs/RESEARCH-INDEX.md`, `sources/hub/data/manifests/datasets.json`, `sources/hub/intake/source-registry.json` |

## Data-reading tips
`class-skill-trees`: 5 class IDs map to Warrior (1), Archer (2), Mage (3), Rogue (4), Druid (5). Each has 3 branches / 6 skills. Each skill includes name, description, max_rank, points_required_to_unlock, level_requirement and prerequisites.

`passive-tree`: `tiers` plus 200 `rows`. Each row has `nodes`; nodes carry `stat`, `per_point` and `max_points`. Check unlock/tier logic before claiming a precise purchase order.

`runewords`: exact `types` recipe plus `bonuses`. Never make up recipes.

Pet equalization can depend on realm. Read dated configs instead of assuming one threshold universally. For automation, the 1.3.15 client contains batch hatch with keep/sell/compound rules and important pause states, but does not prove backend order or server odds.

## Evidence labels
- **Config-confirmed (dated):** literal value in archived server config.
- **Historical source-backed:** older stored snapshot; may be superseded.
- **Client-identified:** capability/path evident in shipped client, not necessarily enabled on all realms.
- **Observed:** client/server response recorded in traffic or gameplay sample, scope limited.
- **Estimated:** model, projection, inferred value.
- **Strategy/opinion:** editorial recommendation or player preference, not a rule.
