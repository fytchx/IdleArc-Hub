# Arcana draft: Grinding Monster Level Efficiently

**Status:** REVIEW-ONLY test-site editorial draft, not approved for production or Fandom.
**Latest preview:** October 30 concise ten-chapter revision, commit `2f62bcdf22f1f6d5dbf25b698efbb5235e6e64fa`, deployed successfully to Arcana Preview. Both GitHub source and mobile checks passed. Production remains unchanged.
**Author:** Zane (player strategy; not official balance instructions).
**Created:** October 30, 2026, Pacific time.

## Where to preview
- [Arcana Preview article](https://arcana-preview-app-preview.up.railway.app/#/wiki/article?id=ml-one-shot-milestone-guide-zane)
- [Source, pinned review commit](https://github.com/fytchx/Arcana/blob/cd43a4f20eaff75da9e1bc2a563ae16b1419aa08/src/ml-one-shot-milestone-guide.js)
- [Review-only PR #80](https://github.com/fytchx/Arcana/pull/80), branch `preview/ml-progression-guide-2026-10-30`; do not merge to `main` without the owner's explicit review.
- Preview Railway deployed commit `cd43a4f20eaff75da9e1bc2a563ae16b1419aa08` successfully with both source and mobile CI checks green. Live production was not changed.

## Editorial thesis (from user's experience)
- Prioritize **the next useful Monster Level milestone**, then upgrade the items with the greatest **damage/one-shot impact**, then resume pushing.
- The Monster Material Exchange makes early monster-material saving potentially valuable late-game. Do not indiscriminately spend materials to even out every forge slot.
- **Retaliation Warrior:** chest, base helm, gloves/boots, jewelry/belt, weapon/shield, then Torch. A strong base helm can outperform Sage Diadem's ACS for the author's build; compare actual results.
- Attack: weapons, jewelry/belt, Berserker Grips, Harmonic Cuirass, Torch/Sage Diadem, boots.
- Harmony: weapon, jewelry/belt, Symbiotic Handgrips/Harmonic Cuirass, Torch/Sage Diadem, boots.
- Pure Pet Damage: no confident slot order yet; build-specific damage testing is needed.
- Keep progressing if one-shotting even if some forge slots lag behind. At ML 290, a player who one-shots is better positioned to push the ML 300 unlock than upgrade merely for completion.
- Test the strongest one-shot-friendly monster for its +10% ML XP bonus from Murky Depths onward. Frenzy extra kills do not award ML XP; damage gear can be better for pushing ML if the loot set loses one-shot reliability.
- User was already beyond ML 260 when material exchange arrived; hypothetical fresh-character saving strategy is **not** claimed as firsthand testing.

## Sources and caution
- Exchange mechanic summary in Arcana 1.3.7 editorial source: five lower-biome materials to one selected higher-biome material, premium auto-convert. Conversion between arbitrary distant biomes or exact future returns is **not** assumed.
- Existing Monster Level guide, BruTo's guide and the earlier Season 2 guide supply player strategy context; avoid treating their upgrade priorities as universally proven.
- Forge costs and ML ETA may include estimates; link Arcana's current Pathfinder ML XP, Upgrade Costs, Pet Affix and Pet Compound tools. Do not silently upgrade draft advice to verified game math.

## Reading layout redesign · October 30 evening

**Latest verified preview commit:** `390577c54d19a61b6146375a95bfdddc6aa8409e`; Railway **Arcana Preview App** deployment `e23e6d52-97ce-4f07-ab70-7cf1429b90fe` reached **SUCCESS** and passed `/health` on 2026-10-30 PT (2026-10-31 UTC). Railway source build ran **451 tests, all passing**. GitHub Actions [source and full 390×844 mobile regression run](https://github.com/fytchx/Arcana/actions/runs/41175896131) **both passed**, including a check that the first ML guide section begins above the bottom navigation. **Production was not changed.** This revision brings the ML guide, all ArcanaWiki articles, and native Journal posts under the [compact reading standard](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/docs/ARCANA-READING-STANDARD.md): one smaller masthead (title, summary, author, chapter picker/share), a compact one-line progression loop inside the header, first chapter visible sooner, no repeated tool card stacks, and only two contextual inline Pathfinder links in this ML guide. Permanent user decision is recorded in [DECISIONS](../context/DECISIONS.md).

## Preview URL

[Open the revised mobile guide](https://arcana-preview-app-preview.up.railway.app/#/wiki/article?id=ml-one-shot-milestone-guide-zane)

## Editorial cross-check against BruTo (October 30)

[Full side-by-side findings](ML-GUIDE-BRUTO-CROSSCHECK-2026-10-30.md). No missing core strategy. Recommended minor additions: consider tougher monster variants, maintain one-shot buffer overnight, name damage/farming presets, and distinguish Character EXP from ML XP. These are candidate lines, not yet added to preview. Do not import BruTo's Conflux 100-kill advice, secondary-only rune preference or ~12% monster HP scaling as verified facts.

## Next step
Owner to inspect the preview's reading experience, factual wording, flow and item-priority examples. Add missing player-specific details after review. Only after explicit approval consider an isolated feature PR for production; never publish the Fandom wiki automatically.

## v1.1 · BruTo gap integration and visual depth (October 30)

**Preview-only commit:** `e8bd93215b478db737ba810d71062c87765b5607` ([source](https://github.com/fytchx/Arcana/blob/e8bd93215b478db737ba810d71062c87765b5607/src/ml-one-shot-milestone-guide.js)). The owner asked to incorporate all four practical improvements from [the comparison](ML-GUIDE-BRUTO-CROSSCHECK-2026-10-30.md). Added the one-shot buffer for tougher blue/yellow variants, overnight farming headroom, explicit damage and farming presets, and Character EXP vs ML XP distinction. No new sections, tool links, or unsupported HP scaling values.

Visual standard v1.1 adds theme-driven subtle crystalline lighting, diagonal masthead motif, numbered chapter headings, and small progression chips while keeping the first paragraph visible quickly. [Reading style source](https://github.com/fytchx/Arcana/blob/e8bd93215b478db737ba810d71062c87765b5607/reading-standard.css). Railway Preview deployment `f87a2b60-b781-4903-bd1b-51b47148f08a` reached SUCCESS, with /health green and source-check job passing. GitHub source and 390×844 mobile browser checks **both passed** ([run](https://github.com/fytchx/Arcana/actions/runs/41176995996)). No production or Fandom publication.

## Publication decision

Owner approved and [PR #80](https://github.com/fytchx/Arcana/pull/80) merged to Arcana `main` as `3aea7263e6e0fe6ca041ded3a70dde83d0026c60`. Guide is marked published, featured before Convergence on Home and Featured. Production Railway deployment and post-release verification are tracked in [release log](RELEASE-2026-10-30-ML-GUIDE.md). Earlier REVIEW-ONLY references above are historical and superseded by this approval.

**Release confirmation:** Production Railway deployment `ff732edc-3c91-4251-9214-8c74219d0f26` of merged SHA `3aea7263e6e0fe6ca041ded3a70dde83d0026c60` succeeded; [production CI](https://github.com/fytchx/Arcana/actions/runs/41177968548) passed. Guide is publicly routed at https://arcanacompanion.xyz/#/wiki/article?id=ml-one-shot-milestone-guide-zane and featured above Convergence. No Fandom edits.
