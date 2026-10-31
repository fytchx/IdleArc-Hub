# Item Codex Fandom import incident and repair, October 31

**Owner evidence:** Screenshot of live `Item Codex/Wardplate` page shows no item image, an unnecessary Overview handling row, a useless one-row "Item names by tier" table, a five-column rarity/stat table cramped on Android, and affixes rendered in monospace/preformatted block. The owner supplied `09_All_42_Pages_REVIEW_ONLY.xml`, the **prior generated 42-page import file, not a new current Fandom export or image-file manifest**.

## Reproduced source defects

- **16 of 40 family pages lacked any actual image embed.** New special family pages included a source-code comment of the form `<!-- Await authentic item image; suggested filename ... -->`. Example: Wardplate had only `Wardplate.webp` inside a comment. Uploading such an image cannot make the page show it.
- **24 other family image embeds were derived solely from the historical October 27 File-description titles**, not validated media bytes or live file names. Whether those 24 actually render now is unknown.
- **All 40 pages** prefixed the affix explanation with a space (` Prefixes: ...<br>Suffixes: ...`), making MediaWiki parse it as a preformatted block.
- **All 40 pages** used a five-column rarity/stat table, unsuitable for a narrow Android viewport.
- **16 special families** had a redundant stage table with only `Family | Name`; other ordinary item families had useful tier progression.
- All previous XML files used a synthetic `IdleArc Item Codex source editors` author, not a verified contributor.
- **XML imports contain only wikitext and page metadata, never the binary image files.** The old XML did not prove anything was uploaded.

## Repaired deliverable (review only)

- Conversation attachment `IdleArc_Item_Codex_Mobile_Repair_2026-10-31.zip`.
- ZIP SHA-256: `d29a500bf7774b32ec912f04ed5d7f76fba6441865851ce46ea6b8ac34d9ef88`.
- Repaired 40 family pages, compact two-column index, same existing drop-tier reference. **40 explicit image embeds**, using 24 old candidate names plus 16 suggested filenames; no image pixels included or verified.
- Reconstructed two-column mobile rarity tables with six data rows per family, **240 historical rows and all primary/secondary stat text retained**, plus compact item header, sensible upgrade links and non-preformatted affix paragraphs.
- Removed the meaningless special-item stage table; preserved useful tier names inside collapsible table where they exist.
- Index keeps all 40 family anchors and page links; shared references preserved. Homepage and Combat untouched.
- Deleted fictitious contributor name from the repair XML (no contributor element). This is **not** a substitute for verified attribution: if pages have already been imported, using Fandom source editor under the signed-in editor is preferable to reimporting synthetic revision histories.
- XML files inside ZIP: `01_Fix_All_40_Item_Pages.xml`, `02_Fix_Item_Codex_Index_IMPORT_LAST.xml`, `03_Fix_All_42_Pages_REVIEW_ONLY.xml`, `04_Drop_Tiers_NO_CHANGE.xml`, plus category-specific files 05–09; `IMAGE_REFERENCE_AUDIT.csv` has all 40 expected filenames and their evidentiary status. Individual wikitext page files included.

**Validation:** All nine XML files parsed structurally. 42 unique pages, 40 family pages with image references, six rarity rows per family, no affix preformatted block, and 40 legacy index anchors. **Actual Fandom rendering/media existence is not verified.**

## Required live checks before any further bulk import

1. Obtain a **current Fandom File-title list/media manifest** to reconcile the 16 suggested names and 24 old matches; any image with a different uploaded name requires updating the wikitext reference. A dated export listing File-description pages also does not guarantee uploaded image bytes.
2. On Android preview the single page `Item Codex/Wardplate` using corrected `wikitext/Item_Codex_Wardplate.wikitext` in Fandom's source editor; check the image and mobile table.
3. Compare live wikitext/history of Item Codex and other family pages against corrected drafts, protect contributor edits and newer updates.
4. Edit existing pages through wiki source editor for properly recorded authorship, if repeat XML imports cause revision conflicts or incorrect attribution. Do not import the all-42 file blindly.
5. Once the family pages are corrected, apply the index last only after review.

**Status:** Repair package generated and offline validated. Not deployed or imported. Actual current media filenames remain unconfirmed.

## Source-backed follow-up: real item images now recovered

The previous review package was superseded by a source-backed image/media repair. On October 31 the user's real IdleArc 1.3.13 Drive ZIP was fetched. All 16 missing items and the other 24 family icons were located as real WEBP assets in `base.apk`; see [asset recovery and new XML](ITEM-CODEX-CLIENT-ASSET-RECOVERY-2026-10-31.md). A new XML references exact extracted image file titles and retains the two-column mobile formatting. **Actual Fandom File uploads and newer live page revisions are still not verified**.
