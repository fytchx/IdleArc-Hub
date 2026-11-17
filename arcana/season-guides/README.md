# IdleArc seasonal guide collection (unpublished working material)

**Imported:** 2026-11-16. **Status:** 8 drafts received, all require editorial work and fresh-season verification. Nothing here is publication-ready, nor does a Hub edit deploy the Arcana site or edit Fandom.

## Reader journey

1. [Starting a new season](drafts/start-season.txt): compact first-weeks priorities; starting point.
2. [Choosing a class](drafts/choose-class.txt): deciding by play style and damage type, not exhaustive class builds.
3. Class-specific strategy: [Start with Rogue, then explore](drafts/rogue-explore.txt) by Zane, plus **future independently authored Archer and Druid class guides**. These contributor drafts have not yet been received. Potential later Mage/Warrior guides can join without turning this into one enormous article.
4. Focused system advice: [Pets](drafts/pets.txt), [Runes](drafts/runes.txt), and [Gear](drafts/gear.txt).
5. Progression strategy: [Grinding Monster Level efficiently](drafts/grind-ml.txt).
6. [Class guide template](drafts/class-template.txt): optional consistency framework for contributors; preserve individual voice and correct attribution.

The two older AD and Rogue drafts are **superseded** by the combined Rogue draft, not current editorial sources. Keep historical work if archived elsewhere; do not republish it as though current.

## Editorial division of labor

- **Arcana Handbook:** concise how-systems-work reference, terminology, requirements and core mechanics.
- **Fandom wiki:** encyclopedia/long-form mechanics, items, enemies, historical details and searchable references. Check current pages before promising a destination.
- **This bylined series:** player perspective, season-start decisions, practical priorities, pitfalls, build transitions, and actionable strategy.

Each page should answer one question well. Use just a few **contextual** links to another guide, the Handbook, Fandom or a relevant Arcana tool at the exact point where the reader needs it. Avoid giant grids and repeated introductory explanations. Keep each contributor's authorship visible.

## Safety and provenance

All 8 files under `drafts/` are text extractions of uploaded Word drafts, not replacements for the original DOCX files. They include private author/editor notes and unconfirmed claims, which must be removed or resolved before publishing. Preserve original files in the November 16 guide archive attached to the ChatGPT conversation. Verify against current game behavior, config, source records and the author's testimony before promoting mechanics to facts. No automatic deployment, Fandom edit or public publication is authorized.

See [editorial navigation](EDITORIAL-MAP.md) and [unfinished work](REVIEW-QUEUE.md).

## Gear contributor update, November 16

[Author's firsthand Gear review and mechanical cross-checks](GEAR-AUTHOR-NOTES-2026-11-16.md) include the retaliation base-Defense trap, selective slot upgrades, 2H offhand caveats, reforge and rare-material economy, Frenzy/Catalyst concentration, and Session Stats. Original imported Gear text remains unchanged.

## Arcana Test Guidebook preview, 2026-11-16

**Owner approved first step:** Assemble a five-chapter, Handbook-style Player Guidebook for private editorial review on the isolated Arcana Test service. No production merge, Fandom publication or live deployment was authorized.

- **Source branch:** `fytchx/Arcana` `preview/season-guidebook-2026-11-16`, created from most recent `main` `2343c8a5cf8e5abe48d444c7bccb7a42d9c0db64` (includes PR #101 player guide editor toolbar). Git compare confirmed 0 behind main, 5 ahead at deployment.
- **Draft PR:** https://github.com/fytchx/Arcana/pull/102 — **DO NOT MERGE** pending author review.
- **Preview:** https://arcana-preview-app-preview.up.railway.app/next#/guidebook — separate Railway `Arcana Preview / Arcana-Test` project and isolated /data volume.
- **Deployment:** Railway `67d6d71d-2213-4547-9a7a-3a2a43841fdf` succeeded for commit `270cbff6ccf1b5db1595c17d0befa161d2ae9d37`. GitHub Actions source and mobile checks passed. Individual Guidebook browser/mobile editing roundtrip has not been independently visually verified.
- **Content:** Seven imported/rewritten working pages (Getting Started, Choosing Class, ML Progression, Gear, Runes, Pets, Rogue), contributor placeholders for Archer/Druid and link out to the existing published Retaliation guide; five chapter groupings. Original word docs and imported texts preserved.
- **Editorial principles:** (1) *Prepare and think ahead from day one:* pick a direction but let RNG and valuable drops influence the eventual path; avoid impulsive salvage or reforging, protect potentially valuable items, runes and pets until their usefulness is understood. (2) *Never stop pushing Monster Level:* backtrack, upgrade or spend only when the expected gain merits the delay; maintain efficient one-shotting. Reinforce through distinct concrete decisions in each chapter, not repeated paragraphs.
- **Workflow:** The Guidebook has its own `/api/guidebook` and `/api/admin/guidebook` backend and isolated `/data/guidebook/pages.json` on Arcana Test. It reuses the existing Handbook editor permissions and Markdown renderer. Do not place strategy drafts in the canonical Handbook or community guide feed. Editorial work happens on Arcana Test only.
- **Next review:** verify unconfirmed new-season mechanics, old vs proposed content overlap, Handbook/Fandom canonical links, contributor bylines, guidebook reader and editor persistence on mobile, then owner approval before any production publication.

## Guidebook deep-link correction — November 16 (PT)

The initial Arcana Test Guidebook URL `/next#/guidebook` unintentionally redirected to the older `/classic#/guidebook` (which displays Not found). Root cause: the compatibility allowlist `NEXT` in `next/index.html` omitted `guidebook` even though the router in `next/core.js` recognized it. Fixed by adding `guidebook` to that allowlist on `fytchx/Arcana` preview branch, commit `ebe7aec46c149982d712803b9c70588a0f7b88ad`. Added an automated route regression test. Also added a phone-sized Playwright smoke check navigating directly into the Guidebook and Gear page, commit `4e389868f74e94c21664a4814a10850da146e345` (CI/deployment verification follows separately). Test service only; production unchanged.

**Verified afterward:** Railway Arcana-Test deployment `e5f7f57c-00b6-4a92-ad79-0da348134631` completed SUCCESS from commit `4e389868f74e94c21664a4814a10850da146e345`. GitHub CI for that commit passed both source and mobile suites. The Playwright test navigated directly to Guidebook home and Gear at phone width, checking no `/classic` redirect and no horizontal overflow. External user-device/browser state was not tested.

## Arcana Test account-switch fix — November 16 PT

- User reported Arcana Next's **Sign out** navigated to a broken page after using the wrong Google account. Root cause: Next rendered a GET anchor for `/api/account/logout`, but the backend correctly requires POST with same-origin validation.
- **Fix:** `fytchx/Arcana` `preview/season-guidebook-2026-11-16`, commit `bff6e7ac101af4d431951cc99015dc3e23516927`: replace GET link with a POST logout action, show errors without falsely claiming logout, reload the Profile page on success, and request Google's `select_account` prompt for normal Google sign-in (not account linking).
- **Verified:** Railway `Arcana Preview / Arcana-Test` deployed this commit successfully (`74a5be61-5bf7-400d-b188-cba997a8d3bc`); GitHub Actions run `44032477786` passed source and mobile tests, including a mocked Android-size login→POST signout→Google chooser UI flow. Nothing was merged to production; `/data` volumes unchanged.
- **Identity policy:** Never infer or grant Creator/Owner status based on a Google account's display name. Server Creator identity depends on configured Discord identity. User can sign in with the owner-linked account instead.
