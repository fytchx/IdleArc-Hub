# Work chat handoff — Season 3 Player Guidebook
**Date: 2026-11-17.** [Full owner-approved direction](DIRECTION-2026-11-17.md) and [remaining-work audit](REMAINING-WORK-AUDIT-2026-11-17.md).

## Immediate instruction
The owner is moving this project to a ChatGPT **Work** chat. Read `START-HERE.md`, `context/PROJECT-STATE.md`, `CATALOG.md`, and the full approved direction before doing anything. Consult archived source docs and the Gear author notes. Work in **fytchx/Arcana** `preview/season-guidebook-2026-11-16` (draft PR #102). Its current UI still has the old five-chapter layout; **do not assume the owner's new structure is implemented**.

## Locked decisions
- First view: short Guidebook **overview + directions**, then prominent “If you're interested in learning how you can start Season 3 like a pro would, start here:” link.
- Reading order: Season 2 ends / Season 3 begins and change caveat → strategy vs verified Handbook/Fandom facts → class/build choice (highlight AD Rogue) → short gear/pets/runes introductions → ML vs Character XP, progression and biggest mistakes → full Pets, Runes, Gear guides → **separate Player Guides** → conclusion.
- Lead with two principles: **prepare/think ahead but let RNG shape the path**, protect potentially useful loot, resist impulse; and **never stop pushing ML without a worthwhile reason to detour or spend**. Do not repeat identical text in every chapter.
- **One Zane-authored AD guide for Rogue + Mage + Warrior**, listed under **Player Guides**, not an individual Guidebook Rogue page. Existing **Retaliation Warrior** also remains Player Guides. Different contributors write **Harmony Rogue, Archer and Druid** (not received); preserve bylines and never fabricate their guides.
- Guidebook is strategy; Handbook and Fandom are the confirmed mechanics/reference sources. Contextual Arcana tool links only where actually relevant. Keep the wording natural and concise.

## What to do next
1. Verify latest `Arcana` main and compare with preview branch before modifying anything. Preserve Railway Test and Live data. Test domain: https://arcana-preview-app-preview.up.railway.app/next#/guidebook .
2. Make **safe editing** work on phone: draft visibility (current seeded drafts are publicly readable on Test), autosave/recovery, page/chapter reorder, admin Guidebook manager, related links, author credits, backend history/backup, mobile save/reload test.
3. Rebuild the **preview** reader/navigation using the new sequence. Create short overview/CTA, correct seasons-first flow, and separate the existing player guides directory from main Guidebook chapters. Preserve old draft text. Use `arcana/season-guides/drafts/` as source.
4. Prepare combined AD Rogue/Mage/Warrior Player Guide from existing Rogue/AD notes, but do not invent missing gameplay advice or authors' text. Keep Retaliation separate and make Harmony Rogue, Archer, Druid placeholders only until contributor files arrive.
5. Make links to Handbook, Fandom and Arcana tools only after verifying real URLs/routes; audit duplicates and contradictions with the [review queue](REVIEW-QUEUE.md).
6. Show mobile preview to owner for direct editing and review. **No merge to live or Fandom publish** without explicit owner approval.

## Technical context / known gaps
- Preview PR #102 remains draft. Guidebook source: `next/guidebook-content.js`, `next/guidebook.js`, `next/guidebook-editor.js`, `src/guidebook-server.mjs`. Older content `rogue-explore` is still included in `next/guidebook-content.js` and should be carefully migrated, not deleted blindly.
- Existing `next/guides-content.js` contains the published Retaliation Warrior guide. Community guides are another distinct mechanism. Avoid accidentally overwriting or duplicating them.
- Latest test deployment previously passed checks; **user's actual session Admin state not observed**, even though preview-only verified-Google Admin configuration was deployed and automated tests passed. Do not store personal account email in this repo or docs.
- Source data: Oct 30 config `data/verified/config/game-config-2026-10-30-007.json` is a dated snapshot, not guaranteed current S3 fact.
- The prior audit found editor lacks autosave, explicit ordering/status/related controls, integration with admin manager, and a private-only read path for working drafts. Also test page save/reload/restore end-to-end.
