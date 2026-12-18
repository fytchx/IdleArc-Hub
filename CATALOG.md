# IdleArc Hub | Catalog

**Start with reviewed game data.** Unsorted originals remain safely indexed in [Intake](intake/README.md) instead of crowding the clean data folders.

**15 curated dataset(s) | 11 raw source reference(s)**

## Quick access

- [Verified facts](data/verified/README.md) · [Estimates and models](data/estimated/README.md) · [Wiki content](wiki/README.md) · [Artwork](assets/README.md)
- [Arcana integrations](arcana/README.md) · [Historical archives](archives/README.md) · [Raw intake](intake/README.md)
- **[Arcana Next audit (2026-12-04)](arcana/ARCANA-NEXT-AUDIT-2026-12-04.md)** · current Arcana Next status, ML XP research lineage, recipe freshness and Lite extraction constraints
- **[Arcana Lite public repository](https://github.com/fytchx/Arcana-lite)** · static standalone ML XP planner deployed from `main`; Node tests and Pages deployment pass; `test` branch created; lightweight contributor notes replace mandatory rulesets (PR #1 awaits owner approval)
- **[Arcana Lite Season 3 guide package](arcana/ARCANA-LITE-SEASON-3-HANDOFF-2026-12-18.md)** · Zane-credited starter guide, mechanics reference and AI integration notes on a non-release feature branch; main and public Pages were not changed.
- **[Arcana Lite Upgrade Costs planner direction](arcana/ARCANA-LITE-UPGRADE-COSTS-DIRECTION-2026-12-04.md)** · owner-confirmed identical slot costs, independent per-slot item level and quantity, 11-item cap; recipe workbook review still pending
- [How to find anything](docs/SEARCH-AND-INTAKE.md) · [Source registry](intake/source-registry.json) · [Dataset registry](data/manifests/datasets.json)

## Reviewed data by topic

- **[IdleArc 1.3.16 static client inventory](docs/CLIENT-1.3.16-STATIC-INVENTORY-2026-12-02.md)** · client 1.3.16 build 177 · reviewed static inventory · `client.static-inventory-1.3.16`

### Items and equipment

- **[26 base affix roll definitions (unscaled)](data/verified/items/ordinary-affix-rolls-2026-09-30.json)** · config-2026-09-30-001 · verified · `items.ordinary-affix-rolls-2026-09-30`
- **[40 equipment T6 implicit ranges (not A1 base stats)](data/verified/items/implicit-t6-ranges-2026-10-21.json)** · config-2026-10-21-003 · verified · `items.t6-implicit-ranges-2026-10-21`

### Upgrades and awakening

- **[Conditional failure, refund and pity cost model](data/estimated/upgrades/pity-planning-model-2026-10-17.json)** · research-2026-10-17 · estimated · `upgrades.pity-planning-model-2026-10-17`

### Pets

- **[1.3.15 pet management client evidence: batch hatch and Bulk Reforge](docs/PET-MANAGEMENT-UPDATE-1.3.15.md)** · 1.3.15 · verified · `pets.client-management-1.3.15`
- **[Pet bonuses, affixes and compounding rules (Oct 9 snapshot)](data/verified/pets/pet-rules-2026-10-09.json)** · config-2026-10-09 · verified · `pets.compounding-rules-2026-10-09`
- **[De-identified pet-management traffic observations (Nov 3)](docs/PET-MANAGEMENT-TRAFFIC-CAPTURE-OBSERVATIONS-2026-11-03.md)** · 1.3.x (exact client build not identified) · verified · `pets.traffic-observations-2026-11-03`

### Runes and runewords

- **[7 rune families, secondaries and shapes](data/verified/runes/families-2026-10-09.json)** · config-2026-10-09 · verified · `runes.families-2026-10-09`
- **[24 runewords and their rune combinations](data/verified/runes/runewords-2026-10-09.json)** · config-2026-10-09 · verified · `runes.runewords-2026-10-09`

### Combat formulas

- **[Manual Attack/Pet/Retaliation calculator model (not exact)](data/estimated/combat/manual-damage-model-2026-10-23.json)** · research-2026-10-23 · estimated · `combat.manual-damage-model-2026-10-23`

### Skills and classes

- **[Five classes, 15 branches and 90 skill records (Oct 9)](data/verified/skills/class-skill-trees-2026-10-09.json)** · config-2026-10-09 · verified · `skills.class-trees-2026-10-09`
- **[Passive tree with 20 tiers and 200 rows](data/verified/skills/passive-tree-2026-10-09.json)** · config-2026-10-09 · verified · `skills.passive-tree-2026-10-09`

### Mastery levels and XP

- **[12 biome unlock levels from Oct 28 config snapshot](data/verified/mastery/biome-unlocks-2026-10-28.json)** · config-2026-10-28-005 · verified · `mastery.biome-unlocks-2026-10-28`
- **[Estimated ML 1-500 XP, screenshot observations and ETA model](data/estimated/mastery/ml-xp-journey-2026-10-30.json)** · research-2026-10-30 · estimated · `mastery.ml-xp-journey-2026-10-30`

### Other data

- **[Full live server game config 2026-10-30-007](data/verified/config/game-config-2026-10-30-007.json)** · config-2026-10-30-007 · verified · `config.game-2026-10-30-007`
- **[Full live server game config 2026-11-13-009](data/verified/config/game-config-2026-11-13-009.json)** · config-2026-11-13-009 · verified · `config.game-2026-11-13-009`

## Raw originals (searchable, not yet reviewed)

| Source | Version | Status | Original location |
| --- | --- | --- | --- |
| **Arcana Master Handoff October 12** (`arcana-handoff-2026-10-12`) | legacy | pending | [Open original](https://drive.google.com/file/d/1_wu3rAbq2y1HXK2J3v0tiE9O-4dptNBK/view?usp=drivesdk) |
| **Live server game config 2026-10-30-007** (`game-config-2026-10-30-007`) | config-2026-10-30-007 | processed | [Open original](https://github.com/fytchx/IdleArc-Hub/blob/main/data/verified/config/game-config-2026-10-30-007.json) |
| **IdleArc 1.3.13 split APK source** (`idlearc-client-1.3.13-2026-10-30`) | 1.3.13 | reviewing | [Open original](https://drive.google.com/file/d/1oCMHyXkW5hx1kTLhfLi7x8TfhWx9BNrB/view?usp=drivesdk) |
| **IdleArc 1.3.15 split APK source** (`idlearc-client-1.3.15-2026-11-05`) | 1.3.15 | reviewing | [Open original](https://chatgpt.com/library?file_id=libfile_ae1f927ed6e08191b11022bfada69bdc&account_id=personal) |
| **IdleArc-1.3.16-split-apks** (`idlearc-client-1.3.16-2026-11-20`) | 1.3.16 | processed | [Open original](https://chatgpt.com/library?file_id=libfile_db46ab70099c8191b364977e1bf3cb21&account_id=personal) |
| **IdleArc prior memory snapshot** (`idlearc-memory-snapshot-legacy`) | legacy | pending | [Open original](https://drive.google.com/file/d/1cFxUiJOKiLowExXtXMiNWRBedndDK2pj/view?usp=drivesdk) |
| **PCAPdroid_20_Nov_13_48_42** (`idlearc-traffic-134842-2026-11-20`) | config-2026-11-13-009 | processed | [Open original](https://chatgpt.com/library?file_id=libfile_f991d8be1dac8191a956305a3890f0bd&account_id=personal) |
| **PCAPdroid_20_Nov_13_53_15** (`idlearc-traffic-135315-2026-11-20`) | config-2026-11-13-009 | processed | [Open original](https://chatgpt.com/library?file_id=libfile_d2bc55c5c81881918432c7657c9c6e15&account_id=personal) |
| **IdleArc traffic capture 2026-11-03 22:09** (`idlearc-traffic-20261103-220915`) | 1.3.x (exact client build not identified) | processed | [Open original](https://chatgpt.com/library?file_id=libfile_7c3065b4b5688191bb2ec74eb7c15b7b&account_id=personal) |
| **IdleArc traffic capture 2026-11-03 22:14** (`idlearc-traffic-20261103-221449`) | 1.3.x (exact client build not identified) | processed | [Open original](https://chatgpt.com/library?file_id=libfile_47be64824e9881919b1eb7e2614e3698&account_id=personal) |
| **IdleArc Upgrade Materials spreadsheet** (`idlearc-upgrade-materials-spreadsheet-2026-10-17`) | config-2026-10-17-001 | pending | [Open original](https://docs.google.com/spreadsheets/d/11A8cQNrQreUcteugeEBHCAoeFA-AN_E5/edit?usp=drivesdk&ouid=108614518077399810240&rtpof=true&sd=true) |

Raw files stay in their original storage until reviewed. This table is an **index**, not a copy or verified extraction.

## Searching

Use GitHub's repository search for names, tags and IDs, or clone the repository and run:

```bash
npm run search -- "1.3.13"
npm run search -- "runes" --raw
```

The catalog is generated from the two registries by `npm run catalog`. Run `npm run check` before committing changes.
