# Arcana Directory install action — Test preview

**Owner request (2026-11-09 PT):** Add a compact Install app button in the empty right-hand area of the mobile Directory masthead (screenshot), and hide it if the PWA is installed.

## Implementation

- **Arcana Test branch:** `feature/localization-12-languages-20261102` includes the feature; the isolated Railway Arcana-Test project deploys this branch.
- **Clean release PR:** [#100](https://github.com/fytchx/Arcana/pull/100), draft, based on the production `main` commit `4e6f113d57e9b1d96cb1f1938e02a376f5a8ac9f`. This isolates the install work from other pending Handbook changes on Test.
- **Files:** `next/app.js`, `next/app.css`, `manifest.webmanifest`, `tests/next_mobile_locales.py`.
- **Behavior:** The Directory heading gets a compact theme-aware Install app button. Clicking uses the existing `beforeinstallprompt` event for Chromium, otherwise reveals manual browser menu/Add to Home Screen guidance. Existing Home/Profile install banners now use the same installed check.
- **Hiding rules:** `display-mode: standalone` or iOS `navigator.standalone`, `appinstalled` event plus same-origin localStorage persistence, and (when available) `navigator.getInstalledRelatedApps` with a self-referencing manifest `related_applications` entry. A new `beforeinstallprompt` clears a stale stored installed flag after uninstallation.
- **Browser limit:** Other browsers or devices may not allow detection of a PWA installed outside the current browser/profile. Production and Test use different origins, so installing one does not prove the other is installed.
- **Mobile smoke tests:** Verify the button at 390px, no horizontal overflow, fallback instructions, appinstalled event hiding, reload persistence, and a synthetic browser prompt acceptance. GitHub Actions run `42756325138` passed both source and mobile jobs on clean PR head `954ec3f3570c47a184b2d59903954f8c0f3f7a14`.
- **Test deployment:** Railway Arcana-Test deployment `8f70281b-72e9-4046-b514-a3f45d153453` succeeded. Public `/health` confirmed Test commit `43d56c5140f6271eab140881e3467180ba91eb59`.

**Release rule:** No merge or production deployment without the owner's explicit approval (e.g. `Merge #100`). Do not touch Railway `/data`. No Fandom changes.


## Production release — approved November 10, 2026 PT

- Owner explicitly authorized `Merge #100`.
- [Arcana PR #100](https://github.com/fytchx/Arcana/pull/100) merged into `main` as `6208331a129f7c0eb35ee81b94a2c284944106d2` (GitHub reports merged).
- Source PR checks passed before merge. Push workflow [Arcana Checks run 42939325371](https://github.com/fytchx/Arcana/actions/runs/42939325371) passed both **source** and **mobile** jobs on the merge commit.
- Production Railway: project `Arcana Clean Staging`, environment `staging`, service `Arcana Live`. Deployment `18a3b582-7c6c-4fec-bede-728391416ce8` reached **SUCCESS** for exactly `6208331a129f7c0eb35ee81b94a2c284944106d2`.
- Public `https://arcanacompanion.xyz/health` returned `ok:true` with the exact merged SHA; `https://arcanacompanion.xyz/next` and root app responded. `/next/index.html` is not the public app route; use `/next#/directory` or `/#/directory` per site routing.
- The independent `Arcana Verify Released Commit` workflow could not be dispatched from the available GitHub integration. Thus the exact-SHA health check and route checks are confirmed, while that separate workflow is **not claimed to have run**.
- The old Railway staged patch (adding `/railway.toml`) was preserved and **not** accepted or changed. The production `/data` volume was untouched; no Fandom changes.

Previous good rollback commit: `4e6f113d57e9b1d96cb1f1938e02a376f5a8ac9f`.
