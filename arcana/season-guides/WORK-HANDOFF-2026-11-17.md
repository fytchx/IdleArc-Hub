# Work chat handoff — Season 3 Player Guidebook
**Updated: 2026-11-17.** [Full owner-approved direction](DIRECTION-2026-11-17.md) and [remaining-work audit](REMAINING-WORK-AUDIT-2026-11-17.md).

## Current release status

## Player Guide ownership fix — 2026-11-18
PR [#108](https://github.com/fytchx/Arcana/pull/108) is merged and **LIVE VERIFIED** at `d33608157fdbb8bf7347859f14e346f573155984`. Source and mobile CI passed on merged-main run #1393. Railway deployment `a620b976-ce45-41e1-b404-beeb5669a9ec` reached SUCCESS, and `scripts/verify-release.mjs` verified the exact production SHA, /health, assets and public Wiki route. It removes the two legacy drafts from public Player Guides/home rendering and adds author edit, reversible removal/restoration, and My Player Guides controls. The owner-only “Import my two guides” action converts the retained AD and Retaliation drafts into account-owned community posts; the owner must sign in and click it once to assign their account author ID. No account records or Railway /data volume were modified. A pre-existing staged config-file change in Railway was left untouched.
The Season 3 Playbook and its supporting Player Guide/news changes are **LIVE and verified** on Arcana Next. PR [#105](https://github.com/fytchx/Arcana/pull/105) was merged into `main` as `a4e2fdea32b0fde0da24e29d9a3a30d442b32aa7`; Railway deployment `0d76209d-0d59-4ad1-998f-551da792c117` reached SUCCESS. Both `Arcana Checks / source` and `Arcana Checks / mobile` passed for the PR and merged main commit (main run #1385). `scripts/verify-release.mjs` passed against production and the exact SHA, confirming `/health`, root/assets and public Wiki routes. Live browser review confirmed the Player Guides list contains the updated Retaliation Warrior and combined Attack Damage (Rogue, Mage, Warrior) guides, and the new Zane-authored News article “A New Season, and the Next Step for Arcana” loads. The article starts featured; Admin News controls can feature or remove it from Home. Player Guides are independent of Playbook pages; Admin can feature/unfeature multiple static or community guides, and old build-card featuring is separate.

The release also includes the corrected homepage Playbook description and contributor object rendering. Test and Live `/data` volumes are isolated. Test-only editor changes and saved drafts remain on Test and were not copied to Live; never read or write Railway `/data` directly.

The previous Test work remains on `preview/season-guidebook-2026-11-16` (PR #102). For future code changes, start a fresh branch from current `main`; do not merge the preview branch wholesale. Continue from the live Playbook structure and do not reintroduce the old five-chapter design.

## Locked decisions
- First view: short Guidebook **overview + directions**, then prominent “If you're interested in learning how you can start Season 3 like a pro would, start here:” link.
- Reading order: Season 2 ends / Season 3 begins and change caveat → strategy vs verified Handbook/Fandom facts → class/build choice (highlight AD Rogue) → short gear/pets/runes introductions → ML vs Character XP, progression and biggest mistakes → full Pets, Runes, Gear guides → **separate Player Guides** → conclusion.
- Lead with two principles: **prepare/think ahead but let RNG shape the path**, protect potentially useful loot, resist impulse; and **never stop pushing ML without a worthwhile reason to detour or spend**. Do not repeat identical text in every chapter.
- **One Zane-authored AD guide for Rogue + Mage + Warrior**, listed under **Player Guides**, not an individual Guidebook Rogue page. Existing **Retaliation Warrior** also remains Player Guides. Different contributors write **Harmony Rogue, Archer and Druid** (not received); preserve bylines and never fabricate their guides.
- Guidebook is strategy; Handbook and Fandom are the confirmed mechanics/reference sources. Contextual Arcana tool links only where actually relevant. Keep the wording natural and concise.

## What to do next
1. Verify latest `Arcana` main and compare with preview branch before modifying anything. Preserve Railway Test and Live data. Test domain: https://arcana-preview-app-preview.up.railway.app/next#/guidebook .
2. **Safe editor implemented; verify it on the owner's signed-in Test session.** Seeded drafts are private from readers; autosave/recovery, editor status/order/related controls, Admin manager, and export are implemented. Still needed: authenticated mobile edit, save, reload, recovery, and revision roundtrip.
3. Rebuild the **preview** reader/navigation using the new sequence. Create short overview/CTA, correct seasons-first flow, and separate the existing player guides directory from main Guidebook chapters. Preserve old draft text. Use `arcana/season-guides/drafts/` as source.
4. Prepare combined AD Rogue/Mage/Warrior Player Guide from existing Rogue/AD notes, but do not invent missing gameplay advice or authors' text. Keep Retaliation separate and make Harmony Rogue, Archer, Druid placeholders only until contributor files arrive.
5. Make links to Handbook, Fandom and Arcana tools only after verifying real URLs/routes; audit duplicates and contradictions with the [review queue](REVIEW-QUEUE.md).
6. Show the mobile preview/editor to the owner for direct editing and review once sign-in completes. **No merge to live or Fandom publish** without explicit owner approval.

## Technical context / known gaps
- Preview PR #102 remains draft. Guidebook source: `next/guidebook-content.js`, `next/guidebook.js`, `next/guidebook-editor.js`, `src/guidebook-server.mjs`. Older content `rogue-explore` is still included in `next/guidebook-content.js` and should be carefully migrated, not deleted blindly.
- Existing `next/guides-content.js` contains the published Retaliation Warrior guide. Community guides are another distinct mechanism. Avoid accidentally overwriting or duplicating them.
- Latest checked Test deployment succeeded at `f491d6d972b7bdd9210966676058d4e07895b6ba`; source and mobile CI both pass. **User's actual session Admin state remains unobserved.** The browser reached Google sign-in, but successful authentication was not confirmed. Do not store personal account email in this repo or docs.
- Source data: Oct 30 config `data/verified/config/game-config-2026-10-30-007.json` is a dated snapshot, not guaranteed current S3 fact.
- The editor now has autosave/recovery, unsaved-navigation protection, chapter/page ordering, status and related-page controls, an Admin manager, and a private-only path for working drafts. The remaining gap is authenticated hands-on mobile save/reload/restore verification.


## Owner refinement — next editorial pass (2026-11-17)

The **Choosing a Class** page stays, but should be concise: no setup tutorials for other classes. Use it to lead naturally to the separate Player Guides, recommend Rogue as the starting route within the combined Attack Damage guide, and say a first choice is not a permanent commitment. Confirm current switching/respec details from Hub sources before writing exact claims. Add a distinct **Harmony in General** page to the main Guidebook, separate from the Harmony Rogue contributor guide. Player Guides: combined AD Rogue/Mage/Warrior (Zane), revamped Retaliation Warrior (Zane), plus individual contributor pages for Druid, Archer and Harmony Rogue. Do not fabricate missing contributors' drafts. Graphics should be durable and support scanning: class/build emblems, stable item-slot/skill icons and summary cards; keep changeable numbers in text/tables. Next: clean Choosing a Class, separate guides, add Harmony overview, then establish one visual template.


## Progress update — class symbols and owner edits (2026-11-17)

Arcana Test branch `preview/season-guidebook-2026-11-16` now uses the owner-supplied class symbol SVGs for Playbook class markers instead of the older `idlearc-refined` emblems. Test deployment `d09e392` succeeded. This changes only icon references and adds the five class SVGs; Guidebook page data was not overwritten. The owner supplied a Guidebook backup at revision 137 with 13 page entries; keep it as a reference/restore point, and do not import over the live Test data unless requested. No main merge or live deploy.


## Retaliation guide expansion — 2026-11-17

The owner approved a full refresh of the existing Retaliation Warrior Player Guide, covering an early-season start, transition checkpoints, endgame gear/pet/rune decisions, a repeatable endgame loop and a dated loadout example. Arcana Test branch `preview/season-guidebook-2026-11-16` contains the revised article at `next/guides-content.js`; the complete previous copy, metadata and build share code are preserved in `docs/RETALIATION-WARRIOR-ORIGINAL-2026-11-17.md`. The page was visually checked on Test at `https://arcana-preview-app-preview.up.railway.app/next#/guides/retaliation-warrior`. Final Test deploy: commit `c6b403858a2a1c4151a415ea9785c56bb36196a6`, Railway deployment `30eee430-5c0a-4a71-b7fe-6319bd9446ef`, SUCCESS. The build ran 539 tests: 539 passed, 0 failed. No merge or Live deploy was made.

Owner review still needed before treating the guide as current: verify the transition threshold/decision method, current Retaliation and pet behavior, skill caps, item/Forge requirements, and whether to replace or retain the ML 314 / Level 404 character snapshot and Build Studio code. Keep unresolved claims aligned with `REVIEW-QUEUE.md` and the gear author notes.

## Concise Retaliation pass and Test repair — 2026-11-17

The owner asked to shorten the Retaliation guide and focus it on an AD Rogue/Warrior start, preserving useful gear, runes and pets, then transitioning into endgame. The updated article now names the target pet team (1 % bonus Strength, 1 flat Strength, 2 Retaliation), allows other combinations including a Defense pet when compounding levels align, and preserves the owner's Season 2 mistake about neglecting flat Strength. The previous expanded article remains archived on the Arcana preview branch.

On preview/season-guidebook-2026-11-16, the choosing-class card no longer marks Rogue as the selected/featured class, and the Attack Damage starter card uses only the Attack Damage symbol. Test initially failed to render because of malformed class-tile JavaScript and an unescaped apostrophe in the starter note. Both were fixed. Current Test commit: 79b6b4a6ab2f078454bdce9f1af4a61354269ee0; Railway deployment 89d061fe-f0e0-44fa-b0f0-dbaaa1205997 succeeded. The public Retaliation article was visually rechecked and shows the concise copy without the Open the build snapshot button. No merge to main or Live deploy.

The editor-backed class-choice page requires an authenticated session; this browser was signed out, so the article is visually verified while the class-card corrections are confirmed in source, not through the owner's logged-in view. Owner can continue editing on Test.

## Playbook home spacing and chapter styling — 2026-11-17

On Arcana Test branch preview/season-guidebook-2026-11-16, the Playbook home has a shorter intro, compact philosophy cards and a small editor link in place of the large editor button. Expandable chapter groups use numbered markers, active theme accent colors, compact summary rows and a single disclosure chevron; numbers stay sequential when groups are hidden. The collection title remains The Season 3 Playbook. Recommendation to owner: keep Playbook because it clearly signals strategy and stays distinct from Handbook; any rename remains an owner decision.

The updated page was visually checked at https://arcana-preview-app-preview.up.railway.app/next#/guidebook. Test commit 1455940172bed4575012a9ae9c4ee3ef2af1b16f deployed successfully as Railway deployment b4732888-a826-4c62-af59-52a5e14b4e01. The browser was signed out, so the public view showed only the publicly available Start Here and Player Guides groups; the owner’s authenticated Test view contains the private editorial sections. No merge to main, Live deploy, or Fandom changes.

## Live release preparation — 2026-11-18

The owner requested the Playbook code on Live after the current Test updates so they can invite contributors and finish writing there. On `fytchx/Arcana`, branch `preview/season-guidebook-2026-11-16`, commit `7d69afe7bd69cd2543b97fba427c5b0f06591aa1` is deployed successfully to Arcana Test (Railway deployment `6bc0d33d-d298-4c05-aea1-dea4f0ed0db8`). It keeps the Playbook header, replaces the separate philosophy cards with the approved compact overview paragraph, retains the starting link as plain inline copy, removes the Rogue-only class highlight, and uses the Attack Damage icon on the feature. The contributor roster is owner-only: the owner can search registered Arcana users, edit a public credit name, and list selected names on the overview; public output never includes account IDs or email.

The exact Test page was visually checked after the code deployment. The source CI job passes. Mobile CI is being rerun after repairing two stale assertions (the removed overview callout card and the old Retaliation opening). Local browser smoke could not launch Chromium due the sandbox socket restriction. Current branch comparison: 42 commits ahead of `main`, 0 behind; do not merge while the mobile workflow is still running.

**Data continuity:** Railway Test has an isolated volume and Live has a separate volume. A code merge does not copy page edits saved only in Test's `/data`; they remain safely on Test, and Live will initialize from the committed Guidebook seed. The owner plans to finish writing on Live after this release. Do not manipulate either Railway volume directly.


## 2026-11-18 follow-up: editable Player Guides

Zane clarified that the Attack Damage guide is one player-written Rogue/Mage/Warrior article, and the Retaliation Warrior article should be a separate account-owned guide. Both should be independent of the Season 3 Playbook. The former repo-seeded guides were not manageable through Player Guides because they were hard-coded in Arcana Next.

Arcana PR #108 (branch `fix/editable-guides-and-handbook-2026-11-18`, commit `88fec12d05f50f6a79768eff861ec2dd615bc564`) proposes to remove those hard-coded cards from guide listings/home features, preserve the drafts as owner-only import material, update the AD article to the owner's supplied copy, and add import, author edit, reversible remove/restore, and a “My Player Guides” view. PR is open; it has not been merged or deployed. Once approved and deployed, the owner must sign in and use “Import my two guides” to create account-owned copies, then feature whichever guides should appear on Home.

The Handbook editor remains separate. Its server routes require the `handbook:edit` capability; owner Creator identity should have it. The available browser session was signed out, so the owner's live Handbook permission state was not verified in this session. Do not change roles or publish anything without checking account access.
