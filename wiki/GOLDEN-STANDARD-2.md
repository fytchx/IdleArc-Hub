# IdleArc Fandom Wiki Golden Standard 2.0

**Reconstructed and adopted:** 2026-10-31. **Scope:** Fandom wiki, not Arcana's website editorial CSS. **No automatic Fandom publication.**

## Source and confidence

This is a durable reconstruction, **not a claim that a lost original "Golden Standard" document was recovered verbatim**.

**Historically recovered:** A Library archive `IdleArc_Wiki_Contributor_Framework_Batch_01.xml`, dated **September 14, 2026**, contains the complete `Wiki Editing Guide` and `Style guide/Layout` pages, with the existing contributor name `Fytchx`. An older `IdleArc_Updated_ToDo_Sept15.xml` tracks completed Golden Standard audit work and the restoration status key. The archive `IdleArc_Season2_Audit_Batch_11_World_Bestiary.xml` contains edits explicitly called a "golden standard pass". These are historical source snapshots, not proof of the wiki's present live contents.

**Later confirmed direction:** On October 30 the owner accepted **Golden Standard 2.0**: wiki reference pages should be digestible, answer a reader's question immediately, explain the mechanic next, and keep exhaustive data further down or on a dedicated page. Arcana handles calculators, planning and optimizers. October 31's Item Codex work confirmed the best operational delivery: authentic game-client images + ready-to-upload ZIP + a complete matching wiki XML, with compact mobile formatting.

## A. Reader-first editorial rule

1. **Answer first.** In the opening one or two sentences, name the subject in bold, say what it is and why it matters to a player. A returning/new player should not need to decode a table before learning what the page explains.
2. **Mechanics second.** Explain how it works, unlocks, uses, limitations and interactions in plain in-game terminology. Add a brief example where it makes a difficult mechanic clearer.
3. **Data third.** Put long rarity progressions, raw cost sheets and exhaustive reference tables below the useful explanation or on dedicated linked subpages. Do not bury all essential information in collapsed sections.
4. **One page, one job.** Give large systems a useful index and detail pages, as with `Item Codex` + 40 equipment-family pages. Keep genuinely shared costs/affix rules in shared reference articles; do not duplicate entire tables everywhere.
5. **Only useful sections.** The September `Style guide/Layout` explicitly says headings are selected to fit the subject, not imposed universally. Remove empty placeholders, redundant one-row "Family" tables, not-applicable fields (e.g. "Weapon handling —" on chest armor), stacked notices, filler and intrusive page furniture.
6. **Factual reference versus opinion.** Ordinary reference pages describe verified game behavior and distinguish what is uncertain. Builds, personal prioritization, farm routes and optimizer recommendations go under `Player Guides`. Arcana provides calculators; the Fandom page explains the underlying game.
7. **No public audit diary.** Keep unresolved checks, implementation TODOs, data provenance and editor verification lists in GitHub/editor workspace, not pasted into normal reader-facing pages. If a material uncertainty must be shown to readers, label it clearly and concisely rather than passing off a guess as fact.

## B. Visual and mobile quality

- **Use real IdleArc game artwork only.** Prefer existing Fandom files when exact-match; otherwise extract original image bytes from a game package supplied by the user. Never create substitute "official" icons with generated art. An image must identify, demonstrate or clarify something, not decorate a page.
- **Inspect pixels, not just filenames.** Match actual item/monster/skill to canonical name; verify file type, dimensions, duplicates and correct page link. Preserve image provenance and uploaded filename/case.
- **Make mobile readability nonnegotiable.** Avoid unnecessary wide tables. On a family detail page, a compact header image with a two-column rarity/stat table works better than squeezing six columns on Android. Give actual data room and keep vertical repetition low.
- **MediaWiki markup matters.** No accidental leading spaces that turn ordinary text into preformatted monospace blocks. Check table opening/closing, links, image refs and escaping. Image uploads are separate from XML imports.
- **Only show depth that helps.** Use a useful caption or compact gallery for variants, not decorative stock art, duplicated galleries or huge thumbnails above the answer.

## C. Accuracy, verification and attribution

