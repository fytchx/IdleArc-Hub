# Durable decisions · Arcana editorial reading standard

**Confirmed 2026-10-30 (PT), from mobile screenshot review.** Applies to ArcanaWiki guides, Journal articles and contributor posts.

1. **First viewport has real content.** Avoid multiple framed headers, chapter tables, three-step blocks and link grids before the first useful paragraph. On a typical Android screen, title, concise summary, attribution and chapter access must fit in one compact masthead.
2. **One header, not three boxes.** For the ML progression guide, place its three-step loop directly inside the small header: `Push ML › Upgrade damage › Repeat`. The chapter list opens on demand in a themed overlay, not an always-open second screen.
3. **Only contextual tool links.** The descriptive words in the sentence are clickable. No stacks of tool CTA buttons, repeated per-section cards, or unrelated tool promotion. Generally one or two links per ordinary guide; more only when genuinely necessary.
4. **Keep author credit and editorial confidence.** Preserve contributors' attribution and permission, and distinguish personal strategy, game evidence, projections and dates.
5. **Consistent Arcana theme and Android polish.** Use theme tokens, readable type, touch targets and native navigation; any image is there to explain something. Keep cover art small enough not to push text below the fold.
6. **No unreviewed release.** Preview the isolated Railway preview site before approving a live deployment; preserve rollback and separate Fandom work.

**Implementation:** [Arcana source preview branch](https://github.com/fytchx/Arcana/tree/preview/ml-progression-guide-2026-10-30) with [editorial design system](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/docs/ARCANA-READING-STANDARD.md). This implementation is live on the isolated [Arcana Preview](https://arcana-preview-app-preview.up.railway.app/#/wiki/article?id=ml-one-shot-milestone-guide-zane) at preview commit `390577c54d19a61b6146375a95bfdddc6aa8409e`; source and mobile regression checks passed. Production was not edited by this change.

## Project-wide decisions

- Hub is the private source of context; Arcana and Fandom remain independent.
- Fandom edits require a reviewed XML/source comparison. Never auto-publish.
- Verified data, historical snapshot values, estimates, and pending raw inputs are distinct.
- Pathfinder is materials-first and the stat optimizer is separate.
