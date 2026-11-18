# Arcana Player Guidebook — remaining work audit
**Reviewed 2026-11-17. Status: working audit; no content publication or Arcana code change authorized by this report.**

## Evidence and scope
- Read `START-HERE.md`, `context/PROJECT-STATE.md`, `CATALOG.md`, `arcana/season-guides/README.md`, `EDITORIAL-MAP.md`, `REVIEW-QUEUE.md`, and `GEAR-AUTHOR-NOTES-2026-11-16.md`.
- Inspected `fytchx/Arcana` branch `preview/season-guidebook-2026-11-16`, head `19efbcd8fd8d466ef7f5ec0ec8a94b524d2a51c7`. Git comparison `main...preview` shows 10 commits ahead, 0 behind. Draft PR #102 is open and unmerged. Separate Railway `Arcana-Test` is attached to the preview branch; live `main` unchanged.
- Source: `next/guidebook-content.js`, `next/guidebook.js`, `next/guidebook-editor.js`, `src/guidebook-server.mjs`, `next/handbook.js`, `next/app.js`, `next/admin.js`, and test files. Current data volume contents and user's actual signed-in session were not inspected. No hands-on Android authenticated editor test in this audit.

## P0: Fix before serious writing on phone
- [ ] **Verify account capabilities on a real login.** Preview-only Google Admin mapping was deployed, but user's actual refreshed `/api/account/me` capability has not been observed.
- [x] **Draft visibility and publication semantics implemented.** Seed pages initialize as drafts; the reader API exposes only `ready` pages, and editor-only drafts are returned only to accounts with Handbook edit permission. The public Test overview hides empty draft chapters. Keep publication separate from editor preview.
- [x] **Autosave / unsaved-edit protections implemented.** The editor autosaves valid drafts, keeps local recovery for incomplete/failed saves, warns before leaving unsaved edits, and has an export/backup action. [ ] Verify the end-to-end save/reload/recovery flow on a signed-in phone-sized session.
- [x] **Admin manager implemented.** A Guidebook tab is available in Admin for accounts with Handbook edit permission, with chapter grouping and Add page/edit actions. [ ] Confirm the owner's signed-in Test account sees the tab.
- [x] **Editable structure implemented.** The editor exposes page order, chapter, status, and related-page controls; empty draft chapters stay hidden from readers.
- [ ] **Actual authenticated editor roundtrip remains.** Latest source and mobile CI pass, and the public overview has been browser-verified. Test signed-in editor open → type → autosave → reload → Test preview → linked reading → discard/restore, including mobile tables and concurrency conflicts.

## P1: Content architecture and author reviews
- [ ] Keep Handbook as mechanics, Fandom as reference, Guidebook as bylined player strategy, and Arcana tools as calculators/planners.
- [ ] Reinforce two owner principles via contextual, unique decisions: (1) prepare from day one, pick a direction but preserve RNG-driven pivots by protecting possibly useful drops; (2) never stop pushing ML unless an intentional detour can justify the cost. Avoid repeated introductory sermons.
- [ ] Decide whether to split long `Gear`, `Pets`, `Runes`, and `Rogue` into two shorter pages each after mobile reading review. No automatic splitting.
- [ ] Remove repeated season disclaimers; give each page a consistent reviewed-for-season and last-reviewed field.
- [ ] `Starting a New Season`: final step order, early risk checklist, actual Season 3 carryover/unlocks/Arc Pass, protected loot, ML50 Torch early Forge investment, smart on-ramps to class/build pages.
- [ ] `Choosing a Class`: concise class- vs damage-stance comparison, how RNG-driven pivots work, class recommendations grounded in evidence, incoming Archer/Druid author cross-check, direct class links.
- [ ] `Grinding Monster Level`: actionable when-to-backtrack test, one-shot & KPS/XP examples, Frenzy extra kills, useful upgrade cost tradeoffs, link to Pathfinder ML XP / farming / upgrade planners.
- [ ] `Gear`: user-authored defensive-base vs special examples; AD/Druid vs Harmony Archer slot priorities; 2H offhand cost; Torch threshold; safe rare crafting; reforge timing and keeping special bases; Frenzy catalyst concentration; Session Stats. Check contradictions below. Original Claude draft remains preserved.
- [ ] `Runes`: starting safe rune-size protection rule (1x1 vs 1x1+1x2+2x1); exact Rune Words recipes, shape/placement and levels, build-specific priorities and presets; check Premium settings.
- [ ] `Pets`: actual early Four Pet/Legendary decisions, explicit worked compounding/equalisation example, Hatch Bonus vs ACS affix, clear actions for selling/sacrificing/compounding, 1.3.15 batch hatching and Bulk Reforge protections, author 2K eggs anecdote with scope.
- [ ] `Rogue`: fill empty Setting up Rogue and Endgame headings; remove visible internal section “What I'm not sure about” after resolving it privately; verify ACS/goblin/refund claims; make branch/skill/equipment sequence actionable; add switch checklists; avoid pre-empting Archer/Druid contributor guidance.
- [ ] `Archer`, `Druid`: obtain contributors' original drafts, verify mechanics, preserve bylines and voice, coordinate any disagreements. Decide future Mage/Warrior standalone chapters only after reading gap review.
- [ ] `Retaliation Warrior`: audit existing published guide's accuracy, contextual link and ownership; link rather than duplicate until a migration policy is agreed.
- [ ] Empty Advanced Strategies chapter: either hide until enough source content exists, or populate from genuinely useful approved endgame/optimization material, not filler.

