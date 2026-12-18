# Arcana Lite Season 3 guide package — 2026-12-18

The owner requested a portable Season 3 guide and AI handoff for maintaining the static Arcana Lite site.

## Prepared package

Public repository: https://github.com/fytchx/Arcana-lite  
Prepared branch: https://github.com/fytchx/Arcana-lite/tree/feature/season-3-guide-handoff  
Branch head: 84ca581394fddc99e9e937cf698811f870739626

Files:
- guides/starting-a-new-season/content.md — revised reader-facing Season 3 starter guide, registered under Guides and credited to Zane.
- docs/SEASON-3-REFERENCE.md — curated S3 mechanics, class skill examples, balance changes, source provenance and unverified questions.
- docs/AI-HANDOFF-SEASON-3.md — Arcana Lite architecture, editing model, editorial guidance, source hierarchy and release boundaries.
- registry.js — updated guide title, blurb and date.
- README.md — points contributors to the guide and handoff.

## Game source provenance

The reference uses the official Season 3 patch notes captured 2026-12-17 (update history through 23:16 UTC), class skills planner revision 0c5186189d93, and Star Map planner revision 0f177e14b2d5. The corresponding raw files were present in the local checkpoint archive under data/verified/season-3/. Re-fetch live official pages before treating snapshot values as current.

The recommended Rogue Attack Damage start is strategic advice based on the owner's established progression experience and the planner data. It is not a proven Season 3 class ranking. Mage is a strong pack-clearing candidate; Warrior has distinct AD and Retaliation paths. Require comparable live tests before publishing a definitive tier list.

## Repository boundary

The package is on a short-lived feature branch created from current main. No main merge or GitHub Pages release was performed. At preparation time, the existing test branch still pointed to an older single-page architecture, while main contained the newer registry-based static site. Do not merge or copy this package onto test until the branch architecture is reconciled.

Arcana Lite guides are Markdown files in the repository; the current site has no in-browser editor or backend. Public release remains owner-controlled.
