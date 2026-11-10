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

## Reader-facing confidence policy — November 9, 2026 PT

Owner decision: The public Handbook should sound like a knowledgeable IdleArc reference, not a datamine or patch-analysis report. Remove exposed game-data labels, "in game" quotation lead-ins, player-report labels, client-version disclosures, and version badges from the reader UI. Preserve the complete evidence chain internally and never represent an unverified mechanic as confirmed. Explicitly report uncertain points back to the owner for verification.

Arcana Test branch `feature/localization-12-languages-20261102` implements this separately from `main` in PR #99. The English Handbook source retains its structured internal trust and version metadata; the reader hides normal source badges and all version stamps. It retains warnings for genuinely estimated/archived or unreviewed translated pages. Source wording is simplified; this does **not** constitute new verification of every statistic.

### Uncertainty register — removed or intentionally not asserted as confirmed

- **Ascent carryover:** old 50% description versus later 100% value; retain the daily reset but do not claim either carryover until independently reconciled.
- **Harmony maximum:** observed example values retained, but the extrapolated ×1.0167 per Monster Level curve and below-ML-202 formula were removed.
- **Retaliation:** the unexplained ratio series (1.5 falling by 0.02 to a 0.6 floor) and 0.7 variance were removed; exact interpretation needs testing.
- **Goblin Invasions:** removed the unexplained invasion-tier chance/pity table, the Goblin King 0.5%/pity-within-50 figures, and the reported all-goblin loot claim pending confirmation.
- **Hallowed Harvest:** the Pumpkin King pity value of 15 was omitted because its trigger/counting unit was not established. Preserve clear archive status and historical dates.
- **Tower:** precise interpretation of ruby/boss-floor reward stepping remains unverified. Omitted the uncertain attribution note, but the remaining numerical rows still merit validation.
- **Costs with unknown currency:** omitted instant daily-mission completion amounts (25/30/35) and pet All Class Skills upgrade cost (1,000), and omitted the guild skill-tree reset's 1,000 figure while retaining its cooldown.
- **Quests:** older client quest wording and goals have not been revalidated against the most recent server/game; the public version caveat was removed, not proof of freshness.
- **Elemental Mastery:** reported interaction with pets, weapon affixes and drop bonuses withheld pending verification.
- **Pet 1.3.15:** batch-hatching and expanded Bulk Reforge settings are documented in the supplied client, but exact live server decision order, eligibility and costs remain unverified. The visible guide presents controls without client-source/patch labels.
- **Guild/Rift:** class banner values and formation pairs are present in the 2026-10-30-007 config, with class IDs 1–5 aligning with Warrior/Archer/Mage/Rogue/Druid in the same snapshot. Reverify live behavior if exact numbers matter.

These gaps are not permission to invent figures. Keep them in the Hub pending gameplay confirmation. The earlier commit history and Hub snapshot are the provenance record.

### Release and translation protection

No Fandom edit, production deploy, or merge to `main` was authorized. Changed English strings invalidate matching locale hashes; retain safe English fallback until reviewed translations are refreshed. PR #99 remains draft.


### Final test verification — 2026-11-09 PT

- Test branch commit: `89b64209a3d1d7fe2c23e6dce871e43cc34acd00`.
- Arcana Test deployment: `3eec354e-becd-421c-b455-2f7e09446cdf` SUCCESS; public `/health` confirmed the exact commit.
- Public `/api/handbook` response was accessible at revision 0 and served the edited source pages.
- GitHub Actions run `42750284644` completed successfully: **source** and **mobile** both PASS.
- Draft PR #99 remains unmerged; `main` is still `1ccb76626d4d6ea71557b514109d4f0d375bad2b`.
- No production deploy or Fandom publication.
