# Arcana Player Guidebook — remaining work audit
**Reviewed 2026-11-17. Status: working audit; no content publication or Arcana code change authorized by this report.**

## Evidence and scope
- Read `START-HERE.md`, `context/PROJECT-STATE.md`, `CATALOG.md`, `arcana/season-guides/README.md`, `EDITORIAL-MAP.md`, `REVIEW-QUEUE.md`, and `GEAR-AUTHOR-NOTES-2026-11-16.md`.
- Inspected `fytchx/Arcana` branch `preview/season-guidebook-2026-11-16`, head `19efbcd8fd8d466ef7f5ec0ec8a94b524d2a51c7`. Git comparison `main...preview` shows 10 commits ahead, 0 behind. Draft PR #102 is open and unmerged. Separate Railway `Arcana-Test` is attached to the preview branch; live `main` unchanged.
- Source: `next/guidebook-content.js`, `next/guidebook.js`, `next/guidebook-editor.js`, `src/guidebook-server.mjs`, `next/handbook.js`, `next/app.js`, `next/admin.js`, and test files. Current data volume contents and user's actual signed-in session were not inspected. No hands-on Android authenticated editor test in this audit.

## P0: Fix before serious writing on phone
- [ ] **Verify account capabilities on a real login.** Preview-only Google Admin mapping was deployed, but user's actual refreshed `/api/account/me` capability has not been observed.
- [ ] **Fix draft visibility and publication semantics.** All nine `SEED` pages are loaded into `published` entries by default, and `/api/guidebook` publicly serves them on Arcana Test. Seven say Working draft; two are contributor placeholders. The copy calls this a private editorial project but Test public pages are not access-restricted. Separate editor-only drafts and reader-approved pages; do not treat a preview button as production publication authorization.
- [ ] **Autosave / unsaved edits.** `next/guidebook-editor.js` has explicit save actions but no local autosave, unsaved-changes guard, or recovery. Add mobile-safe persistence, leave confirmation, reliable save error feedback, and a backup/export option.
- [ ] **Finish the editor manager.** `adminGuidebookTab()` exists but is not imported into `next/admin.js` / `next/app.js`. No visible Add page action in chapter reader, even though a manual `#/guidebook/new/<chapter>` route exists. Add list of drafts/review/ready/hidden, new page, and edit links.
- [ ] **Expose editable structure.** There are no editor controls to change `order`, `related`, `status` after import. Add chapter/page ordering, related reading, editorial state, and hide empty sections on reader view.
- [ ] **Actual editor roundtrip tests.** Prior phone-sized Playwright verified Guidebook home/Gear deep links and mocked logout. Test authenticated editor open → type → autosave → reload → publish-to-Test → linked reading → discard/restore, including mobile tables and concurrency conflicts.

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
- [ ] Fix `loadGuidebook()` API-failure loop: current catch resets `loadState='idle'` and synchronously rerenders, prompting another request on the next render.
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

On Arcana preview branch `preview/season-guidebook-2026-11-16`, commit `ffdf7b16e3651fc016ff5ca5c55f188ec980fb94`, the approved chapter order and landing overview are present in the reader/seed. The server initializes imported seed entries as drafts and returns `editorDrafts` only to accounts with Handbook edit permission; public readers receive only explicitly ready pages. Added a **Guidebook** tab to Arcana Admin for accounts with Handbook edit access, routing to the existing manager with per-chapter Add page and editor controls. This source change has not been runtime/mobile tested here; preview deployment and the user's actual signed-in editor access remain unverified. PR #102 remains draft and unmerged.
