# Hallowed Harvest 2026: seasonal homepage retirement and legacy archive

**Prepared:** 2026-11-07 (America/Los_Angeles). **Updated:** 2026-11-09. **State:** owner reports the XML was uploaded/imported to Fandom; live revision/rendering not independently verified.

## Owner decision
Retire the prominent Hallowed Harvest 2026 promotion from the Fandom homepage and retain the event's historical documentation. Keep a small permanent archive route through the `Events` article and the homepage Activities navigation. Preserve authentic uploaded art and established nonseasonal layout. Do not alter Arcana or other wiki pages.

## Actual source examined
- Owner's full Fandom export, filename `idlearc_pages_full.xml` uploaded November 7 (not a current live API pull).
- Export contains 1,264 pages: 261 main namespace, 824 File-description, 118 Template and other namespaces.
- Latest timestamp anywhere in export: `2026-10-31T08:42:34Z`.
- Source revision IDs: `IdleArc Wiki` 4000 at `2026-10-30T01:37:41Z`; `Hallowed Harvest` 3995 at `2026-10-30T01:34:50Z`; `Events` 3103 at `2026-09-27T01:57:51Z`.
- Existing `Template:Legacy content` was already present in export; no new template required.
- 17 Halloween-themed File-description titles occur in export. Ten unique file titles are retained or linked by the archive page; title matches do NOT establish binary presence or successful display.
- Cross-checked original event rules against screenshot-backed `fytchx/Arcana/docs/IDLEARC-1.3.9-HALLOWED-HARVEST.md`; historical values are not presented as evidence of present gameplay.

## Three-page draft
1. `IdleArc Wiki`: removes seasonal banner, four promotional cards, countdown, feature boxes, out-of-date v1.3.9 banner and seasonal copyright footer. Preserves all evergreen navigation and card structure present in the input export. Adds a small `Hallowed Harvest 2026` link under Activities.
2. `Hallowed Harvest`: preserves event page and existing authentic game media links, fixes malformed `DISPLAYTITLE`, adds `{{Legacy content|season=Halloween 2026|current=Events}}`, frames original schedule as historical, and documents pumpkin methods, invasions, Track, candy, shop phases and Great Pumpkin Patch. Links four original event screenshots already represented by File-description pages.
3. `Events`: adds a Past seasonal events section linking to `Hallowed Harvest`.

**Important date distinction:** earning pumpkins ended November 4; Pumpkin Shop and Hallowed Track closed November 7; Arcstone Halloween Shop was scheduled through November 14, 2026. The archive should not falsely say every part was over on November 7.

## Validation and delivery
- Exactly three distinct main-namespace pages, XML parsed and text round-tripped. File title references all matched File-description entries in export.
- Text length/byte attributes, table and div balance checked.
- Fytchx is a real wiki contributor present in the same supplied export; no synthetic username or fake revision ID introduced.
- Export markup contains no embedded image bytes, so no media ZIP can be derived from the XML itself; no image uploads are required by the proposed text changes.
- In the chat of November 7, produced `IdleArc_Wiki_Halloween_Legacy_2026-11-07_IMPORT.xml` plus `IdleArc_Halloween_2026_Transition_Review_Backup.zip` with before/after wikitext, diffs, and manifest. These files are attached in the chat, **not stored here**.
- The backup text is for manual history/edit rollback. Re-importing older source timestamps is not a safe rollback mechanism.

## Owner-reported publication update (2026-11-09)\n\nThe owner confirms that the XML carrying the Halloween legacy transition was uploaded/imported. This is user-reported publication evidence; no fresh Fandom export or live rendering check was performed here. The new Arcana Handbook update package therefore leaves `Hallowed Harvest` and `Events` out of scope and uses the post-transition homepage text as its baseline.\n\n## Blocking review gate
The latest homepage revision in the submitted export predates some later homepage imagery work described in project history. Before any import, compare the live `IdleArc Wiki` page source with the exported revision and merge the removals into any newer design. The same rule applies to `Hallowed Harvest` and `Events`. Live Fandom rendering was not verified. The owner handles publishing via Fandom; GitHub commits do not publish the wiki.

## Reference standard
[Golden Standard 2.0](GOLDEN-STANDARD-2.md) and [post-export change ledger](POST-EXPORT-CHANGELOG.md).


**Revision note (2026-11-09):** The initial draft note listed Events revision 3102 at 02:00:00Z. The actual latest revision in `idlearc_pages_full(4).xml` is **3103** at `2026-09-27T01:57:51Z`. The corrected value is used above and in the combined Arcana Handbook package.
