# Item Codex restoration: equipment imagery and compact navigation

**Date:** 2026-10-31. **Historical asset audit only. Old single-page design is SUPERSEDED by the [confirmed multi-page structure](../ITEM-CODEX-STRUCTURE-DECISION-2026-10-31.md). NOT published to Fandom.**

## Scope and protected areas

Owner requested to skip ahead to **Item Codex** and **leave Combat and the homepage untouched**. Those pages are intentionally out of scope. The older Pets/Runes/Talismans drafts remain review-only, without being discarded.

## Verified historical baseline

- Source: `idlearc_pages_full(3).xml`, original `Item Codex` revision **2026-10-27T21:33:27Z**.
- The article has **40 equipment-family anchors** and roughly 95 KB of wikitext. Earlier 52-page import has older Item Codex content and should **not** be replayed.
- The overview contains a single original item embed, `Sword broken-sword.png`, as a bulky 113px cell in a separate Weapon-only Image column. The other overview tables have no icon column.
- The October 27 export includes **745 historical File-description page entries**, with matching equipment item filenames for **24 families**. This is a filename match, NOT inspection of image bytes or confirmation that File pages exist on today's live Fandom.
- `Item Codex Upgrade Costs`, `Item Codex Awakening Costs`, `Item Codex Affixes` and `Item Codex Drop Bonuses` are separate reference pages. None was modified in this batch.

## Proposed preview change

- Put small `40px`, `frameless` File icons beside the **family links inside existing overview tables**. No wider six-column table, no giant image galleries or redundant full-size thumbnails.
- Replace the bulky Weapon-specific Image column and 113px image with the same compact inline treatment as the other groups.
- Keep **all 40 family link anchors**, tier aliases, class/slot/unlock information and **all downstream equipment family details exactly intact**.
- Only a short introductory instruction was revised to explain these icons represent a family example rather than exact appearance at every tier.
- All original numeric stat values, success/failure and materials data stay unchanged; no claim of being verified against IdleArc 1.3.13.

**Reproducibility:** The user-facing review ZIP `IdleArc_Item_Codex_Restoration_REVIEW_ONLY.zip` contains full proposed wikitext, a single-page draft XML, a unified diff, `IMAGE_MATCH_MANIFEST.json` and README. The ZIP is a generated conversation attachment, **not a binary backup in this GitHub repo**. The icon assignments are preserved independently in [the Hub manifest](../manifests/item-codex-icon-map-2026-10-31.json). The baseline's original page SHA-256 and preview draft SHA-256 are recorded in that manifest.

## Unmatched image families (16)

- `Family_beast_crown`
- `Family_berserker_grips`
- `Family_bloodweave_vest`
- `Family_claws`
- `Family_gnarled_stick`
- `Family_grand_staff`
- `Family_greatsword`
- `Family_grounded_treads`
- `Family_harmonic_cuirass`
- `Family_pathfinder_treads`
- `Family_sage_diadem`
- `Family_slayer_gauntlets`
- `Family_swiftstride_boots`
- `Family_symbiotic_handwraps`
- `Family_visionary_hood`
- `Family_wardplate`

These tend to include newer sidegrades (e.g. `Sage Diadem`, `Harmonic Cuirass`, `Berserker Grips`) with no confidently matched filename in the historical file-description index. **Don't insert generic armor or generated approximations.** Future work may find authentic assets in user-authorized game imagery and Fandom media that were uploaded later.

## Safe release checklist

1. Compare the new draft against the **actual latest** `Item Codex` source, since the October 27 XML may be behind user-approved edits.
2. Inspect actual images, filenames and whether small icons render clearly on Android; confirm attribution and correct family depiction.
3. Test main index table column alignment and 40 anchors on Fandom Show Preview.
4. Merge only intended icon/layout changes, without replacing newer numerical/stat edits or published content.
5. Owner explicitly approves before any Fandom import/publish.
6. After success, mark page reviewed and record Fandom revision metadata in the Hub.

Live Fandom access remains unverified. No homepage, Combat, Arcana code or Fandom pages changed.
