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

**2026-10-31 Item Codex draft produced:** Generated complete 42-page review-only archive (one index, 40 family pages, one drop-tiers reference) plus standalone interactive HTML preview, from the dated October 27 XML, with 240 original implicit-range rows retained and all 40 legacy anchors. Interactive HTML preview passed mobile-sized browser checks (390×844: navigation, 40 items, alias search, filters, no page overflow). Still awaiting 16 authentic image uploads and live Fandom comparison before publishing. [Implementation record](../wiki/ITEM-CODEX-SPLIT-BATCH-2026-10-31.md). 

**2026-10-31 Item Codex architecture confirmed:** The user wants a compact clickable `Item Codex` index and separate detail pages for each of 40 equipment families, rather than a massive progression page. Authentic images for ALL new special equipment must be found and packaged for upload. The earlier long-page icon preview is superseded as a proposed layout, though its 24 historic filename matches and 16 missing families remain research. Preserve the homepage and Combat untouched. [Detailed decision](../wiki/ITEM-CODEX-STRUCTURE-DECISION-2026-10-31.md).

**2026-10-31 wiki scope decision:** Skip Pets/Runes/Talismans for now and move directly to Item Codex. Homepage and Combat are approved as-is and should not be modified. A review-only Item Codex update uses 24 existing File-description title matches within 40 equipment families; 16 family images remain unverified/unavailable. See [audit](../wiki/audits/ITEM-CODEX-VISUAL-PASS-2026-10-31.md).
- **Wiki restoration:** Visual batch 01 for Pets, Runes and Talismans is drafted and linked in Hub; the 13 historical image titles were cross-checked, but new Fandom current-page comparisons and an actual image inspection are still needed. Combat October 29 GIF candidate remains untouched.  [post-export change ledger](../wiki/POST-EXPORT-CHANGELOG.md) now tracks October 28–30 Project work. A recoverable October 29 two-page Combat GIF XML candidate is archived in the Hub; homepage/event packages are described but original files and live publication are not verified. Historical export inventory created from 2026-10-27 full XML: 1,141 namespace pages including 217 main, 745 File. All 217 main pages indexed as unreviewed; still need fresh live XML and separate media backup. Improve section imagery, produce a reviewed XML update and independently retrievable backup.
- **Game data:** inspect IdleArc 1.3.13 source safely, populate reviewed structured datasets and maintain original file references. The Hub currently has **11 curated entries** (historical config or explicitly estimated), not verified against 1.3.13.
- **Pathfinder and optimizer:** verify item baselines, material scaling, affix growth, awakening, pity equations and A6/A8 projections.
- **ML XP/ETA:** crowdsourced samples inform an explicitly estimated calculator, including current-to-target progress and any supported zone restrictions.
- **ML guide draft & reading standard:** The owner requested a radically compact reading experience on October 30. [Decisions](DECISIONS.md) record the permanent rule: one combined masthead with progress loop, chapter picker and author, no giant tool grids, inline links only where useful. The preview is successfully deployed at [Arcana Preview](https://arcana-preview-app-preview.up.railway.app/#/wiki/article?id=ml-one-shot-milestone-guide-zane), commit `390577c54d19a61b6146375a95bfdddc6aa8409e`. Railway build passed 451 automated source tests and GitHub's mobile browser regression passed, verifying the first section is visible above the bottom navigation on a 390×844 screen. This is not the production site. See [draft record](../arcana/ML-PROGRESSION-GUIDE-DRAFT-2026-10-30.md).
- **ML guide content review:** [Compared BruTo's complete 15-section strategy to the user's 10-section ML draft](../arcana/ML-GUIDE-BRUTO-CROSSCHECK-2026-10-30.md). No essential foundation missing. Four concise refinements are now integrated into the Arcana Preview draft (blue/yellow one-shot checks, overnight damage buffer, separate damage/farming presets, and Character EXP vs ML XP). No new sections or tool links. Theme-aware reading polish v1.1 adds subtle crystalline masthead, chapter numbers, richer depth; source tests pass and Railway Preview deployed successfully at commit `e8bd93215b478db737ba810d71062c87765b5607`. GitHub source and full mobile browser checks both passed for this preview commit. Do not copy BruTo's personal health-scaling budget or Conflux/rune priorities as universal facts.
- **Arcana release 2026-10-30:** The owner approved production release, and [PR #80](https://github.com/fytchx/Arcana/pull/80) merged to `main` (`3aea7263e6e0fe6ca041ded3a70dde83d0026c60`). It publishes the ML guide featured above Convergence on Home and Featured, plus compact reader styling. **Production live verified**: Railway `Arcana Stable App` deployment `ff732edc-3c91-4251-9214-8c74219d0f26` SUCCESS, `/health` green, merge commit `3aea7263e6e0fe6ca041ded3a70dde83d0026c60` matches `main`; production source/mobile CI SUCCESS. See [release log](../arcana/RELEASE-2026-10-30-ML-GUIDE.md).
- **Damage calculator:** user wanted Attack/Pet/Retaliation modes on the main site as a link-only tool, with no navigation. Verify actual release status.
- **Arcana continuity:** review production GitHub-to-Railway checks, preserve data backups and verify restore procedures before modifying existing services.
- **Integrations:** read-only reviewed data imports to Arcana and human-reviewed wiki changes are planned, not implemented.

## Rules for future updates
Log agreed decisions and changed assumptions. Mark dates, versions, and evidence. Re-check live websites and source repositories before asserting up-to-date status. Keep raw APK/ZIP sources outside this GitHub repository, with file pointers in intake.

Connected Hub: https://github.com/fytchx/IdleArc-Hub
Arcana source: https://github.com/fytchx/Arcana
