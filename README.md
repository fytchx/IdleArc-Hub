# IdleArc Hub

**A shared, versioned home for IdleArc game data, wiki source, artwork references, and research used by Arcana and the community-maintained Fandom wiki.**

> **Status: first research library loaded (2026-10-30).** **11 versioned datasets** (8 older source-backed snapshots, 3 research models/estimates), **4 raw source references**, and **217 historical Fandom main pages indexed as unreviewed**. No live site edits, automatic synchronization, or production backup are enabled.

## Conversation continuity

**[Start here: IdleArc handoff](START-HERE.md)** · [Current work and decisions](context/PROJECT-STATE.md) · [ChatGPT Project instructions](context/CHATGPT-PROJECT-INSTRUCTIONS.md)

If you're starting another IdleArc chat, the connected GitHub app can retrieve these private files when asked. Put the Project instructions into your ChatGPT Project settings for consistent retrieval across chats. This is a reference workflow, **not** a live background sync.

## First research import

[Research overview](docs/RESEARCH-INDEX.md) · [Historical Fandom export audit](wiki/EXPORT-INVENTORY-2026-10-27.md) · [217-page review queue](wiki/manifests/pages.json)

**Caution:** imported config snapshots reflect dates in September/October 2026, not an independently verified 1.3.13 extraction. All observed-versus-estimated ML values retain their original limitations. The complete original Fandom XML and artwork bytes are **not** stored in this repository.

## Find something quickly

**[Open the catalog →](CATALOG.md)** · [Search and intake guide](docs/SEARCH-AND-INTAKE.md) · [Unsorted source registry](intake/source-registry.json)

- **Need an item, rune, pet, combat formula or upgrade cost?** Browse the catalog's topic headings. Verified values and estimates live in separate locations.
- **Need an old ZIP, screenshot collection, wiki export or unprocessed file?** Find its original location through the searchable **Intake** registry. Originals are preserved outside the clean library.
- **Need to find something fast?** Search the repo for a version, filename, tag or record ID. On a computer, `npm run search -- "term"` searches both curated and raw-source metadata.

Latest indexed Android client **1.3.16 (177)** and latest verified server config **2026-11-13-009**, captured twice on November 20. [Extraction and changes](docs/CLIENT-1.3.16-AND-CONFIG-2026-11-20.md) · [Exact server config](data/verified/config/game-config-2026-11-13-009.json) · [Field diff](data/verified/config/changes-2026-10-30-to-2026-11-13.json).

## Why this exists

Maintain game facts in one place while keeping projects independent. A verified formula or item record can be reviewed once, then consumed by multiple tools and wiki exports without copy-pasting conflicting values.

```text
                      IdleArc-Hub
                    (reviewed datasets)
                     /            \
           Arcana consumer      Wiki export
         (separate GitHub repo) (reviewed MediaWiki XML)
                     \            /
               Shared provenance
```

## Directory map

| Path | Purpose |
| --- | --- |
| `START-HERE.md` | Cross-chat context and retrieval entrypoint |
| `context/` | Project status and reusable ChatGPT Project instructions |
| `CATALOG.md` | Human-friendly discovery page: reviewed data first, raw sources below |
| `intake/` | Searchable index of unprocessed originals kept in external storage |
| `data/verified/` | Source-backed, independently checked game facts |
| `data/estimated/` | Models, extrapolations, and unverified values, visibly labeled |
| `data/manifests/` | Versioned index of datasets and their source information |
| `data/schema/` | Machine-readable manifest contract |
| `wiki/` | Wiki page index, editorial conventions, future reviewed exports |
| `arcana/` | Arcana consumption guidance (NOT the website's code) |
| `assets/` | Image manifest, attribution, names and usage rights |
| `archives/` | Public-safe historical snapshots and release notes |
| `docs/` | Architecture, review, integration, and recovery procedures |
| `scripts/` | Local consistency checks |

Read [search and intake](docs/SEARCH-AND-INTAKE.md), [architecture](docs/ARCHITECTURE.md), [data standards](docs/DATA-STANDARDS.md), [integration](docs/INTEGRATION.md), and [recovery](docs/BACKUP-RECOVERY.md).

## Rules that matter

1. **Verified and estimated values never silently mix.** Label game version, evidence, assumptions, and source.
2. **Nothing auto-writes to the live site or Fandom.** Every consumer gets a reviewed, pinned update.
3. **Do not upload secrets or personal data.** Game installation packages, packet captures, private dumps, account records, Railway volumes, and unlicensed artwork require separate handling.
4. **Backups are more than Git.** GitHub tracks published source and approved data, not the complete state of Arcana's database or a full Fandom backup.
5. **Preserve original source.** Never replace an existing fact or rewrite wiki history without keeping provenance and an audit trail.

## Current consumers

- [Arcana](https://github.com/fytchx/Arcana): independent website codebase and Railway deployment. **Not connected yet.**
- IdleArc Fandom wiki: independent MediaWiki site. Reviewable XML export workflow is **planned, not connected**.

## Validation

GitHub Actions runs were failing before the runner started on this private repository, so **the Hub's automatic workflow is disabled**. You can still inspect files using GitHub and run the existing checks manually using Node.js 22+. See [no-Actions workflow](docs/NO-ACTIONS-WORKFLOW.md).

Requires Node.js 22+ for manual testing:

```sh
npm run check
```

## Visibility and permissions

**This repository is private (confirmed 2026-10-30).** Access is limited by GitHub permissions, but do not treat it as a secret vault. Keep credentials, private user exports, raw APK/APKS files, and sensitive backups in purpose-built restricted storage. Review licensing and redistribution rights before publishing anything outside this repository.

This is an independent community knowledge project, not an official IdleArc game service.
