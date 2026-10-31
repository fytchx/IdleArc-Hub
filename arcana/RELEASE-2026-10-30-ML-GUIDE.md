# Release: ML guide featured and Arcana reading standard

**Owner approved:** 2026-10-30 PT.  
**Source:** [Arcana PR #80](https://github.com/fytchx/Arcana/pull/80), merged on `main` as `3aea7263e6e0fe6ca041ded3a70dde83d0026c60`.  
**Production status (verified): SUCCESS.** Railway service `Arcana Clean Staging / staging / Arcana Stable App` deployed exact `main` merge commit `3aea7263e6e0fe6ca041ded3a70dde83d0026c60` as deployment `ff732edc-3c91-4251-9214-8c74219d0f26`. The `/health` probe succeeded. GitHub [production CI run](https://github.com/fytchx/Arcana/actions/runs/41177968548) completed **SUCCESS**, including source and mobile checks. On the current `main` source the ML Home feature precedes Convergence.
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
- Production CI [41177968548](https://github.com/fytchx/Arcana/actions/runs/41177968548) **SUCCESS**. Production deployment and commit verified against Railway live service; this is not merely a GitHub merge.

## Live URLs to validate

- Main guide: https://arcanacompanion.xyz/#/wiki/article?id=ml-one-shot-milestone-guide-zane
- Home: https://arcanacompanion.xyz/#/home
- Featured: https://arcanacompanion.xyz/#/featured
- Existing Convergence: https://arcanacompanion.xyz/#/wiki/article?id=convergence-complete-guide

## Follow-up

Live release confirmed via production Railway deployment status/health and GitHub source ordering. Visual UI confirmation on the owner's Android device remains useful after deployment. Keep the attached `/data` volume intact. Historical backup issue: production Railway backup restore drill remains unverified; do not claim source control backs up accounts and wiki content.
