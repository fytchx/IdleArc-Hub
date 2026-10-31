# Restoration batch 01: Pets, Runes, Talismans and Combat review

**Prepared 2026-10-30. Status: REVIEW ONLY, NOT APPROVED FOR IMPORT.**

## What was checked

The preserved `idlearc_pages_full(3).xml` from October 27 was used as the baseline for non-destructive editorial changes on three pages. Existing tables, values, templates, links, verification dates and sections were retained. An image-file-title cross-check was performed against File namespace descriptions **in that historical XML**, not the current live wiki or image bytes.

[Exact unified diff](patches/visual-batch01-2026-10-30.diff) is retained in this Hub. A separately generated three-page XML preview and ZIP containing full page draft wikitext was produced in the active ChatGPT conversation. **The ZIP bytes are not in this GitHub repository**. If that attachment is lost, use the diff with the October 27 source export and compare to the then-current wiki.

## Page results

| Page | Changes | Existing accepted content | What needs verification |
| --- | --- | --- | --- |
| `Pets` | Add `Equipped Pets.jpg` (300px) near intro and `Pet Egg.png` (160px) in Hatching | All existing numerical hatch/compounding tables unchanged | Current file availability, screenshots/current UI, and up-to-date pet formulas |
| `Runes` | Add 7-family icon gallery (88×100), a short families section and Rune Words explanation | Existing drop, exchange, Reforge Workshop and lock-controls wording unchanged | Current family icons, exact Rune Word combos/bonuses, especially after newer patches |
| `Talismans` | Add 4-type compact gallery (96×108) | Existing `Fancytalismans.png`, type tables and Season 1 warning retained | Whether duplicate imagery crowds mobile layout; Season 2 values still need independent audit |
| `Combat (Tab)`, `Fighting monsters` | **No new edit in this batch.** Existing [Oct 29 GIF candidate](working-deltas/2026-10-29-combat-gif-import.xml) preserved | Last two-page candidate untouched | Verify actual `GLD_Player_Combat_Wiki.gif` binary uploaded and rendering; check current page text before importing |

## Checked 13 historical file-description titles

- Pets: `Pet Egg.png`, `Equipped Pets.jpg`.
- Rune families: `Fury Rune.jpg`, `Vitality Rune.jpg`, `Precision Rune.jpg`, `Fortitude Rune.jpg`, `Wisdom Rune.jpg`, `Fortune Rune.jpg`, `Bond Rune.jpg`.
- Talismans: `Talisman-fury.webp`, `Talisman-spirit.webp`, `Talisman-iron.webp`, `Talisman-recovery.webp`.

These filename matches do not prove current MediaWiki availability, image bytes, correct artwork, license or mobile presentation. No new art was generated.

## Gallery repair queue

Eight references identified in the October 27 source still have no File namespace entry in that same export: `Biome Convergence Stage 01.webp`, `04.webp`, `05.webp`, `06.webp`, `07.webp`, `Rift Titan Artwork 1.webp`, `4.webp`, `Arc Pass Season 2 Promo.webp`. The direct Fandom pages were **not independently fetched** in this batch because access was blocked by robots restrictions. These remain unverified, not labeled broken or renamed.

## Release gates

1. Check the **current live wikitext** or a newer export for each page, not simply the old October 27 body.
2. Inspect the **actual image pixels and current Fandom file pages**, and avoid duplicates on accepted modern homepage sections.
3. Run a mobile preview for gallery widths and retained Fancytalismans illustration.
4. Reconcile game mechanics using current-version evidence; this batch makes **no** assertion that current hatch/pity/talisman math is verified.
5. Prepare a **fresh current-page-based XML candidate** after comparison, then publish only with explicit user approval.

**No live Fandom pages, image uploads, or Arcana code were changed.**
