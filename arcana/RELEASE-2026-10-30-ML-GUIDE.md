# Release: ML guide featured and Arcana reading standard

**Owner approved:** 2026-10-30 PT.  
**Source:** [Arcana PR #80](https://github.com/fytchx/Arcana/pull/80), merged on `main` as `3aea7263e6e0fe6ca041ded3a70dde83d0026c60`.  
**Status at last check:** Merge complete; new live Railway deployment `ff732edc-3c91-4251-9214-8c74219d0f26` queued for production CI. **Deployment success not yet verified in this note.**  
**Old known-good production SHA:** `81368e2300748a4f438b7a818de4bf45f57e1727` (Railway deployment `eafeadb0-241c-4e97-8687-74343ffefbe2`, rollback option available).

## Approved changes

- Publish `Grinding Monster Level Efficiently` by the owner as a real player guide, removing PREVIEW DRAFT while preserving attribution and first-person caveats.
- Add first-place Featured Guide on Home **above** `Convergence: Complete Guide`; retain the older Convergence card as a smaller, distinct second feature.
- Add ML guide above Convergence within the dedicated Featured directory.
- Promote the compact reading standard, theme-aware crystalline editorial refinement, one-line progression strip, chapter overlay and contextual inline tool links to sitewide ArcanaWiki guides and Journal.
- Incorporate BruTo comparison's four practical additions without claiming speculative formulas.
- Explicitly **no Fandom publishing, no database migration, no Railway volume deletion/change**.

## Verification

- Review branch candidate SHA `cb2bc1f06fee13f97f0dd29f93e503aba868175a`.
- GitHub Arcana Checks [preview run](https://github.com/fytchx/Arcana/actions/runs/41177849176): source and mobile **SUCCESS** (390 × 844 Android-shaped browser regression).
- Railway preview candidate deployed `SUCCESS` (isolated preview service).
- Production branch merge SHA above, CI run [41177968548](https://github.com/fytchx/Arcana/actions/runs/41177968548). This may still be running. Do not equate a merged branch with a successful live deploy.

## Live URLs to validate

- Main guide: https://arcanacompanion.xyz/#/wiki/article?id=ml-one-shot-milestone-guide-zane
- Home: https://arcanacompanion.xyz/#/home
- Featured: https://arcanacompanion.xyz/#/featured
- Existing Convergence: https://arcanacompanion.xyz/#/wiki/article?id=convergence-complete-guide

## Follow-up

After production CI passes and Railway deployment of merge SHA succeeds, update this log with live deployment ID/status and check homepage/guide routes. Keep the attached `/data` volume intact. Historical backup issue: production Railway backup restore drill remains unverified; do not claim source control backs up accounts and wiki content.
