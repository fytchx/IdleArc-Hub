# IdleArc: Decisions and active work

**Working snapshot: 2026-10-30.** Historical decisions and reported status, not proof that a site is deployed or a formula correct.

## Established preferences
- One private `IdleArc-Hub` stores shared, versioned reference information. Arcana and the Fandom wiki remain independent.
- Preserve original, messy sources in an indexed intake rather than scattering them through curated data. Never silently replace originals.
- Track game version and evidence. Put verified game data and estimates in separate locations.
- Wiki: preserve MediaWiki formatting and attribution; review each page against current data; check existing images, licensing, filenames and links before batch XML/media uploads.
- Arcana: prioritize Android usability and a consistent visual style; test before release, maintain rollback, and protect Railway's live mutable data.
- Pathfinder: materials first (biome 1 to 5), rare materials then gold last; pity min/avg/max optional toggle; keep stat optimizer separate.
- Guides: factual, practical, concise, credited correctly, with easy chapter navigation and useful tool links. Never invent game mechanics.

## Work streams and open items
- **Wiki restoration:** complete page/image inventory, audit each page, improve section imagery, produce a reviewed XML update and independently retrievable backup.
- **Game data:** inspect IdleArc 1.3.13 source safely, populate reviewed structured datasets and maintain original file references. The Hub dataset registry currently has no verified entries.
- **Pathfinder and optimizer:** verify item baselines, material scaling, affix growth, awakening, pity equations and A6/A8 projections.
- **ML XP/ETA:** crowdsourced samples inform an explicitly estimated calculator, including current-to-target progress and any supported zone restrictions.
- **Damage calculator:** user wanted Attack/Pet/Retaliation modes on the main site as a link-only tool, with no navigation. Verify actual release status.
- **Arcana continuity:** review production GitHub-to-Railway checks, preserve data backups and verify restore procedures before modifying existing services.
- **Integrations:** read-only reviewed data imports to Arcana and human-reviewed wiki changes are planned, not implemented.

## Rules for future updates
Log agreed decisions and changed assumptions. Mark dates, versions, and evidence. Re-check live websites and source repositories before asserting up-to-date status. Keep raw APK/ZIP sources outside this GitHub repository, with file pointers in intake.

Connected Hub: https://github.com/fytchx/IdleArc-Hub
Arcana source: https://github.com/fytchx/Arcana
