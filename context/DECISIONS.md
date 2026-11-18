# Durable decisions · Arcana editorial reading standard

**Confirmed 2026-10-30 (PT), from mobile screenshot review.** Applies to ArcanaWiki guides, Journal articles and contributor posts.

1. **First viewport has real content.** Avoid multiple framed headers, chapter tables, three-step blocks and link grids before the first useful paragraph. On a typical Android screen, title, concise summary, attribution and chapter access must fit in one compact masthead.
2. **One header, not three boxes.** For the ML progression guide, place its three-step loop directly inside the small header: `Push ML › Upgrade damage › Repeat`. The chapter list opens on demand in a themed overlay, not an always-open second screen.
3. **Only contextual tool links.** The descriptive words in the sentence are clickable. No stacks of tool CTA buttons, repeated per-section cards, or unrelated tool promotion. Generally one or two links per ordinary guide; more only when genuinely necessary.
4. **Keep author credit and editorial confidence.** Preserve contributors' attribution and permission, and distinguish personal strategy, game evidence, projections and dates.
5. **Consistent Arcana theme and Android polish.** Use theme tokens, readable type, touch targets and native navigation; any image is there to explain something. Keep cover art small enough not to push text below the fold.
6. **Add life without bulk.** Use subtle active-theme crystalline accents, small numbered chapter markers and richer contrast, not large panels or decorative stock art. These must never push the first paragraph off-screen or reduce theme accessibility. Confirmed design direction on 2026-10-30 PT.
7. **No unreviewed release.** Preview the isolated Railway preview site before approving a live deployment; preserve rollback and separate Fandom work.

**Implementation:** [Arcana source preview branch](https://github.com/fytchx/Arcana/tree/preview/ml-progression-guide-2026-10-30) with [editorial design system](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/docs/ARCANA-READING-STANDARD.md). The compact reading standard originally passed source/mobile tests at `390577c54d19a61b6146375a95bfdddc6aa8409e`. The enhanced v1.1 visual refinement and integrated ML advice are deployed to isolated [Arcana Preview](https://arcana-preview-app-preview.up.railway.app/#/wiki/article?id=ml-one-shot-milestone-guide-zane) at `e8bd93215b478db737ba810d71062c87765b5607`; Railway `/health` and source checks passed. Latest GitHub source and mobile test runs passed for this preview commit. Production was not edited by this change.

## Project-wide decisions

- Hub is the private source of context; Arcana and Fandom remain independent.
- Fandom edits require a reviewed XML/source comparison. Never auto-publish.
- Verified data, historical snapshot values, estimates, and pending raw inputs are distinct.
- Pathfinder is materials-first and the stat optimizer is separate.

## Release decision · October 30 PT

Owner explicitly approved promoting the final ML guide, theme-aware compact reading standard and feature placement **above Convergence** to the main Arcana website. [PR #80](https://github.com/fytchx/Arcana/pull/80) merged into `main`; production deployment `ff732edc-3c91-4251-9214-8c74219d0f26` now **SUCCESS**, with source/mobile CI and health checks green. Keep Convergence in featured placement below the new ML guide. See [release log](../arcana/RELEASE-2026-10-30-ML-GUIDE.md).

## Arcana localization direction · November 2, 2026 PT

**Requested product behavior, not implemented or released.** Add site-wide language selection that is discoverable but subtle: a compact globe/current-language control in the app header, with the same preference available under Account. Start with English and German (`en`, `de`), remember preference, and suggest device language without blocking entry. Design extensibly for additional languages.

The language choice should affect **the entire Arcana website**, not just header labels: native Next UI, tools, calculators, Codex, Handbook, featured guides, user-contributed community guides and other readable player content; also account for the separate legacy `/classic` surface. Community authors must never need to write or submit translations themselves. Original author attribution and source-language content stay intact. Serve automatically translated locale-specific versions for dynamic articles/guides when requested, cache them against the content revision and target language, and invalidate cache on edit. Preserve markup, topic links, game names, numeric values and code; maintain a game terminology glossary and unobtrusive `Automatically translated · View original` access. Fallback to the original text if translation fails. Translations may be imperfect and must not silently change verified game data or editorial confidence; protect against injection and enforce cost/rate limits. User's consent to the direction is **not** authorization to publish or to provision a paid translation provider. Build and test separately first; do not deploy without explicit release approval.


## Handbook decision · Goblin Invasions · November 18, 2026 PT

- Add a concise farming tip to the Handbook's existing Goblin Invasions page: fight in the highest unlocked biome where goblins can be consistently one-shot; drop to an easier biome if needed, particularly early in a season to reduce Goblin King deaths.
- Owner guidance: lowering the selected biome changes item rarity and biome-specific monster materials; other invasion rewards are unaffected. Example supplied: at ML 260, lowering the biome can replace Infernal gear drops with Legendary gear. Treat this as owner-reported gameplay guidance; the Hub's Oct. 30 config snapshot does not independently verify this loot-scaling claim.
- Keep the tone direct and preserve the user's reminder that one-shotting is key. This is strategy guidance and not a new confirmed mechanic table.
