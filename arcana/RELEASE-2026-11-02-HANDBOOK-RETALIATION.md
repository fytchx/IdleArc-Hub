# Arcana release: Handbook phases 1–2 and Retaliation features

**Date:** 2026-11-02 (UTC)
**Status:** GitHub MERGED, Railway SUCCESS, external HTTP smoke PASS; GitHub release verification workflow and interactive Android QA outstanding.

## Source and merge
- Repo: `fytchx/Arcana`
- Source branch: `next/app-shell`, exact tested head `8f80a239a7021b404526a6268a91283144999810`
- Source Railway test deployment `475f2194-22af-4108-bcb7-c4b50fad28b0`: SUCCESS at requested source commit.
- Pull request: https://github.com/fytchx/Arcana/pull/85
- Base branch before merge: `main` at `124fc04a70eb42bd873a9b6dfaf51da23b34ce0e`.
- GitHub conflict status: mergeable clean.
- GitHub checks on PR head: `Arcana Checks / source` SUCCESS; `Arcana Checks / mobile` SUCCESS.
- Merged with normal merge commit (no force push, no history rewrite).
- **Merged `main` SHA:** `b8455405eae33fdbd96bcd9a8af37270ed78e24e`
- GitHub checks on merged SHA: source SUCCESS and mobile SUCCESS.

## Deployment
- Production project: `Arcana Clean Staging`, environment `staging`, service currently named `Arcana Live` (historically `Arcana Stable App`), connected to `fytchx/Arcana` branch `main`.
- Production Railway deployment: `37056a19-5a74-4650-9fb6-496184413395`
- Railway state: **SUCCESS** at exact merged SHA `b8455405eae33fdbd96bcd9a8af37270ed78e24e`.
- Read-only external smoke: cache-busted `https://arcanacompanion.xyz/health` returned `ok: true` and exact merged commit; `/`, `/assets/arcana-app-192.png`, and `/api/wiki/articles` were reachable.
- Existing production `/data` volume `arcana-wiki-articles` (`1805cf76-59b4-4d3e-9249-eb53fe5af438`) remained mounted. No direct account/wiki content or volume changes performed.
- One **pre-existing, uncommitted Railway staged config change** to set configFile `/railway.toml` was observed but intentionally not applied or modified.
- Previous successful production SHA for code rollback reference: `124fc04a70eb42bd873a9b6dfaf51da23b34ce0e` (deployment `ffedf661-f86a-4f4c-bf4b-e4f948a26a90`).

## Release scope
Handbook chapters, linked topics, draft/review/history editing, Game Developer role and admin roles, Progression chapter; compact guide formatting, folded tables, featured Retaliation Warrior guide and classic redirects; Retaliation planner; shared-build back navigation and rune counts; guide/tool search; classic Season 2 retaliation guide removal.

## Checks still required
1. **GitHub Actions workflow dispatch not performed.** Connected GitHub tool presently has no workflow_dispatch action. Manually run `Arcana Verify Released Commit` from the Actions tab using branch `main`, input `target=production` (the workflow defines `production`, not `live`) and `expected_sha=b8455405eae33fdbd96bcd9a8af37270ed78e24e`. Record its success or failure. Source: `.github/workflows/verify-released-commit.yml`.
2. **Actual phone interaction QA not completed.** Check `#/guides/retaliation-warrior` folded tables and build navigation, `#/tools/retaliation` Load example = 16.83qa average, Search for retaliation showing guide and planner first, Pathfinder upgrade costs, and Handbook Search/linked topic popups. Noninteractive HTML fetching does not verify touch interactions.
3. On any failed verification or feature regression, follow `docs/RELEASE-FLOW.md`; preserve production `/data` and user records.

This log records what was independently observed and what remains unverified; do not label this release `LIVE VERIFIED` until the remaining checks pass.
