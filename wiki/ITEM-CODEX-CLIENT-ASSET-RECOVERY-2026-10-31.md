# Item Codex: authentic artwork recovered from IdleArc 1.3.13

**Date:** October 31, 2026  
**Source:** User's own Google Drive source `IdleArc-1.3.13-split-apks.zip` (`1oCMHyXkW5hx1kTLhfLi7x8TfhWx9BNrB`), `base.apk`, path `assets/flutter_assets/assets/images/items/`.

## Completed, source-verified
- The original client ZIP was fetched from the user's connected Drive and its APK container extracted non-destructively. Full package size **119,128,035 bytes**. A source file can now be classified as **asset-inspected**; this does **not** mean its formulas or 1.3.13 game configuration were reviewed.
- All **16 previously unmatched** real equipment icons were found inside `base.apk` as native WEBP files: `beast-crown`, `berserker-grips`, `bloodweave-vest`, `claws`, `gnarled-stick`, `grand-staff`, `greatsword`, `grounded-treads`, `harmonic-cuirass`, `pathfinder-treads`, `sage-diadem`, `slayer-gauntlets`, `swiftstride-boots`, `symbiotic-handwraps`, `visionary-hood`, `wardplate` (all `.webp`).
- The other **24 family images** were also found in the same 1.3.13 client, producing an exact 40-family image inventory. These are item family representative illustrations, not every rarity or awakened skin.
- Image ZIPs keep WEBP bytes **unmodified**; only first letter of original item filenames was capitalized to match the Wiki `File:` markup.
- Original pixels visually inspected: 16-item contact sheet displays correct game equipment illustrations, not generated or substituted art. Exact current Fandom file-upload state remains **unknown** due to unavailable live file inventory.

## User-facing files created

- `IdleArc_Item_Codex_Missing_16_Official_Images.zip` (16 WEBP, 702,167 bytes)
- `IdleArc_Item_Codex_All_40_Official_Images.zip` (40 WEBP, 1,268,802 bytes). **Fallback** if the old 24 media uploads don't exist, not an instruction to duplicate existing files.
- `IdleArc_Item_Codex_FIX_ALL_42_PAGES.xml` (138,775 bytes), SHA-256 `816f20015d6b43d5c36c9fe5d012ad62edf58c1ffa4b91983a0a497e8d80d7b5`.
- `IdleArc_Missing_16_Official_Contact_Sheet.png`; `IMAGE_AUDIT.csv` has per-image exact source filename, pixel dimensions and SHA-256; `MANIFEST.json` and `README_IMPORT_ORDER.txt` record regeneration.
- All files are in the active ChatGPT conversation container, **not stored in this Hub repo**. The game ZIP in Drive is the recoverable original source.

## Final XML corrections

- 42 pages: compact `Item Codex` index, all 40 existing equipment family pages, and `Item Codex/Drop Tiers`.
- Exactly one correctly spelled `File:` image reference per equipment page, plus all 40 family icon references in the index.
- Compact two-column rarity/implicit-stat tables; 240 original six-tier rows remain. Proper paragraphs for compatible affixes. The unnecessary single-row Family stages and dead 'Weapon handling —' rows were already removed in the previous repair.
- XML parser success; exact 40 image filenames cross-checked to authentic source bytes; exact 40 family targets link from index; all text bytes and SHA metadata recalculated; previous invented contributor username absent. Dates updated for the new repair revision.
- This is a **complete user-requested single-file bulk repair**, not a fresh live Fandom export. **No current content or media revision comparison occurred**, and image bytes are uploaded separately, not embedded in the XML. Fandom Special:Import can merge histories, so back up affected live pages first and inspect the import log. Mediawiki/Fandom's own documentation confirms XML dumps don't include images.
- **Nothing was automatically published.** Homepage and Combat untouched; source mechanics and shared reference pages unaffected.

## Recommended user sequence
1. Export the live `Item Codex` pages for rollback.
2. Upload the missing 16 WEBP icons, or only the actually absent titles from the full 40 pack, preserving filename capitalization.
3. Import the single corrected 42-page XML, inspect import log and review Wardplate/main index/other family.
4. If images are missing, use `File:` page names to compare exact uploaded titles. If revisions do not apply, use current Fandom source editor rather than trying random repeats.

Do not treat extracted client images as proof that historical numerical item values are unchanged in game version 1.3.13.
