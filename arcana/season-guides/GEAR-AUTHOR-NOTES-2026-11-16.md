# Gear guide — author's firsthand expansion, November 16, 2026

**Status:** Private editorial source notes. NOT approved public guide copy, current-season verification, or a rewrite of the existing DOCX. Source: Zane's direct feedback in ChatGPT during the Gear draft review. Distinguish direct author observations from the dated configuration and open contradictions.

## Author's observations and guidance (Season 2 experience)

- **Retaliation boots are a progression trap:** Grounded Treads have built-in Block Chance but *less* Defense than ordinary base boots. Around A6, the shield plus Warrior class skills may already provide 100% Block Chance; once capped, normal base boots provide more Defense and Retaliation damage. A6 is an approximate build-dependent experience, not a universal threshold.
- **Special armor defensive trade-off:** Special helmets, chests, gloves and boots may have lower Defense than ordinary bases. Sage Diadem trades Defense for ACS; Wardplate trades Defense for damage reduction. For Retaliation *damage* the author's recommendation is base Defense rather than Wardplate. Endgame Retaliation Warriors often abandon Sage unless the Drop Bonus makes it worthwhile.
- **Slot priorities depend on damage engine:** AD and Druid benefit heavily from added-damage gear (weapons, rings, belt, amulet); Harmony Archer benefits particularly from weapon plus Quiver (Pet Mastery, STR/DEX). Druid and many 2H Warrior/Mage variants can leave the offhand Forge slot behind while using a 2H weapon. Revisit if switching to an offhand build.
- **Tier/awakening and Torch:** Set bonus milestones end at A5. Torch's higher tier/awakening depends on other required Forge slots. The author's Season 2 observation: players often stop even progression around A7 because a key damage slot beats spending scarce materials on marginal ACS. Level the Torch Forge slot before receiving the guaranteed ML 50 Torch.
- **Reforge & salvage:** Owner reports reforging three matching item-family pieces produces at most one rarity above the lowest input, only if the output tier is available at the current ML. Example 2 Legendary + 1 Epic -> Legendary, not Infernal. Owner reports 3 Legendary -> Infernal available only after ML 260, contradicting current Arcana Handbook saying Infernal is drop-only. Should verify via live in-game UI/test. Do not stockpile large numbers of out-of-tier ingredients far in advance; a Gilded/Radiant/Mythic drop may outperform lower-tier stockpiles. Keep some potentially valuable special items (e.g., Sage Diadem, Scholar's Belt) when close to next milestone.
- **Rare materials:** Hoard scarce early-season rare crafting materials unless the change is needed; settling for a decent affix roll can be safer than spending everything trying to perfect it.
- **Reforge for better affixes while leveling:** The owner sometimes reforged to improve an item or obtain a lucky result. If already equipped with a good example, salvaging spare copies for rubies is often better than another speculative reforge.
- **Frenzy + Astral Catalysts:** Save catalysts until a desirable high-tier (Legendary/Infernal), Gilded/Radiant/Mythic Frenzy piece with a strong initial bonus appears. Aim eventually for ~100% Frenzy from only 1–3 items to free other Drop Bonus slots for damage. Owner's rough 15–20 base-roll target needs clarification because the Oct 30 config lists Frenzy T9 base at 11–15 before any additional item modifiers. Avoid scattering catalysts across many weak Frenzy pieces.
- **Kill efficiency matters:** 100% Frenzy with poor single-hit damage can yield fewer kills per second than a lower-Frenzy setup that reliably one-shots. Don't assume higher Frenzy % always means better total performance or Monster Level progress.
- **Session Stats:** Put Session Stats near the top of a custom UI layout. Change one gear or stat choice and compare live/session outcomes. Author sometimes keeps Session Stats in a browser while changing items in-app, but regards simultaneous sessions as a gray area and says use at own risk. Keep this latter detail as a private note until policy/technical compliance is checked; do not present it as official guidance.
- **Design philosophy:** Author suspects the micromanagement may be intentionally designed to give idle players meaningful decisions and ways to spend time, and sees that complexity as part of why IdleArc is more than an idle game. Frame this clearly as opinion, not developer intent.

## Config-supported comparisons (historical Oct 30 2026 snapshot)

The authoritative Oct 30 snapshot is `data/verified/config/game-config-2026-10-30-007.json`; not independently verified as current Season 3 behavior.

| T6 item | Implicit Defense range |
| --- | --- |
| Sandals of Starszy (ordinary boots) | 1103–1928 |
| Grounded Treads | 772–1350 |
| Rags (ordinary chest) | 2012–3497 |
| Wardplate | 1006–1749 |
| Leather Cap (ordinary helm) | 1330–2320 |
| Sage Diadem | 798–1392 |

Historical config `gear_set_bonuses.awaken_thresholds` stops at 5. Historical `itemization.drop_bonus_enhancement.catalyst.min_monster_level` is 260, and `itemization.drop_bonuses` Frenzy T9 base range is 11–15. `auto_presets.unlock_price` is 1500. These are dated config observations, not proof of current live behavior.

## Conflicts or uncertainty to resolve before publication

1. **Torch prerequisite:** Owner uses 'all slots'. Current Arcana Handbook's `torch-and-talismans` explicitly says offhand does NOT count. Verify precisely which slots Torch progression requires, separately from gear-set thresholds.
2. **2H offhand / set threshold:** Historical `gear_set_bonuses.required_slots` includes a `shield` slot, but `forge.tracks_by_class` omits offhand for Druid. In-game handling of 2H builds and gear-set awards should be checked before stating universal exemption from all slot-based progress.
3. **Infernal reforging:** Owner report of 3 Legendary -> Infernal once ML260 clashes with Handbook's 'Legendary is the highest you can forge; Infernal only drops'. Verify current rule by live game/testing or screenshots. Do not flatten this conflict.
4. **Frenzy 15–20:** Clarify whether the author's target is a visible Gilded/Radiant/Mythic bonus, a post-enhancement figure, or base drop bonus; dated config lists T9 base 11–15.
5. **A6 block cap:** Approximate author experience depends on shield rolls and class skill allocation; never state as a guaranteed upgrade breakpoint.
6. **Session monitoring:** Avoid advising simultaneous app + browser sessions until permitted behavior is known. Session Stats custom layout is a distinct, independently useful tip.
7. **Price and current mechanics:** Verify rare crafting availability, Catalyst behavior, ML unlocks, materials, reforge odds, Auto-Salvage protections and Torch policies against current season before publication.

## Editing decision

Keep original `drafts/gear.txt` unchanged as the import. Revised copy can be proposed in chat and/or a separate review draft, but nothing here authorizes Arcana publishing or Fandom edits. This guide should foreground tactical decisions, then link to Handbook mechanics, Fandom Item Codex, Pathfinder and class-specific guides.
