# Arcana Next audit — 2026-12-04

**Scope:** Read-only audit of `fytchx/Arcana` main, current Arcana Next modules, recent merged Playbook work, the compact-tool-suite draft, the older Guidebook Test branch, and the relevant Hub records. No Arcana code, Railway service, mutable `/data` volume, account, Fandom page, or deployment was changed.

## Executive state

- **Current Arcana main:** `540edc1ab6742e2d26d691019831850ad382ff20`, the merge commit for PR #110. The Hub records this exact commit as successfully deployed to Arcana Live. GitHub Actions `Arcana Checks` for this commit reports success.
- **Arcana Next is the current root experience.** The old `/next` route remains an alias/compatibility surface; Classic Arcana is available under `/classic`. The root route remaps old hash URLs, which matters for the Classic Pathfinder link in PR #111.
- **Season 3 Playbook and independent Player Guides are implemented on main.** The Playbook is not the Handbook, and player-written builds are not Playbook chapters.
- **PR #111 is the newest compact-tool work:** draft, open, unmerged, and not deployed. Head `3157d1763ef5e1793dc246be4111f737ccd928fa`; base main `540edc1`. Its GitHub Actions run 47397589414 passed both `source` and `mobile` jobs. The mobile job runs the existing general smoke, Next localization/Guidebook checks, and Classic localization checks; it does not directly exercise the new Upgrade Costs or ML XP pages.
- **PR #102 is an older Test-only Guidebook branch** (`preview/season-guidebook-2026-11-16`), still open/draft. Its preview deployment is not the Live editing workflow. Do not merge it wholesale or use its old Test publishing model.

## Arcana Next capabilities on main

### App and navigation

Arcana Next is a vanilla ES-module application with hash routing and no frontend build step. The main navigation and tool directory are defined in `next/core.js`; `next/app.js` coordinates the views. Current tool directory includes Pathfinder, Build Studio, pet Compound, pet Affix Cost, ML XP Planner, ML Farming Comparator, Guild Skill Tree, Retaliation Planner, and Skill Trees. Other areas include Codex, Handbook, Season 3 Playbook, Player Guides/Community, News, Builds, Guilds, LFG, Season Records, feedback, farming checklists, profile, theme settings, and admin functions.

The Next UI includes a mobile-first shell, theme tokens and admin design controls, local player display preferences, recent tools, PWA installation affordances, and a 12-locale language selector. The app still depends on same-origin server APIs and persistent server storage; it is not a drop-in static GitHub Pages app.

### Season 3 Playbook and editorial workflow

The current Playbook work is the merged sequence:

