# Cross-check: BruTo's Season 2 Guide vs Grinding Monster Level Efficiently

**Date:** 2026-10-30 PT. **Scope:** editorial gap analysis; not a 1.3.13 datamine verification or permission to alter BruTo's article.  
**Materials compared:** `fytchx/Arcana`, preview branch `preview/ml-progression-guide-2026-10-30`, `src/bruto-progression-guide.js` (15 sections), `src/ml-one-shot-milestone-guide.js` (10 sections), and `src/season2-complete-guide.js`.  
**Current source:** [BruTo guide](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/src/bruto-progression-guide.js) · [ML draft](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/src/ml-one-shot-milestone-guide.js).

## Conclusion

**No missing foundational strategy.** The ML draft already covers keeping one-shots, pushing milestones, avoiding unnecessary forge spend, leveraging the material exchange, build-dependent slot priorities (Attack/Harmony/Retaliation), Pet-build uncertainty, ±10% monster XP selection from Murky, Frenzy not awarding ML XP, and the ML 290→300 example.

**Best missing practical details, without length creep:**

| Priority | In BruTo's guide | What the ML draft says now | Recommended small change |
| --- | --- | --- | --- |
| High | Regular enemies are easier than blue/yellow variants; he aims for comfortable one-shots | Says to one-shot chosen monster; no variant caveat | Add one sentence to 'When to push and when to upgrade' recommending testing tougher variants when estimating damage headroom, without importing unverified exact HP multipliers |
| High | Overnight farming should anticipate increasing monster HP while pushing ML | Briefly warns about overnight one-shots | Add one sentence: for unattended ML pushing, leave a damage margin instead of barely one-shotting right now; recheck expected progression |
| Medium | Keep distinct damage, strong-farm, high-income and dungeon setups | Mentions switching from Frenzy/drop bonus to damage gear but doesn't explicitly name setups | Explicitly call out **a damage preset and farming preset** in 'Frenzy isn't ML XP'; the four-rune-loadout table is unnecessary for this focused guide |
| Medium | XP investment advice and farming rune primary effects | Doesn't distinguish Character EXP from ML XP | Add a concise clarification that Character EXP Gain is different from ML XP; don't treat Wisdom/EXP bonuses as automatically improving ML progression |

## Things to keep in BruTo's guide or the broader Season 2 guide

- Detailed pet evolution/hatch priorities, talisman allocation, shard investments, rune words, reforge allocation, rune-loadout table, dungeon schedules, and full damage-stat optimization.
- BruTo's layer-saturation formula is useful, but the (+50\%\) Critical Damage example describes **critical-hit damage**, not necessarily net DPS or an exact rule for all damage layers. Adding it to this ML guide would add complexity and risk.
- The ML draft's own Attack/Harmony/Retaliation upgrade order is a different contribution; never replace it with BruTo's simpler generic order.

## Caveats and conflicting opinions, do not silently copy

1. **Conflux daily:** BruTo recommends finishing a 100-kill daily and leaving; the longer Season 2 guide describes a 60-minute limit, 100-shard cap and possible rare-material goals. This is **strategy, not a verified universally optimal exit rule**. Keep it out of the narrow ML article, or say decisions depend on the resource being farmed.
2. **Reroll/affix preferences:** BruTo suggests prioritizing rune secondary stats strongly; owner's established guide rule is to avoid clearly off-build primary rune families even if a secondary looks attractive. Do not copy a secondary-only recommendation into the user's guide.
3. **Overnight 12% HP per ML:** BruTo describes this as a personal budget. No current 1.3.13 calculation was reviewed. **Do not publish this as confirmed health scaling**.
4. **Pet and talisman priorities:** BruTo's suggestions are authored strategy, not official build rankings; class, build and RNG can change them.
5. **Confidence:** Hub's [ML XP model](../data/estimated/mastery/ml-xp-journey-2026-10-30.json) is explicitly estimated, not a current client/server formula. 1.3.13 split APK remains unprocessed; don't assert the latest patch validates all quoted modifiers or XP distinctions.

## Suggested edits for a separate editorial review

In **When to push and when to upgrade**, after the one-shot sentence:

> I also pay attention to stronger blue and yellow monster variants. One-shotting a normal enemy isn't much of a buffer if the tougher ones keep slowing me down.

In **Choose the monster that keeps dying in one hit**, near the overnight note:

> For an unattended ML push, I want a little damage to spare. Just barely one-shotting now might not hold as ML rises.

In **Frenzy isn't ML XP**, near the equipment swap:

> I keep a damage setup for pushing and a farming setup for drop bonuses. And Character EXP bonuses aren't Monster Level XP.

These are **candidate player-voice lines** to review; not proof of a game mechanic. Avoid adding new sections, cards or tool links. Preserve the compact masthead and the two contextual links.

## Decision and publication status

**Integrated after the owner's explicit October 30 approval:** The four targeted improvements were committed to the [Arcana Preview guide](https://github.com/fytchx/Arcana/blob/e8bd93215b478db737ba810d71062c87765b5607/src/ml-one-shot-milestone-guide.js). This audit remains the source of reasoning, not an assertion of current game-version verification. BruTo's article, Fandom, and Arcana production were **not modified**. The existing [Arcana reading standard](https://github.com/fytchx/Arcana/blob/preview/ml-progression-guide-2026-10-30/docs/ARCANA-READING-STANDARD.md) still governs all future editorial changes.