## P1: Mechanical/source verification queue (no silent correction)
- [ ] Reforge output ceiling and input lowest rarity; Infernal-after-ML260 claim vs the current Handbook's drop-only claim.
- [ ] Torch tier/awakening prerequisite slots, whether offhand counts; differences from A5 set-bonus thresholds for 2H users; Torch Forge preparation at ML50.
- [ ] Frenzy base-roll target ~15–20 vs Oct 30 config T9 base 11–15; catalysts, ~100% Frenzy from 1–3 pieces; preserve as author strategy not universal guarantee.
- [ ] Retaliation 100% block by around A6 depends on build; special equipment Defense comparisons; Wardplate/ACS trade-off.
- [ ] Pet shards from Goblin invasion; ACS affix path/count; Legendary hatch thresholds; Equalisation, selling vs sacrificing; 1.3.15 batch/reforge behavior.
- [ ] Rune families, primary/secondary bonuses, shape sizes and Rune Word recipe names vs current config; update the protective Auto-Salvage rule.
- [ ] Current Season 3 pass price/rewards and carryover, ML unlocks (incl. Torch 50), gold vs materials, character/class skill refunds, current Magic blast/Arcane Surge and class skill behavior.
- [ ] Which convenience features are Premium and Auto-Preset unlock price/activities; rare crafting costs and material availability.
- [ ] Treat 2026-10-30-007 config as verified for **that date**, not proof of current new-season mechanics. Use new config/game or screenshots for changes and track disagreements.

## P1: Links, editor reference tooling, and site navigation
- [ ] Add targeted inline Guidebook links in all pages: only `start-season` currently has direct inline links to other Guidebook pages (4); `choose-class`, `runes`, `pets`, and `rogue-explore` have zero inline tool or Guidebook links. `grind-ml` and `gear` have tools but no Guidebook inline links. Related-reading strips are not substitutes.
- [ ] Link to the real Handbook topics (not guessed IDs), current Fandom pages (verify latest XML/live status and asset state), and correct tools. There are **zero direct Fandom or Handbook links** in the seven source bodies as of this audit.
- [ ] Add Handbook topic/link picker, HTTPS/Fandom link insertion, and Guidebook-page picker with good labels to the Guidebook editor. Existing editor has topic menu for Guidebook pages and a tool menu, but lacks a general external link editor.
- [ ] Verify same-origin and external link behavior, mobile back/return, broken-link scanner, guided prev/next, correct chapter placement of Retaliation, no dead placeholders.
- [ ] Make Guidebook discoverable from appropriate Search/Directory/Handbook/Journal references and contextual cards, without making it dominate navigation.

