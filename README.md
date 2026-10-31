# IdleArc Hub

**A shared, versioned home for IdleArc game data, wiki source, artwork references, and research used by Arcana and the community-maintained Fandom wiki.**

> **Status: foundation only (2026-10-30).** The manifests are empty, and no automatic sync, wiki publishing, or production backup is enabled yet. The live Arcana site and Fandom wiki have not been changed.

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

Read [architecture](docs/ARCHITECTURE.md), [data standards](docs/DATA-STANDARDS.md), [integration](docs/INTEGRATION.md), and [recovery](docs/BACKUP-RECOVERY.md).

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

Requires Node.js 22+:

```sh
npm run check
```

## Visibility and permissions

**This repository is private (confirmed 2026-10-30).** Access is limited by GitHub permissions, but do not treat it as a secret vault. Keep credentials, private user exports, raw APK/APKS files, and sensitive backups in purpose-built restricted storage. Review licensing and redistribution rights before publishing anything outside this repository.

This is an independent community knowledge project, not an official IdleArc game service.
