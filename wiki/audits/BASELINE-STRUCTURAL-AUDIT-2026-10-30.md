# Operation Restore the Wiki: Baseline structural audit

**Snapshot checked:** `idlearc_pages_full(3).xml`, newest revision **2026-10-27 21:33:27 UTC**.  
**Audit date:** 2026-10-30.  
**Method:** XML namespace/revision inventory and rule-based source wikitext inspection. This is **not a live Fandom check**, a gameplay fact check, or a mobile visual preview.

## Coverage

| Measure | Result |
| --- | ---: |
| Total exported namespace pages | 1,141 |
| Main namespace pages | **217** |
| Main redirects | **63** |
| Nonredirect main articles | **154** |
| Main articles with any wikitable syntax | 72 |
| Unclosed wiki table delimiters `{|` / `|}` | **0** |
| Unequal counts of `{{` / `}}` | **0** |
| Nonredirect main articles with direct `[[File:...]]` references | 36 |
| Articles without direct File/Image embeds | **118** |
| Direct `[[File:...]]` / `[[Image:...]]` references | 128 |
| Gallery image entries (five pages) | **24** |
| Gallery filenames with no matching File-namespace title in this export | **8** |
| Short articles (under 500 wikitext chars) | 29 |
| Articles containing a `{{Last verified|date=...}}` marker | 73 |
| Articles without that marker | 81 |

These counts describe syntax in an **older export**. Templates, image galleries, CSS, and Lua can render additional images; “without direct embeds” does **not** mean a page has no visuals. The simplistic brace count is not a full parser. Short stat glossary pages can be intentionally short.

## Good news

- All main-page navigation targets referenced with ordinary `[[Page]]` links could be resolved within the old export **except three deliberate placeholder links in style-guide examples**: `Related Page` (twice), `Another Page`, `Guide:Example Guide`. These are not confirmed reader-facing broken links.
- No source-level unclosed wiki tables were found among the 154 nonredirect articles.
- The apparent duplicate “Related Pages” heading is inside layout/example documentation. Don't rewrite templates to fix a false positive.

## Priority issue: gallery images not backed by the October 27 File index

| Article | Referenced gallery image with no matching File title in the export |
| --- | --- |
| `Convergence` | `Biome Convergence Stage 01.webp` |
| `Convergence` | `Biome Convergence Stage 04.webp` |
| `Convergence` | `Biome Convergence Stage 05.webp` |
| `Convergence` | `Biome Convergence Stage 06.webp` |
| `Convergence` | `Biome Convergence Stage 07.webp` |
| `Rift Raids` | `Rift Titan Artwork 1.webp` |
| `Rift Raids` | `Rift Titan Artwork 4.webp` |
| `Arc Pass` | `Arc Pass Season 2 Promo.webp` |

**Interpretation:** candidates for a missing image, a mismatched filename, or files uploaded *after* the export. Do not assume they are broken on the live wiki. Check the actual MediaWiki File pages and visual renders before renaming/replacing anything.

## Crucial finding: old 52-page import must not be replayed

The separate `IdleArc_Wiki_Pack_v3_Import-1.xml` is dated October 24 or earlier. When compared against the October 27 main-namespace export:

- **48 of 52** candidate page bodies are identical to the latest bodies in the full export.
- **4 of 52** differ, and the export contains newer edits:
  - `Druid`: one extra blank line. No meaningful content change detected.
  - `Gems`: newer gallery/table showing rough and flawless gem icons.
  - `Arc Pass`: newer Season 2 artwork gallery.
  - `Item Codex`: newer item-family table with an Image column (mostly unfilled in this dated export; requires careful visual work, not wholesale replacement).

**Never bulk reimport that old 52-page XML as-is.** It would revert edits recorded in our more recent October 27 baseline, and newer post-export work may exist as well.

## Editorial queue, first batch

1. **Protect the homepage** (`IdleArc Wiki`) and October 28–30 imagery packages. The user reported accepting newer visuals; no known latest page wikitext is available to safely replace.
2. **Check Convergence, Rift Raids, Arc Pass galleries** against live File pages to determine whether the eight references work.
3. **Runes, Pets, Talismans:** review real screenshots and reuse existing, accurately titled assets. See [visual shortlist](IMAGE-SHORTLIST-2026-10-30.md).
4. **Combat (Tab) / Fighting monsters:** review the recovered [October 29 GIF XML candidate](../working-deltas/2026-10-29-combat-gif-import.xml). It is not proof of publication or of the GIF's existence on Fandom.
5. **Gems and Item Codex:** preserve the October 27 image improvements. Complete item images only after a verified media inventory and mobile table preview.
6. **Materials, Monsters, Season 2 and core guides:** check mechanics against the latest actual game evidence before changing facts.

## Publishing safety

None of these findings grants permission to replace current pages with October 27 text. The correct next action is a **page-specific patch** applied to a checked current source, or a reviewed XML candidate only after source comparison. Never raise `Last verified` dates after visual-only changes.

[Change ledger](../POST-EXPORT-CHANGELOG.md) · [Review queue](../RESTORATION-QUEUE.md) · [All 217 page titles](../manifests/pages.json).