## P2: Quality and release
- [x] Fixed the `loadGuidebook()` API-failure loop; failures now render a stable error state instead of retrying on each render.
- [ ] Evaluate mobile reading density, table folding, toolbar usability, accessibility, long-content scroll, draft conflicts and update handling on modest Android.
- [ ] Add editor review/approval tracking, revision history controls, contributor credit and backup/export of isolated `/data/guidebook/pages.json`; protect seeded defaults against inadvertent overwritten editorial changes.
- [ ] Decide translation strategy *after* English is approved; Guidebook currently uses English-only reader copy even though the main site has localized interface/Handbook.
- [ ] End-to-end QA: class links, Fandom/tool links, no private reviewer notes, screenshots, source/mobile checks, editorial sign-off. Require explicit owner approval for PR merge / production deploy; never publish Fandom automatically.

## Suggested sequence
1. **Make Test a safe writing workspace**: admin login, drafts/private status, autosave, manager/order/link editor, mobile edit roundtrip.
2. **Clean architecture and overlaps**: page-by-page audit; keep two principles as context-sensitive reminders; settle splitting and chapter order.
3. **Review mechanics and polish content**: verify numbers/gates using fresh sources and owner observations, remove unresolved editorial notes, fill Rogue/other holes.
4. **Bring in Archer and Druid**: retain authorship and resolve inter-guide differences; embed confirmed contextual Handbook/Fandom/tool links.
5. **Mobile review and owner approval**: read it all on the phone, verify editing and version history, then decide exactly what to publish and when.

**Open blockers:** Test-only Admin rule deployed but user's actual authenticated session not observed; Archer/Druid missing; unresolved conflicting mechanics; previews currently served publicly; hands-on authenticated editing not tested.


## Progress update — 2026-11-17

On Arcana preview branch `preview/season-guidebook-2026-11-16`, latest checked commit `f491d6d972b7bdd9210966676058d4e07895b6ba`, the approved overview/structure and mobile editor changes are deployed to Test. The public overview was opened in a browser; source and mobile CI both pass. The public reader exposes only explicitly ready pages, while imported seed entries remain editor-only drafts. The Guidebook Admin manager, autosave/recovery, ordering/status/related controls, and export are implemented. The Google sign-in handoff was opened, but successful authentication and the user's actual Admin capability were not confirmed; authenticated mobile editing/save/reload/restore remains the next verification. PR #102 is still draft and unmerged. No live deployment or Fandom publication occurred.


## Progress update — visual and class-page pilot (2026-11-17)

On Arcana preview branch `preview/season-guidebook-2026-11-16`, commits `442d21a` and `57b7238` are on draft PR #102. The latest Test deployment for `57b7238` reports SUCCESS. The branch remains 19 commits ahead of main, 0 behind; no merge or Live release occurred.

- Choosing a Class now has a short recommendation/compass, a direct route to the combined AD Rogue/Mage/Warrior guide, a general Harmony link, and a separate Player Guides link. Its revised copy removes cross-class setup instructions and describes a pivot without promising exact respec costs.
- Added a separate main-Guidebook Harmony overview; it links to the current Handbook stance reference and stays distinct from the pending contributor-authored Harmony Rogue page.
- Existing class and build emblems are used as guide markers on the class choice, AD guide, player-guide directory, and Retaliation guide. Text, tables, and build values remain editable and outside artwork.
- The AD page remains one guide for Rogue, Mage and Warrior. The external Retaliation guide remains a separate credited page with a visual header. Archer, Druid, and Harmony Rogue remain their own pending contributor entries; no contributor copy was fabricated.
- Seed refresh is conservative: only the exact untouched starter copies can take the revised title/answer/body. Those originals remain in source/history. Any user-edited copy is left as saved; user-selected ordering and related links are not migrated.
- GitHub source CI passed on the latest branch commit `57b7238`; the Guidebook/mobile smoke step passed on retry. The separate `next_mobile_locales.py` account-signout check failed twice waiting for the profile logout control, before it reached its Guidebook checks. It covers the existing profile route rather than Guidebook pages; treat it as an unresolved separate regression/check failure. Local Chromium could not launch in this sandbox (socket permission denied). No signed-in phone editor roundtrip has been observed in this session because this browser has no authenticated Arcana session.

