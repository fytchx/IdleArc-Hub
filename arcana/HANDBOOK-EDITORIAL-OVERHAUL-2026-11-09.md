# Arcana Handbook English editorial overhaul — Test only

**Requested:** 2026-11-09 PT. **Project:** fytchx/Arcana. **Scope:** 59 English Handbook pages in 12 chapters; no Fandom edits or production release.

## Source and deployment protection

- Started with the most recent main available at the time, commit `1ccb76626d4d6ea71557b514109d4f0d375bad2b` (2026-11-08 UTC), rather than the older Test branch.
- Confirmed that Test's `feature/localization-12-languages-20261102` was exactly 27 commits behind main with no unique commits; fast-forwarded it without rewriting history.
- Railway Arcana-Test in the separate Arcana Preview project tracks that branch and has its own isolated `/data` volume; neither production main nor live `/data` was touched.
- **Review PR:** https://github.com/fytchx/Arcana/pull/99, draft, target main. Never merge without owner's explicit `Merge #99` direction.

## Editorial changes

- All 54 explicit pages received new, more natural short answers, and five class pages now have distinct explanatory playstyle sections with original skill lists and in-game quotes retained.
- Polished major explanatory passages while keeping source attribution, link targets, formulas and numerical tables.
- Oversized reference tables fold by default on the compact Handbook reader without deleting rows; small tables remain expanded.
- Added 1.3.15 Android-client-only notes on batch hatching and Bulk Reforge protections, clearly distinguished from unverified live server behavior.
- Corrected the Rift Raid overview's conjunction to match the more detailed in-game eligibility text on its own page; the exact requirement should still be rechecked in gameplay.
- Preserved Hallowed Harvest 2026 as historical event content and avoided a timeless claim that Season 2 is "running now".

## Data boundaries and follow-up

- Game data source remains mixed: the Handbook is seeded from earlier snapshots, the Hub's last independently verified full server config is `2026-10-30-007`, and the 1.3.15 client report is **client evidence**, not a newly verified game config.
- The changed English source invalidates existing editorial translation hashes. The site safely falls back to English on stale locales. Redo translated pages before approving any live release.
- The site can serve saved Handbook versions from its environment's `/data/handbook/pages.json` in preference to seed content. Arcana-Test's public `/api/handbook` was observed at revision 0 serving the edited seed; verify this again at final deploy.
- Changes are only for Arcana Test until the owner reviews the result and authorizes any promotion. Keep Fandom separate.

**Final verified Test head:** `92ea4607c744aeba79460cd682de237809edf95e`. Arcana Test Railway deployment `7e771992-717c-4d87-8808-5bbea239df51` reports SUCCESS. Public `/health` returned `{ok:true}` at the exact commit, and `/api/handbook` revision 0 served the revised intro and class pages. GitHub Actions run `42744574431` completed successfully with **source** and **mobile** jobs both green. PR #99 remains draft and unmerged. Production remains unchanged.