- [PR #103](https://github.com/fytchx/Arcana/pull/103): added the Season 3 Playbook to Arcana Next.
- [PR #104](https://github.com/fytchx/Arcana/pull/104): corrected contributor credits and homepage description.
- [PR #105](https://github.com/fytchx/Arcana/pull/105): launched the Playbook and separated Player Guides.
- [PR #106](https://github.com/fytchx/Arcana/pull/106): added theme-aware class/topic marks, trims, custom icons and screenshot controls to Player Guide cards/editor.
- [PR #108](https://github.com/fytchx/Arcana/pull/108): made community Player Guides account-owned and editable, with author removal/restoration and My Player Guides. The legacy AD and Retaliation drafts require the owner-only import action to become account-owned posts.
- [PR #109](https://github.com/fytchx/Arcana/pull/109): corrected Live publication labels and ensured public navigation uses actually published pages.
- [PR #110](https://github.com/fytchx/Arcana/pull/110): restored all published pages to the Playbook directory/next sequence, moved Harmony overview into the class chapter with a targeted migration, and added Handbook next/return fallbacks.

The Guidebook API keeps published content separate from editor drafts. The server enforces `handbook:edit` and `handbook:publish` capabilities, checks request origin for mutations, requires an expected revision to prevent overwriting another editor's changes, serializes writes, and saves atomically. Published versions are retained in per-page history (up to 25). The server uses a versioned seed-structure migration; the current code declares structure version 4 and preserves owner-edited text when moving approved pages. Owner-only contributor management is separate from ordinary editor permissions.

The public reader gets published pages; editors can receive draft/editor data. The actual mutable Live page records are held in Railway's persistent `/data` storage and are not part of this GitHub checkout. A public API fetch was unavailable in this audit, so this report verifies the code and deployment records, not the current text of every live page. No private editor data or Railway volume was accessed.

### Login and the uploaded Guidebook note

The uploaded `Guidebook Fixes and Login.txt` describes a Test-preview handoff for PR #102. It says the Guidebook overview was fixed and that the Test environment exposed Google sign-in. That is not the current Live workflow.

On current main, sign-in buttons are rendered from `/api/account/me` provider availability. The server supports Google and Discord when each provider is configured. Google login uses state and nonce checks plus ID-token signature/claim validation; session cookies are HttpOnly, SameSite=Lax, and Secure on HTTPS. Signing in does not itself grant Guidebook editing rights: the account must also have the relevant editor/publisher capability. The Test-only observation that Google was the sole visible provider must not be generalized to Live.

The old PR #102 editor copy still describes publishing to Test and is stale relative to main. Current main/Live is the intended editing and publishing surface. Keep Test and Live `/data` volumes separate.

## Pathfinder and calculator audit

### Current main model versus older preview research

The mainline history is distinct from the preview research: [PR #76](https://github.com/fytchx/Arcana/pull/76) merged the 185–500 one-shot calculator as `b2d7319`; [PR #78](https://github.com/fytchx/Arcana/pull/78) changed it to the current-to-target journey planner as `f1941b7`; [PR #79](https://github.com/fytchx/Arcana/pull/79) extended main to ML 1–500 with early player reports and disclosed estimates as `81368e2`. The newer PR #75 research remained on the separate Preview branch and was not folded into those mainline changes.

Current main uses `src/pathfinder-ml-xp.js` and the Hub record `data/estimated/mastery/ml-xp-journey-2026-10-30.json`:

- The model supports ML 1–500 and uses reported early values, interpolation, and a bounded empirical fit for higher levels.
- The early reported values are user-supplied observations (ML 2=78, 4=140, 5=156, 6=182, 7=208, 8=234, 9=260, and later values through ML 30 plus ML 42=4.2K). ML 23–30 and ML 42 are rounded display readings. ML 1/3 and most of ML 31–183 are modeled; ML 43–183 is particularly low confidence. The low-ML biome XP floor at 0.375× base is explicitly a hypothesis based on ML 10/30 card screenshots.
- ML 43–183 is explicitly very low confidence because observations are sparse.
- The highest progression-level screenshot value in this main/Hub model is ML 482 (displayed 2.3M).
- It assumes progression ML and fighting ML are the same in its simple model; its ETA is an idealized one qualifying kill per second, not measured farming time.
- This is an estimate, not recovered server logic. Tests establish implementation consistency and monotonicity, not game truth.

There is a **newer but separate experimental research line** that the current Hub estimate does not capture: [PR #75](https://github.com/fytchx/Arcana/pull/75), merged only into the old preview base `preview/season2-complete-guide-2026-10-27` (merge commit `0498008d719826adf1c1db4385af48f71d4c86f1`), not main. Its research document records 33 unique screenshot observations from ML 184 through ML 571. The observed progression MLs are 184, 210, 216, 234, 247, 250, 260, 262, 271, 284, 285, 290, 291, 297, 303, 304, 307, 310, 312, 315, 317, 328, 329, 332, 337, 355, 356, 377, 400, 420, 482, 559 and 571. **ML 450 is not one of the direct screenshot observations**; it falls between the observed 420 and 482 points and is estimated by the empirical fit. The displayed values are rounded (especially at million-scale values). Its degree-six curve is an empirical fit to those observations, not the server formula. It also separates progression ML from fighting ML and restricts the sampled biome-card XP model to fighting ML 180–500; it explicitly avoids asserting a hard cap above 500. Prior conversation records confirm that the user uploaded `MLxp.zip` on 2026-10-29 and that the earlier review counted 36 images, 3 duplicate pairs and 33 unique images. The archive itself is not in the Hub intake or current Library search, so this audit reconciles that prior review record with the committed research document and derived data rather than re-opening the original image files.

**Interpretation:** the available source trail supports discrete screenshot-observed values across that range, not direct observation of every single ML level. The user's later note about confirmation through 450 was not used as evidence. The current main/Hub model and PR #111 do not incorporate the PR #75 research improvements. Before reusing ML XP in Arcana Lite, reconcile the screenshot batch, preserve both model lineages, and decide which evidence can be promoted after source review. Do not silently replace the main model with preview research.

The 12 standard biome unlock levels hardcoded by the main model from config `2026-10-28-005` were cross-checked against the later Hub config `2026-11-13-009` and still match. That later config also contains The Elemental Conflux and The Convergence as special zones; the main ML model intentionally excludes those two. This cross-check supports the standard unlock gates only. It does not validate the XP-per-kill bases, the floor multiplier, the fitted progression curve, or current Season 3 behavior.

### Upgrade Costs / recipe freshness

- `src/pathfinder-upgrade-materials.mjs` identifies its recipe source as `2026-10-17-001`, generated from `IdleArc_Upgrade_Materials.xlsx`. Its header claims exhaustive validation against 4,680 spreadsheet rows. The Hub source registry still marks that original spreadsheet **pending independent review**; therefore the validation claim is recorded as a code/source claim, not independently rechecked in the Hub. The Google Drive connector is disabled by admin in this environment, so the original October workbook could not be reopened during this audit. A separate August Library workbook was found and indexed, but it is not a substitute.
- The module includes four later direct Forge observations from 2026-10-28. Its own comment says these override only those four rare-material steps and must not be extrapolated across A1–A30.
- A separate older Library workbook, `IdleArc_Gear_Upgrade_Costs_Clean.xlsx` (uploaded 2026-08-28), contains 100 base rarity-enhancement rows but no monster-material recipes. Its Notes tab explicitly marks the Uncommon 0→1 row and Legendary 0→1 through 2→3 rows as inferred from cropped screenshots. It is not the October 17 `IdleArc_Upgrade_Materials.xlsx` referenced by the current module and must not be substituted for it.
- The server recipe cache validates structural completeness and a non-empty `sourceVersion`, preserves a previously validated snapshot, and refuses to synthesize missing costs. These are useful fail-closed safeguards. It does not, by itself, prove that the source is current for Season 3 or enforce a season/config compatibility matrix.
- The separate verified item snapshot used by upgrade map/rarity/compare is dated 2026-10-21. Treat it as historical until rechecked against the latest source.
- The current Pathfinder UI fetches `/api/pathfinder/recipes`; material ordering also fetches `/api/search/catalog`. These are backend dependencies, not static files.
- `src/pathfinder-timeline.js` constructs six normal tiers (`T1`–`T6`) and 30 awakening ranks (`A1`–`A30`). `next/pathfinder.js` in PR #111 separately asserts exactly six normal and 30 awakened stages. The checks fail closed, but the stage schema is hard-coded rather than data-driven.
- The source explicitly says there is no slot argument in the recipe model; `recipeSlotStatus()` returns `not-verified` when slot-cost metadata is absent. Therefore the current multi-slot view is one shared route multiplied by quantity, not independent slot-specific pricing. Do not infer ring/amulet/weapon multipliers.
- The recipe cache refreshes hourly and retains a previously validated snapshot if the upstream refresh fails. Its structural validator checks a non-empty `sourceVersion` and minimum row counts; it does not require season, game-version, config-revision or expiry metadata. A stale snapshot can remain usable without a player-facing stale-data warning.
- Material grouping is comparatively careful: `src/pathfinder-material-groups.js` does not infer biome/tier from a material name. Unresolved sources remain explicitly unverified instead of being assigned to a guessed biome.

### Failure, refund and pity scenarios

The min/average/maximum upgrade-cost display depends on a separate **conditional** model in `src/pathfinder-failures.js`, sourced from `2026-10-17-001` plus a limited October 9 attempt observation. It models a 30% failed-attempt refund, a 50% failure-chance acceleration threshold, and a 1.5× pity-progress multiplier above that threshold. The source comments explicitly say pity reset/guarantee semantics are not independently verified and that carry-over between upgrade steps is unverified; the model starts fresh pity on new steps except for the entered count on the first paid step. The displayed expected and pity-ceiling costs are conditional on those assumptions, not guaranteed game outcomes. Preserve the disclosure and do not present them as exact.

### Older Pathfinder progression engine and Classic UI

The mainline Pathfinder is more than the single-item slider:

- `src/pathfinder-engine.js` is a pure calculation layer. It parses recipe stages, quotes a route, aggregates material requirements and can plan several equipped items independently. It uses BigInt-safe totals and emits warnings when a verified recipe row is missing.
- `src/pathfinder-views.js` contains a Build Studio-linked gear progression planner. Each equipment slot can have its own current level and target stage/level. This is the existing implementation closest to a true independent per-slot route planner.
- That per-slot planner still applies the same base rarity/awakening recipe schedule to each slot. The source explicitly says slot-specific price multipliers are not available/verified. Its slot selection must not be mistaken for slot-specific prices.
- `src/pathfinder-timeline-view.js` is the Classic swipe/slider experience. Its slot selector labels the farming checklist; the source does not make the recipe cost depend on the selected slot. Missing steps show “Verified recipe unavailable” rather than inventing a cost.
- `src/quick-tools-view.js` is a compact range calculator over the same engine. It applies one shared route to a quantity of items, groups materials by verified biome, and keeps unverified/special sources separate. Its own copy says there are no slot-specific prices or invented failure probabilities.
- The gear planner's material-rate section is a measured-material priority list, not a global ML-plus-material route optimizer. It requires measured monster rates and kill times.

For Arcana Lite, `pathfinder-engine.js` is a stronger calculation candidate than copying the PR #111 UI. Reuse it only after separating the Node/server data loader, validating the snapshot, and deciding whether Lite should ask for Build Studio gear or expose a simpler per-slot route table.

### PR #111 compact-tool prototype

PR #111 adds a shared Pathfinder page shell/sub-navigation, presets, a numeric quantity input, a selectable minimum/average/maximum estimate, biome-grouped monster/material presentation, and a grand-total material list. It preserves the existing ML XP journey and links to Classic Pathfinder.

Important limitations found in the actual branch:

1. **One route multiplied by quantity:** the UI applies the same start/end route to N equipment slots. It does not yet model a different route for each slot.
2. **Hard-coded recipe shape:** the page requires exactly six normal stages and 30 awakened stages. It fails closed if that shape is absent, which is safer than displaying partial costs, but a future game update can require an engine/schema change.
3. **Backend dependency:** it still fetches recipe and catalog APIs. It is not GitHub Pages-ready.
4. **Duplicate registry concepts:** the new `TOOL_REGISTRY` drives only the Pathfinder sub-navigation (Upgrade, ML XP, Classic); the wider app still uses `TOOLS` and `NATIVE_TOOLS`. It is a useful page-shell prototype, not yet one canonical registry for every tool.
5. **Classic link defect:** the branch points Classic Pathfinder to `/#/calculators/pathfinder`. Current `next/index.html` explicitly maps that legacy hash to the new `#/tools/pathfinder` page. It therefore does not reliably open the original slider. The correct destination on the current app is the Classic surface, e.g. `/classic#/calculators/pathfinder`. This should be fixed before any merge.
6. **Mobile test gap:** PR #111's source tests compare calculated values with the Classic view using a synthetic recipe fixture and test shell markup. The mobile job passes, but its existing Next mobile regression focuses on Guidebook/localization, while the Pathfinder mobile smoke exercises the Classic route. Add direct 360/390px mobile coverage for the new Upgrade Costs and ML XP pages before merge.

The PR's GitHub Actions run 47397589414 passed both source and mobile jobs. That is a successful code/test run, not proof of current recipe accuracy, static-host compatibility, or complete mobile coverage.

## Other Next tools and their data dependencies

The current directory also exposes several tools beyond the first Arcana Lite priorities:

- **Pet Compound:** `next/tools.js` calls `src/pet-simple-math.js`, which imports `PET_RULES_2026_10_09`. A direct comparison with config `2026-11-13-009` confirms the October 9 `pet_bonuses`, `pet_affixes`, `pet_evolve`, and existing compound rule values still match. The newer config adds `class_pet_wildcard_points: 16` and `hatch_compound.enabled: true`; the existing calculator does not consume those fields. The base tables are therefore still current in this comparison, but the tool does not represent the newer compound/hatch fields. The affix value projection remains an interpretation of `base_value + scaling_per_level`, not a verified server formula.
- **Pet Affix Cost:** `src/verified-pet-affixes.js` is an October 9, 2026 snapshot. Its own header says the linear `base_value + scaling_per_level` projection is an interpretation, not a verified server implementation, and it does not calculate reroll probabilities.
- **ML Farming Comparator:** `src/farm-compare.js` uses relative weakest/normal/strongest multipliers (0.9/1/1.1) from Murky Depths onward. Although its comment cites the Season 2 v1.3.1 patch notes, config `2026-11-13-009` independently contains `monster_position_progress` with `enabled: true`, `min_biome_order: 3`, `weakest_pct: -10`, and `strongest_pct: 10`. The relative factors therefore match the latest indexed config snapshot. The comparator still relies on player-entered kill times and makes no absolute XP or time-to-kill claim.
- **Build Studio / Skill Trees:** `src/verified-class-skills.js` identifies its static class-skill snapshot as config `2026-10-30-007` (90 skills, 15 branches, five classes). Treat it as a dated snapshot, not a live feed. The passive-tree data is also embedded as a snapshot and needs its own provenance check before extraction.
- **Guild Skill Tree:** `src/guild-tree-data.js` is dated October 9, but its complete `skill_tree` and `arcstone_boost` objects match config `2026-11-13-009` exactly. The pure `src/guild-tree-engine.js` is a viable static extraction candidate, subject to carrying that source/version metadata forward.
- **Retaliation Planner:** `next/retaliation.js` is self-contained and uses local storage, but its source comment claims digit-level verification against November 2026 in-game breakdowns. The preserved test only checks that hard-coded boss/farming presets reproduce rounded target values within 0.5%; the available prior conversation record contains a requested live spot-check target of 16.83qa average, not the original screenshots or raw breakdown values. Treat the formula as a working model with an unsupported verification claim until the underlying game screenshots/breakdowns and assumptions are recovered. Do not present the current test as independent proof.

## Build Studio, Skill Trees and item snapshot freshness

The current Next Skill Trees entry routes into Build Studio. Its `next/studio-data.js` is explicitly generated from the 2026-10-30 game config and contains 40 items, five classes with three branches and 18 skills each, and 200 passive rows. The later Hub diff from config `2026-10-30-007` to `2026-11-13-009` contains 82 changes, including 41 passive-tree value changes, four class-skill description changes, a class-skill-cap table change, 12 secondary-implicit range changes across Greatsword and Pathfinder Treads, itemization changes, and new pet/convergence config fields.

Confirmed examples still stale in Build Studio:
- Archer **Archery** remains 5% attack damage per rank; the later config says 8%.
- Mage **Unstable Energy** omits the additional 2% Magic Blast damage per rank.
- Rogue **First Strike** still describes up to 50% across boss fights; the later config says up to 30% in boss fights and up to 75% elsewhere.
- Druid **One Soul** remains 5% pet damage per rank; the later config says 6%.
- Passive row 28's Life on Kill node is still 6 per point in the generated Studio data; the later config says 8. The Hub diff records 41 passive-tree per-point changes in total.

The separate legacy `src/tree-engine.js` imports `src/verified-class-skills.js` (config 2026-10-30-007) and `src/verified-passive-tree.js` (October 9 snapshot). These are also dated snapshots. The current Next Build Studio uses its own October 30 generated `studio-data.js`; do not assume the legacy tree engine and Next Studio share the same source revision. The updated `class_skill_caps` table is present in the latest game config, but it is not part of the current Build Studio data contract identified in this audit.

The Next Pathfinder Rarity Reference and Compare pages import `src/verified-item-snapshot.js`, whose header identifies it as an October 9 config snapshot. A direct normalized comparison against config `2026-11-13-009` found two stale secondary-implicit records: Greatsword (item ID 28) now has a Strength secondary implicit with ranges T1 2–6, T2 6–14, T3 14–25, T4 25–36, T5 36–48, T6 48–60, while the old snapshot has no secondary stat; Pathfinder Treads (item ID 45) retains `gold_exp_gain`, but its secondary ranges changed from 1–2 / 2–3 / 3–5 / 5–8 / 8–10 / 10–12 to 3–4 / 4–5 / 5–7 / 7–11 / 11–18 / 18–20. The primary implicit ranges for all 40 items match after normalizing field names. The old snapshot's tier-upgrade costs, failure chances, and tier-upgrade materials also match the latest config exactly. The Compare page omits the Greatsword secondary stat and displays stale Pathfinder Treads secondary ranges until the snapshot is refreshed.

Build Studio also hard-codes `MAX_LEVEL = 550`, while the preview ML screenshot research includes observations at ML 559 and 571. It is not yet established whether 550 is an intentional build-planning cap or a stale UI ceiling; do not silently use it as proof of the game's maximum ML.

## S2/S3 data risks visible from Arcana Next

Several Next tools still embed dated data/mechanics directly in modules:

- ML XP: screenshot-calibrated model in main, with a separate newer preview research line.
- Upgrade recipes: source version 2026-10-17-001 plus a few later step overrides.
- Item baselines: 2026-10-21 snapshot.
- Pet affix definitions: 2026-10-09 config snapshot; the module explicitly calls its linear level projection an interpretation, not server implementation, and excludes reroll probability.
- ML farming comparator: comments identify the relative weakest/strongest monster XP multipliers as Season 2 patch-note mechanics.

These are candidates for extraction/reuse only after their provenance and current-season compatibility are checked. The UI and pure calculation logic are more reusable than the embedded snapshots or API assumptions.

A branch sweep found the two relevant unmerged workstreams: PR #102's older Guidebook Test branch and PR #111's compact-tool prototype. Other matching Next/Playbook/tool branches correspond to the merged mainline releases or historical backups. A repository search did not find `fytchx/Arcana-lite`; it remains an intended destination, not an existing repo.

## Arcana Lite implications

The target remains a separate public `fytchx/Arcana-lite` repository for static GitHub Pages hosting, with no Railway/backend dependency. PR #111 is a reference implementation only; it is not the destination and must not be merged as a substitute.

Reuse selectively:
- mobile layout and visual patterns from Next;
- pure calculation functions after isolating them from Node/server modules;
- clear fail-closed behavior for incomplete inputs;
- the distinction between Classic Pathfinder and the newer multi-step planner.

Rebuild/replace as needed:
- the data transport and snapshot format;
- a single canonical tool registry;
- version/season/schema compatibility checks;
- the ML model selection and evidence display;
- the recipe engine's hard-coded stage-count assumptions.

Each Lite dataset should carry game version, season, config revision, schema version, source type, verification state, capture date, and supersedes reference. Keep historical snapshots. If a tool's required dataset is stale or incompatible, show the limitation or disable the result rather than silently calculate from S2 values.

## Safety boundaries and next audit step

- No Arcana PR was merged, no Railway deployment was triggered, no live or Test `/data` volume was read or changed, no account was accessed, and no Fandom edit was made.
- Keep PR #111 draft/reference-only pending the link correction, direct mobile tests, data freshness review, and owner approval.
- Do not merge PR #102; it is the older Test workflow and is superseded by current main.
- Continue working backward from these Next dependencies into the underlying source files, Hub datasets, and raw intake. Reconcile the ML screenshot research and upgrade spreadsheet before deciding what data can ship in Arcana Lite.


## Follow-up source reconciliation — 2026-12-04

A second pass compared the remaining Next tool data against the latest indexed Hub config `2026-11-13-009` and inspected the planner tests and prior verification trail.

- Build Studio's 40 item identity records (name, type, slot, two-handed status, and allowed classes) match the latest config after normalizing empty class lists. Its separate item-stat reference remains stale for Greatsword and Pathfinder Treads as detailed above.
- Build Studio still embeds the October 30 class/passive data: four class skill descriptions differ from the latest config and 41 passive node values differ. The passive changes are concentrated in Life on Hit and Life on Kill. Its embedded pet calculator data also reflects the October 9 pet tables; those base values still match the latest config, but the newer compound/hatch fields are absent.
- The latest `class_skill_caps` table contains 28 aggregate cap definitions and is not represented in the current Build Studio data contract. This is a feature/data-coverage gap, not evidence that individual skill allocation caps are wrong.
- The Guild Skill Tree source and latest config match exactly, including Arcstone boost tiers.
- The ML Farming Comparator's 0.9/1.1 multipliers are corroborated by the latest config's `monster_position_progress` values; its source comment can be updated from S2-only wording.
- The Retaliation Planner's formula verification is not supported by preserved raw evidence. The existing test checks internal output against hard-coded rounded example targets; it does not independently establish the game formula. The previous conversation record only documents the requested 16.83qa example spot-check target, not the underlying screenshot or raw breakdown.
- The current Build Studio `MAX_LEVEL = 550` is a character-level UI limit. ML screenshot observations above 550 do not, by themselves, prove that this character-level limit is wrong.

No Arcana source code, PR state, Railway service, `/data` volume, user account, or Fandom page was changed by this follow-up. These are audit/documentation findings only.


## Classic source lineage — backward audit, 2026-12-04

The Classic app is not a clean current-data fallback. Several of its shared modules are older snapshots, and some Classic-only tools have separate data/provenance.

- **Class and passive trees:** `src/app.js` `loadTrees()` calls `normalizeTree({})` and explicitly avoids the old `/game-assets/skill-tree` export. `src/tree-engine.js` consumes fixed `VERIFIED_CLASS_SKILL_TREES` (config `2026-10-30-007`) and `VERIFIED_PASSIVE_TREE` (October 9). The same four stale class descriptions and 41 passive value changes therefore affect Classic as well as Next.
- **Classic Build Studio base item data:** `src/build-studio-data.js` identifies its source as October 9. Its 40 item names, slots, two-handed flags, and class restrictions match config `2026-11-13-009`; its Drop Bonus tables do not fully match. Only two definitions differ: Vampiric / Life on Hit changes at T6–T9 from 8–11 / 11–15 / 15–21 / 22–30 to 8–20 / 20–40 / 40–70 / 70–110; Draining / Life on Kill changes at T6–T9 from 40–60 / 60–90 / 90–134 / 134–200 to 60–180 / 180–480 / 480–1050 / 1050–2100. Other Drop Bonus definitions match the latest config in this comparison.
- **Private Upgrade Optimizer:** `src/upgrade-optimizer-tier-data.js` has 40 items and source label `1.3.8 / 2026-10-21-003`. A normalized comparison against config `2026-11-13-009` found all primary implicit ranges current and all secondary ranges current except Greatsword: its six Strength ranges remain 1–3 / 3–7 / 7–13 / 13–18 / 18–24 / 24–30, while the latest config is 2–6 / 6–14 / 14–25 / 25–36 / 36–48 / 48–60. Unlike `verified-item-snapshot.js`, the optimizer's Pathfinder Treads secondary ranges already match the latest config. The optimizer source is gated by `site:manage` in `server.mjs` and hidden from the ordinary navigation; it is not currently a public Next tool.
- **Rune data and Labs:** all 24 entries in `src/rune-words.js` match the latest config's `rune_words.words` exactly. The seven rune family names and primary/secondary stat identities also match the latest config's `rune_scaling.types`. `src/labs-engine.js` is a local loadout/grid and pet-schema engine; its own header explicitly says numeric Hatch Bonus scaling is not implemented. It does not calculate the full rune stat-scaling formula. Its nine `RUNE_GRID_STAGES` are hardcoded from a stated in-game expansion table and are not present in the November 13 game-config JSON; preserve that separate provenance rather than claiming the config verifies them.
- **Classic pet/Labs snapshot:** `src/verified-game-data.js` is an October 9 data-only snapshot. It contains the pet-affix base values and the union of hatch-bonus stat names, but not the current per-affix `weight` metadata or rarity-specific hatch bonus rows. The actual Compound and Affix Cost calculators use their separate pet snapshots. Their projected affix values remain an interpretation of config scaling fields, not verified server behavior; do not treat the Labs schema as a numeric pet simulator.
- **Manual Damage Formula:** `docs/damage-formula.md` documents a test-release calculator based on supplied October 23 Attack, Pet, and Retaliation breakdown screenshots plus an older damage engine. It explicitly says the result is not bit-exact, stage rounding and pet pre-bonus base derivation remain unresolved, and production promotion was not authorized. Hub record `data/estimated/combat/manual-damage-model-2026-10-23.json` also marks it `estimated` and `latest_client_verified: false`. This is a better-documented working model than the Next Retaliation Planner's unsupported 'verified to the digit' comment, but it is still not a verified server formula.
- **Damage Lab:** `src/damage-lab.js` explicitly labels itself experimental and hypothetical, assumes independent crit/double-hit/double-damage chances, and warns against using its output as a guaranteed in-game DPS increase. Keep it separate from any verified calculator.
- **Static Lite boundary:** local calculation modules can be extracted without Arcana's account/community backend, but the current Arcana app is not itself a self-contained static bundle. `README.md` documents remaining proxies to Guild Directory, LFG, and external artwork services; account builds, guides, community, guild hub, Wiki publishing, and admin functions depend on server endpoints and/or the persistent `/data` volume. A Lite build should copy only selected pure engines and refreshed data, then provide its own small shell and local-only persistence. Do not copy the Classic app wholesale or point GitHub Pages at the existing root app expecting backend features to work.

No Arcana code or deployment was changed during this backward audit. Findings are source comparisons and architecture notes only.


## Latest evidence version and optimizer qualification — 2026-12-04

The data baseline used throughout this audit is the latest game config currently indexed in the Hub: Android client 1.3.16 / build 177 and the November 20 traffic captures both returned the same 643,879-byte config, version `2026-11-13-009`, SHA-256 `b67a7160fd68d33b93b71a6208c46daeb575d602af7ff577c986f1bd35286e5c`. This establishes the latest indexed evidence in the Hub, not a guarantee that the live server has not changed since the capture. See `docs/CLIENT-1.3.16-AND-CONFIG-2026-11-20.md` and `docs/CLIENT-1.3.16-STATIC-INVENTORY-2026-12-02.md`.

Additional Upgrade Optimizer checks:

- All 26 ordinary equipment-affix definitions in `src/upgrade-optimizer-projections.js` (ID, name, prefix/suffix type, stat, base min/max and applicable equipment types) match the November 13 config exactly.
- The optimizer's projected affix/item growth is still explicitly an estimate. Its code hardcodes projection constants and says executable server rounding/capping order is unavailable; it does not claim exact rolled values. The latest config's `affixes` array contains base definitions, not the full projected growth/rounding model.
- The optimizer reuses `pathfinder-range.js`, `pathfinder-failures.js` and `pathfinder-material-groups.js` for costs. Its cost recommendations therefore inherit the Pathfinder recipe source/provenance and conditional failure/pity assumptions described earlier. The October 17 source spreadsheet remains pending independent review.


## Static dependency map for the initial Arcana Lite scope — 2026-12-04

The Hub's current Lite decision is limited to three tools: (1) ML XP current-to-target planner, (2) multi-slot Upgrade Costs planner with independent per-slot targets/routes and material totals, and (3) the original slider-based Classic Pathfinder as a separate view. This is not a plan to copy the full Arcana application.

| Lite tool | Reusable browser-side logic | Data/runtime requirement | Assessment |
|---|---|---|---|
| ML XP | `src/pathfinder-ml-xp.js` (pure module; includes calculation, view and localStorage helpers) | No API. Preserve the main ML1–500 simplified model's estimated labels and source/confidence notes. | Lowest-risk first extraction. |
| Classic Pathfinder slider | `src/pathfinder-timeline.js`, `src/pathfinder-timeline-view.js`, `src/pathfinder-range.js`, `src/pathfinder-failures.js`, `src/pathfinder-material-groups.js`, `src/pathfinder-material-view.js`, `src/pathfinder-zones.js`, plus `src/pathfinder-engine.js` | Requires a complete static recipe snapshot and a material/monster catalog for biome grouping. Failure/pity outputs remain conditional estimates. | Reusable after data packaging and a clear estimate label. |
| Multi-slot Upgrade Costs | `src/pathfinder-engine.js` and `src/pathfinder-views.js` already support independent equipment-slot progression routes; `src/pathfinder-range.js` supplies shared range totals. | Standalone UI must be separated from Build Studio equipment state. Requires the same static recipe/catalog data as Pathfinder. | Use the Classic per-slot engine, not PR #111's single shared route × quantity prototype. |

### Backend and asset dependencies to remove

- Next `next/pathfinder.js` fetches `/api/pathfinder/recipes` and `/api/search/catalog`. Neither endpoint exists on GitHub Pages. The first is served by the Node-only `pathfinder-recipe-cache.mjs` and `pathfinder-upgrade-materials.mjs` pipeline; the latter proxies the external Guild Directory Beta catalog and may add records from the legacy art atlas. Bundle a versioned JSON recipe snapshot and a curated local material/monster catalog instead.
- `pathfinder-upgrade-materials.mjs` uses Node `zlib` and a compressed spreadsheet-derived overlay. It cannot be imported by a browser-only site. Its data must be exported to ordinary JSON at build time after the original October 17 workbook has been independently reviewed. Do not replace it with the distinct August workbook.
- `pathfinder-recipe-cache.mjs` writes to the Railway `/data` volume and can retain an older validated response after refresh failure. Lite needs a static, immutable, versioned data file with visible source version/date and a manual refresh process; it cannot inherit the server cache's freshness behavior.
- `next/codex-data.js` is generated from config `2026-10-30-007` (built 2026-11-01) and contains 403 entries. It is stale against `2026-11-13-009`: its Greatsword Strength range, Pathfinder Treads Gold/EXP ranges, Vampiric and Draining ranges all show the old values. Next uses this module for local Codex artwork/facts while separately fetching the catalog for material-source grouping. Do not copy it into Lite as current; regenerate or build a small curated catalog from the latest verified config.
- `src/assets.js` requests `/official-art/manifest.json` and legacy `/game-assets/*` paths. Static Lite should use local, reviewed image files and local paths only. Do not depend on the old Arcana art proxy, external Guild Directory catalog, LFG, Guidebook, account endpoints, or Railway `/data`.

### Required data gate before building Upgrade Costs

The October 17 `IdleArc_Upgrade_Materials.xlsx` remains pending independent review; its Google Drive connector is unavailable in this environment. Arcana's compressed module claims validation against 4,680 rows, but that claim is not a substitute for re-opening and reconciling the workbook. Until the original bytes are available, the recipe model is reusable code with unresolved source verification, not a newly certified Lite dataset. The existing August workbook is a different historical source and has explicit inferred rows.

Material grouping must continue to fail closed: if a monster/material source cannot be mapped from the bundled catalog, display it as unverified rather than guessing a biome from the name. Any sourceVersion older than the chosen Lite release baseline must be visible as old data, not silently treated as live.

### Recommended extraction order

1. Build the static shell and extract ML XP first; it has no backend dependency and its estimates can be labeled accurately.
2. Obtain/review the October 17 workbook and reconcile it against the latest indexed game config before exporting a static recipe JSON.
3. Extract the Classic per-slot progression engine and slider view from the pure modules, then package the material catalog and only the required local icons.
4. Add mobile tests for independent per-slot targets, quantity, grand totals, material source grouping, missing catalog entries, and stale/missing recipe snapshots.

No Lite repository was created and no Arcana code, PR, Railway service, or Fandom page was changed by this planning pass.


## Owner clarification — Upgrade Costs slot behavior (2026-12-04)

The owner confirms that **all equipment slots use the same upgrade cost schedule**. The planner has 11 equipment slots, and each slot is configured independently with its own item level and quantity; quantity is capped at **11 items per slot**. For each slot, calculate the selected level's route from the shared recipe schedule, multiply by that slot's quantity, then aggregate all slot totals. No per-slot price multipliers are required. The lack of a slot argument or slot-cost metadata in the recipe source is expected and is not a data anomaly. This clarification supersedes earlier audit language that described identical slot pricing as unverified or suggested it should not be treated as a confirmed mechanic.

This owner-confirmed UI/game mechanic does **not** independently verify the underlying October 17 recipe workbook, its 4,680 rows, or current-season freshness. The workbook remains a separate source-review gate.
