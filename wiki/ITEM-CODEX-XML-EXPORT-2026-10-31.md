# Item Codex XML export bundle · 2026-10-31

**SUPERSEDED:** Original 42-page XML contained bugs visible on Fandom. Read the [import incident and repair](ITEM-CODEX-IMPORT-INCIDENT-2026-10-31.md) before using anything from this old package.

**Status:** 9 MediaWiki-format XML files generated and structurally parsed/validated; **REVIEW ONLY, not published**.

**User deliverable:** `IdleArc_Item_Codex_XML_Imports_REVIEW_ONLY.zip` (48,197 bytes; SHA-256 `88174180e57f88155357b18c0e54307480fad92245f9c75ee62100c1cf318e56`). The ZIP is attached to the ChatGPT conversation and **is not backed up to this GitHub repository**.

## File contents
- `01_Weapons_9_Pages_REVIEW_ONLY.xml`: 9 family detail pages
- `02_Offhands_3_Pages_REVIEW_ONLY.xml`: 3 family detail pages
- `03_Armor_16_Pages_REVIEW_ONLY.xml`: 16 family detail pages
- `04_Jewellery_11_Pages_REVIEW_ONLY.xml`: 11 family detail pages
- `05_Torch_1_Page_REVIEW_ONLY.xml`: 1 family detail page
- `06_Drop_Tiers_1_Page_REVIEW_ONLY.xml`: 1 new drop-tier reference page
- `07_Item_Codex_Index_HOLD_EXISTING_PAGE.xml`: 1 **existing** main Item Codex page. **HOLD**, do not overwrite newer source.
- `08_All_40_Family_Pages_REVIEW_ONLY.xml`: alternative one-file family batch; do not also import 01–05.
- `09_All_42_Pages_REVIEW_ONLY.xml`: the entire set for **offline review only**.

Also includes `MANIFEST.json` with page lists and checksums and `README.md` with safe staging order and attribution warnings.

## XML format and validation

- MediaWiki 0.11 export namespace, old Fandom `siteinfo`, unique **synthetic** page and revision IDs, UTC timestamp, wikitext model/format and UTF-8 byte count, base36 SHA-1 content hashes.
- All 9 documents parsed cleanly, 42 unique page titles in full set. Every family linked from index and 40 legacy anchors preserved. Wikitext is **exactly equal** to the preceding 42-page review bundle: no changes in formula tables or item data.
- Synthetic contributor label `IdleArc Item Codex source editors` is clearly **not a verified Fandom user**; it must be reconciled before live import. Historical source's latest revision 3860 on 2026-10-27 21:33:27 UTC credited to `XDulak`. Preserve original history attribution and review author mapping.
- Site API/live Fandom editing access unavailable; no verification of current page revisions or title collisions. Most importantly the main `Item Codex` page may have newer edits and **must not** be imported unreviewed.
- No media payloads: 16 authentic special item images are pending; 24 historical filename matches still need live inspection.

## Recommended staging after current-page checks and owner approval

1. Upload and verify authentic item images and inspect the 24 historic file-title matches.
2. Import **either** five family batches `01–05` **or** all-40 file `08`, not both.
3. Import new drop tiers `06`.
4. Preview and source-diff the existing `Item Codex` index; merge any newer changes into `07` before using it.
5. Recheck all item links on the real live Fandom site and log page histories/revisions.

The homepage, Combat and shared upgrade/awakening/affixes/drop-bonus pages were not included or modified.
