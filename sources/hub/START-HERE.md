# IdleArc: Start Here

**Updated 2026-11-02.** This is the shared context entrypoint for future IdleArc conversations.

## Repositories and boundaries
- Private knowledge hub: `fytchx/IdleArc-Hub`. Organizes reviewed data, pending sources, decisions, and current work.
- Independent website: `fytchx/Arcana`, deployed at https://arcanacompanion.xyz/. Never assume a Hub commit deploys Arcana.
- Personal alt-account launcher (Android): `launcher/` in this Hub, see `launcher/README.md`. Builds via `.github/workflows/launcher.yml`.
- Independent community Fandom wiki: edited with reviewed MediaWiki XML, exports, and image uploads. Never assume the Hub automatically publishes wiki pages.

**Wiki Golden Standard 2.0 restored (2026-10-31):** [Canonical reference and restoration delivery workflow](wiki/GOLDEN-STANDARD-2.md). Reconstructed from September 14 contributor framework in Library plus the October 30 reader-first decision and October 31 authentic-asset/one-XML repair. Use before any Fandom wiki edits. This is a Hub record, not a change to live Fandom.

**Live game config 2026-10-30-007 (added 2026-11-02):** the full server config from `idlearc.com/api/config/game` is now in `data/verified/config/`. Readable digest: [docs/LIVE-CONFIG-DIGEST.md](docs/LIVE-CONFIG-DIGEST.md). It supersedes the older dated snapshots for any number it covers. After a patch, save a fresh config and run `python3 scripts/build_live_digest.py <config.json> docs/LIVE-CONFIG-DIGEST.md <date> .`. Notable changes vs the old snapshots: of the Bulwark 10-30 → 8-23, of the Fortress 3-8 → 2-6, of Fortification 3-10 → 3-11, and skill text for Magic blast, Arcane Surge, Hunter's Mark, First Strike and Thick Pelt.

## Current work
- **Launcher dual-view direction (2026-11-02):** show two live alt screens at once, with independent focus/performance settings. The secondary may run at low FPS; changing focus must not navigate away from or reload either session. Not implemented or tested. See `launcher/DUAL-VIEW-DESIGN-DIRECTION.md`.
- **Urgent Codex correction Oct 31:** Prior 42-page XML was imported by owner and live Wardplate screenshot exposes missing special images, ugly affix formatting and unreadable five-column stat tables. A corrected 42-page review package was generated, but uploaded Fandom File names remain unverified and no repair is published. See `wiki/ITEM-CODEX-IMPORT-INCIDENT-2026-10-31.md`. DO NOT replay old XML.
- **Wiki scope locked Oct 31:** Item Codex is the next target. Leave homepage and Combat alone. Item Codex review draft matches 24 existing-file icon titles, leaves 16 absent, and has not been published. **New decision:** short linked Item Codex index + one detail page per equipment family, and authentic new special-item image uploads required. The old one-page visual draft is superseded. A complete 42-page split is generated. **All 40 authentic item icons have now been extracted from the user's 1.3.13 APK**, including the previously missing 16. New single-file XML repair and two media ZIPs are documented in `wiki/ITEM-CODEX-CLIENT-ASSET-RECOVERY-2026-10-31.md`. The current Fandom upload states and newer wiki revisions still require verification. Read `wiki/ITEM-CODEX-STRUCTURE-DECISION-2026-10-31.md`.
- Fandom restoration: A **three-page REVIEW-ONLY visual patch** for Pets, Runes and Talismans is stored in `wiki/patches/visual-batch01-2026-10-30.diff` and documented in `wiki/RESTORATION-BATCH01-2026-10-30.md`. It is not safe to import without comparing newer live page text.  **217 historical main pages now indexed as unreviewed** from the dated October 27 full XML export, including preliminary media-reference checks. See `wiki/EXPORT-INVENTORY-2026-10-27.md`. Newer changes from this Project are tracked in `wiki/POST-EXPORT-CHANGELOG.md`; a two-page October 29 Combat GIF XML candidate is preserved, but live publication and image bytes are unverified. The [Phase 1 structural audit](wiki/audits/BASELINE-STRUCTURAL-AUDIT-2026-10-30.md) covers 154 content pages and flags eight unverified gallery filenames. Protect newer homepage, Gems, Arc Pass and Item Codex edits from old XML imports. Preserve style, existing links and image naming; up to 50 images per upload batch.
- Pathfinder: prioritize materials and biome-ordered monster drops; gold belongs last. Keep pity-aware minimum/expected/maximum behind an optional toggle. The equipment stat optimizer is separate.
- Game data: IdleArc 1.3.15 split APK is indexed and compared with 1.3.13. Batch hatching and expanded Bulk Reforge rules/protection UI are documented in [the client comparison](docs/PET-MANAGEMENT-UPDATE-1.3.15.md). De-identified traffic captures show 3-to-1 Bulk Reforge outputs in observed successes and a pet-storage-full hatch rejection; they do not exercise batch hatching. See [traffic observations](docs/PET-MANAGEMENT-TRAFFIC-CAPTURE-OBSERVATIONS-2026-11-03.md). The live config snapshot remains 2026-10-30-007, not a 1.3.15 config.
- Formula research: item base stats, affix scaling, ML XP/ETA and some A6/A8 projections remain partly estimated. Never present estimates as confirmed.
- Arcana: **permanent editorial reading standard decided 2026-10-30**: a single compact masthead, real guide text visible on the first phone screen, inline contextual tool links instead of boxes, minimal chapter navigation and original contributor credit. See `context/DECISIONS.md`. Consult the separate source and current deployment state before any code or live-site claims.

## Workflow for a new conversation
1. Read this file through connected GitHub, then check `CATALOG.md` and the relevant data or intake manifests.
2. Check current wiki/source/deployments as needed; don't treat old chat notes as current facts.
3. Keep verified values, estimates, and raw source references separate, with provenance.
4. After a substantial decision, update the relevant Hub files with the user's agreement.
5. Keep answers concise and human; avoid forcing the user to repeat established project choices.

**Limitation:** The connected GitHub app can retrieve this private repository on demand, but ChatGPT does not continuously sync the whole repo or automatically load every file into every chat. Put a retrieval instruction in ChatGPT Project settings.
