# Item Codex implementation: 42-page review bundle

**Date:** October 31, 2026 · **Status:** IMPLEMENTED AS DRAFT; NOT PUBLISHED TO FANDOM.

## Deliverables

- **One compact `Item Codex` index** with 40 family links, grouped as Weapons (9), Offhands (3), Armor (16), Jewellery (11), Torch (1). The main index contains name, class, slot and unlock only, with compact 32px item icons for 24 historical File-title matches. The remaining 16 deliberately have no counterfeit placeholder artwork.
- **40 independent equipment-family detail pages** under `Item Codex/<Family>`, preserving historical sources for slot/class/handling, where to find, rarity-stage name progression, all six T1–T6 implicit-range table rows, and compatible affix lists. Extra page-level attribution and overview navigation have been added, but core historical numerical rows are byte-for-byte unchanged.
- **One `Item Codex/Drop Tiers` reference page** to preserve the old rarity drop distribution table while removing it from the main index.
- **Legacy `#Family_*` anchors remain in the index**, so historical incoming section links still land on the relevant family row instead of breaking.
- The four existing cost / Awakening / affix / drop-bonus reference pages are **untouched**. Approved homepage and Combat pages remain **untouched**.
- A complete 42-page XML candidate, 42 individual wikitext drafts, a 40-page HTML offline review set, one standalone interactive searchable HTML preview, and a JSON page/asset manifest are included in the user-facing ZIP.

## Generated artifacts and reproducibility

- User-facing conversation ZIP: `IdleArc_Item_Codex_42_Page_Preview_REVIEW_ONLY.zip` (not uploaded to GitHub). SHA-256 `ed91e6568188ce0930118abd5b066df8513bd0bd5cc2c88e61e1064a35b4e16c`.
- XML inside ZIP: `Item_Codex_Split_REVIEW_ONLY.xml`, SHA-256 `fa163b9c36cc2e66ef735464c0dc62f0c3e1645345ac416f2b45e3f5ecb8c3b8`.
- Standalone preview: `Item_Codex_Interactive_Preview.html`; click into any of 40 families, filter by known tier aliases and special items. This preview is **not** a Fandom-rendered page; no image pixels are embedded. It was browser-tested on a 390 × 844 Android-sized viewport: 40 cards, 6-stat-row item drill-down, alias search, 17 nonstandard unlock families, no horizontal document overflow and no JavaScript errors.
- Baseline: `Item_Codex_REVIEW_ONLY.wikitext` from the October 27 snapshot; historical source data and initial 24 File-title mapping already documented at [asset review](audits/ITEM-CODEX-VISUAL-PASS-2026-10-31.md).
- Original historical page has 40 family sections. 40 implicit-range table bodies are exactly preserved. Six original rarity rows per family = **240 numeric/stat rows** moved to the corresponding family drafts. The drop-tier distribution table is also retained intact.
- **No edits to actual Fandom, Arcana or other live pages.**

## Planned family pages

### Weapon (9)
- `Item Codex/Broken Sword`
- `Item Codex/Wooden Rod`
- `Item Codex/Wooden Bow`
- `Item Codex/Rusty Dagger`
- `Item Codex/Greatsword`
- `Item Codex/Crossbow`
- `Item Codex/Grand Staff`
- `Item Codex/Claws`
- `Item Codex/Gnarled Stick`

### Offhands (3)
- `Item Codex/Wooden Shield`
- `Item Codex/Old Book`
- `Item Codex/Quiver`

### Armor (16)
- `Item Codex/Rags`
- `Item Codex/Leather Cap`
- `Item Codex/Worn Gloves`
- `Item Codex/Sandals of Starszy`
- `Item Codex/Wardplate`
- `Item Codex/Bloodweave Vest`
- `Item Codex/Harmonic Cuirass`
- `Item Codex/Visionary Hood`
- `Item Codex/Beast Crown`
- `Item Codex/Sage Diadem`
- `Item Codex/Slayer Gauntlets`
- `Item Codex/Berserker Grips`
- `Item Codex/Symbiotic Handwraps`
- `Item Codex/Swiftstride Boots`
- `Item Codex/Grounded Treads`
- `Item Codex/Pathfinder Treads`

### Jewellery (11)
- `Item Codex/Warrior's Belt`
- `Item Codex/Warrior's Ring`
- `Item Codex/Warrior's Amulet`
- `Item Codex/Ranger's Belt`
- `Item Codex/Ranger's Ring`
- `Item Codex/Ranger's Amulet`
- `Item Codex/Adventurer's Ring`
- `Item Codex/Adventurer's Amulet`
- `Item Codex/Scholar's Belt`
- `Item Codex/Scholar's Ring`
- `Item Codex/Scholar's Amulet`

### Torch (1)
- `Item Codex/Torch`

**Historical title inventory collision check:** 0 of these 40 titles match an existing article in the dated 2026-10-27 main namespace. **Current live Fandom collisions remain unknown**; the entire import set requires live comparison before creating pages.

## Critical release gates

1. Obtain current Fandom source / export; merge any new Item Codex edits made since the 2026-10-27 baseline. Confirm no already-published item subpages conflict with these drafts.
2. User uploads the **16 authentic missing special-item graphics**. Validate current filenames/images, then add correct File embeds to family pages and index. The 24 historical filename matches require actual pixel/file verification too.
3. Review actual Fandom Show Preview on Android; validate column widths, link anchors, category tags and internal link behavior.
4. Inspect stats against a current client/config when available. The copied figures are historical, not independently verified against version 1.3.13.
5. Owner explicitly approves import. Because the draft has no latest MediaWiki revision IDs, do not bulk import over live user edits blindly.

**DO NOT publish this historical-source XML directly.**

## XML regrouping for import review

Nine separate XML review files have been generated from this 42-page draft. See [the October 31 XML export manifest](ITEM-CODEX-XML-EXPORT-2026-10-31.md) and the ChatGPT conversation's downloadable ZIP. No item content has changed; the existing index XML is marked HOLD until current-page comparison. None was imported.