Next review: confirm the Test preview from the owner's signed-in session; check the revised class choice, Harmony overview, and guide icons; then continue with actual authored Retaliation revision and preserve contributor drafts as they arrive. PR #102 remains unmerged and Test-only.


## Owner backup audit — 2026-11-17

Audited the owner-supplied `arcana-guidebook-backup.json` (revision 137, 13 page records) against Arcana Test branch `preview/season-guidebook-2026-11-16` at `d09e392` and current `main` `2343c8a`. PR #102 remains draft/open; the preview branch is 27 commits ahead, 0 behind. No Guidebook data volume or article content was changed during the audit.

### Confirmed structure and navigation defects
- The saved set has 10 pages in review and three contributor placeholders (Archer, Druid, Harmony Rogue); it has no Endgame article. The Endgame chapter exists in the source but has no page, so the overview does not expose it.
- The landing-page helper filters out both `systems-overview` and `grind-ml`; `grind-ml` is tagged `progression`, but no Progression chapter exists. As written, Systems & Progression is missing from the overview/normal chapter route despite being requested in the reading order.
- The Player Guides landing group can link Guidebook page records, but the dedicated Player Guides chapter renders the curated community-post list plus the static Retaliation link and Harmony overview; it omits local Guidebook guide records such as the combined AD draft and contributor placeholders. The current AD entry also uses a custom `hbText` article view rather than the same community guide renderer the owner requested.
- Harmony overview links to `#/handbook/stances`, but the current Handbook source has no `stances` page or chapter ID. Verify the intended actual target (the build-types/classes reference) before restoring that link.

### Content review notes
- `rogue-explore` is in the Player Guides chapter, but remains titled “Consider Rogue” and includes a mixed Rogue-only setup, partial Mage/Archer/Druid notes, a Retaliation duplicate, empty “Setting up Rogue” / “Endgame” headings and orphan link text. Reframe as one AD Rogue/Mage/Warrior article; preserve displaced prose in source/history and keep Retaliation in its separate bylined article.
- The transition, systems and conclusion bodies explicitly narrate the strategy/reference distinction; later owner direction requests that distinction through the page design and contextual links, without reader-facing repetition. Deep-dive drafts repeat “written from Seasons 1 and 2 / nothing known about next season” wording. Use one compact season update cue and remove internal review labels from reader-facing copy.
- The transition draft contains many S2-specific carryover, Arc Pass, unlock, Premium, pet-sale and Raeik claims. Retain only after current S3 verification. The Pets draft needs a scoped 1.3.15 batch-hatching/Bulk Reforge update; the Hub's APK comparison is client evidence only and does not confirm server-side rules.
- Gear claims still have the recorded unresolved Torch prerequisite, Infernal reforge rule, Frenzy-roll range, 2H offhand/set threshold, and A6 block caveats. Rune drafts need a single consistent keep-small-rune rule and more usable build-specific examples without implying every Pet Damage build should hoard nearly every rune.
- The linked Retaliation article remains the main-branch guide last marked 2026-11-02 / game 1.3.13, about 2,473 words, with a dated personal stat snapshot, a public “Still unconfirmed” section and “Coming next: Convergence.” It needs its requested revamp and current-season review; the Guidebook backup does not include that separate community guide record.

### Recommended next work
1. Fix the two route/collection gaps and add an Endgame page entry so the overview lists every approved path.
2. Put systems and ML progression on the one compact page the owner requested; keep the core playbook focused on the short class chooser and high-level route.
3. Decide the AD guide's storage/rendering path so it is a true credited Player Guide using the community guide format and can be curated through Admin's Player Guides feature manager.
4. Draft the AD guide from existing owner text and verified class skills. Defer S3-specific assertions until current sources are checked; do not fabricate contributor pages.

The owner confirmed the Test editor is useful and supplied revision 137 as the current content reference. This audit is advisory; no site, live, or Fandom changes were made.