- Compare claims to versioned source evidence (game client, screenshots, patch information, previous verified wiki text). Clearly separate **current verified**, **historical/config snapshot**, **estimated** and **unconfirmed** in the *editing records*. Do not silently use T6 config ranges as A1 base values.
- Never update `{{Last verified|date=...}}` solely for styling, images, grammar, link fixes, imported text or formatting. The September contributor guide says that marker means gameplay has actually been checked.
- Preserve good contributor work, useful verified tables, internal links, categories, source credit, redirects and revision history. Do not invent a synthetic contributor username for import metadata. Respect old revisions and retain an unmodified backup.
- Historical/removed mechanics belong in separately marked legacy content (e.g. `{{Legacy content}}`), not mixed with current values. Prefer reasonable neutral wording for contested or incomplete mechanics.

## D. Golden Standard restoration workflow: deliver once, correctly

**1. Ground current work.** Read `START-HERE.md`, `context/PROJECT-STATE.md`, `CATALOG.md`, this document and topic-specific Hub references. Retrieve a recent live Fandom export or current page source where possible. Check for newer edits, existing subpages, redirects, and File titles. Record what is historical if live state cannot be checked.

**2. Recover the authentic assets first.** Inspect the user-provided latest game APK/ZIP/asset bundle. Extract and inspect relevant icon bytes and map each item/page to exact target `File:` name. De-duplicate against actual uploads when verifiable. Clearly separate verified source assets from merely proposed file titles. Do not ask the owner to hunt down images already present in provided game files.

**3. Write the pages to the established standard.** Preserve the current facts and useful work, give readers immediate answers, use compact structure and mobile-friendly tables, and link real detail pages. Do not add fake images or unverified mechanics.

**4. Make one matched delivery package.** Default for a multi-page import: (a) **one all-pages XML** for the approved target scope, (b) **one ZIP containing only absent authentic images** for upload, optionally an all-image fallback ZIP, and (c) short import-order instructions, image filename manifest and validation record. XML alone cannot upload image bytes. Do not send a stream of contradictory test bundles as though each were final.

**5. Test before delivery.** Parse XML; check unique target titles, correct namespace, applicable current-page revision handling, source attribution, expected content page count, local links and all `[[File:...]]` refs; verify matching extracted image bytes and inspect representative thumbnails. Check every table for correct MediaWiki row markup and any accidental preformatting; smoke-test the index and at least one ordinary and one special page at mobile width. If actual Fandom rendering can't be exercised, say so; a local browser mock is not a live Fandom preview.

**6. Back up and stage the release.** Save the source baseline, diff, asset manifest, exact package checksums and change notes in the Hub or clearly linked retained storage. For already-published pages, back up the latest live revision and check potential history conflicts before import. Use upload-first, then XML. Do not claim a file exists live just because an export contains its File-description page.

**7. Publish only with owner approval.** The owner controls Fandom image upload and XML import. Never auto-publish, deploy Arcana, or modify unrelated accepted pages. Verify actual results after import, keep a rollback source and log the successful live revision rather than assuming the import worked.

## E. Page-quality review labels

The September 14 `To-Do List` used these statuses; retain them for future audits:

- **Gold:** ready under the current standard unless game changes require new verification.
- **Formatting Pass:** content is useful; presentation, links, categories or navigation need cleanup.
- **Verification Required:** current mechanics/values require confirmation.
- **Major Rewrite:** substantially outdated or confusing.
- **Legacy:** intentionally preserved historical information.
- **Merge / Redirect:** duplicate, or better handled elsewhere.
- **Delete / Workspace:** temporary/abandoned working content, not a normal article.

A batch is **not Gold** because its XML parsed. It must also meet content, asset, mobile, attribution and current-page requirements.

## F. Established out-of-scope protections

The owner approved the **wiki homepage and Combat** as finished on October 31. Do not revisit either as part of Item Codex restoration absent a new request. Keep `fytchx/Arcana` independent of Fandom and never confuse Arcana's tools/website content with wiki reference pages.

## Why this version exists

The first 42-page Item Codex import had 16 missing real image embeds, wrong/unverified old image filenames, five-column mobile tables, leading spaces that made affixes monospace, and synthetic contributor names. A later pass recovered all 40 authentic item icons from the user's `IdleArc 1.3.13` package, created the missing-16 and all-40 image ZIPs, and fixed all 42 pages in one XML. **This recovery is the model for delivery, not permission to skip live comparison, accessibility or verification gates.**

**Original source reference:** User Library `IdleArc_Wiki_Contributor_Framework_Batch_01.xml` (2026-09-14), pages `Wiki Editing Guide` and `Style guide/Layout`; `IdleArc_Updated_ToDo_Sept15.xml`; `IdleArc_Season2_Audit_Batch_11_World_Bestiary.xml`. Source files are historically retrieved from Library; not duplicated into GitHub or proven to be live current revisions.
